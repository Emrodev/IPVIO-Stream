package com.ipvio.stream

/**
 * T-368: the channel list of the live player (Left in the player) follows the playlists chosen for Live TV,
 * like the Live TV tab does. An empty selection means "all playlists" and returns the list unchanged.
 */
object PlayerOverlayFilterLogic {
    fun <T> filter(all: List<T>, sources: Set<Int>, sourceOf: (T) -> Int): List<T> =
        if (sources.isEmpty()) all else all.filter { sourceOf(it) in sources }
}
