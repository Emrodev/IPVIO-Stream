package com.ipvio.stream

/**
 * T-368: the channel list of the live player (Left in the player) follows the playlists chosen for Live TV,
 * like the Live TV tab does. An empty selection means "all playlists" and returns the list unchanged.
 */
object PlayerOverlayFilterLogic {
    fun <T> filter(all: List<T>, sources: Set<Int>, sourceOf: (T) -> Int): List<T> =
        if (sources.isEmpty()) all else all.filter { sourceOf(it) in sources }

    /**
     * T-375: position of the selected category row in the category column of the channel list (rows: favorites, own lists, all channels,
     * then the categories). The column is lazy: a row far down is not composed, so focus cannot be put on it until the column is scrolled there.
     */
    fun catRowIndex(chanCat: String, favKey: String, listKeys: List<String>, catNames: List<String>): Int = when {
        chanCat == favKey -> 0
        chanCat in listKeys -> 1 + listKeys.indexOf(chanCat)
        chanCat == "ALL" -> 1 + listKeys.size
        else -> catNames.indexOf(chanCat).let { if (it < 0) 0 else 2 + listKeys.size + it }
    }
}
