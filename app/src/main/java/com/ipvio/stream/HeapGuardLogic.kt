package com.ipvio.stream

/**
 * T-109: decision rule of the memory guard of a playlist load ([PlaylistStore] `guard()`, every 2,000 entries).
 *
 * `Runtime.totalMemory - freeMemory` includes garbage the runtime has not collected yet, and on Android `System.gc()` normally
 * does not collect (AOSP libcore runs a collection only right after `runFinalization`). So a tight heap is confirmed by a real
 * collection (`Runtime.getRuntime().gc()`) before the load stops. A collection blocks the loading thread, so while the heap
 * stays tight it runs at most every [GC_EVERY] checks (the runtime collects on its own in between), except above [HARD],
 * where every check collects so there is no long stretch without a decision near the top of the heap.
 * Pure logic, no Android imports, JVM tests.
 */
object HeapGuardLogic {
    /** Heap share above which the memory-mode load stops (unchanged value of the guard before T-109). */
    const val PARSE_LIMIT = 0.85

    /** Tight checks between two forced collections (the same value as the database-mode guard of T-108, F24). */
    const val GC_EVERY = 5

    /** Above this heap share a collection is forced at every check. */
    const val HARD = 0.95

    enum class Step {
        /** Heap below the limit: go on. */
        OK,
        /** Heap above the limit, but a collection ran a few checks ago: go on without one. */
        SKIP,
        /** Run `Runtime.gc()`, then stop only if the heap is still above the limit. */
        COLLECT
    }

    /** True if [used] bytes are more than [limit] of [max]. */
    fun tight(used: Long, max: Long, limit: Double): Boolean = max > 0 && used > max * limit

    /** [sinceGc] counts tight checks since the last forced collection; start with [GC_EVERY], so the first tight check collects. */
    fun step(used: Long, max: Long, limit: Double, sinceGc: Int, every: Int = GC_EVERY, hard: Double = HARD): Step = when {
        !tight(used, max, limit) -> Step.OK
        sinceGc >= every || tight(used, max, hard) -> Step.COLLECT
        else -> Step.SKIP
    }

    /** The counter after [step]: unchanged when not tight, +1 for a skipped check, 0 after a collection. */
    fun after(step: Step, sinceGc: Int): Int = when (step) {
        Step.OK -> sinceGc
        Step.SKIP -> sinceGc + 1
        Step.COLLECT -> 0
    }

    /** Diagnostics line when the guard stops a load (numbers after the collection). */
    fun stopLine(used: Long, max: Long): String =
        "Playlist load stopped: ${used / 1_000_000} MB of ${max / 1_000_000} MB in use after a memory collection"
}
