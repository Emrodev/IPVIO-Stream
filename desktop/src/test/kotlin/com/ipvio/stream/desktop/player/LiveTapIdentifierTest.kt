package com.ipvio.stream.desktop.player

import com.ipvio.stream.BrowserUa
import com.ipvio.stream.DeviceUaLogic
import com.ipvio.stream.LiveTap
import com.ipvio.stream.PlayerUaLogic
import com.sun.net.httpserver.HttpServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.net.InetSocketAddress
import java.util.concurrent.CopyOnWriteArrayList

/** The recording and rewind buffer of the app against a provider that refuses the VLC identifier (T-508). */
class LiveTapIdentifierTest {
    private val asked = CopyOnWriteArrayList<String>()
    private val folder = File(System.getProperty("java.io.tmpdir"), "ipvio-tap-" + System.nanoTime())
    private val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
        createContext("/") { x ->
            val agent = x.requestHeaders.getFirst("User-Agent").orEmpty()
            asked.add(agent)
            runCatching {
                if (!agent.startsWith("Dalvik/")) x.sendResponseHeaders(403, -1) else {
                    x.sendResponseHeaders(200, 188 * 100L)
                    x.responseBody.write(ByteArray(188 * 100) { if (it % 188 == 0) 0x47 else 0 })
                }
            }
            x.close()
        }
        start()
    }

    @After
    fun stop() {
        server.stop(0)
        BrowserUa.clearAll()
        DeviceUaLogic.clear()
        folder.deleteRecursively()
    }

    @Test
    fun theBufferIsAskedOnceMoreWithAndroidsIdentifier() {
        DesktopPlayer.nameDeviceIdentifier()
        val address = "http://127.0.0.1:${server.address.port}"
        val tap = LiveTap(1, "$address/live/u/p/1.ts", folder, 1024 * 1024, "VLC/3.0") {
            listOf(PlayerUaLogic.Source("$address/get.php", native = false))
        }
        tap.acquire()
        tap.begin()
        try {
            val end = System.currentTimeMillis() + 15_000
            while (tap.written == 0L && System.currentTimeMillis() < end) Thread.sleep(50)
            assertTrue("nothing arrived, asked with $asked", tap.written > 0)
            assertEquals(listOf("VLC/3.0", DesktopPlayback.ANDROID_UA), asked.take(2))
        } finally {
            tap.release()
        }
    }
}
