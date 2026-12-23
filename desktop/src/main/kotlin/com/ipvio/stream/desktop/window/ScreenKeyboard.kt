package com.ipvio.stream.desktop.window

/**
 * The app types with its own keyboard on screen (search and other inputs), not with a text field. So that a PC keyboard
 * works there, a typed character presses the on-screen key with that label. Pure rules; the labels come from the screen.
 */
object ScreenKeyboard {
    /** Fewer single letters than this on screen are not a keyboard (a number pad has none). */
    const val MIN_LETTERS = 20

    fun isKeyboard(labels: List<String>): Boolean = labels.filter { it.length == 1 && it[0].isLetter() }.distinct().size >= MIN_LETTERS

    /** The index of the key [typed] stands for, or null: then the character goes its normal way. */
    fun keyFor(typed: Char, labels: List<String>): Int? =
        labels.indexOfFirst { it.length == 1 && it[0].equals(typed, ignoreCase = true) }.takeIf { it >= 0 }
}
