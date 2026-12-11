package com.ipvio.stream

/**
 * T-224g: decisions of the detail page that differ on a phone or tablet (touch) from the TV. Pure, no Android imports, so a JVM test
 * covers them. On TV every function returns today's behaviour.
 */
object DetailTouchLogic {
    /** Actions of the episode menu that a long press opens (the touch twin of long OK = watched and the Menu key = download). */
    enum class EpAction { TOGGLE_SEEN, DOWNLOAD }

    /** D6: the trailer behind the header starts by itself on TV only. On touch it covers the button rows, so only the "Trailer" button plays it. */
    fun autoTrailer(touch: Boolean): Boolean = !touch

    /**
     * True when the "Trailer" button first asks (in the app or YouTube). With the automatic trailer on, TV opens YouTube at once, as before.
     * Without autoplay (setting off, or touch by D6) the user chooses.
     */
    fun trailerButtonAsks(autoSetting: Boolean, touch: Boolean): Boolean = !autoSetting || touch

    /** Entries of the episode menu. The same two actions as the keys; the download entry only where the keys offer it. */
    fun episodeActions(canDownload: Boolean): List<EpAction> =
        if (canDownload) listOf(EpAction.TOGGLE_SEEN, EpAction.DOWNLOAD) else listOf(EpAction.TOGGLE_SEEN)

    /** German key (the dictionary key) of an entry. Both texts exist already in the app (movie button, movie download). */
    fun episodeLabel(action: EpAction, seen: Boolean): String = when (action) {
        EpAction.TOGGLE_SEEN -> if (seen) "Als ungesehen markieren" else "Als gesehen markieren"
        EpAction.DOWNLOAD -> "Herunterladen"
    }

    /** Only the first episode of a list carries the long-press hint on touch, so it is not repeated on every row. */
    fun showEpisodeHint(touch: Boolean, indexInList: Int): Boolean = touch && indexInList == 0

    /** The button rows wrap onto the next line on touch (M10); on TV they stay a single row, as before. */
    fun wrapRows(touch: Boolean): Boolean = touch

    /** The profile column of the person page scrolls on touch (M23). On TV its focus order and size stay as they are. */
    fun profileScrolls(touch: Boolean): Boolean = touch
}
