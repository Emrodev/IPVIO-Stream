package com.ipvio.stream

import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InterruptedIOException
import java.io.OutputStream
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
    val id: Int, val url: String, private val dir: File, maxBytes: Long, private val ua: String,
    /** T-527a: chosen rewind time in minutes, 0 = by size. */
    val rewindMin: Int = 0,
    /** T-527a: bytes the buffer may hold, asked at every new piece with the bytes held. null = always [maxBytes]. */
    private val room: ((Long) -> Long)? = null,
    /** The shown playlists, for the repeat after a 403 (T-508). */
    private val sources: () -> List<PlayerUaLogic.Source> = { emptyList() }
) {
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
    /** T-527a: true while the free space, not the chosen rewind time, cuts the buffer. */
    @Volatile var spaceLimited = false
        private set
    private var limit = maxBytes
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

    @Volatile private var call: okhttp3.Call? = null

    private var out: OutputStream? = null
    /** Opens a piece for appending; tests replace it to imitate a full disk. */
    internal var openStream: (File) -> OutputStream = { FileOutputStream(it, true) }
    private var outIdx = -1L
    private var lastSample = -1000L

    /**
     * Append received data to the buffer (piece by piece), note the time, delete old pieces.
     * false = the storage does not take any more data ([failure] is set).
     */
    internal fun append(buf: ByteArray, n: Int): Boolean {
        var done = 0
        while (done < n) {
            val pos = written
            val idx = TapLogic.chunkOf(pos)
            if (idx != outIdx) {
                closeOut()
                outIdx = idx
                // T-527a: the free space is read again for every piece (on the buffer's thread)
                room?.let { limit = maxOf(it(written - start), 3 * TapLogic.CHUNK) }
            }
            val off = TapLogic.offsetIn(pos)
            val k = minOf((TapLogic.CHUNK - off).toInt(), n - done)
            val ok = TapLogic.writeRetrying(
                write = { (out ?: openPiece(idx)).write(buf, done, k) },
                cut = { closeOut(); cutPiece(idx, off) },
                free = { dropOldest(idx) }
            )
            if (!ok) { failure = "Storage full or not writable"; return false }
            done += k
            synchronized(lock) { written = pos + k; lock.notifyAll() }
        }
        val now = nowMs()
        if (now - lastSample >= 500) { lastSample = now; index.add(now, written) }
        trim()
        return true
    }

    private fun openPiece(idx: Long): OutputStream {
        if (!closed) dir.mkdirs()
        return openStream(chunkFile(idx)).also { out = it }
    }

    private fun closeOut() {
        runCatching { out?.close() }
        out = null
    }

    /** Back to [length] bytes, so a repeated write does not store anything twice. */
    private fun cutPiece(idx: Long, length: Long) {
        val f = chunkFile(idx)
        if (f.length() != length) RandomAccessFile(f, "rw").use { it.setLength(length) }
    }

    /** Disk full: the oldest piece goes. false = only the piece being written ([writing]) is left. */
    private fun dropOldest(writing: Long): Boolean {
        val i = TapLogic.chunkOf(start)
        if (closed || i >= writing) return false
        dropTo((i + 1) * TapLogic.CHUNK)
        limit = minOf(limit, written - start)   // no room to grow until the space is read again
        if (rewindMin > 0) spaceLimited = true
        return true
    }

    private val reqUrl: String
    private val reqHeaders: Map<String, String>
    init { StreamHeaderLogic.split(url).let { reqUrl = it.first; reqHeaders = it.second } }

    private fun run() {
        var backoff = 1000L
        val host = PlayerUaLogic.hostOf(reqUrl)
        var trial: String? = null   // T-508: Android's identifier while the one repeat after a 403 runs
        val buf = ByteArray(64 * 1024)
        try {
            while (!closed) {
                // Taken before the request: when the connection breaks during the repeat, the normal waiting time applies
                val tried = trial
                trial = null
                try {
                    // T-379a: the address without the playlist's header suffix; those headers win over the app's User-Agent
                    val rb = Request.Builder().url(reqUrl).header("User-Agent", tried ?: BrowserUa.get(host) ?: ua)
                    for ((hn, hv) in reqHeaders) runCatching { rb.header(hn, hv) }   // OkHttp refuses non-ASCII values: skipped
                    val c = client.newCall(rb.build())
                    call = c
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
                            if (isPermanentHttp(r.code)) { failure = PlaylistLogic.httpError(r.code); return }
                            throw IOException("HTTP " + r.code)
                        }
                        val ins = r.body?.byteStream() ?: throw IOException("leer")
                        backoff = 1000L
                        while (!closed) {
                            val n = ins.read(buf)
                            if (n < 0) break   // server ended the stream: reconnect
                            if (n > 0 && !append(buf, n)) return
                        }
                    }
                } catch (e: IOException) {
                    if (closed) break
                }
                if (closed || failure != null) break
                if (trial != null) continue
                reconnects++
                synchronized(lock) { lock.notifyAll() }
                try { Thread.sleep(backoff) } catch (e: InterruptedException) { break }
                backoff = minOf(backoff * 2, 8000L)
            }
        } finally {
            closeOut()
            call = null
            synchronized(lock) { lock.notifyAll() }
        }
    }

    /** Delete older pieces as soon as there are too many bytes or (T-527a) they are older than the rewind time. */
    private fun trim() {
        val sizeKeep = TapLogic.keepFrom(written, limit)
        val timeKeep = TapLogic.keepFromTime(index, nowMs(), rewindMin)
        spaceLimited = TapLogic.spaceLimited(spaceLimited, rewindMin, sizeKeep, timeKeep, start, written - start, limit)
        val keep = maxOf(sizeKeep, timeKeep)
        if (keep > start) dropTo(keep)
    }

    private fun dropTo(keep: Long) {
        var i = TapLogic.chunkOf(start)
        while (i < TapLogic.chunkOf(keep)) { chunkFile(i).delete(); i++ }
        start = keep
        index.trimBefore(keep)
    }

    /**
     * Reads from [at][0] (counted on). Waits until data is there. If the position lies before the buffer (deleted),
     * it continues from the oldest available position. -1 = buffer ended.
     */
    fun read(at: LongArray, buf: ByteArray, off: Int, len: Int, raf: Array<RandomAccessFile?>, rafIdx: LongArray): Int {
        if (at[0] < start) at[0] = start
        synchronized(lock) {
            while (at[0] >= written) {
                if (closed || (failure != null && thread?.isAlive != true)) return -1
                try { lock.wait(250) } catch (e: InterruptedException) { Thread.currentThread().interrupt(); throw InterruptedIOException() }
            }
        }
        if (at[0] < start) at[0] = start
        val pos = at[0]
        val idx = TapLogic.chunkOf(pos)
        if (rafIdx[0] != idx || raf[0] == null) {
            runCatching { raf[0]?.close() }
            raf[0] = try { RandomAccessFile(chunkFile(idx), "r") } catch (e: IOException) {
                return skipMissing(at, raf, rafIdx)
            }
            rafIdx[0] = idx
        }
        val inChunk = TapLogic.offsetIn(pos)
        val avail = minOf(written - pos, TapLogic.CHUNK - inChunk).toInt()
        val r = raf[0]!!
        r.seek(inChunk)
        val n = r.read(buf, off, minOf(len, avail))
        if (n <= 0) return skipMissing(at, raf, rafIdx)
        at[0] = pos + n
        return n
    }

    /**
     * T-527a: the data at [at] is not there (piece deleted by the trim or by the system): go on at the next piece
     * that exists, without one wait for new data. The position only moves forward, so callers never spin.
     */
    private fun skipMissing(at: LongArray, raf: Array<RandomAccessFile?>, rafIdx: LongArray): Int {
        runCatching { raf[0]?.close() }
        raf[0] = null; rafIdx[0] = -1
        if (closed) return -1
        val end = written
        at[0] = maxOf(start, TapLogic.nextPiece(at[0], end) { chunkFile(it).isFile } ?: end)
        return 0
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
    /** Part of the folder names of this run, so the clean-up never meets a buffer in use. */
    private val session = System.currentTimeMillis()

    /** T-527b: places for the buffer: the internal cache first, then USB sticks and SD cards. */
    fun places(c: android.content.Context): List<File> =
        // The first external entry is the internal storage again
        listOf(c.cacheDir) + runCatching { c.externalCacheDirs.drop(1).filterNotNull() }.getOrDefault(emptyList())

    /** Folder of the buffers in the chosen place; internal storage when that place cannot be used. */
    private fun root(c: android.content.Context): File {
        val stored = LiveSettings.bufferDir
        if (stored > 0) {
            val all = places(c)
            val i = TapLogic.pickDir(stored, all.size) { File(all[it], "livetap").run { mkdirs(); isDirectory && canWrite() } }
            if (i > 0) return File(all[i], "livetap")
        }
        return File(c.cacheDir, "livetap").also { it.mkdirs() }
    }

    /** Leftovers after a crash, in every place: once per app start, in the background (T-054). */
    @Synchronized fun clearLeftovers(c: android.content.Context) {
        if (leftoversCleared) return
        leftoversCleared = true
        val app = c.applicationContext
        Thread {
            for (place in places(app)) runCatching {
                File(place, "livetap").listFiles()?.filter { TapLogic.isLeftover(it.name, session) }?.forEach { it.deleteRecursively() }
            }
        }.apply { isDaemon = true }.start()
    }

    @Synchronized fun get(id: Int): LiveTap? = taps[id]?.takeIf { !it.closed }

    /** Take the existing buffer for this address or start a new one. null = too little memory. */
    @Synchronized fun open(c: android.content.Context, url: String): LiveTap? {
        taps.values.firstOrNull { it.url == url && !it.closed && it.failure == null }?.let { return it.acquire() }
        taps.entries.removeAll { it.value.closed }
        // Closed buffers delete their own folder in the background
        clearLeftovers(c)
        val root = root(c)
        val minutes = LiveSettings.rewindMin
        val mb = LiveSettings.bufferMb
        val budget = TapLogic.room(minutes, mb, 0L, root.usableSpace)
        if (budget <= 0) return null
        // T-235: the channel's playlist identifier (PlayerUaLogic), as the player sends it; UA was used for every channel
        val ua = PlayerUaLogic.forStream(url, PlayerUaHttp.sources(c), BuildConfig.VERSION_NAME)
        val app = c.applicationContext
        val dir = File(root, "t$session-$next")
        val room = { held: Long -> TapLogic.room(minutes, mb, held, root.usableSpace) }
        val t = LiveTap(next++, url, dir, budget, ua, minutes, room) { PlayerUaHttp.sources(app) }
        taps[t.id] = t
        t.acquire()
        t.begin()
        return t
    }

    @Synchronized fun all(): List<LiveTap> = taps.values.filter { !it.closed }
}
