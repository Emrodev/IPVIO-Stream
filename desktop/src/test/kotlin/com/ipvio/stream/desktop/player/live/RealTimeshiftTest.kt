package com.ipvio.stream.desktop.player.live

import android.content.DesktopContext
import com.ipvio.stream.Item
import com.ipvio.stream.Kind
import com.ipvio.stream.LiveSettings
import com.ipvio.stream.PlayReq
import com.ipvio.stream.Profiles
import com.ipvio.stream.Recorder
import com.ipvio.stream.RecordingFiles
import com.ipvio.stream.desktop.player.PlayerController
import com.ipvio.stream.desktop.player.PlayerKey
import com.ipvio.stream.desktop.player.RealMpv
import com.ipvio.stream.desktop.player.ServerOrder
import com.ipvio.stream.desktop.player.engine.MediampEngine
import com.sun.net.httpserver.HttpServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.BeforeClass
import org.junit.Test
import java.io.File
import java.net.InetSocketAddress
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger
import javax.swing.SwingUtilities

/**
 * Pause and rewind of live TV in the player on a real mpv, against a channel on this machine that runs by the clock.
 * The time stamps of the picture are those of the channel, so the test sees which part of it plays.
 */
class RealTimeshiftTest {
    companion object {
        private const val CHANNEL_S = 240
        private var channel = ByteArray(0)
        private var engine: MediampEngine? = null

        @JvmStatic
        @BeforeClass
        fun begin() {
            assumeTrue("mpv cannot be loaded here", RealMpv.engine.isSuccess)
            engine = RealMpv.engine.getOrThrow()
            channel = testTs(CHANNEL_S)
        }

    }

    /** Provider connections open now, and all of them. */
    private val open = AtomicInteger()
    private val requests = AtomicInteger()
    private val mostAtOnce = AtomicInteger()

    @Volatile private var down = false
    @Volatile private var refused = false
    private val born = System.currentTimeMillis()
    private val pool = Executors.newCachedThreadPool { Thread(it).apply { isDaemon = true } }
    private lateinit var http: HttpServer
    private lateinit var player: PlayerController
    private lateinit var channels: List<Item>

    private fun <T> ui(block: () -> T): T {
        var result: Result<T>? = null
        SwingUtilities.invokeAndWait { result = runCatching(block) }
        return result!!.getOrThrow()
    }

    @Before
    fun start() {
        assertTrue(engine!!.setProperty("rebase-start-time", "no"))
        http = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
            executor = pool
            createContext("/live/") { x ->
                if (refused || down) {
                    runCatching { x.sendResponseHeaders(if (refused) 403 else 503, -1) }
                    x.close()
                    return@createContext
                }
                requests.incrementAndGet()
                mostAtOnce.accumulateAndGet(open.incrementAndGet(), ::maxOf)
                try {
                    val rate = channel.size / CHANNEL_S
                    x.responseHeaders.add("Content-Type", "video/mp2t")
                    x.sendResponseHeaders(200, 0)
                    var sent = ((System.currentTimeMillis() - born) / 1000 * rate).toInt() / 188 * 188
                    while (!down) {
                        val due = (((System.currentTimeMillis() - born) / 1000.0 + 3) * rate).toInt() / 188 * 188
                        if (due > sent) {
                            x.responseBody.write(channel, sent, due.coerceAtMost(channel.size) - sent)
                            sent = due
                        } else x.responseBody.write(ByteArray(0))
                        x.responseBody.flush()
                        Thread.sleep(100)
                    }
                } catch (e: Exception) {
                    // The buffer closed the connection
                } finally {
                    open.decrementAndGet()
                    runCatching { x.close() }
                }
            }
            start()
        }
        channels = listOf(1, 2).map {
            Item("shift-$it-$born", Kind.LIVE, "Shift $it", null, "http://127.0.0.1:${http.address.port}/live/$it.ts", null, "Live")
        }
        Profiles.init(DesktopContext)
        LiveSettings.init(DesktopContext)
        LiveSettings.setTimeshift(DesktopContext, true)
        val first = channels[0]
        player = ui {
            PlayerController(
                DesktopContext, engine!!, PlayReq(first.title, first.url, first.id, true, 0L), channels, channels, null,
                onLeave = {}, ui = { it() }, servers = ServerOrder.None,
            ).also { it.open(first.url) }
        }
    }

    @After
    fun stop() {
        ui { player.close() }
        engine?.command("stop")
        engine?.setProperty("rebase-start-time", "yes")
        LiveSettings.setTimeshift(DesktopContext, false)
        down = true
        http.stop(0)
        pool.shutdownNow()
    }

    /** The channel time of the picture, in seconds. */
    private fun time(): Double = engine!!.property("time-pos")?.toDoubleOrNull() ?: -1.0

    private fun run(seconds: Double) {
        val end = System.currentTimeMillis() + (seconds * 1000).toLong()
        while (System.currentTimeMillis() < end) {
            ui { player.tick() }
            Thread.sleep(PlayerController.SCREEN_TICK_MS)
        }
    }

    private fun waitFor(what: String, seconds: Int, condition: () -> Boolean) {
        val end = System.currentTimeMillis() + seconds * 1000L
        while (System.currentTimeMillis() < end) {
            ui { player.tick() }
            if (condition()) return
            Thread.sleep(PlayerController.SCREEN_TICK_MS)
        }
        throw AssertionError("$what: not within $seconds s. time ${time()}, behind ${player.behindSec}, notice ${player.message}")
    }

    /** True once the picture runs: three seconds further than when first seen. */
    private fun moving(): () -> Boolean {
        var first = -1.0
        return {
            val now = time()
            if (now < 0 || now < first) first = -1.0
            if (now >= 0 && first < 0) first = now
            first >= 0 && now - first >= 3.0 && !player.paused && !player.loading
        }
    }

    private fun buffers(): List<File> = File(DesktopContext.cacheDir, "livetap").listFiles().orEmpty().toList()

    /** Presses the winding key; how many seconds earlier the picture starts again. */
    private fun rewind(): Double {
        val before = time()
        assertTrue(ui { player.key(PlayerKey.REWIND) })
        waitFor("picture after the jump", 20) { !player.loading && time() >= 0 }
        return before - time()
    }

    @Test
    fun pauseRewindAndBackToLiveOverOneConnection() {
        waitFor("start", 30, moving())
        assertTrue("runs through the buffer", player.shiftable)
        run(14.0)
        val atPause = time()
        ui { player.togglePlay() }
        run(8.0)
        assertTrue("behind ${player.behindSec}", player.behindSec in 5..14)
        ui { player.togglePlay() }
        waitFor("after the pause", 20, moving())
        assertTrue("goes on where it stopped: $atPause, now ${time()}", time() - atPause in 0.0..8.0)

        // Back by the jump step. The channel here sends three seconds at once when the buffer connects; as on Android the
        // first jump is shorter by such a head start, the next one is exact
        val step = player.seekStepMs / 1000.0
        val before = time()
        val first = rewind()
        assertTrue("first jump $first s at a step of $step s", first in (step - 5.0)..(step + 1.5))
        waitFor("rewound", 20, moving())
        val second = rewind()
        assertTrue("second jump $second s at a step of $step s", second in (step - 2.0)..(step + 2.0))
        waitFor("rewound again", 20, moving())

        ui { player.goLive() }
        waitFor("live", 20, moving())
        assertTrue("behind ${player.behindSec}", player.behindSec <= 6)
        assertTrue("live picture ${time()} after $before", time() > before + 3)

        assertEquals("connections", 1, requests.get())
        assertEquals("notice", null, player.message)
    }

    @Test
    fun aRecordingSharesTheBufferAndItsConnection() {
        waitFor("start", 30, moving())
        try {
            ui { player.toggleRecording() }
            assertTrue("recording", Recorder.isRecording(channels[0].id))
            run(3.0)
            ui { player.toggleRecording() }
            run(3.0)
            assertTrue("still rewindable", player.shiftable)
            assertTrue(!Recorder.isRecording(channels[0].id))
            waitFor("still playing", 20, moving())
            assertEquals("connections", 1, requests.get())
        } finally {
            ui { Recorder.active.toList().forEach { Recorder.stop(DesktopContext, it) } }
            waitFor("recording ended", 10) { Recorder.active.isEmpty() }
            val mine = Recorder.list(DesktopContext).filter { it.channel == channels[0].title }
            ui { mine.forEach { RecordingFiles.delete(Recorder, DesktopContext, it) } }
        }
    }

    @Test
    fun anotherChannelAndLeavingGiveTheBufferUp() {
        waitFor("start", 30, moving())
        ui { player.switchTo(channels[1], channels); player.open(player.cur.url) }
        waitFor("second channel", 30, moving())
        waitFor("one connection", 10) { open.get() == 1 }
        assertEquals(2, requests.get())
        waitFor("one buffer", 10) { buffers().size == 1 }
        ui { player.close() }
        waitFor("no connection", 10) { open.get() == 0 }
        waitFor("no files", 10) { buffers().isEmpty() }
    }

    @Test
    fun aChannelThatIsGoneFor20SecondsComesBack() {
        waitFor("start", 30, moving())
        down = true
        run(22.0)
        down = false
        waitFor("back", 60, moving())
        waitFor("message gone", 10) { player.message == null }
        assertTrue("shiftable", player.shiftable)
        assertTrue("open ${open.get()}", open.get() <= 1)
    }

    @Test
    fun aRefusedChannelPlaysWithoutBufferAndSaysWhy() {
        waitFor("start", 30, moving())
        refused = true
        ui { player.switchTo(channels[1], channels); player.open(player.cur.url) }
        waitFor("403", 90) { player.message?.final == true }
        assertEquals(403, player.message?.httpStatus)
        assertEquals(false, player.shiftable)
    }
}
