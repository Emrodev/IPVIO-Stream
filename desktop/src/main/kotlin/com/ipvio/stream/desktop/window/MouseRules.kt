package com.ipvio.stream.desktop.window

/** Mouse buttons as far as they matter: [BACK] and [FORWARD] are the side buttons. */
enum class MouseButton { PRIMARY, SECONDARY, MIDDLE, BACK, FORWARD }

/** What lies under the pointer. */
enum class PointerArea {
    /** The picture of the player with no panel or list on top. */
    PICTURE_LIVE,
    PICTURE_VOD,

    /** A live channel that is stuck: its picture has buttons to click (T-489); the wheel still changes the channel. */
    PICTURE_LIVE_BUTTONS,

    /** A row that scrolls sideways (posters, chips). */
    ROW,

    /** A list or grid that scrolls up and down, and everything else. */
    LIST,
}

sealed interface MouseAction {
    /** The normal click or scroll of the toolkit. */
    data object Default : MouseAction

    /** Nothing happens. */
    data object Ignore : MouseAction

    /** Send these remote keys to the focused element. */
    data class Keys(val steps: List<RemoteKeyStep>) : MouseAction

    /** Send these remote keys, then switch between full screen and window. */
    data class KeysAndFullScreen(val steps: List<RemoteKeyStep>) : MouseAction

    /** Scroll the row under the pointer sideways by this many wheel notches (positive = to the right). */
    data class ScrollRow(val notches: Float) : MouseAction
}

object MouseRules {
    /**
     * What the pointer is over. [picture] = the player's uncovered picture, else null. A sideways row only counts as a row
     * when nothing around it scrolls up and down: on a page of rows the wheel scrolls the page, as everywhere on a PC.
     */
    fun areaOf(picture: PointerArea?, overSidewaysRow: Boolean, pageScrollsUpDown: Boolean): PointerArea = when {
        picture != null -> picture
        overSidewaysRow && !pageScrollsUpDown -> PointerArea.ROW
        else -> PointerArea.LIST
    }

    /**
     * A click. Right click = long OK on the element under the pointer (the glue code gives it the focus first). The side
     * button "back" = Back. On the picture a click is OK; the second click of a double click also switches full screen, so
     * the two OKs cancel each other and only the window changes.
     */
    fun click(button: MouseButton, area: PointerArea, clickCount: Int, longOkMs: Long): MouseAction = when (button) {
        MouseButton.SECONDARY -> MouseAction.Keys(RemoteSteps.longPress(RemoteKey.OK, longOkMs))
        MouseButton.BACK -> MouseAction.Keys(RemoteSteps.tap(RemoteKey.BACK))
        MouseButton.MIDDLE, MouseButton.FORWARD -> MouseAction.Ignore
        MouseButton.PRIMARY -> when {
            area != PointerArea.PICTURE_LIVE && area != PointerArea.PICTURE_VOD -> MouseAction.Default
            clickCount == 2 -> MouseAction.KeysAndFullScreen(RemoteSteps.tap(RemoteKey.OK))
            else -> MouseAction.Keys(RemoteSteps.tap(RemoteKey.OK))
        }
    }
}

/**
 * The wheel. Lists scroll by themselves. A sideways row gets the up/down wheel turned sideways, without moving the focus:
 * Left at the start of a row would open the sidebar. On the live picture one notch is one channel (wheel up = the remote's
 * Up, so the setting "Up goes to the next channel" applies), at most one per [ZAP_GAP_MS] so a touch pad cannot run
 * through the channel list. Not thread-safe: UI thread only.
 */
class WheelRules {
    private var collected = 0f
    private var lastZap: Long? = null

    /** [vertical] and [horizontal] in notches; positive = down and right, as the toolkit reports them. */
    fun scroll(area: PointerArea, vertical: Float, horizontal: Float, nowMs: Long): MouseAction = when (area) {
        PointerArea.LIST, PointerArea.PICTURE_VOD -> MouseAction.Default
        PointerArea.ROW ->
            if (horizontal != 0f || vertical == 0f) MouseAction.Default else MouseAction.ScrollRow(vertical)
        PointerArea.PICTURE_LIVE, PointerArea.PICTURE_LIVE_BUTTONS -> zap(vertical, nowMs)
    }

    private fun zap(vertical: Float, nowMs: Long): MouseAction {
        // A turn in the other direction starts over
        if (vertical * collected < 0f) collected = 0f
        collected += vertical
        if (kotlin.math.abs(collected) < 1f) return MouseAction.Ignore
        val key = if (collected < 0f) RemoteKey.UP else RemoteKey.DOWN
        collected = 0f
        val last = lastZap
        if (last != null && nowMs - last < ZAP_GAP_MS) return MouseAction.Ignore
        lastZap = nowMs
        return MouseAction.Keys(RemoteSteps.tap(key))
    }

    companion object {
        const val ZAP_GAP_MS = 250L
    }
}
