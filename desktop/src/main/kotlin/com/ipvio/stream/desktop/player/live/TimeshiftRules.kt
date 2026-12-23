package com.ipvio.stream.desktop.player.live

/** The rules of `LiveTimeshift.kt` for rewinding live TV inside the buffer (T-486, W5b). Pure. */
object TimeshiftRules {
    /** "Live" is this far behind the newest data, so the player has something in reserve. */
    const val LIVE_BEHIND_MS = 2_000L

    /** A jump never lands closer to the newest data than this. */
    private const val MIN_BEHIND_MS = 1_500L

    /** A jump that would end closer to live than this goes to live. */
    private const val SNAP_MS = 3_000L

    /** A live channel runs through the buffer with "Rewind live TV" on, and always while it is recorded. */
    fun wanted(setting: Boolean, tappable: Boolean, recording: Boolean): Boolean = recording || (setting && tappable)

    /**
     * Where a jump by [deltaMs] from [positionMs] ends, in buffer time between [oldestMs] and [nowMs] (the newest data);
     * null = the live picture.
     */
    fun target(positionMs: Long, deltaMs: Long, oldestMs: Long, nowMs: Long): Long? {
        val target = (positionMs + deltaMs).coerceAtLeast(oldestMs).coerceAtMost(nowMs - MIN_BEHIND_MS)
        return if (nowMs - target < SNAP_MS) null else target
    }

    fun liveMs(oldestMs: Long, nowMs: Long): Long = (nowMs - LIVE_BEHIND_MS).coerceAtLeast(oldestMs)
}

/**
 * How much has been watched since the picture was opened. mpv's position is not used as it is: after the provider's stream
 * was reconnected its time stamps start somewhere else, so only small steps forward are counted.
 */
class PlayedClock {
    private var last = -1L
    var playedMs = 0L
        private set

    fun reset() {
        last = -1L
        playedMs = 0
    }

    fun sample(positionMs: Long) {
        val step = positionMs - last
        if (last >= 0 && step in 1..MAX_STEP_MS) playedMs += step
        last = positionMs
    }

    private companion object {
        const val MAX_STEP_MS = 5_000L
    }
}
