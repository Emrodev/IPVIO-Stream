package com.ipvio.stream

/**
 * T-224h: decisions of the player on phone and tablet (pure logic, no Android, JVM tests in `PlayerTouchLogicTest`).
 *
 * Every function returns the value the TV code path has always used when `touch` is false, so the player on TV and Fire TV
 * does not change.
 */
object PlayerTouchLogic {
    /** What a single tap on the picture does. */
    enum class TapAction { TOGGLE_CONTROLS, CLOSE_PANEL, CLOSE_CHANNELS, NONE }

    /**
     * V5: TV (no touch): a tap toggles the control bar only while nothing is open (unchanged). Touch: a tap on the picture closes an
     * open panel or the channel list first; the guide has its own close button, so a tap does nothing there.
     */
    fun tapAction(touch: Boolean, boomer: Boolean, panelOpen: Boolean, channelsOpen: Boolean, guideOpen: Boolean): TapAction = when {
        touch && panelOpen -> TapAction.CLOSE_PANEL
        touch && channelsOpen -> TapAction.CLOSE_CHANNELS
        panelOpen || channelsOpen || guideOpen -> TapAction.NONE
        boomer -> TapAction.NONE
        else -> TapAction.TOGGLE_CONTROLS
    }

    /**
     * V3: key of the tap and double-tap detector. The detector keeps its lambdas until the key changes; `zap()` and the seek step were
     * those of the first composition. On touch the key follows the playing item and the seek step; on TV it is a constant (before).
     */
    fun gestureKey(touch: Boolean, itemId: String, stepMs: Long): String = if (touch) "$itemId|$stepMs" else ""

    /** V4: a pointer event restarts the hide timer at most every [minGapMs] (the timer is in seconds). */
    fun shouldPing(lastMs: Long, nowMs: Long, minGapMs: Long = 250L): Boolean = nowMs - lastMs >= minGapMs

    /**
     * V6: highest height of a panel in app dp. TV: the screen height in dp minus the margin (as before). Touch: the app draws with a
     * scaled density (phone about 0.72), so the real screen height must be divided by the factor to get app dp; before, the panel was
     * cut at about 60 % of the screen.
     */
    fun panelMaxDp(touch: Boolean, screenHeightDp: Int, uiFactor: Float, marginDp: Int, floorDp: Int): Int {
        val h = if (touch && uiFactor > 0f) Math.round(screenHeightDp / uiFactor) else screenHeightDp
        return (h - marginDp).coerceAtLeast(floorDp)
    }

    /**
     * V10: new start of the guide time window (epoch seconds) after a horizontal drag of [dxPx] pixels. Dragging to the right shows
     * earlier times. [pxPerMinute] is the grid scale in pixels. The result stays between [minStart] and [maxStart].
     */
    fun dragWindow(winStart: Long, dxPx: Float, pxPerMinute: Float, minStart: Long, maxStart: Long): Long {
        if (pxPerMinute <= 0f) return winStart
        val high = maxOf(minStart, maxStart)
        val moved = winStart - Math.round(dxPx / pxPerMinute * 60f)
        return moved.coerceIn(minStart, high)
    }
}
