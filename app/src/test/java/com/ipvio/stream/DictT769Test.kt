package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-769: texts of the channel of a team. */
class DictT769Test {
    private val rows = DictT769.lineSequence().filter { it.isNotBlank() }.map { it.split("¦") }.toList()

    @Test fun everyRowHasAllLanguages() = rows.forEach { r ->
        assertEquals("row: " + r[0], I18nCore.CODES.size, r.size)
        assertTrue("empty text in row: " + r[0], r.all { it.isNotBlank() })
    }

    @Test fun theKeysOfTheCodeHaveTheirRows() = assertEquals(listOf(TEAM_CHANNEL_MISSING), rows.map { it[0] })
}
