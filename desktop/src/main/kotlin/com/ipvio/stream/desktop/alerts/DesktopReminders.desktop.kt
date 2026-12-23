package com.ipvio.stream

import android.content.Context
import java.awt.Frame
import java.awt.Taskbar
import java.awt.Window

/**
 * T-486: what happens when the alarm of a programme reminder rings on Windows. The build sends the call of [Reminders.fire]
 * here (class RedirectCalls).
 *
 * The app only rings while it runs, and then the card inside the window (MainActivity, "Switch") takes over, also after the
 * window was minimized: the reminder stays open until that card shows it. Android's way for a hidden app, a system
 * notification, would end in a short message nobody sees. No new alarm is set here: for a reminder that is due and not yet
 * shown the next alarm is "now", which would ring again and again.
 */
object DesktopReminders {
    /** For tests. */
    @Volatile var rang = 0
        private set

    @JvmStatic
    fun fire(reminders: Reminders, c: Context) {
        reminders.init(c)
        rang++
        if (reminders.pending(System.currentTimeMillis() / 1000).isNotEmpty()) flashTaskbar()
    }

    /** The button in the task bar blinks while the window is not in front. */
    private fun flashTaskbar() {
        runCatching {
            if (!Taskbar.isTaskbarSupported()) return
            val bar = Taskbar.getTaskbar()
            if (!bar.isSupported(Taskbar.Feature.USER_ATTENTION_WINDOW)) return
            val window = Window.getWindows().firstOrNull { it is Frame && it.isShowing } ?: return
            if (!window.isActive) bar.requestWindowUserAttention(window)
        }
    }
}
