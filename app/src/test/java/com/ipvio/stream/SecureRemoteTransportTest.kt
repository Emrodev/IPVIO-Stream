package com.ipvio.stream

import org.junit.Assert.*
import org.junit.Test

class SecureRemoteTransportTest {
    @Test fun pairingQrRoundTripsOnlyLanEndpointsAndCompleteSecrets() {
        val pin = ByteArray(32) { it.toByte() }
        val pairing = requireNotNull(RemotePairing.create("192.168.10.2", 45321, pin))
        assertTrue(pairing.qr().toByteArray().size <= QrCode.maxBytes())
        val parsed = requireNotNull(RemotePairing.parse(pairing.qr()))
        assertEquals("192.168.10.2", parsed.address.hostAddress)
        assertEquals(45321, parsed.port)
        assertArrayEquals(pin, parsed.pin)
        assertArrayEquals(pairing.token, parsed.token)
        assertFalse(pairing.token.contentEquals(requireNotNull(RemotePairing.create("192.168.10.2", 45321, pin)).token))

        for (invalid in listOf(
            pairing.qr().replace("192.168.10.2", "8.8.8.8"),
            pairing.qr().replace("192.168.10.2", "localhost"),
            pairing.qr().replace("192.168.10.2", "192.168.010.2"),
            pairing.qr().replace("45321", "443"),
            pairing.qr().replace("remote:1", "remote:2"),
            pairing.qr().dropLast(1),
        )) assertNull(RemotePairing.parse(invalid))
    }
}
