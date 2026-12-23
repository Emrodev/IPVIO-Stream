package com.ipvio.stream

/**
 * T-489: what the player does when a stream stays stuck, and which ways out it offers once nothing more happens by itself.
 * Before, a movie that kept buffering after the last reconnect showed the loading circle for ever. Pure logic (no Android),
 * covered by PlayerRecoveryLogicTest.
 */
object PlayerRecoveryLogic {
    enum class Stall { WAIT, RECONNECT, GIVE_UP }

    /** Buttons of the message box, in their order. */
    enum class Choice { RETRY, SOURCE, PREVIOUS_CHANNEL, BACK }

    /**
     * Next step for a picture that buffers since [stalledMs] after [tries] reconnects of at most [maxTries]. Live reconnects
     * without limit. Giving up only stops the reconnects: when data arrives after all, the picture simply continues.
     */
    fun onStall(live: Boolean, stalledMs: Long, tries: Int, maxTries: Int): Stall = when {
        stalledMs <= LiveRecoverLogic.stallMs(live) -> Stall.WAIT
        live || tries < maxTries -> Stall.RECONNECT
        else -> Stall.GIVE_UP
    }

    /** [sources] = playable sources of the title including the current one; [previousChannel] = there is one to go back to. */
    fun choices(live: Boolean, sources: Int, previousChannel: Boolean): List<Choice> = buildList {
        add(Choice.RETRY)
        if (sources > 1) add(Choice.SOURCE)
        if (live && previousChannel) add(Choice.PREVIOUS_CHANNEL)
        add(Choice.BACK)
    }

    /** Where "Try again" starts: the place reached, or the planned start when nothing was played yet. Live: the live picture. */
    fun retryAt(live: Boolean, positionMs: Long, startMs: Long): Long =
        if (live) 0L else if (positionMs > 0L) positionMs else startMs.coerceAtLeast(0L)

    /**
     * Whether a Left or Right key moves between the buttons. At the two ends the key keeps its meaning in the player
     * (Live TV: channel list and TV guide).
     */
    fun movesFocus(right: Boolean, index: Int, count: Int): Boolean = if (right) index in 0 until count - 1 else index > 0
}
