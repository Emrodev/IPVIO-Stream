package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-211b: the texts of the style tab (Settings > Design and color > Style) in every language. */
class DictT211Test {
    private fun rows(block: String) = block.lineSequence().filter { it.isNotBlank() }.map { it.split("¦") }.toList()
    private val ph = Regex("""\{#?(\d)\}""")
    private val columns = listOf(DictT211Nl, DictT211Ar, DictT211Pl, DictT211Zh, DictT211Pt, DictT211He, DictT211Uk)

    @Test fun everyMainRowHasAllNineLanguages() {
        rows(DictT211).forEach { r ->
            assertEquals("row: " + r[0], 9, r.size)
            assertTrue("empty text in row: " + r[0], r.all { it.isNotBlank() })
        }
    }

    @Test fun everyColumnBlockCoversEveryKeyOnceWithTwoParts() {
        val keys = rows(DictT211).map { it[0] }
        for (c in columns) {
            val r = rows(c)
            assertEquals(keys, r.map { it[0] })
            r.forEach { assertEquals("row: " + it[0], 2, it.size); assertTrue(it[1].isNotBlank()) }
        }
    }

    @Test fun placeholdersAreTheSameInEveryLanguage() {
        val all = rows(DictT211) + columns.flatMap { rows(it) }
        all.forEach { r ->
            val de = ph.findAll(r[0]).map { it.groupValues[1] }.toSet()
            r.drop(1).forEach { assertEquals("placeholders in: " + r[0] + " | " + it, de, ph.findAll(it).map { m -> m.groupValues[1] }.toSet()) }
        }
    }

    @Test fun englishColumnHasNoGermanLetters() {
        rows(DictT211).forEach { r -> assertFalse("German letter in: " + r[1], Regex("[äöüßÄÖÜ„“]").containsMatchIn(r[1])) }
    }

    @Test fun theEnglishLabelsAreRight() {
        val en = rows(DictT211).associate { it[0] to it[1] }
        assertEquals("Style", en["Stil"])
        assertEquals("Modern dark", en["Modern dunkel"])
        assertEquals("Changes: {0}", en["Ändert: {0}"])
        assertEquals("Card picture", en["Kartenbild"])
    }

    @Test fun theKeysAreExactlyTheTextsOfTheCode() {
        // Lang.tr finds a row only by the exact German text: these keys are copied from SettingsHub (DesignPage, STYLE_NAMES,
        // STYLE_DESCRIPTIONS, styleSettingLabel)
        val keys = rows(DictT211).map { it[0] }.toSet()
        listOf(
            "Stil", "Minimal", "Modern dunkel",
            "Der Standard: große Vorschau, Menü links, Tiefblau.",
            "Ruhig: klassische Startseite, stehendes Banner, ohne Trailer, Graphit.",
            "Menü oben, Szenenbilder, breite Vorschau, OLED-Schwarz.",
            "Ändert: {0}", "Dieser Stil ist eingestellt.", "Die Einstellungen der Startseite gelten für alle Profile.",
            "Ein Stil stellt Anordnung, Menü, Startseite und Hintergrund ein. Dein Farbthema bleibt. Danach kannst du alles einzeln ändern.",
            "Stil „{0}“ übernommen", "Kartenbild"
        ).forEach { assertTrue("missing key: $it", it in keys) }
        assertEquals(12, keys.size)
    }

    @Test fun thereIsOneNameAndOneDescriptionPerStyle() {
        // three styles (StyleLogic.STYLES): IPVIO keeps its brand name and needs no row
        assertEquals(3, StyleLogic.STYLES.size)
    }
}
