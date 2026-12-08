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
     * Language shown for each title: the first of [pref] that has a version, otherwise the language of the first version in
     * list order. Entries in that language are kept (several entries of one language stay, e.g. two series with the same
     * name), entries in the other languages of the same title are left out. Order of [list] is kept.
     */
    fun <T> merge(list: List<T>, key: (T) -> String, lang: (T) -> String, pref: List<String>): List<T> {
        if (list.size < 2) return list
        val langs = HashMap<String, Any>(list.size)
        var multi = false
        for (x in list) {
            val k = key(x)
            val l = lang(x)
            when (val cur = langs[k]) {
                null -> langs[k] = l
                is String -> if (cur != l) { langs[k] = linkedSetOf(cur, l); multi = true }
                is LinkedHashSet<*> -> @Suppress("UNCHECKED_CAST") (cur as LinkedHashSet<String>).add(l)
            }
        }
        if (!multi) return list   // nothing in several languages: same list object, so caches keyed on it stay valid
        val chosen = HashMap<String, String>()
        for ((k, v) in langs) {
            if (v !is LinkedHashSet<*>) continue
            @Suppress("UNCHECKED_CAST") val set = v as LinkedHashSet<String>
            chosen[k] = pref.firstOrNull { it in set } ?: set.first()
        }
        return list.filter { x -> chosen[key(x)]?.let { it == lang(x) } ?: true }
    }

    /**
     * Titles that exist in more than one language: key → one entry per language (the first of each language, list order).
     * Titles in one language only are not stored (saves memory with 100,000+ titles).
     */
    fun <T> versions(list: List<T>, key: (T) -> String, lang: (T) -> String): Map<String, List<T>> {
        val first = HashMap<String, Any>(list.size)
        for (x in list) {
            val k = key(x)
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

    /**
     * T-161: entries that share key and language with at least one other entry: key + "|" + language → all of them in list
     * order. The lists show the first one ([PlaylistLogic.firstPerKey]); the detail page offers the others. Groups of one
     * entry are not stored (memory).
     */
    fun <T> twins(list: List<T>, key: (T) -> String, lang: (T) -> String): Map<String, List<T>> {
        val first = HashMap<String, Any>(list.size)
        for (x in list) {
            val k = key(x) + "|" + lang(x)
            when (val cur = first[k]) {
                null -> first[k] = x as Any
                is ArrayList<*> -> @Suppress("UNCHECKED_CAST") (cur as ArrayList<T>).add(x)
                else -> @Suppress("UNCHECKED_CAST") first.put(k, arrayListOf(cur as T, x))
            }
        }
        val out = HashMap<String, List<T>>()
        for ((k, v) in first) if (v is ArrayList<*>) @Suppress("UNCHECKED_CAST") out.put(k, v as List<T>)
        return out
    }

    /**
     * T-161: names for the "Source" choice of a series from the category names of its entries; a name used more than once
     * gets its position (" · 2"), so every choice can be told apart. An empty category name becomes the position alone.
     */
    fun sourceLabels(groups: List<String>): List<String> = groups.mapIndexed { n, g ->
        val name = g.trim()
        when {
            name.isEmpty() -> "${n + 1}"
            groups.count { it.trim() == name } > 1 -> "$name · ${n + 1}"
            else -> name
        }
    }

    /** Preferred languages for the shown version: the app language. */
    fun pref(appLang: String): List<String> = listOf(appLang)
}
