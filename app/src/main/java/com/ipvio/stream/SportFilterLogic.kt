package com.ipvio.stream

/**
 * T-262a: logic of the sport bar of the Sports Hub (sport choice and "Favorites only"). Pure, no Android imports,
 * covered by JVM tests. The choice lives in memory for the session only, nothing is stored (plan decision D2).
 */
object SportFilterLogic {
    /**
     * Tabs (stored indices, see [SportHubLogic]) that show the sport bar. Grows as the plan steps wire a tab in:
     * step 1 Live (1) and Schedule (2); steps 2 to 8 add Overview, Leagues, Teams, Favorites, Channels, Archive.
     */
    val BAR_TABS: Set<Int> = setOf(1, 2)

    fun usesBar(tab: Int): Boolean = tab in BAR_TABS

    /** Items of the chosen sport ([sport] null = all) and, when [favOnly] is on, only favourites. Order is kept. */
    fun <T> filter(items: List<T>, sport: String?, favOnly: Boolean, sportOf: (T) -> String, isFav: (T) -> Boolean): List<T> =
        items.filter { (sport == null || sportOf(it) == sport) && (!favOnly || isFav(it)) }

    /** Number of items per sport key (the chosen sport is not applied, so every chip shows its own number). */
    fun <T> counts(items: List<T>, favOnly: Boolean, sportOf: (T) -> String, isFav: (T) -> Boolean): Map<String, Int> =
        items.filter { !favOnly || isFav(it) }.groupingBy(sportOf).eachCount()

    /** Sport keys that get a chip: the ones with games, in the order of [order], plus the chosen one even without games. */
    fun chips(order: List<String>, counts: Map<String, Int>, sel: String?): List<String> =
        order.filter { (counts[it] ?: 0) > 0 || it == sel }
}
