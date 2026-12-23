package com.ipvio.stream.desktop.window

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScreenKeyboardTest {
    private val keys = ('0'..'9').map { it.toString() } + ('a'..'z').map { it.toString() } + listOf("-", "ABC")

    @Test fun aLetterKeyboardIsRecognisedAndANumberPadIsNot() {
        assertTrue(ScreenKeyboard.isKeyboard(keys))
        assertFalse(ScreenKeyboard.isKeyboard(('0'..'9').map { it.toString() }))
        assertFalse(ScreenKeyboard.isKeyboard(listOf("Home", "Movies", "a")))
    }

    @Test fun aTypedCharacterFindsItsKey() {
        assertEquals(keys.indexOf("f"), ScreenKeyboard.keyFor('F', keys))
        assertEquals(keys.indexOf("9"), ScreenKeyboard.keyFor('9', keys))
        assertNull(ScreenKeyboard.keyFor('?', keys))
    }
}
