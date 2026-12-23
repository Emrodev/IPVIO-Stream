package com.ipvio.stream.desktop.player

import com.ipvio.stream.PLAYER_STALLED
import com.ipvio.stream.BrowserUa
import com.ipvio.stream.DeviceUaLogic
import com.ipvio.stream.PlayerUaLogic
import com.ipvio.stream.TrackLogic
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DesktopPlaybackTest {
    private class Host : PlaybackHost {
        var options = PlaybackSettings(appVersion = "2.0", audioLanguage = "de", subtitleLanguage = "de")
        var list = emptyList<StreamCopy>()
        val memory = HashMap<String, Pair<String?, String?>>()
        val saved = ArrayList<Triple<String, Long, Long>>()
        val finished = ArrayList<String>()
        val dead = ArrayList<Pair<String, Boolean>>()
        override fun settings() = options
        override fun sources() = listOf(PlayerUaLogic.Source("http://panel.example/get.php", native = false))
        override fun copies(title: Title) = list
        override fun rememberedTracks(id: String) = memory[id]
        override fun rememberTracks(id: String, audio: String?, subtitle: String?) {
            memory[id] = audio to subtitle
        }
        override fun saveProgress(title: Title, positionMs: Long, durationMs: Long) {
            saved.add(Triple(title.id, positionMs, durationMs))
        }
        override fun ended(title: Title) {
            finished.add(title.id)
        }
        override fun deadLink(url: String, permanent: Boolean) {
            dead.add(url to permanent)
        }
        override fun linkWorks(url: String) {}
        override fun log(line: String) {}

        val downloaded = HashMap<String, String>()
        override fun playAddress(address: String) = downloaded[address] ?: address
    }

    private val engine = FakeMpvEngine()
    private val clock = FakeClock()
    private val host = Host()
    private val playback = DesktopPlayback(engine, host, clock = clock)

    @After
    fun forget() {
        BrowserUa.clearAll()
        DeviceUaLogic.clear()
    }

    private val movie = Title("m1", "http://panel.example/movie/u/p/1.mkv", live = false, startMs = 600_000)
    private val channel = Title("c1", "http://panel.example/live/u/p/1.ts", live = true)

    /** Ticks for [seconds]; with [plays] mpv's position moves along. */
    private fun run(seconds: Double, plays: Boolean = false) {
        repeat((seconds * 2).toInt()) {
            clock.advance(DesktopPlayback.TICK_MS)
            if (plays) engine.properties["time-pos"] = ((engine.properties["time-pos"]?.toDoubleOrNull() ?: 0.0) + 0.5).toString()
            playback.tick()
        }
    }

    private fun starts(atSeconds: Double = 0.0, duration: Double? = null) {
        engine.properties["time-pos"] = atSeconds.toString()
        duration?.let { engine.properties["duration"] = it.toString() }
        engine.emit(MpvEvent.FileLoaded)
        engine.emit(MpvEvent.PlaybackRestart)
    }

    private fun drops() {
        engine.properties.remove("time-pos")
        engine.emit(MpvEvent.EndFile(EndReason.EOF))
    }

    private fun failsWith(status: Int) {
        engine.properties.remove("time-pos")
        if (status > 0) engine.emit(MpvEvent.Log("warn", "ffmpeg", "http: HTTP error $status Nope"))
        engine.emit(MpvEvent.EndFile(EndReason.ERROR, "loading failed"))
    }

    @Test
    fun aFinishedDownloadPlaysFromItsFileUnderItsAddress() {
        host.downloaded[movie.url] = "C:\\Downloads\\film.mkv"
        playback.open(movie)
        assertEquals("C:\\Downloads\\film.mkv", engine.loads.last().first)
        starts(600.0, duration = 3600.0)
        run(10.0, plays = true)
        assertEquals("m1", host.saved.last().first)
    }

    @Test
    fun aMovieThatStallsForGoodSaysSoStopsReconnectingAndGoesOnWhenDataComes() {
        playback.open(movie)
        starts(600.0, duration = 3600.0)
        run(5.0, plays = true)
        engine.properties["paused-for-cache"] = "yes"
        run(120.0)
        assertEquals(PLAYER_STALLED, playback.notice?.text)
        assertEquals(true, playback.notice?.final)
        // The first load and the two reconnects of "Automatic retries"
        assertEquals(3, engine.loads.size)
        run(120.0)
        assertEquals(3, engine.loads.size)
        engine.properties["paused-for-cache"] = "no"
        starts(605.0)
        run(1.0, plays = true)
        assertNull(playback.notice)
    }

    @Test
    fun haltStopsThePictureAndKeepsTheResumePoint() {
        playback.open(movie)
        starts(600.0, duration = 3600.0)
        run(5.0, plays = true)
        playback.halt()
        assertEquals(listOf("stop"), engine.commands.last())
        assertTrue(host.saved.last().second >= 600_000)
        val loads = engine.loads.size
        run(60.0)
        assertEquals(loads, engine.loads.size)
    }

    @Test
    fun aMovieResumesSavesAndKeepsItsPointWhenClosed() {
        playback.open(movie)
        assertEquals("600.000", engine.loads.last().second["start"])
        starts(600.0, duration = 3600.0)
        run(10.0, plays = true)
        assertTrue(host.saved.isNotEmpty())
        playback.togglePlay()
        assertEquals(610_000L, host.saved.last().second)
        playback.close()
        assertEquals(Triple("m1", 610_000L, 3_600_000L), host.saved.last())
        assertEquals(listOf("stop"), engine.commands.last())
    }

    @Test
    fun aCutMovieReopensAtItsPositionAndIsNotFinished() {
        playback.open(movie)
        starts(600.0, duration = 3600.0)
        run(2.0, plays = true)
        drops()
        run(3.0)
        assertTrue(host.finished.isEmpty())
        assertEquals("602.000", engine.loads.last().second["start"])
    }

    @Test
    fun theEndOfAMovieIsReportedOnce() {
        playback.open(movie.copy(startMs = 3_590_000))
        starts(3590.0, duration = 3600.0)
        run(9.5, plays = true)
        drops()
        assertEquals(listOf("m1"), host.finished)
    }

    @Test
    fun aMovieThatIsGoneGivesIpviosTextAtOnce() {
        playback.open(movie)
        failsWith(404)
        assertEquals("Dieser Titel ist beim Anbieter nicht mehr vorhanden.", playback.notice?.text)
        assertEquals(true, playback.notice?.final)
        assertEquals(listOf(movie.url to true), host.dead)
    }

    @Test
    fun theStatusMayComeAfterTheError() {
        playback.open(movie)
        engine.properties.remove("time-pos")
        engine.emit(MpvEvent.EndFile(EndReason.ERROR, "loading failed"))
        engine.emit(MpvEvent.Log("warn", "ffmpeg", "http: HTTP error 404 Not Found"))
        assertNull(playback.notice)
        run(1.0)
        assertEquals("Dieser Titel ist beim Anbieter nicht mehr vorhanden.", playback.notice?.text)
        assertEquals(1, engine.loads.size)
    }

    @Test
    fun aMovieErrorIsRetriedAsOftenAsTheSettingSays() {
        playback.open(movie)
        starts(600.0, duration = 3600.0)
        for (i in 1..3) {
            failsWith(500)
            assertEquals("Serverfehler (500) – neuer Versuch ($i)", playback.notice?.text)
            run(6.0)
        }
        failsWith(500)
        assertEquals(true, playback.notice?.final)
        assertEquals(4, engine.loads.size)
        assertEquals("600.000", engine.loads.last().second["start"])
    }

    @Test
    fun aLiveChannelComesBackAfterTwentySecondsWithoutAKeyPress() {
        playback.open(channel)
        starts()
        run(5.0, plays = true)
        val down = clock.now
        var opened = engine.loads.size
        drops()
        var back = false
        while (clock.now - down < 90_000 && !(back && playback.liveStatus == LiveStatus.Fine)) {
            clock.advance(DesktopPlayback.TICK_MS)
            val up = clock.now - down >= 20_000
            if (up && back) engine.properties["time-pos"] = (engine.properties["time-pos"]!!.toDouble() + 0.5).toString()
            playback.tick()
            if (engine.loads.size > opened) {
                opened = engine.loads.size
                if (up) {
                    back = true
                    starts()
                } else failsWith(0)
            }
        }
        assertEquals(LiveStatus.Fine, playback.liveStatus)
        run(1.0, plays = true)
        assertNull(playback.notice)
        assertTrue("took ${(clock.now - down) / 1000} s", clock.now - down <= 45_000)
    }

    @Test
    fun aFrozenPictureIsPausedAndPlayedThenReloaded() {
        engine.properties["video-params/h"] = "1080"
        engine.properties["demuxer-cache-duration"] = "12"
        playback.open(channel)
        starts()
        run(5.0, plays = true)
        run(4.0)
        assertTrue("pause=yes" in engine.writes)
        assertEquals("no", engine.properties["pause"])
        run(8.0)
        assertEquals(2, engine.loads.size)
    }

    @Test
    fun aProviderThatRefusesVlcIsAskedOnceMoreAsAndroid() {
        playback.open(channel)
        failsWith(403)
        run(1.0)
        assertEquals(DesktopPlayback.ANDROID_UA, engine.loads.last().second["user-agent"])
        starts()
        assertEquals(DesktopPlayback.ANDROID_UA, BrowserUa.get("panel.example"))
    }

    @Test
    fun whenAndroidsIdentifierIsRefusedTooItIsForgotten() {
        playback.open(channel)
        failsWith(403)
        run(1.0)
        failsWith(403)
        assertNull(BrowserUa.get("panel.example"))
    }

    @Test
    fun aThirdPartyForbiddenIsTriedOnceAsABrowser() {
        playback.open(Title("c2", "http://cdn.example/a.m3u8", live = true))
        failsWith(403)
        run(1.0)
        assertTrue(engine.loads.last().second.getValue("user-agent").startsWith("Mozilla/5.0"))
        failsWith(403)
        assertEquals(true, playback.notice?.final)
        assertNull(BrowserUa.get("cdn.example"))
    }

    @Test
    fun tracksFollowTheSettingsAndAChoiceIsRemembered() {
        engine.properties["track-list/count"] = "3"
        fun track(i: Int, id: String, type: String, lang: String, selected: String = "no") {
            engine.properties["track-list/$i/id"] = id
            engine.properties["track-list/$i/type"] = type
            engine.properties["track-list/$i/lang"] = lang
            engine.properties["track-list/$i/selected"] = selected
        }
        track(0, "1", "audio", "eng", "yes")
        track(1, "2", "audio", "ger")
        track(2, "1", "sub", "ger")
        host.options = host.options.copy(subtitleMode = TrackLogic.SUB_ALWAYS)
        playback.open(movie)
        assertEquals("de", engine.loads.last().second["alang"])
        starts()
        assertEquals("2", engine.properties["aid"])
        assertEquals("1", engine.properties["sid"])
        playback.chooseTrack(MpvTracks.SUB, null)
        assertEquals("no", engine.properties["sid"])
        assertEquals("en" to null, host.memory["m1"])
    }

    @Test
    fun onStutterTheNextSmallerQualityIsUsed() {
        host.list = listOf(
            StreamCopy("http://panel.example/movie/u/p/1.mkv", "4K", "4K"),
            StreamCopy("http://panel.example/movie/u/p/2.mkv", "FHD", "FHD"),
        )
        playback.open(movie)
        starts(600.0, duration = 3600.0)
        run(5.0, plays = true)
        repeat(3) {
            engine.properties["paused-for-cache"] = "yes"
            run(1.0)
            engine.properties["paused-for-cache"] = "no"
            run(1.0, plays = true)
        }
        assertEquals("http://panel.example/movie/u/p/2.mkv", engine.loads.last().first)
        assertEquals("Ruckelt – wechsle auf FHD", playback.notice?.text)
    }

    @Test
    fun jumpsStayInsideTheTitleAndLiveDoesNotSeek() {
        playback.open(movie)
        starts(600.0, duration = 3600.0)
        run(1.0, plays = true)
        playback.seekTo(9_999_999)
        assertEquals(listOf("seek", "3599.000", "absolute+exact"), engine.commands.last())
        playback.open(channel)
        val before = engine.commands.size
        playback.seekTo(1_000)
        playback.setSpeed(2.0)
        assertEquals(before, engine.commands.size)
        assertEquals("1", engine.properties["speed"])
    }

    @Test
    fun aspectModesBecomeMpvProperties() {
        AspectOptions.apply(engine, 1)
        assertEquals("1.0", engine.properties["panscan"])
        AspectOptions.apply(engine, 2)
        assertEquals("no", engine.properties["keepaspect"])
        AspectOptions.apply(engine, 5)
        assertEquals("4:3", engine.properties["video-aspect-override"])
        AspectOptions.apply(engine, 3)
        assertEquals("0.202", engine.properties["video-zoom"])
    }
}
