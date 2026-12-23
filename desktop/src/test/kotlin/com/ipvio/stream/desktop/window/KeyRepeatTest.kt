package com.ipvio.stream.desktop.window

import com.ipvio.stream.HeldKeyLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KeyRepeatTest {
    @Test fun countsAHeldKeyLikeAndroid() {
        val r = KeyRepeat()
        assertEquals(listOf(0, 1, 2), listOf(r.down(39), r.down(39), r.down(39)))
        assertEquals(0, r.down(37))
        r.up(39)
        assertEquals(0, r.down(39))
        r.reset()
        assertEquals(0, r.down(37))
    }

    /** The app's throttle for held arrow keys works with the counted repeats (Android code 22 = right). */
    @Test fun aHeldArrowKeyIsThrottledByTheApp() {
        val r = KeyRepeat()
        val app = HeldKeyLogic.Tracker()
        assertFalse(app.press(22, r.down(22), 1000))
        assertTrue(app.press(22, r.down(22), 1030))
        assertFalse(app.press(22, r.down(22), 1000 + HeldKeyLogic.STEP_MS))
    }
}
