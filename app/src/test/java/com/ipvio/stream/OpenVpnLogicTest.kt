package com.ipvio.stream

import org.junit.Assert.*
import org.junit.Test

class OpenVpnLogicTest {
    private val sample = """
        client
        dev tun
        proto udp
        remote vpn.example.test 1194
        remote-cert-tls server
        auth-user-pass
        <ca>
        fixture
        </ca>
    """.trimIndent()

    @Test fun acceptsSelfContainedTunBeforeCoreValidation() {
        assertEquals("vpn.example.test", OpenVpnLogic.server(sample))
        assertEquals("vpn.example.test", OpenVpnLogic.server(sample.replace("udp","tcp-client") + "\n<cert>\na\n</cert>\n<key>\nb\n</key>"))
        assertEquals("2001:db8::1", OpenVpnLogic.server(sample.replace("vpn.example.test", "2001:db8::1")))
    }

    @Test fun rejectsMissingTrustScriptsFilesAndOversizeProfiles() {
        for (invalid in listOf(sample.substringBefore("<ca>"), sample.replace("remote-cert-tls server",""),
            sample.replace("dev tun", "dev tap"), sample.replace("auth-user-pass", "auth-user-pass logins.txt"),
            sample + "\npeer-fingerprint AA:BB", sample + "\nclient-cert-not-required",
            sample + "\nup script", sample + "\ncert private.pem", sample + "\n<key>\nsecret",
            sample + "\n#" + "é".repeat(OpenVpnLogic.LIMIT / 2), sample.replace("vpn.example.test", "u:p@vpn.example.test"))) {
            assertNull(OpenVpnLogic.server(invalid))
        }
    }

    @Test fun bareCompressionIsRemovedWithoutChangingCertificatesOrCrypto() {
        val raw = sample.replace("fixture", "compress") + "\ncipher aes-128-cbc\nauth sha1\ncompress # optional\ndisable-occ"
        val profile = (OpenVpnLogic.inspect(raw) as OpenVpnLogic.Ready).profile
        assertTrue(profile.adjusted)
        assertEquals(raw.replace("compress # optional", ""), profile.config)
        assertFalse((OpenVpnLogic.inspect(profile.config) as OpenVpnLogic.Ready).profile.adjusted)
    }

    @Test fun guidanceIdentifiesTheUnsupportedOption() {
        for ((directive, reason) in listOf(
            "compress lz4" to OpenVpnLogic.COMPRESSION, "comp-lzo yes" to OpenVpnLogic.COMPRESSION,
            "dev-type tap" to OpenVpnLogic.TUN, "proto tcp-server" to OpenVpnLogic.PROTOCOL,
            "remote vpn.test 443 sctp" to OpenVpnLogic.PROTOCOL, "auth-user-pass secrets" to OpenVpnLogic.AUTH,
            "ca external.crt" to OpenVpnLogic.INLINE, "static-challenge challenge 0" to OpenVpnLogic.AUTH
        )) assertEquals(reason, (OpenVpnLogic.inspect(sample + "\n" + directive) as OpenVpnLogic.Rejected).reason)
        for (option in listOf("compress stub-v2", "compress stub", "compress lzo-stub", "comp-lzo no")) {
            val text = sample + "\n" + option
            assertEquals(text, (OpenVpnLogic.inspect(text) as OpenVpnLogic.Ready).profile.config)
        }
        for (option in listOf("comp-lzo", "comp-lzo adaptive", "compress lzo", "compress lz4-v2"))
            assertNull(OpenVpnLogic.server(sample + "\n" + option))
    }
}
