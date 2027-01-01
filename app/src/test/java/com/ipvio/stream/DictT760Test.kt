package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-760: texts of the page "Ask IPVIO". */
class DictT760Test {
    private val rows = DictT760.lineSequence().filter { it.isNotBlank() }.map { it.split("¦") }.toList()

    @Test fun everyRowHasAllLanguages() = rows.forEach { r ->
        assertEquals("row: " + r[0], I18nCore.CODES.size, r.size)
        assertTrue("empty text in row: " + r[0], r.all { it.isNotBlank() })
    }

    @Test fun theKeysOfTheCodeHaveTheirRows() = assertEquals(
        listOf(ASK_HELLO, ASK_TITLE, ASK_SUB, ASK_INTRO, ASK_ENGLISH, ASK_HINT, ASK_GO, ASK_SPEAK, ASK_MORE, ASK_GUIDE, ASK_NONE, ASK_NONE_HINT, ASK_WORDS),
        rows.map { it[0] }
    )

    /** The name of the helper is never translated, and it comes from one constant. */
    @Test fun theNameStaysInEveryLanguage() {
        for (r in rows.filter { it[0] == ASK_TITLE || it[0] == ASK_HELLO }) r.forEach { assertTrue(it, it.contains(VIO)) }
        assertEquals("Ask $VIO", rows.single { it[0] == ASK_TITLE }[1])
    }

    /** The page was called "Ask IPVIO" in the test versions; the settings search still finds it, and "question". */
    @Test fun theSettingsSearchFindsTheOldNameToo() {
        I18nCore.load(DictT760)
        val index = SettingsSearchLogic.Index(listOf(SettingsSearchLogic.Source(ASK_TITLE, ASK_WORDS)), 1, I18nCore::translate)
        for (q in listOf("Ask $VIO", "Ask IPVIO", "question")) assertEquals(q, listOf(0), index.find(q))
    }
}
