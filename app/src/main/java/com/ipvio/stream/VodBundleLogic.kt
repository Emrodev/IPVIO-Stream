package com.ipvio.stream

/**
 * Movies that a provider offers several times in different qualities ("Dune", "Dune 4K", "NF - Dune FHD") become one
 * entry with the best picture; the other versions stay reachable on the detail page. Pure logic.
 *
 * Only movies of the same year are bundled (a remake keeps its own entry), and only entries whose names match after the
 * quality words, the provider tags and the language tag are removed.
 */
object VodBundleLogic {
    class Result(
        /** One entry per movie: the best version, in the order of the first appearance. */
        val list: List<Item>,
        /** Id of the shown entry → all versions, best first (only where there is more than one). */
        val variants: Map<String, List<Item>>,
    ) {
        /** A newly added version makes the film recent even when the highest quality was already in the catalogue. */
        fun addedAt(item: Item): Long = variants[item.id]?.maxOf { it.added } ?: item.added
    }

    /** Name without quality words, provider tag and language tag; "" when nothing is left. */
    fun baseName(title: String): String =
        LiveBundleLogic.baseName(MatchLogic.searchTitle(title))

    fun bundle(items: List<Item>): Result {
        val groups = LinkedHashMap<String, ArrayList<Item>>()
        for (i in items) {
            if (i.kind != Kind.MOVIE) { groups["id:" + i.id] = arrayListOf(i); continue }
            val base = baseName(i.title)
            val key = if (base.isEmpty()) "id:" + i.id else base + "|" + (i.year ?: 0)
            groups.getOrPut(key) { ArrayList() }.add(i)
        }
        val out = ArrayList<Item>(groups.size)
        val variants = HashMap<String, List<Item>>()
        for (g in groups.values) {
            if (g.size == 1) { out.add(g[0]); continue }
            val sorted = g.sortedByDescending { LiveBundleLogic.rank(it.title, it.quality) }
            val best = sorted.first()
            out.add(best)
            variants[best.id] = sorted
        }
        return Result(out, variants)
    }
}
