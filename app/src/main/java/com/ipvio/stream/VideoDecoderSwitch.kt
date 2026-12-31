package com.ipvio.stream

import androidx.annotation.OptIn
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.mediacodec.MediaCodecInfo
import androidx.media3.exoplayer.mediacodec.MediaCodecSelector

/**
 * T-674 (#555): the decoder list of the main player. Normally Media3's own order; with [software] the software video decoders
 * of the device come first (the others stay behind them as a fallback). Otherwise, with "FFmpeg decoder for H.264 video"
 * on, the FFmpeg decoder comes first for H.264 ([H264DecoderLogic]). It takes effect when the decoder is made anew.
 */
@OptIn(UnstableApi::class)
class VideoDecoderSwitch : MediaCodecSelector {
    /** Written on the main thread, read on the playback thread. */
    @Volatile var software = false
    private var title: String? = null

    /** A stream of [newTitle] opens. True = software was on for another title: it is off now, the decoder has to be released. */
    fun leave(newTitle: String): Boolean {
        val changed = title != null && title != newTitle
        title = newTitle
        if (!changed || !software) return false
        software = false
        return true
    }

    override fun getDecoderInfos(mimeType: String, requiresSecureDecoder: Boolean, requiresTunnelingDecoder: Boolean): List<MediaCodecInfo> {
        val all = MediaCodecSelector.DEFAULT.getDecoderInfos(mimeType, requiresSecureDecoder, requiresTunnelingDecoder)
        return when {
            software && MimeTypes.isVideo(mimeType) -> all.sortedBy { if (it.softwareOnly) 0 else 1 }
            H264DecoderLogic.preferFfmpeg(PlaybackPrefs.ffmpegH264, mimeType) -> H264DecoderLogic.ffmpegFirst(all) { it.name }
            else -> all
        }
    }
}
