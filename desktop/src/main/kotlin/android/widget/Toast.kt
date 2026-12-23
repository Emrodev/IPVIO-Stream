package android.widget

import android.content.Context

/** A short text over the app: the app's own toast. */
class Toast private constructor(private val c: Context, private val text: String, private val long: Boolean) {
    fun show() = com.ipvio.stream.desktop.platform.DesktopNotifications.toast(c, text, long)
    companion object {
        const val LENGTH_SHORT = 0
        const val LENGTH_LONG = 1
        @JvmStatic fun makeText(c: Context, text: CharSequence, length: Int) = Toast(c, text.toString(), length == LENGTH_LONG)
    }
}
