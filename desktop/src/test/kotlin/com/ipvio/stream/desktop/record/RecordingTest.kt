package com.ipvio.stream.desktop.record

import com.ipvio.stream.DesktopRecording
import com.ipvio.stream.DownloadStore
import com.ipvio.stream.Item
import com.ipvio.stream.Kind
import com.ipvio.stream.Recorder
import com.ipvio.stream.RecordingFiles
import com.sun.net.httpserver.HttpServer
import java.io.DataInputStream
import java.net.HttpURLConnection
import java.net.InetSocketAddress
import java.net.Proxy
import java.net.URL
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger
import javax.swing.SwingUtilities
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The record button against a made-up live stream: one connection to the provider, a file, playback from the buffer. */
class RecordingTest {
    private val connections = AtomicInteger()

    private fun <T> ui(f: () -> T): T {
        var r: Result<T>? = null
        SwingUtilities.invokeAndWait { r = runCatching(f) }
        return r!!.getOrThrow()
    }

    private fun await(what: String, ok: () -> Boolean) {
        val until = System.currentTimeMillis() + 15_000
        while (!ok()) {
            if (System.currentTimeMillis() > until) throw AssertionError("not reached: $what")
            Thread.sleep(20)
        }
    }

    @Test fun `recording writes the stream, the player reads the same connection, deleting stops it`() {
        val pool = Executors.newCachedThreadPool()
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.executor = pool
        server.createContext("/live/1.ts") { x ->
            connections.incrementAndGet()
            x.sendResponseHeaders(200, 0)
            runCatching { while (true) { x.responseBody.write(ByteArray(8192) { 0x47 }); x.responseBody.flush(); Thread.sleep(10) } }
            x.close()
        }
        server.start()
        val ctx = android.content.DesktopContext
        val url = "http://127.0.0.1:${server.address.port}/live/1.ts"
        val channel = Item("rec-test-channel", Kind.LIVE, "Test: channel?", null, url, null, "Live")
        try {
            assertEquals(url, DownloadStore.playAddress(url))
            val started = ui { DesktopRecording.toggle(ctx, channel, url, null) }
            assertEquals("Aufnahme gestartet", started.message)
            assertTrue(started.reload)
            assertTrue(DesktopRecording.isRecording(channel.id))
            assertEquals(null, DesktopRecording.otherRunningNotice(channel.id))
            assertTrue(DesktopRecording.otherRunningNotice("another") != null)

            val relay = DownloadStore.playAddress(url)
            assertNotEquals(url, relay)
            assertTrue(relay, relay.startsWith("http://127.0.0.1:"))
            val c = URL(relay).openConnection(Proxy.NO_PROXY) as HttpURLConnection
            c.readTimeout = 10_000
            val got = ByteArray(20_000)
            DataInputStream(c.inputStream).readFully(got)
            c.disconnect()
            assertTrue(got.all { it == 0x47.toByte() })
            assertEquals(1, connections.get())
            val wrong = URL(relay.replace(Regex("/[0-9a-f]{24}/"), "/000000000000000000000000/")).openConnection(Proxy.NO_PROXY) as HttpURLConnection
            assertEquals(404, wrong.responseCode)

            await("data on disk") { Recorder.list(ctx).any { it.channel == channel.title && it.bytes > 50_000 } }
            val file = Recorder.list(ctx).first { it.channel == channel.title }
            assertTrue(file.running)
            ui { RecordingFiles.delete(Recorder, ctx, file) }
            assertFalse(file.file.exists())
            assertFalse(DesktopRecording.isRecording(channel.id))
            assertEquals(url, DownloadStore.playAddress(url))
        } finally {
            ui { Recorder.active.toList().forEach { Recorder.stop(ctx, it) } }
            server.stop(0)
            pool.shutdownNow()
        }
    }

    @Test fun `playlists and files are not offered for recording`() {
        assertFalse(DesktopRecording.canRecord("http://h/live/1.m3u8"))
        assertFalse(DesktopRecording.canRecord("http://h/movie/1.mkv"))
        assertTrue(DesktopRecording.canRecord("http://h/live/u/p/1.ts"))
    }
}
