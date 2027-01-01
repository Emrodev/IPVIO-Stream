package com.ipvio.stream

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-763 (#694): which shown category the "TV guide" row remembers for the way back from the player. */
class LiveGuideReturnTest {
    @Test fun categoriesAreRemembered() {
        listOf(LIVE_ALL, FAV_CAT, "Sports", "L:3").forEach { assertTrue(it, liveRemembersForGuide(it)) }
    }

    @Test fun startPageAndSearchAreNot() {
        assertFalse(liveRemembersForGuide(LIVE_HOME))
        assertFalse(liveRemembersForGuide(LIVE_SEARCH))
    }
}
