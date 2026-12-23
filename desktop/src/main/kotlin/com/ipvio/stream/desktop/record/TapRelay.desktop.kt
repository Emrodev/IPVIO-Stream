package com.ipvio.stream

import java.io.InputStream
import java.io.OutputStream
import java.io.RandomAccessFile
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import kotlin.concurrent.thread

/**
 * T-486: hands the buffer of a running recording ([LiveTap]) to the player, so watching the recorded channel needs no second
 * connection to the provider. On Android the player reads the buffer itself ("tap://"); mpv reads it over HTTP, from this
 * computer only and under an address nobody can guess.
 */
object TapRelay {
    private var server: ServerSocket? = null
    private val secret: String = ByteArray(12).also { java.security.SecureRandom().nextBytes(it) }.joinToString("") { "%02x".format(it) }

    /** How far behind the newest data the player starts, so it has something to fill its buffer with. */
    private const val BEHIND_MS = 4000L

    @Synchronized
    fun addressFor(tapId: Int): String {
        val s = server?.takeUnless { it.isClosed } ?: ServerSocket(0, 8, InetAddress.getByName("127.0.0.1")).also { new ->
            server = new
            thread(isDaemon = true, name = "tap-relay") {
                while (!new.isClosed) {
                    val client = runCatching { new.accept() }.getOrNull() ?: break
                    thread(isDaemon = true, name = "tap-relay-client") { runCatching { serve(client) } }
                }
            }
        }
        return "http://127.0.0.1:${s.localPort}/$secret/$tapId.ts"
    }

    private fun serve(client: Socket): Unit = client.use { c ->
        c.soTimeout = 10_000
        val path = requestPath(c.getInputStream()) ?: return
        val out = c.getOutputStream()
        val id = Regex("^/$secret/(\\d+)\\.ts$").find(path)?.groupValues?.get(1)?.toIntOrNull()
        val tap = id?.let { LiveTaps.get(it) }
        if (tap == null) { out.write("HTTP/1.1 404 Not Found\r\nContent-Length: 0\r\nConnection: close\r\n\r\n".toByteArray()); return }
        out.write("HTTP/1.1 200 OK\r\nContent-Type: video/mp2t\r\nConnection: close\r\n\r\n".toByteArray())
        send(tap, out)
    }

    private fun send(tap: LiveTap, out: OutputStream) {
        val at = longArrayOf(if (tap.index.size() == 0) tap.start else tap.index.byteAt(tap.nowMs() - BEHIND_MS))
        // The player holds the buffer too, as on Android: watching goes on when the recording ends
        tap.acquire()
        val raf = arrayOfNulls<RandomAccessFile>(1)
        val index = longArrayOf(-1)
        val buf = ByteArray(64 * 1024)
        try {
            while (true) {
                val n = tap.read(at, buf, 0, buf.size, raf, index)
                if (n < 0) return
                if (n > 0) out.write(buf, 0, n)
            }
        } finally {
            runCatching { raf[0]?.close() }
            tap.release()
        }
    }

    /** The path of "GET /path HTTP/1.1"; reads the whole head. */
    private fun requestPath(input: InputStream): String? {
        val head = StringBuilder()
        while (head.length < 8192) {
            val b = input.read()
            if (b < 0) return null
            head.append(b.toChar())
            if (head.endsWith("\r\n\r\n")) break
        }
        val first = head.lineSequence().first().split(' ')
        return if (first.size >= 2 && first[0] == "GET") first[1] else null
    }
}
