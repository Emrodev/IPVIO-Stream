/*
 * Cases ported in part from VesperTV (https://github.com/NoXqc/VesperTV): test/desktop_vod_progress_test.dart,
 * test/desktop_back_key_test.dart, test/desktop_controls_auto_hide_test.dart, test/desktop_audio_test.dart.
 * Copyright (C) 2026 VesperTV contributors. SPDX-License-Identifier: GPL-3.0-only
 */
package com.ipvio.stream.desktop.player

import com.ipvio.stream.TrackLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VodProgressTest {
    private val saved = ArrayList<Pair<Long, Long>>()
    private val keeper = ProgressKeeper { p, d -> saved.add(p to d) }

    @Test
    fun nothingIsSavedForLiveOrBeforeThePictureStarted() {
        keeper.open("live", resumable = false)
        keeper.started()
        keeper.update(60_000, 0)
        keeper.open("movie", resumable = true)
        keeper.update(5_000, 0)
        keeper.update(0, 0)
        assertTrue(saved.isEmpty())
    }

    @Test
    fun aLoadingPlayerCannotEraseTheResumePoint() {
        keeper.open("movie", resumable = true)
        keeper.started()
        keeper.update(720_000, 1_800_000)
        keeper.update(0, 0)
        assertEquals(listOf(720_000L to 1_800_000L), saved)
    }

    @Test
    fun theTickSavesOnlyWhatMovedAndAnUnknownLengthIsKept() {
        keeper.open("movie", resumable = true)
        keeper.started()
        keeper.update(10_000, -1, fromTick = true)
        keeper.update(10_000, -1, fromTick = true)
        keeper.update(10_000, -1)
        keeper.update(15_000, -1, fromTick = true)
        assertEquals(listOf(10_000L to 0L, 10_000L to 0L, 15_000L to 0L), saved)
    }

    @Test
    fun aStreamThatEndsEarlyWasCutAndIsNotFinished() {
        assertTrue(VodRules.wasCut(600_000, 3_600_000, retries = 0))
        assertFalse(VodRules.wasCut(3_550_000, 3_600_000, retries = 0))
        assertFalse(VodRules.wasCut(600_000, 0, retries = 0))
        assertFalse(VodRules.wasCut(600_000, 3_600_000, retries = VodRules.CUT_RETRIES))
    }

    @Test
    fun theEndGoesToTheNextEpisodeTheNextShowOrBack() {
        fun end(archive: Boolean = false, nextShow: Boolean = false, live: Boolean = false, next: Boolean = true, auto: Boolean = true, dismissed: Boolean = false) =
            VodRules.onEnded(archive, nextShow, live, next, auto, dismissed)
        assertEquals(VodRules.End.NEXT_EPISODE, end())
        assertEquals(VodRules.End.LEAVE, end(auto = false))
        assertEquals(VodRules.End.LEAVE, end(dismissed = true))
        assertEquals(VodRules.End.LEAVE, end(next = false))
        assertEquals(VodRules.End.NEXT_ARCHIVE_SHOW, end(archive = true, nextShow = true))
        assertEquals(VodRules.End.BACK_TO_LIVE, end(archive = true))
        assertEquals(VodRules.End.STAY, end(live = true))
    }

    @Test
    fun nearTheEndAndTheNextCard() {
        assertTrue(VodRules.nearEnd(999_500, 1_000_000, playing = true))
        assertFalse(VodRules.nearEnd(999_500, 1_000_000, playing = false))
        assertFalse(VodRules.nearEnd(500, 0, playing = true))
        assertTrue(VodRules.showNextCard(true, false, 975_000, 1_000_000, dismissed = false))
        assertFalse(VodRules.showNextCard(true, false, 960_000, 1_000_000, dismissed = false))
        assertFalse(VodRules.showNextCard(true, false, 975_000, 1_000_000, dismissed = true))
    }
}

class BackKeyRuleTest {
    @Test
    fun escAndBackspaceGoBack() {
        assertTrue(BackKeyRule.isBack(escape = true, backspace = false, inTextField = true))
        assertTrue(BackKeyRule.isBack(escape = false, backspace = true, inTextField = false))
        assertFalse(BackKeyRule.isBack(escape = false, backspace = false, inTextField = false))
    }

    @Test
    fun backspaceInATextFieldEditsAndNeverLeaves() {
        assertFalse(BackKeyRule.isBack(escape = false, backspace = true, inTextField = true))
    }

    @Test
    fun oneStepPerPressInTheOrderOfThePlayer() {
        var open = BackKeyRule.Open(true, true, true, true, true, true, true, true)
        val steps = ArrayList<BackKeyRule.Step>()
        while (true) {
            val step = BackKeyRule.step(open)
            steps.add(step)
            open = when (step) {
                BackKeyRule.Step.CANCEL_SEEK -> open.copy(seeking = false)
                BackKeyRule.Step.CLOSE_PANEL -> open.copy(panel = false)
                BackKeyRule.Step.GUIDE_BACK -> open.copy(guide = false)
                BackKeyRule.Step.CLOSE_CATEGORIES -> open.copy(categories = false)
                BackKeyRule.Step.CLOSE_CHANNELS -> open.copy(channels = false)
                BackKeyRule.Step.HIDE_CONTROLS -> open.copy(controls = false)
                BackKeyRule.Step.DISMISS_NEXT -> open.copy(nextCard = false)
                BackKeyRule.Step.BACK_TO_LIVE -> open.copy(archive = false)
                BackKeyRule.Step.LEAVE -> break
            }
        }
        assertEquals(BackKeyRule.Step.entries, steps)
    }
}

class AutoHideTest {
    private val clock = FakeClock()
    private val hide = ControlsAutoHide(clock) { 3_000 }

    private fun ControlsAutoHide.after(ms: Long, playing: Boolean = true, live: Boolean = false, obstructed: Boolean = false, visible: Boolean = true): Boolean {
        clock.advance(ms)
        return shouldHide(visible, playing, live, obstructed)
    }

    @Test
    fun theBarHidesAfterTheSetTimeWhilePlaying() {
        assertFalse(hide.after(2_900))
        assertTrue(hide.after(100))
    }

    @Test
    fun aKeyOrClickStartsTheTimeAgain() {
        assertFalse(hide.after(2_000))
        hide.touched()
        assertFalse(hide.after(2_000))
        assertTrue(hide.after(1_000))
    }

    @Test
    fun aPausedMovieKeepsTheBarAndAPausedLiveChannelDoesNot() {
        assertFalse(hide.after(10_000, playing = false))
        assertFalse(hide.after(2_000, playing = true))
        assertTrue(hide.after(1_000, playing = true))
        hide.touched()
        assertTrue(hide.after(3_000, playing = false, live = true))
    }

    @Test
    fun aHeldMouseButtonKeepsTheBar() {
        hide.pointerDown()
        assertFalse(hide.after(10_000))
        hide.pointerUp()
        assertFalse(hide.after(2_900))
        assertTrue(hide.after(100))
    }

    @Test
    fun aPanelOverThePlayerDefersHiding() {
        assertFalse(hide.after(5_000, obstructed = true))
        assertFalse(hide.after(2_900))
        assertTrue(hide.after(100))
    }

    @Test
    fun aHiddenBarForgetsHeldButtons() {
        hide.pointerDown()
        assertFalse(hide.after(100, visible = false))
        assertTrue(hide.after(3_000))
    }

    @Test
    fun theRestingMousePointerGoesAwayAndComesBackWhenMoved() {
        val pointer = PointerHide(clock)
        clock.advance(2_900)
        assertFalse(pointer.hidden(controlsVisible = false, obstructed = false))
        clock.advance(100)
        assertTrue(pointer.hidden(controlsVisible = false, obstructed = false))
        pointer.moved()
        assertFalse(pointer.hidden(controlsVisible = false, obstructed = false))
        clock.advance(10_000)
        assertFalse(pointer.hidden(controlsVisible = true, obstructed = false))
    }
}

class TrackChoiceTest {
    private fun engine(vararg tracks: Map<String, String>) = FakeMpvEngine().apply {
        properties["track-list/count"] = tracks.size.toString()
        tracks.forEachIndexed { i, t -> t.forEach { (k, v) -> properties["track-list/$i/$k"] = v } }
    }

    private val file = engine(
        mapOf("id" to "1", "type" to "video", "codec" to "hevc"),
        mapOf("id" to "1", "type" to "audio", "lang" to "eng", "codec" to "eac3", "demux-channel-count" to "6", "selected" to "yes"),
        mapOf("id" to "2", "type" to "audio", "title" to "Deutsch 5.1", "codec" to "ac3"),
        mapOf("id" to "1", "type" to "sub", "lang" to "ger"),
        mapOf("id" to "2", "type" to "sub", "lang" to "ger", "hearing-impaired" to "yes"),
    )

    @Test
    fun theLanguageComesFromTheCodeOrTheName() {
        val tracks = MpvTracks.read(file)
        assertEquals(listOf(null, "en", "de", "de", "de"), tracks.map { it.language })
        assertEquals("2", MpvTracks.pickAudio(tracks, TrackLogic.audioPrefs("de", "en", null))?.id)
        assertEquals("1", MpvTracks.pickAudio(tracks, TrackLogic.audioPrefs("fr", "en", null))?.id)
        assertNull(MpvTracks.pickAudio(tracks, listOf("fr")))
        assertEquals("en", MpvTracks.selectedAudioLanguage(tracks))
    }

    @Test
    fun theRememberedChoiceWinsOverTheSetting() {
        assertEquals(MpvTracks.SubtitlePlan(true, "de"), MpvTracks.subtitlePlan(null, TrackLogic.SUB_ALWAYS, "de"))
        assertEquals(MpvTracks.SubtitlePlan(false, "de"), MpvTracks.subtitlePlan(null, TrackLogic.SUB_FOREIGN, "de"))
        assertEquals(MpvTracks.SubtitlePlan(false, "de"), MpvTracks.subtitlePlan("en" to null, TrackLogic.SUB_ALWAYS, "de"))
        assertEquals(MpvTracks.SubtitlePlan(true, "en"), MpvTracks.subtitlePlan("en" to "en", TrackLogic.SUB_OFF, "de"))
    }

    @Test
    fun captionsOnlyWhenAsked() {
        val tracks = MpvTracks.read(file)
        assertEquals("1", MpvTracks.pickSubtitle(tracks, "de", captions = false)?.id)
        assertEquals("2", MpvTracks.pickSubtitle(tracks, "de", captions = true)?.id)
        assertNull(MpvTracks.pickSubtitle(tracks, "fr", captions = false))
    }

    @Test
    fun selectingSetsTheMpvProperty() {
        val engine = FakeMpvEngine()
        MpvTracks.select(engine, MpvTracks.SUB, null)
        MpvTracks.select(engine, MpvTracks.AUDIO, MpvTrack("3", MpvTracks.AUDIO))
        assertEquals(listOf("sid=no", "aid=3"), engine.writes)
    }

    @Test
    fun whatIsRememberedAfterAChoiceByHand() {
        assertEquals("en" to null, MpvTracks.remembered(MpvTracks.read(file)))
    }

    @Test
    fun labelsNameTrackAndChannels() {
        val tracks = MpvTracks.read(file)
        assertTrue(MpvTracks.label(tracks[1], 1).endsWith(" · 5.1"))
        assertEquals("Deutsch 5.1", MpvTracks.label(tracks[2], 2))
        assertEquals("Spur 4", MpvTracks.label(MpvTrack("4", MpvTracks.AUDIO), 4))
    }

    @Test
    fun thePictureLineUsesIpviosNames() {
        val engine = FakeMpvEngine().apply {
            properties["video-params/w"] = "1920"
            properties["video-params/h"] = "800"
            properties["video-format"] = "h264"
            properties["container-fps"] = "23.976"
            properties["audio-codec-name"] = "eac3"
            properties["audio-params/channel-count"] = "6"
        }
        val info = PictureInfo.read(engine)!!
        assertEquals("1920×800  ·  FHD · H.264 · 24 fps · E-AC-3 5.1", info.line)
        assertEquals(listOf("FHD", "H.264", "5.1"), info.badges)
        assertNull(PictureInfo.read(FakeMpvEngine()))
    }
}
