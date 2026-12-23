package com.ipvio.stream

/**
 * The running player as the phone remote sees it (T-486: meeting point of the player and the phone remote).
 * Implemented by the Windows player screen. All calls arrive on the UI thread.
 */
interface RemotePlayer {
    /** Length in milliseconds, 0 or less while it is unknown. */
    val duration: Long
    val currentPosition: Long
    /** False while paused. */
    var playWhenReady: Boolean
    fun seekTo(positionMs: Long)

    fun audioTracks(): List<RemoteNowLogic.Track>
    fun subtitleTracks(): List<RemoteNowLogic.Track>
    val subtitlesOff: Boolean
    /**
     * Picks the track at [index] of the list above, -1 = subtitles off. False when there is no such track.
     * The choice is remembered like a pick in the track menu of the player.
     */
    fun selectTrack(audio: Boolean, index: Int): Boolean

    /** One step louder (+1) or quieter (-1). */
    fun volumeStep(direction: Int)
    fun toggleMute()
}

/** Where the player screen reports itself. */
object PlayerRemote {
    /** The running player, null while no player screen is open. */
    @Volatile var player: RemotePlayer? = null
        private set
    @Volatile var itemId: String = ""
        private set
    @Volatile var title: String = ""
        private set
    @Volatile var live: Boolean = false
        private set

    /** The player screen opened. */
    fun attach(p: RemotePlayer) { player = p }

    /** The player screen closed. An older screen that closes late does not remove a newer one. */
    fun detach(p: RemotePlayer) { if (player === p) player = null }

    /** The title changed: [itemId] is the id of the channel, film or series. */
    fun nowPlaying(itemId: String, title: String, live: Boolean) {
        this.itemId = itemId
        this.title = title
        this.live = live
    }
}
