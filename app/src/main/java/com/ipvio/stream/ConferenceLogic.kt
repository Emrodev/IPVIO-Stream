package com.ipvio.stream

/** T-746: rules of the conference (several running games side by side) that need no Android (`ConferenceLogicTest`). */
object ConferenceLogic {
    /** Most games at once on a strong device. */
    const val MAX = 4
    /** Most games on a weak device, and the number that "Try anyway" opens. */
    const val SMALL = 2
    /** Fewer games are no conference. */
    const val MIN = 2

    /** A game with the channel it would open; null = every channel of the game is taken by an earlier one. */
    data class Assigned<G, C>(val game: G, val channel: C?)

    /** The running games of [games]: favourites first, then the more popular competition (lower number), then the earlier start. */
    fun <G> order(games: List<G>, running: (G) -> Boolean, isFav: (G) -> Boolean, popularity: (G) -> Int, startOf: (G) -> Long): List<G> =
        games.filter(running).sortedWith(compareBy({ if (isFav(it)) 0 else 1 }, { popularity(it) }, { startOf(it) }))

    /**
     * One channel per game, in the order of [games], and no channel twice: each game gets the first of its channels whose id and
     * address no earlier game uses. Games without any channel are left out.
     */
    fun <G, C> assign(games: List<G>, channels: (G) -> List<C>, idOf: (C) -> String, urlOf: (C) -> String): List<Assigned<G, C>> {
        val ids = HashSet<String>()
        val urls = HashSet<String>()
        return games.mapNotNull { g ->
            val all = channels(g)
            if (all.isEmpty()) return@mapNotNull null
            val c = all.firstOrNull { idOf(it) !in ids && urlOf(it) !in urls }
            if (c != null) { ids.add(idOf(c)); urls.add(urlOf(c)) }
            Assigned(g, c)
        }
    }

    /** The suggested choice: the first [max] games that get a channel of their own ([assigned] in the order of [order]). */
    fun <G, C> suggested(assigned: List<Assigned<G, C>>, max: Int): List<G> =
        assigned.filter { it.channel != null }.take(maxOf(0, max)).map { it.game }

    /** Is there a conference to offer: at least [MIN] games with channels of their own. */
    fun <G, C> offered(assigned: List<Assigned<G, C>>): Boolean = assigned.count { it.channel != null } >= MIN

    /** Why no more games can be ticked. */
    enum class Reason { FOUR, WEAK_DEVICE, LOGIN, LOGIN_TOO_FEW }

    /** [max] games can be ticked; 0 = the known connections are not enough, only "Try anyway" goes on. */
    data class Limit(val max: Int, val reason: Reason)

    /**
     * The largest number of games. [connections] = allowed connections of the login, 0 or less = unknown. [recordings] = channels
     * being recorded now; each uses one connection. [tryAnyway] = the user goes on although the login has too few.
     */
    fun limit(connections: Int, recordings: Int, weak: Boolean, tryAnyway: Boolean = false): Limit {
        val device = if (weak) SMALL else MAX
        val own = Limit(device, if (weak) Reason.WEAK_DEVICE else Reason.FOUR)
        if (connections <= 0) return own
        val free = connections - recordings
        return when {
            free < MIN -> Limit(if (tryAnyway) SMALL else 0, Reason.LOGIN_TOO_FEW)
            free < device -> Limit(free, Reason.LOGIN)
            else -> own
        }
    }

    /** OK on a game: a ticked one is removed; another one is added at the end if there is room and it has a channel ([free]). */
    fun toggle(chosen: List<String>, key: String, max: Int, free: Boolean): List<String> = when {
        key in chosen -> chosen - key
        chosen.size < max && free -> chosen + key
        else -> chosen
    }
}
