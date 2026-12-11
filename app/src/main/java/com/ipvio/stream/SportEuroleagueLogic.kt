package com.ipvio.stream

import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * T-222: pure logic for EuroLeague and EuroCup games from the public EuroLeague game feed (feeds.incrowdsports.com,
 * no key). No Android imports, covered by JVM tests ([SportEuroleagueLogicTest]). The network part is [SportEuroleague].
 *
 * The feed is **unofficial and undocumented**. The field names below are **unverified** against the live service from
 * this repository (the build sandbox cannot reach it); they come from open-source projects that read the same feed:
 * `data[]` with `code`, `identifier`, `date` (ISO, UTC), `status` ("confirmed" before, "result" after a game),
 * `round.round`, `phaseType.code`, `home`/`away` with `code`, `name`, `abbreviatedName`, `editorialName`, `tla`, `score`,
 * `quarters.q1 … ot5`, `imageUrls.crest`, and `venue.name`. The live fields (`quarter`, `remainingTime`, `minute`) are
 * the least certain. Every field is optional: a missing or null value never throws, it only leaves the value empty.
 */
object SportEuroleagueLogic {
    const val EUROLEAGUE = "E"
    const val EUROCUP = "U"

    private const val FEED = "https://feeds.incrowdsports.com/provider/euroleague-feeds/v2/competitions/"

    /** Games per page of the season list. */
    const val PAGE_SIZE = 100
    /** Safety stop for the season list (a season has about 400 games). */
    const val MAX_PAGES = 8

    /**
     * Season start year to use instead of the automatic one (e.g. "2026" for 2026-27), empty = automatic.
     * Change here if the feed switches seasons at another time than [seasonYear] expects.
     */
    const val SEASON_OVERRIDE = ""

    /** A game counts as "starting soon" (fast refresh) this many seconds before the start. */
    const val SOON_SEC = 600L
    /** After the start without a result the game is treated as possibly running for at most this long. */
    const val MAX_GAME_SEC = 3 * 3600L

    class Side(
        val code: String, val name: String, val short: String, val abbr: String, val crest: String?,
        /** Points as delivered; null when missing. Before the start the feed sends 0, see [scoreText]. */
        val score: Int?,
        /** Points per quarter and overtime in order; stops at the first missing value. */
        val quarters: List<Int>
    )

    class Game(
        val code: Int, val identifier: String, val start: Long, val status: String,
        val quarter: Int, val clock: String, val home: Side, val away: Side,
        val venue: String, val round: Int, val phase: String, val roundName: String
    ) {
        /** Unique within one competition and season. */
        val key: String get() = identifier.ifBlank { code.toString() }
    }

    class Page(val games: List<Game>, val total: Int)

    /** Start year of the season on [nowMs]: from August on the season that starts this year, before that last year's. */
    fun seasonYear(nowMs: Long, override: String = SEASON_OVERRIDE): Int {
        override.trim().toIntOrNull()?.let { return it }
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        cal.timeInMillis = nowMs
        return if (cal.get(Calendar.MONTH) >= Calendar.AUGUST) cal.get(Calendar.YEAR) else cal.get(Calendar.YEAR) - 1
    }

    /** Season code of the feed, e.g. "E2026" for EuroLeague 2026-27 or "U2026" for EuroCup. */
    fun seasonCode(comp: String, nowMs: Long, override: String = SEASON_OVERRIDE): String = comp + seasonYear(nowMs, override)

    fun gamesUrl(comp: String, season: String, offset: Int, limit: Int = PAGE_SIZE): String =
        "$FEED$comp/seasons/$season/games?limit=$limit&offset=$offset"

    /** Games of one round (used for the fast refresh while a game is live). */
    fun roundUrl(comp: String, season: String, phase: String, round: Int): String =
        "$FEED$comp/seasons/$season/games?roundNumber=$round" + (if (phase.isNotBlank()) "&phaseTypeCode=$phase" else "")

    /** Reads one page of the games list. Entries without a game code or without both team names are skipped. */
    fun parsePage(json: String): Page {
        val o = JSONObject(json)
        val arr = o.optJSONArray("data")
        val out = ArrayList<Game>()
        if (arr != null) for (i in 0 until arr.length()) {
            val g = arr.optJSONObject(i) ?: continue
            try { parseGame(g)?.let { out.add(it) } } catch (_: Exception) { }
        }
        val total = o.optJSONObject("metadata")?.let { m -> intOf(m, "totalItems") } ?: -1
        return Page(out, total)
    }

    fun parseGame(g: JSONObject): Game? {
        val code = intOf(g, "code") ?: return null
        val home = side(g.optJSONObject("home")) ?: return null
        val away = side(g.optJSONObject("away")) ?: return null
        val round = g.optJSONObject("round")
        return Game(
            code, str(g, "identifier"), parseDate(str(g, "date")), str(g, "status"),
            intOf(g, "quarter") ?: 0, str(g, "remainingTime").ifBlank { str(g, "minute") },
            home, away, str(g.optJSONObject("venue"), "name"),
            (round?.let { intOf(it, "round") } ?: intOf(g, "roundNumber")) ?: 0,
            str(g.optJSONObject("phaseType"), "code"),
            str(round, "name")
        )
    }

    private fun side(t: JSONObject?): Side? {
        if (t == null) return null
        val name = str(t, "name").ifBlank { str(t, "editorialName") }.ifBlank { str(t, "abbreviatedName") }
        if (name.isBlank()) return null
        val short = str(t, "editorialName").ifBlank { str(t, "abbreviatedName") }.ifBlank { name }
        val q = t.optJSONObject("quarters")
        val quarters = ArrayList<Int>()
        if (q != null) for (k in QUARTER_KEYS) quarters.add(intOf(q, k) ?: break)
        return Side(str(t, "code"), name, short, str(t, "tla").ifBlank { str(t, "code") },
            str(t.optJSONObject("imageUrls"), "crest").ifBlank { str(t.optJSONObject("images"), "crest") }.ifBlank { null },
            intOf(t, "score"), quarters)
    }

    private val QUARTER_KEYS = listOf("q1", "q2", "q3", "q4", "ot1", "ot2", "ot3", "ot4", "ot5")

    /** String value or "" for a missing or JSON null value (optString would return "null"). */
    private fun str(o: JSONObject?, k: String): String {
        if (o == null || o.isNull(k)) return ""
        return o.opt(k)?.toString()?.trim().orEmpty()
    }

    /** Whole number from a number or a numeric string; null when missing, JSON null or not a number. */
    private fun intOf(o: JSONObject, k: String): Int? {
        if (o.isNull(k)) return null
        return when (val v = o.opt(k)) {
            is Number -> v.toInt()
            is String -> v.trim().toIntOrNull()
            else -> null
        }
    }

    /** ISO time ("2026-10-02T18:00:00.000Z", with or without milliseconds or offset) in seconds; 0 when unreadable. */
    fun parseDate(s: String): Long {
        if (s.isBlank()) return 0L
        for (f in listOf("yyyy-MM-dd'T'HH:mm:ss.SSSXXX", "yyyy-MM-dd'T'HH:mm:ssXXX", "yyyy-MM-dd'T'HH:mmXXX", "yyyy-MM-dd'T'HH:mm:ss")) {
            try {
                val d = SimpleDateFormat(f, Locale.US)
                d.timeZone = TimeZone.getTimeZone("UTC")
                d.isLenient = false
                return (d.parse(s)?.time ?: continue) / 1000
            } catch (_: Exception) { }
        }
        return 0L
    }

    private fun status(g: Game) = g.status.lowercase(Locale.ROOT)

    fun postponed(g: Game) = status(g).contains("postpon")
    fun cancelled(g: Game) = status(g).contains("cancel")

    /**
     * 0 = not started, 1 = running, 2 = finished (same values as [SportData.Game.state]).
     * Finished on a result status. Running on a live status or a quarter number; also when the start has passed,
     * no result has come yet and points are on the board (the feed may keep "confirmed" during the game).
     */
    fun state(g: Game, nowSec: Long): Int {
        val s = status(g)
        if (s == "result" || s == "finished" || s == "final" || s == "played") return 2
        if (postponed(g) || cancelled(g)) return 0
        if (s == "live" || s == "playing" || s == "inprogress" || s == "in_progress" || s == "in progress") return 1
        val started = g.start in 1..nowSec
        if (started && g.quarter > 0) return 1
        val points = (g.home.score ?: 0) + (g.away.score ?: 0)
        // Points without a result status: running, or (long after the start) a result the feed did not mark
        if (started && points > 0) return if (nowSec - g.start < MAX_GAME_SEC) 1 else 2
        return 0
    }

    /** ESPN-style status name so the shared UI shows "Postponed" or "Cancelled"; empty otherwise. */
    fun statusName(g: Game): String = when {
        postponed(g) -> "STATUS_POSTPONED"
        cancelled(g) -> "STATUS_CANCELED"
        else -> ""
    }

    /** Score as text: none before the start (the feed sends 0:0 for games not played yet). */
    fun scoreText(s: Side, state: Int): String? = if (state == 0) null else s.score?.toString()

    /** Short live detail, e.g. "Q3 04:12" or "OT1"; empty when the feed gives no quarter. Language-neutral on purpose. */
    fun detail(g: Game, state: Int): String {
        if (state != 1 || g.quarter <= 0) return ""
        val p = if (g.quarter > 4) "OT" + (g.quarter - 4) else "Q" + g.quarter
        return if (g.clock.isNotBlank()) "$p ${g.clock}" else p
    }

    /** Points per quarter as text for the Match Center; empty before the start. */
    fun lines(s: Side, state: Int): List<String> = if (state == 0) emptyList() else s.quarters.map { it.toString() }

    /** Winner flag: only for a finished game with two scores that differ. */
    fun homeWins(g: Game, state: Int): Boolean = state == 2 && (g.home.score ?: -1) > (g.away.score ?: -1) && g.away.score != null
    fun awayWins(g: Game, state: Int): Boolean = state == 2 && (g.away.score ?: -1) > (g.home.score ?: -1) && g.home.score != null

    /**
     * Does the game need the fast refresh? Live, starting within [SOON_SEC], or started without a result yet
     * (for at most [MAX_GAME_SEC]). Postponed and cancelled games never do.
     */
    fun hot(g: Game, nowSec: Long): Boolean {
        if (g.start <= 0 || postponed(g) || cancelled(g)) return false
        return when (state(g, nowSec)) {
            1 -> true
            2 -> false
            else -> g.start - nowSec <= SOON_SEC && nowSec - g.start < MAX_GAME_SEC
        }
    }

    /** Rounds (phase, round) that hold a hot game; these are fetched again during the fast refresh. */
    fun hotRounds(games: List<Game>, nowSec: Long): Set<Pair<String, Int>> =
        games.filter { it.round > 0 && hot(it, nowSec) }.map { it.phase to it.round }.toSet()

    /** Newer entries replace older ones with the same key; the order follows the start time. */
    fun merge(old: List<Game>, fresh: List<Game>): List<Game> {
        val m = LinkedHashMap<String, Game>()
        old.forEach { m[it.key] = it }
        fresh.forEach { m[it.key] = it }
        return m.values.sortedBy { it.start }
    }
}
