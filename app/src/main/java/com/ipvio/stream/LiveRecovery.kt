package com.ipvio.stream

internal const val LIVE_STALL_MS = 10_000L

/** Detects stalled video even when the player is ready and audio continues. */
internal class LiveVideoWatchdog {
    private var renderedFrames: Int? = null
    private var unchangedSince = 0L

    /** A null sample means playback is paused, inactive, or has no video counters. */
    fun stalled(nowMs: Long, frames: Int?): Boolean {
        if (frames == null || frames != renderedFrames) {
            renderedFrames = frames
            unchangedSince = nowMs
        }
        if (frames == null || frames <= 0 || nowMs - unchangedSince < LIVE_STALL_MS) return false
        reset()
        return true
    }

    fun reset() {
        renderedFrames = null
    }
}

internal fun liveRetryDelayMs(attempt: Int, behindLiveWindow: Boolean): Long = when {
    behindLiveWindow -> 0L
    attempt == 1 -> 250L
    attempt == 2 -> 1_000L
    else -> minOf(1_500L * (attempt - 1), 10_000L)
}
