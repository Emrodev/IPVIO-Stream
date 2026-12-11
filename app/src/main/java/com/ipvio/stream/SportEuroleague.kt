package com.ipvio.stream

import okhttp3.Request

/**
 * T-222: EuroLeague and EuroCup games from the public EuroLeague game feed (feeds.incrowdsports.com, no key). Second
 * source of the sports area next to ESPN; used only for leagues with [SportData.League.el] set. Parsing and the rules
 * for live games are in [SportEuroleagueLogic] (field names **unverified**, see there).
 *
 * Loading: the whole season list is kept per competition and loaded again at most every [SEASON_MAX_AGE_MS]. While a
 * game is live or starts within minutes ([SportEuroleagueLogic.hot]), only the rounds of those games are loaded again,
 * as often as the caller asks (the Sports Hub asks every 20 s then, see [SportFeed.interval]). On an error the last
 * list is kept. Calls run on the IO dispatcher of the callers ([SportData.fetch]); nothing runs while the sports area
 * is closed, apart from the score alerts, which use the same [SportData.fetch].
 *
 * Not used: the per-game statistics address of api-live.euroleague.net (box score); its structure is not verified.
 */
object SportEuroleague {
    private const val SEASON_MAX_AGE_MS = 600_000L

    private class Season(val code: String, val loadedAt: Long, val games: List<SportEuroleagueLogic.Game>, val roundAt: Map<Pair<String, Int>, Long>)

    private val seasons = HashMap<String, Season>()

    private fun get(url: String): String? = try {
        val req = Request.Builder().url(url).header("User-Agent", "IPVIO-Stream").header("Accept", "application/json").build()
        Net.withTimeouts(8, 12).newCall(req).execute().use { r ->
            if (r.isSuccessful) r.body?.string().orEmpty() else { SportData.lastError = "HTTP " + r.code; null }
        }
    } catch (e: Exception) { SportData.lastError = e.javaClass.simpleName; null }

    /** All pages of the season list. null = the first page failed. Stops when a page brings no new game. */
    private fun loadSeason(comp: String, code: String): List<SportEuroleagueLogic.Game>? {
        val all = LinkedHashMap<String, SportEuroleagueLogic.Game>()
        var offset = 0
        for (p in 0 until SportEuroleagueLogic.MAX_PAGES) {
            val body = get(SportEuroleagueLogic.gamesUrl(comp, code, offset)) ?: return if (p == 0) null else all.values.toList()
            val page = try { SportEuroleagueLogic.parsePage(body) } catch (_: Exception) { return if (p == 0) null else all.values.toList() }
            val before = all.size
            page.games.forEach { all[it.key] = it }
            offset += SportEuroleagueLogic.PAGE_SIZE
            // Last page, an empty page, or a feed that ignores the offset (same games again)
            if (page.games.isEmpty() || all.size == before || (page.total in 0..offset)) break
        }
        return all.values.toList()
    }

    /**
     * Current games of [l]: the season list, with the rounds of hot games loaded again when they are older than [maxAgeMs].
     * null = the feed could not be reached and nothing is cached.
     */
    private fun games(l: SportData.League, maxAgeMs: Long): List<SportEuroleagueLogic.Game>? {
        val nowMs = System.currentTimeMillis()
        val nowSec = nowMs / 1000
        val code = SportEuroleagueLogic.seasonCode(l.el, nowMs)
        var s = synchronized(seasons) { seasons[l.el] }?.takeIf { it.code == code }
        var justLoaded = false
        if (s == null || nowMs - s.loadedAt >= SEASON_MAX_AGE_MS) {
            val list = loadSeason(l.el, code)
            if (list == null) {
                if (s == null) return null
            } else {
                s = Season(code, nowMs, SportEuroleagueLogic.merge(emptyList(), list), emptyMap())
                justLoaded = true
            }
        }
        val cur = s ?: return null
        var games = cur.games
        val roundAt = HashMap(cur.roundAt)
        // The season list loaded in this call is fresh already; otherwise load the rounds of hot games again
        if (!justLoaded) for ((phase, round) in SportEuroleagueLogic.hotRounds(games, nowSec)) {
            val at = roundAt[phase to round] ?: cur.loadedAt
            if (nowMs - at < maxAgeMs) continue
            val body = get(SportEuroleagueLogic.roundUrl(l.el, code, phase, round)) ?: continue
            val fresh = try { SportEuroleagueLogic.parsePage(body).games } catch (_: Exception) { continue }
            games = SportEuroleagueLogic.merge(games, fresh)
            roundAt[phase to round] = nowMs
        }
        synchronized(seasons) { seasons[l.el] = Season(code, cur.loadedAt, games, roundAt) }
        return games
    }

    /** Games of [l] on day [ymd] (yyyyMMdd) as sports area games. null = the feed could not be reached. */
    fun day(l: SportData.League, ymd: String, maxAgeMs: Long): List<SportData.Game>? {
        val all = games(l, maxAgeMs) ?: return null
        val nowSec = System.currentTimeMillis() / 1000
        val (s, e) = SportData.dayRange(ymd, General.zone())
        return all.filter { it.start in s until e }.map { toGame(it, l, nowSec) }
    }

    /**
     * A team with name, short name, abbreviation and crest. No ID, so the ESPN team and player pages are never opened
     * for it; favorites still work, they are keyed by the name.
     */
    private fun team(t: SportEuroleagueLogic.Side, state: Int, winner: Boolean) =
        SportData.Team(t.name, t.short, t.abbr, t.crest, SportEuroleagueLogic.scoreText(t, state), winner)

    private fun toGame(g: SportEuroleagueLogic.Game, l: SportData.League, nowSec: Long): SportData.Game {
        val st = SportEuroleagueLogic.state(g, nowSec)
        return SportData.Game(
            l.el + "-" + g.key, l.name, l.catName, g.start, st, SportEuroleagueLogic.detail(g, st),
            team(g.home, st, SportEuroleagueLogic.homeWins(g, st)), team(g.away, st, SportEuroleagueLogic.awayWins(g, st)),
            statusName = SportEuroleagueLogic.statusName(g), clock = if (st == 1) g.clock else "", period = if (st == 1) g.quarter else 0,
            homeLines = SportEuroleagueLogic.lines(g.home, st), awayLines = SportEuroleagueLogic.lines(g.away, st),
            venue = g.venue, note = g.roundName
        )
    }
}
