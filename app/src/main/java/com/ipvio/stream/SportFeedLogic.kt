package com.ipvio.stream

import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.delay

/** T-517: answers that arrive close together are shown in one step. Pure logic, no Android, covered by SportFeedLogicTest. */
object SportFeedLogic {
    /** How long league answers are collected before the hub is built again. */
    const val COLLECT_MS = 200L

    /**
     * Calls [publish] once [windowMs] after a signal, for all signals that came in until then. Signals arriving while
     * [publish] runs start the next window. Ends when [signals] is closed. [signals] is a conflated channel.
     */
    suspend fun publishCollected(signals: ReceiveChannel<Unit>, windowMs: Long = COLLECT_MS, publish: () -> Unit) {
        for (s in signals) {
            delay(windowMs)
            signals.tryReceive()
            publish()
        }
    }
}
