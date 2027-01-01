package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-771: texts of the rating of one platform. */
class DictT771Test {
    private val rows = DictT771.lineSequence().filter { it.isNotBlank() }.map { it.split("¦") }.toList()

    @Test fun everyRowHasAllLanguages() = rows.forEach { r ->
        assertEquals("row: " + r[0], I18nCore.CODES.size, r.size)
        assertTrue("empty text in row: " + r[0], r.all { it.isNotBlank() })
    }

    @Test fun theNameOfTheTileHasItsRow() = assertTrue(rows.map { it[0] }.containsAll(listOf(RATING_FROM)))
}
