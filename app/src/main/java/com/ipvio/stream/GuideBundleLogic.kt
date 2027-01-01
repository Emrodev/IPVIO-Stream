package com.ipvio.stream

/**
 * T-764 (#695): the channel rows of the TV guide when "Combine duplicate channels" is on. The grouping is that of Live TV
 * ([LiveBundleLogic]); this adds what the guide needs on top. No Android imports, tested on the JVM.
 */
object GuideBundleLogic {
    /**
     * [list]: one row per channel. [programs]: row id to the quality whose programme and archive the row shows, only where it
     * is not the row itself.
     */
    class Rows(val list: List<Item>, val programs: Map<String, Item>)

    /**
     * Favorites and own lists keep every channel, as in Live TV. The "current list" of the player does too when it consists
     * of such channels ([handMade]: the favorites and own lists of the guide).
     */
    fun handPicked(current: List<Item>, handMade: List<List<Item>>): Boolean = handMade.any { l ->
        if (current.size > l.size) return@any false
        val ids = l.mapTo(HashSet()) { it.id }
        current.all { it.id in ids }
    }

    /**
     * Rows of a bundled list. The playing channel [curId] takes the place of its row, so the guide marks and focuses it.
     * A row without archive takes programme and past shows from the quality with the longest archive ([archiveDays]),
     * so nothing that could be watched from the guide before gets out of reach.
     */
    fun rows(bundled: LiveBundleLogic.Result, curId: String, archiveDays: (Item) -> Int): Rows {
        if (bundled.variants.isEmpty()) return Rows(bundled.list, emptyMap())
        val programs = HashMap<String, Item>()
        var changed = false
        val list = bundled.list.map { best ->
            val all = bundled.variants[best.id] ?: return@map best
            val row = all.firstOrNull { it.id == curId } ?: best
            if (row !== best) changed = true
            if (archiveDays(row) <= 0) all.maxByOrNull(archiveDays)?.takeIf { archiveDays(it) > 0 }?.let { programs[row.id] = it }
            row
        }
        return Rows(if (changed) list else bundled.list, programs)
    }

    /** Position of channel [id] in [list]: its own row, or the row it was combined into. -1 = not there. */
    fun rowOf(list: List<Item>, variants: Map<String, List<Item>>, id: String): Int {
        val at = list.indexOfFirst { it.id == id }
        if (at >= 0) return at
        val same = variants.values.firstOrNull { v -> v.any { it.id == id } } ?: return -1
        return list.indexOfFirst { row -> same.any { it.id == row.id } }
    }
}
