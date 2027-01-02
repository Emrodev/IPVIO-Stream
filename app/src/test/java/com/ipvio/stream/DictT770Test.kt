package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-770 (#699): texts and address of the AI help notebook. */
class DictT770Test {
    private val rows = DictT770.lineSequence().filter { it.isNotBlank() }.map { it.split("¦") }.toList()

    @Test fun everyRowHasAllLanguages() = rows.forEach { r ->
        assertEquals("row: " + r[0], I18nCore.CODES.size, r.size)
        assertTrue("empty text in row: " + r[0], r.all { it.isNotBlank() })
    }

    @Test fun theKeysOfTheCodeHaveTheirRows() = assertEquals(listOf(NOTEBOOK_TITLE, NOTEBOOK_OPEN, NOTEBOOK_NOTE), rows.map { it[0] })

    @Test fun theShownAddressIsTheOneInTheCode() {
        assertEquals("https://" + HelpLinkLogic.NOTEBOOK_SHORT, HelpLinkLogic.NOTEBOOK)
        assertTrue(HelpLinkLogic.NOTEBOOK.startsWith("https://notebook.google.com/notebook/"))
    }
}
