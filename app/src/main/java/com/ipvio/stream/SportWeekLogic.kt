package com.ipvio.stream

import java.util.Calendar
import java.util.TimeZone

/** T-756: rules of the week in the schedule of the Sports Hub (pure logic, no Android imports, covered by JVM tests). Days are offsets to today. */
object SportWeekLogic {
    const val DAYS = 7

    /** The days of a week that starts at [start]: up to [DAYS], fewer at the end of [range]. */
    fun days(start: Int, range: IntRange = SportFilterLogic.SCHEDULE_RANGE): List<Int> =
        start.coerceIn(range).let { s -> (s..minOf(s + DAYS - 1, range.last)).toList() }

    /** Start of the week after [day] was chosen: a day of the week that starts at [start] keeps it, any other day starts a new one. */
    fun startFor(day: Int, start: Int): Int = if (day in days(start)) start else day

    /** Midnight of day [offset] in seconds. Counted by the calendar: a day has 23 or 25 hours when the clocks change. */
    fun midnight(offset: Int, nowMs: Long, tz: TimeZone): Long = at(offset, 0, nowMs, tz)

    /** A time on day [offset] for its name: noon, so an hour more or less never names the day before or after. */
    fun noon(offset: Int, nowMs: Long, tz: TimeZone): Long = at(offset, 12, nowMs, tz)

    private fun at(offset: Int, hour: Int, nowMs: Long, tz: TimeZone): Long {
        val c = Calendar.getInstance(tz)
        c.timeInMillis = nowMs
        c.set(Calendar.HOUR_OF_DAY, 12)   // away from midnight first, else a step over the change of the clocks can miss a day
        c.add(Calendar.DAY_OF_YEAR, offset)
        c.set(Calendar.HOUR_OF_DAY, hour); c.set(Calendar.MINUTE, 0); c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis / 1000
    }

    /** The answer for one day of the week: its games so far, and whether every league has answered or given up ([done]). */
    class Part<T>(val games: List<T>, val done: Boolean, val failed: Boolean = false)

    /**
     * The games of every day of the week. [parts] = the answer per day (null = not asked yet), [bounds] = midnight of every day and of the one after the last.
     * The service counts days by its own clock, so a game goes to the day it is played on here; one outside the week stays on the day it was asked for.
     * A game of several days ([endOf] after [startOf]) stands on each of them. Games of a day that is still loading wait for it,
     * so nothing is added later around a game that is already on the screen; only the first day fills up.
     */
    fun <T> split(parts: List<Part<T>?>, bounds: List<Long>, keyOf: (T) -> String, startOf: (T) -> Long, endOf: (T) -> Long): List<List<T>> {
        val out = List(parts.size) { LinkedHashMap<String, T>() }
        parts.forEachIndexed { asked, p ->
            p?.games?.forEach { g ->
                val from = startOf(g)
                val to = maxOf(from, endOf(g))
                val on = parts.indices.filter { from < bounds[it + 1] && to >= bounds[it] }.ifEmpty { listOf(asked) }
                on.forEach { d -> if (d == 0 || parts[d]?.done == true) out[d][keyOf(g)] = g }
            }
        }
        return out.map { it.values.toList() }
    }

    /** Longest age (ms) of a stored day: today as in the day view, yesterday can still have running games, the others hardly change. */
    fun maxAge(day: Int): Long = when (day) { 0 -> 40_000L; -1 -> 300_000L; else -> 1_800_000L }

    // ───────── Whose games ─────────

    /** Stored in memory only: "" = favorites, [ALL] = every switched-on competition, else the key of a favorite team. */
    const val FAVORITES = ""
    const val ALL = "*"

    /** [choice] while it still exists; a team that is no favorite any more leads back to the favorites. */
    fun choice(choice: String, teams: List<String>): String = if (choice == ALL || choice in teams) choice else FAVORITES

    /** A league as far as it matters here: [byDay] = the service lists its games by day (team sports). */
    class League(val path: String, val byDay: Boolean)

    /**
     * Paths of the [leagues] in which a team saved with the league [path] can play: its own, for soccer also the cups of its country and the
     * international ones. Without a known country (saved from an international cup, or by an old version without a league) every league that fits.
     */
    fun leaguesOfTeam(path: String, leagues: List<League>): List<String> {
        if (path.isBlank()) return leagues.filter { it.byDay }.map { it.path }
        val soccer = path.startsWith(SOCCER)
        val country = country(path)
        return leagues.map { it.path }.filter { p ->
            p == path || (soccer && p.startsWith(SOCCER) && when {
                country in INTERNATIONAL -> true
                country(p) in INTERNATIONAL -> true
                // "ger.1" and "ger.2" are leagues, a team plays in one of them; "ger.dfb_pokal" is a cup
                else -> country(p) == country && p.substringAfterLast('.').toIntOrNull() == null
            })
        }
    }

    /** Leagues to ask for the favorites: the favorite [leagueFavs] and those of the favorite teams ([teamPaths]), in the order of [leagues]. */
    fun leaguesOfFavorites(leagueFavs: Collection<String>, teamPaths: Collection<String>, leagues: List<League>): List<String> {
        val want = leagueFavs.toHashSet()
        teamPaths.distinct().forEach { want.addAll(leaguesOfTeam(it, leagues)) }
        return leagues.map { it.path }.filter { it in want }
    }

    private const val SOCCER = "soccer/"
    private val INTERNATIONAL = setOf("uefa", "fifa", "conmebol")
    private fun country(path: String) = path.substringAfter('/').substringBefore('.')

    // ───────── The list ─────────

    /** Position of every day's heading in the list: [head] items above the first one, below each heading its [rows]. */
    fun headings(head: Int, rows: List<Int>): List<Int> = rows.runningFold(head) { at, n -> at + 1 + n }.dropLast(1)

    /** Which days (index) are on the screen when the list shows the items [first] to [last]; [headings] of [headings], [end] = number of items. */
    fun onScreen(headings: List<Int>, end: Int, first: Int, last: Int): List<Int> =
        headings.indices.filter { i -> headings[i] <= last && (headings.getOrNull(i + 1) ?: end) > first }
}
