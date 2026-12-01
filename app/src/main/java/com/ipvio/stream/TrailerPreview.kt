package com.ipvio.stream

import android.content.Context
import android.content.ContextWrapper
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlinx.coroutines.delay

/** Time a way gets to report "playing" before the next way is tried (same rule as the trailer dialog, T-032). */
private const val PREVIEW_ATTEMPT_MS = 10_000L

/** After "playing", wait a moment before the hole opens: YouTube may still show a spinner or pause symbol. */
private const val REVEAL_DELAY_MS = 800L

/**
 * The WebView is taller than the visible place: the 16:9 video fills the place and YouTube's own overlays (title bar at
 * the top, logo and "More videos" at the bottom) lie in the extra space above and below, which the page covers.
 */
private const val EXTRA_HEIGHT = 0.6f

private fun activityOf(c: Context): ComponentActivity? =
    generateSequence(c) { (it as? ContextWrapper)?.baseContext }.filterIsInstance<ComponentActivity>().firstOrNull()

/** Place of the trailer (root coordinates) while it plays under the page; backgrounds leave it out. */
object TrailerHole {
    var rect by mutableStateOf<Rect?>(null)
}

/** Background in [color] with a hole where the trailer plays under the page ([TrailerHole]). */
fun Modifier.holeBackground(color: Color): Modifier = composed {
    var origin by remember { mutableStateOf(Offset.Zero) }
    this.onGloballyPositioned { origin = it.positionInRoot() }
        .drawBehind {
            val h = TrailerHole.rect
            if (h == null) drawRect(color)
            else clipRect(h.left - origin.x, h.top - origin.y, h.right - origin.x, h.bottom - origin.y, ClipOp.Difference) { drawRect(color) }
        }
}

/** Anchor both gradients to the player. Wide trailers can end above the bottom of the 16:9 viewport. */
private fun Modifier.trailerEdgeFade(color: Color): Modifier = drawWithCache {
    val left = Brush.horizontalGradient(
        0f to color, .18f to color.copy(alpha = .93f), .52f to color.copy(alpha = .48f),
        .8f to color.copy(alpha = .10f), 1f to Color.Transparent, endX = size.width * .39f,
    )
    val bottom = Brush.verticalGradient(
        0f to Color.Transparent, .72f to Color.Transparent, .80f to color.copy(alpha = .12f),
        .84f to color.copy(alpha = .26f), .89f to color.copy(alpha = .81f),
        .94f to color.copy(alpha = .98f), 1f to color,
    )
    onDrawBehind {
        drawRect(left)
        drawRect(bottom)
    }
}

/**
 * Trailer behind the header, like Prime Video: starts [TrailerLogic.PREVIEW_DELAY_MS] after [active] turns true.
 *
 * The WebView is a plain Android view in the activity's content frame UNDER the Compose view: inside Compose the video
 * stays black on TV devices (Fire TV, Shield: sound only; T-032). While it plays, the app's backgrounds leave a hole at
 * [modifier]'s place ([TrailerHole], [holeBackground]); the picture behind steps aside, and the page's gradients, text and
 * buttons are drawn on top of the video. Until then the page stays as it is.
 *
 * Ends silently: when the trailer is over, when [active] turns false, when the app goes to the background, or when no
 * way plays within 10 s each. Never opens YouTube outside the app and never takes focus.
 */
@Composable
fun TrailerPreview(
    item: Item, year: Int?, key: String?, active: Boolean, modifier: Modifier = Modifier, trailerLang: String? = null,
    delayMs: Long = TrailerLogic.PREVIEW_DELAY_MS, blendIntoBackground: Boolean = false,
) {
    val ctx = LocalContext.current
    val activity = remember(ctx) { activityOf(ctx) }
    var resumed by remember { mutableStateOf(true) }
    val lifecycle = activity?.lifecycle
    DisposableEffect(lifecycle) {
        val obs = LifecycleEventObserver { _, ev ->
            when (ev) {
                Lifecycle.Event.ON_PAUSE -> resumed = false
                Lifecycle.Event.ON_RESUME -> resumed = true
                else -> {}
            }
        }
        lifecycle?.addObserver(obs)
        onDispose { lifecycle?.removeObserver(obs) }
    }
    val run = active && resumed
    val latestYear by rememberUpdatedState(year)
    var started by remember(item.id, run) { mutableStateOf(false) }
    var filmwebMedia by remember(item.id, run) { mutableStateOf<String?>(null) }
    var attempt by remember(item.id, run) { mutableStateOf(0) }
    var done by remember(item.id) { mutableStateOf(false) }
    LaunchedEffect(item.id, run) {
        if (!run || done) return@LaunchedEffect
        delay(delayMs)
        filmwebMedia = FilmwebCatalog.trailer(item, latestYear)
        started = true
    }
    val ui = Lang.code()
    val captions = TrailerLogic.wantCaptions(trailerLang, ui)
    val lang = TrailerLogic.langParams(ui, captions)
    val blurEdges = blendIntoBackground && !DevicePerf.reduceVisuals
    val ways = remember(filmwebMedia, key, lang, blurEdges) {
        TrailerLogic.playbackAttempts(filmwebMedia, key, preview = true, lang = lang, blurEdges = blurEdges)
    }
    val way = ways.getOrNull(attempt)?.takeIf { run && started && !done }
    var playing by remember(item.id, way) { mutableStateOf(false) }
    var shown by remember(item.id, way) { mutableStateOf(false) }
    LaunchedEffect(item.id, way) {
        if (way == null) return@LaunchedEffect
        delay(if (way.filmweb) TrailerLogic.FILMWEB_PLAYBACK_WAIT_MS else PREVIEW_ATTEMPT_MS)
        if (!playing) {
            Diag.report(if (way.filmweb) "Trailer preview: Filmweb timed out" else "Trailer preview: way ${attempt + 1} no playback after 10 s")
            attempt++
        }
    }
    LaunchedEffect(way, playing) {
        if (!playing) return@LaunchedEffect
        if (way?.filmweb != true) delay(REVEAL_DELAY_MS)
        shown = true
    }
    if (way == null) return
    val content = remember(activity) { activity?.findViewById<FrameLayout>(android.R.id.content) } ?: return
    androidx.compose.runtime.key(item.id, way) {
        val n = attempt
        val holder = remember { arrayOfNulls<WebView>(1) }
        var box by remember { mutableStateOf<Rect?>(null) }
        DisposableEffect(Unit) {
            onDispose {
                TrailerHole.rect = null
                holder[0]?.let { w ->
                    (w.parent as? ViewGroup)?.removeView(w)
                    w.stopLoading(); w.loadUrl("about:blank"); w.destroy()
                }
                holder[0] = null
            }
        }
        val source = if (way.filmweb) "Filmweb" else "YouTube way ${n + 1}"
        val edges = if (shown && blendIntoBackground) Modifier.trailerEdgeFade(Bg) else Modifier
        Spacer(modifier.then(edges).onGloballyPositioned { lc ->
            box = lc.boundsInRoot()
            val b = lc.boundsInWindow()
            val loc = IntArray(2).also { content.getLocationInWindow(it) }
            // Keep Filmweb's backdrop edges and YouTube's captions inside the visible viewport.
            val keepViewport = if (way.filmweb) blendIntoBackground else captions
            val extra = if (keepViewport) 0 else (b.height * EXTRA_HEIGHT).toInt()
            val lp = FrameLayout.LayoutParams(b.width.toInt(), b.height.toInt() + extra).apply {
                leftMargin = b.left.toInt() - loc[0]; topMargin = b.top.toInt() - loc[1] - extra / 2
            }
            val w = holder[0] ?: WebView(content.context).apply {
                isFocusable = false
                isFocusableInTouchMode = false
                setBackgroundColor(android.graphics.Color.BLACK)
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean =
                        request?.isForMainFrame != false
                }
                webChromeClient = object : WebChromeClient() {
                    override fun onConsoleMessage(m: ConsoleMessage?): Boolean {
                        val msg = m?.message()
                        TrailerLogic.diagLine(msg)?.let { Diag.report("$it (preview $source)") }
                        if (TrailerLogic.isPlaying(msg)) playing = true
                        when {
                            way.filmweb && TrailerLogic.isFilmwebError(msg) -> if (attempt == n) attempt++
                            TrailerLogic.isEnded(msg) || TrailerLogic.isVideoBlocked(TrailerLogic.playerError(msg)) -> done = true
                        }
                        return true
                    }
                }
                loadDataWithBaseURL(way.baseUrl, way.html, "text/html", "utf-8", null)
                holder[0] = this
                // Index 0: under the Compose view, so the page is drawn on top
                content.addView(this, 0, lp)
            }
            val old = w.layoutParams as? FrameLayout.LayoutParams
            if (old != null && (old.width != lp.width || old.height != lp.height || old.leftMargin != lp.leftMargin || old.topMargin != lp.topMargin)) w.layoutParams = lp
        })
        // Read in composition (not only inside SideEffect), so a change of "shown" or of the place recomposes and the hole follows
        val hole = if (shown) box else null
        SideEffect { TrailerHole.rect = hole }
        LaunchedEffect(hole != null) { if (hole != null) Diag.report("Trailer preview: picture shown ($source)") }
    }
}
