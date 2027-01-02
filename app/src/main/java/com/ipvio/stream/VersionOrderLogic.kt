package com.ipvio.stream

/**
 * T-783: the order the user put the version tags of a movie or series in ([QualityLogic.orderVersions]). Pure logic, no
 * Android imports, covered by JVM tests.
 */
object VersionOrderLogic {
    const val UHD = "4K"
    const val FHD = "1080p"
    const val HD = "720p"
    const val SD = "SD"
    const val HEVC = "HEVC"
    const val WEB = "WEB"

    /** The order as the app picked before: by resolution. HEVC and WEB change nothing here. */
    val DEFAULT = listOf(UHD, FHD, HD, SD, HEVC, WEB)

    /** The order in use, set from the stored setting (PlaybackPrefs). */
    @Volatile var current: List<String> = DEFAULT

    private val HEVC_WORD = Regex("""(?i)(?<![\p{L}\p{N}])(hevc|[hx]\.?265)(?![\p{L}\p{N}])""")
    private val WEB_WORD = Regex("""(?i)(?<![\p{L}\p{N}])web([ ._-]?(dl|rip))?(?![\p{L}\p{N}])""")

    /** Tags of a version: exactly one resolution from [quality] (nothing known = SD), plus HEVC and WEB named in [label]. */
    fun tags(quality: String?, label: String): List<String> = listOfNotNull(
        when (quality) { "4K" -> UHD; "FHD", "2K" -> FHD; "HD" -> HD; else -> SD },
        HEVC.takeIf { HEVC_WORD.containsMatchIn(label) },
        WEB.takeIf { WEB_WORD.containsMatchIn(label) }
    )

    /** Sort key, smaller is first: the places of the tags in [order], best first; a missing tag counts as last. */
    fun key(tags: List<String>, order: List<String>): Int {
        val places = tags.map { order.indexOf(it) }.filter { it >= 0 }.sorted()
        var k = 0
        for (i in 0 until 3) k = k * (order.size + 1) + (places.getOrNull(i) ?: order.size)
        return k
    }

    /** The stored text as an order: unknown and doubled tags dropped, missing ones appended in the default order. */
    fun decode(stored: String?): List<String> =
        (stored.orEmpty().split(',').filter { it in DEFAULT } + DEFAULT).distinct()

    fun encode(order: List<String>): String = order.joinToString(",")

    /** [order] with [tag] moved to [index]. */
    fun move(order: List<String>, tag: String, index: Int): List<String> {
        if (tag !in order) return order
        val rest = order.filter { it != tag }
        val at = index.coerceIn(0, rest.size)
        return rest.subList(0, at) + tag + rest.subList(at, rest.size)
    }
}
