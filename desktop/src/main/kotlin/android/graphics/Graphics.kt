package android.graphics

object Color {
    /** `#RRGGBB` or `#AARRGGBB`; anything else throws IllegalArgumentException, as on Android (colour names are not used). */
    @JvmStatic fun parseColor(s: String): Int {
        require(s.startsWith("#") && (s.length == 7 || s.length == 9)) { "Unknown color" }
        val v = s.substring(1).toLongOrNull(16) ?: throw IllegalArgumentException("Unknown color")
        return (if (s.length == 7) v or 0xFF000000L else v).toInt()
    }
}
