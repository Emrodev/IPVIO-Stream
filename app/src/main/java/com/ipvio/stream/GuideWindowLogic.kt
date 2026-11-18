package com.ipvio.stream

/** Time window of the TV guide. Pure logic, no Android imports. */
object GuideWindowLogic {
    /**
     * Start of the visible window while moving Up/Down through the channels: the beginning of the current half hour,
     * so the "now" line stays at the left and the grid does not jump with each channel's show times.
     */
    fun nowAnchor(nowSec: Long, minStart: Long, maxStart: Long): Long {
        val start = nowSec - Math.floorMod(nowSec, 1800L)
        return if (maxStart < minStart) minStart else start.coerceIn(minStart, maxStart)
    }

    /**
     * Minutes to move a show's title and time to the right so they stay readable when the show started before the
     * visible window (e.g. a film 17:30–20:30 in a window from 18:00 → 30). 0 when it starts inside the window.
     * Never more than leaves [minLabelMin] minutes of the show for the text.
     */
    fun labelShiftMin(winStart: Long, start: Long, end: Long, minLabelMin: Long = 20L): Long {
        if (winStart <= start || end <= start) return 0L
        val wanted = (winStart - start) / 60L
        val max = ((end - start) / 60L - minLabelMin).coerceAtLeast(0L)
        return wanted.coerceAtMost(max)
    }
}
