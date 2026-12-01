package com.ipvio.stream

import java.util.PriorityQueue

/**
 * T-108f: which way a playlist is kept, and what stays in memory in the database mode. Pure logic, no Android imports,
 * covered by JVM tests (`CatalogModeLogicTest`). Decisions F1–F12 in `docs/tasks/T-108-playlist-database.md`.
 *
 * - **Memory mode** (today's path, unchanged): the shown titles fit the memory budget ([LoadLogic.budget]); every title is
 *   one [Item] in memory and every screen works as before.
 * - **Database mode**: the shown titles do not fit (the case that asked for languages or ended with "too big for this
 *   device's memory"), or the test build forces it. All titles go into the playlist database; memory keeps only a
 *   [Window]: every live channel, the newest movies and series up to a fixed share of the budget, and every title the user
 *   refers to (favorites, My list, history, resume points, imported lists). Screens that need the whole list (categories,
 *   Browse, search, detail versions) read the database.
 */
object CatalogModeLogic {
    /** Share of the memory budget the movies and series of the window may use. */
    const val WINDOW_SHARE = 0.5

    /** Share of the window's movie and series bytes that goes to movies (the rest to series). */
    const val MOVIE_SHARE = 0.6

    /** Heap per title (R1, Android 7: 569 B measured, rounded up). */
    const val TITLE_BYTES = 600L

    /** Heap per episode of a series in memory (compact [EpisodeTable], about 20 B measured, rounded up). */
    const val EPISODE_BYTES = 24L

    /** Never fewer movies or series in the window than this (Home rows, "Newly added", Top lists need a base). */
    const val MIN_PER_KIND = 2_000

    /**
     * Database mode for this load? [allowed] = the switch ([CatalogSwitch.dbMode]), [forced] = test build, [estimate] =
     * bytes the shown languages need in memory ([LoadLogic.estimate]), [budget] = [LoadLogic.budget].
     */
    fun useDatabase(allowed: Boolean, forced: Boolean, estimate: Long, budget: Long): Boolean =
        allowed && (forced || estimate > budget)

    /**
     * The free storage the database needs before a load: about 290 B per title on disk (R2) plus the search keys (23 B),
     * doubled for the temporary file and the sort space of the indexes, plus a fixed reserve ([CatalogLogic.MIN_FREE_BYTES]).
     * [rawBytes] = size of the list text (a stored `.m3u.gz` is counted 12 times, as the budget check does).
     */
    fun neededBytes(rawBytes: Long): Long {
        // About 1 title per 330 bytes of list text (generated lists of T-108a: 500,000 titles ≈ 165 MB of text)
        val titles = (rawBytes / 330L).coerceAtLeast(0L)
        return titles * (290L + 23L) * 2L + CatalogLogic.MIN_FREE_BYTES
    }

    /** Is there enough free storage ([free]) for a database of a list with [rawBytes] of text? */
    fun enoughStorage(free: Long, rawBytes: Long): Boolean = free >= neededBytes(rawBytes)

    /** Heap estimate of one title in memory. */
    fun bytesOf(i: Item): Long = TITLE_BYTES + EPISODE_BYTES * i.episodes.size

    /**
     * The titles the database mode keeps in memory, chosen while the parser runs ([offer] gets every title in parse order).
     * Live channels and [refs] always stay; movies and series stay newest first (date added, as "Newly added"; a list
     * without dates keeps its end, the same as [RecentSortLogic.newestN]) until their kind's share of [budget] is used.
     * [items] returns them in parse order, so every in-memory reader sees a smaller playlist in the same order.
     */
    class Window(budget: Long, private val refs: Set<String>) {
        private val vodBytes = (budget * WINDOW_SHARE).toLong()
        private val caps = longArrayOf((vodBytes * MOVIE_SHARE).toLong(), (vodBytes * (1.0 - MOVIE_SHARE)).toLong())
        private class Held(val item: Item, val seq: Int, val bytes: Long)

        /** The head is the weakest title: the oldest, among equal dates the later one; undated: the earlier one. */
        private val order = Comparator<Held> { a, b ->
            val c = a.item.added.compareTo(b.item.added)
            when {
                c != 0 -> c
                a.item.added == 0L -> a.seq.compareTo(b.seq)
                else -> b.seq.compareTo(a.seq)
            }
        }
        private val heaps = arrayOf(PriorityQueue(1024, order), PriorityQueue(1024, order))
        private val used = LongArray(2)
        private val pinned = ArrayList<Held>()
        private var seq = 0

        /** Titles offered per kind (live, movies, series): the playlist's real counts. */
        val total = IntArray(3)

        /** Movies and series not kept in memory (only in the database). */
        var dropped = 0
            private set

        fun offer(i: Item) {
            val s = seq++
            total[i.kind.ordinal]++
            if (i.kind == Kind.LIVE || i.id in refs) { pinned.add(Held(i, s, 0L)); return }
            val k = if (i.kind == Kind.MOVIE) 0 else 1
            val h = Held(i, s, bytesOf(i))
            heaps[k].add(h); used[k] += h.bytes
            while (used[k] > caps[k] && heaps[k].size > MIN_PER_KIND) {
                val out = heaps[k].poll() ?: break
                used[k] -= out.bytes
                dropped++
            }
        }

        /** The kept titles in parse order. */
        fun items(): List<Item> {
            val all = ArrayList<Held>(pinned.size + heaps[0].size + heaps[1].size)
            all.addAll(pinned); all.addAll(heaps[0]); all.addAll(heaps[1])
            all.sortBy { it.seq }
            return all.map { it.item }
        }

        /** Bytes the kept movies and series take (estimate). */
        val bytes: Long get() = used[0] + used[1]
    }

    /** One numbers-only line for Settings > Diagnostics after a load in the database mode. */
    fun modeLine(total: IntArray, kept: Int, dropped: Int, windowBytes: Long, budget: Long, forced: Boolean): String =
        "Database mode" + (if (forced) " (test build)" else "") + ": ${total[0]} live, ${total[1]} movies, ${total[2]} series; " +
            "$kept titles in memory (${CatalogLogic.mb(windowBytes)} MB of ${CatalogLogic.mb(budget)} MB budget), $dropped only in the database"

    // ------------------------------------------------------------------ T-108g: update path and clean-up

    /**
     * What the start does with a stored playlist when the database mode is on (T-108g).
     * - [Start.STORED]: the stored list (`pl_<key>.bin`) is used as today (memory mode, or the database mode with a valid
     *   database: the `.bin` then holds the window).
     * - [Start.BUILD_FROM_STORED]: a database is needed but missing or not valid: build it from the stored whole list
     *   (`pl_<key>.m3u.gz`), no download.
     * - [Start.DOWNLOAD]: neither: load from the provider.
     */
    enum class Start { STORED, BUILD_FROM_STORED, DOWNLOAD }

    /**
     * [binWindow] = the stored list is a database-mode window (marker of the last load), [dbValid] = a complete database of
     * this playlist with the stamp the marker names, [gz] = the stored whole list exists, [forced] = the test build wants
     * the database mode for every playlist, [binExists] = a stored list exists at all.
     */
    fun start(binExists: Boolean, binWindow: Boolean, dbValid: Boolean, gz: Boolean, forced: Boolean): Start = when {
        binExists && !binWindow && !forced -> Start.STORED
        binExists && dbValid -> Start.STORED
        gz -> Start.BUILD_FROM_STORED
        binExists && !binWindow -> Start.STORED   // forced, but nothing to build from: today's list, the next load builds it
        else -> Start.DOWNLOAD
    }

    /**
     * T-108g clean-up (switch [CatalogSwitch.CLEANUP_OLD_FILES], off until a version with the database was released once):
     * which old files of a playlist may go. Only with a verified database ([dbValid]) of this playlist. The stored whole
     * list (`.m3u.gz`) goes; the stored list (`.bin`) stays in both modes, because it is the fast start (memory mode: the
     * list; database mode: the window), the same reason as D7.
     */
    fun cleanup(enabled: Boolean, dbValid: Boolean, gzExists: Boolean): Boolean = enabled && dbValid && gzExists
}
