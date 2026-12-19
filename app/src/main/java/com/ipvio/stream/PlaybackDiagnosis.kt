package com.ipvio.stream

import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.Tracks
import androidx.media3.exoplayer.ExoPlaybackException

internal object PlaybackDiagnosis {
    private fun describe(f: Format, support: Int): String {
        val track = MediaProbeLogic.Track(f.sampleMimeType, f.codecs, f.width, f.height,
            f.colorInfo?.colorTransfer ?: -1, f.channelCount)
        val label = when (support) {
            C.FORMAT_HANDLED -> "supported"
            C.FORMAT_EXCEEDS_CAPABILITIES -> "exceeds device limits"
            C.FORMAT_UNSUPPORTED_DRM -> "unsupported DRM"
            C.FORMAT_UNSUPPORTED_SUBTYPE -> "unsupported codec/profile"
            C.FORMAT_UNSUPPORTED_TYPE -> "unsupported type"
            else -> "unknown support"
        }
        return PlaybackDiagnosisLogic.track(track, f.frameRate, f.bitrate, f.colorInfo?.lumaBitdepth ?: -1) + " · " + label
    }

    fun failure(e: ExoPlaybackException?): String? =
        e?.rendererFormat?.let { describe(it, e.rendererFormatSupport) }

    /** Prefer the selected format. For audio-only playback also explain any rejected video track. */
    fun tracks(tracks: Tracks): List<String> = listOf(C.TRACK_TYPE_VIDEO, C.TRACK_TYPE_AUDIO).mapNotNull { type ->
        val groups = tracks.groups.filter { it.type == type }
        val group = groups.firstOrNull { it.isSelected } ?: groups.firstOrNull() ?: return@mapNotNull null
        val i = (0 until group.length).firstOrNull { group.isTrackSelected(it) }
        val index = i ?: 0
        describe(group.getTrackFormat(index), group.getTrackSupport(index)) + if (i == null) " · unselected" else ""
    }
}
