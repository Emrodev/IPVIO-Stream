package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-222: the language columns that fill in texts still shown in German or English (pure Kotlin, no Android). */
class DictT222Test {
    private fun rows(block: String) = block.lineSequence().filter { it.isNotBlank() }.map { it.split("¦") }.toList()
    private val ph = Regex("""\{#?(\d)\}""")
    private val columns = listOf(
        DictT222Tr, DictT222Bs, DictT222Hr, DictT222Sr, DictT222Es, DictT222Fr, DictT222It,
        DictT222Nl, DictT222Ar, DictT222Pl, DictT222Zh, DictT222Pt, DictT222He, DictT222Uk
    )

    @Test fun everyRowHasExactlyTwoNonBlankParts() {
        columns.forEach { c ->
            rows(c).forEach { r ->
                assertEquals("row: " + r[0], 2, r.size)
                assertTrue("empty German key: " + r[0], r[0].isNotBlank())
                assertTrue("empty text in row: " + r[0], r[1].isNotBlank())
            }
        }
    }

    @Test fun noKeyIsRepeatedWithinOneLanguage() {
        columns.forEach { c ->
            val keys = rows(c).map { it[0] }
            assertEquals("repeated key in a column", keys.size, keys.toSet().size)
        }
    }

    @Test fun placeholdersAreTheSameAsInTheGermanKey() {
        columns.forEach { c ->
            rows(c).forEach { r ->
                val de = ph.findAll(r[0]).map { it.groupValues[1] }.toList()
                val tr = ph.findAll(r[1]).map { it.groupValues[1] }.toList()
                assertEquals("placeholders in: " + r[0] + " | " + r[1], de.sorted(), tr.sorted())
            }
        }
    }

    @Test fun noDollarSignIsReadAsATemplateInTheRawStrings() {
        // "$" followed by a name or brace would be read as a Kotlin template; the only allowed form is the escape ${'$'}
        columns.forEach { c ->
            val withoutEscape = c.replace("\${'\$'}", "")
            assertTrue("template in a raw string", !Regex("""\$[A-Za-z_{]""").containsMatchIn(withoutEscape))
        }
    }

    @Test fun knownTranslationsAreInTheRightColumns() {
        fun text(block: String, key: String) = rows(block).firstOrNull { it[0] == key }?.get(1)
        assertEquals("Vremenski period", text(DictT222Sr, "Zeitraum"))
        assertEquals("Populair", text(DictT222Nl, "Im Trend"))
        assertEquals("Cartões", text(DictT222Pt, "Karten"))
        assertEquals("Zatrzymaj", text(DictT222Pl, "Stoppen"))
        assertEquals("Boomer modu", text(DictT222Tr, "Boomer Mode"))
    }
}
