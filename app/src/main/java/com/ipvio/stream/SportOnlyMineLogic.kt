package com.ipvio.stream

/**
 * T-743: the filter "On my channels" of the Sports Hub, decision per game. Pure, no Android imports (`SportOnlyMineLogicTest`).
 * A game is hidden only when it is known that it cannot be watched; everything not known yet stays.
 */
object SportOnlyMineLogic {
    /**
     * What a background search knows about the channel of a game: true = a channel shows it, false = none does,
     * null = not known yet. [hits] = channels found; [matchReady] = the channel names can be compared; [guideKnown] = the TV guide
     * is loaded (or will not come) and its sports shows are read. A found channel counts at once, "none" only after both.
     */
    fun channelKnown(hits: Int, matchReady: Boolean, guideKnown: Boolean): Boolean? =
        if (hits > 0) true else if (matchReady && guideKnown) false else null

    /**
     * T-753: the same for "Channels in my languages": true = a channel in one of the languages [preferred] or one chosen by hand
     * ([own]) shows the game. [channel] = the answer of [channelKnown], [langs] = languages of the channels found. A channel in
     * another language or without a known one decides nothing until the search is [complete]; then the answer is false.
     */
    fun languageKnown(channel: Boolean?, own: Boolean, langs: Set<String>, complete: Boolean, preferred: List<String>): Boolean? = when {
        channel != true -> channel
        own || langs.any { SportChannelLangLogic.matches(it, preferred) } -> true
        else -> if (complete) false else null
    }

    /** Is the TV guide still to come? [channels] = channels with a programme on screen, [loading] = a load can still bring some. */
    fun guidePending(channels: Int, loading: Boolean): Boolean = channels == 0 && loading

    /** A game that has not ended and starts later than the TV guide reaches: nobody can say which channel shows it. */
    fun beyondGuide(state: Int, start: Long, now: Long): Boolean = state != 2 && !SportStateLogic.knowsChannel(state, start, now)

    /**
     * Is the game listed while the filter is on? [state] 0 upcoming, 1 running, 2 finished. [channel] = [channelKnown] (only for a
     * game that has not ended). A finished game counts by its archive show: it goes only when a search has ended without one
     * ([archiveSearched] without [archiveFound]); [assigned] = the user chose a channel by hand.
     */
    fun shown(state: Int, start: Long, now: Long, channel: Boolean?, assigned: Boolean, archiveFound: Boolean, archiveSearched: Boolean): Boolean = when {
        state == 2 -> assigned || archiveFound || !archiveSearched
        beyondGuide(state, start, now) -> true
        else -> channel != false
    }
}
