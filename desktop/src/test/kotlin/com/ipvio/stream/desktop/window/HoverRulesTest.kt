package com.ipvio.stream.desktop.window

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HoverRulesTest {
    @Test fun onlyARealMovementCounts() {
        val hover = HoverRules()
        assertFalse(hover.pointerAt(100f, 100f))
        assertFalse(hover.pointerAt(100f, 100f))
        assertFalse(hover.pointerAt(102f, 101f))
        assertTrue(hover.pointerAt(120f, 100f))
        assertFalse(hover.pointerAt(120f, 100f))
    }
}
