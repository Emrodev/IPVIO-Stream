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
    @Test fun barOnOverviewLiveScheduleLeaguesAndTeams() {
        assertTrue(SportFilterLogic.usesBar(0)); assertTrue(SportFilterLogic.usesBar(1)); assertTrue(SportFilterLogic.usesBar(2))
        assertFalse(SportFilterLogic.usesBar(5)); assertFalse(SportFilterLogic.usesBar(6))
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

    // T-262c: Live list order and competition list
    private data class LG(val name: String, val pop: Int, val comp: String, val start: Long, val fav: Boolean = false)

    @Test fun liveOrderPutsFavouritesFirstThenPopularityCompetitionStart() {
        val a = LG("a", 5, "B", 10)
        val b = LG("b", 1, "Z", 30)
        val c = LG("c", 1, "Z", 20)
        val d = LG("d", 1, "A", 40)
        val f = LG("f", 99, "Q", 50, fav = true)
        val out = SportFilterLogic.liveOrder(listOf(a, b, c, d, f), { it.fav }, { it.pop }, { it.comp }, { it.start })
        assertEquals(listOf("f", "d", "c", "b", "a"), out.map { it.name })
    }

    @Test fun liveOrderKeepsEmptyListEmpty() {
        assertTrue(SportFilterLogic.liveOrder(emptyList<LG>(), { it.fav }, { it.pop }, { it.comp }, { it.start }).isEmpty())
    }

    @Test fun competitionsAreUniqueAndMostPopularFirst() {
        val l = listOf(LG("1", 7, "Cup", 1), LG("2", 2, "League", 2), LG("3", 7, "Cup", 3), LG("4", 99, "Other", 4))
        assertEquals(listOf("League", "Cup", "Other"), SportFilterLogic.competitions(l, { it.comp }, { it.pop }))
    }

    // T-262d: Schedule day chips and order
    @Test fun chipsStartWithYesterdayTodayTomorrow() = assertEquals(listOf(-1, 0, 1, 2, 3, 4, 5), SportFilterLogic.scheduleChips(0))
    @Test fun farChosenDayGetsItsOwnChip() = assertEquals(listOf(-1, 0, 1, 2, 3, 4, 5, 12), SportFilterLogic.scheduleChips(12))
    @Test fun chosenPastDayGetsItsOwnChipFirst() = assertEquals(listOf(-6, -1, 0, 1, 2, 3, 4, 5), SportFilterLogic.scheduleChips(-6))
    @Test fun chosenDayInsideChipsAddsNothing() = assertEquals(7, SportFilterLogic.scheduleChips(3).size)
    @Test fun chosenDayOutsideRangeIsClamped() = assertEquals(14, SportFilterLogic.scheduleChips(40).last())
    @Test fun scheduleRangeIsMinus7To14() = assertEquals(22, SportFilterLogic.SCHEDULE_RANGE.count())
    @Test fun dayChipKinds() {
        assertEquals(-1, SportFilterLogic.dayChipKind(-1)); assertEquals(0, SportFilterLogic.dayChipKind(0))
        assertEquals(1, SportFilterLogic.dayChipKind(1)); assertEquals(2, SportFilterLogic.dayChipKind(4)); assertEquals(2, SportFilterLogic.dayChipKind(-5))
    }
    private data class S(val start: Long, val pop: Int, val name: String)
    @Test fun scheduleOrderByStartThenPopularityThenName() {
        val l = listOf(S(20, 1, "b"), S(10, 5, "z"), S(10, 2, "y"), S(10, 2, "a"))
        assertEquals(listOf(S(10, 2, "a"), S(10, 2, "y"), S(10, 5, "z"), S(20, 1, "b")), SportFilterLogic.scheduleOrder(l, { it.start }, { it.pop }, { it.name }))
    }

    // T-262e: Leagues grid and Teams grid
    private val pop = listOf("Premier League", "Champions League", "Bundesliga")
    @Test fun topLeaguesFollowPopularOrder() {
        val (top, other) = SportFilterLogic.splitLeagues(listOf("Serie A", "Bundesliga", "Premier League", "Ligue 1"), { it }, pop)
        assertEquals(listOf("Premier League", "Bundesliga"), top)
        assertEquals(listOf("Serie A", "Ligue 1"), other)
    }
    @Test fun sportWithoutPopularLeaguesShowsFirstEightAsTop() {
        val l = (1..11).map { "L$it" }
        val (top, other) = SportFilterLogic.splitLeagues(l, { it }, pop)
        assertEquals(l.take(8), top)
        assertEquals(l.drop(8), other)
    }
    @Test fun splitKeepsEveryLeagueExactlyOnce() {
        val l = listOf("a", "Bundesliga", "b", "Premier League")
        val (top, other) = SportFilterLogic.splitLeagues(l, { it }, pop)
        assertEquals(l.sorted(), (top + other).sorted())
    }
    @Test fun splitOfNothingIsEmpty() {
        val (top, other) = SportFilterLogic.splitLeagues(emptyList<String>(), { it }, pop)
        assertTrue(top.isEmpty() && other.isEmpty())
    }
    @Test fun chosenLeagueIsKeptWhileListed() = assertEquals("b", SportFilterLogic.chosenLeague(listOf("a", "b"), "b"))
    @Test fun chosenLeagueFallsBackToFirst() = assertEquals("a", SportFilterLogic.chosenLeague(listOf("a", "b"), "z"))
    @Test fun noChosenLeagueTakesFirst() = assertEquals("a", SportFilterLogic.chosenLeague(listOf("a", "b"), null))
    @Test fun noLeaguesGivesNoChoice() = assertEquals(null, SportFilterLogic.chosenLeague(emptyList(), "a"))
    private data class T(val name: String, val abbr: String, val fav: Boolean = false)
    private val teams = listOf(T("Zulte", "ZUL"), T("Arsenal", "ARS"), T("Milan", "MIL", true), T("Bayern", "FCB", true))
    private fun v(q: String) = SportFilterLogic.teamsView(teams, q, { it.name }, { it.abbr }, { it.fav }).map { it.name }
    @Test fun teamsFavoritesFirstThenByName() = assertEquals(listOf("Bayern", "Milan", "Arsenal", "Zulte"), v(""))
    @Test fun teamSearchMatchesNameIgnoringCase() = assertEquals(listOf("Arsenal"), v("arSEn"))
    @Test fun teamSearchMatchesAbbreviation() = assertEquals(listOf("Bayern"), v("fcb"))
    @Test fun blankSearchShowsAllTeams() = assertEquals(4, v("   ").size)
    @Test fun searchWithoutHitGivesNothing() = assertTrue(v("xyz").isEmpty())
    @Test fun barTabsIncludeLeaguesAndTeams() {
        assertTrue(SportFilterLogic.usesBar(3)); assertTrue(SportFilterLogic.usesBar(4)); assertFalse(SportFilterLogic.usesBar(5))
    }
}
