package com.ipvio.stream.desktop.player

import android.content.DesktopContext
import com.ipvio.stream.Episode
import com.ipvio.stream.Item
import com.ipvio.stream.Kind
import com.ipvio.stream.Panel
import com.ipvio.stream.PlayReq
import com.ipvio.stream.PlayerRecoveryLogic
import com.ipvio.stream.Profiles
import com.ipvio.stream.Variant
import com.ipvio.stream.WatchStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File

/** The player screen's state and actions on a fake mpv, with the app's real stores in the test's own folder. */
class PlayerControllerTest {
    private val engine = FakeMpvEngine()
    private val clock = FakeClock()
    private var left = 0

    @Before
    fun stores() {
        Profiles.init(DesktopContext)
    }

    private fun channel(n: Int) = Item("ctl-live-$n", Kind.LIVE, "Channel $n", null, "http://host.example/live/$n.ts", null, "News")

    private val channels = listOf(channel(1), channel(2), channel(3))

    private fun live(id: Int = 1) = controller(channels[id - 1].let { PlayReq(it.title, it.url, it.id, true, 0L) })

    private fun controller(req: PlayReq, series: Item? = null) = PlayerController(
        DesktopContext, engine, req, if (req.live) channels else emptyList(), if (req.live) channels else emptyList(), series,
        onLeave = { left++ }, clock = clock, ui = { it() }, servers = ServerOrder.None,
    ).also { it.open(req.url) }

    private fun PlayerController.run(seconds: Double) = repeat((seconds * 10).toInt()) {
        clock.advance(PlayerController.SCREEN_TICK_MS)
        tick()
    }

    private val lastLoad get() = engine.loads.last().first

    @Test
    fun zappingGoesRoundTheListAndRemembersTheLastChannel() {
        val c = live(3)
        c.zap(1)
        assertEquals(channels[0].url, c.cur.url)
        assertEquals(channels[2].id, c.lastChannelId)
        c.lastChannel()
        assertEquals(channels[2].url, c.cur.url)
        assertEquals(1 + 2, c.request)
    }

    private fun PlayerController.fails(status: Int) {
        engine.emit(MpvEvent.Log("warn", "ffmpeg", "http: HTTP error $status Nope"))
        engine.emit(MpvEvent.EndFile(EndReason.ERROR, "loading failed"))
        run(1.0)
    }

    @Test
    fun aMovieThatCannotGoOnOffersButtonsAndTriesAgainAtTheSamePlace() {
        val url = "http://host.example/movie/u/p/1.mkv"
        val c = controller(PlayReq("Film", url, "ctl-film", false, 600_000L))
        assertFalse(c.stuck)
        c.fails(404)
        assertTrue(c.stuck)
        assertEquals(listOf(PlayerRecoveryLogic.Choice.RETRY, PlayerRecoveryLogic.Choice.BACK), c.stuckChoices())
        val request = c.request
        c.choose(PlayerRecoveryLogic.Choice.RETRY)
        assertEquals(request + 1, c.request)
        assertEquals(600_000L, c.cur.startMs)
        assertFalse(c.stuck)
        // What the screen does for every new request
        c.open(url)
        assertEquals("600.000", engine.loads.last().second["start"])
        c.fails(404)
        c.controls = false
        c.choose(PlayerRecoveryLogic.Choice.BACK)
        assertEquals(1, left)
    }

    @Test
    fun aChannelWithoutAnAddressIsSilentAndLeadsBackToTheOneBefore() {
        val c = live(1)
        c.zap(1)
        c.open(channels[1].url)
        c.portalGaveNoAddress()
        assertEquals(listOf("stop"), engine.commands.last())
        assertTrue(c.stuck)
        assertEquals(
            listOf(PlayerRecoveryLogic.Choice.RETRY, PlayerRecoveryLogic.Choice.PREVIOUS_CHANNEL, PlayerRecoveryLogic.Choice.BACK),
            c.stuckChoices(),
        )
        c.choose(PlayerRecoveryLogic.Choice.PREVIOUS_CHANNEL)
        assertEquals(channels[0].url, c.cur.url)
        assertFalse(c.stuck)
    }

    @Test
    fun aTypedNumberSwitchesAfterAShortWait() {
        val c = live()
        c.controls = false
        assertTrue(c.key(PlayerKey.DIGIT, digit = 2))
        assertEquals("2", c.digits)
        c.run(2.0)
        assertEquals(channels[1].url, c.cur.url)
        assertEquals("", c.digits)
        c.typeDigit(9)
        c.commitDigits()
        assertEquals("Kein Kanal mit dieser Nummer", c.flash?.text)
    }

    @Test
    fun theBarHidesByItselfAndBackStepsOutwards() {
        val c = live()
        assertTrue(c.controls)
        c.run(30.0)
        assertFalse(c.controls)
        c.openChannels()
        c.openPanel(Panel.MENU)
        c.back()
        assertEquals(Panel.NONE, c.panel)
        assertTrue(c.showChannels)
        c.back()
        assertFalse(c.showChannels)
        assertEquals(0, left)
        c.back()
        assertEquals(1, left)
    }

    @Test
    fun aMovieSeeksAfterAPauseInTheKeysAndSavesItsPosition() {
        val c = controller(PlayReq("Film", "http://host.example/movie/7.mp4", "ctl-film", false, 60_000L))
        engine.properties["time-pos"] = "60"
        engine.properties["duration"] = "600"
        engine.emit(MpvEvent.PlaybackRestart)
        c.run(1.0)
        c.controls = false
        c.key(PlayerKey.RIGHT)
        c.key(PlayerKey.RIGHT)
        assertTrue(c.seekTarget > 60_000)
        assertTrue(engine.commands.none { it.first() == "seek" })
        val target = c.seekTarget
        c.run(0.8)
        assertEquals(listOf("seek", MpvSetup.secondsText(target), "absolute+exact"), engine.commands.last { it.first() == "seek" })
        assertEquals(-1L, c.seekTarget)
        engine.properties["time-pos"] = "120"
        c.run(1.0)
        c.close()
        val entry = WatchStore.entries.first { it.itemId == "ctl-film" }
        assertEquals(120_000L, entry.pos)
        assertEquals("Film", entry.title)
    }

    @Test
    fun theNextEpisodeFollowsTheOneThatEnded() {
        val episodes = listOf(1, 2).map { Episode(1, it, "Part $it", "http://host.example/series/$it.mp4") }
        val series = Item("ctl-series", Kind.SERIES, "Show", null, "", null, "Drama", episodes)
        val c = controller(PlayReq("Show S1E1", episodes[0].url, series.id, false, 0L, 0, 1, 1), series)
        engine.properties["time-pos"] = "599"
        engine.properties["duration"] = "600"
        engine.emit(MpvEvent.PlaybackRestart)
        c.run(1.0)
        engine.emit(MpvEvent.EndFile(EndReason.EOF, null))
        c.run(0.2)
        assertEquals(2, c.cur.episode)
        c.open(c.cur.url)
        assertEquals(episodes[1].url, lastLoad)
        assertEquals(0, left)
    }

    @Test
    fun anotherSourceContinuesAtThePosition() {
        val sources = listOf(Variant("http://host.example/a.mp4", "4K", "4K", null), Variant("http://host.example/b.mp4", "HD", "HD", null))
        val c = controller(PlayReq("Film", sources[0].url, "ctl-film2", false, 0L, alts = sources))
        engine.properties["time-pos"] = "90"
        c.run(1.0)
        c.chooseSource(sources[1].url)
        assertEquals(sources[1].url, c.cur.url)
        assertEquals(90_000L, c.cur.startMs)
        assertNull(c.message)
    }

    @Test
    fun theSleepTimerPauses() {
        val c = live()
        engine.properties["pause"] = "no"
        c.chooseSleep(1)
        c.run(15 * 60.0 + 1)
        assertEquals("yes", engine.properties["pause"])
        assertEquals(0, c.sleepIndex)
    }

    @Test
    fun aCaptionTrackAloneIsNoSubtitle() {
        val cc = MpvTrack("1", MpvTracks.SUB, null, null, "eia_608", 0, false, false)
        assertFalse(realSubtitles(listOf(cc)))
        assertTrue(realSubtitles(listOf(cc, cc.copy(id = "2", lang = "eng", codec = "subrip"))))
    }

    @Test
    fun theLibraryFolderIsUsedOnlyWhereItExists() {
        val dir = File(System.getProperty("java.io.tmpdir"), "ipvio-libs-" + System.nanoTime())
        assertNull(DesktopPlayer.libraryFolder(null, dir.path))
        File(dir, "mpv").mkdirs()
        assertEquals(File(dir, "mpv"), DesktopPlayer.libraryFolder(null, dir.path))
        assertEquals(dir, DesktopPlayer.libraryFolder(dir.path, dir.path))
        dir.deleteRecursively()
    }

    @Test
    fun subtitleStyleAsMpvProperties() {
        val p = SubtitleStyle(1.3f, 0xFFFFEB3BL, 0x99000000L, 2).properties().toMap()
        assertEquals("1.3", p["sub-scale"])
        assertEquals("#FFFFEB3B", p["sub-color"])
        assertEquals("#99000000", p["sub-back-color"])
        assertEquals("background-box", p["sub-border-style"])
        assertEquals("outline-and-shadow", SubtitleStyle(1f, -1L, 0L, 0).properties().toMap()["sub-border-style"])
    }
}
