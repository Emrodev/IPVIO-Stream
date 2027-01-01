package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-756: texts of the week view. */
class DictT756Test {
    private val rows = DictT756.lineSequence().filter { it.isNotBlank() }.map { it.split("¦") }.toList()

    @Test fun everyRowHasAllLanguages() = rows.forEach { r ->
        assertEquals("row: " + r[0], I18nCore.CODES.size, r.size)
        assertTrue("empty text in row: " + r[0], r.all { it.isNotBlank() })
    }

    @Test fun theKeysOfTheCodeHaveTheirRows() =
        assertEquals(setOf(WEEK, WEEK_NO_FAVORITES, WEEK_NO_FAVORITES_TEXT, WEEK_NONE, WEEK_NONE_FAVORITES, WEEK_NONE_ALL, WEEK_LEFT_OUT), rows.map { it[0] }.toSet())

    @Test fun theNamesOfTheCompetitionsHaveTheirPlace() = rows.single { it[0] == WEEK_LEFT_OUT }.forEach { assertTrue(it, "{0}" in it) }
}
