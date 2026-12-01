package com.ipvio.stream

/** Movie groups for the catalogue and the recent row, available to the detail page. */
object VodBundle {
    private class Cached(val source: List<Item>, val result: VodBundleLogic.Result)
    @Volatile private var browse: Cached? = null
    @Volatile private var recentVariants: Map<String, List<Item>> = emptyMap()

    /** Bundled catalogue, computed off the main thread. */
    fun of(items: List<Item>): VodBundleLogic.Result {
        browse?.takeIf { it.source === items }?.let { return it.result }
        val n = VodBundleLogic.bundle(items)
        browse = Cached(items, n)
        return n
    }

    /** Group before applying the row limit, and keep the variants of the cards that can be opened. */
    fun newest(items: List<Item>, limit: Int): List<Item> {
        val bundle = VodBundleLogic.bundle(items)
        val row = RecentSortLogic.newestN(bundle.list, limit, bundle::addedAt)
        recentVariants = buildMap {
            for (item in row) bundle.variants[item.id]?.let { put(item.id, it) }
        }
        return row
    }

    /** Other qualities of [item], best first; empty when there is only one version. */
    fun variants(item: Item): List<Item> = browse?.result?.variants?.get(item.id) ?: recentVariants[item.id].orEmpty()
}
