package com.ipvio.stream

/**
 * T-747: decisions of the panel "Running games" of the Live TV player (pure logic, no Android, `SportGamesPanelLogicTest`).
 */
object SportGamesPanelLogic {
    /** Only for a live channel: not in films, not in the archive (also not rewound, T-725) and not in Simple mode. */
    fun offered(live: Boolean, archive: Boolean, simple: Boolean): Boolean = live && !archive && !simple

    /** Favorite teams first, then the more popular competition (lower [rank]), then the earlier start. */
    fun <T> order(games: List<T>, favorite: (T) -> Boolean, rank: (T) -> Int, start: (T) -> Long): List<T> =
        games.sortedWith(compareBy<T> { !favorite(it) }.thenBy { rank(it) }.thenBy { start(it) })

    /**
     * May the panel lead to this channel? Not to one of a private or hidden category, and only to one of the playlists chosen
     * for Live TV ([sources] empty = all). Locked channels are not in the channel list at all.
     */
    fun allowed(source: Int, group: String, private: Boolean, sources: Set<Int>, hidden: Set<String>): Boolean =
        !private && group !in hidden && (sources.isEmpty() || source in sources)

    /** The channel of a game among its [hits] (best first): the running one when it is among them, else the first allowed one. */
    fun <T> channel(hits: List<T>, playing: String, id: (T) -> String, allowed: (T) -> Boolean): T? =
        hits.firstOrNull { id(it) == playing } ?: hits.firstOrNull(allowed)

    /**
     * The list for Up and Down after [pick] was chosen in the panel: the list used [before] when it holds [pick] and the
     * channel watched until now ([previous]), else the channels of the listed games. [previous] is always in it, otherwise
     * "last channel" finds nothing.
     */
    fun <T> zapList(before: List<T>, pick: T, previous: T?, listed: List<T>, id: (T) -> String): List<T> {
        val here = before.mapTo(HashSet()) { id(it) }
        if (id(pick) in here && (previous == null || id(previous) in here)) return before
        return (listed + pick + listOfNotNull(previous)).distinctBy(id)
    }
}
