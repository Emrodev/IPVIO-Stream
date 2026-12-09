package com.ipvio.stream

/**
 * Focus decisions of the archive panel (no Android, testable).
 * The panel has three lazy columns (channels, days, shows). A focus request only works when the target row is composed,
 * and the days load after the channel changes, so the panel must not consume a D-pad key when it cannot move focus.
 */
object ArchiveFocusLogic {
    /** Number of attempts to focus a row that was just scrolled into view. */
    const val FOCUS_ATTEMPTS = 4

    /** Index of the selected day in [days]; 0 when it is missing or the list is empty. */
    fun selectedIndex(days: List<String>, day: String?): Int = days.indexOf(day).coerceAtLeast(0)

    /** First visible index for a list whose focus target is at [target]: a few rows of context above it. */
    fun firstVisibleFor(target: Int, context: Int = 3): Int = maxOf(target - context, 0)

    /** True when a Right key towards the days must wait, because the days of the channel are still loading. */
    fun mustWaitForDays(daysLoaded: Boolean): Boolean = !daysLoaded
}
