package com.ipvio.stream.desktop.window

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HoverRulesTest {
    @Test fun aRestingPointerDoesNotTakeTheFocusFromTheKeyboard() {
        val hover = HoverRules()
        assertFalse(hover.pointerAt(100f, 100f))
        assertTrue(hover.pointerAt(120f, 100f))
        hover.keyUsed()
        assertFalse(hover.pointerAt(121f, 101f))
        assertTrue(hover.pointerAt(130f, 101f))
    }

    @Test fun theCursorHidesOverThePictureOnly() {
        assertFalse(CursorRules.hidden(overPicture = true, lastMoveMs = 0, nowMs = 2999))
        assertTrue(CursorRules.hidden(overPicture = true, lastMoveMs = 0, nowMs = 3000))
        assertFalse(CursorRules.hidden(overPicture = false, lastMoveMs = 0, nowMs = 9000))
    }
}
