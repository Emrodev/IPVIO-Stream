package com.ipvio.stream

/**
 * T-336: rules of the Sports Hub Overview that need no Android (`SportOverviewLogicTest`).
 */
object SportOverviewLogic {
    /**
     * The model on screen was built from no games, but the feed has games now: the new build is still running. The Overview
     * shows "Loading games" then, not "No games found today" (that message stood there for about 15 s after a cold start).
     */
    fun waitingForBuild(modelSourceGames: Int, feedGames: Int): Boolean = modelSourceGames == 0 && feedGames > 0

    /**
     * T-336 (variant 1b): the featured game shown by a quick build (before channel matching was ready) stays when the full
     * build arrives, as long as it is still among [games] and has not ended. Null: no kept game, the normal choice applies.
     */
    fun <G> keptTop(pinKey: String?, games: List<G>, key: (G) -> String, ended: (G) -> Boolean): G? =
        if (pinKey == null) null else games.firstOrNull { key(it) == pinKey && !ended(it) }

    /** A game as the choice of the featured game sees it. [popularity]: lower is more popular. [solo] = no two teams (race, golf). */
    class Candidate<G>(val game: G, val state: Int, val scheduled: Boolean, val solo: Boolean, val fav: Boolean, val popularity: Int, val start: Long)

    /**
     * The featured game: one the user can watch comes first ([hasChannel]), in the order running favourite, running top competition, next
     * favourite, next top competition. Without any channel the same order over all games, then any running event, at last the latest result.
     */
    fun <G> featured(games: List<Candidate<G>>, hasChannel: (G) -> Boolean): G? {
        fun pick(live: List<Candidate<G>>, up: List<Candidate<G>>): Candidate<G>? =
            live.firstOrNull { it.fav } ?: live.minByOrNull { it.popularity }
                ?: up.firstOrNull { it.fav } ?: up.minWithOrNull(compareBy({ it.popularity }, { it.start }))
        val live = games.filter { it.state == 1 && !it.solo }
        val up = games.filter { it.state == 0 && it.scheduled && !it.solo }.sortedBy { it.start }
        return (pick(live.filter { hasChannel(it.game) }, up.filter { hasChannel(it.game) })
            ?: pick(live, up)
            ?: games.firstOrNull { it.state == 1 }
            ?: games.filter { it.state == 2 && !it.solo }.maxByOrNull { it.start })?.game
    }

    /** "Live now": the games on the user's channels first, then the others; the order inside both parts is kept. */
    fun <G> watchableFirst(live: List<G>, hasChannel: (G) -> Boolean): List<G> = live.partition(hasChannel).let { it.first + it.second }

    /** T-749: how many games "Today for you", "Exciting now" (T-745), "On now", "Up next" and the results show on the overview. */
    const val YOURS = 3
    const val EXCITING = 4
    const val LIVE = 6
    const val NEXT = 8

    /** T-749: the games of the overview, part by part. [yours] null = no "Today for you". [running] = all running games, [moreLive] = some of them stand nowhere on the page. */
    class Parts<G>(val top: G?, val yours: List<G>?, val live: List<G>, val upcoming: List<G>, val finals: List<G>, val running: Int, val moreLive: Boolean, val exciting: List<G> = emptyList(), val again: List<G> = emptyList()) {
        /** The lists of games in the order of the page. */
        fun lists(order: List<SportHubLogic.Section>): List<List<G>> = order.mapNotNull {
            when (it) { SportHubLogic.Section.EXCITING -> exciting; SportHubLogic.Section.LIVE -> live; SportHubLogic.Section.UPCOMING -> upcoming; SportHubLogic.Section.AGAIN -> again; SportHubLogic.Section.FINALS -> finals; else -> null }
        }
        /** Games on the card and beside it. */
        val beside: Int get() = (if (top == null) 0 else 1) + yours.orEmpty().size
    }

    /**
     * T-749 (step 3): the parts of the overview with every game once. [order] = the parts that are shown, in the user's order: a part leaves out
     * what an earlier one shows and fills up from the rest of its list. The featured game [top] is kept for its card wherever that stands; a
     * part that is not shown keeps nothing back. [withYours] = "Today for you" stands beside the card. When all of the user's games stand
     * elsewhere, it is left out (null); when there are none at all, it stays and says so (empty list).
     *
     * T-745: the games of [exciting] also stand in [live], the one exception, so nothing jumps there when a game gets close. Four of them, or two
     * (one line) when the page would fall below [MIN_GAMES] different games with four; one column has no such limit.
     *
     * T-749 (step 4): [again] = finished games the user can watch from the start; the results leave them out, also when they stand above. [count] = games
     * per part the user chose, 0 = automatic.
     */
    fun <G> once(
        order: List<SportHubLogic.Section>, top: G?, withYours: Boolean, yours: List<G>, live: List<G>, upcoming: List<G>, finals: List<G>,
        exciting: List<G> = emptyList(), columns: Int = 2, again: List<G> = emptyList(), count: Int = 0, key: (G) -> String
    ): Parts<G> {
        fun with(most: Int) = onceWith(order, top, withYours, yours, live, upcoming, finals, exciting, most, again, count, key)
        val full = with(if (count > 0) minOf(EXCITING, count) else EXCITING)
        if (full.exciting.size <= 2 || columns < 2 || count > 0) return full
        fun games(p: Parts<G>) = inSight(p.lists(order), p.beside, false) { "" }
        val n = games(full)
        if (n >= MIN_GAMES) return full
        return with(2).takeIf { games(it) > n } ?: full
    }

    /** [once] with at most [most] games in "Exciting now" and [count] in every other part (0 = [LIVE] and [NEXT]). */
    private fun <G> onceWith(
        order: List<SportHubLogic.Section>, top: G?, withYours: Boolean, yours: List<G>, live: List<G>, upcoming: List<G>, finals: List<G>,
        exciting: List<G>, most: Int, again: List<G>, count: Int, key: (G) -> String
    ): Parts<G> {
        val seen = HashSet<String>()
        val card = top?.takeIf { SportHubLogic.Section.FEATURED in order }
        card?.let { seen.add(key(it)) }
        fun take(list: List<G>, max: Int): List<G> {
            val out = ArrayList<G>()
            for (g in list) if (out.size < max && seen.add(key(g))) out.add(g)
            return out
        }
        // Games of "Exciting now" and of "On now": these two may share games, no other part may
        var hot = emptyList<G>()
        val shared = HashSet<String>()
        var mine: List<G>? = null
        var on = emptyList<G>()
        var next = emptyList<G>()
        var rerun = emptyList<G>()
        var done = emptyList<G>()
        val most8 = if (count > 0) count else NEXT
        var more = false
        for (s in order) when (s) {
            SportHubLogic.Section.FEATURED -> if (card != null && withYours) mine = take(yours.filter { key(it) !in shared }, YOURS).takeIf { it.isNotEmpty() || yours.isEmpty() }
            SportHubLogic.Section.EXCITING -> {
                val onLive = on.mapTo(HashSet(), key)
                hot = exciting.filter { key(it) !in seen || key(it) in onLive }.take(most)
                hot.mapTo(shared, key)
            }
            SportHubLogic.Section.LIVE -> { on = take(live, if (count > 0) count else LIVE); more = live.any { key(it) !in seen } }
            SportHubLogic.Section.UPCOMING -> next = take(upcoming, most8)
            SportHubLogic.Section.AGAIN -> rerun = take(again, most8)
            SportHubLogic.Section.FINALS -> {
                val kept = if (SportHubLogic.Section.AGAIN in order) again.map(key).filter { it !in seen }.take(most8).toSet() else emptySet()
                done = take(finals.filter { key(it) !in kept }, most8)
            }
            SportHubLogic.Section.CHANNELS, SportHubLogic.Section.TABLE, SportHubLogic.Section.NEWS -> Unit
        }
        return Parts(card, mine, on, next, done, live.size, more, hot, rerun)
    }

    /** B-482: so many different games stand on the overview on a 960x540 TV in the size "Compact", if there are so many. */
    const val MIN_GAMES = 14

    /** Height in dp below the frame of the hub on that TV, the part of it the featured game with "Today for you" takes, and the headings of the first and of a later part. */
    private const val PAGE = 504
    private const val CARD = 115
    private val HEADS = 36 to 32

    /** Different games in sight with or without the competitions as headings. [beside] = games on the card and beside it. */
    fun <G> inSight(parts: List<List<G>>, beside: Int, headings: Boolean, titleOf: (G) -> String): Int =
        beside + SportRowLogic.inFull(parts, 2, headings, PAGE - CARD, HEADS, titleOf).distinct().size

    /**
     * T-749 (step 3): may the competitions stand as headings in [parts] (in the order of the page)? Only while [MIN_GAMES] games stay in sight,
     * or as many as there would be without them: a day with many small competitions would lose up to five games to headings.
     */
    fun <G> headingsFit(parts: List<List<G>>, beside: Int, titleOf: (G) -> String): Boolean {
        val with = inSight(parts, beside, true, titleOf)
        return with >= MIN_GAMES || with >= inSight(parts, beside, false, titleOf)
    }

    /** T-749: "Up next" below the running games: a game that starts within this time (seconds) … */
    const val SOON = 3 * 3600L
    /** … but at least so many of today, and never more than the second number. */
    const val SOON_MIN = 8
    const val SOON_MAX = 20

    /** T-749: the games of [upcoming] (sorted by start) that stand below the running ones on the Live tab at [now]. */
    fun <G> soon(upcoming: List<G>, now: Long, start: (G) -> Long): List<G> =
        upcoming.filterIndexed { i, g -> i < SOON_MIN || start(g) - now <= SOON }.take(SOON_MAX)

    /**
     * T-336: the same channels as `items.filter { live && (re(group) || re(title)) }`, but the group test runs once per
     * distinct group (a playlist has tens of thousands of channels and only a few hundred or thousand groups).
     */
    fun <T> filterByGroup(items: List<T>, live: (T) -> Boolean, group: (T) -> String, title: (T) -> String, test: (String) -> Boolean): List<T> {
        val byGroup = HashMap<String, Boolean>()
        return items.filter { i -> live(i) && (byGroup.getOrPut(group(i)) { test(group(i)) } || test(title(i))) }
    }
}
