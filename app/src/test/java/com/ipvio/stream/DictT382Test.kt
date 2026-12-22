package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-382: the series label of the search has its own key, and "Always shown" is translated into every language. */
class DictT382Test {
    private val rows = DictT382.lineSequence().filter { it.isNotBlank() }.map { it.split("¦") }.toList()

    @Test fun everyRowHasAllSixteenLanguages() {
        rows.forEach { r ->
            assertEquals("row: " + r[0], I18nCore.CODES.size, r.size)
            assertTrue("empty text in row: " + r[0], r.all { it.isNotBlank() })
        }
    }

    @Test fun seriesInTheSearchIsNotTheSportsStreak() {
        I18nCore.load(DictJ, DictT382)
        assertEquals("Series", I18nCore.translate("TV-Serie", 1))
        assertEquals("Streak", I18nCore.translate("Serie", 1))
    }

    @Test fun menuEditorNoteIsTranslated() {
        I18nCore.load(DictT382)
        assertEquals("Always shown", I18nCore.translate("Immer sichtbar", 1))
    }
}
