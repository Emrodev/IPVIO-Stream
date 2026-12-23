package com.ipvio.stream.desktop.player

import kotlin.math.ln

/**
 * IPVIO's aspect modes (the values of the "Picture format" menu and the stored default) as mpv properties:
 * 0 fit, 1 crop, 2 stretch, 3 zoom 115 %, 4 zoom 133 %, 5 4:3, 6 16:9, 7 original size.
 */
object AspectOptions {
    fun properties(mode: Int): List<Pair<String, String>> = listOf(
        "keepaspect" to if (mode == 2) "no" else "yes",
        "panscan" to if (mode == 1) "1.0" else "0.0",
        // mpv's zoom is a power of two
        "video-zoom" to when (mode) {
            3 -> log2Text(1.15)
            4 -> log2Text(1.33)
            else -> "0.0"
        },
        "video-aspect-override" to when (mode) {
            5 -> "4:3"
            6 -> "16:9"
            else -> "no"
        },
        "video-unscaled" to if (mode == 7) "downscale-big" else "no",
    )

    fun apply(engine: MpvEngine, mode: Int) = properties(mode).forEach { engine.setProperty(it.first, it.second) }

    private fun log2Text(factor: Double): String = (Math.round(ln(factor) / ln(2.0) * 1000) / 1000.0).toString()
}
