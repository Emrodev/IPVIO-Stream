package com.ipvio.stream

/** Local profiles only. Core performs the final syntax and certificate checks. */
internal object OpenVpnLogic {
    const val LIMIT = 256 * 1024
    private val forbidden = setOf("up", "down", "plugin", "script-security", "route-up", "route-pre-down",
        "management", "log", "log-append", "writepid", "askpass", "config", "pkcs12", "http-proxy-user-pass",
        "peer-fingerprint", "client-cert-not-required")
    private val inlineOnly = setOf("ca", "cert", "key", "tls-auth", "tls-crypt", "tls-crypt-v2", "crl-verify", "extra-certs")

    const val TOO_LARGE = "Choose one .ovpn file up to 256 KiB."
    const val COMPRESSION = "This profile needs unsupported compression. Download a profile without compression."
    const val INLINE = "Download a single .ovpn with certificates and keys included. Separate files are unsupported."
    const val TUN = "Choose a routed TUN profile. TAP bridging is unsupported."
    const val PROTOCOL = "Choose OpenVPN UDP or TCP client mode."
    const val INVALID = "Invalid OpenVPN file. Download a new Android .ovpn from your provider."
    const val AUTH = "Use a profile with a username and password prompt or an unlocked inline client key."
    private val protocols = setOf("udp", "udp4", "udp6", "tcp", "tcp4", "tcp6", "tcp-client", "tcp4-client", "tcp6-client")
    class Profile(val host: String, val config: String, val adjusted: Boolean)
    sealed interface Result
    class Ready(val profile: Profile) : Result
    class Rejected(val reason: String) : Result

    fun server(text: String) = (inspect(text) as? Ready)?.profile?.host

    fun inspect(text: String): Result {
        if (text.length > LIMIT || text.toByteArray().size > LIMIT) return Rejected(TOO_LARGE)
        if (text.isBlank() || '\u0000' in text) return Rejected(INVALID)
        val lines = text.removePrefix("\uFEFF").lines().toMutableList()
        var adjusted = false
        var host: String? = null
        var verify = false
        var trust = false
        var block: String? = null
        var cert = false
        var key = false
        for ((index, raw) in lines.withIndex()) {
            val line = raw.trim()
            if (block != null) {
                if (line == "</$block>") block = null
                continue
            }
            if (line.isEmpty() || line.first() in "#;") continue
            if (line == "<connection>" || line == "</connection>") continue
            if (line.startsWith("<")) {
                block = line.removePrefix("<").removeSuffix(">")
                if (block == "auth-user-pass") return Rejected(AUTH)
                if (block !in inlineOnly) return Rejected(INLINE)
                if (block == "ca") trust = true
                if (block == "cert") cert = true
                if (block == "key") key = true
                continue
            }
            val args = line.split(Regex("\\s+")).takeWhile { !it.startsWith("#") && !it.startsWith(";") }
            val directive = args.first().removePrefix("--")
            if (directive in inlineOnly || directive == "pkcs12") return Rejected(INLINE)
            if (directive == "askpass" || directive == "static-challenge") return Rejected(AUTH)
            if (directive == "peer-fingerprint") return Rejected("Choose an OpenVPN profile with an inline CA instead of certificate fingerprints.")
            if (directive in forbidden) return Rejected("Unsupported OpenVPN option. Choose a standard Android profile without scripts or plugins.")
            when (directive) {
                "auth-user-pass" -> if (args.size != 1) return Rejected(AUTH)
                "proto" -> if (args.getOrNull(1) !in protocols) return Rejected(PROTOCOL)
                "dev-type" -> if (args.getOrNull(1) != "tun") return Rejected(TUN)
                "compress" -> when {
                    args.size == 1 -> {
                        // A bare flag requests old framing. Never enable compression to work around it.
                        lines[index] = ""
                        adjusted = true
                    }
                    args.size != 2 || args[1] !in setOf("stub", "stub-v2", "lzo-stub") -> return Rejected(COMPRESSION)
                }
                "comp-lzo" -> if (args.size != 2 || args[1] != "no") return Rejected(COMPRESSION)
                "remote" -> {
                    if (args.size >= 4 && args[3] !in protocols) return Rejected(PROTOCOL)
                    val remote = args.getOrNull(1)?.trim('"') ?: return Rejected(INVALID)
                    if (!remote.matches(Regex("[a-zA-Z0-9._:-]{1,253}"))) return Rejected(INVALID)
                    if (host == null) host = remote
                }
                "remote-cert-tls" -> if (args.getOrNull(1) == "server") verify = true
                "verify-x509-name" -> if (args.size > 1) verify = true
                "dev" -> if (args.getOrNull(1)?.startsWith("tun") != true) return Rejected(TUN)
            }
        }
        if (block != null || cert != key || !trust) return Rejected(INLINE)
        if (!verify) return Rejected("Choose a provider profile with remote-cert-tls server or verify-x509-name.")
        if (host == null) return Rejected("Missing VPN server. Choose a profile with a remote address.")
        return Ready(Profile(host, if (adjusted) lines.joinToString("\n") else text.removePrefix("\uFEFF"), adjusted))
    }
}
