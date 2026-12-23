package com.ipvio.stream.desktop.window

import com.sun.jna.platform.win32.User32
import com.sun.jna.platform.win32.WinUser
import javax.swing.SwingUtilities
import kotlin.concurrent.thread

/**
 * The keyboard's media keys on Windows (T-486, W3). Java does not report them, so they are taken as hot keys, and only
 * while the app's window has the focus: otherwise other players keep them. Not tried on a real PC yet.
 */
object MediaKeys {
    private const val WM_HOTKEY = 0x0312
    private const val MOD_NOREPEAT = 0x4000
    private const val PM_REMOVE = 0x0001
    private const val WAIT_MS = 30L
    /** Next, previous, stop, play/pause. */
    private val codes = intArrayOf(0xB0, 0xB1, 0xB2, 0xB3)

    @Volatile var focused = false

    /** Starts listening once. [onKey] is called on the UI thread. Does nothing on other systems. */
    fun start(onKey: (PcKey) -> Unit) {
        if (!System.getProperty("os.name").startsWith("Windows")) return
        thread(isDaemon = true, name = "media-keys") {
            runCatching { listen(onKey) }
        }
    }

    /** Windows delivers a hot key to the thread that registered it, so all calls stay on this one. */
    private fun listen(onKey: (PcKey) -> Unit) {
        val user = User32.INSTANCE
        val message = WinUser.MSG()
        var registered = false
        while (true) {
            if (focused != registered) {
                registered = focused
                for (code in codes) {
                    if (registered) user.RegisterHotKey(null, code, MOD_NOREPEAT, code)
                    else user.UnregisterHotKey(null, code)
                }
            }
            while (user.PeekMessage(message, null, 0, 0, PM_REMOVE)) {
                if (message.message != WM_HOTKEY) continue
                val key = Shortcuts.mediaKey(message.wParam.toInt()) ?: continue
                SwingUtilities.invokeLater { onKey(key) }
            }
            Thread.sleep(WAIT_MS)
        }
    }
}
