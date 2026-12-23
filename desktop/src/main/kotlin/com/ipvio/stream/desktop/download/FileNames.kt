package com.ipvio.stream.desktop.download

/** File names that Windows accepts, made from titles of a provider (T-486). Pure, for tests. */
object FileNames {
    /** Long enough to recognise a title, short enough for the path limit of Windows below the download folder. */
    private const val MAX = 80
    private val forbidden = Regex("""[<>:"/\\|?*\u0000-\u001F\u007F]+""")
    private val reserved = Regex("""(?i)^(con|prn|aux|nul|com[0-9¹²³]|lpt[0-9¹²³])(\..*)?$""")

    fun safe(title: String): String {
        var s = title.replace(forbidden, " ").replace(Regex("\\s+"), " ").trim()
        if (s.length > MAX) {
            s = s.take(MAX)
            if (s.last().isHighSurrogate()) s = s.dropLast(1)
        }
        s = s.trim(' ', '.')
        if (s.isEmpty()) return "download"
        return if (reserved.matches(s)) "_$s" else s
    }

    /** The title plus a short mark of the download id, so two films of the same name keep two files. */
    fun of(title: String, id: String): String =
        safe(title) + " [" + Integer.toHexString(id.hashCode()).padStart(8, '0') + "]"

    private val videoExt = setOf("mp4", "mkv", "ts", "avi", "mov", "m4v", "mpg", "mpeg", "webm", "flv", "wmv", "mp3", "aac", "m2ts")

    /** The extension of a single file, from its address; "mp4" when the address has none that is known. */
    fun extension(url: String): String {
        val path = url.substringBefore('?').substringBefore('#')
        val e = path.substringAfterLast('/').substringAfterLast('.', "").lowercase()
        return if (e in videoExt) e else "mp4"
    }
}
