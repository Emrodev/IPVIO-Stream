package com.ipvio.stream.desktop.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.ipvio.stream.BuildConfig
import com.ipvio.stream.Item
import com.ipvio.stream.Kind
import com.ipvio.stream.PlayerUaHttp
import com.ipvio.stream.StalkerApi
import com.ipvio.stream.StalkerLogic
import com.ipvio.stream.desktop.player.engine.MpvPicture
import kotlinx.coroutines.delay

/**
 * The muted live picture of Home and the guide, on the one mpv of the program: one preview at a time, and none while the
 * player is open. All calls come from the UI thread; mpv's events arrive on mpv's thread and only write [showing].
 */
internal class PreviewSession(private val engine: () -> MpvEngine?) {
    /** The preview that has the engine; the newest one wins. */
    var owner by mutableStateOf<Any?>(null)
        private set

    /** The first picture is there. */
    var showing by mutableStateOf(false)
        private set

    /** True while the player screen is open: the engine is the player's alone. */
    var blocked by mutableStateOf(false)
        private set
    private var events: AutoCloseable? = null

    private var screen = false
    private var holds = 0

    fun block(value: Boolean) {
        screen = value
        update()
    }

    /** Blocks the preview until the result is closed: an extra picture (dual or multi view) is open. */
    fun hold(): AutoCloseable {
        holds++
        update()
        var held = true
        return AutoCloseable {
            if (held) {
                held = false
                holds--
                update()
            }
        }
    }

    private fun update() {
        blocked = screen || holds > 0
        if (blocked) stopAll()
    }

    fun start(token: Any, request: StreamRequest) {
        if (blocked) return
        val mpv = engine() ?: return
        forget()
        owner = token
        events = mpv.events { event ->
            when {
                event == MpvEvent.PlaybackRestart -> showing = true
                // A stop is the change from one preview to the next; an error or the end leaves the still picture
                event is MpvEvent.EndFile && event.reason != EndReason.STOP -> showing = false
            }
        }
        MpvSetup.setStartReserve(mpv, 0)
        // No sound: the audio track is not even selected. Both options end with this file
        MpvSetup.open(mpv, request, extra = mapOf("aid" to "no", "sid" to "no"))
    }

    /** The preview of [token] ends. An older one that ends late does not stop a newer one. */
    fun stop(token: Any) {
        if (owner === token) stopAll()
    }

    fun stopAll() {
        if (owner == null) return
        forget()
        engine()?.command("stop")
    }

    private fun forget() {
        events?.close()
        events = null
        owner = null
        showing = false
    }
}

/** What `PlayerSlot.preview` shows: after [startDelayMs] of rest the channel plays silently over its still picture. */
@Composable
internal fun DesktopPreview(
    session: PreviewSession, engine: () -> MpvEngine?, item: Item, active: Boolean, modifier: Modifier, startDelayMs: Long,
    onVideo: ((Boolean) -> Unit)? = null,
) {
    val ctx = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var resumed by remember { mutableStateOf(true) }
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) resumed = false
            if (event == Lifecycle.Event.ON_RESUME) resumed = true
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    val run = active && resumed && item.kind == Kind.LIVE && !session.blocked
    val token = remember(item.id, run) { Any() }
    DisposableEffect(token) { onDispose { session.stop(token) } }
    LaunchedEffect(token) {
        if (!run) return@LaunchedEffect
        delay(startDelayMs)
        val address = if (StalkerLogic.isItem(item.url)) StalkerApi.resolve(ctx, item.url) else item.url
        if (address != null) session.start(token, MpvSetup.request(address, PlayerUaHttp.sources(ctx), BuildConfig.VERSION_NAME))
    }
    val mpv = if (session.owner === token) engine() else null
    // T-524: the billboard is told while the picture is on screen: it then draws live instead of from a kept layer
    val videoNow = rememberUpdatedState(onVideo)
    val video = mpv != null
    DisposableEffect(video) {
        if (video) videoNow.value?.invoke(true)
        onDispose { if (video) videoNow.value?.invoke(false) }
    }
    // Almost invisible instead of absent until the first picture: mpv needs its surface to draw
    if (mpv != null) MpvPicture(mpv, modifier.graphicsLayer { alpha = if (session.showing) 1f else 0.01f })
}
