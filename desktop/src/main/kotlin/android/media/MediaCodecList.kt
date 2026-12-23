package android.media

/**
 * The shared code asks whether the device can decode HEVC in 4K before it offers the 4K version of a film. On the desktop mpv
 * decodes, with the graphics card or on the processor, so the answer is yes. Whether a weak PC keeps up is not measured.
 */
class MediaCodecList(@Suppress("UNUSED_PARAMETER") kind: Int) {
    val codecInfos: List<MediaCodecInfo> = listOf(MediaCodecInfo("mpv", listOf("video/hevc")))
    companion object { const val REGULAR_CODECS = 0 }
}

class MediaCodecInfo internal constructor(val name: String, val supportedTypes: List<String>) {
    val isEncoder: Boolean get() = false
    val isHardwareAccelerated: Boolean get() = true
    @Suppress("UNUSED_PARAMETER") fun getCapabilitiesForType(type: String) = Capabilities
    object Capabilities { val videoCapabilities: Video? = Video }
    object Video { fun isSizeSupported(w: Int, h: Int): Boolean = w <= 8192 && h <= 8192 }
}
