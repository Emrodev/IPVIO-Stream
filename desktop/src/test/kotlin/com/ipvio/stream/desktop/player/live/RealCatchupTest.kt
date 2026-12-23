package com.ipvio.stream.desktop.player.live

import com.ipvio.stream.PlayerUaLogic
import com.ipvio.stream.desktop.player.DesktopPlayback
import com.ipvio.stream.desktop.player.PlaybackHost
import com.ipvio.stream.desktop.player.PlaybackSettings
import com.ipvio.stream.desktop.player.StreamCopy
import com.ipvio.stream.desktop.player.Title
import com.ipvio.stream.desktop.player.engine.MediampEngine
import org.junit.After
import org.junit.AfterClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.BeforeClass
import org.junit.Test
import java.util.concurrent.CopyOnWriteArrayList

/**
 * A show from a channel's archive on a real mpv: opening at an offset (rewinding a live channel), jumping, the end of the
 * show and a show the provider does not have. Skipped where mpv or ffmpeg is missing.
 */
class RealCatchupTest {
    companion object {
        private const val SHOW_S = 120
        private var show = ByteArray(0)
        private var engine: MediampEngine? = null

        @JvmStatic
        @BeforeClass
        fun begin() {
            val made = runCatching { MediampEngine(mapOf("ao" to "null", "vo" to "null")) }
            assumeTrue("mpv cannot be loaded here", made.isSuccess)
            engine = made.getOrThrow()
            show = testTs(SHOW_S)
        }

        /** Closed completely, so that the next mpv of this test run gets ffmpeg's log lines again. */
        @JvmStatic
        @AfterClass
        fun end() {
            engine?.close()
            engine?.awaitClosed(10_000)
        }
    }

    private class Host(private val address: String) : PlaybackHost {
        val finished = CopyOnWriteArrayList<String>()
        val saved = CopyOnWriteArrayList<Long>()
        val dead = CopyOnWriteArrayList<String>()
        override fun settings() = PlaybackSettings(appVersion = "test", retryLevel = 1)
        override fun sources() = listOf(PlayerUaLogic.Source("$address/get.php", native = false))
        override fun copies(title: Title) = emptyList<StreamCopy>()
        override fun rememberedTracks(id: String): Pair<String?, String?>? = null
        override fun rememberTracks(id: String, audio: String?, subtitle: String?) {}
        override fun saveProgress(title: Title, positionMs: Long, durationMs: Long) {
            saved.add(positionMs)
        }
        override fun ended(title: Title) {
            finished.add(title.id)
        }
        override fun deadLink(url: String, permanent: Boolean) {
            dead.add(url)
        }
        override fun linkWorks(url: String) {}
        override fun log(line: String) = println("  $line")
    }

    private lateinit var server: ArchiveServer
    private lateinit var host: Host
    private lateinit var playback: DesktopPlayback

    @Before
    fun start() {
        server = ArchiveServer(show)
        host = Host(server.address)
        playback = DesktopPlayback(engine!!, host)
    }

    @After
    fun stop() {
        playback.close()
        engine?.command("stop")
        server.stop()
    }

    private fun waitFor(what: String, seconds: Int, condition: () -> Boolean) {
        val started = System.currentTimeMillis()
        while (System.currentTimeMillis() - started < seconds * 1000L) {
            playback.tick()
            if (condition()) return
            Thread.sleep(DesktopPlayback.TICK_MS / 2)
        }
        throw AssertionError("$what: not within $seconds s. Position ${playback.position}, duration ${playback.duration}, notice ${playback.notice}")
    }

    private fun showAt(path: String, startMs: Long = 0L) =
        Title("c1", "${server.address}/$path/u/p/60/2026-12-23:20-00/1.ts", live = false, archive = true, startMs = startMs)

    private fun opensAtTheOffsetAndJumps(path: String) {
        playback.open(showAt(path, startMs = 60_000))
        waitFor("offset", 30) { !playback.loading && playback.position >= 61_000 }
        println("$path: position ${playback.position}, duration ${playback.duration}")
        assertTrue("position ${playback.position}", playback.position in 60_000..75_000)
        playback.seekTo(20_000)
        waitFor("back", 30) { playback.position in 20_000..40_000 }
        playback.seekTo(90_000)
        waitFor("forward", 30) { playback.position in 90_000..105_000 }
        assertTrue("nothing is saved for an archive show: ${host.saved}", host.saved.isEmpty())
    }

    @Test
    fun aShowServedAsAFileOpensAtTheOffsetAndCanBeWound() = opensAtTheOffsetAndJumps("file")

    @Test
    fun aShowServedWithoutLengthOpensAtTheOffsetAndCanBeWound() = opensAtTheOffsetAndJumps("stream")

    @Test
    fun aShowThatArrivesSlowlyStartsAtTheOffsetOnceItIsThere() {
        playback.open(showAt("slow", startMs = 60_000))
        waitFor("offset", 40) { !playback.loading && playback.position >= 61_000 }
        println("slow: position ${playback.position}, duration ${playback.duration}")
        assertTrue("position ${playback.position}", playback.position in 60_000..80_000)
    }

    @Test
    fun theEndOfAShowIsReported() {
        playback.open(showAt("file", startMs = (SHOW_S - 8) * 1000L))
        waitFor("end", 40) { host.finished.isNotEmpty() }
    }

    @Test
    fun aShowTheProviderDoesNotHaveSaysSoAndIsNoDeadLink() {
        playback.open(showAt("missing"))
        waitFor("message", 40) { playback.notice?.final == true }
        assertEquals("Diese Sendung ist im Archiv des Anbieters nicht abrufbar.  Zurück = Live-Sender.", playback.notice?.text)
        assertTrue("dead links ${host.dead}", host.dead.isEmpty())
    }
}
