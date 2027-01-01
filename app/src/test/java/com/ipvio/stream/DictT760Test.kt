package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-760: texts of the page "Ask IPVIO". */
class DictT760Test {
    private val rows = DictT760.lineSequence().filter { it.isNotBlank() }.map { it.split("¦") }.toList()

    @Test fun everyRowHasAllLanguages() = rows.forEach { r ->
        assertEquals("row: " + r[0], I18nCore.CODES.size, r.size)
        assertTrue("empty text in row: " + r[0], r.all { it.isNotBlank() })
    }

    @Test fun theKeysOfTheCodeHaveTheirRows() = assertEquals(
        listOf(ASK_TITLE, ASK_SUB, ASK_INTRO, ASK_ENGLISH, ASK_HINT, ASK_GO, ASK_SPEAK, ASK_MORE, ASK_GUIDE, ASK_NONE, ASK_NONE_HINT, ASK_WORDS),
        rows.map { it[0] }
    )
}
