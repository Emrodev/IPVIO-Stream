package com.ipvio.stream

import org.json.JSONArray

/**
 * T-134: rules for reading and restoring the saved playlist list (pure, no Android).
 *
 * Right after a device start the Android Keystore is sometimes not ready, so the saved list cannot be decrypted for a
 * moment. Before T-134 the app then started with an empty list, never tried again, and a playlist added again replaced
 * the old list. These rules let [PlaylistStore] retry, keep every unreadable copy and merge it back once it can be read.
 */
object PlaylistListLogic {
    /** Pauses before the background retries after a failed decrypt (about one minute in total). */
    val RETRY_DELAYS_MS: List<Long> = listOf(1_000L, 2_000L, 3_000L, 4_000L, 5_000L, 5_000L, 10_000L, 10_000L, 20_000L)

    /** Short synchronous retries at the first read, so a keystore that is only a moment late is not reported at all. */
    const val QUICK_TRIES = 2
    const val QUICK_PAUSE_MS = 250L

    /** At most this many unreadable copies are kept; the oldest goes first. */
    const val MAX_KEPT = 5

    /**
     * Reads `[{"name":..., "url":...}, ...]` entry by entry: a damaged entry is skipped, the others stay.
     * Returns null when [json] is not a JSON array at all.
     */
    fun parse(json: String?): List<Pair<String, String>>? {
        if (json == null) return null
        val a = try { JSONArray(json) } catch (e: Exception) { return null }
        val out = ArrayList<Pair<String, String>>()
        for (i in 0 until a.length()) {
            val o = a.optJSONObject(i) ?: continue
            val url = o.optString("url", "").trim()
            if (url.isEmpty()) continue
            out.add(o.optString("name", "").trim() to url)
        }
        return out
    }

    /** Entries of [extra] whose address is not in [current] yet (order kept, no duplicates within [extra] either). */
    fun missing(current: List<String>, extra: List<Pair<String, String>>): List<Pair<String, String>> {
        val seen = HashSet(current)
        return extra.filter { seen.add(it.second) }
    }

    /** Kept unreadable copies as stored (JSON array of tokens); damaged or missing value = none. */
    fun decodeKept(s: String?): List<String> {
        if (s.isNullOrBlank()) return emptyList()
        return try {
            val a = JSONArray(s)
            (0 until a.length()).mapNotNull { a.optString(it, "").takeIf { t -> t.isNotBlank() } }
        } catch (e: Exception) { emptyList() }
    }

    fun encodeKept(tokens: List<String>): String = JSONArray(tokens).toString()

    /** Adds [token] to the kept copies (no duplicate, at most [MAX_KEPT], the oldest dropped first). */
    fun keep(kept: List<String>, token: String): List<String> {
        if (token.isBlank() || token in kept) return kept
        return (kept + token).takeLast(MAX_KEPT)
    }
}
