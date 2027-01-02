package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Audio and video timestamps far apart are brought together; normal streams stay as they are; nothing is dropped. */
class TsClockLogicTest {

    private val s = 1_000_000L
    private val out = ArrayList<Triple<Int, Long, String>>()
    private val clock = TsClockLogic<String> { track, t, item -> out.add(Triple(track, t, item)) }

    private fun video(t: Long, item: String = "v") = clock.offer(VIDEO, true, t, item, true)
    private fun audio(t: Long, item: String = "a", track: Int = AUDIO) = clock.offer(track, false, t, item, true)

    /** Video every 40 ms; audio frames of 40 ms arriving eight at a time, [offset] away, the first burst after [skip] frames. */
    private fun play(offset: Long, seconds: Int, skip: Int = 0) {
        for (i in 0 until seconds * 25) {
            video(i * 40_000L)
            if ((i + skip) % 8 == 7) for (k in 0 until 8) audio(offset + (i - 7 + k) * 40_000L)
        }
    }

    @Test fun normalStreamIsUntouchedAndAudioAheadOfTheVideoIsKept() {
        audio(s, "first")
        assertTrue(out.isEmpty())
        video(s + 100_000)
        audio(s + 40_000, "second")
        assertEquals(listOf("first", "v", "second"), out.map { it.third })
        assertEquals(listOf(s, s + 100_000, s + 40_000), out.map { it.second })
    }

    @Test fun brokenStreamIsHeldAndThenReleasedWithoutLoss() {
        play(171 * s, 2)
        assertTrue(out.isEmpty())
        play(171 * s, 5)
        assertTrue(clock.audioShiftUs < -170 * s)
        assertEquals(0L, clock.videoShiftUs)
        // 50 frames of the first run and 125 of the second, none lost
        assertEquals(175, out.count { it.first == VIDEO })
    }

    @Test fun correctionDoesNotDependOnWhichPacketCameFirst() {
        val shifts = (0 until 8).map { skip ->
            clock.reset()
            play(171 * s, 6, skip)
            clock.audioShiftUs
        }
        assertTrue(shifts.max() - shifts.min() <= 40_000)
    }

    @Test fun videoFarBehindTheTimelineIsMovedUp() {
        for (i in 0 until 150) {
            video(-170 * s + i * 40_000L)
            audio(i * 40_000L)
        }
        assertEquals(0L, clock.audioShiftUs)
        assertEquals(170 * s - TsClockLogic.USUAL_GAP_US, clock.videoShiftUs)
        assertEquals(clock.videoShiftUs - 170 * s, out.first().second)
    }

    @Test fun withoutBothTracksNothingIsHeld() {
        clock.offer(AUDIO, false, s, "radio", false)
        assertEquals(listOf("radio"), out.map { it.third })
    }

    @Test fun silentAudioTrackDoesNotHoldTheVideo() {
        for (i in 0..75) video(i * 40_000L)
        assertEquals(76, out.size)
    }

    @Test fun missingVideoDoesNotHoldTheAudio() {
        repeat(TsClockLogic.MAX_WAIT + 1) { audio(it * 20_000L) }
        assertEquals(TsClockLogic.MAX_WAIT + 1, out.size)
    }

    @Test fun videoThatComesAfterALongRunOfAudioIsMovedFromItsFirstFrame() {
        // 10 s of audio alone, then both, with the video stamped 800 s away
        for (i in 0 until 500) audio(i * 20_000L)
        assertEquals(500, out.size)
        for (i in 0 until 200) {
            video(800 * s + i * 40_000L)
            audio(10 * s + i * 40_000L)
        }
        assertEquals(0L, clock.audioShiftUs)
        val shownVideo = out.filter { it.first == VIDEO }.map { it.second }
        assertEquals(200, shownVideo.size)
        assertTrue(shownVideo.all { it in 9 * s..20 * s })
    }

    @Test fun secondAudioTrackWithGoodTimesKeepsThem() {
        for (i in 0 until 150) {
            video(i * 40_000L)
            audio(171 * s + i * 40_000L)
        }
        audio(6 * s, "other", OTHER)
        assertEquals(6 * s, out.last().second)
    }

    @Test fun jumpInMidStreamIsLeftToTheSpliceLogic() {
        video(s)
        audio(s)
        repeat(400) {
            video(s + it * 40_000L)
            audio(200 * s + it * 20_000L)
        }
        assertEquals(0L, clock.audioShiftUs)
        assertEquals(200 * s + 399 * 20_000L, out.last().second)
    }

    @Test fun endOfStreamReleasesWhatIsHeld() {
        video(s)
        audio(171 * s)
        clock.flush()
        assertEquals(2, out.size)
    }

    @Test fun resetStartsAfresh() {
        play(171 * s, 6)
        clock.reset()
        out.clear()
        assertEquals(0L, clock.audioShiftUs)
        audio(s)
        assertTrue(out.isEmpty())
    }

    private companion object {
        const val VIDEO = 0
        const val AUDIO = 1
        const val OTHER = 2
    }
}
