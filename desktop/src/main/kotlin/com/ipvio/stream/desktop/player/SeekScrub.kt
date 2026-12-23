package com.ipvio.stream.desktop.player

import com.ipvio.stream.turboLevel
import com.ipvio.stream.turboStepMs

/**
 * Seeking with the arrow keys, as PlayerScreen does it: jumps are collected and carried out after a short pause, a held
 * key gets faster.
 */
class SeekScrub(private val clock: () -> Long) {
    /** Where the seek goes to, -1 = no seek is being collected. */
    var target = -1L
        private set

    /** Where the collected seek started. */
    var start = 0L
        private set

    /** 0 to 4, how fast a held key jumps at the moment. */
    var level = 0
        private set

    private var lastStepAt = 0L
    private var lastRepeatAt = 0L
    private var holdStartedAt = 0L
    private var stepped = false

    val active: Boolean get() = target >= 0

    /** A jump was made moments ago: OK then means "keep playing", not "pause". */
    val recent: Boolean get() = stepped && clock() - lastStepAt < RECENT_MS

    /** One press: [amountMs] back ([direction] -1) or forward (1) from the position playing at [positionMs]. */
    fun step(direction: Int, positionMs: Long, durationMs: Long, amountMs: Long) {
        val base = if (active) target else positionMs
        if (!active) start = base
        var next = (base + direction * amountMs).coerceAtLeast(0L)
        if (durationMs > 0) next = next.coerceAtMost((durationMs - 1_000).coerceAtLeast(0L))
        target = next
        lastStepAt = clock()
        stepped = true
    }

    /** The key is still held; [stepMs] is the viewer's jump size. */
    fun repeat(direction: Int, positionMs: Long, durationMs: Long, stepMs: Long) {
        val now = clock()
        if (now - lastRepeatAt > NEW_HOLD_MS) {
            holdStartedAt = now
            level = 0
        }
        lastRepeatAt = now
        level = turboLevel(now - holdStartedAt)
        val gap = if (level == 0) 300L else 220L
        if (now - lastStepAt >= gap) step(direction, positionMs, durationMs, turboStepMs(level, stepMs, durationMs))
    }

    /** The collected jump once it is due, else null. */
    fun due(): Long? = if (active && clock() - lastStepAt >= COMMIT_MS) take() else null

    /** The collected jump at once (OK), null without one. */
    fun take(): Long? {
        if (!active) return null
        val result = target
        target = -1
        level = 0
        return result
    }

    fun cancel() {
        take()
    }

    companion object {
        const val COMMIT_MS = 450L
        const val RECENT_MS = 1_500L
        private const val NEW_HOLD_MS = 700L
    }
}
