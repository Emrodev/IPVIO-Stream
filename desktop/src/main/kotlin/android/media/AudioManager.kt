package android.media

/** Sound of the app. The desktop player sets [mute]; without a player there is no sound to switch off. */
object AudioManager {
    const val STREAM_MUSIC = 3
    const val ADJUST_TOGGLE_MUTE = 101
    const val ADJUST_RAISE = 1
    const val ADJUST_LOWER = -1
    const val FLAG_SHOW_UI = 1
    @Volatile var mute: (() -> Unit)? = null
    /** Volume of the running player, one step: +1 or -1 (phone remote). */
    @Volatile var volume: ((Int) -> Unit)? = null
    @Suppress("UNUSED_PARAMETER")
    fun adjustStreamVolume(stream: Int, direction: Int, flags: Int) { if (direction == ADJUST_TOGGLE_MUTE) mute?.invoke() else if (direction == ADJUST_RAISE || direction == ADJUST_LOWER) volume?.invoke(direction) }
}
