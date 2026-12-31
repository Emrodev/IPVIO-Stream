package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-748: texts of the knockout tab. */
class DictT748Test {
    private val rows = DictT748.lineSequence().filter { it.isNotBlank() }.map { it.split("¦") }.toList()

    @Test fun everyRowHasAllLanguages() = rows.forEach { r ->
        assertEquals("row: " + r[0], I18nCore.CODES.size, r.size)
        assertTrue("empty text in row: " + r[0], r.all { it.isNotBlank() })
    }

    @Test fun theTabAndEveryRoundHaveARow() {
        val keys = rows.map { it[0] }
        assertTrue(KNOCKOUT_TAB in keys)
        listOf("knockout-round-playoffs", "second-round", "third-round", "fourth-round", "fifth-round", "round-of-32", "round-of-16",
            "quarterfinals", "semifinals", "3rd-place-match", "final").forEach { assertTrue(it, bracketName(it) in keys) }
    }
}
