package com.ipvio.stream.desktop.player.multi

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.ipvio.stream.Item
import com.ipvio.stream.desktop.player.MpvEngine

/** The second picture of the player, as `second` and `pickSecond` in Android's PlayerScreen. */
internal class DualState {
    var second by mutableStateOf<Item?>(null)

    /** The next channel picked in the channel list becomes the second picture. */
    var pick by mutableStateOf(false)

    /** The chosen row of the menu of the second picture. */
    var menuSel by mutableIntStateOf(0)

    /** True when [picked] was taken as the second picture, so the list must not switch the main one. */
    fun take(picked: Item): Boolean {
        if (!pick) return false
        pick = false
        second = picked
        return true
    }
}

/** Mutes the main player while the second picture has the sound, and gives its sound back as it was. */
internal class MainSound(private val main: MpvEngine) {
    private var before: String? = null

    fun follow(secondHasSound: Boolean) {
        if (secondHasSound) {
            if (before == null) before = main.property("mute") ?: "no"
            main.setProperty("mute", "yes")
        } else {
            before?.let { main.setProperty("mute", it) }
            before = null
        }
    }
}
