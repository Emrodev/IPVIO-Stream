package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-755: texts of the one search of the Sports Hub. */
class DictT755Test {
    private val rows = DictT755.lineSequence().filter { it.isNotBlank() }.map { it.split("¦") }.toList()

    @Test fun everyRowHasAllLanguages() = rows.forEach { r ->
        assertEquals("row: " + r[0], I18nCore.CODES.size, r.size)
        assertTrue("empty text in row: " + r[0], r.all { it.isNotBlank() })
    }

    @Test fun theKeysOfTheCodeHaveTheirRows() = assertEquals(listOf(HUB_SEARCH, HUB_SEARCH_HINT, HUB_SEARCH_TITLE, HUB_SEARCH_START, HUB_SEARCH_NONE), rows.map { it[0] })

}
