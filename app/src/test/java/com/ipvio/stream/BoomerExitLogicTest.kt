package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Test

class BoomerExitLogicTest {
    @Test fun exitGesture_withPin_asksForThePin() =
        assertEquals(BoomerExitLogic.Exit.ASK_PIN, BoomerExitLogic.onExitGesture(pinSet = true))

    @Test fun exitGesture_withoutPin_leavesAtOnce() =
        assertEquals(BoomerExitLogic.Exit.LEAVE, BoomerExitLogic.onExitGesture(pinSet = false))
}
