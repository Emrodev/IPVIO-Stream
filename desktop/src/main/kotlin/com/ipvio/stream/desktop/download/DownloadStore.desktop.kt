package com.ipvio.stream

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.ipvio.stream.desktop.download.DownloadEngine
import com.ipvio.stream.desktop.download.DownloadStates
import com.ipvio.stream.desktop.download.Job
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * T-486: the downloads of the Windows app, with the same methods as the Android DownloadStore (Media3), so the screens of
 * the app work unchanged. The work is done by [DownloadEngine]; the files lie in one folder per profile in the user's
 * profile (`%LOCALAPPDATA%\IPVIO Stream\data\downloads`).
 */
object DownloadStore {
    const val DONE = 100
    const val FAILED = -2

    private const val PREFS = "ipvio_vod"
    private const val USE_STEP_MS = 60L * 60 * 1000

    /** Progress per download id (observable). */
    val progress = mutableStateMapOf<String, Int>()
    private val failedWhy = mutableStateMapOf<String, String>()
    /** Raised on every change of a download; screens read it to redraw. */
    var version by mutableIntStateOf(0)
        private set

    @Volatile private var engine: DownloadEngine? = null
    @Volatile private var appContext: Context? = null
    private val starting = AtomicBoolean(false)
    private val bg = CoroutineScope(SupervisorJob() + Dispatchers.IO + BgWork.guard)

    class Entry(val id: String, val title: String, val state: Int, val bytes: Long, val url: String, val percent: Int = 0, val missing: Boolean = false)

    private fun prefs(c: Context) = c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun baseDirs(c: Context): List<File> = listOf(c.getExternalFilesDirs(null).first())
    fun folder(c: Context): File = File(baseDirs(c).first(), DownloadLogic.folderName(Profiles.scopedName("downloads", Profiles.active)))
    fun freeBytes(c: Context): Long = runCatching { folder(c).apply { mkdirs() }.usableSpace }.getOrDefault(0L)

    fun whyFailed(id: String): String? = failedWhy[id]
    fun waitsFor(c: Context): String? = null

    @Synchronized
    fun engine(c: Context): DownloadEngine {
        val dir = folder(c)
        engine?.let { if (it.dir == dir) return it else it.close() }
        val app = c.applicationContext
        appContext = app
        val e = DownloadEngine(dir, agent = { url -> agentFor(app, url) }, onChange = { job -> onUi { changed(app, job) } })
        engine = e
        val jobs = e.jobs()
        onUi {
            progress.clear(); failedWhy.clear()
            jobs.forEach { show(it) }
            version++
        }
        Diag.note("Downloads: ${jobs.size} known")
        bg.launch { cleanup(app) }
        return e
    }

    /** Only for the next start and tests: stops the running download, it goes on later. */
    @Synchronized
    fun release() {
        engine?.close()
        engine = null
    }

    private fun agentFor(c: Context, url: String): String =
        BrowserUa.get(PlayerUaLogic.hostOf(url)) ?: PlayerUaLogic.forStream(url, PlayerUaHttp.sources(c), BuildConfig.VERSION_NAME)

    private fun onUi(f: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) f() else Handler(Looper.getMainLooper()).post { f() }
    }

    private fun progressOf(j: Job): Int = when (j.state) {
        DownloadStates.DONE -> DONE
        DownloadStates.FAILED -> FAILED
        else -> j.percent.coerceIn(0, 99)
    }

    private fun why(j: Job): String = Lang.tr(j.error).replace("{0}", if (j.httpCode > 0) j.httpCode.toString() else "")

    private fun show(j: Job) {
        progress[j.id] = progressOf(j)
        if (j.state == DownloadStates.FAILED) failedWhy[j.id] = why(j) else failedWhy.remove(j.id)
    }

    /** UI thread. */
    private fun changed(c: Context, j: Job) {
        val now = engine?.job(j.id)
        version++
        if (now == null) { progress.remove(j.id); failedWhy.remove(j.id); return }
        val newFailure = now.state == DownloadStates.FAILED && progress[now.id] != FAILED
        show(now)
        if (newFailure) {
            Diag.note("Download ${now.id.take(40)}: failed, code ${if (now.httpCode > 0) now.httpCode else "-"}")
            AppToast.show(c, Lang.tr("Download fehlgeschlagen: {0}").replace("{0}", now.title) + " · " + why(now), true)
        }
    }

    /** Starts the download of a film or episode. Null = queued; otherwise why not, as a German key. */
    fun enqueue(c: Context, item: Item, url: String, variantUrl: String? = null): String? {
        val src = StreamHeaderLogic.clean(variantUrl ?: url)
        // DASH streams are not stored by the Windows version
        if (!DownloadLogic.supported(src) || DownloadLogic.isDash(src) || !src.startsWith("http", true)) return DownloadFailureLogic.NOT_STARTED
        if (!DownloadLogic.hasRoom(freeBytes(c))) return DownloadFailureLogic.NO_SPACE
        val id = DownloadLogic.keyFor(item)
        progress[id] = 0
        return runCatching { engine(c).add(id, item.title, src, HlsLogic.isHls(src)); null }.getOrElse {
            progress.remove(id)
            Diag.note("Download ${id.take(40)}: not started, ${it.javaClass.simpleName}")
            DownloadFailureLogic.NOT_STARTED
        }
    }

    /** Episodes: one tap downloads the episode, of an HLS master playlist its best quality. */
    fun startBest(c: Context, item: Item, url: String) {
        val app = c.applicationContext
        bg.launch {
            val best = if (HlsLogic.isHls(url)) {
                EpgNet.fetch(StreamHeaderLogic.clean(url))?.let { HlsLogic.variants(it, StreamHeaderLogic.clean(url)) }.orEmpty().maxByOrNull { it.bandwidth }?.uri
            } else null
            onUi { enqueue(app, item, url, best)?.let { AppToast.show(app, Lang.tr(it), true) } }
        }
    }

    /** The address of a finished download of [item]; the player reads the file for it, see [playAddress]. */
    fun localUrlFor(c: Context, item: Item): String? {
        val e = engine(c)
        val j = e.job(DownloadLogic.keyFor(item)) ?: return null
        return j.url.takeIf { e.fileOf(j) != null }
    }

    /**
     * What the player really opens for a stream address, asked each time it loads one: the buffer of a running recording of
     * this channel, the file of a finished download (on Android the player reads such an address from the download cache),
     * otherwise [url] itself. Titles, progress and error handling keep the address of the provider.
     */
    fun playAddress(url: String): String = DesktopRecording.relayFor(url) ?: downloadedFile(url) ?: url

    /** The file of a finished download of [url]; also notes the use, for the automatic deletion. */
    private fun downloadedFile(url: String): String? {
        val e = engine ?: return null
        val c = appContext ?: return null
        val clean = StreamHeaderLogic.clean(url)
        val (job, file) = e.jobs().firstNotNullOfOrNull { j -> if (j.url == clean) e.fileOf(j)?.let { j to it } else null } ?: return null
        val p = prefs(c)
        val now = System.currentTimeMillis()
        if (now - p.getLong("used_" + job.id, 0L) > USE_STEP_MS) p.edit().putLong("used_" + job.id, now).apply()
        return file.absolutePath
    }

    fun entries(c: Context): List<Entry> {
        val e = engine(c)
        return e.jobs().map { j ->
            Entry(j.id, j.title, j.state, j.bytes, j.url, j.percent, missing = j.state == DownloadStates.DONE && e.fileOf(j) == null)
        }
    }

    fun pause(c: Context, id: String) = engine(c).pause(id)
    fun resume(c: Context, id: String) = engine(c).resume(id)
    fun retry(c: Context, id: String) = engine(c).resume(id)

    /** True when at least one download exists. The sidebar asks while it is drawn, so the list is read after the frame. */
    fun hasAny(c: Context): Boolean {
        if (engine == null && starting.compareAndSet(false, true)) {
            val app = c.applicationContext
            Handler(Looper.getMainLooper()).post { runCatching { engine(app) }; starting.set(false) }
        }
        return progress.isNotEmpty()
    }

    fun removeId(c: Context, id: String) {
        Diag.note("Download ${id.take(40)}: removed by the user")
        prefs(c).edit().remove("used_$id").apply()
        engine(c).remove(id)
        progress.remove(id)
        failedWhy.remove(id)
        version++
    }

    fun remove(c: Context, item: Item) = removeId(c, DownloadLogic.keyFor(item))

    fun autoDeleteDays(c: Context): Int = runCatching { prefs(c).getInt("auto_days", 0) }.getOrDefault(0)

    fun setAutoDeleteDays(c: Context, days: Int) {
        runCatching { prefs(c).edit().putInt("auto_days", days).apply() }
        bg.launch { cleanup(c.applicationContext) }
    }

    /** Removes finished downloads that were not used for the chosen number of days ([DownloadAutoDeleteLogic]). */
    private suspend fun cleanup(c: Context) {
        if (autoDeleteDays(c) !in DownloadAutoDeleteLogic.CHOICES) return
        while (AppNav.playing) delay(10_000)
        val days = autoDeleteDays(c)
        val e = engine(c)
        val p = prefs(c)
        val list = e.jobs().map { j ->
            DownloadAutoDeleteLogic.Candidate(j.id, j.url, j.state == DownloadStates.DONE, e.fileOf(j) != null,
                runCatching { p.getLong("used_" + j.id, 0L) }.getOrDefault(0L), j.updated)
        }
        val now = System.currentTimeMillis()
        val plan = DownloadAutoDeleteLogic.plan(days, now, list)
        if (plan.stamp.isNotEmpty()) p.edit().apply { plan.stamp.forEach { putLong("used_$it", now) } }.apply()
        Diag.note("Automatic deletion check: $days days, ${plan.delete.size} due")
        plan.delete.forEach { id -> onUi { removeId(c, id) } }
    }
}
