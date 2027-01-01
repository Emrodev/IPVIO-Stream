package com.ipvio.stream

import com.ipvio.stream.SportSearchLogic.Named
import com.ipvio.stream.SportSearchLogic.Timed
import com.ipvio.stream.SportSearchLogic.View
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-755: the one search of the Sports Hub: what is found, in which order, and which tables are loaded for it. */
class SportSearchLogicTest {
    private fun hay(vararg s: String) = SportShowGroupLogic.haystack(s.toList())
    private fun named(name: String, fav: Boolean = false, vararg other: String) = Named(name, name, hay(name, *other), fav)
    private fun find(q: String, vararg l: Named<String>, max: Int = 9) = SportSearchLogic.named(l.toList(), q, max)
    private fun timed(name: String, state: Int, start: Long, fav: Boolean = false, key: String = name) = Timed(name, key, hay("Halvern $name"), fav, state, start)
    private fun order(vararg l: Timed<String>, max: Int = 9) = SportSearchLogic.timed(l.toList(), "halvern", max)

    // Text

    @Test fun nothingIsSearchedBelowTwoLetters() {
        for (q in listOf("", " ", "h", " h ", "!!", "- .")) {
            assertFalse(q, SportSearchLogic.searches(q))
            assertEquals(q, emptyList<String>(), find(q, named("FC Halvern")))
            assertEquals(q, emptyList<String>(), SportSearchLogic.timed(listOf(timed("a", 1, 0)), q, 9))
        }
        assertTrue(SportSearchLogic.searches("ha"))
    }

    @Test fun tablesAreLoadedFromThreeLettersOn() {
        assertFalse(SportSearchLogic.loads("ha")); assertFalse(SportSearchLogic.loads("h a !"))
        assertTrue(SportSearchLogic.loads("hal"))
    }

    @Test fun accentsCaseAndCitySpellingsDoNotMatter() {
        assertEquals(listOf("BG Möwensund"), find("mowensund", named("BG Möwensund")))
        assertEquals(listOf("Atlético Madrid"), find("ATLETICO", named("Atlético Madrid")))
        assertEquals(listOf("Bayern Munich"), find("münchen", named("Bayern Munich")))
        assertEquals(listOf("1. FC Köln"), find("cologne", named("1. FC Köln")))
        assertEquals(listOf("SV Grauwacht"), find("grau sv", named("SV Grauwacht")))
    }

    @Test fun theOtherNamesOfATeamFindIt() {
        val texts = listOf("Paris Saint-Germain") + SportMatchLogic.keys("Paris Saint-Germain", "PSG")
        assertEquals(listOf("Paris Saint-Germain"), find("psg", Named("Paris Saint-Germain", "Paris Saint-Germain", SportShowGroupLogic.haystack(texts), false)))
    }

    // Order

    @Test fun favoritesFirstThenTheBeginningOfAWordThenTheName() = assertEquals(
        listOf("Unterhalvern", "FC Halvern", "SV Halvern", "Berghalvern"),
        find("halvern", named("Berghalvern"), named("SV Halvern"), named("FC Halvern"), named("Unterhalvern", fav = true))
    )

    @Test fun gamesStandAsFavoriteRunningNextAndOverAtTheEnd() = assertEquals(
        listOf("fav live", "fav next", "live", "next", "later", "yesterday", "last week"),
        order(timed("last week", 2, 10), timed("later", 0, 900), timed("yesterday", 2, 90), timed("next", 0, 500), timed("live", 1, 100), timed("fav next", 0, 700, true), timed("fav live", 1, 110, true))
    )

    @Test fun anEndedFavoriteDoesNotStandBeforeARunningGame() =
        assertEquals(listOf("live", "over"), order(timed("over", 2, 10, true), timed("live", 1, 20)))

    @Test fun aGameThatNeverStartedIsNotTheNextOne() {
        assertEquals(2, SportSearchLogic.state(0, 0, 7 * 3600))
        assertEquals(0, SportSearchLogic.state(0, 0, 5 * 3600))
        assertEquals(1, SportSearchLogic.state(1, 0, 9 * 3600))
    }

    @Test fun theNumberOfHitsIsLimited() {
        assertEquals(2, find("halvern", named("a halvern"), named("b halvern"), named("c halvern"), max = 2).size)
        assertEquals(listOf("live"), order(timed("next", 0, 5), timed("live", 1, 9), max = 1))
    }

    // Every hit once

    private class T(val path: String, val id: String, val name: String)
    private fun once(vararg l: T) = SportSearchLogic.teamsOnce(l.toList(), { SportSearchLogic.family(it.path, true) }, { it.id }, { it.name }).map { it.path + " " + it.name }

    @Test fun aSoccerTeamStandsOnceForLeagueAndCup() = assertEquals(
        listOf("soccer/x.1 FC Halvern", "soccer/x.1 SV Grauwacht"),
        once(T("soccer/x.1", "7", "FC Halvern"), T("soccer/x.1", "8", "SV Grauwacht"), T("soccer/x.cup", "7", "Halvern"))
    )

    @Test fun theSameNumberInTwoSportsIsNotTheSameTeam() =
        assertEquals(2, once(T("basketball/x", "7", "BC Halvern"), T("hockey/x", "7", "EC Halvern")).size)

    @Test fun aTeamWithoutANumberIsFoundByItsName() {
        assertEquals(listOf("soccer/x.1 FC Halvern"), once(T("soccer/x.1", "7", "FC Halvern"), T("soccer/x.1", "", "FC HALVERN")))
        assertEquals(listOf("soccer/x.1 FC Halvern"), once(T("soccer/x.1", "", "FC Halvern"), T("soccer/x.1", "7", "FC Halvern")))
        // Two numbers with the same name are two teams (men and women)
        assertEquals(2, once(T("soccer/x.1", "7", "FC Halvern"), T("soccer/x.w.1", "9", "FC Halvern")).size)
    }

    @Test fun nationalLeaguesComeBeforeCups() {
        assertEquals(listOf("soccer/ger.1", "soccer/uefa.champions", "soccer/ger.dfb_pokal"), listOf("soccer/uefa.champions", "soccer/ger.dfb_pokal", "soccer/ger.1").sortedBy { SportSearchLogic.rank(it) })
    }

    @Test fun standInsOfTheServiceAreNoTeams() {
        assertTrue(SportSearchLogic.placeholder("-1", "Winner")); assertTrue(SportSearchLogic.placeholder("3", "TBD")); assertTrue(SportSearchLogic.placeholder("3", " "))
        assertFalse(SportSearchLogic.placeholder("", "FC Halvern"))
    }

    @Test fun aGameStandsOnceAndItsShowIsNotListedAgain() {
        assertEquals(listOf("game"), order(timed("game", 1, 5, key = "k"), timed("game again", 1, 5, key = "k")))
        val shows = listOf("a" to "k", "b" to null, "c" to "other")
        assertEquals(listOf("b", "c"), SportSearchLogic.withoutListed(shows, setOf("k")) { it.second }.map { it.first })
    }

    // Tables

    @Test fun onlyMissingTablesAreAskedForAndNotAgainAtOnce() {
        val all = listOf("a", "b", "c", "d", "b")
        fun load(now: Long) = SportSearchLogic.toLoad(all, { it == "a" }, mapOf("c" to 1_000L), now)
        assertEquals(listOf("b", "d"), load(2_000))
        assertEquals(listOf("b", "c", "d"), load(1_000 + SportSearchLogic.RETRY_MS))
    }

    // States

    @Test fun noHitsIsOnlySaidWhenEverythingWasSearched() {
        fun v(q: String, hits: Int, ready: Boolean, loading: Boolean) = SportSearchLogic.view(q, hits, ready, loading)
        assertEquals(View.START, v("h", 0, ready = true, loading = false))
        assertEquals(View.WAIT, v("halvern", 0, ready = false, loading = false))
        assertEquals(View.WAIT, v("halvern", 0, ready = true, loading = true))
        assertEquals(View.NOTHING, v("halvern", 0, ready = true, loading = false))
        assertEquals(View.HITS, v("halvern", 1, ready = false, loading = true))
    }
}
