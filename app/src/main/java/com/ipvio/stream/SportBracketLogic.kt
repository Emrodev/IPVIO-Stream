package com.ipvio.stream

import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.TimeZone
import java.util.concurrent.ConcurrentHashMap

/**
 * T-748: knockout rounds of a soccer competition. Pure logic, no Android, covered by SportBracketLogicTest.
 * The rounds come from the calendar of a scoreboard answer, the games name their round in `season.slug`.
 */
object SportBracketLogic {
    /** One calendar entry; [start] and [end] in seconds, [key] in the form of `season.slug`. */
    class Round(val key: String, val label: String, val start: Long, val end: Long)

    /** What the service says about the pair a game belongs to. A missing field stays null or empty. */
    class TieInfo(
        val homeAggregate: Int?, val awayAggregate: Int?, val homeShootout: Int?, val awayShootout: Int?,
        /** Team that went through: winner of the finished series, or the competitor marked "advance". */
        val throughId: String,
        /** Team that won this game; counts only for a pair with a single game. */
        val wonId: String
    )

    /** A pair of a round. [first] and [second] are home and away of the first leg; numbers are in this order. */
    class Matchup(
        val first: SportData.Team, val second: SportData.Team, val legs: List<SportData.Game>,
        val aggregate: Pair<Int, Int>?, val shootout: Pair<Int, Int>?, val winnerId: String
    ) {
        val twoLegs: Boolean get() = legs.size > 1 || legs.any { it.leg > 0 }
        val key: String get() = legs.first().key
    }

    private val RX_GAP = Regex("[^a-z0-9]+")

    /** "Rd of 16" → "round-of-16", "3rd-Place Match" → "3rd-place-match". */
    fun keyOf(label: String): String = label.trim().lowercase().replace("rd of", "round of").replace(RX_GAP, "-")

    /** Calendar entries of a scoreboard answer; empty for a league whose calendar lists days. */
    fun rounds(answer: JSONObject, date: (String) -> Long): List<Round> {
        val calendar = answer.optJSONArray("leagues")?.optJSONObject(0)?.optJSONArray("calendar")
        return objects(calendar).flatMap { objects(it.optJSONArray("entries")) }.mapNotNull { e ->
            val label = e.optString("label")
            val start = date(e.optString("startDate"))
            val end = date(e.optString("endDate"))
            if (label.isBlank() || start <= 0 || end <= start) null else Round(keyOf(label), label, start, end)
        }
    }

    private val NAMED = setOf("knockout-round-playoffs", "round-of-32", "round-of-16", "quarterfinals", "semifinals", "3rd-place-match", "final")
    private val NUMBERED = setOf("second-round", "third-round", "fourth-round", "fifth-round")

    /**
     * The knockout rounds from the round of 32 on. National cups number their rounds, so the two entries before the
     * quarterfinals count too ("Second Round" of the DFB-Pokal is its round of 32, "Fourth Round" that of the FA Cup).
     */
    fun knockout(all: List<Round>): List<Round> {
        if (all.none { it.key == "quarterfinals" || it.key == "semifinals" || it.key == "final" }) return emptyList()
        val numbered = HashSet<String>()
        val quarter = all.indexOfFirst { it.key == "quarterfinals" }
        for (i in quarter - 1 downTo maxOf(0, quarter - 2)) {
            val k = all[i].key
            if (k in NUMBERED) numbered.add(k) else if (k !in NAMED) break
        }
        return all.filter { it.key in NAMED || it.key in numbered }
    }

    /** Has the page a tab? Only when a knockout round has started or a loaded game names it. */
    fun hasTab(rounds: List<Round>, now: Long, seen: Set<String>): Boolean = rounds.any { it.start <= now || it.key in seen }

    /**
     * The round chosen at first: the one that started last. With "Hide results" the earliest unfinished round, so no
     * later pair tells who won; when all are finished, the first one.
     */
    fun openAt(rounds: List<Round>, now: Long, hideResults: Boolean): Int =
        (if (hideResults) rounds.indexOfFirst { it.end > now } else rounds.indexOfLast { it.start <= now }).coerceAtLeast(0)

    /** Games of [round]: by their slug; a slug the calendar does not know is placed by date. */
    fun gamesOf(round: Round, all: List<Round>, games: List<SportData.Game>): List<SportData.Game> {
        val known = all.mapTo(HashSet()) { it.key }
        return games.filter { g ->
            val key = if (g.round in known) g.round else all.filter { g.start >= it.start && g.start <= it.end }.maxByOrNull { it.start }?.key
            key == round.key
        }.distinctBy { it.id }
    }

    private fun id(t: SportData.Team) = t.id.ifBlank { t.name }

    /** Games of one round to pairs, by the two teams; in the order of the first leg. */
    fun matchups(games: List<SportData.Game>): List<Matchup> =
        games.sortedWith(compareBy({ it.start }, { it.id }))
            .groupBy { g -> listOf(id(g.home), id(g.away)).sorted() }
            .values.map { matchup(it) }

    private fun matchup(games: List<SportData.Game>): Matchup {
        // A postponed or abandoned game that is played again stands once: the latest per leg and home team
        val legs = games.associateBy { it.leg to id(it.home) }.values.sortedWith(compareBy({ it.leg }, { it.start }))
        val first = legs.first().home
        val second = legs.first().away
        val twoLegs = legs.size > 1 || legs.first().leg > 0
        val latest = legs.asReversed()
        fun inOrder(g: SportData.Game, home: Int?, away: Int?): Pair<Int, Int>? =
            if (home == null || away == null) null else if (id(g.home) == id(first)) home to away else away to home
        // Aggregate and shootout come from the service only, never added up here
        val aggregate = if (!twoLegs) null else latest.firstNotNullOfOrNull { g -> g.tie?.let { inOrder(g, it.homeAggregate, it.awayAggregate) } }
        val shootout = latest.firstNotNullOfOrNull { g -> g.tie?.let { inOrder(g, it.homeShootout, it.awayShootout) } }
        val through = latest.firstNotNullOfOrNull { g -> g.tie?.throughId?.takeIf { it.isNotBlank() } }
        val winner = through ?: if (twoLegs) "" else legs.first().takeIf { it.state == 2 }?.tie?.wonId.orEmpty()
        return Matchup(first, second, legs, aggregate, shootout, winner)
    }

    private fun utc() = Calendar.getInstance(TimeZone.getTimeZone("UTC"))

    private fun month(sec: Long): Int = utc().run { timeInMillis = sec * 1000; get(Calendar.YEAR) * 12 + get(Calendar.MONTH) }

    /**
     * The months (yyyyMM) that hold the games of [r]. A round ends in the morning (UTC) of the following day, so eight
     * hours are taken off the end: an end on the first of a month does not ask for that month.
     */
    fun months(r: Round): List<String> {
        val from = month(r.start)
        val to = maxOf(from, month(r.end - 8 * 3600))
        return (from..minOf(to, from + 3)).map { "%04d%02d".format(java.util.Locale.US, it / 12, it % 12 + 1) }
    }

    /** Is the month [yyyymm] over (with one day of reserve for the time zones)? */
    fun monthOver(yyyymm: String, now: Long): Boolean {
        val next = utc().apply { clear(); set(yyyymm.take(4).toInt(), yyyymm.drop(4).toInt() - 1, 1); add(Calendar.MONTH, 1) }
        return now > next.timeInMillis / 1000 + 86_400
    }

    /** Fields of one event for [TieInfo]. */
    fun tie(competition: JSONObject, home: JSONObject, away: JSONObject): TieInfo {
        fun number(o: JSONObject?, name: String): Int? = o?.optDouble(name, Double.NaN)?.takeIf { !it.isNaN() }?.toInt()
        fun teamId(c: JSONObject) = c.optJSONObject("team")?.optString("id").orEmpty()
        val series = competition.optJSONObject("series")
        val sides = objects(series?.optJSONArray("competitors"))
        fun side(c: JSONObject) = sides.firstOrNull { it.optString("id") == teamId(c) }
        val seriesWinner = if (series?.optBoolean("completed") == true) sides.firstOrNull { it.optBoolean("winner") }?.optString("id").orEmpty() else ""
        val advanced = listOf(home, away).firstOrNull { it.optBoolean("advance") }?.let { teamId(it) }.orEmpty()
        val won = listOf(home, away).firstOrNull { it.optBoolean("winner") }?.let { teamId(it) }.orEmpty()
        return TieInfo(
            number(side(home), "aggregateScore"), number(side(away), "aggregateScore"),
            number(home, "shootoutScore"), number(away, "shootoutScore"),
            seriesWinner.ifBlank { advanced }, won
        )
    }

    private fun objects(a: JSONArray?): List<JSONObject> =
        if (a == null) emptyList() else (0 until a.length()).mapNotNull { a.optJSONObject(it) }

    // What the answers that were loaded anyway said, per league path, for the session: no request only to decide about the tab
    private class Known(val rounds: List<Round>, val seen: Set<String>)
    private val known = ConcurrentHashMap<String, Known>()

    /** Keeps the calendar of [answer]; an older season (a day of the archive) does not replace a newer one. */
    fun remember(path: String, answer: JSONObject, games: List<SportData.Game>, date: (String) -> Long) {
        val rounds = rounds(answer, date)
        if (rounds.isEmpty()) return
        known.compute(path) { _, old ->
            if (old != null && old.rounds.first().start > rounds.first().start) old
            else {
                val same = old?.takeIf { it.rounds.first().start == rounds.first().start }
                Known(rounds, same?.seen.orEmpty() + games.filter { it.start >= rounds.first().start }.map { it.round })
            }
        }
    }

    fun calendar(path: String): List<Round> = known[path]?.rounds.orEmpty()
    fun seen(path: String): Set<String> = known[path]?.seen.orEmpty()
}
