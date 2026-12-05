package com.ipvio.stream

/**
 * T-134: size of the cursor window for the large reads of the playlist database. Pure, no Android.
 *
 * Android copies a query result into a cursor window of 2 MB. When the window is full, the next rows are fetched by running
 * the whole query again from the first row and skipping the rows already read. A sorted read of 240,000 titles (about
 * 20 MB of window data) therefore ran its sort about ten times: 53 s for the two sort passes on a Fire TV Stick 4K, under
 * 1 s on a PC. One large window holds the whole result, so the query runs once.
 */
object CatalogCursorLogic {
    /** API level from which a cursor window of a chosen size can be created (`CursorWindow(String, Long)`). */
    const val MIN_SDK = 28

    /** Window size for the large reads. Memory is shared memory outside the Java heap, used only as far as rows are written. */
    const val WINDOW_BYTES = 64L * 1024 * 1024

    /** Window size to use on [sdk], or 0 for Android's default window. */
    fun windowBytes(sdk: Int): Long = if (sdk >= MIN_SDK) WINDOW_BYTES else 0L
}
