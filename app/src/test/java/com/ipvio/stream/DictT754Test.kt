package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-754: texts of the saved filters. */
class DictT754Test {
    private val rows = DictT754.lineSequence().filter { it.isNotBlank() }.map { it.split("¦") }.toList()

    @Test fun everyRowHasAllLanguages() = rows.forEach { r ->
        assertEquals("row: " + r[0], I18nCore.CODES.size, r.size)
        assertTrue("empty text in row: " + r[0], r.all { it.isNotBlank() })
    }

    @Test fun theKeysOfTheCodeHaveTheirRows() =
        assertEquals(listOf(SAVE_THIS, SAVE_EMPTY, SAVE_FULL, REPLACE_FILTER, RENAME_FILTER, DELETE_FILTER, OPENS_TAB, SAVED_HINT, SAVED_HINT_TOUCH), rows.map { it[0] })
}
