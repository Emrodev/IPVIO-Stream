package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-741: texts of a filter that still searches the portal category. */
class DictT741Test {
    private val rows = DictT741.lineSequence().filter { it.isNotBlank() }.map { it.split("¦") }.toList()

    @Test fun everyRowHasAllLanguages() = rows.forEach { r ->
        assertEquals("row: " + r[0], I18nCore.CODES.size, r.size)
        assertTrue("empty text in row: " + r[0], r.all { it.isNotBlank() })
    }

    @Test fun theKeysOfTheCodeHaveTheirRows() =
        assertEquals(listOf(MORE_SEARCHING, MORE_NONE_YET, MORE_GO_ON), rows.map { it[0] }.filter { "{" !in it })

    @Test fun theCountIsTranslatedWithItsNumbers() {
        loadT741Texts()
        assertEquals("126 of 600 titles searched", I18nCore.translate(moreCount(126, 600), 1))
        assertEquals("never more than the portal has", "600 of 600 titles searched", I18nCore.translate(moreCount(601, 600), 1))
        assertEquals("portal without a total", "126 titles searched", I18nCore.translate(moreCount(126, null), 1))
        rows.first { "{#1}" in it[0] }.forEach { t -> assertTrue(t, "{#0}" in t && "{#1}" in t) }
    }
}
