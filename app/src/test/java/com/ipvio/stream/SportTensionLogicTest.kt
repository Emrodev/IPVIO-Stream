package com.ipvio.stream

import com.ipvio.stream.SportTensionLogic.Rule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * T-745: close games in their final phase. Values marked "recorded" are from the table "Recorded answers" in `docs/tasks/T-745-exciting-now.md`
 * (clock, period, detail); values marked "constructed" only test a limit or a rule that is switched off. The scores are constructed everywhere.
 */
class SportTensionLogicTest {
    private val nba = "basketball" to "basketball/nba"
    private val nhl = "nhl" to "hockey/nhl"
    private val college = "nfl" to "football/college-football"
    private val nfl = "nfl" to "football/nfl"
    private val collegeBasketball = "basketball" to "basketball/mens-college-basketball"
    private val championship = "soccer" to "soccer/eng.2"

    private fun on(l: Pair<String, String>, period: Int, clock: String, detail: String, home: String? = "20", away: String? = "20") =
        SportTensionLogic.exciting(l.first, l.second, period, clock, detail, home, away)

    @Test fun recordedFinalPhaseCounts() {
        assertTrue(on(nba, 4, "4:46", "4:46 - 4th"))
        assertTrue(on(nhl, 3, "4:50", "4:50 - 3rd"))
        assertTrue(on(college, 4, "4:36", "4:36 - 4th"))
        assertTrue(on(nfl, 4, "4:41", "4:41 - 4th"))
        assertTrue(on(collegeBasketball, 2, "4:16", "4:16 - 2nd"))
    }

    /** The clock of soccer counts up. 76' came with STATUS_IN_PROGRESS, the other two with STATUS_SECOND_HALF: the rule does not get the status name. */
    @Test fun recordedSoccerFromMinute75() {
        for (c in listOf("76'", "77'", "90'+1'")) {
            assertTrue(c, on(championship, 2, c, c, "1", "1"))
            assertTrue(c, on(championship, 2, c, c, "0", "1"))
            assertFalse(c, on(championship, 2, c, c, "0", "2"))
        }
    }

    @Test fun recordedStartOfTheLastPeriodIsTooEarly() {
        assertFalse(on(nba, 4, "11:02", "11:02 - 4th"))
        assertFalse(on(nhl, 3, "20:00", "20:00 - 3rd"))
        assertFalse(on(college, 4, "15:00", "15:00 - 4th"))
        assertFalse(on(nfl, 4, "15:00", "15:00 - 4th"))
        assertFalse(on(collegeBasketball, 2, "18:30", "18:30 - 2nd"))
    }

    /** The period of a break is the one that just ended; its clock reads 0:00, 0.0, 12:00 or, in soccer, 45'+2'. */
    @Test fun recordedBreaksBeforeTheLastPeriodNeverCount() {
        for ((p, c, d) in listOf(Triple(1, "0.0", "End of 1st"), Triple(2, "12:00", "Halftime"), Triple(3, "0.0", "End of 3rd"))) assertFalse(d, on(nba, p, c, d))
        for ((p, c, d) in listOf(Triple(1, "0:00", "End of 1st"), Triple(2, "0:00", "End of 2nd"))) assertFalse(d, on(nhl, p, c, d))
        for ((p, c, d) in listOf(Triple(1, "0:00", "End of 1st"), Triple(2, "0:00", "Halftime"), Triple(3, "0:00", "End of 3rd"))) assertFalse(d, on(college, p, c, d))
        assertFalse(on(nfl, 2, "0:00", "Halftime"))
        assertFalse(on(collegeBasketball, 1, "0:00", "Halftime"))
        assertFalse(on(championship, 1, "45'+2'", "HT"))
    }

    @Test fun recordedEndOfTheRegularTimeCountsOnlyWhenLevel() {
        assertTrue(on(nba, 4, "0.1", "End of 4th", "98", "98"))
        assertFalse(on(nba, 4, "0.1", "End of 4th", "98", "97"))
        assertTrue(on(nhl, 3, "0:00", "End of 3rd", "2", "2"))
        assertFalse(on(nhl, 3, "0:00", "End of 3rd", "2", "1"))
        assertTrue(on(nfl, 4, "0:00", "End of 4th", "17", "17"))
        assertFalse(on(nfl, 4, "0:00", "End of 4th", "17", "14"))
    }

    /** Constructed: the limits of the clock. */
    @Test fun fiveMinutesAreInAndOneSecondMoreIsOut() {
        for (l in listOf(nba to 4, nhl to 3, college to 4, nfl to 4, collegeBasketball to 2)) {
            assertTrue(on(l.first, l.second, "5:00", ""))
            assertFalse(on(l.first, l.second, "5:01", ""))
        }
        assertTrue(on(nba, 4, "59.9", ""))
    }

    /** Constructed: the limits of the minute. */
    @Test fun soccerMinute75IsInAnd74IsOut() {
        assertFalse(on(championship, 2, "46'", "46'", "1", "1"))
        assertFalse(on(championship, 2, "74'", "74'", "1", "1"))
        assertTrue(on(championship, 2, "75'", "75'", "1", "1"))
        assertTrue(on(championship, 2, "90'+12'", "90'+12'", "1", "1"))
        for (c in listOf("", "HT", "FT", "4:46", "76")) assertFalse(c, on(championship, 2, c, c, "1", "1"))
    }

    /** Constructed: the limits of the score. */
    @Test fun theGapOfEverySport() {
        fun close(r: Rule, gap: Int) = SportTensionLogic.tense(r, r.last, if (r == Rule.SOCCER) "80'" else "1:00", "", gap, false)
        for ((r, gap) in listOf(Rule.SOCCER to 1, Rule.BASKETBALL to 6, Rule.COLLEGE_BASKETBALL to 6, Rule.FOOTBALL to 8, Rule.HOCKEY to 1, Rule.BASEBALL to 1)) {
            assertTrue("$r $gap", close(r, gap))
            assertFalse("$r ${gap + 1}", close(r, gap + 1))
        }
        assertTrue(on(nba, 4, "4:46", "4:46 - 4th", "90", "96"))
        assertFalse(on(nba, 4, "4:46", "4:46 - 4th", "97", "90"))
    }

    /** Constructed: what nobody can read. */
    @Test fun unreadableIsNotExciting() {
        for (c in listOf("", "-", "LIVE", "5", "4:6", "4:66", "4:46 - 4th", "Q4 4:46", "4.46")) assertFalse(c, on(nba, 4, c, ""))
        for (s in listOf(null, "", "–", "20 (4)")) assertFalse("$s", on(nba, 4, "4:46", "4:46 - 4th", s, "20"))
        assertFalse(on(nba, 0, "4:46", ""))   // no period in the answer
        assertNull(SportTensionLogic.minute("HT"))
    }

    /** Recorded: 9:52, period 5 (the scores are constructed). */
    @Test fun recordedOvertimeOfTheNfl() {
        assertTrue(on(nfl, 5, "9:52", "9:52 - OT", "20", "20"))
        assertTrue(on(nfl, 5, "9:52", "9:52 - OT", "20", "23"))
        assertFalse(on(nfl, 5, "9:52", "9:52 - OT", "20", "29"))
    }

    /** Every other overtime is not recorded (periods and clocks constructed), nor are extra time (periods 3, 4) and penalties (5) in soccer: they do not count until they are listed. */
    @Test fun otherOvertimesStayOffUntilTheyAreRecorded() {
        assertEquals(setOf("football/nfl"), SportTensionLogic.OVERTIME_RECORDED)
        for ((l, p) in listOf(nba to 5, nhl to 4, college to 5, collegeBasketball to 3)) assertFalse(l.second, on(l, p, "2:00", ""))
        for ((p, c) in listOf(3 to "95'", 4 to "118'", 5 to "120'")) assertFalse(c, on(championship, p, c, c, "1", "1"))
        assertTrue(SportTensionLogic.tense(Rule.BASKETBALL, 5, "", "", 2, overtime = true))
        assertFalse(SportTensionLogic.tense(Rule.BASKETBALL, 5, "", "", 7, overtime = true))
    }

    @Test fun onlyRecordedCompetitionsTakePart() {
        assertEquals(setOf("basketball/nba", "basketball/mens-college-basketball", "hockey/nhl", "football/nfl", "football/college-football", "soccer"), SportTensionLogic.RECORDED)
        assertFalse(on("basketball" to "basketball/wnba", 4, "4:46", ""))
        assertFalse(on("mlb" to "baseball/mlb", 9, "", ""))
        assertFalse(on("tennis" to "tennis/atp", 4, "4:46", ""))
        // Soccer is switched on as a whole, although only the Championship is recorded
        for (l in SportData.LEAGUES.filter { it.espn && it.sport == "soccer" }) assertTrue(l.path, on(l.sport to l.path, 2, "77'", "77'"))
        // Every entry is a competition of the app with a rule, or the sport of some
        for (p in SportTensionLogic.RECORDED) assertTrue(p, SportData.LEAGUES.any { (it.path == p || it.path.substringBefore('/') == p) && it.espn && SportTensionLogic.ruleOf(it.sport, it.path) != null })
    }

    /** Constructed texts: the rule of baseball, which is not recorded yet. */
    @Test fun baseballWaitsForItsRecording() {
        fun baseball(inning: Int) = SportTensionLogic.tense(Rule.BASEBALL, inning, "", "", 1, false)
        assertFalse(baseball(7))
        assertTrue(baseball(8))
        assertTrue(baseball(11))
        assertEquals(Rule.COLLEGE_BASKETBALL, SportTensionLogic.ruleOf("basketball", "basketball/mens-college-basketball"))
        assertNull(SportTensionLogic.ruleOf("golf", "golf/pga"))
    }

    @Test fun orderFavoriteChannelPopularityGap() {
        class G(val n: String, val fav: Boolean, val ch: Boolean, val pop: Int, val gap: Int)
        val games = listOf(G("wide", false, true, 1, 5), G("near", false, true, 1, 0), G("top", false, true, 0, 6), G("noChannel", false, false, 0, 0), G("fav", true, false, 9, 6))
        assertEquals(listOf("fav", "top", "near", "wide", "noChannel"), SportTensionLogic.order(games, { it.fav }, { it.ch }, { it.pop }, { it.gap }).map { it.n })
    }
}
