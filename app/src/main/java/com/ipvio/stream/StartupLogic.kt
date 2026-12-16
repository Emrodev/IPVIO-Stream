package com.ipvio.stream

/** Timing rules for the first seconds after a cold start (T-047). Pure logic, no Android imports, covered by JVM tests. */
object StartupLogic {
    /** Wait before the background refresh of the playlist starts after the stored list is already on screen. */
    const val REFRESH_DELAY_MS = 4_000L

    /** Wait before the archive details of an Xtream server are fetched (they are only needed for catch-up). */
    const val CATCHUP_DELAY_MS = 5_000L

    /**
     * T-069: wait before the search index of a newly shown list is built in the background. The home rows are built from the
     * same list in the same moment and the first scrolling happens then; the index (a pass over every title with many
     * allocations) no longer competes with them for the CPU. Opening the search earlier builds the index itself, as before T-056.
     */
    const val SEARCH_INDEX_DELAY_MS = 3_000L

    /** T-069c: wait before the movie source index of a newly shown list is built (after the home rows, before the search index). */
    const val SOURCES_INDEX_DELAY_MS = 2_000L

    /**
     * T-096: fixed order of the jobs nobody waits for, counted from the start (each one also waits for a calm moment without
     * keys, [CalmLogic.START_QUIET_MS], at most [CalmLogic.START_WAIT_MAX_MS]): movie source index, search index, genre
     * detection (own delay in [DevicePerfLogic]), sports alerts, Trakt sync, update check, other playlists' refresh.
     * Before, the update check ran after 3 s, in the same moment as the search index.
     */
    const val SPORT_ALERTS_DELAY_MS = 10_000L
    const val TRAKT_DELAY_MS = 12_000L
    const val UPDATE_CHECK_DELAY_MS = 15_000L
    const val OTHER_PLAYLISTS_DELAY_MS = 20_000L

    /**
     * T-307f: on a weak device the start jobs run one after the other. [WEAK_INDEX_MAX_WAIT_MS]: the TMDB cover index waits for
     * the stored list read to end, but at most this long (the first Home rows wait for the index only a short time, so
     * it must not be held back for good). [WEAK_UPDATER_DELAY_MS]: the update check, Drive backup timer and expiry check
     * (WorkManager setup) start this long after the first frame, not next to the list read.
     */
    const val WEAK_INDEX_MAX_WAIT_MS = 6_000L
    const val WEAK_UPDATER_DELAY_MS = 8_000L

    /** Poll step while the cover index waits for the list read. */
    const val WEAK_WAIT_STEP_MS = 100L

    /** T-307f: does the cover index still wait? Only on a weak device, while the list read runs, and not longer than [WEAK_INDEX_MAX_WAIT_MS]. */
    fun indexKeepsWaiting(weak: Boolean, listRead: Boolean, waitedMs: Long): Boolean =
        weak && !listRead && waitedMs < WEAK_INDEX_MAX_WAIT_MS

    /**
     * T-313: on a weak device the background jobs that read or walk the whole list (language versions, private categories,
     * movie source index, genre detection, database migration and shrink) wait until Home shows its first rows
     * ([StartGate.homeShown]). On weak1 the first rows came after 300 s while these jobs ran next to the list read and the
     * screen reads. [WEAK_HOME_WAIT_MAX_MS]: they never wait longer than this (the viewer may be in the player or another
     * screen, Home may never show). Strong devices do not wait.
     */
    const val WEAK_HOME_WAIT_MAX_MS = 10L * 60 * 1000
    const val WEAK_HOME_POLL_MS = 500L

    /** T-313: does a background job still wait for the first Home rows? */
    fun homeKeepsWaiting(weak: Boolean, homeShown: Boolean, waitedMs: Long): Boolean =
        weak && !homeShown && waitedMs < WEAK_HOME_WAIT_MAX_MS

    /** T-307f: wait before the updater jobs start after the first frame (0 = at once, as before). */
    fun updaterDelayMs(weak: Boolean): Long = if (weak) WEAK_UPDATER_DELAY_MS else 0L

    /** The start jobs in their order (for the test that keeps the order). */
    val ORDER = listOf(
        SOURCES_INDEX_DELAY_MS, SEARCH_INDEX_DELAY_MS, DevicePerfLogic.GENRE_DELAY_MS,
        SPORT_ALERTS_DELAY_MS, TRAKT_DELAY_MS, UPDATE_CHECK_DELAY_MS, OTHER_PLAYLISTS_DELAY_MS
    )

    /**
     * [shownFromStore] = the stored list is on screen now. [userStarted] = not the silent refresh at the app start: the user
     * reloaded, switched or added the list (no waiting). Only the silent refresh at a start is moved back, so the
     * first screens get the CPU and the network connection.
     */
    fun refreshDelayMs(shownFromStore: Boolean, userStarted: Boolean): Long =
        if (shownFromStore && !userStarted) REFRESH_DELAY_MS else 0L

    /**
     * T-285a: a cold start with a saved playlist is "pending" from the first frame until its start-up load returns. Until then
     * "loading" is not set yet (the load starts after the first frame), and the home screen showed "No channels yet" with
     * "Add playlist" for a moment although a playlist was saved. Not pending while an interrupted add is resumed (the
     * add screen continues that load).
     */
    fun startupPending(hasSaved: Boolean, resumeAdd: Boolean): Boolean = hasSaved && !resumeAdd

    /**
     * T-285b: the home rows are still being built when the list has entries but the rows on screen were built from none: the
     * first build ran on the empty list before the start-up load, and that result stays until the real rows are built. Rows
     * built from a list always hold its entries, so this ends with the first real build. Includes the old rule (nothing built
     * yet and nothing kept: the rows on screen are the empty placeholder).
     */
    fun homeComputing(listEmpty: Boolean, rowsEmpty: Boolean): Boolean = !listEmpty && rowsEmpty

    /**
     * T-285a: the loading skeleton of the home screen. Before: only while a load runs with nothing on screen, or while the home
     * rows are computed the first time. Now also while the start-up load is pending with nothing on screen; a load error is
     * never hidden behind it.
     */
    fun showSkeleton(loading: Boolean, startupPending: Boolean, hasError: Boolean, empty: Boolean, computing: Boolean): Boolean =
        ((loading || (startupPending && !hasError)) && empty) || computing

    /**
     * T-172 (issue #233): whether the start counts the day as refreshed. [loadReturned] is also true when the download
     * failed and only the stored list is on screen (the load then sets [refreshError]). A successful download marks the
     * refresh itself, so the start marks only when nothing failed. [skipped] = the refresh was not due.
     */
    fun shouldMarkRefreshed(loadReturned: Boolean, skipped: Boolean, refreshError: String?): Boolean =
        loadReturned && !skipped && refreshError == null
}

/** T-307f: set when the stored list read at the start has ended (also when there was nothing to read). Memory only. */
object StartGate {
    @Volatile var listRead = false

    /** T-313: this device is weak (the rule of the small start window); set once at the start. */
    @Volatile var weak = false

    /** T-313: Home showed its first rows in this process (milestone U1). Stays true; a later reload does not wait again. */
    @Volatile var homeShown = false

    /** T-318b: uptime of that moment (0 = not yet); the Home slideshow starts 20 s later. */
    @Volatile var homeShownAtMs = 0L
}
