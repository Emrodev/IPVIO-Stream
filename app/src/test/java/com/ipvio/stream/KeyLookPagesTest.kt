package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Redesign key look: which home areas have moved, and the colour rules the shared parts follow. */
class KeyLookPagesTest {
    @Test
    fun homeMoviesSeriesLiveListsAndSportsHaveMoved() {
        for (t in listOf(MenuLogic.HOME, 1, 2, 3, MenuLogic.FAVS, MenuLogic.MYLIST, MenuLogic.VERLAUF, MenuLogic.SETTINGS, MenuLogic.SPORT)) assertTrue("tab $t", KeyLookPages.home(t))
    }

    @Test
    fun areasWithTheirOwnPackageKeepTheirLook() {
        for (t in listOf(MenuLogic.ARCHIVE)) assertFalse("tab $t", KeyLookPages.home(t))
    }

    @Test
    fun focusedSecondaryButtonKeepsLightText() {
        assertEquals(androidx.compose.ui.graphics.Color.White, keyButtonColors(focused = true, primary = false).text)
        assertNotEquals(keyButtonColors(focused = false, primary = false).bg, keyButtonColors(focused = true, primary = false).bg)
    }

    @Test
    fun mainButtonKeepsItsColourAndGetsAWhiteLine() {
        val rest = keyButtonColors(focused = false, primary = true)
        val focus = keyButtonColors(focused = true, primary = true)
        assertEquals(rest.bg, focus.bg)
        assertEquals(androidx.compose.ui.graphics.Color.White, focus.line)
    }

    @Test
    fun chosenCategoryDiffersFromTheOthersAtRest() =
        assertNotEquals(keyCategoryInk(focused = false, selected = false), keyCategoryInk(focused = false, selected = true))

    @Test
    fun onlyTheOtherCardsOfTheFocusedRowStepBack() {
        assertFalse(dimsRow(rowFocused = false, focused = false))
        assertFalse(dimsRow(rowFocused = true, focused = true))
        assertTrue(dimsRow(rowFocused = true, focused = false))
    }
}
