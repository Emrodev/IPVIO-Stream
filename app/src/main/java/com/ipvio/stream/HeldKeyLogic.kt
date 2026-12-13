package com.ipvio.stream

/**
 * T-265 (R4): held D-pad keys. Decides which key-down events are repeats of a held key and which of them are let through,
 * so a held Up/Down/Left/Right moves the focus at a steady rate instead of once per remote event.
 *
 * The idea is taken from VesperTV's `lib/services/held_key_swallow.dart` (GPL-3.0-only); the rules are re-implemented for the
 * Compose key handlers and no code is copied. Rules:
 * - a key-down with a repeat count above 0 is a repeat of a held key;
 * - a key-down within [REPEAT_GAP_MS] of the key-up of the same key is a repeat too: some remotes send a held key as new
 *   presses with no pause between them;
 * - a repeat is let through only if the last let-through press of that key is at least [STEP_MS] old; the others are
 *   swallowed (the caller returns "handled" and the focus does not move);
 * - a press that is not a repeat is never swallowed, so a single press always moves the focus; each key has its own timing.
 *
 * Callers handle their action keys (e.g. Left = back to the category) before asking this object, so an action is never
 * lost to the throttle. Pure Kotlin, no Android imports: tested by `HeldKeyLogicTest`.
 */
object HeldKeyLogic {
    /** A key-up followed this soon by a key-down of the same key is the remote repeating it, not the viewer pressing again. */
    const val REPEAT_GAP_MS = 90L

    /** Least time between two let-through repeats of one key: at most about nine steps per second while a key is held. */
    const val STEP_MS = 110L

    /** Android key codes of the D-pad arrows: up, down, left, right. */
    fun isDpad(keyCode: Int): Boolean = keyCode in 19..22

    /** One tracker per list or row: the last let-through press and the last release of each key code. */
    class Tracker {
        private val lastPassed = HashMap<Int, Long>()
        private val lastUp = HashMap<Int, Long>()

        /** A key-up of [keyCode] at [nowMs]: starts the repeat gap for a new press of the same key. */
        fun release(keyCode: Int, nowMs: Long) {
            lastUp[keyCode] = nowMs
        }

        /**
         * A key-down of [keyCode] at [nowMs] with the platform's [repeatCount].
         * Returns true when the press is a throttled repeat (swallow it), false when it is let through.
         */
        fun press(keyCode: Int, repeatCount: Int, nowMs: Long): Boolean {
            val upAt = lastUp[keyCode]
            val isRepeat = repeatCount > 0 || (upAt != null && nowMs - upAt < REPEAT_GAP_MS)
            val passedAt = lastPassed[keyCode]
            if (isRepeat && passedAt != null && nowMs - passedAt < STEP_MS) return true
            lastPassed[keyCode] = nowMs
            return false
        }
    }
}
