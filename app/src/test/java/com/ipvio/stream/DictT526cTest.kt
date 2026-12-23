package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-526c: texts of the live rewind bar in every language. */
class DictT526cTest {
    private val rows get() = DictT526c.lineSequence().filter { it.isNotBlank() }.map { it.split("¦") }.toList()

    @Test fun everyRowHasAllSixteenLanguages() = rows.forEach { r ->
        assertEquals("row: " + r[0], 16, r.size)
        assertTrue("empty text in row: " + r[0], r.all { it.isNotBlank() })
    }

    @Test fun theSpanTextWithALimitIsTranslated() {
        loadT526cTexts()
        assertEquals("1:20 of 4:00 h", I18nCore.translate(TimeshiftBarLogic.spanText(80 * 60_000L, 240 * 60_000L), 1))
    }
}
