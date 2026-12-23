package com.ipvio.stream.desktop.player.live

/** What a show from a channel's archive needs on top of a movie (T-486, W5b). */
object ArchiveRules {
    /** Up to this start position mpv may read its way there; further into a show that could take minutes. */
    const val READ_UP_TO_MS = 5 * 60_000L

    /**
     * mpv's per-file options. Many panels send an archive show without its length and without ranges; mpv then ignores the
     * start position, so rewinding a live channel would begin at the start of the show. `force-seekable` makes mpv read up
     * to the position and jump inside what it has cached. Beyond [READ_UP_TO_MS] such a show starts at its beginning, as
     * on Android.
     */
    fun options(archive: Boolean, startMs: Long): Map<String, String> =
        if (archive && startMs <= READ_UP_TO_MS) mapOf("force-seekable" to "yes") else emptyMap()

    /** PlayerScreen's own message for a show that cannot be fetched; null for everything else. */
    fun errorText(archive: Boolean): String? =
        if (archive) "Diese Sendung ist im Archiv des Anbieters nicht abrufbar.  Zurück = Live-Sender." else null
}
