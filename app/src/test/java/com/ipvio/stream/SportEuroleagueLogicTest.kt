package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

/** T-222: EuroLeague and EuroCup feed parsing, live state, season code and fast-refresh rules. */
class SportEuroleagueLogicTest {
    private fun utc(y: Int, m: Int, d: Int, h: Int = 0, min: Int = 0): Long {
        val c = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        c.clear()
        c.set(y, m - 1, d, h, min)
        return c.timeInMillis
    }

    /** Shape as read by open-source clients of the feed (field names unverified against the live service). */
    private val page = """
        {"status":"success","data":[
          {"code":54,"identifier":"E2026_54","season":{"code":"E2026"},"date":"2026-10-15T17:45:00.000Z","status":"result","confirmedTime":true,
           "round":{"round":4,"name":"Round 4"},"phaseType":{"code":"RS","name":"Regular Season"},
           "home":{"code":"ULK","name":"Fenerbahce Beko Istanbul","abbreviatedName":"Fenerbahce","editorialName":"Fenerbahce","tla":"FBT","score":74,
                   "quarters":{"q1":20,"q2":18,"q3":19,"q4":17,"ot1":null},"imageUrls":{"crest":"https://example.org/fb.png"}},
           "away":{"code":"PAR","name":"Partizan Mozzart Bet Belgrade","abbreviatedName":"Partizan","tla":"PAR","score":65,
                   "quarters":{"q1":15,"q2":17,"q3":16,"q4":17,"ot1":null},"imageUrls":{"crest":"https://example.org/par.png"}},
           "venue":{"name":"Ulker Sports Arena"}},
          {"code":70,"identifier":"E2026_70","date":"2026-10-23T18:15:00.000Z","status":"confirmed",
           "round":{"round":5},"phaseType":{"code":"RS"},
           "home":{"code":"OLY","name":"Olympiacos Piraeus","score":0,"quarters":{"q1":null},"imageUrls":{"crest":null}},
           "away":{"code":"ULK","name":"Fenerbahce Beko Istanbul","score":0,"quarters":null,"imageUrls":null},
           "venue":null},
          {"code":71,"date":"2026-10-23T18:15:00.000Z","status":"confirmed","home":{"code":"X","name":""},"away":{"code":"Y","name":"Only one"}},
          {"identifier":"no-code","home":{"name":"A"},"away":{"name":"B"}},
          null
        ],"metadata":{"totalItems":380,"pageNumber":0,"pageSize":100,"totalPages":4}}
    """.trimIndent()

    @Test fun pageKeepsCompleteGamesAndSkipsBrokenOnes() {
        val p = SportEuroleagueLogic.parsePage(page)
        assertEquals(380, p.total)
        assertEquals(listOf(54, 70), p.games.map { it.code })
    }

    @Test fun finishedGameHasScoresQuartersWinnerAndCrest() {
        val g = SportEuroleagueLogic.parsePage(page).games[0]
        val now = utc(2026, 10, 16) / 1000
        val st = SportEuroleagueLogic.state(g, now)
        assertEquals(2, st)
        assertEquals("74", SportEuroleagueLogic.scoreText(g.home, st))
        assertEquals(listOf("20", "18", "19", "17"), SportEuroleagueLogic.lines(g.home, st))
        assertTrue(SportEuroleagueLogic.homeWins(g, st))
        assertFalse(SportEuroleagueLogic.awayWins(g, st))
        assertEquals("https://example.org/fb.png", g.home.crest)
        assertEquals("Fenerbahce", g.home.short)
        assertEquals("FBT", g.home.abbr)
        assertEquals("Ulker Sports Arena", g.venue)
        assertEquals("RS" to 4, g.phase to g.round)
        assertEquals(utc(2026, 10, 15, 17, 45) / 1000, g.start)
    }

    @Test fun upcomingGameWithNullsShowsNoScoreAndDoesNotCrash() {
        val g = SportEuroleagueLogic.parsePage(page).games[1]
        val now = utc(2026, 10, 20) / 1000
        val st = SportEuroleagueLogic.state(g, now)
        assertEquals(0, st)
        assertNull(SportEuroleagueLogic.scoreText(g.home, st))
        assertTrue(SportEuroleagueLogic.lines(g.away, st).isEmpty())
        assertNull(g.home.crest)
        assertNull(g.away.crest)
        assertEquals("", g.venue)
        assertEquals("", SportEuroleagueLogic.detail(g, st))
        assertEquals("OLY", g.home.abbr)
    }

    private fun live(extra: String, home: Int = 58, away: Int = 61, status: String = "live") = SportEuroleagueLogic.parseGame(org.json.JSONObject(
        """{"code":99,"date":"2026-12-11T19:00:00Z","status":"$status",$extra
            "home":{"name":"Real Madrid","score":$home,"quarters":{"q1":20,"q2":18,"q3":20}},
            "away":{"name":"FC Barcelona","score":$away,"quarters":{"q1":15,"q2":25,"q3":21}}}"""))!!

    @Test fun liveGameShowsQuarterAndClock() {
        val g = live("\"quarter\":3,\"remainingTime\":\"04:12\",")
        val now = utc(2026, 12, 11, 19, 50) / 1000
        val st = SportEuroleagueLogic.state(g, now)
        assertEquals(1, st)
        assertEquals("Q3 04:12", SportEuroleagueLogic.detail(g, st))
        assertEquals("58", SportEuroleagueLogic.scoreText(g.home, st))
        assertFalse(SportEuroleagueLogic.homeWins(g, st))
        assertEquals(listOf("20", "18", "20"), SportEuroleagueLogic.lines(g.home, st))
    }

    @Test fun overtimeAndMissingClock() {
        val g = live("\"quarter\":5,")
        assertEquals("OT1", SportEuroleagueLogic.detail(g, 1))
    }

    @Test fun startedGameWithPointsCountsAsLiveEvenWhenStillConfirmed() {
        val g = live("", status = "confirmed")
        assertEquals(1, SportEuroleagueLogic.state(g, utc(2026, 12, 11, 19, 30) / 1000))
        // Long after the start without a result status the points stand as the result
        assertEquals(2, SportEuroleagueLogic.state(g, utc(2026, 12, 11, 23, 30) / 1000))
        // Before the start the feed's points are ignored
        assertEquals(0, SportEuroleagueLogic.state(live("", 0, 0, "confirmed"), utc(2026, 12, 11, 20) / 1000))
    }

    @Test fun scoresAsStringsOrJunkAreHandled() {
        val g = SportEuroleagueLogic.parseGame(org.json.JSONObject(
            """{"code":"12","date":"bad","status":null,"home":{"name":"A","score":"81"},"away":{"name":"B","score":"n/a"}}"""))!!
        assertEquals(12, g.code)
        assertEquals(81, g.home.score)
        assertNull(g.away.score)
        assertEquals(0L, g.start)
        assertEquals("", g.status)
        assertFalse(SportEuroleagueLogic.hot(g, utc(2026, 12, 11) / 1000))
    }

    @Test fun postponedAndCancelled() {
        val p = live("", 0, 0, "postponed")
        assertEquals("STATUS_POSTPONED", SportEuroleagueLogic.statusName(p))
        assertEquals(0, SportEuroleagueLogic.state(p, utc(2026, 12, 11, 19, 30) / 1000))
        assertFalse(SportEuroleagueLogic.hot(p, utc(2026, 12, 11, 18, 55) / 1000))
        assertEquals("STATUS_CANCELED", SportEuroleagueLogic.statusName(live("", 0, 0, "cancelled")))
    }

    @Test fun fastRefreshOnlyAroundLiveAndSoonGames() {
        val g = live("", 0, 0, "confirmed")
        assertFalse(SportEuroleagueLogic.hot(g, utc(2026, 12, 11, 18, 0) / 1000))  // an hour before
        assertTrue(SportEuroleagueLogic.hot(g, utc(2026, 12, 11, 18, 55) / 1000))  // five minutes before
        assertTrue(SportEuroleagueLogic.hot(g, utc(2026, 12, 11, 19, 5) / 1000))   // started, no points yet
        assertFalse(SportEuroleagueLogic.hot(g, utc(2026, 12, 12, 1, 0) / 1000))   // long over
        val done = SportEuroleagueLogic.parsePage(page).games[0]
        assertFalse(SportEuroleagueLogic.hot(done, utc(2026, 10, 15, 18, 0) / 1000))
    }

    @Test fun hotRoundsNameOnlyRoundsWithHotGames() {
        val games = SportEuroleagueLogic.parsePage(page).games
        assertTrue(SportEuroleagueLogic.hotRounds(games, utc(2026, 10, 1) / 1000).isEmpty())
        assertEquals(setOf("RS" to 5), SportEuroleagueLogic.hotRounds(games, utc(2026, 10, 23, 18, 10) / 1000))
    }

    @Test fun seasonCodeSwitchesInAugust() {
        assertEquals("E2026", SportEuroleagueLogic.seasonCode("E", utc(2026, 12, 11), ""))
        assertEquals("U2026", SportEuroleagueLogic.seasonCode("U", utc(2027, 5, 30), ""))
        assertEquals("E2025", SportEuroleagueLogic.seasonCode("E", utc(2026, 7, 31), ""))
        assertEquals("E2026", SportEuroleagueLogic.seasonCode("E", utc(2026, 8, 1), ""))
        assertEquals("E2030", SportEuroleagueLogic.seasonCode("E", utc(2026, 12, 11), "2030"))
    }

    @Test fun urls() {
        assertEquals("https://feeds.incrowdsports.com/provider/euroleague-feeds/v2/competitions/E/seasons/E2026/games?limit=100&offset=200",
            SportEuroleagueLogic.gamesUrl("E", "E2026", 200))
        assertEquals("https://feeds.incrowdsports.com/provider/euroleague-feeds/v2/competitions/U/seasons/U2026/games?roundNumber=7&phaseTypeCode=RS",
            SportEuroleagueLogic.roundUrl("U", "U2026", "RS", 7))
    }

    @Test fun mergeReplacesByKeyAndSortsByStart() {
        val games = SportEuroleagueLogic.parsePage(page).games
        val updated = live("\"identifier\":\"E2026_54\",")
        val m = SportEuroleagueLogic.merge(games, listOf(updated))
        assertEquals(2, m.size)
        assertEquals("Real Madrid", m.first { it.key == "E2026_54" }.home.name)
        assertTrue(m.zipWithNext().all { (a, b) -> a.start <= b.start })
    }

    @Test fun dictionaryRowIsComplete() {
        fun keys(b: String) = b.lineSequence().filter { it.contains('¦') }.map { it.substringBefore('¦') }.toList()
        for (line in DictT222.lineSequence().filter { it.contains('¦') }) assertEquals(9, line.split('¦').size)
        for (col in listOf(DictT222Nl, DictT222Ar, DictT222Pl, DictT222Zh, DictT222Pt, DictT222He, DictT222Uk)) assertEquals(keys(DictT222), keys(col))
        I18nCore.load(DictT222)
        val k = keys(DictT222).single()
        assertEquals("The EuroLeague feed has no games for this period.", I18nCore.translate(k, 1))
        assertNotEquals(k, I18nCore.translate(k, 2))
    }
}
