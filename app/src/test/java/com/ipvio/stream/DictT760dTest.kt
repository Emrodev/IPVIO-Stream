package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-760d: texts of the AI answers in "Ask Vio". */
class DictT760dTest {
    private val rows = DictT760d.lineSequence().filter { it.isNotBlank() }.map { it.split("¦") }.toList()
    private val holes = Regex("""\{\d}""")

    @Test fun everyRowHasAllLanguages_andTheSamePlaceholders() = rows.forEach { r ->
        assertEquals("row: " + r[0], I18nCore.CODES.size, r.size)
        r.forEach { t ->
            assertTrue("empty text in row: " + r[0], t.isNotBlank())
            assertEquals("row: $t", holes.findAll(r[0]).map { it.value }.sorted().toList(), holes.findAll(t).map { it.value }.sorted().toList())
        }
    }

    @Test fun theKeysOfTheCodeHaveTheirRows() {
        val page = listOf(
            ASK_AI_NOTE, ASK_AI_ENGLISH, ASK_AI_ASK, ASK_AI_SENT, ASK_AI_YES, ASK_AI_NO, ASK_AI_TITLE, ASK_AI_WAIT, ASK_AI_MARK, ASK_AI_CUT,
            ASK_AI_FAILED, ASK_AI_BELOW, ASK_AI_USED
        )
        val settings = listOf(AI_TITLE, AI_SERVICE, AI_NO_SERVICE, AI_SERVICE_HELP, AI_NO_KEY, AI_KEY, AI_MODEL, AI_STORED, AI_TERMS, AI_TEST, AI_WORDS, AI_WORDS_GEMINI)
        val expected = page + AskAiLogic.Error.entries.map { AskAiTexts.error(it) } + settings + AskAiLogic.Service.entries.flatMap { listOfNotNull(AskAiTexts.help(it), AskAiTexts.notice(it)) }
        assertEquals(expected.toSet(), rows.map { it[0] }.toSet())
        assertEquals("no row twice", rows.size, rows.map { it[0] }.toSet().size)
    }
}
