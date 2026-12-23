package com.ipvio.stream.desktop.player.live

import org.junit.Assert.assertEquals
import org.junit.Test

class TimeshiftRulesTest {
    @Test
    fun theBufferRunsWithTheSettingAndForARecording() {
        assertEquals(true, TimeshiftRules.wanted(setting = true, tappable = true, recording = false))
        assertEquals(false, TimeshiftRules.wanted(setting = true, tappable = false, recording = false))
        assertEquals(false, TimeshiftRules.wanted(setting = false, tappable = true, recording = false))
        assertEquals(true, TimeshiftRules.wanted(setting = false, tappable = true, recording = true))
    }

    @Test
    fun aJumpStaysInsideTheBufferAndSnapsToLive() {
        assertEquals(50_000L, TimeshiftRules.target(positionMs = 60_000, deltaMs = -10_000, oldestMs = 0, nowMs = 62_000))
        // Not before the oldest data
        assertEquals(20_000L, TimeshiftRules.target(25_000, -10_000, oldestMs = 20_000, nowMs = 62_000))
        // Forward to less than three seconds behind: live
        assertEquals(null, TimeshiftRules.target(50_000, 10_000, 0, 62_000))
        assertEquals(58_000L, TimeshiftRules.target(48_000, 10_000, 0, 62_000))
        // A buffer of one second only: nothing to wind
        assertEquals(null, TimeshiftRules.target(500, -10_000, 0, 1_000))
    }

    @Test
    fun liveIsTwoSecondsBehindButNeverBeforeTheBuffer() {
        assertEquals(60_000L, TimeshiftRules.liveMs(oldestMs = 0, nowMs = 62_000))
        assertEquals(61_000L, TimeshiftRules.liveMs(oldestMs = 61_000, nowMs = 62_000))
    }

    @Test
    fun onlySmallStepsForwardCountAsWatched() {
        val clock = PlayedClock()
        listOf(100L, 600L, 1_100L).forEach(clock::sample)
        assertEquals(1_000L, clock.playedMs)
        // The time stamps jump after a reconnect of the provider, forward or back: not watched
        listOf(900_000L, 900_500L, 200L, 700L).forEach(clock::sample)
        assertEquals(2_000L, clock.playedMs)
        clock.reset()
        clock.sample(5_000)
        assertEquals(0L, clock.playedMs)
    }
}
