package com.ipvio.stream.desktop.download

import com.ipvio.stream.DownloadFailureLogic
import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import java.io.File
import java.net.InetSocketAddress
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.Executors
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test

/** The downloads against a made-up server on this computer. */
class DownloadEngineTest {
    private val film = ByteArray(3_000_000) { (it * 31 % 251).toByte() }
    private val ranges = CopyOnWriteArrayList<String>()
    private val agents = CopyOnWriteArrayList<String>()
    private val pool = Executors.newCachedThreadPool()
    private lateinit var server: HttpServer
    private lateinit var dir: File
    private var engine: DownloadEngine? = null

    /** Breaks the connection once after this many bytes. */
    @Volatile private var breakAt = 0
    @Volatile private var rangesKnown = true
    @Volatile private var slow = false
    private var hlsDir: File? = null

    @Before fun start() {
        dir = File.createTempFile("downloads", "").apply { delete(); mkdirs() }
        server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.executor = pool
        server.createContext("/film.mkv") { serve(it) }
        server.createContext("/refused.mp4") { it.sendResponseHeaders(403, -1); it.close() }
        server.createContext("/page.mp4") { x ->
            x.responseHeaders.add("Content-Type", "text/html")
            val b = "<html>login</html>".toByteArray()
            x.sendResponseHeaders(200, b.size.toLong()); x.responseBody.write(b); x.close()
        }
        server.createContext("/hls/") { x ->
            val f = hlsDir?.let { File(it, x.requestURI.path.removePrefix("/hls/")) }
            if (f == null || !f.isFile) x.sendResponseHeaders(404, -1)
            else { x.sendResponseHeaders(200, f.length()); f.inputStream().use { it.copyTo(x.responseBody) } }
            x.close()
        }
        server.start()
    }

    @After fun stop() {
        engine?.close()
        server.stop(0)
        pool.shutdownNow()
        dir.deleteRecursively()
        hlsDir?.deleteRecursively()
    }

    private fun serve(x: HttpExchange) {
        agents.add(x.requestHeaders.getFirst("User-Agent").orEmpty())
        val range = x.requestHeaders.getFirst("Range")
        ranges.add(range.orEmpty())
        val from = if (rangesKnown) range?.removePrefix("bytes=")?.substringBefore('-')?.toInt() ?: 0 else 0
        x.responseHeaders.add("ETag", "\"one\"")
        x.responseHeaders.add("Content-Type", "video/x-matroska")
        if (from > 0) x.responseHeaders.add("Content-Range", "bytes $from-${film.size - 1}/${film.size}")
        x.sendResponseHeaders(if (from > 0) 206 else 200, (film.size - from).toLong())
        val out = x.responseBody
        var at = from
        runCatching {
            while (at < film.size) {
                if (breakAt in (from + 1)..at) { breakAt = 0; out.flush(); x.close(); return }
                val n = minOf(65_536, film.size - at)
                out.write(film, at, n)
                at += n
                if (slow) { out.flush(); Thread.sleep(40) }
            }
        }
        runCatching { x.close() }
    }

    private fun url(path: String) = "http://127.0.0.1:${server.address.port}$path"

    private fun engine(free: Long = Long.MAX_VALUE): DownloadEngine =
        DownloadEngine(dir, agent = { "IPVIO-test" }, freeBytes = { free }, retryWaitMs = 20).also { engine = it }

    private fun await(what: String, ok: () -> Boolean) {
        val until = System.currentTimeMillis() + 15_000
        while (!ok()) {
            if (System.currentTimeMillis() > until) throw AssertionError("not reached: $what, ${engine?.jobs()}")
            Thread.sleep(15)
        }
    }

    private fun DownloadEngine.awaitState(id: String, state: Int) = await("state $state") { job(id)?.state == state }

    @Test fun `a film is stored under a name Windows accepts`() {
        val e = engine()
        e.add("vod:1", "Film: The \"Best\"? <1/2>", url("/film.mkv"), false)
        e.awaitState("vod:1", DownloadStates.DONE)
        val f = e.fileOf(e.job("vod:1")!!)!!
        assertArrayEquals(film, f.readBytes())
        assertTrue(f.name, f.name.startsWith("Film The Best 1 2 [") && f.name.endsWith("].mkv"))
        assertEquals(film.size.toLong(), e.job("vod:1")!!.bytes)
        assertEquals("IPVIO-test", agents.first())
    }

    @Test fun `a lost connection goes on where it stopped`() {
        breakAt = 1_000_000
        val e = engine()
        e.add("vod:2", "Broken", url("/film.mkv"), false)
        e.awaitState("vod:2", DownloadStates.DONE)
        assertArrayEquals(film, e.fileOf(e.job("vod:2")!!)!!.readBytes())
        assertTrue(ranges.toString(), ranges.size >= 2 && ranges[1].startsWith("bytes=") && ranges[1] != "bytes=0-")
    }

    @Test fun `a server without ranges is loaded from the start again`() {
        breakAt = 1_000_000
        rangesKnown = false
        val e = engine()
        e.add("vod:3", "No ranges", url("/film.mkv"), false)
        e.awaitState("vod:3", DownloadStates.DONE)
        assertArrayEquals(film, e.fileOf(e.job("vod:3")!!)!!.readBytes())
    }

    @Test fun `pause keeps the part and resume finishes it, also after a restart of the app`() {
        slow = true
        val first = engine()
        first.add("vod:4", "Paused", url("/film.mkv"), false)
        await("some bytes") { File(dir, first.job("vod:4")!!.name + DownloadEngine.PART).length() > 200_000 }
        first.pause("vod:4")
        first.awaitState("vod:4", DownloadStates.PAUSED)
        assertNull(first.fileOf(first.job("vod:4")!!))
        first.close()

        slow = false
        val second = engine()
        assertEquals(DownloadStates.PAUSED, second.job("vod:4")!!.state)
        ranges.clear()
        second.resume("vod:4")
        second.awaitState("vod:4", DownloadStates.DONE)
        assertArrayEquals(film, second.fileOf(second.job("vod:4")!!)!!.readBytes())
        assertTrue(ranges.toString(), ranges[0].startsWith("bytes="))
    }

    @Test fun `closing the app in the middle goes on at the next start`() {
        slow = true
        val first = engine()
        first.add("vod:5", "Closed", url("/film.mkv"), false)
        await("some bytes") { File(dir, first.job("vod:5")!!.name + DownloadEngine.PART).length() > 200_000 }
        first.close()
        slow = false
        val second = engine()
        second.awaitState("vod:5", DownloadStates.DONE)
        assertArrayEquals(film, second.fileOf(second.job("vod:5")!!)!!.readBytes())
    }

    @Test fun `a refusal of the server is reported and not tried again`() {
        val e = engine()
        e.add("vod:6", "Refused", url("/refused.mp4"), false)
        e.awaitState("vod:6", DownloadStates.FAILED)
        assertEquals(DownloadFailureLogic.REFUSED, e.job("vod:6")!!.error)
        assertEquals(403, e.job("vod:6")!!.httpCode)
    }

    @Test fun `a web page is not stored as a film`() {
        val e = engine()
        e.add("vod:7", "Page", url("/page.mp4"), false)
        e.awaitState("vod:7", DownloadStates.FAILED)
        assertNull(e.fileOf(e.job("vod:7")!!))
    }

    @Test fun `a full drive stops the download`() {
        val e = engine(free = 100L)
        e.add("vod:8", "No room", url("/film.mkv"), false)
        e.awaitState("vod:8", DownloadStates.FAILED)
        assertEquals(DownloadFailureLogic.NO_SPACE, e.job("vod:8")!!.error)
    }

    @Test fun `removing takes the files with it`() {
        slow = true
        val e = engine()
        e.add("vod:9", "Removed", url("/film.mkv"), false)
        await("some bytes") { File(dir, e.job("vod:9")!!.name + DownloadEngine.PART).length() > 100_000 }
        e.remove("vod:9")
        assertNull(e.job("vod:9"))
        assertEquals(listOf(DownloadEngine.INDEX), dir.list()!!.toList())
    }

    /** A real encrypted HLS stream made by ffmpeg: the stored copy plays without the server. */
    @Test fun `an HLS stream plays from the stored files`() {
        assumeTrue(runCatching { ProcessBuilder("ffmpeg", "-version").start().waitFor() == 0 }.getOrDefault(false))
        val src = File.createTempFile("hls", "").apply { delete(); mkdirs() }
        hlsDir = src
        File(src, "enc.key").writeBytes(ByteArray(16) { it.toByte() })
        File(src, "keyinfo").writeText("enc.key\n" + File(src, "enc.key").absolutePath + "\n")
        run(
            "ffmpeg", "-v", "error", "-f", "lavfi", "-i", "testsrc=size=160x90:rate=25:duration=6", "-c:v", "mpeg2video", "-g", "25",
            "-f", "hls", "-hls_time", "2", "-hls_playlist_type", "vod", "-hls_key_info_file", File(src, "keyinfo").absolutePath,
            File(src, "media.m3u8").absolutePath
        )
        File(src, "master.m3u8").writeText("#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=800000,RESOLUTION=160x90\nmedia.m3u8\n")
        val e = engine()
        e.add("vod:10", "Stream", url("/hls/master.m3u8"), true)
        e.awaitState("vod:10", DownloadStates.DONE)
        server.stop(0)
        val playlist = e.fileOf(e.job("vod:10")!!)
        assertNotNull(playlist)
        assertFalse(playlist!!.readText().contains("http"))
        val frames = run("ffprobe", "-v", "error", "-count_frames", "-select_streams", "v", "-show_entries", "stream=nb_read_frames", "-of", "csv=p=0", playlist.absolutePath)
        assertEquals("150", frames.trim().lines().first().trim(','))
    }

    private fun run(vararg cmd: String): String {
        val p = ProcessBuilder(*cmd).redirectErrorStream(true).start()
        val out = p.inputStream.bufferedReader().readText()
        assertEquals(out, 0, p.waitFor())
        return out
    }
}
