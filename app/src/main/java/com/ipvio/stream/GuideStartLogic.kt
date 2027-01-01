package com.ipvio.stream

/**
 * T-775: the category the TV guide opens on. Without this it opened on "Current list", and the next category was far down the column.
 * No Android imports, covered by GuideStartLogicTest.
 */
object GuideStartLogic {
    /**
     * Index in [cats]: the category with the key [wanted] that holds the playing channel, else the provider group ([isGroup]) that
     * holds it, else the first one.
     */
    fun <C> start(cats: List<C>, wanted: String?, keyOf: (C) -> String?, isGroup: (C) -> Boolean, holds: (C) -> Boolean): Int {
        val own = cats.indexOfFirst { wanted != null && keyOf(it) == wanted && holds(it) }
        if (own >= 0) return own
        return cats.indexOfFirst { isGroup(it) && holds(it) }.coerceAtLeast(0)
    }
}
