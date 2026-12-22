package com.ipvio.stream

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.File
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.io.RandomAccessFile
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream
import kotlin.coroutines.coroutineContext

/**
 * T-385: slow title index of the shown Stalker playlist (rules in [CatalogIndexLogic]). Reads every page of every movie and
 * series category that the first load left out, one request every [CatalogIndexLogic.GAP_MS], and appends the titles to a
 * gzip file (`stalker_index_<key>.gz`, one gzip member per write; a reader reads all members). The state of each category
 * is in `stalker_index_<key>.tsv`, so the index goes on where it stopped after a restart. It waits while something plays
 * and while a portal search runs. Search reads the file directly ([find]), so the titles cost no memory until found.
 */
object CatalogIndex {
    private val scope = CoroutineScope(SupervisorJob() + BgWork.io + BgWork.guard)
    private val lock = Any()
    private var job: Job? = null
    private var runningFor: String? = null

    /** Progress for Settings: pages read, pages in all, titles in the file, time left (ms, null = not known yet), paused. */
    data class State(val read: Int, val all: Int, val titles: Int, val leftMs: Long?, val paused: Boolean, val complete: Boolean)

    var state by mutableStateOf<State?>(null)
        private set

    private fun file(c: Context, u: String) = File(c.filesDir, "stalker_index_" + PlaylistStore.key(u) + ".gz")
    private fun stateFile(c: Context, u: String) = File(c.filesDir, "stalker_index_" + PlaylistStore.key(u) + ".tsv")

    /** Playlists removed while their index ran: the stopping run must not write their files again. */
    private val removed = HashSet<String>()

    /**
     * The playlist [u] was removed, cleared or changed its address: stop its index and delete its files. The run stops at
     * its next step; the files are deleted now and once more after it ended, so its last save cannot leave them behind.
     */
    fun delete(c: Context, u: String) {
        val ctx = c.applicationContext
        val old = synchronized(lock) {
            removed += u
            if (runningFor == u) { job?.cancel(); runningFor = null; state = null }
            job
        }
        fun rm() { file(ctx, u).delete(); stateFile(ctx, u).delete() }
        rm()
        // Not when the same playlist was added again meanwhile (its new run owns the files then)
        scope.launch { old?.join(); if (synchronized(lock) { u in removed }) rm() }
    }

    /** Titles in the index file (counted while reading it, also by [find]). */
    @Volatile private var titles = 0

    /** Start (or keep running) the index for the shown playlist [u] when it is a Stalker portal. */
    fun start(c: Context, u: String?) {
        val src = u?.let { StalkerLogic.parse(it) } ?: run { stop(); return }
        val ctx = c.applicationContext
        synchronized(lock) {
            if (runningFor == u && job?.isActive == true) return
            removed -= u
            // The old run may still be in a request or a write: the new one waits for it, so only one writes the files
            val old = job
            old?.cancel()
            runningFor = u
            job = scope.launch {
                old?.join()
                try { run(ctx, u, src) } catch (e: CancellationException) { throw e } catch (e: Exception) {
                    Diag.note("T-385 title index stopped: ${e.javaClass.simpleName}")
                }
            }
        }
    }

    /** A new list was loaded: stop; [start] begins again with the new categories (the state of known ones is kept). */
    fun stop() = synchronized(lock) { job?.cancel(); runningFor = null }   // the job is kept: the next start waits for it

    private fun busy(): Boolean = AppNav.playing || StalkerFind.progress != null

    private suspend fun run(c: Context, u: String, src: StalkerLogic.Source) {
        val cats0 = StalkerMore.pending(c, u).filter { it.type == "vod" || it.type == "series" }
            .map { StalkerFindLogic.Cat(it.type, it.id, it.name, it.total) }
        val saved = runCatching { stateFile(c, u).readText() }.getOrNull()
        val f = file(c, u)
        val keepState = when (CatalogIndexLogic.recovery(f.length(), CatalogIndexLogic.stateBytes(saved))) {
            CatalogIndexLogic.Recovery.KEEP -> true
            CatalogIndexLogic.Recovery.CUT -> {
                // Bytes after the last save: perhaps a write cut off by a crash; its pages are read again
                runCatching { RandomAccessFile(f, "rw").use { it.setLength(CatalogIndexLogic.stateBytes(saved)) } }.isSuccess
            }
            CatalogIndexLogic.Recovery.RESET -> false
        }
        if (!keepState) { Diag.note("T-385 title index starts again (file and state did not fit)"); f.delete() }
        var cats = CatalogIndexLogic.merge(if (keepState) CatalogIndexLogic.decodeState(saved) else emptyList(), cats0)
        if (cats.isEmpty()) return
        titles = countTitles(file(c, u))
        val known = HashSet<String>()
        var knownLoaded = false
        val buf = ArrayList<CatalogIndexLogic.Row>()
        var sincePages = 0
        var perPageMs = 0L
        val lastFp = HashMap<String, String>()
        fun save() {
            if (synchronized(lock) { u in removed }) { buf.clear(); return }
            if (buf.isNotEmpty() && file(c, u).length() >= CatalogIndexLogic.MAX_FILE_BYTES) {
                Diag.note("T-385 title index full: no further titles are kept"); buf.clear()
            }
            if (buf.isNotEmpty()) { append(file(c, u), buf); titles += buf.size; buf.clear() }
            // The state is written after the titles, with the file length it belongs to (see CatalogIndexLogic.recovery)
            runCatching { stateFile(c, u).writeText(CatalogIndexLogic.encodeState(cats, file(c, u).length())) }
            sincePages = 0
        }
        fun show(paused: Boolean) {
            val (read, all) = CatalogIndexLogic.progress(cats)
            val now = System.currentTimeMillis()
            state = State(read, all, titles + buf.size, if (read >= all) null else CatalogIndexLogic.leftMs(all - read, perPageMs),
                paused, CatalogIndexLogic.complete(cats, now))
        }
        show(false)
        try {
            while (coroutineContext.isActive) {
                if (busy()) { show(true); save(); delay(5_000); continue }
                val now = System.currentTimeMillis()
                when (val step = CatalogIndexLogic.next(cats, now)) {
                    is CatalogIndexLogic.Step.Idle -> { save(); show(false); delay((step.atMs - now).coerceIn(60_000, 3_600_000)); continue }
                    is CatalogIndexLogic.Step.Read -> {
                        val t0 = System.currentTimeMillis()
                        val pg = StalkerApi.indexPage(src, step.cat.type, step.cat.id, step.cat.name, step.page)
                        val rows = pg.rows
                        if (rows == null) { show(true); save(); Diag.note("T-385 title index waits: ${if (pg.limited) "429" else "no answer"}"); delay(CatalogIndexLogic.BACKOFF_MS); continue }
                        // The same page again (a portal that ignores p=): the category ends here
                        val fp = CatalogIndexLogic.fingerprint(rows.map { it.id })
                        val again = lastFp[step.cat.id] == fp
                        lastFp[step.cat.id] = fp
                        perPageMs = if (perPageMs == 0L) System.currentTimeMillis() - t0 else (perPageMs * 4 + (System.currentTimeMillis() - t0)) / 5
                        if (!again) buf += rows
                        val pages = CatalogIndexLogic.pagesOf(pg.total, pg.per)
                        val updated = CatalogIndexLogic.afterRead(step.cat, step.page, if (again) 0 else rows.size, pages, System.currentTimeMillis())
                        cats = cats.map { if (it.type == updated.type && it.id == updated.id) updated else it }
                        if (++sincePages >= CatalogIndexLogic.FLUSH_PAGES || updated.done) save()
                    }
                    is CatalogIndexLogic.Step.Refresh -> {
                        if (!knownLoaded) { save(); readIds(file(c, u), known); knownLoaded = true }
                        refresh(src, step.cat, known, buf)?.let { done ->
                            cats = cats.map { if (it.type == done.type && it.id == done.id) done else it }
                            save()
                        } ?: run { show(true); delay(CatalogIndexLogic.BACKOFF_MS); continue }
                    }
                }
                show(false)
                delay(CatalogIndexLogic.GAP_MS)
            }
        } finally { save() }
    }

    /** Daily refresh of [cat]: page 1, 2, … until a known title; new ones into [buf]. null = no answer (try again later). */
    private suspend fun refresh(
        src: StalkerLogic.Source, cat: CatalogIndexLogic.CatState, known: HashSet<String>, buf: MutableList<CatalogIndexLogic.Row>,
    ): CatalogIndexLogic.CatState? {
        var p = 1
        while (true) {
            val pg = StalkerApi.indexPage(src, cat.type, cat.id, cat.name, p)
            val rows = pg.rows ?: return null
            val r = CatalogIndexLogic.refreshPage(rows.map { it.id }) { it in known }
            rows.take(r.keep).forEach { if (known.add(it.id)) buf += it }
            if (r.stop || p >= maxOf(cat.pages, 1)) return cat.copy(refreshed = System.currentTimeMillis(), newest = rows.firstOrNull()?.id ?: cat.newest)
            p++
            delay(CatalogIndexLogic.GAP_MS)
        }
    }

    private fun append(f: File, rows: List<CatalogIndexLogic.Row>) {
        runCatching {
            GZIPOutputStream(FileOutputStream(f, true)).bufferedWriter(Charsets.UTF_8).use { w ->
                rows.forEach { r -> CatalogIndexLogic.encode(r).takeIf { it.isNotEmpty() }?.let { w.write(it); w.write("\n") } }
            }
        }.onFailure { Diag.note("T-385 title index not written: ${it.javaClass.simpleName}") }
    }

    private fun lines(f: File, each: (String) -> Unit) {
        if (!f.exists()) return
        runCatching {
            BufferedReader(InputStreamReader(GZIPInputStream(f.inputStream().buffered(1 shl 16)), Charsets.UTF_8), 1 shl 16).use { r ->
                while (true) each(r.readLine() ?: break)
            }
        }.onFailure { Diag.note("T-385 title index read stopped: ${it.javaClass.simpleName}") }   // a cut last member: the rest is kept
    }

    private fun countTitles(f: File): Int { var n = 0; lines(f) { n++ }; return n }

    private fun readIds(f: File, into: MutableSet<String>) = lines(f) { l -> l.substringBefore('\t').takeIf { it.isNotEmpty() }?.let(into::add) }

    /** Every category is indexed and fresh: search needs no portal request. */
    fun complete(c: Context, u: String): Boolean =
        CatalogIndexLogic.complete(CatalogIndexLogic.decodeState(runCatching { stateFile(c, u).readText() }.getOrNull()), System.currentTimeMillis())

    /** Titles of playlist [u] in the index whose name contains [text], as M3U lines (at most [CatalogIndexLogic.FIND_MAX]). */
    fun find(c: Context, u: String, text: String): String {
        val sb = StringBuilder()
        val seen = HashSet<String>()
        var n = 0
        lines(file(c, u)) { l ->
            if (n >= CatalogIndexLogic.FIND_MAX) return@lines
            val name = l.split('\t', limit = 7).getOrNull(5) ?: return@lines
            if (!CatalogIndexLogic.matches(name, text)) return@lines
            val row = CatalogIndexLogic.decode(l) ?: return@lines
            if (seen.add(row.id)) { sb.append(row.entry).append('\n'); n++ }
        }
        return sb.toString()
    }
}
