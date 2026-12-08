package com.ipvio.stream

/**
 * T-099: the language versions of every movie and series that exists in more than one language ([LangMergeLogic.versions]),
 * for the current list. Built once per list in the background (MainActivity). Lists show one version per title
 * ([LangMergeLogic.merge]); the detail page and the language filter of Movies/Series reach the others through this index.
 */
object LangVersions {
    @Volatile private var index: Map<String, List<Item>> = emptyMap()
    @Volatile private var builtFor: List<Item>? = null

    /** T-161: series that share title and language with another series ([LangMergeLogic.twins]); key = mk + "|" + lang. */
    @Volatile private var twinIndex: Map<String, List<Item>> = emptyMap()

    /** T-161: database mode: the same for series opened on a detail page (read from the database, see [loadDb]). */
    private val dbTwins = java.util.concurrent.ConcurrentHashMap<String, List<Item>>()

    /**
     * T-108e (E17): database mode: the versions of titles opened on a detail page, read from the database ([loadDb]); the
     * in-memory [index] only knows the window. Small (one entry per opened title), cleared with every new list.
     */
    private val dbIndex = java.util.concurrent.ConcurrentHashMap<String, List<Item>>()

    /** T-108e (E17): reads the versions of [i] from the database in the database mode (background thread); no-op otherwise. */
    fun loadDb(c: android.content.Context, i: Item) {
        if (PlaylistStore.dbKey == null || i.kind == Kind.LIVE) return
        val cat = PlaylistStore.catalog(c) ?: return
        // T-108 (F10): a database with every language also holds the hidden ones: they are not offered
        val langs = PlaylistStore.hiddenLangs()
        // T-161: other series of the same title in the same language (one card in the lists)
        val tk = twinKey(i)
        if (i.kind == Kind.SERIES && !dbTwins.containsKey(tk)) {
            val same = runCatching { cat.sameTitle(i.mk) }.getOrNull()?.filter { it.lang == i.lang }
            if (same != null) {
                if (dbTwins.size > 300) dbTwins.clear()
                dbTwins[tk] = if (same.size > 1) same else emptyList()
            }
        }
        if (dbIndex.containsKey(i.mk)) return
        val v = runCatching { cat.versions(i.mk) }.getOrNull()?.filter { it.lang !in langs } ?: return
        if (dbIndex.size > 300) dbIndex.clear()
        dbIndex[i.mk] = if (v.map { it.lang }.distinct().size > 1) v else emptyList()
    }

    private fun versionsOf(mk: String): List<Item>? = dbIndex[mk]?.takeIf { it.isNotEmpty() } ?: index[mk]

    /** Call off the main thread. Does nothing when the index was already built for this list object. */
    fun build(all: List<Item>) {
        if (builtFor === all) return
        dbIndex.clear()
        dbTwins.clear()
        val vod = all.filter { it.kind != Kind.LIVE }
        index = LangMergeLogic.versions(vod, { it.mk }, { it.lang })
        twinIndex = LangMergeLogic.twins(vod.filter { it.kind == Kind.SERIES }, { it.mk }, { it.lang })
        builtFor = all
    }

    /** Languages preferred for the shown version: the app language. */
    fun pref(): List<String> = LangMergeLogic.pref(Lang.code())

    /** Merges the language versions of a list for display (one entry per title, see [LangMergeLogic.merge]). */
    fun merge(list: List<Item>): List<Item> = LangMergeLogic.merge(list, { it.mk }, { it.lang }, pref())

    /** The same title in the other languages (not [i]'s language), one entry per language. */
    fun others(i: Item): List<Item> = versionsOf(i.mk)?.filter { it.lang != i.lang } ?: emptyList()

    /** The version of [i] in [lang], or null when there is none. */
    fun inLang(i: Item, lang: String): Item? = if (i.lang == lang) i else versionsOf(i.mk)?.firstOrNull { it.lang == lang }

    private fun twinKey(i: Item) = i.mk + "|" + i.lang

    /**
     * T-161: the other series with [i]'s title and language (for example the same series listed in two categories), in
     * playlist order. The lists show one card; the detail page offers these under "Source".
     */
    fun twins(i: Item): List<Item> {
        if (i.kind != Kind.SERIES) return emptyList()
        val k = twinKey(i)
        val l = dbTwins[k]?.takeIf { it.isNotEmpty() } ?: twinIndex[k] ?: return emptyList()
        return l.filter { it.id != i.id }
    }

    /** Every language [i] exists in (its own when it has no other version). */
    fun langsOf(i: Item): List<String> = versionsOf(i.mk)?.map { it.lang } ?: listOf(i.lang)
}
