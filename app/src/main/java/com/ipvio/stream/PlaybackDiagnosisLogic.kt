package com.ipvio.stream

/** Keep diagnostics independent of titles, URLs, exception messages and arbitrary manifest metadata. */
internal object PlaybackDiagnosisLogic {
    fun track(t: MediaProbeLogic.Track, fps: Float, bitrate: Int, bits: Int): String {
        if (MediaProbeLogic.isAudio(t.mime)) {
            val codec = when (t.mime) {
                MediaProbeLogic.AUDIO_AAC, MediaProbeLogic.AUDIO_AC3, MediaProbeLogic.AUDIO_E_AC3,
                MediaProbeLogic.AUDIO_E_AC3_JOC, MediaProbeLogic.AUDIO_AC4, MediaProbeLogic.AUDIO_TRUEHD,
                MediaProbeLogic.AUDIO_DTS, MediaProbeLogic.AUDIO_DTS_HD, MediaProbeLogic.AUDIO_DTS_EXPRESS,
                MediaProbeLogic.AUDIO_DTS_X, MediaProbeLogic.AUDIO_MPEG, MediaProbeLogic.AUDIO_OPUS,
                MediaProbeLogic.AUDIO_FLAC -> MediaProbeLogic.audioCodec(t.mime)
                else -> "?"
            }
            return "Audio $codec" + if (t.channels > 0) " ${t.channels}ch" else ""
        }
        if (!MediaProbeLogic.isVideo(t.mime)) return "Other track"
        return buildString {
            append("Video ").append(MediaProbeLogic.videoCodec(t) ?: "?")
            if (t.width > 0 && t.height > 0) append(" ${t.width}x${t.height}")
            if (fps > 0) append(" ${Math.round(fps)}fps")
            if (bits > 0) append(" ${bits}bit")
            if (MediaProbeLogic.isDolbyVision(t)) append(" Dolby Vision")
            when (t.colorTransfer) {
                MediaProbeLogic.TRANSFER_ST2084 -> append(" PQ")
                MediaProbeLogic.TRANSFER_HLG -> append(" HLG")
            }
            if (bitrate > 0) append(" ${bitrate / 1000}kbps")
        }
    }

    fun prematureEnd(live: Boolean, archive: Boolean, ready: Boolean, position: Long, duration: Long) =
        !live && !archive && !ready && position <= 0 && duration <= 0

    fun learnVideoLimit(live: Boolean, videoFailure: Boolean, before: String?, after: String?) =
        !live && videoFailure && QualityLogic.rank(before) >= 4 && QualityLogic.rank(after) < 4
}
