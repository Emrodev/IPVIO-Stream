package com.ipvio.stream.desktop.platform

import android.view.Window
import android.view.WindowManager
import com.sun.jna.platform.win32.Kernel32
import com.sun.jna.platform.win32.WinBase

/** Keeps the screen on while the shared code asks for it (`FLAG_KEEP_SCREEN_ON`, set during playback). */
object StayAwake {
    private var on = false

    fun follow(w: Window) { w.onFlags = { set(it and WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON != 0) } }

    /** Windows ties the wish to the calling thread; the flags always change on the UI thread, which lives as long as the app. */
    private fun set(v: Boolean) {
        if (v == on) return
        on = v
        if (!DesktopPaths.isWindows) return
        val f = if (v) WinBase.ES_CONTINUOUS or WinBase.ES_DISPLAY_REQUIRED or WinBase.ES_SYSTEM_REQUIRED else WinBase.ES_CONTINUOUS
        runCatching { Kernel32.INSTANCE.SetThreadExecutionState(f) }.onFailure { AppLog.line('W', "App", "screen stays on: " + it.javaClass.simpleName) }
    }
}
