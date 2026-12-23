package com.ipvio.stream.desktop.remote

import com.ipvio.stream.desktop.remote.LanAddress.Card
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LanAddressTest {
    private val hyperV = Card("eth7 Hyper-V Virtual Ethernet Adapter", "172.29.64.1")
    private val wifi = Card("wlan0 Intel(R) Wi-Fi 6 AX201", "192.168.1.20")
    private val cable = Card("eth0 Realtek PCIe GbE Family Controller", "192.168.1.30")
    private val vpn = Card("eth3 TAP-Windows Adapter V9", "10.8.0.2")

    @Test fun `virtual cards are passed over`() {
        assertEquals("192.168.1.20", LanAddress.choose("192.168.1.20", listOf(hyperV, wifi)))
        assertEquals("192.168.1.20", LanAddress.choose(null, listOf(hyperV, wifi)))
    }

    @Test fun `of two real cards the one with the default route wins`() {
        assertEquals("192.168.1.30", LanAddress.choose("192.168.1.30", listOf(wifi, cable)))
    }

    @Test fun `a VPN that takes the default route does not hide the home network`() {
        assertEquals("192.168.1.20", LanAddress.choose("10.8.0.2", listOf(vpn, wifi)))
    }

    @Test fun `with virtual cards only one of them is better than nothing`() {
        assertEquals("172.29.64.1", LanAddress.choose(null, listOf(hyperV)))
        assertNull(LanAddress.choose(null, emptyList()))
    }
}
