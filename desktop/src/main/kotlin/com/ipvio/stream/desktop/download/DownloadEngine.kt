package com.ipvio.stream.desktop.download

import com.ipvio.stream.DownloadFailureLogic
import com.ipvio.stream.HlsLogic
import java.io.File
import java.io.IOException
import java.io.RandomAccessFile
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.concurrent.TimeUnit
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject

/** States with the numbers of Media3, which the download list of the app compares with. */
object DownloadStates {
    const val QUEUED = 0
    const val PAUSED = 1
    const val DOWNLOADING = 2
    const val DONE = 3
    const val FAILED = 4
}

/** One stored or waiting download. */
data class Job(
    val id: String,
    val title: String,
    val url: String,
    val hls: Boolean,
    /** Name below the download folder: the video file, or the folder of an HLS stream. */
    val name: String,
    val state: Int = DownloadStates.QUEUED,
    val bytes: Long = 0,
    val total: Long = 0,
    val percent: Int = 0,
    /** ETag or date of the file on the server: a changed file is loaded from the start. */
    val validator: String = "",
    /** Why it failed: a German key of [DownloadFailureLogic] and the answer of the server. */
    val error: String = "",
    val httpCode: Int = 0,
    val updated: Long = 0,
    /** Deleted by the user while the player still held the file: removed at the next start. */
    val removed: Boolean = false,
)

/**
 * Downloads films and episodes into [dir], one at a time, and goes on where it stopped: after a pause, a lost connection or a
 * restart of the app. No Media3 and no Compose; [onChange] is called from any thread.
 */
class DownloadEngine(
    val dir: File,
    /** User-Agent for an address. */
    private val agent: (String) -> String,
    private val onChange: (Job) -> Unit = {},
    private val freeBytes: (File) -> Long = { it.usableSpace },
    private val retryWaitMs: Long = 3000,
    private val clock: () -> Long = System::currentTimeMillis,
    client: OkHttpClient? = null,
) : AutoCloseable {
    private val http = client ?: OkHttpClient.Builder().connectTimeout(15, TimeUnit.SECONDS).readTimeout(30, TimeUnit.SECONDS).build()
    private val index = File(dir, INDEX)
    private val lock = Object()
    private val all = LinkedHashMap<String, Job>()
    private var closed = false
    private var running: String? = null
    @Volatile private var stopRunning = false
    @Volatile private var call: Call? = null

    private val worker = Thread({ work() }, "downloads").apply { isDaemon = true }

    init {
        dir.mkdirs()
        load()
        worker.start()
    }

    // ---- The list

    fun jobs(): List<Job> = synchronized(lock) { all.values.filterNot { it.removed } }

    fun job(id: String): Job? = synchronized(lock) { all[id]?.takeUnless { it.removed } }

    /** The file to play of a finished download, null when it is not finished or its files are gone. */
    fun fileOf(job: Job): File? {
        if (job.state != DownloadStates.DONE) return null
        val f = if (job.hls) File(File(dir, job.name), PLAYLIST) else File(dir, job.name)
        return f.takeIf { it.isFile && it.length() > 0 }
    }

    fun add(id: String, title: String, url: String, hls: Boolean) {
        remove(id)
        val name = FileNames.of(title, id) + if (hls) "" else "." + FileNames.extension(url)
        val job = Job(id, title, url, hls, name, updated = clock())
        synchronized(lock) { all.remove(id); all[id] = job; save(); lock.notifyAll() }
        onChange(job)
    }

    fun pause(id: String) {
        synchronized(lock) {
            val j = all[id] ?: return
            if (j.state != DownloadStates.QUEUED && j.state != DownloadStates.DOWNLOADING) return
            if (running == id) stopNow()
        }
        change(id) { it.copy(state = DownloadStates.PAUSED) }
    }

    /** Continues a paused download, or tries a failed one again with what is already there. */
    fun resume(id: String) {
        change(id) { if (it.state == DownloadStates.PAUSED || it.state == DownloadStates.FAILED) it.copy(state = DownloadStates.QUEUED, error = "", httpCode = 0) else it }
        synchronized(lock) { lock.notifyAll() }
    }

    fun remove(id: String) {
        val job = synchronized(lock) {
            val j = all[id] ?: return
            if (running == id) stopNow()
            all[id] = j.copy(removed = true, state = DownloadStates.PAUSED)
            save()
            j
        }
        // The worker closes its file first; then the files can go (Windows does not delete an open file)
        val until = System.currentTimeMillis() + 3000
        synchronized(lock) { while (running == id && System.currentTimeMillis() < until) lock.wait(50) }
        if (delete(job)) synchronized(lock) { all.remove(id); save() }
        onChange(job.copy(removed = true))
    }

    override fun close() {
        synchronized(lock) { closed = true; stopNow(); lock.notifyAll() }
        worker.join(3000)
    }

    private fun stopNow() {
        stopRunning = true
        call?.cancel()
        lock.notifyAll()
    }

    private fun delete(job: Job): Boolean {
        val part = File(dir, job.name + PART)
        if (part.exists() && !part.delete()) return false
        val f = File(dir, job.name)
        return !f.exists() || f.deleteRecursively()
    }

    private fun change(id: String, f: (Job) -> Job) {
        val job = synchronized(lock) {
            val old = all[id] ?: return
            if (old.removed) return
            val new = f(old)
            if (new == old) return
            all[id] = new.copy(updated = clock())
            if (new.state != old.state || new.percent != old.percent || new.total != old.total) save()
            all.getValue(id)
        }
        onChange(job)
    }

    // ---- The index file

    private fun load() {
        val list = runCatching { JSONArray(index.readText()) }.getOrNull()
            ?: runCatching { JSONArray(File(dir, "$INDEX.new").readText()) }.getOrNull() ?: return
        for (i in 0 until list.length()) {
            val o = list.optJSONObject(i) ?: continue
            val name = o.optString("name")
            // A name from the file never leads out of the folder
            if (name.isEmpty() || name != File(name).name || name == "..") continue
            var job = Job(
                o.optString("id"), o.optString("title"), o.optString("url"), o.optBoolean("hls"), name, o.optInt("state"),
                o.optLong("bytes"), o.optLong("total"), o.optInt("percent"), o.optString("validator"), o.optString("error"),
                o.optInt("httpCode"), o.optLong("updated"), o.optBoolean("removed")
            )
            if (job.id.isEmpty() || job.url.isEmpty()) continue
            if (job.removed && delete(job)) continue
            // The app was closed in the middle: go on
            if (job.state == DownloadStates.DOWNLOADING) job = job.copy(state = DownloadStates.QUEUED)
            all[job.id] = job
        }
    }

    private fun save() {
        val list = JSONArray()
        for (j in all.values) list.put(
            JSONObject().put("id", j.id).put("title", j.title).put("url", j.url).put("hls", j.hls).put("name", j.name).put("state", j.state)
                .put("bytes", j.bytes).put("total", j.total).put("percent", j.percent).put("validator", j.validator).put("error", j.error)
                .put("httpCode", j.httpCode).put("updated", j.updated).put("removed", j.removed)
        )
        runCatching {
            val tmp = File(dir, "$INDEX.new")
            tmp.writeText(list.toString())
            replace(tmp, index)
        }
    }

    private fun replace(from: File, to: File) {
        try {
            Files.move(from.toPath(), to.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
        } catch (e: IOException) {
            Files.move(from.toPath(), to.toPath(), StandardCopyOption.REPLACE_EXISTING)
        }
    }

    // ---- The worker

    private class Refused(val code: Int) : IOException("HTTP $code")
    private class Full : IOException("No space left")
    private class Unsupported : IOException("unsupported playlist")
    private class Stopped : IOException("stopped")

    private fun work() {
        var failures = 0
        var last = ""
        while (true) {
            val job = synchronized(lock) {
                var next: Job? = null
                while (!closed && all.values.firstOrNull { it.state == DownloadStates.QUEUED && !it.removed }.also { next = it } == null) lock.wait()
                if (closed) return
                running = next!!.id
                stopRunning = false
                next!!
            }
            if (job.id != last) { failures = 0; last = job.id }
            change(job.id) { if (it.state == DownloadStates.QUEUED) it.copy(state = DownloadStates.DOWNLOADING) else it }
            val before = job.bytes
            try {
                if (job.hls) hls(job) else file(job)
                failures = 0
                change(job.id) { it.copy(state = DownloadStates.DONE, percent = 100, error = "") }
            } catch (e: Exception) {
                if (!stopRunning) {
                    // Progress since the last try: the connection works, so count from the start again
                    if ((synchronized(lock) { all[job.id]?.bytes } ?: 0L) > before) failures = 0
                    failures++
                    val code = (e as? Refused)?.code
                    // "Too many requests" and server errors pass; other refusals do not
                    val permanent = e is Full || e is Unsupported || code != null && code in 400..499 && code != 408 && code != 429
                    if (permanent || failures >= TRIES) {
                        val why = DownloadFailureLogic.reason(code, listOf(e.message.orEmpty()))
                        change(job.id) { if (it.state == DownloadStates.DOWNLOADING) it.copy(state = DownloadStates.FAILED, error = why, httpCode = code ?: 0) else it }
                        failures = 0
                    } else {
                        change(job.id) { if (it.state == DownloadStates.DOWNLOADING) it.copy(state = DownloadStates.QUEUED) else it }
                        synchronized(lock) { if (!closed && !stopRunning) lock.wait(retryWaitMs * failures) }
                    }
                }
            } finally {
                call = null
                synchronized(lock) { running = null; lock.notifyAll() }
            }
        }
    }

    private fun open(url: String, headers: Map<String, String> = emptyMap()): Response {
        val b = Request.Builder().url(url).header("User-Agent", agent(url)).header("Accept-Encoding", "identity")
        headers.forEach { (k, v) -> b.header(k, v) }
        val c = http.newCall(b.build())
        call = c
        if (stopRunning) throw Stopped()
        return c.execute()
    }

    /** One video file: into `name.part`, continued with a range request, renamed when complete. */
    private fun file(job: Job) {
        val part = File(dir, job.name + PART)
        var have = if (part.isFile) part.length() else 0L
        val headers = HashMap<String, String>()
        if (have > 0) {
            headers["Range"] = "bytes=$have-"
            if (job.validator.isNotEmpty()) headers["If-Range"] = job.validator
        }
        open(job.url, headers).use { r ->
            if (r.code == 416 && have > 0) {
                if (r.header("Content-Range")?.substringAfter('/')?.toLongOrNull() == have) { finish(part, File(dir, job.name), job, have); return }
                part.delete()
                throw IOException("the file on the server changed")
            }
            if (!r.isSuccessful) throw Refused(r.code)
            val append = r.code == 206 && have > 0 && r.header("Content-Range")?.substringAfter("bytes ")?.substringBefore('-')?.toLongOrNull() == have
            if (r.code == 206 && !append) { part.delete(); throw IOException("unexpected part of the file") }
            if (!append) have = 0
            val body = r.body ?: throw IOException("empty answer")
            val type = r.header("Content-Type").orEmpty()
            // A login or error page with status 200 is not a film
            if (type.startsWith("text/html")) throw Unsupported()
            val length = body.contentLength()
            val total = if (length >= 0) have + length else 0L
            val validator = r.header("ETag")?.takeUnless { it.startsWith("W/") } ?: r.header("Last-Modified").orEmpty()
            if (length > 0 && freeBytes(dir) < length + RESERVE) throw Full()
            change(job.id) { it.copy(total = total, bytes = have, percent = percentOf(have, total), validator = validator) }
            RandomAccessFile(part, "rw").use { out ->
                out.setLength(have)
                out.seek(have)
                val buf = ByteArray(128 * 1024)
                val input = body.byteStream()
                var shown = clock()
                var checked = have
                while (true) {
                    if (stopRunning) throw Stopped()
                    val n = input.read(buf)
                    if (n < 0) break
                    out.write(buf, 0, n)
                    have += n
                    if (have - checked > CHECK_EVERY) { checked = have; if (freeBytes(dir) < RESERVE) throw Full() }
                    if (clock() - shown >= 500) {
                        shown = clock()
                        change(job.id) { it.copy(bytes = have, percent = percentOf(have, total)) }
                    }
                }
            }
            change(job.id) { it.copy(bytes = have, percent = percentOf(have, total)) }
            if (total > 0 && have < total) throw IOException("connection closed early")
            finish(part, File(dir, job.name), job, have)
        }
    }

    private fun finish(part: File, to: File, job: Job, size: Long) {
        replace(part, to)
        change(job.id) { it.copy(bytes = size, total = size) }
    }

    private fun text(url: String): Pair<String, String> = open(url).use { r ->
        if (!r.isSuccessful) throw Refused(r.code)
        val body = r.body ?: throw IOException("empty answer")
        val source = body.source()
        if (source.request(MAX_PLAYLIST + 1)) throw Unsupported()
        source.readUtf8() to r.request.url.toString()
    }

    /** An HLS stream: every segment and key into one folder, with a playlist that names these files. */
    private fun hls(job: Job) {
        var (list, at) = text(job.url)
        if (HlsCopy.isMaster(list)) {
            val best = HlsLogic.variants(list, at).maxByOrNull { it.bandwidth } ?: throw Unsupported()
            text(best.uri).let { list = it.first; at = it.second }
        }
        val plan = HlsCopy.plan(list) { HlsLogic.resolve(at, it) } ?: throw Unsupported()
        val folder = File(dir, job.name).apply { mkdirs() }
        var bytes = 0L
        plan.parts.forEachIndexed { i, p ->
            if (stopRunning) throw Stopped()
            val target = File(folder, p.file)
            if (!target.isFile) {
                if (freeBytes(dir) < RESERVE) throw Full()
                val tmp = File(folder, p.file + PART)
                open(p.url).use { r ->
                    if (!r.isSuccessful) throw Refused(r.code)
                    val body = r.body ?: throw IOException("empty answer")
                    val length = body.contentLength()
                    tmp.outputStream().use { out -> body.byteStream().copyTo(out) }
                    if (length >= 0 && tmp.length() < length) throw IOException("connection closed early")
                }
                replace(tmp, target)
            }
            bytes += target.length()
            change(job.id) { it.copy(bytes = bytes, percent = ((i + 1) * 100 / plan.parts.size).coerceAtMost(99)) }
        }
        File(folder, PLAYLIST).writeText(plan.playlist)
    }

    private fun percentOf(have: Long, total: Long): Int = if (total > 0) (have * 100 / total).toInt().coerceIn(0, 99) else 0

    companion object {
        const val INDEX = "downloads.json"
        const val PLAYLIST = "index.m3u8"
        const val PART = ".part"
        private const val TRIES = 8
        /** Space that stays free on the drive while a download runs. */
        const val RESERVE = 200L * 1024 * 1024
        private const val CHECK_EVERY = 32L * 1024 * 1024
        private const val MAX_PLAYLIST = 8L * 1024 * 1024
    }
}
