package com.ipvio.stream

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

/**
 * T-356: titles of a Stalker portal that the first load left out (only page 1 of each category is loaded, see
 * [StalkerApi.write]). Two triggers:
 *  - detail page: the shown version is in a language the user does not prefer and no preferred version is known
 *    ([StalkerFindLogic.needsLookup]): the same title is looked for in the categories of the preferred languages;
 *  - search: the search text is looked for in those categories, so titles that were never loaded can be found.
 * Found titles are added to the list like titles loaded on demand ([PlaylistStore.appendItems]); the language index is
 * rebuilt right away so the detail page offers the new version. Each title and each search text is looked up once per
 * session. Requests are capped per look-up ([StalkerFindLogic.DETAIL_BUDGET], [StalkerFindLogic.SEARCH_BUDGET]) and per time
 * window for all look-ups of one kind ([StalkerFindLogic.DETAIL_WINDOW_BUDGET], [StalkerFindLogic.SEARCH_BUDGET]).
 */
object StalkerFind {
    private val lock = Any()
    private val done = HashSet<String>()
    /** Search texts (lower case) whose portal search covered every category within its budget. */
    private val complete = HashSet<String>()

    /** A look-up is running (the detail page and search show a short note). */
    var busy by mutableStateOf(false)
        private set

    /** New list loaded: forget which titles were looked up. */
    fun reset() { synchronized(lock) { done.clear(); complete.clear() }; LangVersions.clearFound(); StalkerApi.clearNamePages() }

    /** Search text being typed now (lower case): a portal search for an older text stops at its next request. */
    @Volatile private var latest = ""

    /** The search text changed (called at once, before the pause after typing). */
    fun typing(q: String) { latest = q.trim().lowercase() }

    /** T-356: all search look-ups share one request budget per time window (typing one word starts several). */
    private val searchBudget = StalkerFindLogic.RequestBudget(StalkerFindLogic.SEARCH_BUDGET, StalkerFindLogic.SEARCH_WINDOW_MS)

    /** T-363: milliseconds until the whole search budget is free again (the wait before an automatic retry). */
    fun searchFreeInMs(): Long = synchronized(lock) { searchBudget.fullIn(System.currentTimeMillis()) }

    /** T-356: all detail-page look-ups share one request budget per time window (see [StalkerFindLogic.DETAIL_WINDOW_BUDGET]). */
    private val detailBudget = StalkerFindLogic.RequestBudget(StalkerFindLogic.DETAIL_WINDOW_BUDGET, StalkerFindLogic.SEARCH_WINDOW_MS)

    private fun once(key: String): Boolean = synchronized(lock) { done.add(key) }

    private fun cats(c: Context, u: String): List<StalkerFindLogic.Cat> =
        StalkerMore.pending(c, u).map { StalkerFindLogic.Cat(it.type, it.id, it.name, it.total) }

    private fun langOf(name: String): String = LangTagLogic.of(name, "", false)

    /** Detail page of [item]: look for its versions in the preferred languages. Returns the number of titles added. */
    suspend fun lookup(c: Context, item: Item): Int {
        if (item.kind == Kind.LIVE) return 0
        val u = PlaylistStore.shownUrl ?: return 0
        val src = StalkerLogic.parse(u) ?: return 0
        val pref = LangVersions.pref()
        if (!StalkerFindLogic.needsLookup(item.lang, pref, LangVersions.langsOf(item))) return 0
        val wanted = LangMergeLogic.normKey(item.mk)
        val key = "t|$u|$wanted"
        if (!once(key)) return 0
        val types = if (item.kind == Kind.MOVIE) setOf("vod") else setOf("series", "vod")
        val cands = StalkerFindLogic.candidates(cats(c, u), pref, ::langOf, types, item.quality)
        if (cands.isEmpty()) return 0
        val budget = synchronized(lock) { StalkerFindLogic.detailBudget(detailBudget.left(System.currentTimeMillis())) }
        if (budget == 0) {
            synchronized(lock) { done.remove(key) }   // may run when the page is opened again later
            Diag.note("T-356 version look-up skipped: request budget used up for now")
            return 0
        }
        // Leaving the page stops the look-up at its next request (the coroutine of the page is cancelled)
        val ctx = currentCoroutineContext()
        return lookupWith(c, u, item) {
            val f = StalkerApi.findTitle(src, cands, item.title, budget, stopAtFirst = true) { ctx.isActive }
            synchronized(lock) {
                detailBudget.spend(f.requests, System.currentTimeMillis())
                if (f.stopped) done.remove(key)   // not looked up to the end: may run again
            }
            val keep = parse(f).filter { it.kind == item.kind && LangMergeLogic.normKey(it.mk) == wanted }
            Diag.note(
                "T-356 version look-up: ${f.requests} requests, ${keep.size} found" +
                    (if (f.unsorted > 0) ", ${f.unsorted} unsorted" else "") + (if (f.stopped) ", stopped: the page was left" else "")
            )
            keep
        }
    }

    /**
     * T-363: outcome of a search look-up, for the note next to the hit count. [phase] null: nothing to show (no Stalker
     * list, every title already loaded, or the text changed before the look-up ended). [added]: titles added to the list.
     */
    class SearchResult(val phase: StalkerFindLogic.Phase?, val added: Int = 0)

    /**
     * Search text [q]: look for titles starting with it, and with "the " before it (T-363, [StalkerFindLogic.portalTexts]),
     * in the categories of the preferred languages. [onStart] runs on the caller's thread right before the first request.
     */
    suspend fun search(c: Context, q: String, onStart: () -> Unit = {}): SearchResult {
        val none = SearchResult(null)
        val text = q.trim()
        if (text.length < StalkerFindLogic.MIN_QUERY) return none
        val u = PlaylistStore.shownUrl ?: return none
        val src = StalkerLogic.parse(u) ?: return none
        val lower = text.lowercase()
        latest = lower
        // Already searched to the end in this session (this text, or a shorter one it starts with): nothing new on the portal
        if (synchronized(lock) { StalkerFindLogic.coveredBy(lower, complete) }) return SearchResult(StalkerFindLogic.Phase.DONE)
        // Still running from an earlier call (the same text typed again), or ended in categories that ignore sorting by name:
        // no note, so the screen never says "searched" while a look-up is still going
        if (!once("s|$u|$lower")) return none
        val cands = StalkerFindLogic.candidates(cats(c, u), LangVersions.pref(), ::langOf, setOf("vod", "series"), null)
        if (cands.isEmpty()) return none
        val budget = synchronized(lock) { searchBudget.left(System.currentTimeMillis()) }
        if (budget < StalkerFindLogic.MIN_LEFT) {
            synchronized(lock) { done.remove("s|$u|$lower") }   // may run later, when the budget allows it again
            Diag.note("T-356 search on the portal skipped: request budget used up for now")
            return SearchResult(StalkerFindLogic.Phase.UNFINISHED)
        }
        onStart()
        var stopped = false
        var unfinished = false
        var unsorted = false
        val added = lookupWith(c, u) {
            val found = ArrayList<Item>()
            val texts = StalkerFindLogic.portalTexts(lower)
            var used = 0
            var requests = 0
            // T-363: category by category, every text before the next category. The second text reuses the category's first
            // and last page (cached by StalkerApi), so it costs only its own binary search; a budget that runs out leaves
            // whole categories for the next try instead of the second text everywhere.
            run {
                for (cat in cands) for (t in texts) {
                    val left = budget - used
                    if (left < StalkerFindLogic.MIN_LEFT) { unfinished = true; return@run }
                    // A newer search text stops this search at its next request; the requests made so far still count
                    val f = StalkerApi.findTitle(src, listOf(cat), t, left, prefix = true) { latest == lower }
                    used += f.requests
                    requests += f.requests
                    synchronized(lock) { searchBudget.spend(f.requests, System.currentTimeMillis()) }
                    found += parse(f)
                    if (f.stopped) { stopped = true; return@run }
                    // Budget ran out: another try later gets further. A category that ignores sorting by name cannot be searched
                    // this way at all, so it does not ask for another try; it only keeps the text from counting as searched to the end
                    if (f.skipped > 0) unfinished = true
                    if (f.unsorted > 0) unsorted = true
                }
            }
            synchronized(lock) {
                // Not searched to the end (text changed or budget used up): the same text may run again later
                if (stopped || unfinished) done.remove("s|$u|$lower")
                else if (!unsorted) complete.add(lower)
            }
            Diag.note(
                "T-356 search on the portal (${texts.size} texts, ${cands.size} categories): $requests requests, ${found.size} found" +
                    (if (unsorted) ", some categories unsorted" else "") + (if (unfinished) ", budget used up" else "") +
                    (if (stopped) ", stopped: the text changed" else "")
            )
            found
        }
        return when {
            stopped -> none
            unfinished -> SearchResult(StalkerFindLogic.Phase.UNFINISHED, added)
            else -> SearchResult(StalkerFindLogic.Phase.DONE, added)
        }
    }

    private fun parse(f: StalkerApi.Found): List<Item> = if (f.m3u.isBlank()) emptyList() else M3uParser.parse("#EXTM3U\n" + f.m3u)

    /**
     * [opened]: the title whose versions were looked up. It joins the found versions, so a version found later (and
     * shown instead, see [LangVersions.preferredSeries]) also offers the one that was opened.
     */
    private suspend fun lookupWith(c: Context, u: String, opened: Item? = null, find: () -> List<Item>): Int = withContext(Dispatchers.IO) {
        busy = true
        try {
            val found = runCatching(find).onFailure { Diag.note("T-356 look-up failed: ${it.javaClass.simpleName}") }.getOrDefault(emptyList())
            LangVersions.addFound(if (found.isNotEmpty() && opened != null) listOf(opened) + found else found)
            val fresh = PlaylistStore.appendItems(c, u, found)
            if (fresh.isNotEmpty()) runCatching { LangVersions.build(PlaylistStore.channels) }
                .onFailure { Diag.note("T-356 language index not rebuilt: ${it.javaClass.simpleName}") }
            fresh.size
        } finally {
            busy = false
        }
    }
}
