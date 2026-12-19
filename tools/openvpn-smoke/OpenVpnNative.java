package com.ipvio.stream;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;

/** Host JNI contract test. A local socket stands in for Android's TUN descriptor. */
public class OpenVpnNative {
    native int validate(byte[] config);
    native void runTunnel(Object service, byte[] config, byte[] user, byte[] password);
    native int localPair();

    private boolean connected, address, route, dns, protect, disconnected, compressionError;
    private int ticks;

    public int tunnelAction(int action, String host, int value) {
        switch (action) {
            case 0: return connected || ++ticks > 32 ? -1 : 1;
            case 1: protect = value >= 0; break;
            case 3: address |= host.equals("10.77.0.2") && value == 24; break;
            case 4: route |= host.equals("10.77.0.0") && value == 24; break;
            case 5: dns |= host.equals("10.77.0.1"); break;
            case 7: return localPair();
            case 8: connected = true; break;
            case 9: disconnected = true; break;
            case 12: compressionError = true; break;
        }
        return 1;
    }

    private static String inline(String tag, String file) throws Exception {
        return "<" + tag + ">\n" + Files.readString(Path.of(file)) + "</" + tag + ">\n";
    }

    public static void main(String[] args) throws Exception {
        System.load(args[0]);
        System.load(Path.of("fixture.dylib").toAbsolutePath().toString());
        String test = args[1];
        OpenVpnNative client = new OpenVpnNative();
        String config = "client\nproto " + (test.equals("tcp") ? "tcp-client" : "udp") +
            "\nremote 127.0.0.1 " + args[2] + "\ndev tun\nremote-cert-tls server\n" +
            (test.equals("wrongname") ? "verify-x509-name other name\n" : "") +
            (test.equals("rightname") ? "verify-x509-name server name\n" : "") +
            inline("ca", test.equals("wrongca") ? "other.pem" : "ca.pem") +
            inline("cert", "client.pem") + inline("key", "client.key");
        byte[] profile = config.getBytes(StandardCharsets.UTF_8);
        if (client.validate(profile) != 0 || client.validate(new byte[0]) >= 0 ||
            client.validate((config + "auth-user-pass\n").getBytes(StandardCharsets.UTF_8)) != 1)
            throw new AssertionError("Profile validation failed");
        client.runTunnel(client, profile, new byte[0], new byte[0]);
        if (!client.protect) throw new AssertionError("Missing socket protection callback");
        if (test.startsWith("reject")) {
            if (client.connected || client.address || !client.compressionError)
                throw new AssertionError("Expected compression rejection before TUN creation");
        } else if (test.startsWith("wrong")) {
            if (client.connected || client.address || !client.disconnected || client.ticks > 32)
                throw new AssertionError("Expected certificate rejection before TUN creation");
        } else if (client.compressionError || !(client.connected && client.address && client.route && client.dns)) {
            throw new AssertionError("Missing connection or tunnel parameters");
        }
        System.out.println(test + " passed");
    }
}
