package com.ipvio.stream

import com.ipvio.stream.PlayerRecoveryLogic.Choice
import com.ipvio.stream.PlayerRecoveryLogic.Stall
import org.junit.Assert.*
import org.junit.Test

class PlayerRecoveryLogicTest {
    private val L = PlayerRecoveryLogic

    @Test fun `a stuck movie reconnects up to the limit and then gives up`() {
        val max = PlaybackTuningLogic.watchdogTries(PlaybackTuningLogic.NORMAL)
        assertEquals(Stall.WAIT, L.onStall(false, 30_000, 0, max))
        assertEquals(Stall.RECONNECT, L.onStall(false, 30_001, 0, max))
        assertEquals(Stall.RECONNECT, L.onStall(false, 30_001, max - 1, max))
        assertEquals(Stall.WAIT, L.onStall(false, 30_000, max, max))
        assertEquals(Stall.GIVE_UP, L.onStall(false, 30_001, max, max))
    }

    @Test fun `live never gives up on a stall`() {
        assertEquals(Stall.WAIT, L.onStall(true, 10_000, 500, 2))
        assertEquals(Stall.RECONNECT, L.onStall(true, 10_001, 500, 2))
    }

    @Test fun `only choices that work are offered, and always a way to retry and to leave`() {
        assertEquals(listOf(Choice.RETRY, Choice.BACK), L.choices(live = false, sources = 0, previousChannel = false))
        assertEquals(listOf(Choice.RETRY, Choice.BACK), L.choices(live = false, sources = 1, previousChannel = true))
        assertEquals(listOf(Choice.RETRY, Choice.SOURCE, Choice.BACK), L.choices(live = false, sources = 2, previousChannel = false))
        assertEquals(Choice.entries.toList(), L.choices(live = true, sources = 3, previousChannel = true))
    }

    @Test fun `retry continues where the title stopped`() {
        assertEquals(95_000L, L.retryAt(false, 95_000, 10_000))
        assertEquals(10_000L, L.retryAt(false, 0, 10_000))
        assertEquals(0L, L.retryAt(false, 0, -1))
        assertEquals(0L, L.retryAt(true, 95_000, 10_000))
    }

    @Test fun `the arrow keys keep their live meaning at the ends of the buttons`() {
        assertFalse(L.movesFocus(right = false, index = 0, count = 3))
        assertTrue(L.movesFocus(right = true, index = 0, count = 3))
        assertTrue(L.movesFocus(right = false, index = 2, count = 3))
        assertFalse(L.movesFocus(right = true, index = 2, count = 3))
    }

    @Test fun `the new texts exist in all languages`() {
        for (key in listOf(PLAYER_STALLED, PLAYER_OTHER_SOURCE)) {
            val row = DictT489.lines().first { it.startsWith("$key¦") }.split("¦")
            assertEquals(key, 16, row.size)
            assertTrue(key, row.none { it.isBlank() })
        }
    }
}
