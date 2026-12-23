package com.ipvio.stream.desktop.platform

import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.nativeKeyCode
import java.awt.Component
import java.awt.KeyboardFocusManager
import java.awt.event.KeyEvent as Awt
import android.view.KeyEvent as Droid

/**
 * Turns the keyboard into the remote the shared UI knows (T-486). Every key becomes an Android event first and goes through
 * `MainActivity.dispatchKeyEvent`, exactly like a real remote; from there [send] hands it to Compose with the key the UI asks
 * for: Enter as OK (long OK works), Esc as Back. The phone remote uses the same way in.
 */
object KeyTracker {
    private var activity: ComponentActivity? = null
    private val held = HashMap<Int, Int>()
    private var source: Awt? = null

    /** The event Compose is handling now; the UI asks it for the repeat count (see `NativeKeys.kt`). */
    @Volatile var current: Droid = Droid(0, 0, Droid.ACTION_DOWN, Droid.KEYCODE_UNKNOWN, 0)
        private set

    /** [first] sees every key before the app does. */
    fun install(a: ComponentActivity, first: (Awt) -> Boolean) {
        activity = a
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher { e -> first(e) || onAwt(e) }
    }

    /** Forgets held keys, for example when the window loses the keyboard while one is down. */
    fun reset() = held.clear()

    private fun onAwt(e: Awt): Boolean {
        val a = activity ?: return false
        if (e.id == Awt.KEY_TYPED) return false
        val down = e.id == Awt.KEY_PRESSED
        val repeat = if (down) (held[e.keyCode] ?: -1) + 1 else 0
        if (down) held[e.keyCode] = repeat else held.remove(e.keyCode)
        val t = SystemClock.uptimeMillis()
        val typing = e.component?.inputMethodRequests != null && KeyMap.leaveToText(e.keyCode)
        val code = KeyMap.droid(e.keyCode)
        val d = Droid(t, t, if (down) Droid.ACTION_DOWN else Droid.ACTION_UP, code, repeat)
        // Text fields, shortcuts with Ctrl or Alt and keys without a meaning for the remote go to Compose unchanged
        if (typing || code == Droid.KEYCODE_UNKNOWN || e.isControlDown || e.isAltDown || e.isMetaDown) { current = d; return false }
        source = e
        try { a.dispatchKeyEvent(d) } finally { source = null }
        e.consume()
        return true
    }

    /** Compose's number for an Android key; 0 = Compose has none. */
    private fun composeCode(code: Int): Int = when (code) {
        Droid.KEYCODE_DPAD_UP -> Key.DirectionUp
        Droid.KEYCODE_DPAD_DOWN -> Key.DirectionDown
        Droid.KEYCODE_DPAD_LEFT -> Key.DirectionLeft
        Droid.KEYCODE_DPAD_RIGHT -> Key.DirectionRight
        Droid.KEYCODE_DPAD_CENTER -> Key.DirectionCenter
        Droid.KEYCODE_ENTER, Droid.KEYCODE_NUMPAD_ENTER -> Key.Enter
        Droid.KEYCODE_BACK -> Key.Back
        Droid.KEYCODE_MENU -> Key.Menu
        Droid.KEYCODE_SPACE -> Key.Spacebar
        Droid.KEYCODE_DEL -> Key.Backspace
        Droid.KEYCODE_PAGE_UP -> Key.PageUp
        Droid.KEYCODE_PAGE_DOWN -> Key.PageDown
        Droid.KEYCODE_CHANNEL_UP -> Key.ChannelUp
        Droid.KEYCODE_CHANNEL_DOWN -> Key.ChannelDown
        Droid.KEYCODE_MEDIA_PLAY_PAUSE -> Key.MediaPlayPause
        Droid.KEYCODE_PROG_RED -> Key.ProgramRed
        Droid.KEYCODE_PROG_GREEN -> Key.ProgramGreen
        Droid.KEYCODE_PROG_YELLOW -> Key.ProgramYellow
        Droid.KEYCODE_PROG_BLUE -> Key.ProgramBlue
        in Droid.KEYCODE_0..Droid.KEYCODE_9 -> DIGITS[code - Droid.KEYCODE_0]
        in Droid.KEYCODE_NUMPAD_0..Droid.KEYCODE_NUMPAD_9 -> DIGITS[code - Droid.KEYCODE_NUMPAD_0]
        else -> null
    }?.nativeKeyCode ?: 0

    private val DIGITS = listOf(Key.Zero, Key.One, Key.Two, Key.Three, Key.Four, Key.Five, Key.Six, Key.Seven, Key.Eight, Key.Nine)

    /** Sends the event into the window. True when something on screen used it. UI thread. */
    fun send(d: Droid): Boolean {
        val to = source?.component ?: KeyboardFocusManager.getCurrentKeyboardFocusManager().focusOwner ?: return false
        current = d
        val code = composeCode(d.keyCode)
        if (code == 0) return false
        if (pass(to, d, code)) return true
        if (d.action != Droid.ACTION_DOWN) return false
        return when (d.keyCode) {
            Droid.KEYCODE_DPAD_UP -> move(FocusDirection.Up)
            Droid.KEYCODE_DPAD_DOWN -> move(FocusDirection.Down)
            Droid.KEYCODE_DPAD_LEFT -> move(FocusDirection.Left)
            Droid.KEYCODE_DPAD_RIGHT -> move(FocusDirection.Right)
            Droid.KEYCODE_BACK -> d.repeatCount == 0 && back(to, d)
            else -> false
        }
    }

    /** Arrow keys that no key handler took move the focus. Android does this in its Compose view, the desktop version does not. */
    private fun move(to: FocusDirection): Boolean {
        val l = KeyLayers.top ?: return false
        return l.focus.moveFocus(if (l.hasFocus) to else FocusDirection.Next)
    }

    /** Back that no key handler took: the newest handler, or the open dialog when the handler belongs to the page behind it. */
    private fun back(to: Component, d: Droid): Boolean {
        val b = activity?.onBackPressedDispatcher ?: return false
        if (KeyLayers.above && b.top()?.layer !== KeyLayers.top?.focus) {
            pass(to, d, Awt.VK_ESCAPE)
            pass(to, Droid(d.downTime, d.eventTime, Droid.ACTION_UP, d.keyCode, 0), Awt.VK_ESCAPE)
        } else b.onBackPressed()
        return true
    }

    private fun pass(to: Component, d: Droid, code: Int): Boolean {
        val s = source
        val e = Awt(to, if (d.action == Droid.ACTION_DOWN) Awt.KEY_PRESSED else Awt.KEY_RELEASED, s?.`when` ?: System.currentTimeMillis(),
            s?.modifiersEx ?: 0, code, Awt.CHAR_UNDEFINED, Awt.KEY_LOCATION_STANDARD)
        KeyboardFocusManager.getCurrentKeyboardFocusManager().redispatchEvent(to, e)
        return e.isConsumed
    }
}
