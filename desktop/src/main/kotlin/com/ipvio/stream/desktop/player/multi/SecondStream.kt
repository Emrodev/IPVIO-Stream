// The package of the Android function it replaces (DualView.kt is not compiled on the desktop): MultiView.kt calls it unchanged
package com.ipvio.stream

import android.app.ActivityManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ipvio.stream.desktop.player.DesktopPlayer
import com.ipvio.stream.desktop.player.EndReason
import com.ipvio.stream.desktop.player.MpvEngine
import com.ipvio.stream.desktop.player.MpvEvent
import com.ipvio.stream.desktop.player.MpvSetup
import com.ipvio.stream.desktop.player.StreamRequest
import com.ipvio.stream.desktop.player.engine.MpvPicture
import com.ipvio.stream.desktop.player.multi.TileRetry
import com.ipvio.stream.desktop.player.multi.TileRules
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

/**
 * One extra live picture (dual view, a tile of the multi view) on its own mpv, with the look and the rules of the Android
 * function of the same name. Only the picture with [audioOn] has sound.
 */
@Composable
internal fun SecondStream(item: Item, split: Boolean, audioOn: Boolean, modifier: Modifier, small: Boolean = false, grid: Boolean = false, startDelayMs: Long = 0L) {
    val ctx = LocalContext.current
    var mpv by remember { mutableStateOf<MpvEngine?>(null) }
    var failed by remember { mutableStateOf(false) }
    var tip by remember { mutableStateOf("") }
    var attempt by remember { mutableIntStateOf(0) }
    // Counts the ends of the running picture; mpv reports them on its own thread
    var ended by remember { mutableIntStateOf(0) }
    var request by remember { mutableStateOf<StreamRequest?>(null) }
    val retry = remember { TileRetry() }
    DisposableEffect(Unit) {
        val preview = DesktopPlayer.holdPreview()
        val engine = DesktopPlayer.openPicture(maxPictures(ctx), small)
        mpv = engine
        if (engine == null) failed = true
        onDispose {
            engine?.let(DesktopPlayer::closePicture)
            preview.close()
        }
    }
    val engine = mpv
    if (engine != null) {
        DisposableEffect(engine) {
            val events = engine.events { event ->
                when {
                    event == MpvEvent.PlaybackRestart -> retry.playing(System.currentTimeMillis())
                    // A stop is the change to another channel; a live channel that ends has failed like one with an error
                    event is MpvEvent.EndFile && (event.reason == EndReason.ERROR || event.reason == EndReason.EOF) -> ended++
                }
            }
            onDispose { events.close() }
        }
        LaunchedEffect(engine, item.url) {
            // Staggered start: the tiles of a grid do not all open their connections at the same moment
            if (startDelayMs > 0 && attempt == 0) delay(startDelayMs)
            retry.reset()
            attempt++
        }
        LaunchedEffect(engine, attempt) {
            if (attempt == 0) return@LaunchedEffect
            failed = false
            tip = ""
            // Stalker portal: fetch the real address from the portal only now
            val address = runCatching { if (StalkerLogic.isItem(item.url)) StalkerApi.resolve(ctx, item.url) else item.url }.getOrNull()
            if (address == null) {
                failed = true
                return@LaunchedEffect
            }
            // A recording of the same channel shares its connection
            val next = MpvSetup.request(DownloadStore.playAddress(address), PlayerUaHttp.sources(ctx), BuildConfig.VERSION_NAME)
            request = next
            engine.setProperty("mute", if (audioOn) "no" else "yes")
            MpvSetup.setStartReserve(engine, 0)
            MpvSetup.open(engine, next, extra = mapOf("sid" to "no", "hls-bitrate" to TileRules.hlsBitrate(small, grid, audioOn)))
        }
        LaunchedEffect(engine, ended) {
            if (ended == 0) return@LaunchedEffect
            if (retry.again(System.currentTimeMillis())) {
                delay(TileRules.RETRY_DELAY_MS)
                attempt++
            } else {
                // Only the first mpv of the program reports HTTP status lines, so the address is asked once more
                tip = TileRules.tip(request?.let { withContext(Dispatchers.IO) { pictureStatus(it) } } ?: 0)
                failed = true
            }
        }
        LaunchedEffect(engine, audioOn) { engine.setProperty("mute", if (audioOn) "no" else "yes") }
    }
    val shape = RoundedCornerShape(if (split) 0.dp else DS.RadiusCard)
    Box(modifier.clip(shape).background(Color.Black).border(if (split) 0.dp else 2.dp, if (audioOn) Accent2 else DS.GlassLine, shape)) {
        if (engine != null) MpvPicture(engine, Modifier.fillMaxSize())
        Row(
            Modifier.align(Alignment.TopStart).padding(8.dp).clip(RoundedCornerShape(DS.RadiusSign)).background(KeyWell).padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (audioOn) AppIcon(AIcon.Music, Accent2, size = 14.dp)
            Text(raw = true, text = item.title, color = Color.White, fontSize = DS.TextSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (failed) Box(Modifier.fillMaxSize().background(DS.Scrim), contentAlignment = Alignment.Center) {
            Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Zusatzbild nicht abspielbar", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                if (tip.isNotEmpty()) Text(tip, color = Tok.TextMid, fontSize = 12.sp, textAlign = TextAlign.Center, maxLines = 4)
            }
        }
    }
}

private fun maxPictures(ctx: Context): Int {
    val info = ActivityManager.MemoryInfo()
    (ctx.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager)?.getMemoryInfo(info)
    return TileRules.maxPictures(Runtime.getRuntime().availableProcessors(), info.totalMem / (1024 * 1024))
}

private val statusHttp by lazy { OkHttpClient.Builder().connectTimeout(8, TimeUnit.SECONDS).readTimeout(8, TimeUnit.SECONDS).build() }

/** The provider's answer to the address, 0 = none. The body is not read. */
internal fun pictureStatus(request: StreamRequest): Int = runCatching {
    val call = Request.Builder().url(request.url).header("User-Agent", request.userAgent)
    request.referrer?.let { call.header("Referer", it) }
    request.headers.forEach { (name, value) -> call.header(name, value) }
    statusHttp.newCall(call.build()).execute().use { it.code }
}.getOrDefault(0)
