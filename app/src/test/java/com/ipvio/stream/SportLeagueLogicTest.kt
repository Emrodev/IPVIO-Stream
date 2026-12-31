package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Test

/** T-749 (step 3): which games stand above the table of a league and where they come from. */
class SportLeagueLogicTest {
    private data class G(val state: Int, val start: Long)

    @Test fun runningGamesFirstThenTheNextThenTheLatestResults() {
        val games = listOf(G(2, 1), G(2, 5), G(0, 20), G(0, 12), G(1, 9), G(1, 8))
        assertEquals(listOf(G(1, 8), G(1, 9), G(0, 12), G(0, 20)), SportLeagueLogic.today(games, { it.state }, { it.start }))
        assertEquals(listOf(G(1, 8), G(2, 5), G(2, 1)), SportLeagueLogic.today(listOf(G(2, 1), G(1, 8), G(2, 5)), { it.state }, { it.start }))
    }

    @Test fun onlyLeaguesOfTheMainServiceOutsideTheHubListAreAskedFor() {
        assertEquals(SportLeagueLogic.From.FEED, SportLeagueLogic.gamesFrom(inFeed = true, espn = true))
        assertEquals(SportLeagueLogic.From.FEED, SportLeagueLogic.gamesFrom(inFeed = true, espn = false))
        assertEquals(SportLeagueLogic.From.REQUEST, SportLeagueLogic.gamesFrom(inFeed = false, espn = true))
        assertEquals(SportLeagueLogic.From.MEMORY, SportLeagueLogic.gamesFrom(inFeed = false, espn = false))
    }
}
