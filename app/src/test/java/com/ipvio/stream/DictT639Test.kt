package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-639: the text of the waiting phone page in every language. */
class DictT639Test {
    private val rows = DictT639.lineSequence().filter { it.isNotBlank() }.map { it.split("¦") }.toList()

    @Test fun everyRowHasAllLanguages() {
        rows.forEach { r ->
            assertEquals("row: " + r[0], I18nCore.CODES.size, r.size)
            assertTrue("empty text in row: " + r[0], r.all { it.isNotBlank() })
        }
    }

    @Test fun lookupInEnglish() {
        I18nCore.load(DictT639)
        val en = I18nCore.CODES.indexOf("en")
        assertEquals(rows[0][en], I18nCore.translate(rows[0][0], en))
    }
}
