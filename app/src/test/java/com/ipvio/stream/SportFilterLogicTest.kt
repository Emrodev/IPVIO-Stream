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
    @Test fun barOnLiveAndScheduleOnlyForNow() {
        assertTrue(SportFilterLogic.usesBar(1)); assertTrue(SportFilterLogic.usesBar(2))
        assertFalse(SportFilterLogic.usesBar(0)); assertFalse(SportFilterLogic.usesBar(6))
    }
}
