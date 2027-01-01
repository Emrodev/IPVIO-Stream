package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-768: texts of the setting "Trailer language". */
class DictT768Test {
    private val rows = DictT768.lineSequence().filter { it.isNotBlank() }.map { it.split("¦") }.toList()

    @Test fun everyRowHasAllLanguages() = rows.forEach { r ->
        assertEquals("row: " + r[0], I18nCore.CODES.size, r.size)
        assertTrue("empty text in row: " + r[0], r.all { it.isNotBlank() })
    }

    @Test fun theKeysOfTheCodeHaveTheirRows() = assertEquals(listOf(TRAILER_LANG, TRAILER_LANG_APP, TRAILER_LANG_HELP, "trailer sprache language"), rows.map { it[0] })
}
