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

    /** T-108 (F21): the window may shrink to this many movies and series per kind when the heap gets tight while parsing. */
    const val MIN_PER_KIND_TIGHT = 200

    /**
     * Database mode for this load? [allowed] = the switch ([CatalogSwitch.dbMode]), [forced] = test build, [estimate] =
     * bytes the shown languages need in memory ([LoadLogic.estimate]), [budget] = [LoadLogic.budget].
     */
    fun useDatabase(allowed: Boolean, forced: Boolean, estimate: Long, budget: Long): Boolean =
        allowed && (forced || estimate > budget)

    /**
     * The free storage a database-mode load needs before it starts, plus a fixed reserve ([CatalogLogic.MIN_FREE_BYTES]).
     * [rawBytes] = size of the list text (a stored `.m3u.gz` is counted 12 times, as the budget check does).
     *
     * T-108 (F27): measured on the maintainer's 562 MB Xtream list (1.83 million entries, most of them episode lines): database
     * 121 MB and search keys 8 MB (23 % of the text), episodes moved to storage while reading about 30 %, the compressed copy of
     * the list about 10 %, and on a reload the previous database and copy stay until the new ones are complete (another 33 %).
     * 90 % of the text covers all of it. The old estimate (titles from 330 B of text each, 626 B per title) asked for 1.3 GB
     * for this list and would have shown "not enough free storage" on sticks that have enough. The writer and the episode
     * storage still stop when less than the reserve is left while writing.
     */
    fun neededBytes(rawBytes: Long): Long = rawBytes.coerceAtLeast(0L) / 10L * 9L + CatalogLogic.MIN_FREE_BYTES

    /** Is there enough free storage ([free]) for a database of a list with [rawBytes] of text? */
    fun enoughStorage(free: Long, rawBytes: Long): Boolean = free >= neededBytes(rawBytes)

    /**
     * T-108 (F25): the window budget of a database-mode load while a list of [shownBytes] (estimate, [bytesOf]) is still in
     * memory: what is left beside it, at least a quarter of [budget] (the window then shrinks further when needed, F21).
     */
    fun refreshBudget(budget: Long, shownBytes: Long): Long = (budget - shownBytes).coerceAtLeast(budget / 4)

    /** Heap estimate of one title in memory. */
    fun bytesOf(i: Item): Long = TITLE_BYTES + EPISODE_BYTES * i.episodes.size

    /**
     * The titles the database mode keeps in memory, chosen while the parser runs ([offer] gets every title in parse order).
     * Live channels and [refs] always stay; movies and series stay newest first (date added, as "Newly added"; a list
     * without dates keeps its end, the same as [RecentSortLogic.newestN]) until their kind's share of [budget] is used.
     * [items] returns them in parse order, so every in-memory reader sees a smaller playlist in the same order.
     *
     * T-108 (F10): [hidden] = the language choice; titles of hidden languages (the database keeps them, the parser hands them
     * on) are not kept and not counted. The same window can be chosen from the database ([offerRow], [rows]) after a language
     * change: offered in row order (= parse order) with the same sizes, it keeps the same titles as a parse would.
     */
    class Window(
        budget: Long, private val refs: Set<String>, private val hidden: Set<String> = emptySet(),
        /**
         * T-108 (F34): false = only count the titles, keep none (a reload while a list is shown: the window is then chosen
         * from the finished database, so the parse never holds a second list in memory).
         */
        private val keep: Boolean = true
    ) {
        private val vodBytes = (budget * WINDOW_SHARE).toLong()
        private val caps = longArrayOf((vodBytes * MOVIE_SHARE).toLong(), (vodBytes * (1.0 - MOVIE_SHARE)).toLong())
        private class Held(val item: Item?, val row: Long, val added: Long, val seq: Int, val bytes: Long)

        /** The head is the weakest title: the oldest, among equal dates the later one; undated: the earlier one. */
        private val order = Comparator<Held> { a, b ->
            val c = a.added.compareTo(b.added)
            when {
                c != 0 -> c
                a.added == 0L -> a.seq.compareTo(b.seq)
                else -> b.seq.compareTo(a.seq)
            }
        }
        private val heaps = arrayOf(PriorityQueue(1024, order), PriorityQueue(1024, order))
        private val used = LongArray(2)
        private val pinned = ArrayList<Held>()
        private var seq = 0
        private var floor = MIN_PER_KIND

        /** How often [shrink] made the window smaller (Diagnostics). */
        var shrunk = 0
            private set

        /** Titles kept at the moment (live channels and references included). */
        val kept: Int get() = pinned.size + heaps[0].size + heaps[1].size

        /**
         * F21: the heap is tight while parsing: halve the memory of movies and series in use (and their minimum, down to
         * [MIN_PER_KIND_TIGHT]) and drop the oldest at once, instead of stopping the load. False when nothing could be dropped.
         */
        fun shrink(): Boolean {
            // halve what is used now (the budget estimate was too high for this heap), not only the planned share
            for (k in 0..1) caps[k] = minOf(caps[k], used[k]) / 2
            floor = maxOf(MIN_PER_KIND_TIGHT, floor / 2)
            var out = 0
            for (k in 0..1) {
                while (used[k] > caps[k] && heaps[k].size > floor) {
                    val h = heaps[k].poll() ?: break
                    used[k] -= h.bytes
                    dropped++; out++
                }
            }
            if (out > 0) shrunk++
            return out > 0
        }

        /** Titles offered per kind (live, movies, series) in the shown languages: the playlist's real counts. */
        val total = IntArray(3)

        /** Movies and series not kept in memory (only in the database). */
        var dropped = 0
            private set

        fun offer(i: Item) {
            if (hidden.isNotEmpty() && LangTagLogic.hides(hidden, i.lang, i.kind)) return
            add(i, 0L, i.kind, i.added, i.episodes.size, i.id in refs)
        }

        /**
         * F10: one row of the database in row order, already of a shown language ([episodes] = its stored episode count,
         * [ref] = its id is a user reference). Used with [rows]; never mixed with [offer].
         */
        fun offerRow(row: Long, kind: Kind, added: Long, episodes: Int, ref: Boolean) = add(null, row, kind, added, episodes, ref)

        private fun add(i: Item?, row: Long, kind: Kind, added: Long, episodes: Int, ref: Boolean) {
            val s = seq++
            total[kind.ordinal]++
            if (!keep) return
            if (kind == Kind.LIVE || ref) { pinned.add(Held(i, row, added, s, 0L)); return }
            val k = if (kind == Kind.MOVIE) 0 else 1
            val h = Held(i, row, added, s, TITLE_BYTES + EPISODE_BYTES * episodes)
            heaps[k].add(h); used[k] += h.bytes
            while (used[k] > caps[k] && heaps[k].size > floor) {
                val out = heaps[k].poll() ?: break
                used[k] -= out.bytes
                dropped++
            }
        }

        private fun kept(): List<Held> {
            val all = ArrayList<Held>(pinned.size + heaps[0].size + heaps[1].size)
            all.addAll(pinned); all.addAll(heaps[0]); all.addAll(heaps[1])
            all.sortBy { it.seq }
            return all
        }

        /** The kept titles in parse order. */
        fun items(): List<Item> = kept().mapNotNull { it.item }

        /** F10: the row numbers of the kept rows ([offerRow]) in row order. */
        fun rows(): LongArray = kept().map { it.row }.toLongArray()

        /** Bytes the kept movies and series take (estimate). */
        val bytes: Long get() = used[0] + used[1]
    }

    // ------------------------------------------------------------------ T-108 (F10): every language in the database

    /** Entry hidden by the language choice only (not by the content mode): the database mode still keeps it. */
    fun onlyLangHidden(hidden: Set<String>, lang: String, kind: Kind): Boolean =
        lang in hidden && !(if (kind == Kind.LIVE) LangTagLogic.NO_LIVE in hidden else LangTagLogic.NO_VOD in hidden)

    private const val PART = '\u0002'

    /** Prefix of the parser's series map for a hidden language: its series are grouped apart from the shown ones. */
    fun partOf(lang: String): String = PART + lang + PART

    /** Series key without the partition prefix of [partOf]. */
    fun keyOf(mapKey: String): String =
        if (mapKey.isEmpty() || mapKey[0] != PART) mapKey else mapKey.substring(mapKey.indexOf(PART, 1) + 1)

    /** More distinct language sets than this: not kept ([Cross.sets] null), a language change then parses again. */
    const val MAX_CROSS = 1_000

    /**
     * Series names and the languages they occur in (only names in more than one language matter). Memory: one entry per
     * series name, while the parser runs.
     */
    class Cross {
        private val langs = HashMap<String, Int>()
        private val names = HashMap<String, Long>()
        private var overflow = false

        fun add(base: String, lang: String) {
            if (overflow) return
            val bit = langs.getOrPut(lang) { langs.size }
            if (bit >= 63) { overflow = true; names.clear(); return }
            names[base] = (names[base] ?: 0L) or (1L shl bit)
        }

        /** Distinct language sets of names in at least two languages; null when too many or too many languages. */
        fun sets(): List<Set<String>>? {
            if (overflow) return null
            val byBit = arrayOfNulls<String>(langs.size)
            for ((l, b) in langs) byBit[b] = l
            val masks = HashSet<Long>()
            for (m in names.values) {
                if (java.lang.Long.bitCount(m) < 2) continue
                masks.add(m)
                if (masks.size > MAX_CROSS) return null
            }
            return masks.map { m -> (0 until langs.size).filter { m and (1L shl it) != 0L }.mapNotNull { byBit[it] }.toSet() }
        }
    }

    /**
     * F10: can a database written with every language ([all]) for the choice [written] (hidden languages and content-mode codes)
     * serve the choice [now] exactly, without a new parse? Movies and live channels always can (every entry stands alone).
     * Series are grouped jointly over the languages shown at write time and per language for the others, so for every series
     * name the stored grouping equals a parse with [now] when the name's languages shown now are the same as at write time,
     * or when at most one of them is shown now and at most one was shown at write time ([cross] = the language sets of names
     * found in more than one language; null = unknown). The content mode ([LangTagLogic.PSEUDO]) must be the same.
     */
    fun servesChoice(written: Set<String>, all: Boolean, cross: List<Set<String>>?, now: Set<String>): Boolean {
        if (written == now) return true
        if (!all || cross == null) return false
        if (written.intersect(LangTagLogic.PSEUDO) != now.intersect(LangTagLogic.PSEUDO)) return false
        for (m in cross) {
            val a = m.filterTo(HashSet()) { it !in now }
            if (a.isEmpty()) continue
            val b = m.filterTo(HashSet()) { it !in written }
            if (a == b) continue
            if (a.size <= 1 && b.size <= 1) continue
            return false
        }
        return true
    }

    /** `meta` value of [ParsedPlaylist.cross] ("?" = unknown) and back. */
    fun encodeCross(c: List<Set<String>>?): String =
        if (c == null) "?" else c.joinToString("\u0001") { it.sorted().joinToString("\u0002") }

    fun decodeCross(s: String?): List<Set<String>>? = when {
        s == null || s == "?" -> null
        s.isEmpty() -> emptyList()
        else -> s.split('\u0001').map { it.split('\u0002').toSet() }
    }

    /**
     * F10: the rows a window is chosen from after a language change: row number, kind, date added and episode count of every
     * title in the [hiddenLangs] shown languages, in row order (= parse order). [hiddenLangs] placeholders, passed as text.
     * SQLite 3.9.2: a plain `LEFT JOIN` on the primary key of `episodes`.
     */
    fun windowSql(hiddenLangs: Int): String =
        "SELECT i.rowid, i.kind, i.added, e.n FROM item i LEFT JOIN episodes e ON e.series = i.rowid" +
            (if (hiddenLangs > 0) " WHERE i.lang NOT IN (" + List(hiddenLangs) { "?" }.joinToString(",") + ")" else "") +
            " ORDER BY i.rowid"

    /** F10: row numbers of the titles with these ids (user references), [n] placeholders (index `item_id`). */
    fun refRowsSql(n: Int): String = "SELECT rowid FROM item WHERE id IN (" + List(n) { "?" }.joinToString(",") + ")"

    /** Diagnostics line after a language change served by the database (numbers only). */
    fun langLine(kept: Int, read: Int, ms: Long): String =
        "Database mode: language choice applied from the database, $kept titles in memory ($read rows read) in $ms ms"

    /** F22: Diagnostics line when the episodes were moved to device storage while parsing (numbers only). */
    fun spillLine(usedMb: Long, maxMb: Long): String =
        "Database mode: memory tight while reading (heap $usedMb of $maxMb MB), episodes moved to storage, load goes on"

    /** F21: Diagnostics line when the heap got tight during a database-mode parse (numbers only). */
    fun tightLine(ok: Boolean, usedMb: Long, maxMb: Long, kept: Int, live: Int, shrunk: Int): String =
        "Database mode: memory tight while reading (heap $usedMb of $maxMb MB, $kept titles in memory, $live live), " +
            (if (ok) "window made smaller ($shrunk times), load goes on" else "window at its minimum, load stopped")

    /**
     * F43: a reload in the database mode frees the TV guide at once on a device with a small heap (below 400 MB; the maintainer's
     * test emulator has 268 MB): there the guide (about 100,000 shows) next to the reading made the first attempt run out of
     * memory. Larger heaps keep the guide on screen while reading (the guard still frees it as the last step, F37).
     */
    fun freeGuideOnReload(maxHeap: Long): Boolean = maxHeap < 400_000_000L

    /** F37: Diagnostics line when the TV guide was freed from memory during a database-mode read (numbers only). */
    fun guideLine(channels: Int, shows: Int): String =
        "Database mode: TV guide freed from memory while reading ($channels channels, $shows shows), read again after the load"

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
