package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-232 (issue #284): the rows for texts that showed German in the English UI. */
class DictT232Test {
    private fun rows(block: String) = block.lineSequence().filter { it.isNotBlank() }.map { it.split("¦") }.toList()

    @Test
    fun everyRowHasAGermanKeyAndAnEnglishText() {
        rows(DictT232).forEach { r ->
            assertEquals("row: " + r[0], 2, r.size)
            assertTrue("empty text in row: " + r[0], r.all { it.isNotBlank() })
        }
    }

    @Test
    fun keysAreUnique() {
        val keys = rows(DictT232).map { it[0] }
        assertEquals(keys.size, keys.toSet().size)
    }

    @Test
    fun englishColumnHasNoGermanLetters() {
        rows(DictT232).forEach { r -> assertFalse("German letter in: " + r[1], Regex("[äöüßÄÖÜ„“]").containsMatchIn(r[1])) }
    }

    @Test
    fun placeholdersAreTheSameInBothColumns() {
        val ph = Regex("""\{#?\d\}""")
        rows(DictT232).forEach { r ->
            assertEquals("row: " + r[0], ph.findAll(r[0]).map { it.value }.toList(), ph.findAll(r[1]).map { it.value }.toList())
        }
    }

    @Test
    fun englishAndFallbackLanguagesTranslateTheRows() {
        I18nCore.load(DictT232)
        val en = I18nCore.CODES.indexOf("en")
        val nl = I18nCore.CODES.indexOf("nl")
        assertEquals("Category", I18nCore.translate("Kategorie", en))
        assertEquals("Account", I18nCore.translate("Konto", en))
        assertEquals("days", I18nCore.translate("Tage", en))
        // No column for the other languages yet: they show the English text, not the German key
        assertEquals("Category", I18nCore.translate("Kategorie", nl))
        // German is never translated
        assertEquals("Kategorie", I18nCore.translate("Kategorie", 0))
    }
}
