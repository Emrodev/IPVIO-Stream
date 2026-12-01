package com.ipvio.stream

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * T-108e (first part): where a Browse view comes from in the database. Set only by the callers whose list is exactly a
 * provider category ([category] = its name, as in [Item.group]) or the whole kind ("All movies", "Newly added").
 * Every other Browse view (genres, Top lists, history, search, imported lists) keeps the in-memory list.
 */
data class BrowseDbReq(val kind: Kind, val category: String?)

/**
 * T-108e: a Browse list read from the playlist database page by page (decisions E1–E12 in the task file). Its row numbers
 * are known for the whole list (exact count and positions), the cards of a page are read when the focus comes near
 * ([want]) and kept in a small cache. [get] returns a placeholder for a card that is not read yet; screens ask [at] and
 * draw a skeleton for null.
 */
class BrowsePaged internal constructor(
    private val catalog: Catalog, private val rowids: IntArray, private val placeholder: Item
) : AbstractList<Item>(), RandomAccess {
    override val size: Int get() = rowids.size

    private val pages = mutableStateMapOf<Int, List<Item>>()
    private val loading = HashSet<Int>()

    /** A page could not be read (for example the playlist was reloaded meanwhile): the screen goes back to the old path. */
    var broken by mutableStateOf(false)
        private set

    fun at(index: Int): Item? = pages[index / BrowseDbLogic.PAGE]?.getOrNull(index % BrowseDbLogic.PAGE)

    override fun get(index: Int): Item = at(index) ?: placeholder

    /** Same object only: a list compare would read every card (Compose compares state values and effect keys). */
    override fun equals(other: Any?): Boolean = other === this

    override fun hashCode(): Int = System.identityHashCode(this)

    /** Reads page [p] on the calling (background) thread; the result is put into the cache on the main thread. */
    internal suspend fun loadNow(p: Int) {
        if (pages.containsKey(p)) return
        val from = p * BrowseDbLogic.PAGE
        val to = minOf(from + BrowseDbLogic.PAGE, rowids.size)
        if (from >= to) return
        val items = catalog.cards(rowids.copyOfRange(from, to))
        withContext(Dispatchers.Main) { pages[p] = items }
    }

    /** Read ahead around the focus ([BrowseDbLogic.pagesFor]) and drop far pages ([BrowseDbLogic.evict]). Main thread. */
    fun want(focus: Int) {
        if (broken) return
        val wanted = BrowseDbLogic.pagesFor(focus, size)
        for (p in wanted) {
            if (pages.containsKey(p) || !synchronized(loading) { loading.add(p) }) continue
            scope.launch {
                try {
                    loadNow(p)
                } catch (e: Exception) {
                    Diag.note("Browse database page not read: " + e.javaClass.simpleName)
                    withContext(Dispatchers.Main) { broken = true }
                } finally {
                    synchronized(loading) { loading.remove(p) }
                }
            }
        }
        for (p in BrowseDbLogic.evict(pages.keys.toList(), focus, wanted)) pages.remove(p)
    }

    private companion object {
        val scope = CoroutineScope(SupervisorJob() + BgWork.io + BgWork.guard)
    }
}

/** T-108e: opens a Browse list from the database, or null (old path). Test build only ([CatalogSwitch.browse]). */
internal object BrowseDb {
    /**
     * The list of [db] in Browse sort [sort], with the pages around [focus] already read (the first screen never shows a
     * placeholder, the remembered title is there at once). [want] describes the filters; [oldIds] gives the old path's ids
     * for the test build check (E9). Background thread only.
     */
    suspend fun open(c: Context, db: BrowseDbReq?, sort: Int, want: BrowseDbLogic.Want, focus: Int, oldIds: () -> List<String>): BrowsePaged? {
        if (!CatalogSwitch.browse || db == null) return null
        try {
            BrowseDbLogic.oldPathReason(want)?.let { Diag.note("Browse database: old path ($it)"); return null }
            val order = BrowseDbLogic.orderOf(sort) ?: return null
            val url = PlaylistStore.shownUrl ?: return null
            val cat = Catalog.get(c, PlaylistStore.key(url)) ?: run { Diag.note("Browse database: old path (no database)"); return null }
            if (cat.liveMeta.hidden != PlaylistStore.hiddenNow) { Diag.note("Browse database: old path (other language choice)"); return null }
            val grp = db.category?.let { name -> cat.category(db.kind, name) ?: run { Diag.note("Browse database: old path (category not found)"); return null } }
            val t0 = SpeedLog.now()
            val rows = cat.browseIds(db.kind, grp?.id)
            val idsMs = SpeedLog.now() - t0
            val prefLids = LangVersions.pref().mapNotNull { cat.langIds[it] }.toIntArray()
            val datedBelow = (CatalogLogic.rankBase(db.kind, cat.count(Kind.MOVIE)) + cat.counts.dated(db.kind)).toInt()
            val ids = BrowseDbLogic.select(rows, db.kind == Kind.MOVIE, prefLids, order, datedBelow)
            val placeholder = Item("\u0000browse", db.kind, "", null, "", null, "")
            val paged = BrowsePaged(cat, ids, placeholder)
            val t1 = SpeedLog.now()
            for (p in BrowseDbLogic.pagesFor(focus, ids.size).let { r -> if (r.isEmpty()) r else r.first..minOf(r.last, r.first + 1) }) paged.loadNow(p)
            val pageMs = SpeedLog.now() - t1
            Diag.note(BrowseDbLogic.speedLine(SpeedLog.now() - t0, ids.size, idsMs, rows.size, pageMs, if (grp != null) "category" else "whole kind"))
            // E9: the test build compares with the old path and keeps the old list when anything differs
            val old = oldIds()
            val full = old.size <= BrowseDbLogic.CHECK_FULL
            val dbIds = cat.idsOf(if (full) ids else ids.copyOfRange(0, minOf(ids.size, BrowseDbLogic.CHECK_HEAD)))
            val diff = when {
                full -> BrowseDbLogic.firstDifference(old, dbIds)
                old.size != ids.size -> minOf(old.size, ids.size)
                else -> BrowseDbLogic.firstDifference(old.take(BrowseDbLogic.CHECK_HEAD), dbIds)
            }
            Diag.note(BrowseDbLogic.checkLine(ids.size, diff, full))
            return if (diff < 0) paged else null
        } catch (e: Exception) {
            Diag.note("Browse database: old path (" + e.javaClass.simpleName + ")")
            return null
        }
    }
}
