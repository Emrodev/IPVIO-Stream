package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-766: texts of "Move to position". */
class DictT766Test {
    private val rows = DictT766.lineSequence().filter { it.isNotBlank() }.map { it.split("¦") }.toList()

    @Test fun everyRowHasAllLanguages() = rows.forEach { r ->
        assertEquals("row: " + r[0], I18nCore.CODES.size, r.size)
        assertTrue("empty text in row: " + r[0], r.all { it.isNotBlank() })
    }

    @Test fun theKeysOfTheCodeHaveTheirRows() = assertEquals(listOf(FAV_PLACE, FAV_PLACE_HINT), rows.map { it[0] })
}
