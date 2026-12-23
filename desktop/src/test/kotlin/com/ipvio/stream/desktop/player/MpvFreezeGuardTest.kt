/*
 * Cases ported from VesperTV (https://github.com/NoXqc/VesperTV), test/mpv_freeze_guard_test.dart.
 * Copyright (C) 2026 VesperTV contributors. SPDX-License-Identifier: GPL-3.0-only
 */
package com.ipvio.stream.desktop.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MpvFreezeGuardTest {
    /** mpv as the freeze guard reads it (null = not reported). */
    private class Mpv {
        var pos: Double? = 100.0
        var height = 1080
        var cache = 15.0
        var pausedForCache = false
        var coreIdle = false
        var fwBytes = 4L shl 20
        var fps = 25.0
        var fails = false
        val reads = ArrayList<String>()

        fun read(name: String): String? {
            reads.add(name)
            check(!fails) { "player gone" }
            return when (name) {
                "time-pos" -> pos?.toString()
                "video-params/h" -> if (height > 0) "$height" else null
                "demuxer-cache-duration" -> "$cache"
                "paused-for-cache" -> if (pausedForCache) "yes" else "no"
                "core-idle" -> if (coreIdle) "yes" else "no"
                "demuxer-cache-state" -> """{"fw-bytes":$fwBytes,"underrun":$pausedForCache}"""
                "estimated-vf-fps" -> "$fps"
                else -> null
            }
        }
    }

    private val mpv = Mpv()
    private val clock = FakeClock()
    private var playing = true
    private var buffering = false
    private var key = "1"
    private var watched = true
    private val actions = ArrayList<String>()
    private val stopped = ArrayList<String>()
    private val lines = ArrayList<String>()

    private fun guard(noData: Boolean = false) = MpvFreezeGuard(
        target = { if (watched) FreezeTarget(key, "ch-1", playing, buffering) else null },
        read = mpv::read,
        nudge = { actions.add("nudge") },
        reload = { actions.add("reload") },
        noData = if (noData) ({ stopped.add("stopped"); Unit }) else null,
        onLoop = { actions.add("told") },
        clock = clock,
        log = { lines.add(it) },
    )

    private val guard = guard()

    private fun MpvFreezeGuard.poll(moving: Boolean = false) {
        clock.advance(1000)
        if (moving) mpv.pos = (mpv.pos ?: 0.0) + 1
        tick()
    }

    private fun MpvFreezeGuard.playFor(seconds: Int) = repeat(seconds) { poll(moving = true) }

    private fun MpvFreezeGuard.stuckFor(seconds: Int) = repeat(seconds) { poll() }

    @Test
    fun stuckWithDataCachedPauseAndPlayThenOneReload() {
        guard.playFor(3)
        guard.stuckFor(2)
        assertTrue(actions.isEmpty())
        guard.poll()
        assertEquals(listOf("nudge"), actions)
        guard.stuckFor(2)
        assertEquals(listOf("nudge"), actions)
        guard.poll()
        assertEquals(listOf("nudge", "reload"), actions)
        guard.stuckFor(8)
        assertEquals(listOf("nudge", "reload"), actions)
    }

    @Test
    fun aSilentSoundTrackFreezesWithoutMpvNoticing() {
        guard.playFor(5)
        repeat(6) {
            mpv.cache += 1
            mpv.fwBytes += 200 * 1024
            guard.poll()
        }
        assertEquals(listOf("nudge", "reload"), actions)
        assertEquals(1, lines.count { it.contains("reloading (1 of 2)") })
    }

    @Test
    fun pauseAndPlayThatHelpsNeedsNoReload() {
        guard.playFor(3)
        guard.stuckFor(3)
        assertEquals(listOf("nudge"), actions)
        guard.playFor(5)
        guard.stuckFor(3)
        assertEquals(listOf("nudge", "nudge"), actions)
    }

    @Test
    fun freezingAtEvenStepsMeansTheProviderLoopsAndItIsSaidOnce() {
        repeat(12) {
            guard.playFor(16)
            guard.stuckFor(3)
        }
        assertEquals(12, actions.count { it == "nudge" })
        assertEquals(1, actions.count { it == "told" })
        assertEquals(3, actions.indexOf("told"))
    }

    @Test
    fun neverWhilePausedWaitingRestartingShortOfDataOrWithoutVideo() {
        guard.playFor(3)
        playing = false
        guard.stuckFor(5)
        playing = true
        buffering = true
        guard.stuckFor(5)
        buffering = false
        mpv.pausedForCache = true
        guard.stuckFor(5)
        mpv.pausedForCache = false
        mpv.coreIdle = true
        guard.stuckFor(5)
        mpv.coreIdle = false
        mpv.cache = 0.4
        mpv.fwBytes = 0
        guard.stuckFor(5)
        mpv.cache = 15.0
        mpv.height = 0
        guard.stuckFor(5)
        mpv.height = 1080
        watched = false
        guard.stuckFor(5)
        assertTrue(actions.isEmpty())
        assertTrue(lines.any { it.contains("while mpv waits for data") })
    }

    @Test
    fun notBeforeTheFirstPictureAndANewOpenStartsOver() {
        guard.stuckFor(6)
        assertTrue("no frame yet", actions.isEmpty())
        mpv.height = 0
        guard.playFor(3)
        mpv.height = 1080
        guard.stuckFor(6)
        assertTrue("sound only so far", actions.isEmpty())
        guard.playFor(3)
        key = "2"
        guard.stuckFor(6)
        assertTrue("the new open showed nothing yet", actions.isEmpty())
    }

    @Test
    fun aPictureSlowerThanOneFrameASecondIsNoFreeze() {
        guard.playFor(3)
        mpv.fps = 0.2
        guard.stuckFor(8)
        assertTrue(actions.isEmpty())
    }

    @Test
    fun aTimestampJumpBackCountsAsANewPicture() {
        guard.playFor(3)
        guard.stuckFor(2)
        mpv.pos = 1.4
        guard.poll()
        guard.stuckFor(2)
        assertTrue(actions.isEmpty())
    }

    @Test
    fun atMostTwoReloadsInFiveMinutes() {
        fun freeze() {
            guard.playFor(2)
            guard.stuckFor(6)
        }
        freeze()
        freeze()
        freeze()
        assertEquals(2, actions.count { it == "reload" })
        assertEquals(3, actions.count { it == "nudge" })
        assertTrue(lines.any { it.contains("2 reloads in 5 min already") })
        clock.advance(6 * 60_000)
        freeze()
        assertEquals(3, actions.count { it == "reload" })
    }

    @Test
    fun stuckWaitingWhileDataKeepsComingReloadsOnce() {
        guard.playFor(3)
        mpv.cache = 0.2
        mpv.pausedForCache = true
        mpv.coreIdle = true
        buffering = true
        repeat(9) {
            mpv.fwBytes += 300 * 1024
            guard.poll()
        }
        assertTrue(actions.isEmpty())
        mpv.fwBytes += 300 * 1024
        guard.poll()
        assertEquals(listOf("reload"), actions)
        assertTrue(lines.last().contains("KB arrived"))
        repeat(20) {
            mpv.fwBytes += 300 * 1024
            guard.poll()
        }
        assertEquals(listOf("reload"), actions)
    }

    @Test
    fun noPictureAndNoDataIsLeftToTheReconnect() {
        guard.playFor(3)
        mpv.cache = 0.0
        mpv.pausedForCache = true
        buffering = true
        guard.stuckFor(25)
        assertTrue(actions.isEmpty())
        assertTrue(lines.any { it.contains("left to the reconnect") })
    }

    @Test
    fun aStreamThatStoppedComingReconnectsAfterEightSeconds() {
        val guard = guard(noData = true)
        guard.playFor(3)
        mpv.cache = 0.0
        mpv.pausedForCache = true
        mpv.coreIdle = true
        buffering = true
        repeat(7) {
            mpv.fwBytes += 3 * 1024
            guard.poll()
        }
        assertTrue(stopped.isEmpty())
        guard.poll()
        assertEquals(1, stopped.size)
        assertTrue(actions.isEmpty())
    }

    @Test
    fun dataStillComingIsNoStoppedStream() {
        val guard = guard(noData = true)
        guard.playFor(3)
        mpv.cache = 0.2
        mpv.pausedForCache = true
        buffering = true
        repeat(9) {
            mpv.fwBytes += 300 * 1024
            guard.poll()
        }
        assertTrue(stopped.isEmpty())
    }

    @Test
    fun aSlowStartIsNeverAStoppedStream() {
        val guard = guard(noData = true)
        mpv.pos = null
        mpv.cache = 0.0
        mpv.pausedForCache = true
        buffering = true
        guard.stuckFor(20)
        assertTrue(stopped.isEmpty())
    }

    @Test
    fun whileItPlaysOnePropertyASecondIsRead() {
        guard.playFor(3)
        mpv.reads.clear()
        guard.playFor(5)
        assertEquals(List(5) { "time-pos" }, mpv.reads)
    }

    @Test
    fun failingPropertiesDoNothing() {
        guard.playFor(3)
        mpv.fails = true
        guard.stuckFor(10)
        assertTrue(actions.isEmpty())
    }

    @Test
    fun theLogNamesTheTagAndNoAddress() {
        guard.playFor(3)
        guard.stuckFor(12)
        assertTrue(lines.isNotEmpty())
        assertTrue(lines.all { it.startsWith("LiveFreeze: ") && it.contains("ch-1") })
        assertFalse(lines.any { it.contains("://") })
    }

    @Test
    fun forwardBytesAreReadFromTheCacheState() {
        assertEquals(1234L, MpvFreezeGuard.cacheForwardBytes("""{"eof":false,"fw-bytes":1234,"underrun":true}"""))
        assertEquals(null, MpvFreezeGuard.cacheForwardBytes(""))
    }
}
