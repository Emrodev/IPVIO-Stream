package com.ipvio.stream.desktop.download

import com.ipvio.stream.DownloadStore
import com.ipvio.stream.Item
import com.ipvio.stream.Kind
import com.sun.net.httpserver.HttpServer
import java.io.File
import java.net.InetSocketAddress
import javax.swing.SwingUtilities
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The store the screens of the app call: what they see and what the player gets. */
class DownloadStoreTest {
    private val film = ByteArray(200_000) { (it % 250).toByte() }

    private fun <T> ui(f: () -> T): T {
        var r: Result<T>? = null
        SwingUtilities.invokeAndWait { r = runCatching(f) }
        return r!!.getOrThrow()
    }

    @Test fun `a downloaded film is played from its file and can be removed`() {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/1.mp4") { x -> x.sendResponseHeaders(200, film.size.toLong()); x.responseBody.write(film); x.close() }
        server.start()
        val ctx = android.content.DesktopContext
        val item = Item("store-test-film", Kind.MOVIE, "Store test", null, "http://127.0.0.1:${server.address.port}/1.mp4", null, "Films")
        try {
            assertNull(ui { DownloadStore.enqueue(ctx, item, item.url) })
            val until = System.currentTimeMillis() + 15_000
            while (ui { DownloadStore.progress["vod:store-test-film"] } != DownloadStore.DONE) {
                if (System.currentTimeMillis() > until) throw AssertionError("not finished")
                Thread.sleep(20)
            }
            assertEquals(item.url, ui { DownloadStore.localUrlFor(ctx, item) })
            val path = DownloadStore.playAddress(item.url)
            assertArrayEquals(film, File(path).readBytes())
            assertEquals("http://example.invalid/other.mp4", DownloadStore.playAddress("http://example.invalid/other.mp4"))
            assertEquals(listOf("Store test"), ui { DownloadStore.entries(ctx).map { it.title } })
            ui { DownloadStore.remove(ctx, item) }
            assertEquals(false, File(path).exists())
            assertNull(ui { DownloadStore.localUrlFor(ctx, item) })
        } finally {
            DownloadStore.release()
            server.stop(0)
        }
    }
}
