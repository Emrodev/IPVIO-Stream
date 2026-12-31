package com.ipvio.stream

/** T-749 (step 3): rules of the league list with its pane that need no Android (`SportLeagueLogicTest`). */
object SportLeagueLogic {
    /** The cursor rests so long on a league before it is loaded. */
    const val REST_MS = 400L

    /** Games of today above the table. */
    const val GAMES = 4

    /** Where the games of a league come from: the [FEED] of the hub, one [REQUEST] of its own, or only what is there already. */
    enum class From { FEED, REQUEST, MEMORY }

    /** [inFeed] = the hub loads this league itself, [espn] = the main service answers for it (the other sources have a small quota). */
    fun gamesFrom(inFeed: Boolean, espn: Boolean): From = if (inFeed) From.FEED else if (espn) From.REQUEST else From.MEMORY

    /** The games of today that stand above the table: running ones, then the next ones, then the latest results. [stateOf] as in `SportData.Game.state`. */
    fun <G> today(games: List<G>, stateOf: (G) -> Int, startOf: (G) -> Long): List<G> =
        (games.filter { stateOf(it) == 1 }.sortedBy(startOf) + games.filter { stateOf(it) == 0 }.sortedBy(startOf) + games.filter { stateOf(it) == 2 }.sortedByDescending(startOf)).take(GAMES)
}
