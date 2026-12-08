package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-153: focus decisions of the archive panel (pure, no Android). */
class ArchiveFocusLogicTest {
    private val days = listOf("08.12.", "07.12.", "06.12.", "05.12.")

    @Test
    fun selectedIndex_findsTheDay() {
        assertEquals(2, ArchiveFocusLogic.selectedIndex(days, "06.12."))
    }

    @Test
    fun selectedIndex_fallsBackToZero() {
        assertEquals(0, ArchiveFocusLogic.selectedIndex(days, null))
        assertEquals(0, ArchiveFocusLogic.selectedIndex(days, "01.01."))
        assertEquals(0, ArchiveFocusLogic.selectedIndex(emptyList(), "06.12."))
    }

    @Test
    fun firstVisibleFor_keepsContextAndNeverGoesNegative() {
        assertEquals(7, ArchiveFocusLogic.firstVisibleFor(10))
        assertEquals(0, ArchiveFocusLogic.firstVisibleFor(1))
        assertEquals(0, ArchiveFocusLogic.firstVisibleFor(0))
    }

    @Test
    fun mustWaitForDays_onlyWhileLoading() {
        assertTrue(ArchiveFocusLogic.mustWaitForDays(daysLoaded = false))
        assertFalse(ArchiveFocusLogic.mustWaitForDays(daysLoaded = true))
    }
}
