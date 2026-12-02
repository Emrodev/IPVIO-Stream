package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LiveRecoveryTest {
    @Test fun unchangedFrameCounterTriggersRecoveryAfterTenSeconds() {
        val watchdog = LiveVideoWatchdog()
        assertFalse(watchdog.stalled(1_000, 42))
        assertFalse(watchdog.stalled(10_999, 42))
        assertTrue(watchdog.stalled(11_000, 42))
        assertFalse(watchdog.stalled(11_001, 42))
    }

    @Test fun advancingFramesAndDecoderChangesResetTheWatchdog() {
        val watchdog = LiveVideoWatchdog()
        assertFalse(watchdog.stalled(0, 100))
        assertFalse(watchdog.stalled(10_000, 145))
        assertFalse(watchdog.stalled(19_999, 145))
        assertFalse(watchdog.stalled(20_000, 2))
        assertTrue(watchdog.stalled(30_000, 2))
    }

    @Test fun pausedPlaybackAndUnavailableCountersDoNotTriggerRecovery() {
        val watchdog = LiveVideoWatchdog()
        assertFalse(watchdog.stalled(0, 12))
        assertFalse(watchdog.stalled(15_000, null))
        assertFalse(watchdog.stalled(20_000, 12))
        watchdog.reset()
        assertFalse(watchdog.stalled(30_000, 12))
        assertFalse(watchdog.stalled(35_000, 0))
        assertFalse(watchdog.stalled(45_000, 0))
    }

    @Test fun liveRetriesAreQuickAndReturnImmediatelyToTheLiveWindow() {
        assertEquals(250L, liveRetryDelayMs(1, false))
        assertEquals(1_000L, liveRetryDelayMs(2, false))
        assertEquals(3_000L, liveRetryDelayMs(3, false))
        assertEquals(10_000L, liveRetryDelayMs(40, false))
        assertEquals(0L, liveRetryDelayMs(40, true))
    }
}
