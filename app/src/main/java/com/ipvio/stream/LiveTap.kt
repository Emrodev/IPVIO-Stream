package com.ipvio.stream

import kotlinx.coroutines.runBlocking
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InterruptedIOException
import java.io.RandomAccessFile
import java.util.concurrent.TimeUnit

/**
 * Live buffer for ONE channel (see [TapLogic]): one connection to the provider, the data lands in pieces on
 * the storage. Player and recording read from it. If the connection drops, it reconnects and keeps writing.
 *
 * Lifetime via counters: [acquire]/[release]. When nobody is attached any more (player closed, no recording), it is closed
 * and the folder deleted.
 */
class LiveTap(
    val id: Int, url: String, private val dir: File, private val maxBytes: Long, ua: String,
    /** T-546: the portal channel ("stalker://…") the address was made for, null without a portal. */
    val item: String? = null,
    /** T-546: a new address of [item] from the portal, null = it gave none. Blocks. */
    private val fresh: (String) -> String? = { null },
    /** T-546: a recording reads from this buffer. */
    private val recording: (LiveTap) -> Boolean = { false },
    /** The shown playlists, for the repeat after a 403 (T-508) and the portal's cookie. */
    private val sources: () -> List<PlayerUaLogic.Source> = { emptyList() }
) {
    private class Target(val url: String, val ua: String)
    @Volatile private var target = Target(url, ua)
    /** Address of the next connection; a portal channel can get a newer one ([renew]). */
    val url: String get() = target.url

    private val lock = Object()
    @Volatile var written = 0L
        private set
    /** First byte position still present (older pieces are deleted). */
    @Volatile var start = 0L
        private set
    @Volatile var closed = false
        private set
    /** Final error (e.g. login rejected); then the buffer stops writing. */
    @Volatile var failure: String? = null
        private set
    /** Number of reconnects (for the hint in the player). */
    @Volatile var reconnects = 0
        private set
    val index = TapLogic.TimeIndex()
    /** Start of the buffer: clock time (for show times from the TV guide) and monotonic time (for the distance). */
    val startedWall = System.currentTimeMillis()
    private val startedMono = System.nanoTime()
    private var refs = 0
    private var thread: Thread? = null

    private val client: OkHttpClient = Net.base.newBuilder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .addInterceptor(TlsFallback.interceptor())
        // T-546 (S4-09): the cookie of the portal login, as the player sends it (B-267). Asked per hop: another host gets none.
        .addNetworkInterceptor { chain ->
            val r = chain.request()
            val cookie = if (r.header("Cookie") != null) null else StalkerStreamLogic.cookieFor(r.url.toString(), sources().map { it.url }, item)
            chain.proceed(if (cookie == null) r else r.newBuilder().header("Cookie", cookie).build())
        }
        .build()

    /** Milliseconds since the start of the buffer. */
    fun nowMs(): Long = (System.nanoTime() - startedMono) / 1_000_000

    /** Time (ms since start) of the oldest data still present. */
    fun oldestMs(): Long = index.msAt(start)

    fun acquire(): LiveTap { synchronized(lock) { refs++ }; return this }

    /** true if nobody uses the buffer afterwards (it is then closed). */
    fun release(): Boolean {
        val last = synchronized(lock) { refs = (refs - 1).coerceAtLeast(0); refs == 0 }
        if (last) close()
        return last
    }

    fun users(): Int = synchronized(lock) { refs }

    private fun chunkFile(idx: Long) = File(dir, "c$idx.ts")

    fun begin() {
        dir.mkdirs()
        val t = Thread({ run() }, "LiveTap-$id")
        t.isDaemon = true
        thread = t
        t.start()
    }

    /** Rebuild the connection immediately (player thinks it hangs). */
    fun kick() { runCatching { call?.cancel() } }

    /**
     * T-546 (S4-10): a newer address of the same portal channel. The buffer keeps its one connection: it takes the address for the next
     * one, and only when no data comes right now it connects again at once.
     */
    fun renew(url: String) {
        if (url == target.url || !TapLogic.tappable(url)) return
        target = targetOf(url)
        if (receiving && nowMs() - lastData < LiveTapLogic.STUCK_MS) return
        kick()
        synchronized(lock) { hurry = true; lock.notifyAll() }
    }

    private fun targetOf(url: String) = Target(url, PlayerUaLogic.forStream(url, sources(), BuildConfig.VERSION_NAME))

    /** Waits [ms]. true = [renew] brought a new address: no more waiting. */
    private fun pause(ms: Long): Boolean = synchronized(lock) {
        val until = nowMs() + ms
        while (!closed && !hurry) {
            val left = until - nowMs()
            if (left <= 0) break
            lock.wait(left)
        }
        hurry.also { hurry = false }
    }

    private var hurry = false
    @Volatile private var receiving = false
    @Volatile private var lastData = 0L

    @Volatile private var call: okhttp3.Call? = null

    private var out: FileOutputStream? = null
    private var outIdx = -1L
    private var lastSample = -1000L
    private var limit = maxBytes

    /** Append received data to the buffer (piece by piece), note the time, delete old pieces. */
    internal fun append(buf: ByteArray, n: Int) {
        var done = 0
        while (done < n) {
            val pos = written
            val idx = TapLogic.chunkOf(pos)
            if (idx != outIdx) {
                trim()   // what the last limit no longer allows goes first, or the buffer grew by one piece each time
                limit = TapLogic.limit(maxBytes, pos - start, dir.usableSpace)   // T-575 (S7-04)
                runCatching { out?.close() }
                out = FileOutputStream(chunkFile(idx), true)
                outIdx = idx
            }
            val room = (TapLogic.CHUNK - TapLogic.offsetIn(pos)).toInt()
            val k = minOf(room, n - done)
            out!!.write(buf, done, k)
            done += k
            synchronized(lock) { written = pos + k; lock.notifyAll() }
        }
        val now = nowMs()
        lastData = now
        if (now - lastSample >= 500) { lastSample = now; index.add(now, written) }
        trim()
    }

    private fun run() {
        var failures = 0   // T-546: rounds in a row without a good connection
        var refusals = 0   // T-546: answers 401 or 403 in a row
        var noted = 0      // the last status in the log
        var trial: String? = null   // T-508: Android's identifier while the one repeat after a 403 runs
        val buf = ByteArray(64 * 1024)
        try {
            while (!closed) {
                // Taken before the request: when the connection breaks during the repeat, the normal waiting time applies
                val tried = trial
                trial = null
                val now = target
                // T-379a: the address without the playlist's header suffix; those headers win over the app's User-Agent
                val (reqUrl, reqHeaders) = StreamHeaderLogic.split(now.url)
                val host = PlayerUaLogic.hostOf(reqUrl)
                // OkHttp throws on an address it cannot read (T-546)
                val address = reqUrl.toHttpUrlOrNull() ?: run { failure = "Invalid address"; return }
                var refused = -1L   // T-546: pause after a refusal that may pass
                try {
                    val rb = Request.Builder().url(address).header("User-Agent", tried ?: BrowserUa.get(host) ?: now.ua)
                    for ((hn, hv) in reqHeaders) runCatching { rb.header(hn, hv) }   // OkHttp refuses non-ASCII values: skipped
                    val c = client.newCall(rb.build())
                    call = c
                    if (closed) return   // closed a moment ago: [close] did not see this call
                    c.execute().use { r ->
                        if (tried != null && host != null) {
                            if (r.isSuccessful) DeviceUaLogic.worked(host, tried)
                            else if (r.code == 403) DeviceUaLogic.refused(host, System.currentTimeMillis())
                        }
                        if (!r.isSuccessful) {
                            // T-508 (#478): refused with the playlist's identifier: ask once more with Android's own, at once
                            val own = reqHeaders.keys.any { it.equals("User-Agent", true) }
                            if (DeviceUaLogic.shouldTry(r.code, host, host, own, sources(), System.currentTimeMillis())) {
                                trial = DeviceUaLogic.value(System.getProperty("http.agent"))
                                if (trial != null) return@use
                            }
                            if (r.code != noted) { noted = r.code; Diag.note("Live buffer: the server answers HTTP " + r.code + " (" + StreamAccessLogic.hostTag(host) + ")") }
                            // T-546 (S6-09): many providers refuse while they still count the old connection of the login (B-396)
                            refused = LiveTapLogic.refusedPauseMs(r.code, refusals, item != null || StreamAccessLogic.isProviderHost(reqUrl, sources()), recording(this))
                            if (refused < 0 && isPermanentHttp(r.code)) { failure = PlaylistLogic.httpError(r.code); return }
                            throw IOException("HTTP " + r.code)
                        }
                        val ins = r.body?.byteStream() ?: throw IOException("leer")
                        val since = nowMs(); val from = written
                        while (!closed) {
                            val n = ins.read(buf)
                            if (n < 0) break   // server ended the stream: reconnect
                            if (n > 0) {
                                try { append(buf, n) } catch (e: IOException) {
                                    // Not the network: the buffer cannot be written, connecting again would not help
                                    if (closed) return
                                    Diag.note("Live buffer stopped: " + e.javaClass.simpleName)
                                    failure = "Zu wenig freier Speicher für den Live-Puffer"
                                    return
                                }
                                receiving = true
                                refusals = 0
                                if (LiveTapLogic.good(nowMs() - since, written - from)) failures = 0   // T-546 (S6-14)
                            }
                        }
                    }
                } catch (e: IOException) {
                    if (closed) break
                } finally {
                    receiving = false
                }
                if (closed || failure != null) break
                if (trial != null) continue
                reconnects++
                failures++
                if (refused >= 0) refusals++
                synchronized(lock) { lock.notifyAll() }
                val renewed = try { pause(if (refused >= 0) refused else LiveTapLogic.pauseMs(failures)) } catch (e: InterruptedException) { break }
                if (renewed) refusals = 0
                // T-546: a portal address is valid only briefly; the buffer has no connection now, so this adds none
                else if (item != null && !closed && target === now && LiveTapLogic.asksPortal(refused >= 0, failures, recording(this))) {
                    val url = fresh(item)
                    if (url != null && TapLogic.tappable(url) && target === now) target = targetOf(url)
                }
            }
        } finally {
            runCatching { out?.close() }
            out = null
            call = null
            synchronized(lock) { lock.notifyAll() }
        }
    }

    /** Delete older pieces as soon as more than [maxBytes] are stored, or than the free space allows ([TapLogic.limit]). */
    private fun trim() {
        val keep = TapLogic.keepFrom(written, limit)
        if (keep <= start) return
        var i = TapLogic.chunkOf(start)
        while (i < TapLogic.chunkOf(keep)) { chunkFile(i).delete(); i++ }
        start = keep
        index.trimBefore(keep)
    }

    /**
     * Reads from [at][0] (counted on). Waits until data is there. If the position lies before the buffer (deleted),
     * it continues from the oldest available position. -1 = buffer ended.
     * T-575 (S7-01): with [waitMs] it returns 0 when no data came for that long, so that a recording can look at its end time.
     * The player gives none and waits as long as it takes.
     */
    fun read(at: LongArray, buf: ByteArray, off: Int, len: Int, raf: Array<RandomAccessFile?>, rafIdx: LongArray, waitMs: Long = Long.MAX_VALUE): Int {
        if (at[0] < start) at[0] = start
        synchronized(lock) {
            val until = if (waitMs == Long.MAX_VALUE) waitMs else nowMs() + waitMs
            while (at[0] >= written) {
                if (closed || (failure != null && thread?.isAlive != true)) return -1
                val left = until - nowMs()
                if (left <= 0) return 0
                try { lock.wait(minOf(250L, left)) } catch (e: InterruptedException) { Thread.currentThread().interrupt(); throw InterruptedIOException() }
            }
        }
        if (at[0] < start) at[0] = start
        val pos = at[0]
        val idx = TapLogic.chunkOf(pos)
        if (rafIdx[0] != idx || raf[0] == null) {
            runCatching { raf[0]?.close() }
            raf[0] = try { RandomAccessFile(chunkFile(idx), "r") } catch (e: IOException) {
                // Piece just deleted: jump to the oldest position. When that one is gone too (cache cleared by the system),
                // wait a moment instead of asking again at once, and let the player stop the read
                if (pos <= start) try { Thread.sleep(20) } catch (x: InterruptedException) { Thread.currentThread().interrupt(); throw InterruptedIOException() }
                at[0] = start; rafIdx[0] = -1; return 0.also { if (closed) return -1 }
            }
            rafIdx[0] = idx
        }
        val inChunk = TapLogic.offsetIn(pos)
        val avail = minOf(written - pos, TapLogic.CHUNK - inChunk).toInt()
        val r = raf[0]!!
        r.seek(inChunk)
        val n = r.read(buf, off, minOf(len, avail))
        if (n <= 0) return 0
        at[0] = pos + n
        return n
    }

    /** Estimated data rate (bytes per second) of the recent time, 0 = unknown. */
    fun rate(): Long {
        val t1 = index.lastMs(); val t0 = maxOf(index.firstMs(), t1 - 60_000)
        if (t1 - t0 < 2000) return 0
        return (index.byteAt(t1) - index.byteAt(t0)) * 1000 / (t1 - t0)
    }

    fun close() {
        if (closed) return
        closed = true
        runCatching { call?.cancel() }
        thread?.interrupt()
        synchronized(lock) { lock.notifyAll() }
        Thread {
            runCatching { thread?.join(3000) }
            runCatching { dir.deleteRecursively() }
        }.apply { isDaemon = true }.start()
    }
}

/** All running live buffers (one per channel; player and recording share it). */
object LiveTaps {
    private val taps = HashMap<Int, LiveTap>()
    private var next = 1
    private var leftoversCleared = false

    @Synchronized fun get(id: Int): LiveTap? = taps[id]?.takeIf { !it.closed }

    /**
     * T-546 (S4-10): whether [t] already holds the connection of [url]: the same address, or the same portal channel ([item]), whose
     * address is a new one each time. A buffer that failed or was closed is never taken again.
     */
    internal fun serves(t: LiveTap, url: String, item: String?): Boolean =
        !t.closed && t.failure == null && (t.url == url || (item != null && t.item == item))

    /** T-623: whether a running buffer serves [url] (see [serves]). */
    @Synchronized fun holds(url: String): Boolean = StalkerStreamLogic.itemOf(url).let { item -> taps.values.any { serves(it, url, item) } }

    /** Take the existing buffer for this address or start a new one. null = too little memory. */
    @Synchronized fun open(c: android.content.Context, url: String): LiveTap? {
        val item = StalkerStreamLogic.itemOf(url)
        taps.values.firstOrNull { serves(it, url, item) }?.let { it.renew(url); return it.acquire() }
        taps.entries.removeAll { it.value.closed }
        val root = File(c.cacheDir, "livetap")
        // Leftovers after a crash: only once per app start. Deleting on every open (when no buffer was left) blocked the UI
        // thread for large folders when zapping fast (T-054); closed buffers delete their own folder in the background.
        if (!leftoversCleared) { leftoversCleared = true; runCatching { root.deleteRecursively() } }
        root.mkdirs()
        val budget = TapLogic.budget(LiveSettings.bufferMb, root.usableSpace)
        if (budget <= 0) return null
        // T-235: the channel's playlist identifier (PlayerUaLogic), as the player sends it; UA was used for every channel
        val ua = PlayerUaLogic.forStream(url, PlayerUaHttp.sources(c), BuildConfig.VERSION_NAME)
        val app = c.applicationContext
        val t = LiveTap(next++, url, File(root, "t" + System.currentTimeMillis()), budget, ua, item,
            fresh = { runCatching { runBlocking { StalkerApi.resolve(app, it) } }.getOrNull() }, recording = { LiveTimeshift.recording(it) }) { PlayerUaHttp.sources(app) }
        taps[t.id] = t
        t.acquire()
        t.begin()
        return t
    }

    @Synchronized fun all(): List<LiveTap> = taps.values.filter { !it.closed }
}
