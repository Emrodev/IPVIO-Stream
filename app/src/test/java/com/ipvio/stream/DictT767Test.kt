package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-767: text of the "Exit app" button and its place in the settings search. */
class DictT767Test {
    private val rows = DictT767.lineSequence().filter { it.isNotBlank() }.map { it.split("¦") }.toList()

    @Test fun everyRowHasAllLanguages() = rows.forEach { r ->
        assertEquals("row: " + r[0], I18nCore.CODES.size, r.size)
        assertTrue("empty text in row: " + r[0], r.all { it.isNotBlank() })
    }

    @Test fun theKeyOfTheCodeHasItsRow() = assertEquals(listOf(EXIT_APP), rows.map { it[0] })

    @Test fun theSettingsSearchLeadsToTheTabOfTheButton() {
        val hit = SETTING_HITS.single { it.label == EXIT_APP }
        assertEquals(0, hit.page)
        assertEquals(SettingsTabLogic.CONTROLS, hit.row)
    }
}
