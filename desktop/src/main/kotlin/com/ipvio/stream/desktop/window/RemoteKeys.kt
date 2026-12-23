package com.ipvio.stream.desktop.window

/**
 * The remote keys the app already understands. Mouse and keyboard are turned into these; [code] is Android's key code, the
 * way the app gets every key (`MainActivity.dispatchKeyEvent`).
 */
enum class RemoteKey(val code: Int) {
    UP(19),
    DOWN(20),
    LEFT(21),
    RIGHT(22),
    OK(23),
    BACK(4),
    MENU(82),
    PLAY_PAUSE(85),
    NEXT(87),
    PREVIOUS(88),
    CHANNEL_UP(166),
    CHANNEL_DOWN(167),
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
