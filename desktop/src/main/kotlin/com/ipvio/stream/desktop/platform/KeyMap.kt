package com.ipvio.stream.desktop.platform

import java.awt.event.KeyEvent as Awt
import android.view.KeyEvent as Droid

/** Keys of the keyboard in Android's numbers. Pure; more keys (channel, colour, player) are added here by W3. */
object KeyMap {
    private val table = mapOf(
        Awt.VK_UP to Droid.KEYCODE_DPAD_UP, Awt.VK_DOWN to Droid.KEYCODE_DPAD_DOWN, Awt.VK_LEFT to Droid.KEYCODE_DPAD_LEFT,
        Awt.VK_RIGHT to Droid.KEYCODE_DPAD_RIGHT, Awt.VK_KP_UP to Droid.KEYCODE_DPAD_UP, Awt.VK_KP_DOWN to Droid.KEYCODE_DPAD_DOWN,
        Awt.VK_KP_LEFT to Droid.KEYCODE_DPAD_LEFT, Awt.VK_KP_RIGHT to Droid.KEYCODE_DPAD_RIGHT,
        Awt.VK_ENTER to Droid.KEYCODE_DPAD_CENTER, Awt.VK_ESCAPE to Droid.KEYCODE_BACK, Awt.VK_CONTEXT_MENU to Droid.KEYCODE_MENU,
        Awt.VK_PAGE_UP to Droid.KEYCODE_PAGE_UP, Awt.VK_PAGE_DOWN to Droid.KEYCODE_PAGE_DOWN, Awt.VK_SPACE to Droid.KEYCODE_SPACE,
        Awt.VK_BACK_SPACE to Droid.KEYCODE_DEL
    )

    fun droid(vk: Int): Int = when (vk) {
        in Awt.VK_0..Awt.VK_9 -> Droid.KEYCODE_0 + (vk - Awt.VK_0)
        in Awt.VK_NUMPAD0..Awt.VK_NUMPAD9 -> Droid.KEYCODE_NUMPAD_0 + (vk - Awt.VK_NUMPAD0)
        else -> table[vk] ?: Droid.KEYCODE_UNKNOWN
    }

    /** Keys that mean typing while a text field has the cursor: they go to the field as they are. */
    fun leaveToText(vk: Int): Boolean = vk != Awt.VK_ESCAPE && vk != Awt.VK_UP && vk != Awt.VK_DOWN
}
