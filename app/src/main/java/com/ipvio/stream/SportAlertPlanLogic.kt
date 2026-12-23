package com.ipvio.stream

/**
 * T-513: which leagues the sports notifications ask for in one round. Pure logic, no Android imports, covered by JVM tests.
 *
 * A full round (every league that can hold one of your teams or a picked game) runs every [FULL_EVERY_MS], at once after the
 * favorites, the picked games or the day changed. In between, a league with a game that runs or is about to run is asked in
 * every round, a league with another unfinished game of yours every [WAITING_EVERY_MS] (it may be moved), and a league that did
 * not answer in every round.
 */
object SportAlertPlanLogic {
    /** Time between two full rounds. */
    const val FULL_EVERY_MS = 30 * 60_000L
    /** Time between two questions for a league whose game of yours is not over and not near (a moved game shows within this time). */
    const val WAITING_EVERY_MS = 5 * 60_000L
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
        private val askedAt = HashMap<L, Long>()

        /** The leagues to ask now, out of [all]; [stamp] holds everything that forces a full round when it changes. */
        fun next(all: List<L>, stamp: String, nowMs: Long): List<L> {
            if (stamp != lastStamp || nowMs < lastFullMs || nowMs - lastFullMs >= FULL_EVERY_MS) {
                lastStamp = stamp
                lastFullMs = nowMs
                watched.clear()
                failed.clear()
                askedAt.clear()
                all.forEach { askedAt[it] = nowMs }
                return all
            }
            val nowSec = nowMs / 1000
            return all.filter { l ->
                val games = watched[l].orEmpty()
                l in failed || games.any { isDue(it, nowSec) } ||
                    (games.any { it.state != 2 } && nowMs - (askedAt[l] ?: 0L) >= WAITING_EVERY_MS)
            }.onEach { askedAt[it] = nowMs }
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
