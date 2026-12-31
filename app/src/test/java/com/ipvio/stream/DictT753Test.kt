package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-753: texts of the filter "Channels in my languages". */
class DictT753Test {
    private val rows = DictT753.lineSequence().filter { it.isNotBlank() }.map { it.split("¦") }.toList()

    @Test fun everyRowHasAllLanguages() = rows.forEach { r ->
        assertEquals("row: " + r[0], I18nCore.CODES.size, r.size)
        assertTrue("empty text in row: " + r[0], r.all { it.isNotBlank() })
    }

    @Test fun theKeysOfTheCodeHaveTheirRows() =
        assertEquals(listOf(MINE_LANG, MINE_LANG_SHORT, MINE_LANG_EMPTY), rows.map { it[0] })
}
