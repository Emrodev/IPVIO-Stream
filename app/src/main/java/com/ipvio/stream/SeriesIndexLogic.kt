package com.ipvio.stream

import java.io.Closeable

/**
 * T-545: where a series stands in the provider's stored series list (often several ten thousand entries).
 *
 * Only two numbers are kept per entry (8 bytes, about 0.5 MB for 60,000 series), no names and no fields. The list is read
 * as far as a lookup needs it, so the names are prepared once per stored list and not again for every opened series. The
 * answer is the one a comparison of all names gives: the first entry for which [ProviderLogic.sameName] holds. A number is
 * only a hint, the name in the list decides.
 *
 * One object belongs to one content of the list; not thread safe. No Android imports.
 */
class SeriesIndexLogic {
    /** The stored list, read from its start. */
    interface Source : Closeable {
        fun hasNext(): Boolean
        /** Passes over the next entry. */
        fun skip()
        /** Reads the next entry, only its name. */
        fun name(): String?
        /** Reads the next entry completely: its name and its information. */
        fun entry(): Pair<String?, ProviderLogic.Info>
    }

    /** Entry p: hash of the normalised name at 2p, of the normalised name without language tag at 2p + 1. */
    private var keys = IntArray(0)
    /** Entries read so far. */
    var size = 0
        private set
    private var complete = false

    /** Information of the first entry of the list that means [title]; null = none. [open] gives the list from its start. */
    fun find(title: String, open: () -> Source): ProviderLogic.Info? {
        val a = MatchLogic.norm(title)
        val c = MatchLogic.norm(MatchLogic.searchTitle(title))
        if (a.isEmpty() && c.isEmpty()) return null   // such a title matches no name
        val ha = a.hashCode()
        val hc = c.hashCode()
        fun hint(p: Int) = (a.isNotEmpty() && keys[2 * p] == ha) || (c.isNotEmpty() && keys[2 * p + 1] == hc)

        for (p in 0 until size) if (hint(p)) {
            val (name, info) = entryAt(p, open)
            // Another name with the same number (practically never): compare every name of the list
            return if (ProviderLogic.sameName(title, name)) info else compareAll(title, open)
        }
        if (complete) return null
        // Not among the entries read before: read on where the last lookup stopped
        var found = -1
        open().use { s ->
            repeat(size) { s.skip() }
            while (found < 0 && s.hasNext()) {
                val name = s.name()
                add(name)
                if (hint(size - 1) && ProviderLogic.sameName(title, name)) found = size - 1
            }
        }
        if (found < 0) {
            complete = true
            return null
        }
        return entryAt(found, open).second
    }

    private fun add(name: String?) {
        if (2 * size == keys.size) keys = keys.copyOf(maxOf(1024, keys.size * 2))
        keys[2 * size] = MatchLogic.norm(name).hashCode()
        keys[2 * size + 1] = MatchLogic.norm(MatchLogic.searchTitle(name.orEmpty())).hashCode()
        size++
    }

    private fun entryAt(p: Int, open: () -> Source): Pair<String?, ProviderLogic.Info> = open().use { s ->
        repeat(p) { s.skip() }
        s.entry()
    }

    private fun compareAll(title: String, open: () -> Source): ProviderLogic.Info? {
        open().use { s ->
            while (s.hasNext()) {
                val (name, info) = s.entry()
                if (ProviderLogic.sameName(title, name)) return info
            }
        }
        return null
    }
}
