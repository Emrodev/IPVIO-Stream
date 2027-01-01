package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** FFmpeg first for H.264: only with the option on, only for H.264. */
class H264DecoderLogicTest {

    @Test fun offChangesNothing() = assertFalse(H264DecoderLogic.preferFfmpeg(false, "video/avc"))

    @Test fun onlyH264() {
        assertTrue(H264DecoderLogic.preferFfmpeg(true, "video/avc"))
        assertFalse(H264DecoderLogic.preferFfmpeg(true, "video/hevc"))
        assertFalse(H264DecoderLogic.preferFfmpeg(true, "audio/mp4a-latm"))
    }

    @Test fun ffmpegFirstKeepsTheOrderOtherwise() = assertEquals(
        listOf("c2.ffmpeg.h264.decoder", "c2.v4l2.avc.decoder", "c2.android.avc.decoder"),
        H264DecoderLogic.ffmpegFirst(listOf("c2.v4l2.avc.decoder", "c2.android.avc.decoder", "c2.ffmpeg.h264.decoder")) { it }
    )
}
