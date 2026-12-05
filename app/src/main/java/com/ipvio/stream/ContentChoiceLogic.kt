package com.ipvio.stream

import java.net.URLDecoder
import java.net.URLEncoder
import java.text.Normalizer

/**
 * Pure logic of the content choice (T-109a, plan docs/tasks/T-109-playlist-setup-choice.md): folders of category names,
 * the search key, the selection model and the stored form of a choice. No Android, testable on the JVM.
 */
object ContentChoiceLogic {

    /** A folder of categories: its label and the category names inside (in playlist order). */
    data class Folder(val label: String, val members: List<String>)

    /**
     * Folders by common beginning. First the prefix before a separator ("4K| SPORTS", "NETFLIX - MOVIES", see
     * [GroupPatternLogic]); then the first word when at least two categories share it ("NETFLIX MOVIES", "NETFLIX SERIES").
     * A folder needs at least [minSize] categories; the rest are returned as single rows.
     */
    fun folders(names: List<String>, minSize: Int = 2): Pair<List<Folder>, List<String>> {
        val byLabel = LinkedHashMap<String, MutableList<String>>()
        val single = ArrayList<String>()
        for (n in names) {
            val label = GroupPatternLogic.split(n)?.prefix ?: firstWord(n)
            if (label == null) single.add(n) else byLabel.getOrPut(label) { ArrayList() }.add(n)
        }
        val folders = ArrayList<Folder>()
        for ((label, members) in byLabel) {
            if (members.size >= minSize) folders.add(Folder(label, members)) else single.addAll(members)
        }
        // Folders by size, largest first; the order of the single rows stays the playlist order
        folders.sortByDescending { it.members.size }
        val order = names.withIndex().associate { it.value to it.index }
        single.sortBy { order[it] ?: Int.MAX_VALUE }
        return folders to single
    }

    /** The first word of a name when it is a plain word ("4K|" and "24/7:" give "4K" and "24/7"), otherwise null. */
    private fun firstWord(name: String): String? {
        val w = name.trim().substringBefore(' ').trimEnd('|', ':', '-', '–').uppercase()
        if (w.length < 2 || !w.all { it.isLetterOrDigit() || it == '/' }) return null
        return w
    }

    /** Search key: lower case, no accents, single spaces. "Kinder" and "kínder" give the same key. */
    fun searchKey(s: String): String {
        val plain = Normalizer.normalize(s, Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "")
        return plain.lowercase().trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.joinToString(" ")
    }

    /** True when every word of [query] is part of the search key of [name]. An empty query matches everything. */
    fun matches(name: String, query: String): Boolean {
        val q = searchKey(query)
        if (q.isEmpty()) return true
        val key = searchKey(name)
        return q.split(' ').all { key.contains(it) }
    }

    /** Folder state from the members' selection. */
    enum class State { ALL, SOME, NONE }

    fun folderState(members: List<String>, kept: (String) -> Boolean): State {
        val n = members.count(kept)
        return when {
            n == 0 -> State.NONE
            n == members.size -> State.ALL
            else -> State.SOME
        }
    }

    /**
     * The selection: the categories the user dropped ([excluded]). Everything else is kept (plan decision 3: unknown
     * categories are kept by default). Select all / none act on what is visible ([visible]).
     */
    class Selection(excluded: Set<String> = emptySet()) {
        private val dropped = HashSet(excluded)
        fun isKept(name: String): Boolean = name !in dropped
        fun toggle(name: String) { if (!dropped.remove(name)) dropped.add(name) }
        fun selectAll(visible: List<String>) { visible.forEach { dropped.remove(it) } }
        fun selectNone(visible: List<String>) { dropped.addAll(visible) }
        fun excluded(): Set<String> = HashSet(dropped)
        fun keptCount(all: List<String>): Int = all.count { it !in dropped }
    }

    /** Stored form of the dropped categories: URL-encoded, comma separated (names may contain commas). */
    fun encode(excluded: Set<String>): String =
        excluded.sorted().joinToString(",") { URLEncoder.encode(it, "UTF-8") }

    fun decode(s: String?): Set<String> =
        (s ?: "").split(",").filter { it.isNotEmpty() }.map { URLDecoder.decode(it, "UTF-8") }.toSet()
}
