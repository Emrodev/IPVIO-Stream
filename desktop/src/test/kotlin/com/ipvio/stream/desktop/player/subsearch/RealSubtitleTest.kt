package com.ipvio.stream.desktop.player.subsearch

import com.ipvio.stream.PlayerUaLogic
import com.ipvio.stream.desktop.player.DesktopPlayback
import com.ipvio.stream.desktop.player.MpvTracks
import com.ipvio.stream.desktop.player.PlaybackHost
import com.ipvio.stream.desktop.player.PlaybackSettings
import com.ipvio.stream.desktop.player.StreamCopy
import com.ipvio.stream.desktop.player.Title
import com.ipvio.stream.desktop.player.engine.MediampEngine
import com.ipvio.stream.desktop.player.live.ArchiveServer
import com.ipvio.stream.desktop.player.live.testTs
import org.junit.After
import org.junit.AfterClass
import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.BeforeClass
import org.junit.Test
import java.io.File

/** A subtitle file kept from a search is shown on a real mpv, also after the stream was opened again. */
class RealSubtitleTest {
    companion object {
        private var show = ByteArray(0)
        private var engine: MediampEngine? = null

        @JvmStatic
        @BeforeClass
        fun begin() {
            val made = runCatching { MediampEngine(mapOf("ao" to "null", "vo" to "null")) }
            assumeTrue("mpv cannot be loaded here", made.isSuccess)
            engine = made.getOrThrow()
            show = testTs(120)
        }

        @JvmStatic
        @AfterClass
        fun end() {
            engine?.close()
            engine?.awaitClosed(10_000)
        }
    }

    private class Host(var remembered: Pair<String?, String?>?, private val sub: ExternalSubtitle) : PlaybackHost {
        override fun settings() = PlaybackSettings(appVersion = "test", retryLevel = 1)
        override fun sources() = emptyList<PlayerUaLogic.Source>()
        override fun copies(title: Title) = emptyList<StreamCopy>()
        override fun rememberedTracks(id: String) = remembered
        override fun savedSubtitle(title: Title) = sub
        override fun rememberTracks(id: String, audio: String?, subtitle: String?) {}
        override fun saveProgress(title: Title, positionMs: Long, durationMs: Long) {}
        override fun ended(title: Title) {}
        override fun deadLink(url: String, permanent: Boolean) {}
        override fun linkWorks(url: String) {}
        override fun log(line: String) = println("  $line")
    }

    private var server: ArchiveServer? = null
    private var playback: DesktopPlayback? = null

    @After
    fun stop() {
        playback?.close()
        engine?.command("stop")
        server?.stop()
    }

    private fun play(remembered: Pair<String?, String?>?): DesktopPlayback {
        val file = File.createTempFile("sub", ".srt").apply {
            writeText("1\n00:00:01,000 --> 00:01:30,000\nHello\n")
            deleteOnExit()
        }
        val started = ArchiveServer(show)
        server = started
        val made = DesktopPlayback(engine!!, Host(remembered, ExternalSubtitle(file.path, "de", "Found online")))
        playback = made
        made.open(Title("m1", "${started.address}/file/1.ts", live = false))
        return made
    }

    private fun DesktopPlayback.subtitles() = tracks().filter { it.type == MpvTracks.SUB && it.title == "Found online" }

    private fun DesktopPlayback.waitFor(what: String, condition: () -> Boolean) {
        val started = System.currentTimeMillis()
        while (System.currentTimeMillis() - started < 20_000) {
            tick()
            if (condition()) return
            Thread.sleep(DesktopPlayback.TICK_MS / 2)
        }
        throw AssertionError("$what: not within 20 s. Tracks ${tracks()}")
    }

    @Test
    fun theKeptSubtitleIsShownAlsoAfterOpeningAgain() {
        val player = play(remembered = null)
        player.waitFor("shown") { player.subtitles().singleOrNull()?.selected == true }
        player.open(Title("m1", "${server!!.address}/file/1.ts", live = false, startMs = 10_000))
        player.waitFor("shown again") { !player.loading && player.subtitles().singleOrNull()?.selected == true }
    }

    @Test
    fun itIsOfferedButOffAfterSubtitlesWereSwitchedOff() {
        val player = play(remembered = null to null)
        player.waitFor("listed") { !player.loading && player.subtitles().size == 1 }
        assertEquals(false, player.subtitles().single().selected)
    }
}
