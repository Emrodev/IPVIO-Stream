package com.ipvio.stream.desktop.window

import kotlin.math.abs

/**
 * The app is focus driven: the mouse moves the same focus the arrow keys move. It may only do that when the viewer really
 * moved the mouse: a list that scrolls under a resting pointer (arrow keys, wheel) reports pointer events at the same place,
 * and those must not pull the focus away.
 */
class HoverRules(private val slopPx: Float = 4f) {
    private var restX = Float.NaN
    private var restY = Float.NaN

    /** True when the pointer moved, so the element under it may take the focus. */
    fun pointerAt(x: Float, y: Float): Boolean {
        val first = restX.isNaN()
        if (!first && abs(x - restX) < slopPx && abs(y - restY) < slopPx) return false
        restX = x
        restY = y
        return !first
    }

    companion object {
        /** The pointer has to rest this long before the element takes the focus, so crossing a page does not walk through it. */
        const val REST_MS = 120L
    }
}
