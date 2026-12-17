package com.ipvio.stream

/**
 * T-262h: the rows of the Sports Hub quick settings panel. Pure, no Android imports, covered by JVM tests.
 * The panel reuses the existing settings; only the switch "reminders on" is new (key `remindersOn` of the alert file, default on).
 */
object SportQuickLogic {
    enum class Row { ALERTS, DELAY, REMINDER, OVERLAY, HIDE_RESULTS, START_TAB, ALL_SETTINGS }

    /** Order of the rows on screen (as in the approved draft); the first one gets the focus. */
    val ROWS: List<Row> = listOf(Row.ALERTS, Row.DELAY, Row.REMINDER, Row.OVERLAY, Row.HIDE_RESULTS, Row.START_TAB, Row.ALL_SETTINGS)

    /** Stored value of `remindersOn`: a missing value (old installs) means on. */
    fun remindersOn(stored: Boolean?): Boolean = stored ?: true

    /** Score overlay row: option 0 = off, options 1..4 = the four corners (0..3 in [SportAlerts.miniPos]). */
    fun overlayIndex(on: Boolean, pos: Int): Int = if (on) pos.coerceIn(0, 3) + 1 else 0

    /** The choice of an option: (on, corner). Corner is null when it is switched off (the stored corner stays). */
    fun overlayPick(index: Int): Pair<Boolean, Int?> = if (index <= 0) false to null else true to (index - 1).coerceIn(0, 3)
}
