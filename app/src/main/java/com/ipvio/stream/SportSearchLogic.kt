package com.ipvio.stream

/**
 * T-755: rules of the one search of the Sports Hub (pure logic, no Android imports, covered by JVM tests). Spellings come from
 * [SportShowGroupLogic.haystack] and [SportShowGroupLogic.matcher], the same as in the search of the Channels tab.
 */
object SportSearchLogic {
    /** From this many letters on something is searched. */
    const val MIN = 2
    /** From this many letters on the tables of more leagues are loaded … */
    const val MIN_LOAD = 3
    /** … after this long without typing, … */
    const val PAUSE_MS = 700L
    /** … at most this many at a time, … */
    const val PARALLEL = 3
    /** … and a league that did not answer again after this long at the earliest. */
    const val RETRY_MS = 300_000L

    const val MAX_TEAMS = 24
    const val MAX_LEAGUES = 12
    const val MAX_GAMES = 40
    const val MAX_SHOWS = 40

    /** Letters and digits of [query]; signs and spaces do not count ("!!" would match everything). */
    fun letters(query: String): Int = SportShowGroupLogic.fold(query).count { it != ' ' }
    fun searches(query: String): Boolean = letters(query) >= MIN
    fun loads(query: String): Boolean = letters(query) >= MIN_LOAD

    // ───────── teams and competitions ─────────

    /** A team or a competition: [hay] = its searchable text, [fav] = the user follows it. */
    class Named<T>(val item: T, val name: String, val hay: String, val fav: Boolean)

    /** The hits of [query]: favorites, then names in which a word starts with the text, then by name. */
    fun <T> named(list: List<Named<T>>, query: String, max: Int): List<T> {
        if (!searches(query)) return emptyList()
        val hit = SportShowGroupLogic.matcher(query)
        val first = SportShowGroupLogic.fold(query)
        fun starts(e: Named<T>) = (" " + SportShowGroupLogic.fold(e.name)).contains(" $first")
        return list.filter { hit(it.hay) }.map { it to starts(it) }
            .sortedWith(compareBy({ !it.first.fav }, { !it.second }, { it.first.name.lowercase() })).take(max).map { it.first.item }
    }

    /** Who a team is: ESPN numbers the teams of all soccer competitions together, everything else per league. */
    fun family(path: String, espn: Boolean): String = if (espn && path.startsWith("soccer/")) "soccer" else path

    private val RX_NATIONAL = Regex("soccer/[a-z]+\\.\\d+")

    /** A national league ("soccer/ger.1") comes before cups and tournaments: a team is shown and opened with its own league. */
    fun rank(path: String): Int = if (RX_NATIONAL.matches(path)) 0 else 1

    /** State of a game for the order: one that never started (postponed, or read long ago) is not the "next" one for ever. */
    fun state(state: Int, start: Long, nowSec: Long): Int = if (state == 0 && start < nowSec - LATE_SEC) 2 else state
    private const val LATE_SEC = 6 * 3600L

    /** A stand-in of the service for a team that is not known yet ("TBD", a negative number). */
    fun placeholder(id: String, name: String): Boolean = name.isBlank() || id.startsWith("-") || name.equals("TBD", ignoreCase = true)

    /**
     * Every team once; the first one stays, so the caller puts the national leagues before the cups. Same family and same number; when one of
     * the two has no number, the same name.
     */
    fun <T> teamsOnce(list: List<T>, family: (T) -> String, id: (T) -> String, name: (T) -> String): List<T> {
        val ids = HashSet<String>()
        val names = HashSet<String>()      // of all teams kept
        val unnumbered = HashSet<String>() // of the ones kept without a number
        return list.filter { t ->
            val n = family(t) + "|" + SportShowGroupLogic.fold(name(t))
            val i = id(t)
            val fresh = if (i.isBlank()) n !in names else n !in unnumbered && ids.add(family(t) + "|" + i)
            if (fresh) { names.add(n); if (i.isBlank()) unnumbered.add(n) }
            fresh
        }
    }

    // ───────── games and shows ─────────

    /** A game or a show: [state] 0 = to come, 1 = running, 2 = over. [key] = what makes it the same entry. */
    class Timed<T>(val item: T, val key: String, val hay: String, val fav: Boolean, val state: Int, val start: Long)

    /** The hits of [query], each once: favorites, running ones, next start; what is over stands at the end, the newest first. */
    fun <T> timed(list: List<Timed<T>>, query: String, max: Int): List<T> {
        if (!searches(query)) return emptyList()
        val hit = SportShowGroupLogic.matcher(query)
        return list.filter { hit(it.hay) }.distinctBy { it.key }
            .sortedWith(compareBy({ it.state == 2 }, { !it.fav }, { it.state != 1 }, { if (it.state == 2) -it.start else it.start }))
            .take(max).map { it.item }
    }

    /** [shows] without the ones whose game ([game] = its key, null = unknown) is listed already. */
    fun <T> withoutListed(shows: List<T>, listed: Set<String>, game: (T) -> String?): List<T> = shows.filter { s -> game(s).let { it == null || it !in listed } }

    // ───────── more teams ─────────

    /** The leagues whose table is asked for: not [stored], and not asked in the last [RETRY_MS] ([asked] = path to time). */
    fun toLoad(paths: List<String>, stored: (String) -> Boolean, asked: Map<String, Long>, nowMs: Long): List<String> =
        paths.distinct().filter { p -> !stored(p) && asked[p].let { it == null || nowMs - it >= RETRY_MS } }

    // ───────── states ─────────

    enum class View { START, WAIT, NOTHING, HITS }

    /** What stands below the field. [ready] = everything stored was searched, [loading] = tables of more leagues are on their way. */
    fun view(query: String, hits: Int, ready: Boolean, loading: Boolean): View = when {
        !searches(query) -> View.START
        hits > 0 -> View.HITS
        !ready || loading -> View.WAIT
        else -> View.NOTHING
    }
}
