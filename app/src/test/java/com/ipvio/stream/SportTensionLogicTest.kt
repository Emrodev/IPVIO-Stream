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

    private fun on(l: Pair<String, String>, period: Int, clock: String, detail: String, home: String? = "20", away: String? = "20") =
        SportTensionLogic.exciting(l.first, l.second, period, clock, detail, home, away)

    @Test fun recordedFinalPhaseCounts() {
        assertTrue(on(nba, 4, "4:46", "4:46 - 4th"))
        assertTrue(on(nhl, 3, "4:50", "4:50 - 3rd"))
        assertTrue(on(college, 4, "4:36", "4:36 - 4th"))
    }

    @Test fun recordedStartOfTheLastPeriodIsTooEarly() {
        assertFalse(on(nba, 4, "11:02", "11:02 - 4th"))
        assertFalse(on(nhl, 3, "20:00", "20:00 - 3rd"))
        assertFalse(on(college, 4, "15:00", "15:00 - 4th"))
    }

    /** The period of a break is the one that just ended; its clock reads 0:00, 0.0 or 12:00. */
    @Test fun recordedBreaksBeforeTheLastPeriodNeverCount() {
        for ((p, c, d) in listOf(Triple(1, "0.0", "End of 1st"), Triple(2, "12:00", "Halftime"), Triple(3, "0.0", "End of 3rd"))) assertFalse(d, on(nba, p, c, d))
        for ((p, c, d) in listOf(Triple(1, "0:00", "End of 1st"), Triple(2, "0:00", "End of 2nd"))) assertFalse(d, on(nhl, p, c, d))
        for ((p, c, d) in listOf(Triple(1, "0:00", "End of 1st"), Triple(2, "0:00", "Halftime"), Triple(3, "0:00", "End of 3rd"))) assertFalse(d, on(college, p, c, d))
    }

    @Test fun recordedEndOfTheRegularTimeCountsOnlyWhenLevel() {
        assertTrue(on(nba, 4, "0.1", "End of 4th", "98", "98"))
        assertFalse(on(nba, 4, "0.1", "End of 4th", "98", "97"))
        assertTrue(on(nhl, 3, "0:00", "End of 3rd", "2", "2"))
        assertFalse(on(nhl, 3, "0:00", "End of 3rd", "2", "1"))
    }

    /** Constructed: the limits of the clock. */
    @Test fun fiveMinutesAreInAndOneSecondMoreIsOut() {
        for (l in listOf(nba to 4, nhl to 3, college to 4)) {
            assertTrue(on(l.first, l.second, "5:00", ""))
            assertFalse(on(l.first, l.second, "5:01", ""))
        }
        assertTrue(on(nba, 4, "59.9", ""))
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

    /** Overtime is recorded for no sport (periods constructed): it does not count until it is listed. */
    @Test fun overtimeStaysOffUntilItIsRecorded() {
        assertTrue(SportTensionLogic.OVERTIME_RECORDED.isEmpty())
        for ((l, p) in listOf(nba to 5, nhl to 4, college to 5)) assertFalse(on(l, p, "2:00", ""))
        assertTrue(SportTensionLogic.tense(Rule.BASKETBALL, 5, "", "", 2, overtime = true))
        assertFalse(SportTensionLogic.tense(Rule.BASKETBALL, 5, "", "", 7, overtime = true))
    }

    @Test fun onlyRecordedCompetitionsTakePart() {
        assertEquals(setOf("basketball/nba", "hockey/nhl", "football/college-football"), SportTensionLogic.RECORDED)
        for (l in listOf("nfl" to "football/nfl", "basketball" to "basketball/wnba", "basketball" to "basketball/mens-college-basketball")) assertFalse(l.second, on(l, if ("mens" in l.second) 2 else 4, "4:46", ""))
        assertFalse(on("soccer" to "soccer/ger.1", 2, "80'", ""))
        assertFalse(on("mlb" to "baseball/mlb", 9, "", ""))
        assertFalse(on("tennis" to "tennis/atp", 4, "4:46", ""))
        assertTrue(SportTensionLogic.listed("soccer/ger.1", setOf("soccer")))
        // Every entry is a competition of the app with a rule
        for (p in SportTensionLogic.RECORDED) assertTrue(p, SportData.LEAGUES.any { it.path == p && it.espn && SportTensionLogic.ruleOf(it.sport, it.path) != null })
    }

    /** Constructed texts: the rules of the sports that are not recorded yet. */
    @Test fun rulesThatWaitForTheirRecording() {
        fun soccer(period: Int, clock: String) = SportTensionLogic.tense(Rule.SOCCER, period, clock, "", 1, false)
        assertFalse(soccer(2, "74'"))
        assertTrue(soccer(2, "75'"))
        assertTrue(soccer(2, "90'+4'"))
        assertFalse(soccer(1, "45'+2'"))
        fun baseball(inning: Int) = SportTensionLogic.tense(Rule.BASEBALL, inning, "", "", 1, false)
        assertFalse(baseball(7))
        assertTrue(baseball(8))
        assertTrue(baseball(11))
        assertEquals(Rule.COLLEGE_BASKETBALL, SportTensionLogic.ruleOf("basketball", "basketball/mens-college-basketball"))
        assertFalse(SportTensionLogic.tense(Rule.COLLEGE_BASKETBALL, 1, "1:00", "", 0, false))
        assertTrue(SportTensionLogic.tense(Rule.COLLEGE_BASKETBALL, 2, "1:00", "", 0, false))
        assertNull(SportTensionLogic.ruleOf("golf", "golf/pga"))
    }

    @Test fun orderFavoriteChannelPopularityGap() {
        class G(val n: String, val fav: Boolean, val ch: Boolean, val pop: Int, val gap: Int)
        val games = listOf(G("wide", false, true, 1, 5), G("near", false, true, 1, 0), G("top", false, true, 0, 6), G("noChannel", false, false, 0, 0), G("fav", true, false, 9, 6))
        assertEquals(listOf("fav", "top", "near", "wide", "noChannel"), SportTensionLogic.order(games, { it.fav }, { it.ch }, { it.pop }, { it.gap }).map { it.n })
    }
}
