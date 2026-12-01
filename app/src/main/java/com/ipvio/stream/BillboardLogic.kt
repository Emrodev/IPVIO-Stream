package com.ipvio.stream

/**
 * T-103: rules of the big preview on the home screen (billboard). Pure logic, no Android imports, covered by JVM tests.
 */
object BillboardLogic {
    /**
     * Title size in design points by title length. Before: 84 / 66 / 54, which the maintainer found too big (1 Dec 2026).
     * The title stays on one line (long titles get smaller).
     */
    fun titleSp(length: Int): Int = when {
        length <= 24 -> 64
        length <= 34 -> 52
        else -> 42
    }

    /** Line height for [titleSp]: a little above the size, so a single line does not jump when the size changes. */
    fun titleLineSp(size: Int): Int = size + 8

    /** Lines of the description under the title (before: 2). */
    const val DESC_LINES = 3

    /** Characters of the description before it is shortened (before: 170). */
    const val DESC_CHARS = 240

    /**
     * Rows (LazyColumn keys) during which the big preview is not shown: the slideshow at the top, the quick tiles and hints.
     * T-104: the Live TV row ("chnow") shows the preview too (channel info and a muted channel preview). Before T-103 also "Continue watching", "My list" and
     * "Recently watched" were left out; now the preview stays while the focus is in any movie or series row.
     */
    val HIDDEN_ROWS: Set<String> = setOf("hero", "top", "tiles", "hero1", "hero2", "top1", "top2", "hint1", "hint2")

    fun showsFor(rowKey: String?): Boolean = rowKey !in HIDDEN_ROWS

    /** T-104: rest on a live card this long before the channel plays muted in the big preview. */
    const val LIVE_PREVIEW_DELAY_MS = 1_500L

    /** T-104: largest picture of the live preview (it is a preview: less data and decoding work than the full player). */
    const val LIVE_PREVIEW_MAX_W = 1280
    const val LIVE_PREVIEW_MAX_H = 720
    const val LIVE_PREVIEW_MAX_BITRATE = 4_000_000

    /** T-104: share of a show that has run at [nowSec] (0..1); 0 when the times are unknown. */
    fun progress(nowSec: Long, start: Long, end: Long): Float =
        if (end <= start) 0f else ((nowSec - start).toFloat() / (end - start)).coerceIn(0f, 1f)
}
