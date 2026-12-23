package com.ipvio.stream.desktop.window

import com.ipvio.stream.LongOkLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MouseRulesTest {
    private fun click(button: MouseButton, area: PointerArea = PointerArea.LIST, count: Int = 1) =
        MouseRules.click(button, area, count, 350)

    @Test fun rightClickIsALongOkForBothWaysTheAppReadsIt() {
        val steps = (click(MouseButton.SECONDARY) as MouseAction.Keys).steps
        assertEquals(listOf(true, true, false), steps.map { it.down })
        assertTrue(steps.all { it.key == RemoteKey.OK })
        // The player: a repeat count that counts as long, released afterwards
        assertTrue(LongOkLogic.isLongPress(steps[1].repeatCount))
        assertTrue(LongOkLogic.jumpOnRelease(armed = true, longSeen = true))
        // Lists and cards: their own timer has run out before the release
        assertTrue(steps[1].delayMs + steps[2].delayMs > 350)
    }

    @Test fun sideButtonIsBack() {
        assertEquals(MouseAction.Keys(RemoteSteps.tap(RemoteKey.BACK)), click(MouseButton.BACK))
        assertEquals(MouseAction.Ignore, click(MouseButton.FORWARD))
    }

    @Test fun clicksOnThePicture() {
        assertEquals(MouseAction.Default, click(MouseButton.PRIMARY))
        val ok = RemoteSteps.tap(RemoteKey.OK)
        assertEquals(MouseAction.Keys(ok), click(MouseButton.PRIMARY, PointerArea.PICTURE_VOD))
        assertEquals(MouseAction.KeysAndFullScreen(ok), click(MouseButton.PRIMARY, PointerArea.PICTURE_LIVE, 2))
    }

    @Test fun theWheelTurnsSidewaysOverARow() {
        val wheel = WheelRules()
        assertEquals(MouseAction.ScrollRow(1f), wheel.scroll(PointerArea.ROW, 1f, 0f, 0))
        assertEquals(MouseAction.Default, wheel.scroll(PointerArea.ROW, 0f, 1f, 0))
        assertEquals(MouseAction.Default, wheel.scroll(PointerArea.LIST, 1f, 0f, 0))
    }

    @Test fun theWheelZapsOneChannelAtATime() {
        val wheel = WheelRules()
        val up = MouseAction.Keys(RemoteSteps.tap(RemoteKey.UP))
        val down = MouseAction.Keys(RemoteSteps.tap(RemoteKey.DOWN))
        assertEquals(up, wheel.scroll(PointerArea.PICTURE_LIVE, -1f, 0f, 1000))
        assertEquals(MouseAction.Ignore, wheel.scroll(PointerArea.PICTURE_LIVE, -1f, 0f, 1100))
        assertEquals(down, wheel.scroll(PointerArea.PICTURE_LIVE, 1f, 0f, 1300))
        // A touch pad sends fractions
        assertEquals(MouseAction.Ignore, wheel.scroll(PointerArea.PICTURE_LIVE, 0.4f, 0f, 2000))
        assertEquals(MouseAction.Ignore, wheel.scroll(PointerArea.PICTURE_LIVE, 0.4f, 0f, 2010))
        assertEquals(down, wheel.scroll(PointerArea.PICTURE_LIVE, 0.4f, 0f, 2020))
    }

    @Test fun onAPageOfRowsTheWheelScrollsThePage() {
        assertEquals(PointerArea.ROW, MouseRules.areaOf(null, overSidewaysRow = true, pageScrollsUpDown = false))
        assertEquals(PointerArea.LIST, MouseRules.areaOf(null, overSidewaysRow = true, pageScrollsUpDown = true))
        assertEquals(PointerArea.LIST, MouseRules.areaOf(null, overSidewaysRow = false, pageScrollsUpDown = false))
        assertEquals(PointerArea.PICTURE_LIVE, MouseRules.areaOf(PointerArea.PICTURE_LIVE, overSidewaysRow = true, pageScrollsUpDown = true))
    }
}
