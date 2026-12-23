package com.ipvio.stream.desktop.player.live

import com.ipvio.stream.LiveTap
import com.ipvio.stream.LiveTaps
import java.io.InputStream
import java.io.RandomAccessFile
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.security.SecureRandom
import kotlin.concurrent.thread

/**
 * Hands a [LiveTap] to mpv from a chosen place on (Android reads it itself as "tap://ID/START.ts"). From this computer
 * only, under an address nobody can guess. The relay holds no connection to the provider and no hold on the buffer: when
 * the player releases the buffer, the provider connection ends at once.
 */
object TimeshiftRelay {
    private var server: ServerSocket? = null
    private val secret = ByteArray(16).also { SecureRandom().nextBytes(it) }.joinToString("") { "%02x".format(it) }

    /**
     * The address of buffer [tapId] from byte [from]. It does not end in ".ts": mpv would ask the same place again after
     * the data ended (see `MpvSetup.lavfOptions`).
     */
    @Synchronized
    fun addressFor(tapId: Int, from: Long): String {
        val s = server?.takeUnless { it.isClosed } ?: ServerSocket(0, 8, InetAddress.getByName("127.0.0.1")).also { new ->
            server = new
            thread(isDaemon = true, name = "timeshift-relay") {
                while (!new.isClosed) {
                    val client = runCatching { new.accept() }.getOrNull() ?: break
                    thread(isDaemon = true, name = "timeshift-relay-client") { runCatching { serve(client) } }
                }
            }
        }
        return "http://127.0.0.1:${s.localPort}/$secret/$tapId/$from"
    }

    private fun serve(client: Socket): Unit = client.use { c ->
        c.soTimeout = 10_000
        val input = c.getInputStream()
        val path = requestPath(input) ?: return
        val out = c.getOutputStream()
        val match = Regex("^/$secret/(\\d+)/(\\d+)$").find(path)
        val tap = match?.let { LiveTaps.get(it.groupValues[1].toInt()) }
        if (tap == null) {
            // Not "gone": the player would take the channel for a dead link
            out.write("HTTP/1.1 503 Service Unavailable\r\nContent-Length: 0\r\nConnection: close\r\n\r\n".toByteArray())
            return
        }
        out.write("HTTP/1.1 200 OK\r\nContent-Type: video/mp2t\r\nConnection: close\r\n\r\n".toByteArray())
        send(tap, match.groupValues[2].toLong()) { buf, n -> out.write(buf, 0, n) }
        // The buffer was given up on purpose (other channel, player left): no end of data for mpv, which is about to open
        // something else. An end would count as a broken channel.
        if (tap.failure == null) {
            c.soTimeout = 0
            while (input.read() >= 0) Unit
        }
    }

    /** Until the buffer ends; [write] throws when mpv has gone away. */
    private fun send(tap: LiveTap, from: Long, write: (ByteArray, Int) -> Unit) {
        val at = longArrayOf(from)
        val raf = arrayOfNulls<RandomAccessFile>(1)
        val index = longArrayOf(-1)
        val buf = ByteArray(64 * 1024)
        try {
            while (true) {
                val n = tap.read(at, buf, 0, buf.size, raf, index)
                if (n < 0) return
                if (n > 0) write(buf, n)
            }
        } finally {
            runCatching { raf[0]?.close() }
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
