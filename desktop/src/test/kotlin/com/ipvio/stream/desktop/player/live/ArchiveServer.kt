package com.ipvio.stream.desktop.player.live

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import org.junit.Assume.assumeTrue
import java.io.File
import java.net.InetSocketAddress
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/** MPEG-TS that ffmpeg generates once per run of the tests; skips the test where ffmpeg is missing. */
internal fun testTs(seconds: Int): ByteArray {
    val folder = File(System.getProperty("java.io.tmpdir"), "ipvio-real-live").apply { mkdirs() }
    val file = File(folder, "clock-$seconds.ts")
    if (!file.exists()) {
        val part = File(folder, "part-" + file.name)
        val command = listOf(
            "ffmpeg", "-hide_banner", "-loglevel", "error", "-y",
            "-f", "lavfi", "-i", "testsrc=size=320x180:rate=25:duration=$seconds",
            "-f", "lavfi", "-i", "sine=frequency=440:duration=$seconds",
            "-c:v", "libx264", "-preset", "ultrafast", "-g", "25", "-b:v", "400k", "-pix_fmt", "yuv420p",
            "-c:a", "aac", "-b:a", "64k", "-f", "mpegts", part.path,
        )
        val done = runCatching { ProcessBuilder(command).inheritIO().start().waitFor(120, TimeUnit.SECONDS) }
        assumeTrue("ffmpeg is missing", done.getOrDefault(false) && part.length() > 0)
        part.renameTo(file)
    }
    return file.readBytes()
}

/**
 * The archive of a provider on this machine, the two ways panels serve a show: `/file/` as a file with its length and
 * ranges, `/stream/` without either, so the player cannot ask for a later part.
 */
internal class ArchiveServer(private val show: ByteArray) {
    private val pool = Executors.newCachedThreadPool { Thread(it).apply { isDaemon = true } }
    private val http = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
        executor = pool
        createContext("/file/") { file(it) }
        createContext("/stream/") { stream(it) }
        createContext("/slow/") { slow(it) }
        createContext("/missing/") {
            runCatching { it.sendResponseHeaders(404, -1) }
            it.close()
        }
        start()
    }
    val address = "http://127.0.0.1:${http.address.port}"

    private fun file(x: HttpExchange) {
        val from = x.requestHeaders.getFirst("Range")?.removePrefix("bytes=")?.substringBefore('-')?.toIntOrNull() ?: 0
        runCatching {
            x.responseHeaders.add("Content-Type", "video/mp2t")
            x.responseHeaders.add("Accept-Ranges", "bytes")
            if (from > 0) x.responseHeaders.add("Content-Range", "bytes $from-${show.size - 1}/${show.size}")
            x.sendResponseHeaders(if (from > 0) 206 else 200, (show.size - from).toLong())
            x.responseBody.write(show, from, show.size - from)
        }
        runCatching { x.close() }
    }

    private fun stream(x: HttpExchange) {
        runCatching {
            x.responseHeaders.add("Content-Type", "video/mp2t")
            x.sendResponseHeaders(200, 0)
            x.responseBody.write(show)
        }
        runCatching { x.close() }
    }

    /** As [stream], at six times the speed of the picture: a panel that paces what it sends. */
    private fun slow(x: HttpExchange) {
        runCatching {
            x.responseHeaders.add("Content-Type", "video/mp2t")
            x.sendResponseHeaders(200, 0)
            val step = show.size / 200
            var sent = 0
            while (sent < show.size) {
                val n = minOf(step, show.size - sent)
                x.responseBody.write(show, sent, n)
                x.responseBody.flush()
                sent += n
                Thread.sleep(100)
            }
        }
        runCatching { x.close() }
    }

    fun stop() {
        http.stop(0)
        pool.shutdownNow()
    }
}
