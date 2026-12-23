package com.ipvio.stream.desktop.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlayerKeysTest {
    private val live = KeyState(live = true)
    private val movie = KeyState(live = false, hasDuration = true)

    private fun act(key: PcKey, state: KeyState, repeat: Boolean = false, digit: Int = -1) = PlayerKeys.action(key, state, repeat, digit)

    @Test
    fun arrowsOnLiveOpenTheListsAndZap() {
        assertEquals(KeyAction.OpenChannels, act(PcKey.LEFT, live))
        assertEquals(KeyAction.OpenGuide, act(PcKey.RIGHT, live))
        assertEquals(KeyAction.Zap(-1), act(PcKey.UP, live))
        assertEquals(KeyAction.Zap(1), act(PcKey.DOWN, live))
        assertEquals(KeyAction.Zap(1), act(PcKey.UP, live.copy(upIsNext = true)))
        assertEquals(KeyAction.Zap(1), act(PcKey.CHANNEL_UP, live.copy(controls = true)))
    }

    @Test
    fun arrowsInAMovieSeekAndShowTheControls() {
        assertEquals(KeyAction.Seek(-1), act(PcKey.LEFT, movie))
        assertEquals(KeyAction.SeekHeld(1), act(PcKey.RIGHT, movie, repeat = true))
        assertEquals(KeyAction.ShowControls(true), act(PcKey.UP, movie))
        assertEquals(KeyAction.ShowControls(false), act(PcKey.DOWN, movie))
    }

    @Test
    fun anOpenMenuKeepsItsKeys() {
        for (state in listOf(movie.copy(controls = true), movie.copy(panel = true), live.copy(guide = true), live.copy(channelList = true))) {
            assertEquals(KeyAction.Pass, act(PcKey.LEFT, state))
            assertEquals(KeyAction.Pass, act(PcKey.OK, state))
            assertEquals(KeyAction.TogglePlay, act(PcKey.PLAY_PAUSE, state))
        }
        assertEquals(KeyAction.Ignore, act(PcKey.LEFT, movie.copy(controls = true), repeat = true))
    }

    @Test
    fun digitsAreAChannelNumberOnLiveAndAJumpInAMovie() {
        assertEquals(KeyAction.LastChannel, act(PcKey.DIGIT, live, digit = 0))
        assertEquals(KeyAction.TypeDigit(1), act(PcKey.DIGIT, live, digit = 1))
        assertEquals(KeyAction.TypeDigit(0), act(PcKey.DIGIT, live.copy(digitsTyped = true), digit = 0))
        assertEquals(KeyAction.CommitDigits, act(PcKey.OK, live.copy(digitsTyped = true)))
        assertEquals(KeyAction.JumpPercent(5), act(PcKey.DIGIT, movie, digit = 5))
        assertEquals(KeyAction.Pass, act(PcKey.DIGIT, movie.copy(controls = true), digit = 5))
        assertEquals(KeyAction.Pass, act(PcKey.DIGIT, movie.copy(hasDuration = false), digit = 5))
    }

    @Test
    fun okConfirmsASeekAndTakesTheNextCard() {
        assertEquals(KeyAction.OkPlayPause, act(PcKey.OK, movie))
        assertEquals(KeyAction.ConfirmSeek, act(PcKey.OK, movie.copy(seeking = true)))
        assertEquals(KeyAction.Play, act(PcKey.OK, movie.copy(seekedRecently = true)))
        assertEquals(KeyAction.NextEpisode, act(PcKey.OK, movie.copy(nextCard = true, seeking = true)))
        assertEquals(KeyAction.ShowControls(false), act(PcKey.OK, live))
    }

    @Test
    fun mediaKeysChangeTheEpisodeAndTheArchiveShow() {
        assertEquals(KeyAction.NextEpisode, act(PcKey.NEXT, movie.copy(hasNext = true)))
        assertEquals(KeyAction.Pass, act(PcKey.NEXT, movie.copy(controls = true)))
        assertEquals(KeyAction.NextShow, act(PcKey.NEXT, movie.copy(archive = true)))
        assertEquals(KeyAction.PreviousShow, act(PcKey.PREVIOUS, movie.copy(archive = true)))
    }

    @Test
    fun jumpsAreCollectedAndCarriedOutAfterAPause() {
        val clock = FakeClock()
        val scrub = SeekScrub(clock)
        scrub.step(1, 60_000, 3_600_000, 10_000)
        clock.advance(100)
        scrub.step(1, 60_500, 3_600_000, 10_000)
        assertEquals(80_000L, scrub.target)
        assertNull(scrub.due())
        clock.advance(SeekScrub.COMMIT_MS)
        assertEquals(80_000L, scrub.due())
        assertEquals(false, scrub.active)
        assertEquals(true, scrub.recent)
        clock.advance(SeekScrub.RECENT_MS)
        assertEquals(false, scrub.recent)
    }

    @Test
    fun aHeldArrowGetsFasterAndStaysInsideTheTitle() {
        val clock = FakeClock()
        val scrub = SeekScrub(clock)
        repeat(100) {
            clock.advance(50)
            scrub.repeat(1, 0, 3_600_000, 10_000)
        }
        assertEquals(4, scrub.level)
        assertEquals(3_599_000L, scrub.target)
        scrub.cancel()
        assertEquals(-1L, scrub.target)
    }
}
