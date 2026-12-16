package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SportFilterLogicTest {
    private data class G(val sport: String, val fav: Boolean = false)
    private val games = listOf(G("soccer", true), G("soccer"), G("basketball"), G("tennis", true))
    private fun f(sport: String?, favOnly: Boolean) = SportFilterLogic.filter(games, sport, favOnly, { it.sport }, { it.fav })
    private fun c(favOnly: Boolean) = SportFilterLogic.counts(games, favOnly, { it.sport }, { it.fav })

    @Test fun noChoiceShowsEverything() = assertEquals(games, f(null, false))
    @Test fun sportKeepsOnlyThatSport() = assertEquals(games.take(2), f("soccer", false))
    @Test fun favoritesOnlyKeepsFavorites() = assertEquals(listOf(games[0], games[3]), f(null, true))
    @Test fun sportAndFavoritesCombine() = assertEquals(listOf(games[0]), f("soccer", true))
    @Test fun unknownSportGivesNothing() = assertTrue(f("golf", false).isEmpty())
    @Test fun countsPerSport() = assertEquals(mapOf("soccer" to 2, "basketball" to 1, "tennis" to 1), c(false))
    @Test fun countsFollowFavoritesOnly() = assertEquals(mapOf("soccer" to 1, "tennis" to 1), c(true))
    @Test fun chipsOnlyForSportsWithGamesInOrder() =
        assertEquals(listOf("soccer", "tennis"), SportFilterLogic.chips(listOf("soccer", "basketball", "tennis"), mapOf("soccer" to 2, "tennis" to 1), null))
    @Test fun chosenSportKeepsItsChipWithoutGames() =
        assertEquals(listOf("basketball", "tennis"), SportFilterLogic.chips(listOf("soccer", "basketball", "tennis"), mapOf("tennis" to 1), "basketball"))
    @Test fun barOnOverviewLiveAndScheduleForNow() {
        assertTrue(SportFilterLogic.usesBar(0)); assertTrue(SportFilterLogic.usesBar(1)); assertTrue(SportFilterLogic.usesBar(2))
        assertFalse(SportFilterLogic.usesBar(3)); assertFalse(SportFilterLogic.usesBar(6))
    }

    // T-262b: Overview helpers
    private data class M(val id: Int, val state: Int, val start: Long, val fav: Boolean, val league: String = "L")
    private fun yg(items: List<M>, limit: Int = 3) = SportFilterLogic.yourGames(items, { it.state }, { it.start }, { it.fav }, limit).map { it.id }

    @Test fun yourGamesLiveFirstThenNextThenResults() {
        val items = listOf(M(1, 2, 100, true), M(2, 0, 500, true), M(3, 1, 300, true), M(4, 0, 400, true), M(5, 2, 200, true))
        assertEquals(listOf(3, 4, 2), yg(items))
        assertEquals(listOf(3, 4, 2, 5, 1), yg(items, 10))
    }
    @Test fun yourGamesIgnoreOtherGames() = assertEquals(listOf(2), yg(listOf(M(1, 1, 1, false), M(2, 0, 2, true))))
    @Test fun yourGamesEmptyWithoutFavorites() = assertTrue(yg(listOf(M(1, 1, 1, false))).isEmpty())
    @Test fun yourGamesLimitZeroGivesNothing() = assertTrue(yg(listOf(M(1, 1, 1, true)), 0).isEmpty())
    @Test fun leagueCountsLiveAndTotal() {
        val c = SportFilterLogic.leagueCounts(listOf(M(1, 1, 1, false, "A"), M(2, 0, 2, false, "A"), M(3, 2, 3, false, "B")), { it.league }, { it.state })
        assertEquals(1, c["A"]!!.live); assertEquals(2, c["A"]!!.total)
        assertEquals(0, c["B"]!!.live); assertEquals(1, c["B"]!!.total)
        assertFalse(c.containsKey("C"))
    }
    @Test fun yourLeaguesUseFavoritesElsePopular() {
        assertEquals(listOf("x", "y"), SportFilterLogic.yourLeagues(listOf("x", "y", "x"), listOf("p")))
        assertEquals(listOf("p", "q"), SportFilterLogic.yourLeagues(emptyList(), listOf("p", "q", "p")))
    }
    @Test fun rowsSplitIntoGroupsOfFour() {
        assertEquals(listOf(listOf(1, 2, 3, 4), listOf(5)), SportFilterLogic.rows(listOf(1, 2, 3, 4, 5), 4))
        assertEquals(listOf(listOf(1), listOf(2)), SportFilterLogic.rows(listOf(1, 2), 0))
        assertTrue(SportFilterLogic.rows(emptyList<Int>(), 4).isEmpty())
    }
}
