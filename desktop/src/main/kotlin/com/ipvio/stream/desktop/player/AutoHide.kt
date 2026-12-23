/*
 * Ported to Kotlin from VesperTV (https://github.com/NoXqc/VesperTV), lib/utils/desktop_controls_auto_hide.dart.
 * Copyright (C) 2026 VesperTV contributors. SPDX-License-Identifier: GPL-3.0-only
 * Changed for IPVIO Stream (T-486, 2026-12-23): IPVIO's hide time and "live hides also while paused", tick-based, plus
 * the mouse pointer.
 */
package com.ipvio.stream.desktop.player

/**
 * When the control bar hides by itself: after the time of IPVIO's setting without a key, click or drag. A paused movie
 * keeps it; it stays while a mouse button is held on it or a panel, list or guide lies over the player.
 */
class ControlsAutoHide(private val clock: () -> Long, private val delayMs: () -> Long) {
    private var since = clock()
    private var held = 0

    /** A key, a click, or the bar just opened: the time starts again. */
    fun touched() {
        since = clock()
    }

    fun pointerDown() {
        held++
        touched()
    }

    fun pointerUp() {
        if (held > 0) held--
        touched()
    }

    /** True = hide the bar now. Call a few times a second. */
    fun shouldHide(visible: Boolean, playing: Boolean, live: Boolean, obstructed: Boolean): Boolean {
        if (!visible) {
            held = 0
            since = clock()
            return false
        }
        if (held > 0 || obstructed || !(playing || live)) {
            since = clock()
            return false
        }
        return clock() - since >= delayMs()
    }
}

/**
 * The mouse pointer over the picture: it goes away when it rests and no control is open, and comes back with any
 * movement. Moving the mouse does not open the control bar (VesperTV's rule); a click does.
 */
class PointerHide(private val clock: () -> Long, private val restMs: Long = REST_MS) {
    private var since = clock()

    fun moved() {
        since = clock()
    }

    fun hidden(controlsVisible: Boolean, obstructed: Boolean): Boolean {
        if (controlsVisible || obstructed) {
            since = clock()
            return false
        }
        return clock() - since >= restMs
    }

    companion object {
        const val REST_MS = 3_000L
    }
}
