package com.ipvio.stream

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HeldKeyLogicTest {
    private val down = 20   // key code of D-pad Down (any int works)
    private val left = 21

    @Test fun singlePressPasses() {
        val t = HeldKeyLogic.Tracker()
        t.press(down, 0, 0L)
        t.release(down, 80L)
        assertFalse(t.press(down, 0, 1000L))
    }

    @Test fun firstPressOfAKeyIsNeverSwallowed() {
        val t = HeldKeyLogic.Tracker()
        assertFalse(t.press(down, 0, 5_000L))
        assertFalse(t.press(left, 0, 5_010L))
    }

    @Test fun heldRepeatsAreThrottled() {
        val t = HeldKeyLogic.Tracker()
        assertFalse(t.press(down, 0, 0L))
        // The remote repeats every 33 ms for one second: only about nine repeats get through.
        var passed = 0
        var time = 33L
        var repeat = 1
        while (time <= 1000L) {
            if (!t.press(down, repeat, time)) passed++
            repeat++
            time += 33L
        }
        assertTrue("passed=$passed", passed in 6..9)
    }

    @Test fun repeatAfterTheStepGapPasses() {
        val t = HeldKeyLogic.Tracker()
        assertFalse(t.press(down, 0, 0L))
        assertTrue(t.press(down, 1, 60L))
        assertFalse(t.press(down, 2, 110L))
    }

    @Test fun fakeRePressWithinGapIsARepeat() {
        val t = HeldKeyLogic.Tracker()
        assertFalse(t.press(down, 0, 0L))
        t.release(down, 40L)
        // Down again 40 ms after the release: the same held key, so it is throttled.
        assertTrue(t.press(down, 0, 80L))
    }

    @Test fun fakeRePressAfterTheStepGapIsLetThrough() {
        val t = HeldKeyLogic.Tracker()
        assertFalse(t.press(down, 0, 0L))
        t.release(down, 40L)
        assertFalse(t.press(down, 0, 200L))
    }

    @Test fun realRePressAfterNinetyMsPasses() {
        val t = HeldKeyLogic.Tracker()
        assertFalse(t.press(down, 0, 0L))
        t.release(down, 10L)
        // 90 ms after the release, still within the step gap: a new press by the viewer, not a repeat, so it passes.
        assertFalse(t.press(down, 0, 100L))
    }

    @Test fun fakeRePressJustInsideNinetyMsIsThrottled() {
        val t = HeldKeyLogic.Tracker()
        assertFalse(t.press(down, 0, 0L))
        t.release(down, 10L)
        assertTrue(t.press(down, 0, 99L))
    }

    @Test fun differentKeysAreIndependent() {
        val t = HeldKeyLogic.Tracker()
        assertFalse(t.press(down, 0, 0L))
        assertTrue(t.press(down, 1, 50L))
        // Left was not pressed before: its first press passes although Down was let through 50 ms ago.
        assertFalse(t.press(left, 0, 60L))
        // And a release of Down does not start a repeat gap for Left.
        t.release(down, 70L)
        assertFalse(t.press(left, 0, 1000L))
    }

    @Test fun dpadCodesAreTheFourArrows() {
        assertTrue((19..22).all { HeldKeyLogic.isDpad(it) })
        assertFalse(HeldKeyLogic.isDpad(23))   // D-pad centre (OK)
        assertFalse(HeldKeyLogic.isDpad(66))   // Enter
        assertFalse(HeldKeyLogic.isDpad(4))    // Back
    }

    @Test fun releaseOfOtherKeyDoesNotMakeAPressARepeat() {
        val t = HeldKeyLogic.Tracker()
        assertFalse(t.press(left, 0, 0L))
        t.release(down, 10L)
        assertFalse(t.press(left, 0, 20L))
    }
}
