package com.ipvio.stream.desktop.download

/** Turns a media playlist of a server into one that plays from files next to it (T-486). Pure, for tests. */
object HlsCopy {
    class Part(val url: String, val file: String)
    class Plan(val playlist: String, val parts: List<Part>)

    private val uriAttr = Regex("""URI="([^"]*)"""")
    /** What ffmpeg accepts as a segment of a local playlist. */
    private val mediaExt = setOf("ts", "m4s", "mp4", "m4a", "m4v", "aac", "mp3", "ac3", "eac3", "vtt")

    fun isMaster(text: String): Boolean = text.contains("#EXT-X-STREAM-INF")

    /**
     * Null when the playlist cannot be stored: not a media playlist, still growing (no end mark, a live stream) or protected
     * in a way the player cannot open (only plain AES-128 keys work from files).
     */
    fun plan(text: String, resolve: (String) -> String): Plan? {
        val lines = text.lines().map { it.trim() }
        if (!lines.firstOrNull { it.isNotEmpty() }.orEmpty().startsWith("#EXTM3U") || isMaster(text)) return null
        if (lines.none { it == "#EXT-X-ENDLIST" }) return null
        val fmp4 = lines.any { it.startsWith("#EXT-X-MAP") }
        val names = LinkedHashMap<String, String>()
        var keys = 0
        var maps = 0
        var segments = 0

        fun extOf(url: String, fallback: String): String {
            val e = url.substringBefore('?').substringAfterLast('/').substringAfterLast('.', "").lowercase()
            return if (e in mediaExt) e else fallback
        }

        val out = ArrayList<String>()
        for (line in lines) {
            when {
                line.isEmpty() -> Unit
                line.startsWith("#EXT-X-KEY") || line.startsWith("#EXT-X-SESSION-KEY") -> {
                    val method = Regex("METHOD=([A-Z0-9-]+)").find(line)?.groupValues?.get(1)
                    if (method == "NONE") { out.add(line); continue }
                    val uri = uriAttr.find(line)?.groupValues?.get(1)
                    if (method != "AES-128" || uri == null || (line.contains("KEYFORMAT=") && !line.contains("KEYFORMAT=\"identity\""))) return null
                    val url = resolve(uri)
                    // ffmpeg opens files of a local playlist only with a media extension, also the key
                    val name = names.getOrPut(url) { "key" + (++keys) + ".ts" }
                    out.add(line.replace(uriAttr, "URI=\"$name\""))
                }
                line.startsWith("#EXT-X-MAP") -> {
                    val url = resolve(uriAttr.find(line)?.groupValues?.get(1) ?: return null)
                    val name = names.getOrPut(url) { "init" + (++maps) + "." + extOf(url, "mp4") }
                    out.add(line.replace(uriAttr, "URI=\"$name\""))
                }
                line.startsWith("#") -> out.add(line)
                else -> {
                    val url = resolve(line)
                    out.add(names.getOrPut(url) { "seg" + (++segments).toString().padStart(5, '0') + "." + extOf(url, if (fmp4) "m4s" else "ts") })
                }
            }
        }
        if (segments == 0) return null
        return Plan(out.joinToString("\n", postfix = "\n"), names.map { (url, file) -> Part(url, file) })
    }
}
