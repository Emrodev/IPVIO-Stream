package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IdleMotionLogicTest {
    @Test
    fun noEndlessAnimationWithMotionOff() {
        assertFalse(IdleMotionLogic.animates(0))
        assertTrue(IdleMotionLogic.animates(1))
        assertTrue(IdleMotionLogic.animates(2))
    }

    @Test
    fun stillSweepStaysInTheMiddleWhateverTheTime() {
        for (t in listOf(-0.3f, 0f, 0.5f, 1.05f)) assertEquals(190f, IdleMotionLogic.sweepX(480f, 100f, t, moving = false), 0.001f)
    }

    @Test
    fun movingSweepStartsLeftOutsideAndEndsRightOutside() {
        val w = 480f
        val seg = 134.4f
        assertTrue(IdleMotionLogic.sweepX(w, seg, -0.3f, moving = true) + seg <= 0f)
        assertTrue(IdleMotionLogic.sweepX(w, seg, 1.05f, moving = true) >= w)
    }

    @Test
    fun movingSweepMatchesTheFormulaBeforeT298() {
        val w = 480f
        val seg = w * 0.28f
        for (t in listOf(-0.3f, 0.2f, 0.7f, 1.05f)) assertEquals((w + seg) * t - seg, IdleMotionLogic.sweepX(w, seg, t, moving = true), 0.001f)
    }

    @Test
    fun stillValuesLieInsideTheirPulseRanges() {
        assertTrue(IdleMotionLogic.SHIMMER_STILL in 0.05f..0.12f)
        assertTrue(IdleMotionLogic.SKELETON_HOME_STILL in 0.05f..0.14f)
    }
}
