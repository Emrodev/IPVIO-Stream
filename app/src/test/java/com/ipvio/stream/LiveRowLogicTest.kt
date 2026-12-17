package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-321a: text rules of the Sports Hub Live row. */
class LiveRowLogicTest {
    @Test fun scoreUsesAColonLikeTheDraft() {
        assertEquals("2 : 0", LiveRowLogic.score("2 – 0"))
        assertEquals("58 : 61", LiveRowLogic.score("58 – 61"))
    }

    @Test fun hiddenScoreStaysHidden() {
        assertEquals(SportFilterLogic.HIDDEN_SCORE, LiveRowLogic.score(SportFilterLogic.HIDDEN_SCORE))
    }

    @Test fun versusAndEmptyTextAreUnchanged() {
        assertEquals("vs", LiveRowLogic.score("vs"))
        assertEquals("", LiveRowLogic.score(""))
    }

    @Test fun longScoreStartsAboveSixCharacters() {
        assertFalse(LiveRowLogic.longScore(null))
        assertFalse(LiveRowLogic.longScore("123456"))
        assertTrue(LiveRowLogic.longScore("1234567"))
    }

    @Test fun channelCountKeys() {
        assertNull(LiveRowLogic.channelsKey(0))
        assertNull(LiveRowLogic.channelsKey(-1))
        assertEquals("1 Sender", LiveRowLogic.channelsKey(1))
        assertEquals("3 Sender", LiveRowLogic.channelsKey(3))
    }

    @Test fun hintsListOkAndLongOkOnly() {
        assertEquals(listOf("OK: Sender starten", "Lang OK: Match Center"), LiveRowLogic.HINTS)
    }
}
