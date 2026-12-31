package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-742: "Hide results" on the game page, its tabs and the phone page. */
class SportHiddenResultTest {
    private val teamTabs = listOf("Übersicht", "Statistik", "Spieler", "Ereignisse", "Kommentar", "Direktvergleich")
    private val soccerTabs = listOf("Übersicht", "Statistik", "Aufstellung", "Ereignisse", "Kommentar", "Direktvergleich")

    @Test fun aShownResultIsNotHidden() {
        assertTrue(SportFilterLogic.hidesScore(true, 2, revealed = false))
        assertFalse(SportFilterLogic.hidesScore(true, 2, revealed = true))
        assertFalse(SportFilterLogic.hidesScore(false, 2, revealed = false))
        assertFalse(SportFilterLogic.hidesScore(true, 1, revealed = false))
    }

    @Test fun everyTabStaysWhileNothingIsHidden() {
        assertEquals(teamTabs, SportFilterLogic.shownTabs(teamTabs, hidden = false))
        assertEquals(listOf("Übersicht", "Klassement"), SportFilterLogic.shownTabs(listOf("Übersicht", "Klassement"), hidden = false))
    }

    @Test fun onlyTabsWithoutAResultStayWhileItIsHidden() {
        assertEquals("US sports", listOf("Übersicht"), SportFilterLogic.shownTabs(teamTabs, hidden = true))
        assertEquals("soccer keeps the lineups", listOf("Übersicht", "Aufstellung"), SportFilterLogic.shownTabs(soccerTabs, hidden = true))
        assertEquals("race and golf", listOf("Übersicht"), SportFilterLogic.shownTabs(listOf("Übersicht", "Klassement"), hidden = true))
        assertEquals("fight card", listOf("Übersicht", "Kampfabend"), SportFilterLogic.shownTabs(listOf("Übersicht", "Kampfabend"), hidden = true))
    }

    @Test fun theDetailOfAFinishedGameIsNotShownWhileHidden() {
        assertEquals("R2, 3:15", SportFilterLogic.finalDetail("R2, 3:15", team = false, hidden = false))
        assertEquals(null, SportFilterLogic.finalDetail("R2, 3:15", team = false, hidden = true))
        assertEquals("team sports say Finished", null, SportFilterLogic.finalDetail("FT", team = true, hidden = false))
        assertEquals(null, SportFilterLogic.finalDetail("", team = false, hidden = false))
    }

    @Test fun theGameNoteIsNotShownWhileHidden() {
        assertEquals("", SportFilterLogic.shownNote(true, "Arsenal advance 5-3 on aggregate"))
        assertEquals("World Series - Game 5", SportFilterLogic.shownNote(false, "World Series - Game 5"))
    }

    @Test fun thePhoneGetsADashForAHiddenScore() {
        assertEquals("–", SportFilterLogic.phoneScore(true, "3"))
        assertEquals("–", SportFilterLogic.phoneScore(true, null))
        assertEquals("3", SportFilterLogic.phoneScore(false, "3"))
        assertEquals("", SportFilterLogic.phoneScore(false, null))
    }

    @Test fun theNewTextsHaveAllLanguages() {
        val rows = DictT742.lineSequence().filter { it.isNotBlank() }.map { it.split("¦") }.toList()
        rows.forEach { r ->
            assertEquals("row: " + r[0], I18nCore.CODES.size, r.size)
            assertTrue("empty text in row: " + r[0], r.all { it.isNotBlank() })
        }
        assertEquals(listOf(RESULT_SHOW, RESULTS_HIDE_HINT), rows.map { it[0] })
        assertEquals(RESULTS_HIDE_HINT, SportQuickLogic.description(SportQuickLogic.Row.HIDE_RESULTS))
    }
}
