package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-752: texts of the lead time of the Sports Hub reminders. */
class DictT752Test {
    private val rows = DictT752.lineSequence().filter { it.isNotBlank() }.map { it.split("¦") }.toList()

    @Test fun everyRowHasAllLanguages() = rows.forEach { r ->
        assertEquals("row: " + r[0], I18nCore.CODES.size, r.size)
        assertTrue("empty text in row: " + r[0], r.all { it.isNotBlank() })
    }

    @Test fun theKeysOfTheCodeHaveTheirRows() =
        assertEquals(listOf(SPORT_LEAD, SPORT_LEAD_HELP), rows.map { it[0] })
}
