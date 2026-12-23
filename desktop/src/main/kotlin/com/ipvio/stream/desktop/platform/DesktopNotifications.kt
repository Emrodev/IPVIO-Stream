package com.ipvio.stream.desktop.platform

import android.app.Notification
import android.content.Context
import android.content.DesktopContext
import android.os.Handler
import android.os.Looper
import com.ipvio.stream.AppToast

/** Messages of the background parts show as the app's own toast. W3 or W4 can put the notes of Windows here. */
object DesktopNotifications {
    @Volatile var sink: (title: String, text: String) -> Unit = { title, text ->
        AppToast.show(DesktopContext, if (text.isBlank()) title else "$title · $text", true)
    }

    fun show(n: Notification) { Handler(Looper.getMainLooper()).post { sink(n.title, n.text) } }

    /** [AppToast] calls Android's toast while its own place is not on screen yet; then the text waits a moment for it. */
    fun toast(c: Context, text: String, long: Boolean) = later(c, text, long, 20)

    private fun later(c: Context, text: String, long: Boolean, tries: Int) {
        Handler(Looper.getMainLooper()).postDelayed({
            when {
                AppToast.hosted -> AppToast.show(c, text, long)
                tries > 0 -> later(c, text, long, tries - 1)
                else -> AppLog.line('I', "Toast", text)
            }
        }, 250)
    }
}
