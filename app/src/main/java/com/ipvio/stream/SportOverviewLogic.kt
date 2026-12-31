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

    /** T-749: how many games "Today for you", "On now", "Up next" and the results show on the overview. */
    const val YOURS = 3
    const val LIVE = 6
    const val NEXT = 8

    /** T-749: the games of the overview, part by part. [yours] null = no "Today for you". [running] = all running games, [moreLive] = some of them stand nowhere on the page. */
    class Parts<G>(val top: G?, val yours: List<G>?, val live: List<G>, val upcoming: List<G>, val finals: List<G>, val running: Int, val moreLive: Boolean)

    /**
     * T-749 (step 3): the parts of the overview with every game once. [order] = the parts that are shown, in the user's order: a part leaves out
     * what an earlier one shows and fills up from the rest of its list. The featured game [top] is kept for its card wherever that stands; a
     * part that is not shown keeps nothing back. [withYours] = "Today for you" stands beside the card. When all of the user's games stand
     * elsewhere, it is left out (null); when there are none at all, it stays and says so (empty list).
     */
    fun <G> once(
        order: List<SportHubLogic.Section>, top: G?, withYours: Boolean, yours: List<G>, live: List<G>, upcoming: List<G>, finals: List<G>, key: (G) -> String
    ): Parts<G> {
        val seen = HashSet<String>()
        val card = top?.takeIf { SportHubLogic.Section.FEATURED in order }
        card?.let { seen.add(key(it)) }
        fun take(list: List<G>, max: Int): List<G> {
            val out = ArrayList<G>()
            for (g in list) if (out.size < max && seen.add(key(g))) out.add(g)
            return out
        }
        var mine: List<G>? = null
        var on = emptyList<G>()
        var next = emptyList<G>()
        var done = emptyList<G>()
        var more = false
        for (s in order) when (s) {
            SportHubLogic.Section.FEATURED -> if (card != null && withYours) mine = take(yours, YOURS).takeIf { it.isNotEmpty() || yours.isEmpty() }
            SportHubLogic.Section.LIVE -> { on = take(live, LIVE); more = live.any { key(it) !in seen } }
            SportHubLogic.Section.UPCOMING -> next = take(upcoming, NEXT)
            SportHubLogic.Section.FINALS -> done = take(finals, NEXT)
            SportHubLogic.Section.NEWS -> Unit
        }
        return Parts(card, mine, on, next, done, live.size, more)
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
