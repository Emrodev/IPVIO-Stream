package com.ipvio.stream.desktop.window

/**
 * The remote keys the app already understands. Mouse and keyboard are turned into these; the glue code hands them to the
 * app as the Compose keys named in [composeName].
 */
enum class RemoteKey(val composeName: String) {
    UP("DirectionUp"),
    DOWN("DirectionDown"),
    LEFT("DirectionLeft"),
    RIGHT("DirectionRight"),
    OK("DirectionCenter"),
    BACK("Back"),
    MENU("Menu"),
    PLAY_PAUSE("MediaPlayPause"),
    NEXT("MediaNext"),
    PREVIOUS("MediaPrevious"),
    CHANNEL_UP("ChannelUp"),
    CHANNEL_DOWN("ChannelDown"),
}

/** One synthetic key event: wait [delayMs], then send [key] down or up with the Android-like [repeatCount]. */
data class RemoteKeyStep(val delayMs: Long, val key: RemoteKey, val down: Boolean, val repeatCount: Int = 0)

object RemoteSteps {
    /** A short press. */
    fun tap(key: RemoteKey): List<RemoteKeyStep> = listOf(RemoteKeyStep(0, key, true), RemoteKeyStep(0, key, false))

    /**
     * A held key (right click = long OK). The app knows a long press in two ways: its own timer (`LONG_OK_MS` in `Keys.kt`,
     * started by the first key down) and the first key repeat (`LongOkLogic`, the player). The repeat therefore comes after
     * [holdMs] plus a margin, and the release follows it.
     */
    fun longPress(key: RemoteKey, holdMs: Long, marginMs: Long = 50): List<RemoteKeyStep> = listOf(
        RemoteKeyStep(0, key, true),
        RemoteKeyStep(holdMs + marginMs, key, true, repeatCount = 1),
        RemoteKeyStep(0, key, false),
    )
}
