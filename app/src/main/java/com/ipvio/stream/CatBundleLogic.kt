package com.ipvio.stream

/**
 * Categories a provider splits only by picture quality ("PL| KANAŁY TVN PLAYER HD" and "… UHD", "PL| FILMOWE HD/RAW")
 * become one category. Pure logic; the shown name is the first one without the quality words.
 */
object CatBundleLogic {
    private val QUALITY = Regex(
        """(?i)(?<![\p{L}0-9])(8k|4k|uhd|fhd|full\s?hd|hd|sd|hq|lq|raw|vip|hevc|h\.?26[45]|\d{3,4}\s?p)(?![\p{L}0-9])"""
    )
    private val SEPARATORS = Regex("""[\s_\-–—/|:+.]+""")

    /** Name without quality words and separators at the edges; "" when nothing is left. */
    fun baseName(group: String): String =
        QUALITY.replace(LiveBundleLogic.normalizeQualityLabels(group), " ").lowercase().replace(SEPARATORS, " ").trim()

    /** The name as shown: the quality words removed, the provider's spelling kept. */
    fun display(group: String): String {
        val t = QUALITY.replace(LiveBundleLogic.normalizeQualityLabels(group), " ")
            .replace(Regex("""\s{2,}"""), " ").trim().trim('|', '/', '-', '–', ':', '+', '_', ' ')
        return t.ifBlank { group }
    }

    /**
     * Merges categories whose names match after [baseName]. Categories that stand alone keep their name unchanged, so a
     * provider that does not split by quality sees no difference.
     */
    fun merge(groups: Map<String, List<Item>>): LinkedHashMap<String, List<Item>> {
        val byBase = LinkedHashMap<String, MutableList<Map.Entry<String, List<Item>>>>()
        for (e in groups.entries) {
            val b = baseName(e.key)
            byBase.getOrPut(if (b.isEmpty()) "name:" + e.key else b) { ArrayList() }.add(e)
        }
        val out = LinkedHashMap<String, List<Item>>()
        for (g in byBase.values) {
            // Alone: the quality words are part of the only name ("PL| FILMOWE HD/RAW"), so they are dropped there too
            if (g.size == 1) { val n = display(g[0].key); out[if (n in out) g[0].key else n] = g[0].value; continue }
            val name = display(g[0].key)
            val seen = HashSet<String>()
            val items = ArrayList<Item>()
            for (e in g) for (i in e.value) if (seen.add(i.id)) items.add(i)
            out[if (name in out) g[0].key else name] = items
        }
        return out
    }
}
