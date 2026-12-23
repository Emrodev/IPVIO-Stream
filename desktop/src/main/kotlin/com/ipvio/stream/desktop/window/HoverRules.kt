/*
 * Pointer rules of the Windows app (T-486, W3).
 *
 * The auto-hiding pointer follows VesperTV (https://github.com/NoXqc/VesperTV), `lib/services/desktop_controls_auto_hide.dart`,
 * Copyright (C) the VesperTV authors, GPL-3.0; written anew for IPVIO Stream (GPL-3.0).
 */
package com.ipvio.stream.desktop.window

import kotlin.math.abs

/**
 * The app is focus driven: the mouse moves the same focus the arrow keys move. It may only do that when the viewer really
 * moved the mouse; a list that scrolls under a resting pointer (arrow keys, wheel) must not pull the focus away.
 */
class HoverRules(private val slopPx: Float = 4f) {
    private var restX = Float.NaN
    private var restY = Float.NaN
    private var keyboardOwnsFocus = false

    /** A key or the wheel moved the focus or the content. */
    fun keyUsed() {
        keyboardOwnsFocus = true
    }

    /** True when the element under the pointer may take the focus. */
    fun pointerAt(x: Float, y: Float): Boolean {
        if (restX.isNaN()) {
            restX = x
            restY = y
            return false
        }
        val moved = abs(x - restX) >= slopPx || abs(y - restY) >= slopPx
        if (!moved) return !keyboardOwnsFocus
        restX = x
        restY = y
        keyboardOwnsFocus = false
        return true
    }
}

/** The pointer disappears over the picture after [HIDE_AFTER_MS] without a movement and comes back with the next one. */
object CursorRules {
    const val HIDE_AFTER_MS = 3000L

    fun hidden(overPicture: Boolean, lastMoveMs: Long, nowMs: Long): Boolean =
        overPicture && nowMs - lastMoveMs >= HIDE_AFTER_MS
}
