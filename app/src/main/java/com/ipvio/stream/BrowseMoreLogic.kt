package com.ipvio.stream

/**
 * T-741: when a view of a portal category fetches further titles ([StalkerMore]). A filter only sees the titles loaded so far;
 * with too few hits the next portions are fetched until there are enough, and after [MAX_STEPS] portions the user decides.
 * No Android imports.
 */
object BrowseMoreLogic {
    /** Portions fetched for one filter choice and cursor position without a key press (each is up to 4 requests, about 56 titles). */
    const val MAX_STEPS = 10

    /** What the portal still has for the category: nothing, something but it did not answer a moment ago, or something. */
    enum class Rest { NONE, WAIT, OPEN }

    /** [KEEP] = a portion or the new list is on its way; [PAUSE] = there is more, but only on request; [STOP] = nothing to fetch. */
    enum class Step { KEEP, LOAD, PAUSE, STOP }

    /** True when the list is too short for the cursor: no hit at all among [loaded] titles, or the end of the hits is near. */
    fun needed(loaded: Int, hits: Int, nearEnd: Boolean): Boolean = loaded > 0 && (hits == 0 || nearEnd)

    /** [settled] = the shown list was made from all loaded titles and the current choice; [steps] = portions already fetched for it. */
    fun step(settled: Boolean, loading: Boolean, needed: Boolean, rest: Rest, steps: Int): Step = when {
        !settled || loading -> Step.KEEP
        !needed || rest == Rest.NONE -> Step.STOP
        rest == Rest.WAIT || steps >= MAX_STEPS -> Step.PAUSE
        else -> Step.LOAD
    }
}
