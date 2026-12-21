package com.ipvio.stream

/**
 * T-368 (#430): the sort of the titles inside the categories of Movies and Series. No Android imports, so JVM tests cover it.
 * Stored value (key `cat_sort` in `ipvio_cat`): [NOT_SET] = never chosen, [FOLLOW] = "Same as default sort", 0 until the number of sorts = index in `SORTS`.
 */
object CatSortLogic {
    /** Key not stored yet. */
    const val NOT_SET = -2
    /** The user chose "Same as default sort". */
    const val FOLLOW = -1
    /** Index of "Neu hinzugefügt" in `SORTS`: the default of the categories. */
    const val NEWEST = 0
    /** Index of "Zuletzt geändert" in `SORTS` (series only). */
    const val LAST_MODIFIED = 9

    /**
     * The sort index a category list opens with. [stored] is the stored value, [global] the global "Default sort" (-1 = not set),
     * [sortCount] the number of sorts, [series] false for movies (they have no "last modified" date).
     * Not stored or [FOLLOW]: the global sort when it is set, otherwise newest first. So users who set a global sort see no change.
     */
    fun effective(stored: Int, global: Int, sortCount: Int, series: Boolean): Int {
        val fallback = if (global in 0 until sortCount) global else NEWEST
        val pick = if (stored in 0 until sortCount) stored else fallback
        return if (pick == LAST_MODIFIED && !series) NEWEST else pick
    }

    /** Stored value for an option position of the panel: position 0 = "Same as default sort", position n = sort n - 1. */
    fun storedOf(position: Int): Int = position - 1

    /** Option position of the panel for a stored value; a value that is not stored shows as the sort that applies. */
    fun positionOf(stored: Int, global: Int, sortCount: Int, series: Boolean): Int =
        if (stored == FOLLOW) 0 else effective(stored, global, sortCount, series) + 1
}
