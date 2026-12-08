package com.ipvio.stream

/**
 * #112 / T-158: keeps encrypted playlist lists that could not be read, so a later save never destroys the last copy,
 * and decides how a kept list comes back once it can be read again (pure, no Android).
 *
 * The kept tokens live in the existing preference `lists_enc_unreadable` of the `ipvio` file, one token per line.
 * Older versions stored a single token there; that value reads as a list of one. Tokens never contain a line break
 * (they are `v1:` + Base64 + `:` + Base64 without wrapping).
 */
object PlaylistKeepLogic {
    /** At most this many kept tokens; the oldest goes first when a new one is added. */
    const val MAX_KEPT = 5

    /** Waits between the start read attempts of the saved list (ms); a key that fails for a moment gets a second chance. */
    val START_RETRY_WAITS_MS = listOf(250L, 250L)

    fun decode(raw: String?): List<String> =
        raw?.split('\n')?.map { it.trim() }?.filter { it.isNotEmpty() }?.distinct() ?: emptyList()

    /** null = nothing kept (the preference is removed). */
    fun encode(tokens: List<String>): String? = tokens.filter { it.isNotBlank() }.distinct().takeIf { it.isNotEmpty() }?.joinToString("\n")

    /** Adds [token] at the end unless it is already kept; drops the oldest tokens beyond [max]. */
    fun add(tokens: List<String>, token: String, max: Int = MAX_KEPT): List<String> {
        if (token.isBlank() || token.contains('\n')) return tokens
        if (token in tokens) return tokens
        return (tokens + token).takeLast(max.coerceAtLeast(1))
    }

    /**
     * Whether the saved list [prev] must be kept before it is overwritten. It is kept when it is the list that could not
     * be read at start ([startToken]), even if the key works again now, or when it cannot be read now. A readable list
     * written in this session is not kept, so a playlist deleted in this session does not come back later.
     */
    fun mustKeep(prev: String?, startToken: String?, prevReadableNow: Boolean): Boolean =
        prev != null && (prev == startToken || !prevReadableNow)

    /** The entries of [recovered] whose address is not in [current] yet, in their saved order (no duplicates). */
    fun <T> missing(current: List<T>, recovered: List<T>, url: (T) -> String): List<T> {
        val have = current.mapTo(HashSet()) { url(it) }
        val out = ArrayList<T>()
        for (r in recovered) if (have.add(url(r))) out.add(r)
        return out
    }

    /** Diagnostics line after kept lists were read again (numbers only, no addresses or logins). */
    fun recoveredLine(tokens: Int, added: Int, stillKept: Int): String =
        "Saved playlist list readable again: $tokens kept list(s) read, $added playlist(s) added, $stillKept still kept"
}
