package com.ipvio.stream

/**
 * T-538: one refresh of the stored list that runs without the screen (the background job). It holds the load lock but is no
 * load, so when the screen needs the playlist it is stopped and the stored list is shown at once. Once it has started to
 * replace the stored files it is not stopped any more, and the screen waits for it. Pure logic, thread safe.
 *
 * @param stop ends the running work; called at most once.
 */
class BackgroundRefresh(private val stop: () -> Unit) {
    private var storing = false
    private var stopped = false

    /** The screen needs the lock. true = the refresh is stopped; false = it is storing, wait for it to end. */
    @Synchronized
    fun askToStop(): Boolean {
        if (storing) return false
        if (!stopped) {
            stopped = true
            stop()
        }
        return true
    }

    /** Called before a stored file is replaced. false = already asked to stop: replace nothing. */
    @Synchronized
    fun startStoring(): Boolean {
        if (stopped) return false
        storing = true
        return true
    }

    companion object {
        /** After the screen asked for the lock, no background refresh starts for this long, so none slips in between. */
        const val HOLD_OFF_MS = 60_000L

        fun mayStart(now: Long, holdOffUntil: Long): Boolean = now >= holdOffUntil
    }
}
