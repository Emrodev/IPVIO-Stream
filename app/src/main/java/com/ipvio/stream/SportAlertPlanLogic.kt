package com.ipvio.stream

/**
 * T-513: which leagues the sports notifications ask for in one round. Pure logic, no Android imports, covered by JVM tests.
 *
 * A full round (every league that can hold one of your teams or a picked game) runs every [FULL_EVERY_MS], at once after the
 * favorites, the picked games or the day changed. The rounds between ask only for leagues with a game that runs or is about to
 * run, and again for leagues that did not answer.
 */
object SportAlertPlanLogic {
    /** Time between two full rounds. */
    const val FULL_EVERY_MS = 30 * 60_000L
    /** A league is asked from this long before the start of a game (the "plays soon" notification comes 600 s before). */
    const val BEFORE_SEC = 900L
    /** A game still not started this long after its start time counts as moved; the next full round finds it again. */
    const val AFTER_SEC = 6 * 3600L

    /** One game of your teams or one picked game: state 0 = not started, 1 = running, 2 = over; [start] in seconds. */
    class Watched(val state: Int, val start: Long)

    fun isDue(g: Watched, nowSec: Long): Boolean =
        g.state == 1 || (g.state == 0 && g.start - nowSec <= BEFORE_SEC && nowSec - g.start <= AFTER_SEC)

    /** The memory of the planner between two rounds; [L] is the league. */
    class Planner<L> {
        private var lastFullMs = 0L
        private var lastStamp: String? = null
        private val watched = HashMap<L, List<Watched>>()
        private val failed = HashSet<L>()

        /** The leagues to ask now, out of [all]; [stamp] holds everything that forces a full round when it changes. */
        fun next(all: List<L>, stamp: String, nowMs: Long): List<L> {
            if (stamp != lastStamp || nowMs < lastFullMs || nowMs - lastFullMs >= FULL_EVERY_MS) {
                lastStamp = stamp
                lastFullMs = nowMs
                watched.clear()
                failed.clear()
                return all
            }
            val nowSec = nowMs / 1000
            return all.filter { l -> l in failed || watched[l]?.any { isDue(it, nowSec) } == true }
        }

        /** The answer for [league]; [ok] = false keeps the league in the next round, an empty answer then keeps what was known. */
        fun note(league: L, games: List<Watched>, ok: Boolean) {
            if (ok) failed.remove(league) else failed.add(league)
            if (ok || games.isNotEmpty()) watched[league] = games
        }

        /** Notifications were off or nothing is watched: the next round is a full one. */
        fun reset() {
            lastStamp = null
            watched.clear()
            failed.clear()
        }
    }
}
