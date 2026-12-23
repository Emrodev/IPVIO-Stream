package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-526a/b: the settings texts of the live buffer in every language. */
class DictT526aTest {
    private val rows get() = DictT526a.lineSequence().filter { it.isNotBlank() }.map { it.split("¦") }.toList()

    @Test fun everyRowHasAllSixteenLanguages() = rows.forEach { r ->
        assertEquals("row: " + r[0], 16, r.size)
        assertTrue("empty text in row: " + r[0], r.all { it.isNotBlank() })
    }

    @Test fun theRewindTimeRowIsTranslated() {
        I18nCore.load(DictT526a)
        assertEquals("Rewind time", I18nCore.translate("Rückspulzeit", I18nCore.CODES.indexOf("en")))
        assertEquals("By buffer size", I18nCore.translate("Nach Puffergröße", I18nCore.CODES.indexOf("en")))
        assertEquals("Storage for the buffer", I18nCore.translate("Speicherort für den Puffer", I18nCore.CODES.indexOf("en")))
    }
}
