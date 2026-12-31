package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-746: texts of the conference. */
class DictT746Test {
    private val rows = DictT746.lineSequence().filter { it.isNotBlank() }.map { it.split("¦") }.toList()

    @Test fun everyRowHasAllLanguages() = rows.forEach { r ->
        assertEquals("row: " + r[0], I18nCore.CODES.size, r.size)
        assertTrue("empty text in row: " + r[0], r.all { it.isNotBlank() })
    }

    @Test fun theKeysOfTheCodeHaveTheirRows() {
        val keys = rows.map { it[0] }
        listOf("Konferenz", CONF_FOUR, CONF_WEAK, CONF_TOO_FEW, CONF_RECORDING, CONF_PICK_TWO, CONF_TRY, CONF_TAKEN, CONF_DOUBLE)
            .forEach { assertTrue(it, it in keys) }
    }

    @Test fun theNumbersAreTranslated() {
        loadT746Texts()
        assertEquals("2 of 4 chosen", I18nCore.translate("2 von 4 gewählt", 1))
        assertEquals("Your login allows 3 connections at once.", I18nCore.translate(conferenceLogin(3), 1))
    }
}
