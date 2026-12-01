package com.ipvio.stream

import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.os.Looper
import android.os.SystemClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.locks.ReentrantReadWriteLock
import kotlin.concurrent.read
import kotlin.concurrent.write

/**
 * T-108c: read API of the playlist database (`pl_<key>.db`, ADR 0007). The queries the screens will need from T-108e on:
 * categories per kind, a page of a category or a whole kind in the provider's or a rank order (keyset paging, no
 * `OFFSET`), counts from `meta`, titles by id or by a set of ids, language versions (`merge_key`), episodes of a series
 * (back into [EpisodeTable]) and the search over the packed keys ([SearchKeysLogic]). SQL and row conversion are in
 * [CatalogLogic] (JVM tests).
 *
 * **Nothing reads this yet** ([CatalogSwitch.READ] is false): in this stage only the test build uses it, for the
 * Diagnostics lines ([report]).
 *
 * Rules:
 * - Never on the main thread (design rule 1): every read checks the thread. The test build stops with an error, so a slip
 *   shows at once; a release build writes one line to Diagnostics and goes on.
 * - One read-only connection per database (design rule 9). The file is never written after it was put in place; a new
 *   load replaces it, then [drop] closes the old connection.
 * - A file without `complete` in `meta` or of another schema version is not used (it is a cache, the next load rebuilds it).
 */
class Catalog private constructor(
    private val db: SQLiteDatabase,
    val file: File,
    private val stamp: Long,
    private val prefixes: Array<String?>,
    private val groups: Array<Category?>,
    val counts: CatalogLogic.MetaCounts
) {
    /** A category of the database: [id] for page queries, [name] as in [Item.group], [count] titles. */
    class Category(val id: Int, val kind: Kind, val name: String, val ord: Int, val count: Int, val dated: Int)

    private val lock = ReentrantReadWriteLock()
    private var closed = false
    private val pool = StringPool()
    @Volatile private var keys: SearchKeysLogic.Keys? = null

    private fun prefix(id: Int): String? = prefixes.getOrNull(id)
    private fun groupName(id: Int): String? = groups.getOrNull(id)?.name

    private fun <T> query(sql: String, args: Array<String>?, row: (Cursor) -> T): List<T> {
        offMain()
        return lock.read {
            check(!closed) { "closed" }
            db.rawQuery(sql, args).use { c ->
                val out = ArrayList<T>(c.count.coerceAtLeast(0))
                while (c.moveToNext()) out.add(row(c))
                out
            }
        }
    }

    private fun rowOf(c: Cursor): CatalogLogic.Row = CatalogLogic.Row(
        rowid = c.getLong(0), id = c.getString(1), kind = c.getInt(2), title = c.getString(3),
        year = if (c.isNull(4)) null else c.getInt(4),
        urlPre = if (c.isNull(5)) 0 else c.getInt(5), urlSuf = c.getString(6),
        logoPre = if (c.isNull(7)) 0 else c.getInt(7), logoSuf = c.getString(8),
        grp = c.getInt(9), quality = c.getString(10)?.let { pooled(it) }, tvgId = c.getString(11), lang = pooled(c.getString(12)),
        src = c.getInt(13), added = c.getLong(14), tmdb = if (c.isNull(15)) 0 else c.getInt(15)
    )

    /** Languages and qualities repeat on every row: one string each. */
    private fun pooled(s: String): String = synchronized(pool) { pool.of(s) }

    private fun item(r: CatalogLogic.Row, eps: List<Episode> = emptyList()): Item? = CatalogLogic.toItem(r, ::prefix, ::groupName, eps)

    // ------------------------------------------------------------------ categories and counts (memory, no query)

    /** Categories of [kind] in the provider's order. */
    fun categories(kind: Kind): List<Category> = groups.filterNotNull().filter { it.kind == kind }

    fun count(kind: Kind): Int = counts.count(kind)

    // ------------------------------------------------------------------ pages

    /**
     * One page of [kind] ([category] = null: the whole kind) in order [sort] ([reverse] = the other direction), after
     * the key [after] (null = from the start; the key of the next page is [CatalogLogic.Page.last]).
     */
    fun page(kind: Kind, category: Int?, sort: CatalogLogic.Sort, reverse: Boolean, after: Long?): CatalogLogic.Page<Item> {
        val dated = if (category != null) counts.dated(category) else counts.dated(kind)
        return pageRaw(kind, category, sort, CatalogLogic.effectiveReverse(sort, reverse, dated), after)
    }

    /** [page] with the direction already decided ([rev] = keys descending). */
    private fun pageRaw(kind: Kind, category: Int?, sort: CatalogLogic.Sort, rev: Boolean, after: Long?): CatalogLogic.Page<Item> {
        val inCat = category != null
        val key = after ?: CatalogLogic.startKey(rev)
        val args = if (inCat) arrayOf(CatalogLogic.kindCode(kind).toString(), category.toString(), key.toString())
        else arrayOf(CatalogLogic.kindCode(kind).toString(), key.toString())
        val rows = query(CatalogLogic.pageSql(sort, inCat, rev), args) { c -> rowOf(c) to c.getLong(CatalogLogic.COLS_N) }
        val items = rows.mapNotNull { (r, k) -> item(r)?.let { it to k } }
        return CatalogLogic.Page.of(items, { it.second }).let { p -> CatalogLogic.Page(p.rows.map { it.first }, p.keys, p.more) }
    }

    /**
     * The page that starts at display position [index] (restoring a remembered position), or null where positions are not
     * known without counting (whole kind in provider order, category in a rank order: page forward with [page] there).
     */
    fun pageAt(kind: Kind, category: Int?, sort: CatalogLogic.Sort, reverse: Boolean, index: Int): CatalogLogic.Page<Item>? {
        val inCat = category != null
        val dated = if (inCat) counts.dated(category!!) else counts.dated(kind)
        val rev = CatalogLogic.effectiveReverse(sort, reverse, dated)
        val total = if (inCat) counts.count(category!!) else counts.count(kind)
        val key = CatalogLogic.keyBefore(sort, inCat, rev, index, total, CatalogLogic.rankBase(kind, counts.count(Kind.MOVIE))) ?: return null
        return pageRaw(kind, category, sort, rev, key)
    }

    // ------------------------------------------------------------------ lookups

    /** The title with [id] (first in playlist order when the same address is in several categories), or null. */
    fun byId(id: String, withEpisodes: Boolean = false): Item? {
        val r = query(CatalogLogic.byIdsSql(1), arrayOf(id), ::rowOf).firstOrNull() ?: return null
        val eps = if (withEpisodes && r.kind == 2) episodesOfRow(r.rowid) else emptyList()
        return item(r, eps)
    }

    /** Titles for [ids] in the order asked (favorites, history, My list); missing ids are left out. Without episodes. */
    fun byIds(ids: List<String>): List<Item> {
        val rows = ArrayList<CatalogLogic.Row>()
        for (chunk in CatalogLogic.chunks(ids)) rows.addAll(query(CatalogLogic.byIdsSql(chunk.size), chunk.toTypedArray(), ::rowOf))
        return CatalogLogic.inRequestOrder(ids, rows) { it.id }.mapNotNull { item(it) }
    }

    /** Titles by row number in the order given (search hits). Without episodes. */
    fun byRowids(rowids: LongArray): List<Item> {
        val rows = ArrayList<CatalogLogic.Row>()
        for (chunk in CatalogLogic.chunks(rowids.toList())) {
            rows.addAll(query(CatalogLogic.byRowidsSql(chunk.size), Array(chunk.size) { chunk[it].toString() }, ::rowOf))
        }
        return CatalogLogic.inRowidOrder(rowids, rows) { it.rowid }.mapNotNull { item(it) }
    }

    /** Every language version of [mk] ([Item.mk], T-099), the first per language in playlist order. */
    fun versions(mk: String): List<Item> {
        val (key, kind) = CatalogLogic.mergeKeyOfMk(mk) ?: return emptyList()
        val rows = query(CatalogLogic.VERSIONS_SQL, arrayOf(key, kind.toString()), ::rowOf)
        return CatalogLogic.firstPerLang(rows) { it.lang }.mapNotNull { item(it) }
    }

    /** Episodes of the series with [id] as [EpisodeTable]; empty when it has none. */
    fun episodes(id: String): List<Episode> =
        query(CatalogLogic.EPISODES_BY_ID_SQL, arrayOf(id)) { c -> c.getInt(0) to c.getBlob(1) }.firstOrNull()
            ?.let { (pre, data) -> CatalogLogic.episodeTable(pre, data, ::prefix) } ?: emptyList()

    private fun episodesOfRow(rowid: Long): List<Episode> =
        query(CatalogLogic.EPISODES_SQL, arrayOf(rowid.toString())) { c -> c.getInt(0) to c.getBlob(1) }.firstOrNull()
            ?.let { (pre, data) -> CatalogLogic.episodeTable(pre, data, ::prefix) } ?: emptyList()

    /** Rows really stored in the file (Diagnostics check against `meta`). Walks an index: background only. */
    fun rowCount(): Int = query(CatalogLogic.COUNT_SQL, null) { it.getInt(0) }.firstOrNull() ?: 0

    // ------------------------------------------------------------------ search (packed keys)

    /** File of the packed search keys next to the database. */
    val keysFile: File get() = File(file.path.removeSuffix(".db") + ".keys")

    /**
     * Hits of [q] among movies and series (row numbers; titles with [byRowids]), the same as [SearchIndex.find]. The keys
     * are opened on the first search (decision C3: memory-mapped, read into arrays only when mapping fails). Empty when the
     * key file is missing or belongs to another database.
     */
    fun search(q: String): SearchKeysLogic.Hits {
        offMain()
        if (stamp == 0L) return SearchKeysLogic.Hits(LongArray(0), LongArray(0))
        val k = keys ?: synchronized(this) {
            keys ?: (SearchKeysLogic.open(keysFile, stamp, MAPPED_KEYS) ?: SearchKeysLogic.open(keysFile, stamp, false))?.also { keys = it }
        } ?: return SearchKeysLogic.Hits(LongArray(0), LongArray(0))
        return k.find(q)
    }

    private fun close() {
        lock.write {
            if (closed) return
            closed = true
            keys = null
            runCatching { db.close() }
        }
    }

    companion object {
        /**
         * C3 (T-108c): the search keys are memory-mapped (0.1 MB Java heap instead of about 11 MB at 500,000 titles, the
         * same speed on the host). Set to false to read them into arrays if the device test line shows mapping slower.
         */
        const val MAPPED_KEYS = true

        private val open = HashMap<String, Entry>()
        private val scope = CoroutineScope(SupervisorJob() + BgWork.io + BgWork.guard)
        private val reported = HashSet<Int>()

        /** Database file of the playlist with [key] and its packed search keys. */
        fun keysFile(c: Context, key: Int): File = File(c.filesDir, "pl_$key.keys")

        private fun offMain() {
            if (Looper.myLooper() != Looper.getMainLooper()) return
            if (BuildConfig.DEBUG) throw IllegalStateException("Playlist database read on the main thread")
            Diag.report("Playlist database read on the main thread")
        }

        /**
         * The database of the playlist with [key], or null when there is none (yet), it is incomplete or of another schema.
         * Opens it on first use; a replaced file (new load) is opened again. Background thread only.
         */
        fun get(c: Context, key: Int): Catalog? {
            offMain()
            val f = CatalogDb.file(c, key)
            synchronized(open) {
                open[f.path]?.let { cur ->
                    if (f.exists() && f.lastModified() == cur.opened) return cur.catalog
                    open.remove(f.path); cur.catalog.close()
                }
                val cat = openFile(f) ?: return null
                open[f.path] = Entry(cat, f.lastModified())
                return cat
            }
        }

        /** An open database and the modification time of its file when it was opened. */
        private class Entry(val catalog: Catalog, val opened: Long)

        /** Closes the connection to [f] (the file is about to be replaced or deleted). */
        fun drop(f: File) {
            synchronized(open) { open.remove(f.path) }?.catalog?.close()
        }

        private fun openFile(f: File): Catalog? {
            if (!f.isFile) return null
            val db = try {
                SQLiteDatabase.openDatabase(f.path, null, SQLiteDatabase.OPEN_READONLY or SQLiteDatabase.NO_LOCALIZED_COLLATORS)
            } catch (e: Exception) {
                Diag.note("Database not opened: " + e.javaClass.simpleName)
                return null
            }
            return try {
                if (db.version != CatalogLogic.SCHEMA_VERSION) { db.close(); return null }
                val meta = ArrayList<Pair<String, String>>()
                db.rawQuery(CatalogLogic.META_SQL, null).use { cur -> while (cur.moveToNext()) meta.add(cur.getString(0) to (cur.getString(1) ?: "")) }
                val counts = CatalogLogic.MetaCounts.parse(meta)
                if (!counts.complete || counts.schema != CatalogLogic.SCHEMA_VERSION) { db.close(); return null }
                val pre = ArrayList<Pair<Int, String>>()
                db.rawQuery(CatalogLogic.PREFIX_SQL, null).use { cur -> while (cur.moveToNext()) pre.add(cur.getInt(0) to cur.getString(1)) }
                val prefixes = arrayOfNulls<String>((pre.maxOfOrNull { it.first } ?: 0) + 1)
                for ((id, t) in pre) if (id > 0) prefixes[id] = t
                val gl = ArrayList<Category>()
                db.rawQuery(CatalogLogic.GROUPS_SQL, null).use { cur ->
                    while (cur.moveToNext()) {
                        val id = cur.getInt(0)
                        val kind = CatalogLogic.kindOf(cur.getInt(1)) ?: continue
                        gl.add(Category(id, kind, cur.getString(2), cur.getInt(3), counts.count(id), counts.dated(id)))
                    }
                }
                val groups = arrayOfNulls<Category>((gl.maxOfOrNull { it.id } ?: 0) + 1)
                for (g in gl) groups[g.id] = g
                Catalog(db, f, counts.keysStamp, prefixes, groups, counts)
            } catch (e: Exception) {
                runCatching { db.close() }
                Diag.note("Database not opened: " + e.javaClass.simpleName)
                null
            }
        }

        /**
         * Test build only (the only build that writes the database): one Diagnostics line with size and rows ("Database:
         * …"), and with [probe] the read test with timings ([CatalogProbe]). Runs in the background; once per app start
         * unless [force] (after a new database was written).
         */
        fun report(c: Context, key: Int, force: Boolean) {
            if (!CatalogSwitch.write) return
            synchronized(reported) { if (!reported.add(key) && !force) return }
            val app = c.applicationContext
            scope.launch {
                runCatching {
                    val cat = get(app, key) ?: return@launch
                    val t0 = SystemClock.elapsedRealtime()
                    val rows = cat.rowCount()
                    val countMs = SystemClock.elapsedRealtime() - t0
                    Diag.note(CatalogLogic.sizeLine(cat.file.length(), cat.keysFile.length(), rows, cat.counts) + ", counted in $countMs ms")
                    if (force) CatalogProbe.run(cat)
                }.onFailure { Diag.note("Database not read: " + it.javaClass.simpleName) }
            }
        }
    }
}

/**
 * T-108c, test build only: times the read API on the device right after a database was written, so the speed of the new
 * path can be compared with the "Speed" lines of the old path before any screen uses it. Numbers only; the two search
 * texts are fixed ("the" = many hits, "xqzv" = no hit, typo pass), never a user's search.
 */
internal object CatalogProbe {
    private inline fun <T> timed(block: () -> T): Pair<T, Long> {
        val t = System.nanoTime()
        val r = block()
        return r to (System.nanoTime() - t) / 1_000_000
    }

    fun run(cat: Catalog) {
        runCatching {
            val big = cat.categories(Kind.MOVIE).maxByOrNull { it.count }
            val (first, firstMs) = timed { if (big != null) cat.page(Kind.MOVIE, big.id, CatalogLogic.Sort.PROVIDER, false, null) else null }
            val (_, catTitleMs) = timed { if (big != null) cat.page(Kind.MOVIE, big.id, CatalogLogic.Sort.TITLE, false, null) else null }
            val movies = cat.count(Kind.MOVIE)
            val (_, deepMs) = timed { cat.pageAt(Kind.MOVIE, null, CatalogLogic.Sort.TITLE, false, movies * 3 / 4) }
            val (_, newMs) = timed { cat.page(Kind.MOVIE, null, CatalogLogic.Sort.NEW, false, null) }
            // 300 ids from the first pages of the whole list (not timed), then one lookup of all of them
            val ids = ArrayList<String>()
            var after: Long? = null
            while (ids.size < 300) {
                val p = cat.page(Kind.MOVIE, null, CatalogLogic.Sort.PROVIDER, false, after)
                ids.addAll(p.rows.map { it.id }); after = p.last
                if (!p.more) break
            }
            val (found, idsMs) = timed { cat.byIds(ids.take(300)) }
            val (_, versionsMs) = timed { first?.rows?.firstOrNull()?.let { cat.versions(it.mk) } }
            val series = cat.page(Kind.SERIES, null, CatalogLogic.Sort.PROVIDER, false, null).rows.firstOrNull()
            val (eps, epsMs) = timed { series?.let { cat.episodes(it.id) } ?: emptyList() }
            Diag.note(
                "Database read test: first page $firstMs ms, category A-Z $catTitleMs ms, deep A-Z page $deepMs ms, " +
                    "newest $newMs ms, ${found.size} by id $idsMs ms, versions $versionsMs ms, ${eps.size} episodes $epsMs ms"
            )
            keys(cat)
        }.onFailure { Diag.note("Database read test stopped: " + it.javaClass.simpleName) }
    }

    /** R5: the packed search keys read into arrays and memory-mapped, the same two searches on both (decision C3). */
    private fun keys(cat: Catalog) {
        val f = cat.keysFile
        val (arr, loadArr) = timed { SearchKeysLogic.open(f, cat.counts.keysStamp, mapped = false) }
        val (map, loadMap) = timed { SearchKeysLogic.open(f, cat.counts.keysStamp, mapped = true) }
        if (arr == null || map == null) { Diag.note("Search keys test: no key file"); return }
        fun ms(k: SearchKeysLogic.Keys, q: String): Pair<Int, Long> {
            k.find(q)   // first run warms the code and the file pages
            val runs = (1..3).map { timed { k.find(q).size } }
            return runs[0].first to runs.map { it.second }.sorted()[1]
        }
        val (manyA, manyArrMs) = ms(arr, "the")
        val (_, manyMapMs) = ms(map, "the")
        val (_, noneArrMs) = ms(arr, "xqzv")
        val (_, noneMapMs) = ms(map, "xqzv")
        Diag.note(
            "Search keys test: ${arr.titles} titles, ${CatalogLogic.mb(f.length())} MB, load arrays $loadArr ms, " +
                "load mapped $loadMap ms; many hits ($manyA) arrays $manyArrMs ms, mapped $manyMapMs ms; " +
                "no hit arrays $noneArrMs ms, mapped $noneMapMs ms"
        )
    }
}
