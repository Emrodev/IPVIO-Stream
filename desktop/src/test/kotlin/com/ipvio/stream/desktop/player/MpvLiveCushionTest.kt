/*
 * Cases ported from VesperTV (https://github.com/NoXqc/VesperTV), test/mpv_live_cushion_test.dart.
 * Copyright (C) 2026 VesperTV contributors. SPDX-License-Identifier: GPL-3.0-only
 */
package com.ipvio.stream.desktop.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MpvLiveCushionTest {
    private val engine = FakeMpvEngine().apply {
        properties["pause"] = "no"
        properties["paused-for-cache"] = "no"
    }
    private val log = ArrayList<String>()
    private val cushion = MpvLiveCushion(engine) { log.add(it) }

    private fun buffered(seconds: Double) {
        engine.properties["demuxer-cache-duration"] = seconds.toString()
    }

    @Test
    fun aLowBufferPlaysSlowerUntilAWholeMinuteWasGood() {
        cushion.start(true)
        buffered(12.0)
        cushion.tick()
        assertFalse(cushion.slow)
        buffered(1.0)
        cushion.tick()
        assertTrue(cushion.slow)
        assertEquals(listOf("speed=0.96"), engine.writes)
        assertTrue(log.single().contains("plays at 96 %"))
        buffered(4.0)
        repeat(59) { cushion.tick() }
        assertTrue(cushion.slow)
        cushion.tick()
        assertFalse(cushion.slow)
        assertEquals("speed=1", engine.writes.last())
    }

    @Test
    fun aStallCountsAsEmptyAndAPauseIsNotSampled() {
        cushion.start(true)
        engine.properties["pause"] = "yes"
        buffered(0.0)
        cushion.tick()
        assertFalse(cushion.slow)
        engine.properties["pause"] = "no"
        engine.properties["paused-for-cache"] = "yes"
        buffered(9.0)
        cushion.tick()
        assertTrue(cushion.slow)
        assertTrue(log.single().contains("stalled"))
    }

    @Test
    fun offPassthroughAndANewChannelLeaveTheSpeedAlone() {
        cushion.start(false)
        buffered(0.5)
        cushion.tick()
        assertTrue(engine.writes.isEmpty())
        cushion.start(true)
        engine.properties["audio-spdif"] = "ac3,eac3"
        cushion.tick()
        assertTrue(engine.writes.isEmpty())
        engine.properties.remove("audio-spdif")
        cushion.tick()
        assertTrue(cushion.slow)
        cushion.start(true)
        assertFalse(cushion.slow)
        assertEquals("speed=1", engine.writes.last())
    }

    @Test
    fun onlyLiveWithABufferLevelAboveNormal() {
        assertFalse(MpvLiveCushion.wanted(live = false, bufferMode = 3, bufferLearned = 0))
        assertFalse(MpvLiveCushion.wanted(live = true, bufferMode = 1, bufferLearned = 2))
        assertFalse(MpvLiveCushion.wanted(live = true, bufferMode = 0, bufferLearned = 0))
        assertTrue(MpvLiveCushion.wanted(live = true, bufferMode = 0, bufferLearned = 1))
        assertTrue(MpvLiveCushion.wanted(live = true, bufferMode = 2, bufferLearned = 0))
    }
}
