package com.ipvio.stream

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.activity.compose.BackHandler
import coil.request.ImageRequest

// Desktop side of the player parts the shared screens call. The player itself comes from desktop/player (W2).

/**
 * Meeting point with W2: `DesktopPlayerScreen` is set here when the app starts (see Main.kt). Until then the player page says that
 * it is missing; it never shows a black page that looks like a broken stream.
 */
object PlayerSlot {
    var screen: (@Composable (req: PlayReq, zapList: List<Item>, liveAll: List<Item>, seriesItem: Item?, onBack: () -> Unit) -> Unit)? by mutableStateOf(null)
    /** Muted live picture of the Home billboard and the guide; null = the still picture stays. */
    var preview: (@Composable (item: Item, active: Boolean, modifier: Modifier, startDelayMs: Long) -> Unit)? by mutableStateOf(null)
    var stopPreview: () -> Unit = {}
    /** Last picture of a channel, for its card. */
    var still: (Context, Item) -> ImageRequest? = { _, _ -> null }
    /** Resolution and tracks of a film before it starts. */
    var probe: (@Composable (url: String?) -> MediaProbeLogic.Info?)? by mutableStateOf(null)
}

@Composable
fun PlayerScreen(req: PlayReq, zapList: List<Item>, liveAll: List<Item>, seriesItem: Item? = null, onBack: () -> Unit) {
    val s = PlayerSlot.screen
    if (s != null) { s(req, zapList, liveAll, seriesItem, onBack); return }
    BackHandler(onBack = onBack)
    Box(Modifier.fillMaxSize().background(Color.Black), Alignment.Center) {
        Text(raw = true, text = "The Windows player is not part of this build yet.\n" + req.title, color = Color.White, fontSize = 20.sp)
    }
}

/** One tile of the multi view and the second picture of the dual view (later package). */
@Suppress("UNUSED_PARAMETER")
@Composable
internal fun SecondStream(item: Item, split: Boolean, audioOn: Boolean, modifier: Modifier, small: Boolean = false, grid: Boolean = false, startDelayMs: Long = 0L) {
    Box(modifier.background(Color.Black), Alignment.Center) { Text(raw = true, text = "Not part of the Windows version yet.", color = Color.White, fontSize = 14.sp) }
}

object LivePreviewHub { fun stopNow() = PlayerSlot.stopPreview() }

@Composable
fun LivePreview(item: Item, active: Boolean, modifier: Modifier = Modifier, startDelayMs: Long = BillboardLogic.LIVE_PREVIEW_DELAY_MS) {
    PlayerSlot.preview?.invoke(item, active, modifier, startDelayMs)
}

/** Trailers need a web page player; the desktop version has none, so [TrailerHole] stays closed and the picture stays. */
@Suppress("UNUSED_PARAMETER")
@Composable
fun TrailerPreview(
    key: String?, active: Boolean, modifier: Modifier = Modifier, trailerLang: String? = null,
    delayMs: Long = TrailerLogic.PREVIEW_DELAY_MS, asked: Boolean = false, onEnded: ((failed: Boolean) -> Unit)? = null
) {
    // Asked for by hand: report "failed" at once, so the page does not wait for a trailer that cannot come
    LaunchedEffect(key, asked) { if (asked) onEnded?.invoke(true) }
}

@Composable
fun rememberProbe(url: String?): MediaProbeLogic.Info? = PlayerSlot.probe?.invoke(url)

/** The preview of Home never becomes the player on the desktop: the player always opens its own connection. */
@Suppress("UNUSED_PARAMETER")
object PlayerHandover {
    fun offer(item: Item, url: String): Boolean = false
    fun releaseKept(reason: String) { }
}

@Suppress("UNUSED_PARAMETER")
object ChannelOpenPerf { fun begin(tab: Int) { } }

object LiveStills {
    var version by mutableIntStateOf(0)
    @Suppress("UNUSED_PARAMETER") fun init(c: Context) { }
    fun model(c: Context, item: Item): ImageRequest? = PlayerSlot.still(c, item)
}

/** Lines for Settings > Diagnosis; W2 fills [playbacks]. */
object PlaybackSummary {
    @Volatile var playbacks: () -> String = { "-" }
    fun summaryText(): String = playbacks()
    @Suppress("UNUSED_PARAMETER") fun settingsText(c: Context): String = "mpv"
}
