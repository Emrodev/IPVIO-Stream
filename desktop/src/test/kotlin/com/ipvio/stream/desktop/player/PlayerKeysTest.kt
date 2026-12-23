package com.ipvio.stream.desktop.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlayerKeysTest {
    private val live = KeyState(live = true)
    private val movie = KeyState(live = false, hasDuration = true)

    private fun act(key: PlayerKey, state: KeyState, repeat: Boolean = false, digit: Int = -1) = PlayerKeys.action(key, state, repeat, digit)

    @Test
    fun arrowsOnLiveOpenTheListsAndZap() {
        assertEquals(PlayerAction.OpenChannels, act(PlayerKey.LEFT, live))
        assertEquals(PlayerAction.OpenGuide, act(PlayerKey.RIGHT, live))
        assertEquals(PlayerAction.Zap(-1), act(PlayerKey.UP, live))
        assertEquals(PlayerAction.Zap(1), act(PlayerKey.DOWN, live))
        assertEquals(PlayerAction.Zap(1), act(PlayerKey.UP, live.copy(upIsNext = true)))
        assertEquals(PlayerAction.Zap(1), act(PlayerKey.CHANNEL_UP, live.copy(controls = true)))
    }

    @Test
    fun arrowsInAMovieSeekAndShowTheControls() {
        assertEquals(PlayerAction.Seek(-1), act(PlayerKey.LEFT, movie))
        assertEquals(PlayerAction.SeekHeld(1), act(PlayerKey.RIGHT, movie, repeat = true))
        assertEquals(PlayerAction.ShowControls(true), act(PlayerKey.UP, movie))
        assertEquals(PlayerAction.ShowControls(false), act(PlayerKey.DOWN, movie))
    }

    @Test
    fun anOpenMenuKeepsItsKeys() {
        for (state in listOf(movie.copy(controls = true), movie.copy(panel = true), live.copy(guide = true), live.copy(channelList = true))) {
            assertEquals(PlayerAction.Pass, act(PlayerKey.LEFT, state))
            assertEquals(PlayerAction.Pass, act(PlayerKey.OK, state))
            assertEquals(PlayerAction.TogglePlay, act(PlayerKey.PLAY_PAUSE, state))
        }
        assertEquals(PlayerAction.Ignore, act(PlayerKey.LEFT, movie.copy(controls = true), repeat = true))
    }

    @Test
    fun digitsAreAChannelNumberOnLiveAndAJumpInAMovie() {
        assertEquals(PlayerAction.LastChannel, act(PlayerKey.DIGIT, live, digit = 0))
        assertEquals(PlayerAction.TypeDigit(1), act(PlayerKey.DIGIT, live, digit = 1))
        assertEquals(PlayerAction.TypeDigit(0), act(PlayerKey.DIGIT, live.copy(digitsTyped = true), digit = 0))
        assertEquals(PlayerAction.CommitDigits, act(PlayerKey.OK, live.copy(digitsTyped = true)))
        assertEquals(PlayerAction.JumpPercent(5), act(PlayerKey.DIGIT, movie, digit = 5))
        assertEquals(PlayerAction.Pass, act(PlayerKey.DIGIT, movie.copy(controls = true), digit = 5))
        assertEquals(PlayerAction.Pass, act(PlayerKey.DIGIT, movie.copy(hasDuration = false), digit = 5))
    }

    @Test
    fun okConfirmsASeekAndTakesTheNextCard() {
        assertEquals(PlayerAction.OkPlayPause, act(PlayerKey.OK, movie))
        assertEquals(PlayerAction.ConfirmSeek, act(PlayerKey.OK, movie.copy(seeking = true)))
        assertEquals(PlayerAction.Play, act(PlayerKey.OK, movie.copy(seekedRecently = true)))
        assertEquals(PlayerAction.NextEpisode, act(PlayerKey.OK, movie.copy(nextCard = true, seeking = true)))
        assertEquals(PlayerAction.ShowControls(false), act(PlayerKey.OK, live))
    }

    @Test
    fun mediaKeysChangeTheEpisodeAndTheArchiveShow() {
        assertEquals(PlayerAction.NextEpisode, act(PlayerKey.NEXT, movie.copy(hasNext = true)))
        assertEquals(PlayerAction.Pass, act(PlayerKey.NEXT, movie.copy(controls = true)))
        assertEquals(PlayerAction.NextShow, act(PlayerKey.NEXT, movie.copy(archive = true)))
        assertEquals(PlayerAction.PreviousShow, act(PlayerKey.PREVIOUS, movie.copy(archive = true)))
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
