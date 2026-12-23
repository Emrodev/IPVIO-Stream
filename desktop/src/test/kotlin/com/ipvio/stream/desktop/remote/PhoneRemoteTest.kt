package com.ipvio.stream.desktop.remote

import com.ipvio.stream.PhoneRemote
import com.ipvio.stream.PlayReq
import com.ipvio.stream.RemoteHub
import com.ipvio.stream.RemoteNowLogic
import com.ipvio.stream.RemotePlayer
import java.io.File
import java.net.HttpURLConnection
import java.net.Proxy
import java.net.URL
import javax.swing.SwingUtilities
import org.junit.AfterClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.BeforeClass
import org.junit.Test

/** The phone remote of the app (RemoteHub and PhoneImport, unchanged) over real HTTP, with a made-up player. */
class PhoneRemoteTest {
    private class FakePlayer : RemotePlayer {
        override var duration = 600_000L
        override var currentPosition = 100_000L
        override var playWhenReady = true
        override fun seekTo(positionMs: Long) { currentPosition = positionMs }
        override fun audioTracks() = listOf(RemoteNowLogic.Track("Stereo", "eng", 2, true, true), RemoteNowLogic.Track("", "deu", 6, false, true))
        override fun subtitleTracks() = listOf(RemoteNowLogic.Track("", "eng", 0, false, true))
        override var subtitlesOff = true
        var picked: Pair<Boolean, Int>? = null
        override fun selectTrack(audio: Boolean, index: Int): Boolean { picked = audio to index; return index < 2 }
        override fun addSubtitle(file: File, language: String, label: String) = true
        var volume = 0
        override fun volumeStep(direction: Int) { volume += direction }
        override fun toggleMute() { }
    }

    companion object {
        private var port = 0
        private var code = ""

        @BeforeClass @JvmStatic fun start() {
            val s = RemoteHub.start(android.content.DesktopContext)!!
            port = s.port
            code = s.code
        }

        @AfterClass @JvmStatic fun stop() = RemoteHub.stop()
    }

    private fun get(path: String): Pair<Int, String> {
        val c = URL("http://127.0.0.1:$port$path").openConnection(Proxy.NO_PROXY) as HttpURLConnection
        c.connectTimeout = 5000
        c.readTimeout = 5000
        val status = c.responseCode
        val body = (if (status < 400) c.inputStream else c.errorStream)?.bufferedReader()?.readText().orEmpty()
        c.disconnect()
        return status to body
    }

    private fun api(name: String, params: String = ""): String {
        val (status, body) = get("/api/$name?code=$code$params")
        assertEquals("$name: $body", 200, status)
        return body
    }

    /** Waits for what the server handed to the UI thread. */
    private fun settle() = SwingUtilities.invokeAndWait { }

    @Test fun `a request without the right code is refused`() {
        val wrong = if (code == "0000") "0001" else "0000"
        assertEquals(403, get("/api/state?code=$wrong").first)
        assertEquals(403, get("/api/state").first)
        assertEquals(200, get("/api/state?code=$code").first)
    }

    @Test fun `without a player the phone is told that nothing runs`() {
        assertTrue(api("ctl", "&c=pause").contains("\"idle\":true"))
        assertTrue(api("tracks").contains("\"idle\":true"))
        assertTrue(api("subs").contains("\"idle\":true"))
    }

    @Test fun `the phone sees and controls the running player`() {
        val p = FakePlayer()
        SwingUtilities.invokeAndWait {
            PhoneRemote.attach(p)
            PhoneRemote.nowPlaying(PlayReq("A film", "http://example.invalid/film.mkv", "film-1", false, 0L))
        }
        try {
            val state = api("state")
            assertTrue(state, state.contains("A film") && state.contains("600") && state.contains("100"))
            api("ctl", "&c=pause"); settle(); assertEquals(false, p.playWhenReady)
            api("ctl", "&c=skip&v=30"); settle(); assertEquals(130_000L, p.currentPosition)
            api("ctl", "&c=seek&v=42"); settle(); assertEquals(42_000L, p.currentPosition)
            api("ctl", "&c=vol&v=-1"); settle(); assertEquals(-1, p.volume)
            val tracks = api("tracks")
            assertTrue(tracks, tracks.contains("eng") && tracks.contains("deu"))
            assertTrue(api("track", "&t=a&i=1").contains("\"ok\":true")); assertEquals(true to 1, p.picked)
            assertTrue(api("track", "&t=s&i=-1").contains("\"ok\":true")); assertEquals(false to -1, p.picked)
            assertTrue(api("track", "&t=a&i=-1").contains("\"idle\":true"))
            assertEquals("film-1", RemoteHub.subKey)
            val before = RemoteHub.closeTick
            api("ctl", "&c=stop"); assertEquals(before + 1, RemoteHub.closeTick)
        } finally {
            SwingUtilities.invokeAndWait { PhoneRemote.detach(p) }
        }
        assertTrue(api("ctl", "&c=pause").contains("\"idle\":true"))
    }

    @Test fun `an old screen that closes late keeps the newer player`() {
        val old = FakePlayer()
        val new = FakePlayer()
        PhoneRemote.attach(old)
        PhoneRemote.attach(new)
        PhoneRemote.detach(old)
        assertEquals(new, RemoteHub.player)
        PhoneRemote.detach(new)
        assertEquals(null, RemoteHub.player)
    }

    @Test fun `subtitles of an episode are kept per episode`() {
        assertEquals("s#S2E3", PhoneRemote.subKey(PlayReq("A show", "u", "s", false, 0L, season = 2, episode = 3)))
    }
}
