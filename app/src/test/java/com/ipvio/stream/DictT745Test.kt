package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-745: texts of "Exciting now". */
class DictT745Test {
    private val rows = DictT745.lineSequence().filter { it.isNotBlank() }.map { it.split("¦") }.toList()

    @Test fun everyRowHasAllLanguages() = rows.forEach { r ->
        assertEquals("row: " + r[0], I18nCore.CODES.size, r.size)
        assertTrue("empty text in row: " + r[0], r.all { it.isNotBlank() })
    }

    @Test fun theKeysOfTheCodeHaveTheirRows() = assertEquals(listOf(SPORT_EXCITING, SPORT_EXCITING_HINT), rows.map { it[0] })

    @Test fun theNameIsTranslated() {
        loadT745Texts()
        assertEquals("Exciting now", I18nCore.translate(SPORT_EXCITING, 1))
    }
}
