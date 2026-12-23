package com.ipvio.stream

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.sp

// Parts of the app that the first Windows version does not have. The shared screens ask these objects first and then hide the
// button or the row; nothing here pretends to work. The list is in docs/tasks/T-486-W1.md.

// ---- Downloads of films and series

object DownloadStore {
    const val DONE = 100
    val progress = mutableStateMapOf<String, Int>()
    class Entry(val id: String, val title: String, val state: Int, val bytes: Long, val url: String, val percent: Int = 0, val missing: Boolean = false)
    @Suppress("UNUSED_PARAMETER") fun localUrlFor(c: Context, item: Item): String? = null
    @Suppress("UNUSED_PARAMETER") fun hasAny(c: Context): Boolean = false
}

@Suppress("UNUSED_PARAMETER") @Composable fun VodDownloadButton(item: Item, url: String, h: Int) { }
@Suppress("UNUSED_PARAMETER") @Composable fun SeriesDownloadButton(item: Item, eps: List<Episode>, urlOf: (Episode) -> String, h: Int) { }
@Suppress("UNUSED_PARAMETER") @Composable fun DownloadsSettings(ctx: Context) = NotOnWindows()
@Suppress("UNUSED_PARAMETER") @Composable fun DownloadsTab(tab: Int, onTab: (Int) -> Unit, onPlay: (DownloadStore.Entry) -> Unit) = NotOnWindows()
@Suppress("UNUSED_PARAMETER") fun startEpisodeDownload(c: Context, item: Item, ep: Episode, url: String, announce: Boolean = true) =
    AppToast.show(c, NOT_YET, false)

private const val NOT_YET = "Downloads are not part of the Windows version yet."

@Composable
private fun NotOnWindows() = Box(Modifier.fillMaxSize(), Alignment.Center) { Text(raw = true, text = NOT_YET, color = Muted, fontSize = 18.sp) }

// ---- Phone remote. Adding a playlist by phone (PhoneImport) works on its own.

object RemoteHub {
    class Play(val id: String, val season: Int, val ep: Int)
    var playReq by mutableStateOf<Play?>(null)
    val closeTick by mutableIntStateOf(0)
    val active: Boolean get() = false
    val nowLive: Boolean get() = false
    val player: Any? get() = null
    /** The input fields register here; without the phone remote nobody types into them. */
    val fields = PhoneKeyboardLogic.Registry(1)
    fun phoneNear(): Boolean = true   // = no hint that offers the phone as a keyboard
    @Suppress("UNUSED_PARAMETER") fun start(ctx: Context): PhoneImport? = null
}

// ---- VPN, voice search, home rows of Android TV

@Suppress("UNUSED_PARAMETER") @Composable internal fun VpnSection(ctx: Context) { }

@Suppress("UNUSED_PARAMETER")
object VoiceSearch {
    fun available(c: Context): Boolean = false
    fun intent(): Intent = Intent()
    fun result(data: Intent?): String? = null
}

@Suppress("UNUSED_PARAMETER")
object WatchNext {
    data class Request(val id: String, val at: Long)
    var request by mutableStateOf<Request?>(null)
    fun supported(c: Context): Boolean = false
    fun fromIntent(intent: Intent) { }
    fun publish(c: Context) { }
}

@Suppress("UNUSED_PARAMETER")
object PreviewRow {
    data class Request(val id: String, val at: Long)
    var request by mutableStateOf<Request?>(null)
    fun supported(c: Context): Boolean = false
    fun fromIntent(intent: Intent) { }
    fun resolve(c: Context, id: String): Item? = null
    fun publish(c: Context) { }
}

// ---- Things only a phone or a TV box has

/** The billboard picture is drawn by Compose itself; Android's second surface below it does not exist here. */
@Suppress("UNUSED_PARAMETER")
object BillboardSurface {
    val shown: ImageBitmap? get() = null
    val attached: Boolean get() = false
    fun attach(activity: Activity) { }
    fun detach(activity: Activity) { }
    fun show(img: ImageBitmap?) { }
    fun sync(activity: Activity) { }
}

@Suppress("UNUSED_PARAMETER")
object MobilePrefs {
    var landscape by mutableStateOf(true)
    fun isMobile(c: Context): Boolean = false
    fun apply(a: Activity) { }
    fun applySystemBars(a: Activity) { }
    fun set(a: Activity, v: Boolean) { }
}
