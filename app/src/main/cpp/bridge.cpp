#include <jni.h>
#include <openvpn/io/io.hpp>
#include <client/ovpncli.hpp>

namespace api = openvpn::ClientAPI;

namespace {
std::string bytes(JNIEnv *env, jbyteArray value) {
    std::string result(env->GetArrayLength(value), '\0');
    env->GetByteArrayRegion(value, 0, result.size(), reinterpret_cast<jbyte *>(result.data()));
    return result;
}

api::Config config(const std::string &text) {
    api::Config c;
    c.content = text;
    c.connTimeout = 35;
    c.clockTickMS = 250;
    // User/password-only provider profiles do not use an external certificate provider.
    c.disableClientCert = text.find("<cert>") == std::string::npos;
    return c;
}

// One synchronous connect on a dedicated Android worker. Only numeric addresses and
// fixed events cross into the service. Never forward provider messages or logs.
class Client final : public api::OpenVPNClient {
    JNIEnv *env;
    jobject service;
    jmethodID callback;
    bool stopping = false;

    int call(int command, const std::string &address = "", int value = 0) {
        if (!callback || stopping) return -1;
        jstring host = env->NewStringUTF(address.c_str());
        if (!host) return -1;
        int result = env->CallIntMethod(service, callback, command, host, value);
        env->DeleteLocalRef(host);
        if (env->ExceptionCheck()) {
            env->ExceptionClear();
            return -1;
        }
        return result;
    }

  public:
    Client(JNIEnv *e, jobject s) : env(e), service(s) {
        callback = env->GetMethodID(env->GetObjectClass(s), "tunnelAction", "(ILjava/lang/String;I)I");
    }
    void clock_tick() override {
        if (!stopping && call(0) < 0) {
            stopping = true;
            stop();
        }
    }
    bool pause_on_connection_timeout() override { return false; }
    void log(const api::LogInfo &) override {}
    void acc_event(const api::AppCustomControlMessageEvent &) override {}
    void external_pki_cert_request(api::ExternalPKICertRequest &r) override { r.error = true; }
    void external_pki_sign_request(api::ExternalPKISignRequest &r) override { r.error = true; }
    void event(const api::Event &e) override {
        if (e.name == "CONNECTED") call(8);
        else if (e.name == "AUTH_FAILED") call(10);
        else if (e.name == "COMPRESS_ERROR") call(12);
        else if (e.name == "CERT_VERIFY_FAIL") call(13);
        else if (e.name == "CONNECTION_TIMEOUT" || e.name == "RESOLVE_ERROR") call(14);
        else if (e.name == "RECONNECTING") {
            // Core can still try alternative remotes during the initial handshake.
            // After a drop, the service owns the opt-in retry budget.
            if (call(15) < 0 && !stopping) {
                stopping = true;
                stop();
            }
        }
        else if (e.fatal && e.name != "DISCONNECTED") call(16);
        else if (e.name == "DISCONNECTED") call(9);
    }
    bool socket_protect(openvpn_io::detail::socket_type fd, std::string, bool) override {
        return call(1, "", fd) == 1;
    }
    bool tun_builder_new() override { return call(2) == 1; }
    bool tun_builder_set_layer(int layer) override { return layer == 3; }
    bool tun_builder_set_remote_address(const std::string &, bool) override { return true; }
    bool tun_builder_set_session_name(const std::string &) override { return true; }
    bool tun_builder_add_address(const std::string &a, int prefix, const std::string &, bool, bool) override {
        return call(3, a, prefix) == 1;
    }
    bool tun_builder_add_route(const std::string &a, int prefix, int, bool) override {
        return call(4, a, prefix) == 1;
    }
    bool tun_builder_exclude_route(const std::string &a, int prefix, int, bool) override {
        return call(11, a, prefix) == 1;
    }
    bool tun_builder_reroute_gw(bool ipv4, bool ipv6, unsigned int) override {
        return (!ipv4 || call(4, "0.0.0.0") == 1) && (!ipv6 || call(4, "::") == 1);
    }
    bool tun_builder_set_dns_options(const openvpn::DnsOptions &dns) override {
        using Server = openvpn::DnsServer;
        for (const auto &[priority, server] : dns.servers) {
            if (server.transport == Server::Transport::HTTPS || server.transport == Server::Transport::TLS
                || server.dnssec == Server::Security::Yes || !server.domains.empty()) return false;
            for (const auto &a : server.addresses) {
                if ((a.port && a.port != 53) || call(5, a.address) != 1) return false;
            }
        }
        return true;
    }
    bool tun_builder_set_mtu(int mtu) override { return call(6, "", mtu) == 1; }
    int tun_builder_establish() override { return call(7); }
};
}

extern "C" JNIEXPORT jint JNICALL Java_com_ipvio_stream_OpenVpnNative_validate(
    JNIEnv *env, jobject, jbyteArray text) {
    try {
        api::OpenVPNClientHelper helper;
        auto eval = helper.eval_config(config(bytes(env, text)));
        if (eval.privateKeyPasswordRequired || !eval.staticChallenge.empty()) return -2;
        if (eval.error) return -1;
        return eval.autologin ? 0 : 1;
    } catch (...) { return -1; }
}

extern "C" JNIEXPORT void JNICALL Java_com_ipvio_stream_OpenVpnNative_runTunnel(
    JNIEnv *env, jobject, jobject service, jbyteArray text, jbyteArray user, jbyteArray pass) {
    try {
        Client client(env, service);
        auto eval = client.eval_config(config(bytes(env, text)));
        if (eval.error) return;
        if (!eval.autologin) {
            api::ProvideCreds creds;
            creds.username = bytes(env, user);
            creds.password = bytes(env, pass);
            if (client.provide_creds(creds).error) return;
        }
        client.connect();
    } catch (...) { /* The service reports a failed connection without leaking details. */ }
}
