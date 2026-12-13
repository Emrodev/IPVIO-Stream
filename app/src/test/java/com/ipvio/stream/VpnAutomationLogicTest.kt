package com.ipvio.stream

import org.junit.Assert.*
import org.junit.Test

class VpnAutomationLogicTest {
    @Test fun launchNeedsOptInProfileAndAnyRequiredLogin() {
        for (bits in 0..15) {
            val result = VpnAutomationLogic.canLaunch(bits and 1 != 0, bits and 2 != 0,
                bits and 4 != 0, bits and 8 != 0)
            assertEquals(bits in listOf(3, 11, 15), result)
        }
    }

    @Test fun onlyUnexpectedDropsCanRetry() {
        assertNull(VpnAutomationLogic.retryDelay(false, true, false, false, 0))
        assertNull(VpnAutomationLogic.retryDelay(true, false, false, false, 0))
        assertNull(VpnAutomationLogic.retryDelay(true, true, true, false, 0))
        assertNull(VpnAutomationLogic.retryDelay(true, true, false, true, 0))
        assertEquals(listOf(2000L, 5000L, 15000L, null), (0..3).map {
            VpnAutomationLogic.retryDelay(true, true, false, false, it)
        })
    }

    @Test fun stableConnectionRestoresBudgetForNextDrop() {
        assertEquals(2, VpnAutomationLogic.attemptsAfterTunnel(2, 0, 60_000))
        assertEquals(2, VpnAutomationLogic.attemptsAfterTunnel(2, 1_000, 30_999))
        assertEquals(0, VpnAutomationLogic.attemptsAfterTunnel(2, 1_000, 31_000))
    }
}
