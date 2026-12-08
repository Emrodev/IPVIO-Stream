package com.ipvio.stream

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull

/**
 * heavy background work that the first screen does not need (search index, TV guide, the channel index of the
 * player) waits until the home screen shows the list for the first time, at most for a given time. On a slow box all of
 * it started while the home screen was still being built and made that build take several times longer.
 */
object StartupGate {
    private val home = CompletableDeferred<Unit>()

    /** The home screen (or the Boomer home screen) shows the list for the first time since the app started. */
    fun homeShown() {
        home.complete(Unit)
    }

    val isOpen: Boolean get() = home.isCompleted

    /** Returns once the home screen has shown the list, or after [maxMs]; at once when that already happened. */
    suspend fun awaitHome(maxMs: Long) {
        if (!home.isCompleted) withTimeoutOrNull(maxMs) { home.await() }
    }
}
