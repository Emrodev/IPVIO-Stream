package com.ipvio.stream

/**
 * Decoder order for H.264 (pure logic, no Android).
 *
 * On a Raspberry Pi 4 (measured) the V4L2 hardware decoder and Android's own software decoder showed no or very few
 * frames on several IPTV channels (1080i field pictures, 720p at 50 fps), while the ROM's FFmpeg decoder played them
 * smoothly. With the option on, [VideoDecoderSwitch] asks for the FFmpeg decoder first.
 */
object H264DecoderLogic {
    private const val MIME_AVC = "video/avc"

    /** True when the user switched the option on and the decoders asked for are those for H.264. */
    fun preferFfmpeg(enabled: Boolean, mimeType: String): Boolean = enabled && mimeType == MIME_AVC

    /** FFmpeg decoders first; the order inside each group stays as the platform gave it. */
    fun <T> ffmpegFirst(decoders: List<T>, name: (T) -> String): List<T> {
        val (ffmpeg, others) = decoders.partition { name(it).contains("ffmpeg", ignoreCase = true) }
        return ffmpeg + others
    }
}
