package com.ipvio.stream

import java.text.Normalizer

/**
 * Bundles the quality variants of one live channel ("Das Erste 8K", "Das Erste 4K", "Das Erste FHD", "Das Erste HD", "Das Erste SD")
 * into a single list row. Pure logic, no Android.
 *
 * Two channels are the same channel only if their names are equal after removing the country prefix and quality words AND they have
 * the same language tag, so "RTL" is never merged with "Super RTL" and "DE: Sport1 HD" is never merged with "TR: Sport1".
 */
object LiveBundleLogic {
    /** Quality words and resolution tags that are not part of the channel name. */
    private val QUALITY = Regex("""(?i)(?<![\p{L}0-9])(8k|4k|uhd|fhd|full\s?hd|hevc|h\.?26[45]|raw|sd|hd|\d{3,4}\s?p|\d{2}\s?fps)(?![\p{L}0-9])""")
    /** Country / language prefix such as "DE:", "|DE|", "[DE]", "DE |" or "DE -" at the start. */
    private val PREFIX = Regex("""^\s*[\[(|]?\s*[A-Za-z]{2,4}\s*[\])|]\s*|^\s*[A-Za-z]{2,4}\s*[:]\s+""")
    private val SEPARATORS = Regex("""[^\p{L}0-9]+""")
    private val EMPTY_BRACKETS = Regex("""\(\s*\)|\[\s*\]""")
    private val SPACES = Regex("""\s+""")
    private val CHANNEL_NUMBER_SPACE = Regex("""(?<=\p{L}) (?=[0-9])""")
    private val STYLED_LABEL = Regex("""(?:[48](?=[ᴷᵏ]))?[\u02B0-\u02FF\u1D2C-\u1DBF\u2070-\u209F\u00B2\u00B3\u00B9]+""")
    private val CATEGORY_LABELS = setOf("VIP", "HQ", "LQ")

    /** Recognize suffixes such as TVNᴴᴰ and TVN24 ᴿᴬᵂ without changing the provider's other text. */
    internal fun normalizeQualityLabels(title: String): String = STYLED_LABEL.replace(title) {
        val label = Normalizer.normalize(it.value, Normalizer.Form.NFKC)
        if (QUALITY.matches(label) || label.uppercase() in CATEGORY_LABELS) " $label" else it.value
    }

    fun displayName(title: String): String = QUALITY.replace(normalizeQualityLabels(title), " ").replace(EMPTY_BRACKETS, "")
        .replace(SPACES, " ").trim(' ', '|', '/', '–', '—', '-', '_', ':').ifBlank { title }

    private val RAW = Regex("""(?i)(?<![\p{L}0-9])raw(?![\p{L}0-9])""")

    private fun isRaw(title: String): Boolean = RAW.containsMatchIn(title)

    fun variantLabel(item: Item): String {
        val title = normalizeQualityLabels(item.title)
        val raw = isRawVariant(item, title)
        val label = when (resolutionRank(title) ?: if (raw) null else sourceResolution(item)) {
            8 -> "8K"
            7 -> "UHD"
            5 -> "FHD"
            4 -> "HD"
            2 -> "SD"
            else -> null
        }
        if (raw) return label?.let { "$it · RAW" } ?: "RAW"
        return label ?: item.quality ?: item.title
    }

    // A mixed "HD/RAW" group says nothing about which streams are raw. A dedicated RAW group does.
    private fun isRawVariant(item: Item, title: String): Boolean {
        if (isRaw(title) || isRaw(normalizeQualityLabels(item.quality.orEmpty()))) return true
        val group = normalizeQualityLabels(item.group)
        return isRaw(group) && resolutionRank(group) == null
    }

    private fun sourceResolution(item: Item): Int? =
        resolutionRank(normalizeQualityLabels(item.quality.orEmpty()))
            ?: resolutionRank(normalizeQualityLabels(item.group))

    /** RAW is a source type, so even a stream marked "UHD RAW" follows the regular variants. */
    fun liveRank(item: Item): Int {
        val title = normalizeQualityLabels(item.title)
        if (isRawVariant(item, title)) return 0
        return resolutionRank(title) ?: sourceResolution(item) ?: 3
    }

    /** Same grouping rules when the player needs the alternatives to a channel already on screen. */
    fun variantsOf(item: Item, channels: List<Item>): List<Item> {
        val base = baseName(item.title)
        if (base.isEmpty()) return emptyList()
        val bundle = bundle(channels.filter { baseName(it.title) == base })
        return bundle.variants.values.firstOrNull { group -> group.any { it.id == item.id } }.orEmpty()
    }

    /** Keep channel switching on the grouped list when the viewer selects another stream for one row. */
    fun withVariant(list: List<Item>, primary: Item, variant: Item): List<Item> =
        if (primary.id == variant.id) list else list.map { if (it.id == primary.id) variant else it }

    // Normalized names per title: computed once, so bundling another category (or the same one again) costs only map lookups
    private val baseCache = java.util.concurrent.ConcurrentHashMap<String, String>()

    /** Normalized channel name used as bundle key (without language). */
    fun baseName(title: String): String {
        baseCache[title]?.let { return it }
        val r = uncachedBaseName(title)
        if (baseCache.size > 200_000) baseCache.clear()
        baseCache[title] = r
        return r
    }

    internal fun uncachedBaseName(title: String): String {
        // "DE - Das Erste" only for known language codes (a plain 3-letter prefix like "ZDF - neo" is part of the name)
        // "PL VIP: Cinemax RAW", "PL | Cinemax": country code with provider words first (same rule as the display option)
        var t = LangTagLogic.stripDashTag(LangTagLogic.stripLeadingTag(normalizeQualityLabels(title)))
        PREFIX.find(t)?.let { m -> if (m.range.last + 1 < t.length) t = t.substring(m.range.last + 1) }
        t = QUALITY.replace(t, " ")
        return CHANNEL_NUMBER_SPACE.replace(t.lowercase().replace(SEPARATORS, " ").trim(), "")
    }

    private val R8K = Regex("""(?<![\p{L}0-9])(8k|4320p?)(?![\p{L}0-9])""")
    private val R4K = Regex("""(?<![\p{L}0-9])(4k|uhd|2160p?)(?![\p{L}0-9])""")
    private val RFHD = Regex("""(?<![\p{L}0-9])(fhd|full\s?hd|1080p?)(?![\p{L}0-9])""")
    private val RHD = Regex("""(?<![\p{L}0-9])(hd|720p?)(?![\p{L}0-9])""")
    private val RSD = Regex("""(?<![\p{L}0-9])(sd|480p?|576p?)(?![\p{L}0-9])""")

    /** The channel's own label takes precedence. RAW alone does not inherit a resolution from a mixed category. */
    fun rank(title: String, quality: String?): Int {
        val normalized = normalizeQualityLabels(title)
        return resolutionRank(normalized) ?: if (isRaw(normalized)) 3 else resolutionRank(quality.orEmpty()) ?: 3
    }

    private fun resolutionRank(text: String): Int? {
        val t = text.lowercase()
        return when {
            R8K.containsMatchIn(t) -> 8
            R4K.containsMatchIn(t) -> 7
            RFHD.containsMatchIn(t) -> 5
            RHD.containsMatchIn(t) -> 4
            RSD.containsMatchIn(t) -> 2
            else -> null
        }
    }

    class Result(
        /** One item per channel: the best variant, in order of first appearance. */
        val list: List<Item>,
        /** Best variant id → all variants (best first), only for channels with more than one variant. */
        val variants: Map<String, List<Item>>
    )

    // Bundling a big list (all channels) takes noticeable time: results of the last lists are kept (same list object = same result)
    private val cache = ArrayList<Pair<List<Item>, Result>>()

    @Synchronized
    fun bundle(items: List<Item>): Result {
        cache.firstOrNull { it.first === items }?.let { return it.second }
        val r = bundleNow(items)
        if (items.size > 300) { cache.add(0, items to r); while (cache.size > 6) cache.removeAt(cache.size - 1) }
        return r
    }

    private fun bundleNow(items: List<Item>): Result {
        val byBase = LinkedHashMap<String, ArrayList<Item>>()
        for (i in items) {
            val base = baseName(i.title)
            // Names that normalize to nothing stay alone
            val key = if (base.isEmpty()) "id:" + i.id else base
            byBase.getOrPut(key) { ArrayList() }.add(i)
        }
        // Same name, different language tag: separate channels ("Sport1" DE / TR). A channel without a language tag
        // ("TVN UHD" in a group without a country) joins the tagged ones when there is only one tagged language.
        val groups = ArrayList<List<Item>>(byBase.size)
        for ((k, l) in byBase) {
            if (k.startsWith("id:") || l.size == 1) { groups.add(l); continue }
            val byLang = LinkedHashMap<String, ArrayList<Item>>()
            for (i in l) byLang.getOrPut(i.lang) { ArrayList() }.add(i)
            val known = byLang.keys.count { it != LangTagLogic.UNKNOWN }
            if (byLang.size == 1 || (known == 1 && byLang.containsKey(LangTagLogic.UNKNOWN))) groups.add(l)
            else groups.addAll(byLang.values)
        }
        val out = ArrayList<Item>(groups.size)
        val variants = HashMap<String, List<Item>>()
        for (g in groups) {
            if (g.size == 1) { out.add(g[0]); continue }
            val sorted = g.map { it to liveRank(it) }.sortedByDescending { it.second }.map { it.first }
            out.add(sorted[0])
            variants[sorted[0].id] = sorted
        }
        return Result(out, variants)
    }
}
