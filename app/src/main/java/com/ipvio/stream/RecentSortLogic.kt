package com.ipvio.stream

/**
 * "Neu hinzugefügt" (#22): newest first by the provider's added date. Without any date (older caches, M3U lists)
 * the list keeps the old order (last entry of the playlist first), so nothing changes for those playlists.
 * Pure logic, no Android, testable.
 */
object RecentSortLogic {
    fun <T> newestFirst(items: List<T>, added: (T) -> Long): List<T> =
        if (items.any { added(it) > 0L }) items.sortedByDescending(added) else items.asReversed()

    /**
     * The [n] newest items, in the same order as [newestFirst] (#125: the home row must show the titles that the
     * "Neu hinzugefügt" page lists first). One pass with a small heap, because the list can hold tens of thousands of titles.
     * Without any date: the last [n] entries, last first (as before).
     */
    fun <T> newestN(items: List<T>, n: Int, added: (T) -> Long): List<T> {
        if (n <= 0) return emptyList()
        // the boxed heap compare (two Long objects per comparison) over 180,000+ titles froze the home screen on
        // a 32-bit TV box (ANR). Dates are read once; the best [n] are kept in a small primitive array instead.
        val keys = keysOf(items, added) ?: return items.takeLast(n).asReversed()
        val cap = minOf(n, keys.size)
        // Kept candidates, newest first; among equal dates the earlier list position first
        val idx = IntArray(cap)
        var count = 0
        for (i in keys.indices) {
            val k = keys[i]
            var p: Int
            if (count < cap) { p = count; count++ }
            // A later entry with the same date as the weakest kept one never replaces it (playlist order wins)
            else if (k <= keys[idx[cap - 1]]) continue
            else p = cap - 1
            while (p > 0 && keys[idx[p - 1]] < k) { idx[p] = idx[p - 1]; p-- }
            idx[p] = i
        }
        return List(count) { items[idx[it]] }
    }

    /** The dates of [items] in list order, or null when no item has one. Iterates once (no index access on the list). */
    private fun <T> keysOf(items: List<T>, added: (T) -> Long): LongArray? {
        val keys = LongArray(items.size)
        var any = false
        var i = 0
        for (x in items) { val k = added(x); keys[i++] = k; if (k > 0L) any = true }
        return if (any) keys else null
    }
}
