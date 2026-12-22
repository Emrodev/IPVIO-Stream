package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-224k: touch decisions of the sports hub; TV keeps today's behaviour. */
class SportTouchLogicTest {
    @Test fun tapJumpsOnlyOnTouchWithAChannel() {
        assertTrue(SportTouchLogic.alertTapJumps(touch = true, hasTarget = true))
        assertFalse(SportTouchLogic.alertTapJumps(touch = true, hasTarget = false))
        assertFalse(SportTouchLogic.alertTapJumps(touch = false, hasTarget = true))
    }

    @Test fun hintKeepsTheTvTextAndUsesTapOnTouch() {
        assertEquals("OK: Zum Spiel", SportTouchLogic.alertHint(false))
        assertEquals("Tippen: zum Spiel", SportTouchLogic.alertHint(true))
    }

    @Test fun actionRowAndNewsScrollOnTouchOnly() {
        assertTrue(SportTouchLogic.actionRowScrolls(true)); assertFalse(SportTouchLogic.actionRowScrolls(false))
        assertTrue(SportTouchLogic.newsScrolls(true)); assertFalse(SportTouchLogic.newsScrolls(false))
    }

    // T-390
    @Test fun onlyAPhoneHeldUprightIsNarrow() {
        assertFalse(SportTouchLogic.narrow(960, 1f))       // TV
        assertFalse(SportTouchLogic.narrow(850, 0.72f))    // phone in landscape
        assertTrue(SportTouchLogic.narrow(392, 0.72f))
        assertFalse(SportTouchLogic.narrow(392, 0f))
    }

    @Test fun narrowScreensShowHalfAsManyCardsButAtLeastTwo() {
        assertEquals(4, SportTouchLogic.columns(4, narrow = false))
        assertEquals(listOf(2, 3, 2), listOf(4, 6, 2).map { SportTouchLogic.columns(it, narrow = true) })
    }
}
