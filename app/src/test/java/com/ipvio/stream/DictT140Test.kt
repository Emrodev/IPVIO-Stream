package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-140: the MDBList key texts are translated into every language of the app. */
class DictT140Test {
    private fun keys(block: String) = block.lineSequence().filter { it.contains('¦') }.map { it.substringBefore('¦') }.toList()

    @Test
    fun everyLanguageHasEveryRow() {
        val main = keys(DictT140)
        assertEquals(4, main.size)
        for (line in DictT140.lineSequence().filter { it.contains('¦') }) assertEquals(line.substringBefore('¦'), 9, line.split('¦').size)
        for (col in listOf(DictT140Nl, DictT140Ar, DictT140Pl, DictT140Zh, DictT140Pt)) assertEquals(main, keys(col))
    }

    @Test
    fun textsAreTranslated() {
        I18nCore.load(DictT140)
        for ((code, col) in listOf("nl" to DictT140Nl, "ar" to DictT140Ar, "pl" to DictT140Pl, "zh" to DictT140Zh, "pt" to DictT140Pt))
            I18nCore.loadColumn(I18nCore.CODES.indexOf(code), col)
        assertEquals("MDBList API key", I18nCore.translate("MDBList API-Schlüssel", 1))
        for (li in 1 until I18nCore.CODES.size) for (k in keys(DictT140)) {
            val t = I18nCore.translate(k, li)
            assertTrue(I18nCore.CODES[li] + ": " + k, t.isNotBlank())
            assertNotEquals(I18nCore.CODES[li] + ": " + k, k, t)
        }
    }
}
