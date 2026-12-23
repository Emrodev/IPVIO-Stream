package com.ipvio.stream

import android.media.AudioManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import java.io.File

// T-486: meeting point of the Windows player and the phone remote (RemoteHub of the app, compiled unchanged).

/** The running player as the phone remote sees it. Implemented by the Windows player screen; all calls arrive on the UI thread. */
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

    /** A subtitle file the phone searched and downloaded: show it. False when it could not be loaded. */
    fun addSubtitle(file: File, language: String, label: String): Boolean

    /** One step louder (+1) or quieter (-1). */
    fun volumeStep(direction: Int)
    fun toggleMute()
}

/** What the player screen reports to the phone remote, as PlayerScreen does on Android. */
object PhoneRemote {
    fun attach(p: RemotePlayer) {
        RemoteHub.player = p
        AudioManager.mute = p::toggleMute
        AudioManager.volume = p::volumeStep
    }

    /** An older screen that closes late does not remove a newer one. */
    fun detach(p: RemotePlayer) {
        if (RemoteHub.player !== p) return
        RemoteHub.player = null
        AudioManager.mute = null
        AudioManager.volume = null
    }

    fun nowPlaying(req: PlayReq) {
        RemoteHub.nowTitle = req.title
        RemoteHub.nowLive = req.live
        RemoteHub.nowItem = req.itemId
        RemoteHub.subQuery = if (req.live) null else SubSearchLogic.query(req.title, req.tmdbId, req.season, req.episode, AppSettings.subSearchLangs())
        RemoteHub.subKey = if (req.live) "" else subKey(req)
    }

    /** The key under which subtitles of a film or episode are kept, as in PlayerScreen. */
    fun subKey(req: PlayReq): String =
        if (req.season > 0 && req.episode > 0) req.itemId + "#S" + req.season + "E" + req.episode else req.itemId
}

/**
 * The one line the player screen needs: `PhoneRemoteLink(player, cur)`. [player] must be the same object for the life of
 * the screen, [req] is the title that plays now.
 */
@Composable
fun PhoneRemoteLink(player: RemotePlayer, req: PlayReq) {
    DisposableEffect(player) { PhoneRemote.attach(player); onDispose { PhoneRemote.detach(player) } }
    LaunchedEffect(req) { PhoneRemote.nowPlaying(req) }
    val before = remember { RemoteHub.subPick?.tick }
    LaunchedEffect(RemoteHub.subPick) {
        val pick = RemoteHub.subPick ?: return@LaunchedEffect
        if (pick.tick != before && !req.live && SubPickLogic.stillRunning(pick.key, PhoneRemote.subKey(req)))
            player.addSubtitle(pick.sub.file, pick.sub.lang, pick.sub.label)
    }
}
