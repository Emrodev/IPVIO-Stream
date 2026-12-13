package com.ipvio.stream

/**
 * T-260: decisions of the long OK preview popup for a title in the Movies and Series category grid.
 * Pure logic, no Android, testable.
 */
object TitlePreviewLogic {

    /** The trailer starts this long after the popup opened (same delay as the home billboard). */
    const val TRAILER_DELAY_MS = 2_000L

    /**
     * First episode of a series as (season, episode) pairs: the lowest episode of the lowest regular season (season 1 and
     * up). Season 0 (specials) is used only when a series has no regular season. null = no episodes.
     */
    fun firstEpisode(keys: List<Pair<Int, Int>>): Pair<Int, Int>? {
        val regular = keys.filter { it.first >= 1 }
        val pool = regular.ifEmpty { keys }
        return pool.minWithOrNull(compareBy<Pair<Int, Int>>({ it.first }, { it.second }))
    }
}
