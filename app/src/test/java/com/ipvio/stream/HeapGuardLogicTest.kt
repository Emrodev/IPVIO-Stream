package com.ipvio.stream

import com.ipvio.stream.HeapGuardLogic.Step
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HeapGuardLogicTest {
    private val max = 200_000_000L
    private val low = 100_000_000L      // 50 %
    private val high = 180_000_000L     // 90 %: above PARSE_LIMIT, below HARD
    private val top = 195_000_000L      // 97.5 %: above HARD

    private fun step(used: Long, sinceGc: Int) = HeapGuardLogic.step(used, max, HeapGuardLogic.PARSE_LIMIT, sinceGc)

    @Test
    fun belowTheLimitIsOk() {
        assertEquals(Step.OK, step(low, HeapGuardLogic.GC_EVERY))
        assertEquals(Step.OK, step(low, 0))
    }

    @Test
    fun exactlyAtTheLimitIsNotTight() {
        assertFalse(HeapGuardLogic.tight(170_000_000L, max, 0.85))
        assertTrue(HeapGuardLogic.tight(170_000_001L, max, 0.85))
    }

    @Test
    fun unknownMaximumIsNeverTight() {
        assertFalse(HeapGuardLogic.tight(top, 0L, 0.85))
        assertEquals(Step.OK, HeapGuardLogic.step(top, 0L, 0.85, HeapGuardLogic.GC_EVERY))
    }

    @Test
    fun firstTightCheckCollects() {
        assertEquals(Step.COLLECT, step(high, HeapGuardLogic.GC_EVERY))
    }

    @Test
    fun whileTightItCollectsAtMostEveryFewChecks() {
        var sinceGc = HeapGuardLogic.GC_EVERY
        val steps = (1..12).map { step(high, sinceGc).also { s -> sinceGc = HeapGuardLogic.after(s, sinceGc) } }
        val expected = listOf(Step.COLLECT) + List(5) { Step.SKIP } + Step.COLLECT + List(5) { Step.SKIP }
        assertEquals(expected, steps)
    }

    @Test
    fun aboveTheHardCeilingEveryCheckCollects() {
        for (sinceGc in 0..HeapGuardLogic.GC_EVERY) assertEquals(Step.COLLECT, step(top, sinceGc))
    }

    @Test
    fun counterIsKeptWhileTheHeapIsBelowTheLimit() {
        assertEquals(2, HeapGuardLogic.after(Step.OK, 2))
        assertEquals(3, HeapGuardLogic.after(Step.SKIP, 2))
        assertEquals(0, HeapGuardLogic.after(Step.COLLECT, 2))
    }

    @Test
    fun stopLineNamesTheNumbers() {
        assertEquals(
            "Playlist load stopped: 180 MB of 200 MB in use after a memory collection",
            HeapGuardLogic.stopLine(high, max)
        )
    }
}
