package com.ipvio.stream.desktop

import com.ipvio.stream.desktop.player.EndReason
import org.junit.Assert.assertEquals
import org.junit.Test

/** The test source set of :desktop runs and sees the main classes. */
class ModuleTest {
    @Test
    fun playerContractIsOnTheClassPath() {
        assertEquals(6, EndReason.entries.size)
    }
}
