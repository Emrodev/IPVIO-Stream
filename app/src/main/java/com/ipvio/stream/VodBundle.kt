package com.ipvio.stream

/** Result of the last movie bundling ([VodBundleLogic]), so the detail page can offer the other qualities. */
object VodBundle {
    @Volatile private var forList: List<Item>? = null
    @Volatile private var result: VodBundleLogic.Result? = null

    /** Bundled list; computed once per source list (the browse screen calls this off the main thread). */
    fun of(items: List<Item>): List<Item> {
        val r = if (items === forList) result else null
        if (r != null) return r.list
        val n = VodBundleLogic.bundle(items)
        forList = items; result = n
        return n.list
    }

    /** Other qualities of [item], best first; empty when there is only one version. */
    fun variants(item: Item): List<Item> = result?.variants?.get(item.id).orEmpty()
}
