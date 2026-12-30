package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VpnKillSwitchLogicTest {
    @Test fun blockedOnlyWithSwitchAndConfigurationAndNoTunnel() {
        for (on in listOf(false, true)) for (stored in listOf(false, true)) for (up in listOf(false, true)) for (lifted in listOf(false, true)) {
            assertEquals(on && stored && !up && !lifted, VpnLogic.blocked(on, stored, up, lifted))
        }
    }

    @Test fun privateNumbersAndTheDeviceItselfStayReachable() {
        for (h in listOf("localhost", "127.0.0.1", "10.0.0.5", "172.16.0.1", "172.31.255.255", "192.168.1.20", "169.254.3.4",
            "::1", "[::1]", "fe80::1%wlan0", "fd12:3456::1", "fc00::1", "::ffff:192.168.0.2")) assertTrue(h, VpnLogic.localHost(h))
    }

    @Test fun namesAndPublicAddressesAreNotLocal() {
        for (h in listOf(null, "", "example.com", "nas.local", "192.168.1.example.com", "8.8.8.8", "172.32.0.1", "100.64.0.1",
            "239.1.2.3", "010.0.0.1", "192.168.1", "3232235777", "2001:4860:4860::8888", "::ffff:8.8.8.8", "face.de", "a:b")) {
            assertFalse(h.toString(), VpnLogic.localHost(h))
        }
    }

    @Test fun sourcesOnTheDeviceAreNoNetwork() {
        for (s in listOf(null, "", "file", "content", "asset", "data", "rawresource", "android.resource", "tap", "FILE")) {
            assertFalse(s.toString(), VpnLogic.networkScheme(s))
        }
        for (s in listOf("http", "https", "udp", "rtp", "rtsp", "rtmp", "ftp")) assertTrue(s, VpnLogic.networkScheme(s))
    }

    @Test fun windowOfTheBlockedAppComesBeforeTheWarning() {
        val gone = VpnLogic.Warning.GONE
        assertEquals(VpnLogic.Window.BLOCKED, VpnLogic.window(true, false, false, gone))
        assertEquals(VpnLogic.Window.BLOCKED, VpnLogic.window(true, false, false, null))
        assertEquals(VpnLogic.Window.NONE, VpnLogic.window(true, true, false, null))
        assertEquals(VpnLogic.Window.NONE, VpnLogic.window(true, false, true, gone))
        assertEquals(VpnLogic.Window.WARNING, VpnLogic.window(false, false, false, gone))
        assertEquals(VpnLogic.Window.NONE, VpnLogic.window(false, false, false, null))
    }
}
