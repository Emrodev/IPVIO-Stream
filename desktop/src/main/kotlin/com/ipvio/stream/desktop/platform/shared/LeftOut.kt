package com.ipvio.stream

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap

// Parts of the app that the first Windows version does not have. The shared screens ask these objects first and then hide the
// button or the row; nothing here pretends to work. The list is in docs/tasks/T-486-W1.md.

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
