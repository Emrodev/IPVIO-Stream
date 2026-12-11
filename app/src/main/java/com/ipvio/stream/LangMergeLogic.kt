package com.ipvio.stream

/**
 * T-099: the same movie or series in several languages is shown once. Pure logic, no Android imports, covered by JVM tests.
 *
 * Providers list a title once per audio language ("DE - Inception", "EN - Inception", "TR - Inception"). Parsing already
 * removes the tag from the title, so the versions share [Item.mk] (kind, cleaned title, year) and differ in [Item.lang].
 * Before, every language was its own card, so rows, categories and "Popular" showed the same title many times.
 *
 * Only the display is merged: every version stays in the playlist with its own id (history, progress, "My list" and
 * stored choices keep working). The other languages are reached from the detail page.
 */
object LangMergeLogic {
    /**
     * T-227a: the group a title belongs to. A title with an identity key ([idKey], e.g. "movie:238") is in the group of that key,
     * so "Der Pate" and "The Godfather" with the same TMDB id share one. A title without one is in the group of its title key
     * [key] ("mk"); when another title with the same [key] has an identity key, it joins that group, so a language version
     * without an id still merges with its siblings. Returns the group key and whether the group is identity based.
     */
    fun <T> grouper(list: List<T>, key: (T) -> String, idKey: (T) -> String?): (T) -> Pair<String, Boolean> {
        val byMk = HashMap<String, String>()
        for (x in list) idKey(x)?.let { byMk.putIfAbsent(key(x), it) }
        return { x -> idKey(x)?.let { it to true } ?: byMk[key(x)]?.let { it to true } ?: (key(x) to false) }
    }

    /**
     * Language shown for each title: the first of [pref] that has a version, otherwise the language of the first version in
     * list order. Titles that share an identity key ([idKey], T-227a) collapse to one entry, also within one language.
     * Titles known only by [key] keep every entry in the chosen language (two series with the same name, T-067), entries in
     * the other languages are left out. Order of [list] is kept. Without anything to merge the same list object is returned.
     */
    fun <T> merge(list: List<T>, key: (T) -> String, lang: (T) -> String, pref: List<String>, idKey: (T) -> String? = { null }): List<T> {
        if (list.size < 2) return list
        val group = grouper(list, key, idKey)
        val langs = HashMap<String, Any>(list.size)   // group -> language String, or LinkedHashSet of languages
        val idCount = HashMap<String, Int>()          // identity groups: entries seen
        var multi = false
        for (x in list) {
            val (k, byId) = group(x)
            val l = lang(x)
            if (byId) { val n = (idCount[k] ?: 0) + 1; idCount[k] = n; if (n == 2) multi = true }
            when (val cur = langs[k]) {
                null -> langs[k] = l
                is String -> if (cur != l) { langs[k] = linkedSetOf(cur, l); multi = true }
                is LinkedHashSet<*> -> @Suppress("UNCHECKED_CAST") (cur as LinkedHashSet<String>).add(l)
            }
        }
        if (!multi) return list   // nothing to merge: same list object, so caches keyed on it stay valid
        val chosen = HashMap<String, String>()
        for ((k, v) in langs) {
            if (v is String) { if ((idCount[k] ?: 0) > 1) chosen[k] = v; continue }
            @Suppress("UNCHECKED_CAST") val set = v as LinkedHashSet<String>
            chosen[k] = pref.firstOrNull { it in set } ?: set.first()
        }
        val taken = HashSet<String>()
        return list.filter { x ->
            val (k, byId) = group(x)
            val c = chosen[k] ?: return@filter true
            if (c != lang(x)) false else if (byId) taken.add(k) else true
        }
    }

    /**
     * Titles that exist in more than one language: group key ([grouper]) -> one entry per language (the first of each language,
     * list order). Titles in one language only are not stored (saves memory with 100,000+ titles).
     */
    fun <T> versions(list: List<T>, key: (T) -> String, lang: (T) -> String, idKey: (T) -> String? = { null }): Map<String, List<T>> {
        val group = grouper(list, key, idKey)
        val first = HashMap<String, Any>(list.size)
        for (x in list) {
            val k = group(x).first
            when (val cur = first[k]) {
                null -> first[k] = x as Any
                is ArrayList<*> -> {
                    @Suppress("UNCHECKED_CAST") val l = cur as ArrayList<T>
                    if (l.none { lang(it) == lang(x) }) l.add(x)
                }
                else -> {
                    @Suppress("UNCHECKED_CAST") val y = cur as T
                    if (lang(y) != lang(x)) first[k] = arrayListOf(y, x)
                }
            }
        }
        val out = HashMap<String, List<T>>()
        for ((k, v) in first) if (v is ArrayList<*>) @Suppress("UNCHECKED_CAST") out.put(k, v as List<T>)
        return out
    }

    /** Preferred languages for the shown version: the app language. */
    fun pref(appLang: String): List<String> = listOf(appLang)
}
