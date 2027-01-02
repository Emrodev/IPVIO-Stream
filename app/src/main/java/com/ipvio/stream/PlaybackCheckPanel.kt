package com.ipvio.stream

import android.content.Context
import android.os.SystemClock
import androidx.annotation.OptIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.media3.common.C
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.analytics.AnalyticsListener
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import kotlinx.coroutines.delay

/**
 * T-784: player menu panel "Playback check". Watches the running playback for a minute and names the likely cause
 * ([PlaybackCheckLogic]). It only listens: no setting, no stream and no connection is changed, and nothing is stored.
 */
@Composable
internal fun BoxScope.PlaybackCheckPanel(ctx: Context, player: ExoPlayer, live: Boolean, hint: String, leftBack: Boolean, focus: FocusRequester, onClose: () -> Unit) {
    var round by remember { mutableIntStateOf(0) }
    var left by remember { mutableIntStateOf((PlaybackCheckLogic.RUN_MS / 1000).toInt()) }
    var seen by remember { mutableStateOf<PlaybackCheckLogic.Seen?>(null) }
    LaunchedEffect(player, round) {
        seen = null
        seen = watchPlayback(ctx, player, live) { left = it }
    }
    PSimplePanel(480.dp, "Wiedergabe prüfen", hint, onClose, leftBack = leftBack, scroll = true) {
        Column(verticalArrangement = Arrangement.spacedBy(PT.RowGap)) {
            val s = seen
            if (s == null) {
                Column(Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LoadingLine("Wiedergabe wird beobachtet …")
                    ReasonLine("Noch", "$left s")
                    Text("Lass die Wiedergabe laufen. Es wird nichts geändert.", color = PT.T2, fontSize = DS.TextHint)
                }
            } else {
                val r = remember(s) { PlaybackCheckLogic.judge(s) }
                Column(Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(PlaybackCheckLogic.title(r.cause), color = Color.White, fontSize = DS.TextBody, fontWeight = FontWeight.Bold)
                    r.reasons.forEach { val l = PlaybackCheckLogic.line(it, s); ReasonLine(l.first, l.second) }
                    Text(PlaybackCheckLogic.tip(r.cause), color = PT.T2, fontSize = DS.TextHint)
                }
            }
            // One row for both, so the cursor never loses its place
            PPanelRow(if (s == null) "Abbrechen" else "Erneut prüfen", false, Modifier.focusRequester(focus), tinted = true) {
                if (s == null) onClose() else round++
            }
        }
    }
}

@Composable
private fun ReasonLine(text: String, value: String?) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(text, color = Color.White, fontSize = DS.TextHint, modifier = Modifier.weight(1f))
        if (value != null) Text(raw = true, text = value, color = Color.White, fontSize = DS.TextHint, fontWeight = FontWeight.Bold)
    }
}

/** Listens for [PlaybackCheckLogic.RUN_MS]; [onLeft] gets the seconds left. The listener goes away with the panel. */
@OptIn(UnstableApi::class)
private suspend fun watchPlayback(ctx: Context, player: ExoPlayer, live: Boolean, onLeft: (Int) -> Unit): PlaybackCheckLogic.Seen {
    fun now() = SystemClock.elapsedRealtime()
    val start = now()
    val run = PlaybackCheckRun(start)
    fun state(t: Long) = run.state(player.playbackState == Player.STATE_READY, player.playbackState == Player.STATE_BUFFERING, player.playWhenReady, t)
    val l = object : AnalyticsListener {
        override fun onPlaybackStateChanged(eventTime: AnalyticsListener.EventTime, state: Int) {
            if (live && state == Player.STATE_ENDED) run.ended()
            state(now())
        }
        override fun onPlayWhenReadyChanged(eventTime: AnalyticsListener.EventTime, playWhenReady: Boolean, reason: Int) = state(now())
        override fun onPositionDiscontinuity(eventTime: AnalyticsListener.EventTime, oldPosition: Player.PositionInfo, newPosition: Player.PositionInfo, reason: Int) {
            if (reason == Player.DISCONTINUITY_REASON_SEEK) run.seek(now())
        }
        override fun onDroppedVideoFrames(eventTime: AnalyticsListener.EventTime, droppedFrames: Int, elapsedMs: Long) = run.dropped(droppedFrames)
        override fun onPlayerError(eventTime: AnalyticsListener.EventTime, error: PlaybackException) =
            run.error(httpStatusOf(error), error.errorCode in PlaybackException.ERROR_CODE_DECODER_INIT_FAILED..PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED)
    }
    val picture = FrozenPictureWatch()
    player.addAnalyticsListener(l)
    try {
        state(start)
        while (true) {
            val t = now()
            val gone = t - start
            if (gone >= PlaybackCheckLogic.RUN_MS) break
            onLeft(((PlaybackCheckLogic.RUN_MS - gone + 999L) / 1000L).toInt())
            run.look(!DeviceCaps.online(ctx), live && LiveTimeshift.limited, t)
            // As in PlayerScreen (T-674): with tunneling the frame counter says nothing
            val tunneled = (player.trackSelectionParameters as? DefaultTrackSelector.Parameters)?.tunnelingEnabled == true
            val frames = player.videoDecoderCounters?.also { it.ensureUpdated() }?.renderedOutputBufferCount ?: -1
            if (picture.sample(player.isPlaying && !tunneled && player.currentTracks.isTypeSelected(C.TRACK_TYPE_VIDEO), frames, player.currentPosition, t)) run.frozen()
            delay(1_000)
        }
    } finally {
        player.removeAnalyticsListener(l)
    }
    val local = player.currentMediaItem?.localConfiguration?.uri?.let { DownloadStore.isDownloaded(it.toString()) } == true
    return run.result(local, PlaybackSummary.earlier(), now())
}
