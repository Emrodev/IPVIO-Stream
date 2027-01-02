package com.ipvio.stream

import kotlin.math.abs

/**
 * Repairs transport streams whose audio and video timestamps are far apart (pure logic, no Android).
 *
 * Seen on an IPTV channel: audio stamped 170 s ahead of the video it is sent with. The player keeps time by the audio,
 * so every video frame counted as late: a few frames per second, then a reconnect, again and again. Streams whose
 * tracks are less than [LIMIT_US] apart keep their timestamps.
 *
 * This is about a gap that is there from the start of a connection. Timestamps that jump in mid-stream are a different
 * fault and are left to [TsSpliceLogic] (T-268), which gets the times after this correction.
 *
 * Samples are held back, never dropped: until the first audio can be compared with the video, and on a broken stream
 * until [WINDOW_US] of audio has been seen, so that the correction rests on many packets and not on whichever came first.
 * The true offset cannot be read from such a stream, so lip sync on a repaired stream is approximate. [USUAL_GAP_US] is the
 * gap left between the tracks: healthy streams mostly show -0.1 to -0.25 s (28 channels of one provider), but on the one
 * live stream repaired so far that sounded late, and -0.4 s looked right.
 *
 * One instance per stream. Held samples are handed to [emit] in the order they arrived.
 */
class TsClockLogic<T>(private val emit: (track: Int, timeUs: Long, item: T) -> Unit) {
    private class Held<T>(val track: Int, val isVideo: Boolean, val timeUs: Long, val item: T)

    private val held = ArrayList<Held<T>>()

    /** Audio minus latest video, one value per audio sample of the reference track. */
    private val gaps = ArrayList<Long>()
    private var decided = false

    /** Video was very late: the audio has gone out already, so from now on only the video can still be moved. */
    private var audioReleased = false
    private var reference = NO_TRACK
    private var referenceUs = 0L
    private var firstAudioUs = 0L
    private var firstVideoUs = NONE
    private var lastVideoUs = NONE

    /** Added to every audio timestamp. */
    var audioShiftUs = 0L
        private set

    /** Added to every video timestamp. */
    var videoShiftUs = 0L
        private set

    /** [paired]: the stream has both audio and video; otherwise there is nothing to compare and nothing is held. */
    fun offer(track: Int, isVideo: Boolean, timeUs: Long, item: T, paired: Boolean) {
        if (!paired) return emit(track, timeUs, item)
        if (isVideo) {
            lastVideoUs = timeUs
            if (firstVideoUs == NONE) firstVideoUs = timeUs
        }
        if (decided) return emit(track, timeUs + shift(track, isVideo, timeUs), item)
        if (!isVideo && audioReleased) emit(track, timeUs, item) else held.add(Held(track, isVideo, timeUs, item))
        if (!isVideo && lastVideoUs != NONE) {
            if (reference == NO_TRACK) {
                reference = track
                firstAudioUs = timeUs
            }
            if (track == reference) {
                referenceUs = timeUs
                gaps.add(timeUs - lastVideoUs)
            }
        }
        val enough = when {
            gaps.isNotEmpty() -> abs(gaps[0]) <= LIMIT_US || abs(referenceUs - firstAudioUs) >= WINDOW_US || held.size >= MAX_HELD
            lastVideoUs == NONE -> false
            else -> abs(lastVideoUs - firstVideoUs) >= WINDOW_US // audio announced but not coming
        }
        if (enough) decide()
        // No video yet (some channels open with 10 s of audio alone, or never send any): the audio must not wait for it
        if (!decided && lastVideoUs == NONE && held.size > MAX_WAIT) {
            audioReleased = true
            for (h in held) emit(h.track, h.timeUs, h.item)
            held.clear()
        }
    }

    /** End of the stream: whatever is still held goes out. */
    fun flush() {
        if (held.isNotEmpty()) decide()
    }

    /** After a seek or reconnect the timeline starts afresh. Held samples belong to the old one and are forgotten. */
    fun reset() {
        held.clear()
        gaps.clear()
        decided = false
        audioReleased = false
        reference = NO_TRACK
        firstVideoUs = NONE
        lastVideoUs = NONE
        audioShiftUs = 0L
        videoShiftUs = 0L
    }

    private fun decide() {
        decided = true
        align()
        for (h in held) emit(h.track, h.timeUs + shift(h.track, h.isVideo, h.timeUs), h.item)
        held.clear()
        gaps.clear()
    }

    /** The track that lies further from the start of the timeline is moved next to the other. */
    private fun align() {
        audioShiftUs = 0L
        videoShiftUs = 0L
        if (gaps.isEmpty()) return
        val gap = gaps.sorted()[gaps.size / 2]
        if (abs(gap) <= LIMIT_US) return
        // Audio already in the player's queue cannot be moved any more
        val moveAudio = !audioReleased && abs(referenceUs) >= abs(lastVideoUs)
        if (moveAudio) audioShiftUs = USUAL_GAP_US - gap
        else videoShiftUs = gap - USUAL_GAP_US
    }

    private fun shift(track: Int, isVideo: Boolean, timeUs: Long): Long = when {
        isVideo -> videoShiftUs
        // A second audio track with sound timestamps keeps them
        track != reference && lastVideoUs != NONE && abs(timeUs - lastVideoUs) <= LIMIT_US -> 0L
        else -> audioShiftUs
    }

    companion object {
        const val LIMIT_US = 10_000_000L
        const val WINDOW_US = 3_000_000L
        const val USUAL_GAP_US = -400_000L
        const val MAX_WAIT = 300
        const val MAX_HELD = 1_000
        private const val NO_TRACK = -1
        private const val NONE = Long.MIN_VALUE
    }
}
