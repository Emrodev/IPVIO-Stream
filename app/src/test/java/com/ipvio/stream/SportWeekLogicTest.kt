package com.ipvio.stream

import com.ipvio.stream.SportWeekLogic.League
import com.ipvio.stream.SportWeekLogic.Part
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/** T-756: the week of the schedule: its days, which day a game belongs to, which leagues are asked, where the headings stand. */
class SportWeekLogicTest {
    private val vienna = TimeZone.getTimeZone("Europe/Vienna")
    private class G(val id: String, val start: Long, val end: Long = 0L)

    private fun at(text: String, tz: TimeZone = vienna): Long = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).apply { timeZone = tz }.parse(text)!!.time / 1000
    private fun text(sec: Long, tz: TimeZone = vienna) = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).apply { timeZone = tz }.format(java.util.Date(sec * 1000))
    private fun bounds(now: String, tz: TimeZone = vienna, days: IntRange = 0..7) = days.map { SportWeekLogic.midnight(it, at(now, tz) * 1000, tz) }
    private fun split(parts: List<Part<G>?>, bounds: List<Long>) = SportWeekLogic.split(parts, bounds, { it.id }, { it.start }, { it.end }).map { d -> d.map { it.id } }
    private fun week(vararg games: Pair<Int, G>) = List(7) { d -> Part(games.filter { it.first == d }.map { it.second }, true) }

    // ───────── Days ─────────

    @Test fun sevenDaysFromTheChosenOne() {
        assertEquals((0..6).toList(), SportWeekLogic.days(0))
        assertEquals((-7..-1).toList(), SportWeekLogic.days(-7))
        assertEquals((8..14).toList(), SportWeekLogic.days(8))
    }

    @Test fun atTheEndOfTheRangeTheWeekIsShorterAndStaysInside() {
        assertEquals((9..14).toList(), SportWeekLogic.days(9))
        assertEquals(listOf(14), SportWeekLogic.days(14))
        assertEquals(listOf(14), SportWeekLogic.days(40))
        assertEquals((-7..-1).toList(), SportWeekLogic.days(-30))
        for (d in SportFilterLogic.SCHEDULE_RANGE) SportWeekLogic.days(d).let { assertEquals(d, it.first()); assertTrue(it.last() in SportFilterLogic.SCHEDULE_RANGE) }
    }

    @Test fun aDayOfTheWeekIsAJumpAnyOtherOneStartsANewWeek() {
        assertEquals(0, SportWeekLogic.startFor(6, 0))
        assertEquals(7, SportWeekLogic.startFor(7, 0))
        assertEquals(-1, SportWeekLogic.startFor(-1, 0))
        for (day in SportFilterLogic.SCHEDULE_RANGE) for (start in SportFilterLogic.SCHEDULE_RANGE) assertTrue(day in SportWeekLogic.days(SportWeekLogic.startFor(day, start)))
    }

    // ───────── Midnight, time zone, change of the clocks ─────────

    @Test fun aDayStartsAtMidnightOfTheChosenTimeZone() {
        assertEquals("2026-12-31 00:00", text(SportWeekLogic.midnight(0, at("2026-12-31 23:59") * 1000, vienna)))
        assertEquals("2027-01-01 00:00", text(SportWeekLogic.midnight(1, at("2026-12-31 00:00") * 1000, vienna)))
        val tokyo = TimeZone.getTimeZone("Asia/Tokyo")
        assertEquals("2027-01-01 00:00", text(SportWeekLogic.midnight(0, at("2026-12-31 18:00") * 1000, tokyo), tokyo))
    }

    @Test fun midnightBelongsToTheNewDay() {
        val b = bounds("2027-01-04 12:00")
        val games = week(0 to G("last", at("2027-01-04 23:59")), 0 to G("first", at("2027-01-05 00:00")))
        assertEquals(listOf(listOf("last"), listOf("first")), split(games, b).take(2))
    }

    @Test fun aGameOfTheNightStandsOnTheDayItIsPlayedHere() {
        // Asked for Monday, played on Tuesday at 01:30 in Vienna
        val night = G("night", at("2027-01-05 01:30"))
        assertEquals(listOf(emptyList(), listOf("night")), split(week(0 to night), bounds("2027-01-04 12:00")).take(2))
        val ny = TimeZone.getTimeZone("America/New_York")
        assertEquals(listOf("night"), split(week(0 to night), bounds("2027-01-04 12:00", ny))[0])
    }

    @Test fun aGameOutsideTheWeekStaysOnTheDayItWasAskedFor() {
        val r = split(week(0 to G("before", at("2027-01-03 23:00")), 6 to G("after", at("2027-01-11 02:00"))), bounds("2027-01-04 12:00"))
        assertEquals(listOf("before"), r[0])
        assertEquals(listOf("after"), r[6])
    }

    @Test fun theDaysKeepTheirLimitsWhenTheClocksChange() {
        // Forward on 28 March 2027 (23 hours), back on 31 October 2027 (25 hours); also from the last hour of a day
        for ((now, day, hours) in listOf(Triple("2027-03-26 23:30", 2, 23), Triple("2027-03-26 00:30", 2, 23), Triple("2027-10-29 23:30", 2, 25), Triple("2027-10-29 00:30", 2, 25))) {
            val b = bounds(now)
            b.forEach { assertTrue(now, text(it).endsWith("00:00")) }
            assertEquals(7, b.zipWithNext().size)
            b.zipWithNext().forEachIndexed { i, (a, z) -> assertEquals("$now day $i", if (i == day) hours else 24, ((z - a) / 3600).toInt()) }
        }
    }

    @Test fun onTheLongDayALateGameIsNotLost() {
        val b = bounds("2027-10-29 12:00")
        assertEquals(listOf("late"), split(week(2 to G("late", at("2027-10-31 23:30"))), b)[2])
        val spring = bounds("2027-03-26 12:00")
        assertEquals(listOf("late"), split(week(2 to G("late", at("2027-03-28 23:30"))), spring)[2])
    }

    @Test fun theNameOfADayIsTakenAtNoon() {
        for (now in listOf("2027-03-27 23:30", "2027-03-28 00:10", "2027-10-30 23:30", "2027-10-31 00:10")) for (d in -7..14) {
            val noon = text(SportWeekLogic.noon(d, at(now) * 1000, vienna))
            assertTrue(noon, noon.endsWith("12:00"))
            assertEquals(noon.take(10), text(SportWeekLogic.midnight(d, at(now) * 1000, vienna)).take(10))
        }
    }

    @Test fun theLimitsFitTheDatesTheServiceIsAskedFor() {
        for (now in listOf("2027-03-27 23:30", "2027-10-31 23:30", "2027-12-31 00:05")) for (d in SportFilterLogic.SCHEDULE_RANGE)
            assertEquals(SportData.ymd(d, vienna, at(now) * 1000), text(SportWeekLogic.midnight(d, at(now) * 1000, vienna)).take(10).replace("-", ""))
    }

    // ───────── Games ─────────

    @Test fun aGameOfSeveralDaysStandsOnEachOnce() {
        val golf = G("golf", at("2027-01-05 14:00"), at("2027-01-08 20:00"))
        val r = split(week(1 to golf, 2 to golf, 3 to golf, 4 to golf), bounds("2027-01-04 12:00"))
        assertEquals(listOf(emptyList(), listOf("golf"), listOf("golf"), listOf("golf"), listOf("golf"), emptyList(), emptyList()), r)
        // Longer than the week, and an end before the start (unknown)
        assertTrue(split(week(0 to G("tour", at("2026-12-20 10:00"), at("2027-02-01 10:00"))), bounds("2027-01-04 12:00")).all { it == listOf("tour") })
        assertEquals(1, split(week(0 to G("x", at("2027-01-04 10:00"), 5L)), bounds("2027-01-04 12:00")).count { it.isNotEmpty() })
    }

    @Test fun theSameGameInTwoAnswersStandsOnce() {
        val g = G("g", at("2027-01-05 01:00"))
        assertEquals(1, split(week(0 to g, 1 to g), bounds("2027-01-04 12:00")).flatten().size)
    }

    @Test fun nothingAppearsOnADayThatIsStillLoading() {
        val b = bounds("2027-01-04 12:00")
        val night = G("night", at("2027-01-05 01:30"))
        val one = listOf(Part(listOf(G("a", at("2027-01-04 20:00")), night), true)) + List(6) { null }
        assertEquals(listOf(listOf("a"), emptyList()), split(one, b).take(2))
        // The first day fills up while it loads
        assertEquals(listOf("a"), split(listOf(Part(listOf(G("a", at("2027-01-04 20:00"))), false)) + List(6) { null }, b)[0])
        // A day that was given up still shows what is known
        assertEquals(listOf("night"), split(one.take(1) + List(6) { Part(emptyList(), true, failed = true) }, b)[1])
    }

    @Test fun storedDaysAreKeptLongerWhereNothingRuns() {
        assertEquals(40_000L, SportWeekLogic.maxAge(0))
        assertTrue(SportWeekLogic.maxAge(-1) < SportWeekLogic.maxAge(-2))
        assertEquals(SportWeekLogic.maxAge(3), SportWeekLogic.maxAge(-3))
    }

    // ───────── Leagues ─────────

    private val on = listOf(
        "soccer/ger.1" to true, "soccer/ger.2" to true, "soccer/eng.1" to true, "soccer/uefa.champions" to true, "soccer/uefa.europa" to true,
        "soccer/ger.dfb_pokal" to true, "soccer/sportsdb.4422" to true, "basketball/nba" to true, "tennis/atp" to false
    ).map { League(it.first, it.second) }

    @Test fun aSoccerTeamPlaysInItsLeagueAndItsCups() {
        assertEquals(listOf("soccer/ger.1", "soccer/uefa.champions", "soccer/uefa.europa", "soccer/ger.dfb_pokal"), SportWeekLogic.leaguesOfTeam("soccer/ger.1", on))
        assertEquals(listOf("basketball/nba"), SportWeekLogic.leaguesOfTeam("basketball/nba", on))
        assertFalse("soccer/sportsdb.4422" in SportWeekLogic.leaguesOfTeam("soccer/sportsdb.4691", on))
    }

    @Test fun withoutAKnownCountryEveryLeagueThatFitsIsAsked() {
        assertEquals(on.map { it.path }.filter { it.startsWith("soccer/") }, SportWeekLogic.leaguesOfTeam("soccer/uefa.champions", on))
        assertEquals(on.filter { it.byDay }.map { it.path }, SportWeekLogic.leaguesOfTeam("", on))
    }

    @Test fun favoritesAskOnlySwitchedOnLeaguesEachOnce() {
        assertEquals(listOf("soccer/ger.1", "soccer/uefa.champions", "soccer/uefa.europa", "soccer/ger.dfb_pokal", "tennis/atp"),
            SportWeekLogic.leaguesOfFavorites(listOf("tennis/atp", "soccer/ger.1", "golf/off"), listOf("soccer/ger.1", "soccer/ger.1"), on))
        assertEquals(emptyList<String>(), SportWeekLogic.leaguesOfFavorites(emptyList(), emptyList(), on))
    }

    /** The numbers of requests named in the task file. */
    @Test fun theRequestsOfAWeekWithTheLeaguesAsInstalled() {
        val off = SportData.EXTRA_NAMES + SportSourceLogic.LEAGUES.map { it.name }
        val fresh = SportData.LEAGUES.filter { it.name !in off }.map { League(it.path, it.kind == SportData.KIND_TEAM) }
        fun requests(paths: List<String>) = fresh.filter { it.path in paths }.sumOf { if (it.byDay) SportWeekLogic.DAYS else 1 }
        assertEquals(111, requests(fresh.map { it.path }))
        assertEquals(21, requests(SportWeekLogic.leaguesOfFavorites(emptyList(), listOf("soccer/ger.1"), fresh)))
        assertEquals(7, requests(SportWeekLogic.leaguesOfFavorites(listOf("soccer/ger.1"), emptyList(), fresh)))
        assertEquals(105, requests(SportWeekLogic.leaguesOfTeam("", fresh)))
    }

    @Test fun aTeamThatIsNoFavoriteAnyMoreLeadsBackToTheFavorites() {
        assertEquals("halvern", SportWeekLogic.choice("halvern", listOf("halvern")))
        assertEquals(SportWeekLogic.FAVORITES, SportWeekLogic.choice("halvern", listOf("other")))
        assertEquals(SportWeekLogic.ALL, SportWeekLogic.choice(SportWeekLogic.ALL, emptyList()))
    }

    // ───────── The list ─────────

    @Test fun headingsStandAboveTheirRows() {
        assertEquals(listOf(0, 4, 5, 8), SportWeekLogic.headings(0, listOf(3, 0, 2, 1)))
        assertEquals(listOf(1, 5), SportWeekLogic.headings(1, listOf(3, 0)))
        assertEquals(emptyList<Int>(), SportWeekLogic.headings(1, emptyList()))
    }

    @Test fun daysOnTheScreen() {
        val heads = SportWeekLogic.headings(0, listOf(3, 0, 2, 1))   // 0..3, 4, 5..7, 8..9
        assertEquals(listOf(0), SportWeekLogic.onScreen(heads, 10, 0, 3))
        assertEquals(listOf(0, 1, 2), SportWeekLogic.onScreen(heads, 10, 3, 5))
        assertEquals(listOf(3), SportWeekLogic.onScreen(heads, 10, 8, 9))
    }

    @Test fun onlyTheWeekOnANarrowTouchScreenNeedsTwoLines() {
        assertTrue(SportFrameLogic.weekInTwoLines(week = true, touch = true, narrow = true))
        assertFalse(SportFrameLogic.weekInTwoLines(week = false, touch = true, narrow = true))
        assertFalse(SportFrameLogic.weekInTwoLines(week = true, touch = false, narrow = true))
        assertFalse(SportFrameLogic.weekInTwoLines(week = true, touch = true, narrow = false))
    }
}
