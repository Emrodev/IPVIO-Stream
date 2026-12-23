package com.ipvio.stream.desktop.window

/**
 * A PC keyboard sends a held key as more key-down events without a repeat count; the app's key handlers expect Android's
 * count (0 for a new press). This counts it. [reset] when the window loses the focus, because the release is then lost.
 */
class KeyRepeat {
    private val held = HashMap<Int, Int>()

    fun down(keyCode: Int): Int {
        val count = held[keyCode]?.plus(1) ?: 0
        held[keyCode] = count
        return count
    }

    fun up(keyCode: Int) {
        held.remove(keyCode)
    }

    fun reset() = held.clear()
}
