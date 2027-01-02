package com.ipvio.stream

import com.ipvio.stream.PlaybackCheckLogic.Cause
import com.ipvio.stream.PlaybackCheckLogic.Earlier
import com.ipvio.stream.PlaybackCheckLogic.Reason
import com.ipvio.stream.PlaybackCheckLogic.Seen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-784: cause and reasons of the playback check, what one run collects, and its texts. */
class PlaybackCheckLogicTest {
    private val minute = Seen(playMs = 60_000L)
    private val stutter = Seen(playMs = 50_000L, waits = 3, waitMs = 10_000L)
    private fun cause(s: Seen) = PlaybackCheckLogic.judge(s).cause
    private fun reasons(s: Seen) = PlaybackCheckLogic.judge(s).reasons

    @Test fun smoothMinuteIsNoProblemAndAPausedOneNoResult() {
        assertEquals(Cause.NONE, cause(minute))
        assertEquals(Cause.NONE, cause(minute.copy(dropped = 59)))
        assertEquals(Cause.TOO_SHORT, cause(Seen()))
        assertEquals(Cause.TOO_SHORT, cause(Seen(playMs = PlaybackCheckLogic.MIN_WATCH_MS - 1)))
    }

    @Test fun refusalsAndEndsComeFromTheProvider() {
        for (s in listOf(stutter.copy(http = 403), stutter.copy(http = 503), stutter.copy(limited = true), stutter.copy(ends = 2)))
            assertEquals(Cause.PROVIDER, cause(s))
        assertTrue(Reason.REFUSED in reasons(stutter.copy(http = 403)))
    }

    @Test fun offlineIsTheInternetEvenWithErrors() {
        assertEquals(Cause.INTERNET, cause(stutter.copy(offline = true, broken = 2)))
    }

    @Test fun droppedFramesFrozenPictureAndDecoderAreTheDevice() {
        assertEquals(Cause.PLAYER, cause(minute.copy(dropped = 60)))
        assertEquals(Cause.PLAYER, cause(minute.copy(frozen = 1)))
        assertEquals(Cause.PLAYER, cause(Seen(decoder = 1)))
        // an empty buffer again and again is not explained by a slow device
        assertEquals(Cause.NETWORK, cause(stutter.copy(dropped = 200)))
        assertTrue(Reason.DROPPED in reasons(stutter.copy(dropped = 200)))
    }

    @Test fun aFewDroppedFramesInTheFirstSecondsDoNotCount() {
        assertFalse(Reason.DROPPED in reasons(Seen(playMs = 1_000L, dropped = 5)))
    }

    @Test fun anEmptyBufferAloneDoesNotNameOneSide() {
        assertEquals(Cause.NETWORK, cause(stutter))
        assertEquals(listOf(Reason.WAITING), reasons(stutter))
        assertEquals("never went on", Cause.NETWORK, cause(Seen(waits = 1, waitMs = 60_000L)))
        assertEquals(Cause.NETWORK, cause(Seen(broken = 1)))
    }

    @Test fun earlierPlaybacksTellProviderAndInternetApart() {
        assertEquals(Cause.PROVIDER, cause(stutter.copy(earlier = Earlier(smooth = 2))))
        assertEquals(Cause.INTERNET, cause(stutter.copy(earlier = Earlier(trouble = 1, otherTrouble = 1))))
        assertEquals(Cause.NETWORK, cause(stutter.copy(earlier = Earlier(trouble = 2))))
        assertEquals(Cause.NETWORK, cause(stutter.copy(earlier = Earlier(smooth = 2, trouble = 1))))
        assertEquals("without trouble now they say nothing", Cause.NONE, cause(minute.copy(earlier = Earlier(trouble = 3))))
    }

    @Test fun aDownloadNeverBlamesProviderOrInternet() {
        assertEquals(Cause.PLAYER, cause(stutter.copy(local = true, offline = true, earlier = Earlier(smooth = 2))))
        assertEquals(Cause.NONE, cause(minute.copy(local = true, offline = true)))
    }

    private fun stat(host: Boolean?, rebuffers: Int, endedAt: Long, dropped: Int = 0) =
        PlaybackSummaryLogic.Stat(true, host, 60_000L, 500L, rebuffers, rebuffers * 1_000L, dropped, 0, 25f, null, null, 0, endedAt)

    @Test fun onlyRecentPlaybacksCount() {
        val now = 10_000_000L
        val e = PlaybackCheckLogic.earlier(
            listOf(
                stat(true, 0, now - 1_000L), stat(true, 0, now - 1_000L, dropped = 500), stat(true, 5, now - 2_000L), stat(false, 5, now - 3_000L),
                stat(false, 0, now - 3_000L), stat(true, 5, now - PlaybackCheckLogic.EARLIER_MS - 1), stat(true, 5, 0L), stat(null, 5, now)
            ), now
        )
        assertEquals(Earlier(smooth = 2, trouble = 1, otherTrouble = 1), e)
    }

    private val none = Earlier()

    @Test fun runCountsPlayingAndWaiting() {
        val run = PlaybackCheckRun(1_000L)
        run.state(ready = true, buffering = false, wants = true, now = 1_000L)
        run.state(ready = false, buffering = true, wants = true, now = 11_000L)
        run.look(offline = false, limited = false, now = 12_000L)
        run.state(ready = true, buffering = false, wants = true, now = 14_000L)
        val s = run.result(false, none, 20_000L)
        assertEquals(16_000L, s.playMs); assertEquals(1, s.waits); assertEquals(3_000L, s.waitMs)
    }

    @Test fun runOpenedDuringAStallCountsIt() {
        val run = PlaybackCheckRun(0L)
        run.state(ready = false, buffering = true, wants = true, now = 0L)
        val s = run.result(false, none, 60_000L)
        assertEquals(1, s.waits); assertEquals(60_000L, s.waitMs); assertEquals(0L, s.playMs)
    }

    @Test fun jumpsAndPausesAreNoInterruption() {
        val run = PlaybackCheckRun(0L)
        run.state(ready = true, buffering = false, wants = true, now = 0L)
        run.seek(10_000L)
        run.state(ready = false, buffering = true, wants = true, now = 10_100L)
        run.state(ready = true, buffering = false, wants = true, now = 12_000L)
        run.state(ready = true, buffering = false, wants = false, now = 20_000L)
        run.state(ready = false, buffering = true, wants = false, now = 30_000L)
        assertEquals(0, run.result(false, none, 40_000L).waits)
    }

    @Test fun runSortsErrors() {
        val run = PlaybackCheckRun(0L)
        run.error(http = 0, decoder = false); run.error(http = 404, decoder = false); run.error(http = 0, decoder = true)
        run.look(offline = true, limited = true, now = 1L); run.look(offline = false, limited = false, now = 2L)
        val s = run.result(false, none, 3L)
        assertEquals(1, s.broken); assertEquals(404, s.http); assertEquals(1, s.decoder)
        assertTrue(s.offline && s.limited)
    }

    @Test fun everyTextIsInTheDictionaryInAllLanguages() {
        val rows = DictT784.lineSequence().filter { it.isNotBlank() }.map { it.split("¦") }.toList()
        rows.forEach { r -> assertEquals(r[0], I18nCore.CODES.size, r.size); assertTrue(r[0], r.all { it.isNotBlank() }) }
        val keys = rows.map { it[0] }
        assertEquals("twice", keys.size, keys.toSet().size)
        for (c in Cause.entries) { assertTrue(PlaybackCheckLogic.title(c) in keys); assertTrue(PlaybackCheckLogic.tip(c) in keys) }
        for (r in Reason.entries) assertTrue(PlaybackCheckLogic.line(r, minute).first in keys)
        assertEquals("3 · 10 s", PlaybackCheckLogic.line(Reason.WAITING, stutter).second)
    }

    @Test fun theMenuOfferIsInFilmsAndLive() {
        val live = PlayerMenuLogic.live(subtitles = false, quality = false, lastChannel = false, seekable = false, speed = false)
        for (rows in listOf(live, PlayerMenuLogic.film(false), PlayerMenuLogic.film(true)))
            assertEquals(rows.indexOf(PlayerMenuLogic.TECH) + 1, rows.indexOf(PlayerMenuLogic.CHECK))
        assertFalse(PlayerMenuLogic.isSwitch(PlayerMenuLogic.CHECK))
    }
}
