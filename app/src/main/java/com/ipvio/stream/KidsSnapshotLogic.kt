package com.ipvio.stream

/**
 * T-805: the saved Kids list. The Kids screen has nothing to show until the whole playlist is read and the hub is matched,
 * so it keeps the titles it showed last time in a small file per playlist and profile and shows them in the meantime.
 * A saved list must never show a title the current settings would block: the file carries a signature of everything that
 * decides which titles are allowed, and any difference means it is not used. Without Android, covered by `KidsSnapshotLogicTest`.
 */
object KidsSnapshotLogic {
    /** Most titles of one kind that are saved. The list the screen builds afterwards has no limit. */
    const val MAX_ITEMS = 5000

    /** The list is saved this long after it last changed (genres and age ratings arrive in steps). */
    const val WRITE_DELAY_MS = 5_000L

    /** Matches [HomeSnapshotLogic.isSnapshotFile], so the file goes with its playlist and with its profile. */
    fun fileName(key: Int, profile: Int): String = "pl_" + key + "_p" + profile + ".kids"

    /**
     * The "hidden" field of the file header: one mark made from [parts]. Sets and maps count without their order, lists with
     * it. An older app finds a code it does not know and never reads these files anyway.
     */
    fun header(parts: List<Any?>): Set<String> {
        var h = -3750763034362895579L   // FNV-1a, 64 bit
        for (ch in text(parts)) h = (h xor ch.code.toLong()) * 1099511628211L
        return setOf("~kids:" + java.lang.Long.toHexString(h))
    }

    private fun text(v: Any?): String = when (v) {
        is Set<*> -> v.map { text(it) }.sorted().joinToString(",", "{", "}")
        is Map<*, *> -> v.entries.map { text(it.key) + "=" + text(it.value) }.sorted().joinToString(",", "{", "}")
        is List<*> -> v.joinToString(",", "[", "]") { text(it) }
        is String -> "\"" + v + "\""
        else -> v.toString()
    }

    /**
     * May the list just built replace the saved one (and be saved itself)? Only with the whole playlist there, the stored
     * cover data read and the matching done. Before that it is empty or partial. [windowOnly]: the load only pauses and the
     * database is not entered, so the list in memory may be just its first titles.
     */
    fun isFinal(listEmpty: Boolean, loading: Boolean, windowOnly: Boolean, indexReady: Boolean, failed: Boolean): Boolean =
        !listEmpty && !loading && !windowOnly && indexReady && !failed

    /**
     * May a title of the saved list be opened at once? A movie or channel with an address of its own, yes. A series needs its
     * episodes, and a placeholder or portal command needs the loaded list: those wait for it.
     */
    fun opensAtOnce(series: Boolean, url: String): Boolean =
        !series && (url.startsWith("http://") || url.startsWith("https://")) && !XtreamLogic.isPlaceholderUrl(url)

    /** One key per grid cell that stays with its title when other titles come in before it; a playlist can hold an id twice. */
    fun keys(ids: List<String>): List<String> {
        val seen = HashMap<String, Int>()
        return ids.map { id ->
            val n = seen.getOrDefault(id, 0)
            seen[id] = n + 1
            "$id#$n"
        }
    }
}
