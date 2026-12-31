package com.ipvio.stream

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-748: knockout rounds. The files under `resources/espn` are shortened real answers of the service (31 December 2026). */
class SportBracketLogicTest {
    private fun file(name: String) = javaClass.getResource("/espn/$name.json")!!.readText()
    private fun league(path: String) = SportData.League("Cup", path, "Cat")
    private fun at(date: String) = SportData.parseDate(date + "T12:00Z")

    private class Cup(val all: List<SportBracketLogic.Round>, val rounds: List<SportBracketLogic.Round>, val games: List<SportData.Game>) {
        fun pairs(key: String) = SportBracketLogic.matchups(SportBracketLogic.gamesOf(rounds.first { it.key == key }, all, games))
    }

    private fun cup(name: String): Cup {
        val json = file(name)
        val all = SportBracketLogic.rounds(JSONObject(json), SportData::parseDate)
        return Cup(all, SportBracketLogic.knockout(all), SportData.parse(json, league("soccer/test.$name")))
    }

    private fun SportBracketLogic.Matchup.of(short: String) = first.abbr == short || second.abbr == short
    private fun SportBracketLogic.Matchup.teams() = listOf(first.abbr, second.abbr)

    @Test fun `champions league - both legs are one pair with the aggregate and winner of the service`() {
        val cup = cup("ucl-2025-knockout")
        assertEquals(listOf("knockout-round-playoffs", "round-of-16", "quarterfinals", "semifinals", "final"), cup.rounds.map { it.key })
        assertEquals(listOf(8, 8, 4, 2, 1), cup.rounds.map { cup.pairs(it.key).size })
        val r16 = cup.pairs("round-of-16")
        assertTrue(r16.all { it.legs.size == 2 && it.twoLegs && it.aggregate != null && it.winnerId.isNotBlank() })
        val m = r16.first { it.of("SCP") }
        assertEquals(listOf("BODO", "SCP"), m.teams())   // home and away of the first leg
        assertEquals(listOf(1, 2), m.legs.map { it.leg })
        assertEquals(3 to 5, m.aggregate)
        assertEquals("2250", m.winnerId)
    }

    @Test fun `a first leg alone names no winner and no aggregate`() {
        val cup = cup("ucl-2025-knockout")
        val first = SportBracketLogic.gamesOf(cup.rounds[1], cup.all, cup.games).filter { it.leg == 1 }
        val pairs = SportBracketLogic.matchups(first)
        assertEquals(8, pairs.size)
        assertTrue(pairs.all { it.twoLegs && it.winnerId == "" && it.aggregate == null })
    }

    @Test fun `a final on penalties takes the winner of the game`() {
        val m = cup("ucl-2025-knockout").pairs("final").single()
        assertEquals(listOf("PSG", "ARS"), m.teams())
        assertEquals(4 to 3, m.shootout)
        assertNull(m.aggregate)
        assertEquals("160", m.winnerId)
    }

    @Test fun `world cup 2026 - rounds from 32 to the final, third place apart`() {
        val cup = cup("world-cup-2026")
        assertEquals(listOf("round-of-32", "round-of-16", "quarterfinals", "semifinals", "3rd-place-match", "final"), cup.rounds.map { it.key })
        assertEquals(listOf(16, 8, 4, 2, 1, 1), cup.rounds.map { cup.pairs(it.key).size })
        assertEquals(listOf("FRA", "ENG"), cup.pairs("3rd-place-match").single().teams())
        assertEquals(listOf("ESP", "ARG"), cup.pairs("final").single().teams())
        val pens = cup.pairs("round-of-32").first { it.of("GER") }
        assertEquals(3 to 4, pens.shootout)
        assertEquals("210", pens.winnerId)
    }

    @Test fun `dfb pokal - a game without advance uses the winner`() {
        val cup = cup("dfb-pokal-2025")
        assertEquals(listOf("second-round", "round-of-16", "quarterfinals", "semifinals", "final"), cup.rounds.map { it.key })
        val final = cup.pairs("final").single()
        assertEquals("132", final.winnerId)
        assertNull(final.aggregate)
        assertEquals(false, final.twoLegs)
        val pens = cup.pairs("quarterfinals").first { it.of("SCF") }
        assertEquals(4 to 5, pens.shootout)
        assertEquals("126", pens.winnerId)
    }

    @Test fun `a round without a draw has no pairs`() {
        val cup = cup("dfb-pokal-2025")
        val quarters = cup.games.filter { it.round == "quarterfinals" }
        assertEquals(emptyList<Any>(), SportBracketLogic.matchups(SportBracketLogic.gamesOf(cup.rounds[3], cup.all, quarters)))
    }

    @Test fun `an unknown slug is placed by its date`() {
        val cup = cup("dfb-pokal-2025")
        val g = cup.games.first { it.round == "final" }
        val odd = SportData.Game(g.id, g.league, g.catName, g.start, g.state, g.detail, g.home, g.away, round = "endspiel")
        assertEquals(1, SportBracketLogic.gamesOf(cup.rounds.last(), cup.all, listOf(odd)).size)
        assertEquals(0, SportBracketLogic.gamesOf(cup.rounds.first(), cup.all, listOf(odd)).size)
    }

    @Test fun `numbered rounds of national cups count from the round of 32 on`() {
        fun rounds(vararg labels: String) = SportBracketLogic.knockout(labels.mapIndexed { i, l -> SportBracketLogic.Round(SportBracketLogic.keyOf(l), l, i + 1L, i + 2L) }).map { it.label }
        assertEquals(listOf("Fourth Round", "Fifth Round", "Quarterfinals", "Semifinals", "Final"),
            rounds("First Round", "Second Round", "Third Round", "Fourth Round", "Fifth Round", "Quarterfinals", "Semifinals", "Final"))
        assertEquals(listOf("Second Round", "Rd of 16", "Quarterfinals", "Semifinals", "Final"),
            rounds("Preliminary Round", "First Round", "Second Round", "Rd of 16", "Quarterfinals", "Semifinals", "Final"))
        assertEquals(listOf("Round of 32", "Rd of 16", "Quarterfinals", "Final"), rounds("Eighth Round", "Round of 64", "Round of 32", "Rd of 16", "Quarterfinals", "Final"))
        assertEquals(listOf("Quarterfinals", "Semifinals", "3rd-Place Match", "Final"),
            rounds("League Phase", "Quarterfinals", "Promotion/Relegation Playoffs", "Semifinals", "3rd-Place Match", "Final"))
        assertEquals(emptyList<String>(), rounds("Regular Season", "Promotion Playoffs"))
    }

    @Test fun `a league without knockout rounds has no tab`() {
        SportData.parse(file("bundesliga-calendar"), league("soccer/test.days"))
        assertEquals(emptyList<Any>(), SportBracketLogic.calendar("soccer/test.days"))
        assertEquals(false, SportBracketLogic.hasTab(emptyList(), at("2026-12-31"), emptySet()))
    }

    @Test fun `the tab needs a started round or a game of it`() {
        val cup = cup("ucl-2025-knockout")
        assertEquals(false, SportBracketLogic.hasTab(cup.rounds, at("2025-12-01"), emptySet()))
        assertTrue(SportBracketLogic.hasTab(cup.rounds, at("2025-12-01"), setOf("knockout-round-playoffs")))
        assertTrue(SportBracketLogic.hasTab(cup.rounds, at("2026-02-10"), emptySet()))
    }

    @Test fun `the calendar is remembered from any answer, a newer season is kept`() {
        val path = "soccer/test.season"
        SportData.parse(file("dfb-pokal-2025"), league(path))
        assertEquals(6, SportBracketLogic.calendar(path).size)
        assertTrue("final" in SportBracketLogic.seen(path))
        val old = """{"leagues":[{"calendar":[{"entries":[{"label":"Final","startDate":"2020-05-01T07:00Z","endDate":"2020-07-01T06:59Z"}]}]}]}"""
        SportData.parse(old, league(path))
        assertEquals(6, SportBracketLogic.calendar(path).size)
    }

    @Test fun `the round that started last is chosen, with hidden results the earliest unfinished one`() {
        val cup = cup("world-cup-2026")
        fun key(now: Long, hide: Boolean) = cup.rounds[SportBracketLogic.openAt(cup.rounds, now, hide)].key
        assertEquals("round-of-32", key(at("2026-06-01"), false))
        assertEquals("quarterfinals", key(at("2026-07-10"), false))
        assertEquals("quarterfinals", key(at("2026-07-10"), true))
        assertEquals("round-of-16", key(at("2026-07-08"), true))
        assertEquals("final", key(at("2026-12-31"), false))
        assertEquals("season over, hidden: the first round tells nothing", "round-of-32", key(at("2026-12-31"), true))
    }

    @Test fun `only the months of a round are asked`() {
        fun months(name: String, key: String) = SportBracketLogic.months(cup(name).rounds.first { it.key == key })
        assertEquals(listOf("202606", "202607"), months("world-cup-2026", "round-of-32"))
        assertEquals(listOf("202607"), months("world-cup-2026", "final"))
        assertEquals(listOf("202605", "202606"), months("ucl-2025-knockout", "final"))
        assertEquals(listOf("202512", "202601", "202602"), months("dfb-pokal-2025", "quarterfinals"))
        assertTrue(SportBracketLogic.monthOver("202606", at("2026-07-03")))
        assertEquals(false, SportBracketLogic.monthOver("202606", at("2026-07-01")))
        assertEquals(false, SportBracketLogic.monthOver("202612", at("2026-12-31")))
    }
}
