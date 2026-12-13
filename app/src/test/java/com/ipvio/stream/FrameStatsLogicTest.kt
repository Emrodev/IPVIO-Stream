package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-262: window counting of the frame time log. */
class FrameStatsLogicTest {
    private fun ms(v: Long) = v * 1_000_000L

    @Test fun windowStaysOpenBeforeTenSeconds() {
        val s = FrameStats()
        assertNull(s.add(ms(10), 0))
        assertNull(s.add(ms(10), 9_999))
    }

    @Test fun countsFramesOverSixteenAndFifty() {
        val s = FrameStats()
        s.add(ms(10), 0)
        s.add(ms(17), 100)
        s.add(ms(16), 200)   // exactly 16 ms is not over
        s.add(ms(60), 300)
        val w = s.add(ms(5), 10_000)!!
        assertEquals(4, w.frames)
        assertEquals(2, w.over16)
        assertEquals(1, w.over50)
        assertEquals(60, w.maxMs)
    }

    @Test fun closingFrameOpensTheNextWindow() {
        val s = FrameStats()
        s.add(ms(10), 0)
        s.add(ms(70), 10_000)   // closes window 1, counted in window 2
        val w = s.add(ms(5), 20_000)!!
        assertEquals(1, w.frames)
        assertEquals(1, w.over50)
        assertEquals(70, w.maxMs)
    }

    @Test fun smoothWindowIsNotJanky() {
        val s = FrameStats()
        repeat(100) { s.add(ms(8), it * 50L) }
        val w = s.add(ms(8), 10_000)!!
        assertFalse(w.janky)
    }

    @Test fun fewSlowFramesAreNotJankyButOneVerySlowIs() {
        val a = FrameStats()
        repeat(4) { a.add(ms(20), it * 10L) }
        assertFalse(a.add(ms(8), 10_000)!!.janky)
        val b = FrameStats()
        repeat(5) { b.add(ms(20), it * 10L) }
        assertTrue(b.add(ms(8), 10_000)!!.janky)
        val c = FrameStats()
        c.add(ms(51), 0)
        assertTrue(c.add(ms(8), 10_000)!!.janky)
    }

    @Test fun resetDropsTheOpenWindow() {
        val s = FrameStats()
        s.add(ms(90), 0)
        s.reset()
        s.add(ms(8), 50_000)
        val w = s.add(ms(8), 60_000)!!
        assertEquals(1, w.frames)
        assertEquals(0, w.over50)
    }

    @Test fun lineTextHasTheCounts() {
        val s = FrameStats()
        s.add(ms(60), 0)
        assertEquals("Frames: n=1 >16ms=1 >50ms=1 max=60ms", s.add(ms(1), 10_000)!!.text)
    }
}
