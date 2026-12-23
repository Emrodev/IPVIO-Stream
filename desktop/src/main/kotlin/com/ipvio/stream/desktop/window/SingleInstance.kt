package com.ipvio.stream.desktop.window

import java.io.File
import java.io.IOException
import java.io.RandomAccessFile
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.nio.channels.FileLock
import java.nio.channels.OverlappingFileLockException
import java.nio.file.Files
import java.security.SecureRandom
import kotlin.concurrent.thread

/**
 * One running app per Windows user. A second start would share the database and settings files with the first one, so
 * it only asks the first one to come to the front and ends.
 *
 * The first instance holds a lock on `instance.lock` (the system frees it even after a crash) and listens on the loopback
 * address only. Port and a random token are written next to the lock, inside the user's own folder; a request without the
 * token is ignored, and the only thing a request can do is show the window.
 */
class SingleInstance private constructor(
    private val lockFile: RandomAccessFile?,
    private val lock: FileLock?,
    private val server: ServerSocket?,
    private val portFile: File,
) : AutoCloseable {

    override fun close() {
        runCatching { server?.close() }
        // Only the lock holder owns the port file
        if (server != null) runCatching { portFile.delete() }
        runCatching { lock?.release() }
        runCatching { lockFile?.close() }
    }

    companion object {
        private const val LOCK_NAME = "instance.lock"
        private const val PORT_NAME = "instance.port"
        private const val SHOW = "SHOW"
        private const val TIMEOUT_MS = 2000

        /**
         * Returns the handle when this is the first instance, or null after telling the running one to show itself.
         * [onShow] is called on a background thread. If the folder cannot be locked at all (read-only, network drive),
         * the app starts anyway.
         */
        fun acquire(dir: File, onShow: () -> Unit): SingleInstance? {
            val portFile = File(dir, PORT_NAME)
            val raf: RandomAccessFile
            val lock: FileLock?
            try {
                Files.createDirectories(dir.toPath())
                raf = RandomAccessFile(File(dir, LOCK_NAME), "rw")
                lock = try {
                    raf.channel.tryLock()
                } catch (_: OverlappingFileLockException) {
                    null
                }
            } catch (_: IOException) {
                return SingleInstance(null, null, null, portFile)
            }
            if (lock == null) {
                raf.close()
                signal(portFile)
                return null
            }
            val server = runCatching { ServerSocket(0, 8, InetAddress.getLoopbackAddress()) }.getOrNull()
            if (server != null) {
                val token = ByteArray(16).also { SecureRandom().nextBytes(it) }.joinToString("") { "%02x".format(it) }
                runCatching { portFile.writeText("${server.localPort}\n$token\n") }
                serve(server, "$SHOW $token", onShow)
            }
            return SingleInstance(raf, lock, server, portFile)
        }

        private fun serve(server: ServerSocket, expected: String, onShow: () -> Unit) {
            thread(isDaemon = true, name = "single-instance") {
                while (!server.isClosed) {
                    runCatching {
                        server.accept().use { s ->
                            s.soTimeout = TIMEOUT_MS
                            // Read at most one short line: nothing longer is ever valid
                            val buf = ByteArray(expected.length + 1)
                            var n = 0
                            while (n < buf.size) {
                                val r = s.getInputStream().read(buf, n, buf.size - n)
                                if (r < 0) break
                                n += r
                                if (buf[n - 1] == '\n'.code.toByte()) break
                            }
                            if (String(buf, 0, n, Charsets.US_ASCII).trim() == expected) onShow()
                        }
                    }
                }
            }
        }

        private fun signal(portFile: File) {
            runCatching {
                val (port, token) = portFile.readLines().let { it[0].toInt() to it[1] }
                Socket().use { s ->
                    s.connect(InetSocketAddress(InetAddress.getLoopbackAddress(), port), TIMEOUT_MS)
                    s.getOutputStream().write("$SHOW $token\n".toByteArray(Charsets.US_ASCII))
                }
            }
        }
    }
}
