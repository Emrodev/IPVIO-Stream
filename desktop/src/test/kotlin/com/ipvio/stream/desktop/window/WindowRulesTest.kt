package com.ipvio.stream.desktop.window

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WindowRulesTest {
    private val primary = WindowBounds(0, 0, 1920, 1040)
    private val left = WindowBounds(-1280, 0, 1280, 984)
    private val saved = WindowBounds(-1200, 100, 1000, 700)

    @Test fun firstStartIsFullScreenWithACentredDefaultWindow() {
        val plan = WindowRules.plan(WindowMemory(), listOf(primary))
        assertTrue(plan.fullScreen)
        assertEquals(WindowBounds(320, 160, 1280, 720), plan.bounds)
    }

    @Test fun aWindowOnASecondScreenStaysThere() {
        assertEquals(saved, WindowRules.fit(saved, listOf(primary, left)))
    }

    @Test fun aWindowOfAMonitorThatIsGoneComesToThePrimaryScreen() {
        assertEquals(WindowBounds(460, 170, 1000, 700), WindowRules.fit(saved, listOf(primary)))
    }

    @Test fun aTitleBarAboveTheScreenIsNotReachable() {
        val high = WindowBounds(100, -200, 1000, 700)
        assertEquals(WindowBounds(460, 170, 1000, 700), WindowRules.fit(high, listOf(primary)))
        val border = WindowBounds(100, -7, 1000, 700)
        assertEquals(border, WindowRules.fit(border, listOf(primary)))
    }

    @Test fun aLowerResolutionShrinksTheWindow() {
        val small = WindowBounds(0, 0, 800, 560)
        assertEquals(WindowBounds(10, 10, 800, 560), WindowRules.fit(WindowBounds(10, 10, 1500, 900), listOf(small)))
    }

    @Test fun tooSmallSavedBoundsAreDropped() {
        assertEquals(WindowBounds(320, 160, 1280, 720), WindowRules.fit(WindowBounds(0, 0, 100, 100), listOf(primary)))
    }

    @Test fun withoutAScreenListTheSavedBoundsStay() {
        assertEquals(saved, WindowRules.fit(saved, emptyList()))
    }

    @Test fun onlyTheNormalWindowIsRemembered() {
        val windowed = WindowMemory(fullScreen = false, bounds = saved)
        val other = WindowBounds(0, 0, 1920, 1040)
        assertEquals(windowed, WindowRules.boundsChanged(windowed, other, minimized = true, maximized = false))
        val max = WindowRules.boundsChanged(windowed, other, minimized = false, maximized = true)
        assertTrue(max.maximized)
        assertEquals(saved, max.bounds)
        val full = WindowMemory(fullScreen = true, bounds = saved)
        assertEquals(full, WindowRules.boundsChanged(full, other, minimized = false, maximized = false))
        val moved = WindowRules.boundsChanged(max, saved, minimized = false, maximized = false)
        assertFalse(moved.maximized)
    }

    @Test fun fullScreenAndBackKeepsTheWindow() {
        val start = WindowMemory(fullScreen = false, bounds = saved)
        val full = WindowRules.toggleFullScreen(start)
        assertTrue(WindowRules.fullScreenAfterRestore(full))
        assertEquals(start, WindowRules.toggleFullScreen(full))
        assertFalse(WindowRules.fullScreenAfterRestore(start))
    }
}
