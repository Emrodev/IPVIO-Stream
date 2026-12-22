package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-471: the right group of the film bar stays in the line of the transport keys where it fits; small keys keep readable icons. */
class PlayerFilmKeysTest {
    @Test fun rightGroupSharesTheLineOnTv() {
        // 848 dp of room, five transport keys (202), the archive group of four keys (160)
        assertTrue(PlayerBarLogic.sideFits(848, 202, 160, 24))
    }

    @Test fun rightGroupGetsItsOwnLineOnANarrowPhone() {
        // the transport keys stay centred, so only half of the rest is free at the right
        assertFalse(PlayerBarLogic.sideFits(777, 367, 265, 24))
        assertTrue(PlayerBarLogic.sideFits(1068, 367, 265, 24))
    }

    @Test fun exactFit() {
        assertTrue(PlayerBarLogic.sideFits(500, 200, 126, 24))
        assertFalse(PlayerBarLogic.sideFits(500, 200, 127, 24))
    }

    @Test fun contentScaleFollowsTheKeyButNeverGrows() {
        assertEquals(0.72f, PlayerBarLogic.contentScale(34f, 52f), 0.01f)
        assertEquals(0.72f, PlayerBarLogic.contentScale(42f, 64f), 0.01f)
        assertEquals(1f, PlayerBarLogic.contentScale(52f, 52f), 0.001f)
    }
}
