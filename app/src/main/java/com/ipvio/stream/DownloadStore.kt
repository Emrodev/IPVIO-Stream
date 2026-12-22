@file:OptIn(androidx.media3.common.util.UnstableApi::class)

package com.ipvio.stream

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.media3.datasource.DataSpec
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.HttpDataSource
import androidx.media3.datasource.TransferListener
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.NoOpCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.offline.Download
import androidx.media3.exoplayer.offline.DownloadManager
import androidx.media3.exoplayer.offline.DownloadRequest
import androidx.media3.exoplayer.offline.DownloadService
import androidx.media3.exoplayer.scheduler.Requirements
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors

/**
 * T-052a: the download engine (Media3 offline). One manager per profile (own folder), the files live in the app's own folder
 * on external storage. The service [VodDownloadService] runs the downloads in the foreground.
 * [progress]: per download id, percent 0..100, or [FAILED] / [DONE]. Compose reads it, so the buttons update.
 */
object DownloadStore {
    const val DONE = 100
    const val FAILED = -2

    private const val PREFS = "ipvio_vod"
    /** Last use is written at most once per hour per download (keeps the preferences quiet during playback). */
    private const val USE_STEP_MS = 60L * 60 * 1000

    /** Progress per download id (observable). */
    val progress = mutableStateMapOf<String, Int>()

    /** T-476: failed downloads. The engine's [DownloadManager.getCurrentDownloads] leaves them out, so they are kept here. */
    private val failedOnes: MutableMap<String, Download> = ConcurrentHashMap()

    /** T-476: why a download failed since the app started (translated when shown). */
    private val failedWhy = mutableStateMapOf<String, String>()

    /** The reason as shown text, or null when none is known. */
    fun whyFailed(id: String): String? = failedWhy[id]

    /** What a waiting download waits for (German key), or null when it waits for its turn. */
    fun waitsFor(c: Context): String? = DownloadFailureLogic.waitsFor(manager(c).notMetRequirements == 0, wifiOnly(c))

    /** T-085: raised on every change of a download (pause, resume, finish, removal); screens read it to redraw. */
    var version by mutableIntStateOf(0)
        private set

    @Volatile private var manager: DownloadManager? = null   // T-095: read without the lock by hasAny
    private var store: SimpleCache? = null
    /** database and download threads of the engine, closed by [release] (before, each release left them open). */
    private var dbProvider: StandaloneDatabaseProvider? = null
    private var pool: java.util.concurrent.ExecutorService? = null
    /** Addresses of finished downloads (address → download id): the player reads these from the cache (cache key = address). */
    private val doneIds: MutableMap<String, String> = ConcurrentHashMap()
    private val bg = CoroutineScope(SupervisorJob() + Dispatchers.IO + BgWork.guard)   // T-093: errors logged, no app crash

    /** T-478: one automatic deletion at a time. */
    private val cleanupLock = Mutex()
    /** T-478: removals of the automatic deletion the engine has not finished yet, and how they ended. Main thread only. */
    private val autoRemoving = HashSet<String>()
    private var autoRemoved = 0
    private var autoFailed = 0
    private const val PLAYING_POLL_MS = 10_000L

    /**
     * T-084: the places the downloads can be stored: the app folder on the internal storage and on each SD card or USB stick
     * (no permission needed). The first one is the place used before the choice existed.
     */
    fun baseDirs(c: Context): List<File> {
        val ext = runCatching { c.getExternalFilesDirs(null).filterNotNull() }.getOrDefault(emptyList())
        return ext.ifEmpty { listOf(c.filesDir) }
    }

    /** Preference key of the chosen place (per profile, like the downloads themselves). */
    private fun baseKey(): String = Profiles.scopedName("dl_base", Profiles.active)

    /** The chosen place of the active profile; the first place when none is chosen or the chosen one is no longer there. */
    fun baseDir(c: Context): File {
        val saved = runCatching { prefs(c).getString(baseKey(), null) }.getOrNull()
        val list = baseDirs(c)
        return list.firstOrNull { it.absolutePath == saved } ?: list.first()
    }

    /** Folder of the downloads of the active profile, on the chosen place (app-specific, no permission needed). */
    fun folder(c: Context): File = File(baseDir(c), DownloadLogic.folderName(Profiles.scopedName("downloads", Profiles.active)))

    private fun prefs(c: Context) = c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Setting "download only on Wi-Fi" (default off: the user decides). */
    fun wifiOnly(c: Context): Boolean = runCatching { prefs(c).getBoolean("wifi_only", false) }.getOrDefault(false)

    /** Changes the setting; running downloads pause or continue at once. */
    fun setWifiOnly(c: Context, on: Boolean) {
        runCatching { prefs(c).edit().putBoolean("wifi_only", on).apply() }
        manager(c).setRequirements(requirementsFor(on))
    }

    /** Automatic deletion: days without use after which a finished download is removed (0 = off, the default). */
    fun autoDeleteDays(c: Context): Int = runCatching { prefs(c).getInt("auto_days", 0) }.getOrDefault(0)

    /** Changes the setting and checks the downloads at once. */
    fun setAutoDeleteDays(c: Context, days: Int) {
        runCatching { prefs(c).edit().putInt("auto_days", days).apply() }
        bg.launch { cleanup(c) }
    }

    /** Only unmetered networks (Wi-Fi, Ethernet) when [wifi] is set, otherwise any network. */
    private fun requirementsFor(wifi: Boolean): Requirements =
        Requirements(if (wifi) Requirements.NETWORK_UNMETERED else Requirements.NETWORK)

    /**
     * T-084: moves the downloads of the active profile to [base]. Refused while something plays or downloads. Stops the
     * engine, copies every file, checks the sizes, remembers the new place and only then removes the old files. Returns null
     * on success: the app must restart, so that the engine uses the new folder. On failure the old files stay, and the
     * copies are removed again.
     */
    suspend fun moveTo(c: Context, base: File): String? = withContext(Dispatchers.IO) {
        val app = c.applicationContext
        val active = runCatching {
            manager(app).currentDownloads.count { it.state == Download.STATE_DOWNLOADING || it.state == Download.STATE_QUEUED }
        }.getOrDefault(0)
        DownloadMoveLogic.reason(AppNav.playing, active)?.let { return@withContext it }
        val from = folder(app)
        val to = File(base, DownloadLogic.folderName(Profiles.scopedName("downloads", Profiles.active)))
        if (to.absolutePath == from.absolutePath) return@withContext null
        // the cache keeps the downloaded media in sub-folders (0 to 9) next to its index files. Before, only the files
        // at the top were copied and deleted: the moved downloads had no media, and the media stayed on the old place.
        val files = DownloadMoveLogic.filesOf(from)
        val size = files.sumOf { it.length() }
        if (!DownloadMoveLogic.hasRoom(size, base.usableSpace)) return@withContext DownloadMoveLogic.MSG_ROOM
        val copies = mutableListOf<File>()
        try {
            // Engine stopped first: the cache index is written and nothing writes into the folder during the copy
            app.stopService(Intent(app, VodDownloadService::class.java))
            release()
            to.mkdirs()
            DownloadMoveLogic.copyTree(from, to, files, copies)
        } catch (e: Exception) {
            copies.forEach { runCatching { it.delete() } }
            return@withContext DownloadMoveLogic.MSG_FAILED
        }
        prefs(app).edit().putString(baseKey(), base.absolutePath).commit()
        runCatching { from.deleteRecursively() }
        null
    }

    /** T-086: the app's own list of finished downloads (see DoneListLogic). */
    private fun doneKey(): String = Profiles.scopedName("done_list", Profiles.active)

    private fun doneList(c: Context): List<DoneListLogic.Item> =
        DoneListLogic.decode(runCatching { prefs(c).getString(doneKey(), null) }.getOrNull())

    @Synchronized
    private fun recordDone(d: Download) {
        val c = appContext ?: return
        val title = runCatching { String(d.request.data ?: ByteArray(0), Charsets.UTF_8) }.getOrDefault(d.request.id)
        val item = DoneListLogic.Item(d.request.id, title, d.request.uri.toString(), d.bytesDownloaded)
        runCatching { prefs(c).edit().putString(doneKey(), DoneListLogic.encode(DoneListLogic.add(doneList(c), item))).apply() }
        progress[d.request.id] = DONE
        version++
    }

    /** Stops the engine and its cache (the next [manager] call starts them again). */
    @Synchronized
    private fun release() {
        runCatching { manager?.release() }
        runCatching { store?.release() }
        runCatching { pool?.shutdown() }
        runCatching { dbProvider?.close() }
        manager = null
        store = null
        pool = null
        dbProvider = null
        doneIds.clear()
        progress.clear()
        failedOnes.clear()
        autoRemoving.clear()
        autoRemoved = 0
        autoFailed = 0
    }

    /** Free bytes on the download storage. */
    fun freeBytes(c: Context): Long = runCatching { folder(c).apply { mkdirs() }.usableSpace }.getOrDefault(0L)

    @Synchronized
    fun manager(c: Context): DownloadManager {
        manager?.let { return it }
        val app = c.applicationContext
        appContext = app
        val db = StandaloneDatabaseProvider(app).also { dbProvider = it }   // closed by release
        val dir = folder(app).apply { mkdirs() }
        val cache = SimpleCache(dir, NoOpCacheEvictor(), db)
        store = cache
        val http = DefaultHttpDataSource.Factory()
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(30_000)
        val m = DownloadManager(app, db, cache, DefaultDataSource.Factory(app, PlayerUaHttp.wrap(http) { PlayerUaHttp.sources(app) }), Executors.newFixedThreadPool(2).also { pool = it })
        // One download at a time: a slow connection gets the full bandwidth and the progress stays readable
        m.setMaxParallelDownloads(1)
        m.setRequirements(requirementsFor(wifiOnly(app)))
        m.addListener(object : DownloadManager.Listener {
            // T-476: the engine reads the stored downloads after its start and reports no change for them. Without this the
            // app knew nothing about them: an empty Downloads page and "Download" on a title that is already there.
            override fun onInitialized(downloadManager: DownloadManager) = loaded(app, downloadManager)
            override fun onDownloadChanged(manager: DownloadManager, download: Download, finalException: Exception?) {
                // T-085 diagnostics: state changes in the in-app log, to find lists that show "no downloads"
                Diag.note("Download ${download.request.id.take(40)}: state ${download.state}, known ${manager.currentDownloads.size}")
                if (download.state == Download.STATE_FAILED) failed(app, download, finalException) else failedWhy.remove(download.request.id)
                update(download)
            }
            override fun onDownloadRemoved(manager: DownloadManager, download: Download) {
                Diag.note("Download ${download.request.id.take(40)}: removed from the engine, state ${download.state}")
                version++
                progress.remove(download.request.id)
                failedWhy.remove(download.request.id)
                failedOnes.remove(download.request.id)
                doneIds.remove(download.request.uri.toString())
                removed(app, download)
            }
        })
        m.currentDownloads.forEach { update(it) }
        Diag.note("Download engine started: ${m.currentDownloads.size} known downloads, folder ${dir.name}")
        manager = m
        return m
    }

    /** T-476: a failed download says so at once, with the reason (before: only the state on the Downloads page). */
    private fun failed(c: Context, d: Download, error: Exception?) {
        val chain = generateSequence<Throwable>(error) { it.cause }.take(8).toList()
        val code = chain.firstNotNullOfOrNull { (it as? HttpDataSource.InvalidResponseCodeException)?.responseCode }
        val why = Lang.tr(DownloadFailureLogic.reason(code, chain.map { it.message.orEmpty() })).replace("{0}", code?.toString().orEmpty())
        failedWhy[d.request.id] = why
        val title = runCatching { String(d.request.data ?: ByteArray(0), Charsets.UTF_8) }.getOrDefault("")
        Diag.note("Download ${d.request.id.take(40)}: failed, code ${code ?: "-"}, ${chain.lastOrNull()?.javaClass?.simpleName ?: "-"}")
        AppToast.show(c, Lang.tr("Download fehlgeschlagen: {0}").replace("{0}", title) + " · " + why, true)
    }

    private fun update(d: Download) {
        if (d.state == Download.STATE_FAILED) failedOnes[d.request.id] = d else failedOnes.remove(d.request.id)
        version++
        if (d.state == Download.STATE_COMPLETED) recordDone(d)
        val addr = d.request.uri.toString()
        if (d.state == Download.STATE_COMPLETED) doneIds[addr] = d.request.id
        else if (d.state != Download.STATE_DOWNLOADING) doneIds.remove(addr)
        progress[d.request.id] = progressOf(d)
    }

    private fun progressOf(d: Download): Int = when (d.state) {
        Download.STATE_COMPLETED -> DONE
        Download.STATE_FAILED -> FAILED
        else -> d.percentDownloaded.toInt().coerceIn(0, 99)
    }

    private fun loaded(c: Context, m: DownloadManager) {
        // failed ones are only in the engine's index
        runCatching {
            m.downloadIndex.getDownloads(Download.STATE_FAILED).use { while (it.moveToNext()) failedOnes[it.download.request.id] = it.download }
        }
        // T-478: finished ones are only in the index too. The index is shared by all profiles, so only those whose files
        // are in this profile's folder are taken over.
        val finished = runCatching {
            readIndex(m, Download.STATE_COMPLETED).filter { hasFiles(it.request.uri.toString()) }
        }.getOrDefault(emptyList())
        val current = m.currentDownloads
        val engine = current + (failedOnes.values + finished).filter { f -> current.none { it.request.id == f.request.id } }
        Diag.note("Download engine loaded: ${engine.size} known downloads")
        engine.forEach { d -> if (d.state == Download.STATE_COMPLETED) doneIds[d.request.uri.toString()] = d.request.id }
        val listed = doneList(c).filter { (store?.getCachedLength(it.uri, 0, 1) ?: 0L) > 0L }
        listed.forEach { doneIds.putIfAbsent(it.uri, it.id) }
        progress.putAll(DownloadLoadLogic.progressAfterLoad(engine.map { it.request.id to progressOf(it) }, listed.map { it.id }))
        // completed ones also go into the app's own list, as on a change (T-086)
        engine.filter { it.state == Download.STATE_COMPLETED }.forEach { recordDone(it) }
        version++
        // T-478: the check after a start, once the stored downloads are known
        bg.launch { cleanup(c) }
    }

    private fun readIndex(m: DownloadManager, vararg states: Int): List<Download> =
        m.downloadIndex.getDownloads(*states).use { c -> buildList { while (c.moveToNext()) add(c.download) } }

    /** True when the folder of this profile holds something of this address. */
    private fun hasFiles(url: String): Boolean = (store?.getCachedLength(url, 0, 1) ?: 0L) > 0L

    /** T-478: takes a finished download out of the app's own list, with its time of use. */
    @Synchronized
    private fun forget(c: Context, id: String) {
        prefs(c).edit().putString(doneKey(), DoneListLogic.encode(DoneListLogic.remove(doneList(c), id))).remove("used_$id").apply()
        progress.remove(id)
        version++
    }

    /** T-478: after the engine removed a download. The entry goes only together with its files. */
    private fun removed(c: Context, d: Download) {
        val rec = doneList(c).firstOrNull { it.id == d.request.id }
        val left = rec != null && hasFiles(rec.uri)
        if (rec != null && !left) forget(c, rec.id)
        if (!autoRemoving.remove(d.request.id)) return
        if (left) {
            autoFailed++
            progress[rec!!.id] = DONE
            doneIds[rec.uri] = rec.id
        } else autoRemoved++
        if (autoRemoving.isEmpty()) {
            Diag.note("Automatic deletion: $autoRemoved removed, $autoFailed kept")
            autoRemoved = 0
            autoFailed = 0
        }
    }

    /**
     * Starts the download of a movie or episode. [variantUrl] = the chosen quality of an HLS master playlist (null = [url] itself).
     * Null = queued; otherwise why not, as a German key.
     */
    fun enqueue(c: Context, item: Item, url: String, variantUrl: String? = null): String? {
        // T-379a: the address without a playlist header suffix (the cache key is the address the player plays); downloads send no playlist headers
        val src = StreamHeaderLogic.clean(variantUrl ?: url)
        if (!DownloadLogic.supported(src)) return DownloadFailureLogic.NOT_STARTED
        if (!DownloadLogic.hasRoom(freeBytes(c))) return DownloadFailureLogic.NO_SPACE
        val id = DownloadLogic.keyFor(item)
        progress[id] = 0
        // No custom cache key: the cache key is the address, so the player finds the download by the address it plays.
        // The title travels with the request (shown in the download list).
        val builder = DownloadRequest.Builder(id, Uri.parse(src)).setData(item.title.toByteArray(Charsets.UTF_8))
        if (HlsLogic.isHls(src)) builder.setMimeType(MimeTypes.APPLICATION_M3U8)
        if (DownloadLogic.isDash(src)) builder.setMimeType(MimeTypes.APPLICATION_MPD)
        return try {
            DownloadService.sendAddDownload(c, VodDownloadService::class.java, builder.build(), true)
            null
        } catch (e: Exception) {
            // e.g. the system refuses to start the download service
            progress.remove(id)
            Diag.note("Download ${id.take(40)}: not started, ${e.javaClass.simpleName}")
            DownloadFailureLogic.NOT_STARTED
        }
    }

    /**
     * Episodes (T-052a): one tap downloads the episode. An HLS master playlist is resolved to its best quality without a question.
     * Runs in the background; the start itself happens on the main thread (progress state).
     */
    fun startBest(c: Context, item: Item, url: String) {
        val app = c.applicationContext
        bg.launch {
            val best = if (HlsLogic.isHls(url)) {
                EpgNet.fetch(StreamHeaderLogic.clean(url))?.let { HlsLogic.variants(it, StreamHeaderLogic.clean(url)) }.orEmpty().maxByOrNull { it.bandwidth }?.uri
            } else null
            Handler(Looper.getMainLooper()).post {
                enqueue(app, item, url, best)?.let { AppToast.show(app, Lang.tr(it), true) }
            }
        }
    }

    /** Address to play for [item] when it is downloaded (the chosen quality for HLS), otherwise null. */
    fun localUrlFor(c: Context, item: Item): String? {
        val id = DownloadLogic.keyFor(item)
        manager(c).currentDownloads.firstOrNull { it.request.id == id && it.state == Download.STATE_COMPLETED }?.let { return it.request.uri.toString() }
        // T-086: finished, but the engine no longer lists it: play it from the cache if the file is still there
        return doneList(c).firstOrNull { it.id == id }?.uri?.takeIf { (store?.getCachedLength(it, 0, 1) ?: 0L) > 0L }
    }

    /** One row of the download list: id, title, Media3 state, bytes on the storage. */
    class Entry(val id: String, val title: String, val state: Int, val bytes: Long, val url: String, val percent: Int = 0, val missing: Boolean = false)

    /** All downloads (finished, running, failed), for the download list. */
    fun entries(c: Context): List<Entry> {
        val current = manager(c).currentDownloads
        val live = current + failedOnes.values.filter { f -> current.none { it.request.id == f.request.id } }
        val fromEngine = live.map { d ->
            Entry(d.request.id, runCatching { String(d.request.data ?: ByteArray(0), Charsets.UTF_8) }.getOrDefault(d.request.id), d.state, d.bytesDownloaded, d.request.uri.toString(),
                d.percentDownloaded.toInt().coerceIn(0, 99))
        }
        // T-086: finished downloads the engine no longer lists; "missing" when their files are gone
        val fromList = DoneListLogic.missingFrom(doneList(c), live.map { it.request.id }.toHashSet()).map { r ->
            Entry(r.id, r.title, Download.STATE_COMPLETED, r.bytes, r.uri, 100, missing = (store?.getCachedLength(r.uri, 0, 1) ?: 0L) <= 0L)
        }
        return fromEngine + fromList
    }

    /** Stop reason used for a paused download (any value other than "none" keeps it stopped). */
    private const val PAUSE_REASON = 1

    /** Pauses a download; the file stays and the download can continue later (T-052a queue). */
    fun pause(c: Context, id: String) =
        DownloadService.sendSetStopReason(c, VodDownloadService::class.java, id, PAUSE_REASON, false)

    /** Continues a paused download. */
    fun resume(c: Context, id: String) =
        DownloadService.sendSetStopReason(c, VodDownloadService::class.java, id, Download.STOP_REASON_NONE, false)

    /** Starts a failed download again: removes it, then adds the same request again (after the removal has been processed). */
    fun retry(c: Context, id: String) {
        val request = (failedOnes[id] ?: manager(c).currentDownloads.firstOrNull { it.request.id == id })?.request ?: return
        DownloadService.sendRemoveDownload(c, VodDownloadService::class.java, id, false)
        Handler(Looper.getMainLooper()).postDelayed({
            DownloadService.sendAddDownload(c, VodDownloadService::class.java, request, true)
        }, 500L)
    }

    /** True when at least one download exists. The sidebar asks once after its first frame, which starts the engine. */
    fun hasAny(c: Context): Boolean {
        // T-095: called while the sidebar is composed. The engine is no longer started here (it changed the download state
        // and the log in the middle of a composition, and opened its database in the first frame): it starts right after
        // the frame on the main thread, and [progress] (Compose state) redraws the sidebar when downloads are known.
        if (manager == null) startSoon(c)
        return progress.isNotEmpty()
    }

    private val starting = java.util.concurrent.atomic.AtomicBoolean(false)

    /** T-095: starts the engine on the main thread after the current frame (once; later calls do nothing). */
    private fun startSoon(c: Context) {
        if (!starting.compareAndSet(false, true)) return
        val app = c.applicationContext
        Handler(Looper.getMainLooper()).post { runCatching { manager(app) }; starting.set(false) }
    }

    /** Removes a download by id and its file (and its use record). */
    fun removeId(c: Context, id: String) {
        Diag.note("Download ${id.take(40)}: removed by the user")
        val c0 = c.applicationContext
        val rec = doneList(c0).firstOrNull { it.id == id }
        if (rec != null) {
            runCatching { prefs(c0).edit().putString(doneKey(), DoneListLogic.encode(DoneListLogic.remove(doneList(c0), id))).apply() }
            progress.remove(id)
            version++
            // Engine does not know it: remove the cached content here (best effort; HLS segments keep their own keys).
            // T-478: asked in the index; finished downloads are not among the current ones, and removing the playlist
            // here before the engine read it would leave the segments of an HLS download behind.
            if (runCatching { manager(c0).downloadIndex.getDownload(id) == null }.getOrDefault(false)) bg.launch { runCatching { store?.removeResource(rec.uri) } }
        }
        runCatching { prefs(c).edit().remove("used_$id").apply() }
        DownloadService.sendRemoveDownload(c, VodDownloadService::class.java, id, false)
    }

    /** Removes a download and its file. */
    fun remove(c: Context, item: Item) = removeId(c, DownloadLogic.keyFor(item))

    /**
     * Automatic deletion (T-052a, repaired in T-478): removes finished downloads that were not used for the chosen number
     * of days, see [DownloadAutoDeleteLogic]. Runs in the background after the start of the engine and after a change of the
     * setting; it waits while something plays.
     */
    private suspend fun cleanup(c: Context) = cleanupLock.withLock {
        val app = c.applicationContext
        if (autoDeleteDays(app) !in DownloadAutoDeleteLogic.CHOICES) return@withLock
        while (AppNav.playing) delay(PLAYING_POLL_MS)
        val days = autoDeleteDays(app)
        val m = manager(app)
        val p = prefs(app)
        // the finished downloads are not among the engine's current ones: they are read from the index. When that
        // fails, the exception ends the check and nothing is removed.
        val index = readIndex(m)
        val known = index.map { it.request.id }.toHashSet()
        fun used(id: String) = runCatching { p.getLong("used_$id", 0L) }.getOrDefault(0L)
        val listedOnly = doneList(app).filter { it.id !in known }
        val downloads = index.map {
            val url = it.request.uri.toString()
            DownloadAutoDeleteLogic.Candidate(it.request.id, url, it.state == Download.STATE_COMPLETED, hasFiles(url), used(it.request.id), it.updateTimeMs)
        } + listedOnly.map {
            // without the engine's entry only a single file can be removed completely
            val single = !HlsLogic.isHls(it.uri) && !DownloadLogic.isDash(it.uri)
            DownloadAutoDeleteLogic.Candidate(it.id, it.uri, true, single && hasFiles(it.uri), used(it.id), 0L)
        }
        val now = System.currentTimeMillis()
        val plan = DownloadAutoDeleteLogic.plan(days, now, downloads)
        if (plan.stamp.isNotEmpty()) p.edit().apply { plan.stamp.forEach { putLong("used_$it", now) } }.apply()
        Diag.note("Automatic deletion check: $days days, ${plan.delete.size} due")
        if (plan.delete.isEmpty()) return@withLock
        withContext(Dispatchers.Main) {
            // playback or another choice may have started in the meantime
            if (AppNav.playing || autoDeleteDays(app) != days || manager !== m) return@withContext
            val busy = m.currentDownloads.map { it.request.id }.toHashSet()
            var direct = 0
            for (id in plan.delete) {
                if (id in busy) continue
                runCatching {
                    if (id in known) {
                        autoRemoving.add(id)
                        m.removeDownload(id)
                    } else listedOnly.firstOrNull { it.id == id }?.let {
                        store?.removeResource(it.uri)
                        if (!hasFiles(it.uri)) { doneIds.remove(it.uri); forget(app, id); direct++ }
                    }
                }.onFailure { autoRemoving.remove(id); Diag.note("Automatic deletion: one not removed, ${it.javaClass.simpleName}") }
            }
            if (direct > 0) Diag.note("Automatic deletion: $direct removed without an engine entry")
        }
    }

    /** Called when a finished download is played: keeps the "last used" date (at most once per hour). */
    private fun touch(id: String) {
        val c = appContext ?: return
        val p = prefs(c)
        val now = System.currentTimeMillis()
        if (now - p.getLong("used_$id", 0L) > USE_STEP_MS) p.edit().putLong("used_$id", now).apply()
    }

    @Volatile private var appContext: Context? = null

    /**
     * Data source factory for playback (T-052a): a finished download is read from the cache, every other address goes to
     * [upstream] exactly as before. The cache is read only, so streaming never fills it.
     */
    fun playbackFactory(c: Context, upstream: DataSource.Factory): DataSource.Factory {
        manager(c)
        appContext = c.applicationContext
        val cacheFactory = CacheDataSource.Factory()
            .setCache(store!!)
            .setUpstreamDataSourceFactory(upstream)
            .setCacheWriteDataSinkFactory(null)
        return DataSource.Factory { DownloadAwareDataSource(cacheFactory.createDataSource(), upstream.createDataSource()) { isLocal(it) } }
    }

    /** Read from the cache: a finished download, or a segment or playlist that the cache already holds (HLS). */
    private fun isLocal(u: Uri): Boolean {
        val id = doneIds[u.toString()]
        if (id != null) { touch(id); return true }
        return (store?.getCachedLength(u.toString(), 0, 1) ?: 0L) > 0L
    }
}

/** Picks the cache or the network per opened address (T-052a). Keeps the choice until the address is closed. */
@androidx.media3.common.util.UnstableApi
class DownloadAwareDataSource(
    private val local: DataSource, private val remote: DataSource, private val isDone: (Uri) -> Boolean
) : DataSource {
    private var current: DataSource? = null

    override fun open(dataSpec: DataSpec): Long {
        val d = if (isDone(dataSpec.uri)) local else remote
        current = d
        return d.open(dataSpec)
    }

    override fun read(buffer: ByteArray, offset: Int, length: Int): Int = current?.read(buffer, offset, length) ?: -1

    override fun getUri(): Uri? = current?.uri

    override fun getResponseHeaders(): Map<String, List<String>> = current?.responseHeaders ?: emptyMap()

    override fun close() {
        current?.close()
        current = null
    }

    override fun addTransferListener(transferListener: TransferListener) {
        local.addTransferListener(transferListener)
        remote.addTransferListener(transferListener)
    }
}
