package com.ipvio.stream

import android.util.Log
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.DataReader
import androidx.media3.common.util.ParsableByteArray
import androidx.media3.common.util.UnstableApi
import androidx.media3.extractor.Extractor
import androidx.media3.extractor.ExtractorInput
import androidx.media3.extractor.ExtractorOutput
import androidx.media3.extractor.PositionHolder
import androidx.media3.extractor.TrackOutput

/**
 * Transport stream extractor with [TsClockLogic] between it and the player; everything else is passed through.
 *
 * Holding a sample back copies nothing: its bytes go into the player's queue at once, only the call that completes the
 * sample comes later and says how many bytes have followed since.
 */
@OptIn(UnstableApi::class)
class TsAvSyncExtractor(private val delegate: Extractor) : Extractor {
    private class Pending(val flags: Int, val size: Int, val end: Long, val cryptoData: TrackOutput.CryptoData?)

    private val tracks = ArrayList<Track>()
    private var hasVideo = false
    private var hasAudio = false
    private val clock = TsClockLogic<Pending> { track, timeUs, p -> tracks[track].commit(timeUs, p) }
    private var audioShift = 0L
    private var videoShift = 0L

    override fun sniff(input: ExtractorInput): Boolean = delegate.sniff(input)

    override fun init(output: ExtractorOutput) {
        delegate.init(object : ExtractorOutput by output {
            override fun track(id: Int, type: Int): TrackOutput {
                val out = output.track(id, type)
                if (type != C.TRACK_TYPE_VIDEO && type != C.TRACK_TYPE_AUDIO) return out
                if (type == C.TRACK_TYPE_VIDEO) hasVideo = true else hasAudio = true
                return Track(out, tracks.size, type == C.TRACK_TYPE_VIDEO).also { tracks.add(it) }
            }
        })
    }

    private inner class Track(private val out: TrackOutput, private val key: Int, private val isVideo: Boolean) : TrackOutput by out {
        /** Bytes put into the queue so far. */
        private var written = 0L

        override fun durationUs(durationUs: Long) = out.durationUs(durationUs)

        override fun sampleData(input: DataReader, length: Int, allowEndOfInput: Boolean): Int =
            sampleData(input, length, allowEndOfInput, TrackOutput.SAMPLE_DATA_PART_MAIN)

        override fun sampleData(data: ParsableByteArray, length: Int) = sampleData(data, length, TrackOutput.SAMPLE_DATA_PART_MAIN)

        override fun sampleData(input: DataReader, length: Int, allowEndOfInput: Boolean, sampleDataPart: Int): Int {
            val n = out.sampleData(input, length, allowEndOfInput, sampleDataPart)
            if (n > 0) written += n
            return n
        }

        override fun sampleData(data: ParsableByteArray, length: Int, sampleDataPart: Int) {
            out.sampleData(data, length, sampleDataPart)
            written += length
        }

        override fun sampleMetadata(timeUs: Long, flags: Int, size: Int, offset: Int, cryptoData: TrackOutput.CryptoData?) {
            clock.offer(key, isVideo, timeUs, Pending(flags, size, written - offset, cryptoData), hasVideo && hasAudio)
        }

        fun commit(timeUs: Long, p: Pending) {
            if (clock.audioShiftUs != audioShift || clock.videoShiftUs != videoShift) {
                audioShift = clock.audioShiftUs
                videoShift = clock.videoShiftUs
                val line = "TS: audio and video timestamps far apart, moved audio by ${audioShift / 1000} ms, video by ${videoShift / 1000} ms"
                Log.i("IPVIO-AVSYNC", line)
                Diag.note(line)
            }
            out.sampleMetadata(timeUs, p.flags, p.size, (written - p.end).toInt(), p.cryptoData)
        }
    }

    override fun read(input: ExtractorInput, seekPosition: PositionHolder): Int {
        val result = delegate.read(input, seekPosition)
        if (result == Extractor.RESULT_END_OF_INPUT) clock.flush()
        return result
    }

    override fun seek(position: Long, timeUs: Long) {
        clock.reset()
        delegate.seek(position, timeUs)
    }

    override fun release() = delegate.release()

    override fun getUnderlyingImplementation(): Extractor = delegate.underlyingImplementation
}
