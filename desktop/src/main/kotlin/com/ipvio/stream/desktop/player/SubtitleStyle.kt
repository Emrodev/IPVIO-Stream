package com.ipvio.stream.desktop.player

/**
 * IPVIO's subtitle look (Settings and the menu "Subtitle style") as mpv properties.
 * [color] and [background] are ARGB; [edge] is 0 none, 1 shadow, 2 outline.
 */
data class SubtitleStyle(val scale: Float, val color: Long, val background: Long, val edge: Int) {
    fun properties(): List<Pair<String, String>> {
        val boxed = (background ushr 24) != 0L
        return listOf(
            "sub-scale" to scale.toString(),
            "sub-color" to argb(color),
            "sub-border-style" to if (boxed) "background-box" else "outline-and-shadow",
            "sub-back-color" to argb(background),
            "sub-outline-size" to if (edge == 2) OUTLINE else "0",
            "sub-shadow-offset" to if (edge == 1) SHADOW else "0",
        )
    }

    /** mpv reads colours as #AARRGGBB. */
    private fun argb(value: Long): String = "#" + (value and 0xFFFFFFFFL).toString(16).padStart(8, '0').uppercase()

    private companion object {
        // Not measured on a PC yet
        const val OUTLINE = "1.65"
        const val SHADOW = "2"
    }
}
