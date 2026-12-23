package com.ipvio.stream.desktop.window

import com.ipvio.stream.desktop.player.BackKeyRule

/** Keys of a PC keyboard that matter here; the glue code maps the platform's key events onto them. */
enum class PcKey {
    SPACE, ENTER, ESCAPE, BACKSPACE, LEFT, RIGHT, UP, DOWN, PAGE_UP, PAGE_DOWN, CONTEXT_MENU,
    F, M, F11,
    DIGIT, LETTER,
    MEDIA_PLAY_PAUSE, MEDIA_NEXT, MEDIA_PREVIOUS, MEDIA_STOP,
    OTHER,
}

data class Modifiers(val ctrl: Boolean = false, val alt: Boolean = false, val shift: Boolean = false)

/**
 * Where the key was pressed. [textField]: a field that takes typing has the focus. [player]: the full-screen player is
 * open.
 */
data class KeyContext(val textField: Boolean = false, val player: Boolean = false)

sealed interface KeyAction {
    /** The app gets the key as it is (arrows, digits, letters, anything typed into a field). */
    data object Pass : KeyAction

    /** The app gets this remote key instead. */
    data class Remote(val key: RemoteKey) : KeyAction

    data object ToggleFullScreen : KeyAction
    data object ToggleMute : KeyAction
}

object Shortcuts {
    /** Text fields keep space, digits, letters, Backspace, Enter and the arrows; Esc leaves them like Back does. */
    fun action(key: PcKey, mods: Modifiers = Modifiers(), ctx: KeyContext = KeyContext()): KeyAction {
        // Alt+Enter and Alt+Left are the usual PC shortcuts; every other Ctrl or Alt combination belongs to the system
        // or to the text field (Ctrl+C, AltGr characters)
        if (mods.alt && !mods.ctrl) {
            return when (key) {
                PcKey.ENTER -> KeyAction.ToggleFullScreen
                PcKey.LEFT -> KeyAction.Remote(RemoteKey.BACK)
                else -> KeyAction.Pass
            }
        }
        if (mods.ctrl || mods.alt) return KeyAction.Pass

        val typing = ctx.textField
        return when (key) {
            PcKey.ESCAPE, PcKey.BACKSPACE ->
                if (BackKeyRule.isBack(key == PcKey.ESCAPE, key == PcKey.BACKSPACE, typing)) KeyAction.Remote(RemoteKey.BACK) else KeyAction.Pass
            // The app's long-OK handling only knows the remote's OK key, so Enter is that key outside text fields
            PcKey.ENTER -> if (typing) KeyAction.Pass else KeyAction.Remote(RemoteKey.OK)
            // In the player space pauses even when a button has the focus
            PcKey.SPACE -> if (ctx.player && !typing) KeyAction.Remote(RemoteKey.PLAY_PAUSE) else KeyAction.Pass
            PcKey.F -> if (typing) KeyAction.Pass else KeyAction.ToggleFullScreen
            PcKey.F11 -> KeyAction.ToggleFullScreen
            PcKey.M -> if (typing) KeyAction.Pass else KeyAction.ToggleMute
            PcKey.PAGE_UP -> if (ctx.player && !typing) KeyAction.Remote(RemoteKey.CHANNEL_UP) else KeyAction.Pass
            PcKey.PAGE_DOWN -> if (ctx.player && !typing) KeyAction.Remote(RemoteKey.CHANNEL_DOWN) else KeyAction.Pass
            PcKey.CONTEXT_MENU -> KeyAction.Remote(RemoteKey.MENU)
            PcKey.MEDIA_PLAY_PAUSE -> KeyAction.Remote(RemoteKey.PLAY_PAUSE)
            PcKey.MEDIA_NEXT -> KeyAction.Remote(RemoteKey.NEXT)
            PcKey.MEDIA_PREVIOUS -> KeyAction.Remote(RemoteKey.PREVIOUS)
            PcKey.MEDIA_STOP -> if (ctx.player) KeyAction.Remote(RemoteKey.BACK) else KeyAction.Pass
            PcKey.LEFT, PcKey.RIGHT, PcKey.UP, PcKey.DOWN, PcKey.DIGIT, PcKey.LETTER, PcKey.OTHER -> KeyAction.Pass
        }
    }

    /** Windows virtual key codes of the media keys, which Java does not report by itself. */
    fun mediaKey(windowsVk: Int): PcKey? = when (windowsVk) {
        0xB0 -> PcKey.MEDIA_NEXT
        0xB1 -> PcKey.MEDIA_PREVIOUS
        0xB2 -> PcKey.MEDIA_STOP
        0xB3 -> PcKey.MEDIA_PLAY_PAUSE
        else -> null
    }
}
