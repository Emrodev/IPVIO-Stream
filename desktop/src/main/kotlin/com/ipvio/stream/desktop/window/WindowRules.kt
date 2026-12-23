/*
 * Window rules of the Windows app (T-486, W3).
 *
 * Ported from VesperTV (https://github.com/NoXqc/VesperTV), `lib/services/desktop_window.dart`,
 * Copyright (C) 2026 VesperTV contributors. SPDX-License-Identifier: GPL-3.0-only.
 * Ported to Kotlin and extended for IPVIO Stream (GPL-3.0):
 * full screen is the default, window bounds are remembered, a minimized full-screen window comes back full screen.
 * Added here: a saved window on a monitor that is gone is moved back to a screen that exists.
 */
package com.ipvio.stream.desktop.window

/** A rectangle in the logical (scaled) pixels of the virtual desktop. Screens left of or above the primary one are negative. */
data class WindowBounds(val x: Int, val y: Int, val width: Int, val height: Int) {
    val right: Int get() = x + width
    val bottom: Int get() = y + height
}

/** What is remembered between starts. [bounds] is the normal (not maximized, not full screen) window; null = never moved. */
data class WindowMemory(
    val fullScreen: Boolean = true,
    val maximized: Boolean = false,
    val bounds: WindowBounds? = null,
)

/** How the window is to be shown. */
data class WindowPlacementPlan(val fullScreen: Boolean, val maximized: Boolean, val bounds: WindowBounds)

object WindowRules {
    const val DEFAULT_WIDTH = 1280
    const val DEFAULT_HEIGHT = 720
    const val MIN_WIDTH = 640
    const val MIN_HEIGHT = 400

    /** So much of the title bar must lie on a screen, or the viewer could not grab the window with the mouse. */
    const val GRAB_WIDTH = 160
    const val TITLE_BAR = 32

    /**
     * Where to put the window. [screens] are the usable areas (without the task bar) of all monitors, the primary one first;
     * an empty list (headless) keeps the saved values.
     */
    fun plan(memory: WindowMemory, screens: List<WindowBounds>): WindowPlacementPlan =
        WindowPlacementPlan(memory.fullScreen, memory.maximized, fit(memory.bounds, screens))

    /** The saved bounds if they can still be reached, else a default window centred on the primary screen. */
    fun fit(saved: WindowBounds?, screens: List<WindowBounds>): WindowBounds {
        val usable = saved?.takeIf { it.width >= MIN_WIDTH && it.height >= MIN_HEIGHT }
        val primary = screens.firstOrNull()
            ?: return usable ?: WindowBounds(0, 0, DEFAULT_WIDTH, DEFAULT_HEIGHT)
        if (usable != null) {
            val screen = screens.firstOrNull { titleBarReachable(usable, it) }
            if (screen != null) {
                // Never larger than the screen it is on (the resolution may have been lowered)
                return usable.copy(width = minOf(usable.width, screen.width), height = minOf(usable.height, screen.height))
            }
        }
        val w = minOf(usable?.width ?: DEFAULT_WIDTH, primary.width)
        val h = minOf(usable?.height ?: DEFAULT_HEIGHT, primary.height)
        return WindowBounds(primary.x + (primary.width - w) / 2, primary.y + (primary.height - h) / 2, w, h)
    }

    private fun titleBarReachable(window: WindowBounds, screen: WindowBounds): Boolean {
        val visible = minOf(window.right, screen.right) - maxOf(window.x, screen.x)
        // Windows lets the invisible resize border stick out a few pixels above the screen
        return visible >= GRAB_WIDTH && window.y >= screen.y - 8 && window.y <= screen.bottom - TITLE_BAR
    }

    /** F, F11, Alt+Enter or a double click on the picture. */
    fun toggleFullScreen(memory: WindowMemory): WindowMemory = memory.copy(fullScreen = !memory.fullScreen)

    /**
     * The window was moved or resized. Only a normal window is remembered: the size of a full-screen, maximized or
     * minimized window must not overwrite the normal one.
     */
    fun boundsChanged(
        memory: WindowMemory,
        now: WindowBounds,
        minimized: Boolean,
        maximized: Boolean,
    ): WindowMemory = when {
        memory.fullScreen || minimized -> memory
        maximized -> memory.copy(maximized = true)
        now.width < MIN_WIDTH || now.height < MIN_HEIGHT -> memory
        else -> memory.copy(maximized = false, bounds = now)
    }

    /** Back from the task bar: full screen again, unless the viewer chose a window. */
    fun fullScreenAfterRestore(memory: WindowMemory): Boolean = memory.fullScreen
}
