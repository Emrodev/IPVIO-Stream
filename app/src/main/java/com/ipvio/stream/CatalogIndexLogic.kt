package com.ipvio.stream

/**
 * T-385: pure rules of the slow title index of a Stalker portal ([CatalogIndex]). The first load reads only page 1 of each
 * category; the index reads every further page in the background, one request every [GAP_MS], and keeps the titles in a
 * compressed file, so search finds every title of the portal without asking it. Once a category is read to the end, a daily
 * refresh reads it from page 1 (newest first) until it reaches a title it already has.
 */
object CatalogIndexLogic {
    /** Time between two index requests: slow on purpose (the account allows one device; playback comes first). */
    const val GAP_MS = 1_000L

    /** Wait after "429 Too Many Requests" or no answer before the index asks again. */
    const val BACKOFF_MS = 60_000L

    /** A category read to the end is read again for new titles after this long. */
    const val REFRESH_MS = 24 * 60 * 60 * 1000L

    /** Pages read before the found titles are written to the file and the state is saved (a restart goes on from there). */
    const val FLUSH_PAGES = 20

    /** Most titles one index search returns (a short word can match thousands). */
    const val FIND_MAX = 500

    /**
     * Most pages read per category: a portal that never ends a category (or reports a huge total) cannot keep the index
     * reading forever. 3000 pages are about 42,000 titles, more than the biggest category of a big portal (about 16,000).
     */
    const val MAX_PAGES = 3_000

    /** Largest index file: no further titles are written beyond it (about 40 times the size of a 200,000-title portal). */
    const val MAX_FILE_BYTES = 200L * 1024 * 1024

    /** Fingerprint of a page (first id, last id, count): a portal that sends the same page again ends the category. */
    fun fingerprint(ids: List<String>): String = ids.firstOrNull().orEmpty() + "|" + ids.lastOrNull().orEmpty() + "|" + ids.size

    /** Titles per page when the portal does not say (Stalker portals send 14). */
    const val DEFAULT_PER = 14

    /** One title in the index file: one line, tab-separated. [entry] is the title's two M3U lines as the app loads them. */
    data class Row(val id: String, val type: String, val cat: String, val year: String, val added: String, val name: String, val entry: String)

    private fun clean(s: String) = s.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ')

    /** [row] as one line; the M3U entry's line break becomes a tab, so it stays one line. */
    fun encode(row: Row): String {
        // The address is the last line; anything before it is the #EXTINF line (a line break inside a name is cleaned)
        val e = row.entry.trim()
        if (!e.contains('\n')) return ""
        val info = clean(e.substringBeforeLast('\n'))
        val url = clean(e.substringAfterLast('\n'))
        return listOf(row.id, row.type, row.cat, row.year, row.added, row.name).joinToString("\t") { clean(it) } + "\t" + info + "\t" + url
    }

    /** A line of the index file; null for a broken line (a crash in the middle of a write). */
    fun decode(line: String): Row? {
        val f = line.split('\t')
        if (f.size != 8 || f[0].isEmpty() || !f[6].startsWith("#EXTINF")) return null
        return Row(f[0], f[1], f[2], f[3], f[4], f[5], f[6] + "\n" + f[7])
    }

    /** The title [name] matches the search [text]: contains it, case ignored (as the portal's own search). */
    fun matches(name: String, text: String): Boolean {
        val t = text.trim().lowercase()
        return t.isNotEmpty() && name.lowercase().contains(t)
    }

    /**
     * Index state of one category: [next] page to read in the first pass, [done] read to the end, [newest] id of the newest
     * title (page 1, first row) when it was last read, [pages] pages the category has (from the portal's total), [refreshed]
     * time of the last read of page 1 (ms).
     */
    data class CatState(
        val type: String, val id: String, val name: String, val next: Int = 2, val done: Boolean = false,
        val newest: String = "", val pages: Int = 0, val refreshed: Long = 0L,
    )

    /**
     * The state file: a header with the index file's length when the state was saved ([bytes]: everything up to there is
     * whole), then one line per category.
     */
    fun encodeState(cats: List<CatState>, bytes: Long): String = "v1\t$bytes\n" + cats.joinToString("\n") {
        listOf(it.type, it.id, it.next.toString(), if (it.done) "1" else "0", it.newest, it.pages.toString(), it.refreshed.toString(), clean(it.name))
            .joinToString("\t")
    }

    fun decodeState(text: String?): List<CatState> {
        val lines = text?.lines() ?: return emptyList()
        if (lines.firstOrNull()?.substringBefore('\t') != "v1") return emptyList()
        return lines.drop(1).mapNotNull { l ->
            val f = l.split('\t')
            if (f.size != 8) return@mapNotNull null
            CatState(f[0], f[1], f[7], f[2].toIntOrNull() ?: 2, f[3] == "1", f[4], f[5].toIntOrNull() ?: 0, f[6].toLongOrNull() ?: 0L)
        }
    }

    /** Length of the index file the state was saved with; -1 = not known. */
    fun stateBytes(text: String?): Long = text?.lineSequence()?.firstOrNull()?.substringAfter('\t', "")?.toLongOrNull() ?: -1L

    /** What to do with the index file at start: keep it, cut it back to the saved length, or start again. */
    enum class Recovery { KEEP, CUT, RESET }

    /**
     * The file is [fileBytes] long, the state was saved with [savedBytes]. Longer: a write after the last save (perhaps cut
     * off by a crash, which would make every later member unreadable): cut it back, those pages are read again. Shorter: the
     * file was lost or cleared, so the state no longer fits it: start again.
     */
    fun recovery(fileBytes: Long, savedBytes: Long): Recovery = when {
        savedBytes < 0 -> if (fileBytes > 0) Recovery.RESET else Recovery.KEEP
        fileBytes > savedBytes -> Recovery.CUT
        fileBytes < savedBytes -> Recovery.RESET
        else -> Recovery.KEEP
    }

    /**
     * The state for the portal's categories [cats] (type, id, name, total titles): known categories keep their state, new
     * ones start at page 2 (page 1 comes with the list), categories the portal no longer has are dropped.
     */
    fun merge(old: List<CatState>, cats: List<StalkerFindLogic.Cat>): List<CatState> {
        val byKey = old.associateBy { it.type + "\t" + it.id }
        return cats.map { c ->
            val pages = pagesOf(c.total, DEFAULT_PER)
            // The portal's current total decides (a category shrinks or grows); a finished one keeps the count it ended with
            byKey[c.type + "\t" + c.id]?.let { o ->
                o.copy(name = c.name, pages = if (o.done) o.pages else if (pages > 0) maxOf(pages, o.next - 1) else o.pages)
            }
                ?: CatState(c.type, c.id, c.name, pages = pages, done = c.total in 1..DEFAULT_PER)
        }
    }

    fun pagesOf(total: Int, per: Int): Int = if (total <= 0 || per <= 0) 0 else ((total.toLong() + per - 1) / per).toInt().coerceAtMost(MAX_PAGES)

    /** What the index does next. */
    sealed interface Step {
        /** Read page [page] of category [cat] in the first pass. */
        data class Read(val cat: CatState, val page: Int) : Step
        /** Read category [cat] again from page 1 until a known title (daily refresh). */
        data class Refresh(val cat: CatState) : Step
        /** Nothing to do before [atMs]. */
        data class Idle(val atMs: Long) : Step
    }

    /** Next step at time [now]: the first pass first, in the given order; then refreshes that are due. */
    fun next(cats: List<CatState>, now: Long): Step {
        cats.firstOrNull { !it.done }?.let { return Step.Read(it, it.next) }
        cats.minByOrNull { it.refreshed }?.let { c ->
            return if (now - c.refreshed >= REFRESH_MS) Step.Refresh(c) else Step.Idle(c.refreshed + REFRESH_MS)
        }
        return Step.Idle(now + REFRESH_MS)
    }

    /** After page [page] of [cat] gave [rows] titles: a page with no titles, or the last page, ends the first pass. */
    fun afterRead(cat: CatState, page: Int, rows: Int, pages: Int, now: Long): CatState {
        val all = maxOf(cat.pages, pages).coerceAtMost(MAX_PAGES)
        val end = rows == 0 || (all > 0 && page >= all) || page >= MAX_PAGES
        // At the end the real page count is known: an empty page means the one before was the last (the list's total was too high)
        val real = if (!end) all else if (rows == 0) maxOf(page - 1, 1) else page
        return cat.copy(next = page + 1, done = end, pages = real, refreshed = if (end && cat.refreshed == 0L) now else cat.refreshed)
    }

    /**
     * Daily refresh: page [page] gave the ids [ids] (newest first). It stops at the first id it already knows ([known]) or at
     * an empty page; [stop] true = no further page. [keep]: how many of the ids are new.
     */
    data class RefreshPage(val keep: Int, val stop: Boolean)

    fun refreshPage(ids: List<String>, known: (String) -> Boolean): RefreshPage {
        val i = ids.indexOfFirst(known)
        return if (i >= 0) RefreshPage(i, true) else RefreshPage(ids.size, ids.isEmpty())
    }

    /** Pages read and pages in all of the first pass (for the progress bar and the time left). */
    fun progress(cats: List<CatState>): Pair<Int, Int> {
        var read = 0
        var all = 0
        for (c in cats) {
            val p = maxOf(c.pages, 1)
            all += p
            read += if (c.done) p else (c.next - 1).coerceIn(0, p)
        }
        return read to all
    }

    /** Time left of the first pass: [left] pages, one every [GAP_MS] (plus the answer time [perPageMs] seen so far). */
    fun leftMs(left: Int, perPageMs: Long): Long = left.coerceAtLeast(0) * maxOf(GAP_MS, perPageMs)

    /** Every category read to the end, and none waits for its refresh for longer than a day past due: search needs no portal. */
    fun complete(cats: List<CatState>, now: Long): Boolean =
        cats.isNotEmpty() && cats.all { it.done && now - it.refreshed < 2 * REFRESH_MS }

    /** The progress note in Settings: "Title index: 3200/14000 pages · 0:45 left" (German key, translated by the caller). */
    const val PROGRESS_NOTE = "Titelindex: {0}/{1} Seiten · noch {2}"

    /** The note when every page is read: "Title index: 198000 titles, complete". */
    const val DONE_NOTE = "Titelindex: {0} Titel, vollständig"

    /** The note while the index waits (something plays, a portal search runs, or the portal asked to slow down). */
    const val PAUSED_NOTE = "Titelindex pausiert"

    /** A time as "h:mm" for long waits, "m:ss" below an hour (the same in every language). */
    fun clock(ms: Long): String {
        val s = (ms.coerceAtLeast(0) + 999) / 1000
        return if (s >= 3600) "${s / 3600}:${((s % 3600) / 60).toString().padStart(2, '0')} h" else StalkerFindLogic.clock(ms)
    }

    /**
     * The line in Settings for [read] of [all] pages, [titles] kept, [leftMs] time left (null = not known), [paused], [complete];
     * [tr] translates a German key.
     */
    fun line(read: Int, all: Int, titles: Int, leftMs: Long?, paused: Boolean, complete: Boolean, tr: (String) -> String): String = when {
        complete || (all > 0 && read >= all) -> tr(DONE_NOTE).replace("{0}", titles.toString())
        else -> (if (paused) tr(PAUSED_NOTE) + " · " else "") +
            tr(PROGRESS_NOTE).replace("{0}", read.toString()).replace("{1}", all.toString()).replace("{2}", leftMs?.let { clock(it) } ?: "…")
    }
}
