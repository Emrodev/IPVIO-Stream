package com.ipvio.stream.proof

import com.sun.net.httpserver.HttpServer
import java.io.File
import java.net.InetAddress
import java.net.InetSocketAddress
import java.util.concurrent.Executors

/** A clip that comes with the program. [subtitles]: the clip has a subtitle track that should show at once. */
data class Sample(val label: String, val path: String, val subtitles: Boolean = false, val interlaced: Boolean = false)

object Samples {
    private val all = listOf(
        Sample("MPEG-TS H.264", "ts-h264.ts"),
        Sample("HLS", "hls/index.m3u8"),
        Sample("DASH", "dash/index.mpd"),
        Sample("1080i", "interlaced-1080i.ts", interlaced = true),
        Sample("DVB subtitles", "dvb-subtitles.ts", subtitles = true),
        Sample("Teletext", "teletext.ts", subtitles = true),
        Sample("4K HEVC", "hevc-4k.ts"),
    )

    /** The program's own files: the folder that the packaging fills, or `build/program-files/common` in a Gradle run. */
    val programFiles: File = File(System.getProperty("compose.application.resources.dir") ?: "build/program-files/common")

    private val folder = File(programFiles, "samples")

    val available: List<Sample> by lazy { all.filter { File(folder, it.path).isFile } }

    /** Serves the clips on this PC only (loopback), so they play over HTTP like a channel. */
    private val server: HttpServer by lazy {
        HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0).apply {
            executor = Executors.newCachedThreadPool { Thread(it, "sample-server").apply { isDaemon = true } }
            createContext("/") { exchange ->
                try {
                    val file = File(folder, exchange.requestURI.path.removePrefix("/")).canonicalFile
                    if (!file.toPath().startsWith(folder.canonicalFile.toPath()) || !file.isFile) {
                        exchange.sendResponseHeaders(404, -1)
                        return@createContext
                    }
                    val length = file.length()
                    val from = exchange.requestHeaders.getFirst("Range")
                        ?.let { Regex("bytes=(\\d+)-").find(it)?.groupValues?.get(1)?.toLongOrNull() }
                        ?.takeIf { it < length }
                    exchange.responseHeaders.add("Accept-Ranges", "bytes")
                    if (from != null) exchange.responseHeaders.add("Content-Range", "bytes $from-${length - 1}/$length")
                    exchange.sendResponseHeaders(if (from != null) 206 else 200, length - (from ?: 0))
                    file.inputStream().use { input ->
                        input.skipNBytes(from ?: 0)
                        // The player closes the connection when it has enough
                        runCatching { input.copyTo(exchange.responseBody) }
                    }
                } finally {
                    exchange.close()
                }
            }
            start()
        }
    }

    fun address(sample: Sample): String = "http://127.0.0.1:${server.address.port}/${sample.path}"
}

/** Addresses of a playlist file: every line that is not empty and not a comment. */
fun readChannelList(file: File): List<String> =
    file.useLines { lines -> lines.map(String::trim).filter { it.isNotEmpty() && !it.startsWith("#") }.toList() }
