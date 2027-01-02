package com.ipvio.stream

/**
 * T-776: a category that jumps away (made a favorite, no longer one, moved to the top or the end) does not take the cursor with it.
 * No Android imports, covered by CatStayLogicTest.
 */
object CatStayLogic {
    /** The row that takes the cursor when [moved] leaves its place: the next one that [fits], else the one before; null = none. */
    fun neighbour(keys: List<String>, moved: String, fits: (String) -> Boolean = { true }): String? {
        val i = keys.indexOf(moved)
        if (i < 0) return null
        return keys.drop(i + 1).firstOrNull(fits) ?: keys.take(i).lastOrNull(fits)
    }
}
