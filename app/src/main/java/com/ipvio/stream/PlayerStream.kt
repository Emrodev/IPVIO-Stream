package com.ipvio.stream

import androidx.media3.common.MediaItem

/**
 * Open a stream. Media3 throws an IllegalStateException on setting if no source is built in for the format
 * (formerly with .mpd without the DASH module: crash on this line). false = not playable.
 */
internal fun openStream(player: androidx.media3.exoplayer.ExoPlayer, url: String, startMs: Long, item: MediaItem? = null): Boolean = try {
    // T-377a: the playlist's headers go to the player's holder; the player only ever sees the address without them
    val (clean, headers) = StreamHeaderLogic.split(url)
    StreamHeaders.apply(player, headers, PlayerUaLogic.hostOf(clean))
    val itemUri = item?.localConfiguration?.uri?.toString()
    val media = when {
        item == null -> MediaItem.fromUri(clean)
        itemUri != null && StreamHeaderLogic.clean(itemUri).length != itemUri.length -> item.buildUpon().setUri(StreamHeaderLogic.clean(itemUri)).build()
        else -> item
    }
    player.setMediaItem(media, startMs)
    player.prepare()
    player.playWhenReady = true
    true
} catch (e: IllegalStateException) {
    false
} catch (e: IllegalArgumentException) {
    false
} catch (e: Exception) {
    false
}
