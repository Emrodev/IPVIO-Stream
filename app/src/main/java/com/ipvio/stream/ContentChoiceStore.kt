package com.ipvio.stream

import android.content.Context

/**
 * T-109c: the content choice of one playlist: the categories the user left out when the playlist was added (or later changed).
 * Stored per playlist in the existing `ipvio` preferences under `pl_choice_<hash of the address>` (new keys only; nothing
 * renamed). No entry = no choice = the playlist loads as before. The pure part is in [ContentChoiceLogic].
 */
object ContentChoiceStore {
    private fun prefs(c: Context) = c.getSharedPreferences("ipvio", Context.MODE_PRIVATE)
    private fun key(url: String) = "pl_choice_" + (PlaylistLogic.normalizeUrl(url) ?: url.trim()).hashCode()

    // withMode asks for every build and cache read: decode a stored text once
    @Volatile private var memo: Pair<String, Set<String>>? = null

    /** The categories left out for [url], or null when the playlist has no choice. */
    fun get(c: Context, url: String): Set<String>? {
        val raw = prefs(c).getString(key(url), null) ?: return null
        memo?.let { if (it.first == raw) return it.second }
        val set = ContentChoiceLogic.decode(raw)
        memo = raw to set
        return set
    }

    /** Stores the choice. An empty set is a choice too ("keep everything" is stored as nothing: use [clear]). */
    fun set(c: Context, url: String, excluded: Set<String>) {
        if (excluded.isEmpty()) { clear(c, url); return }
        prefs(c).edit().putString(key(url), ContentChoiceLogic.encode(excluded)).apply()
    }

    fun clear(c: Context, url: String) { prefs(c).edit().remove(key(url)).apply() }
}
