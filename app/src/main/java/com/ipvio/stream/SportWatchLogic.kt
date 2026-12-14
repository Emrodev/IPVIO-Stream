package com.ipvio.stream

/**
 * T-232: holds one computed result per input signature (for example the sports channels of one live list) without ever
 * making a caller wait for another thread. Before, `SportWatch.sportChannels` filtered all live channels inside
 * `synchronized`, so the UI thread either did the filtering itself or waited for the background prewarm that held the lock
 * (ANR with 56,590 channels). No Android imports: covered by `SportWatchLogicTest`.
 */
class SigOnce<T : Any> {
    // T-278: signature and value in one reference, so a reader on another thread never pairs a new value with an old signature
    @Volatile private var entry: Pair<Int, T>? = null
    private var pending: Int? = null

    /** The result for [s], or null when it is not computed yet (or was computed for another input). */
    fun peek(s: Int): T? {
        val e = entry
        return if (e != null && e.first == s) e.second else null
    }

    /**
     * true = the caller should compute the result for [s] now; false = it is already there or another caller is computing it.
     * At most one claim per signature is open, so a background job starts only once however often the UI asks.
     */
    @Synchronized fun claim(s: Int): Boolean {
        if (peek(s) != null || pending == s) return false
        pending = s
        return true
    }

    /** Stores the result for [s] (computed outside any lock) and closes the claim for [s]. */
    @Synchronized fun publish(s: Int, v: T) {
        entry = s to v
        if (pending == s) pending = null
    }

    /** Closes the claim for [s] without a result (the computation failed); the next [claim] may try again. */
    @Synchronized fun release(s: Int) {
        if (pending == s) pending = null
    }

    companion object {
        /** Signature of a list: the same instance with the same size (as used before by `SportWatch`). */
        fun sigOf(identity: Int, size: Int): Int = identity * 31 + size
    }
}
