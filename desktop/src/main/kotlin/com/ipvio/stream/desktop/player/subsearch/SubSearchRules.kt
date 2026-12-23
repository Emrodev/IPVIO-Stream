package com.ipvio.stream.desktop.player.subsearch

/** A subtitle file that is not part of the stream. */
data class ExternalSubtitle(val path: String, val language: String, val label: String)

/** The rules of PlayerScreen around subtitles found online (T-486, W5b). Pure. */
object SubSearchRules {
    /** The key a subtitle is kept under: the title, or the episode of a series (as PlayerScreen's `subKey`). */
    fun key(itemId: String, season: Int, episode: Int): String =
        if (season > 0 && episode > 0) "$itemId#S${season}E$episode" else itemId

    /**
     * Whether the subtitle kept for a title is switched on when the title opens: not after subtitles were switched off
     * for it. [remembered] = (audio language, subtitle language; null = off), null = nothing chosen by hand.
     */
    fun switchOn(remembered: Pair<String?, String?>?): Boolean = remembered == null || remembered.second != null
}
