package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-765: texts of the search inside a Movies or Series list. */
class DictT765Test {
    private val rows = DictT765.lineSequence().filter { it.isNotBlank() }.map { it.split("¦") }.toList()

    @Test fun everyRowHasAllLanguages() = rows.forEach { r ->
        assertEquals("row: " + r[0], I18nCore.CODES.size, r.size)
        assertTrue("empty text in row: " + r[0], r.all { it.isNotBlank() })
    }

    @Test fun theKeyOfTheCodeHasItsRow() = assertEquals(listOf(BROWSE_SEARCH_NONE), rows.map { it[0] })
}
