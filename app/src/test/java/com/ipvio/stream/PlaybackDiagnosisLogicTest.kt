package com.ipvio.stream

import androidx.media3.common.PlaybackException
import org.junit.Assert.*
import org.junit.Test

class PlaybackDiagnosisLogicTest {
    @Test fun distinguishesHdrAndUnknownMetadata() {
        val track = MediaProbeLogic.Track("video/hevc", "hvc1.2", 3840, 2160, MediaProbeLogic.TRANSFER_ST2084)
        assertEquals("Video HEVC 3840x2160 60fps 10bit PQ 25000kbps", PlaybackDiagnosisLogic.track(track, 59.94f, 25000000, 10))
        assertEquals("Audio ?", PlaybackDiagnosisLogic.track(MediaProbeLogic.Track("audio/private-secret", "test-token"), -1f, -1, -1))
        assertEquals("Video ?", PlaybackDiagnosisLogic.track(MediaProbeLogic.Track("video/private-secret", "test-token"), -1f, -1, -1))
    }

    @Test fun emptyResponseIsNotNormalCompletion() {
        assertTrue(PlaybackDiagnosisLogic.prematureEnd(false, false, false, 0, -1))
        assertFalse(PlaybackDiagnosisLogic.prematureEnd(true, false, false, 0, -1))
        assertFalse(PlaybackDiagnosisLogic.prematureEnd(false, true, false, 0, -1))
        assertFalse(PlaybackDiagnosisLogic.prematureEnd(false, false, true, 0, -1))
        assertFalse(PlaybackDiagnosisLogic.prematureEnd(false, false, false, 20, 20))
    }

    @Test fun onlyVideoFailuresCanLowerAutomaticResolution() {
        assertFalse(PlaybackDiagnosisLogic.learnVideoLimit(false, false, "4K", "FHD"))
        assertTrue(PlaybackDiagnosisLogic.learnVideoLimit(false, true, "4K", "FHD"))
        assertFalse(PlaybackDiagnosisLogic.learnVideoLimit(true, true, "4K", "HD"))
        assertFalse(PlaybackDiagnosisLogic.learnVideoLimit(false, true, "4K", "4K"))
    }

    @Test fun exceedsCapabilitiesHasAnExplanation() {
        val code = PlaybackException.ERROR_CODE_DECODING_FORMAT_EXCEEDS_CAPABILITIES
        assertEquals(code, PlaybackErrorCodes.DECODING_FORMAT_EXCEEDS_CAPABILITIES)
        assertEquals(playbackErrorText(4005, 0, false), playbackErrorText(code, 0, false))
    }
}
