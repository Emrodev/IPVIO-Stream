package com.ipvio.stream

// The player half of RemoteNow.kt for the Windows player. The other half (guide of the running title) is taken from the
// app's file, see desktop/app-extract.txt. RemoteHub calls these like the methods of the Android version.

internal fun RemoteNow.tracks(p: RemotePlayer): String = RemoteNowLogic.tracks(p.audioTracks(), p.subtitleTracks(), p.subtitlesOff)

/** [kind] "a" audio or "s" subtitles; [index] -1 switches subtitles off. */
internal fun RemoteNow.select(p: RemotePlayer, kind: String, index: Int): Boolean = when {
    kind == "s" && index >= -1 -> p.selectTrack(false, index)
    kind == "a" && index >= 0 -> p.selectTrack(true, index)
    else -> false
}
