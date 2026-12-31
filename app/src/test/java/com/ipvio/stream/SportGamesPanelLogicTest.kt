package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-747: the panel "Running games" of the Live TV player. */
class SportGamesPanelLogicTest {
    private val L = SportGamesPanelLogic
    private val id: (String) -> String = { it }

    @Test fun onlyOverALiveChannel() {
        assertTrue(L.offered(live = true, archive = false, simple = false))
        assertFalse("film", L.offered(live = false, archive = false, simple = false))
        assertFalse("archive", L.offered(live = false, archive = true, simple = false))
        assertFalse("archive show", L.offered(live = true, archive = true, simple = false))
        assertFalse("Simple mode", L.offered(live = true, archive = false, simple = true))
    }

    private class G(val name: String, val fav: Boolean, val rank: Int, val start: Long)

    @Test fun favoritesThenPopularThenEarlier() {
        val games = listOf(G("late", false, 1, 20), G("other", false, 99, 1), G("early", false, 1, 10), G("fav", true, 99, 30))
        assertEquals(listOf("fav", "early", "late", "other"), L.order(games, { it.fav }, { it.rank }, { it.start }).map { it.name })
    }

    @Test fun hiddenPrivateAndUnchosenChannelsAreLeftOut() {
        assertTrue(L.allowed(0, "Sport", false, emptySet(), emptySet()))
        assertFalse("private", L.allowed(0, "Sport", true, emptySet(), emptySet()))
        assertFalse("hidden", L.allowed(0, "Sport", false, emptySet(), setOf("Sport")))
        assertTrue(L.allowed(2, "Sport", false, setOf(2), emptySet()))
        assertFalse("playlist not chosen", L.allowed(1, "Sport", false, setOf(2), emptySet()))
    }

    @Test fun theRunningChannelWinsElseTheFirstAllowedOne() {
        val ok: (String) -> Boolean = { it != "hidden" }
        assertEquals("b", L.channel(listOf("a", "b"), "b", id, ok))
        assertEquals("a", L.channel(listOf("hidden", "a", "b"), "x", id, ok))
        assertNull(L.channel(listOf("hidden"), "x", id, ok))
        assertNull(L.channel(emptyList(), "x", id, ok))
    }

    @Test fun listStaysWhenItHoldsBothChannels() {
        val before = listOf("now", "pick", "other")
        assertSame(before, L.zapList(before, "pick", "now", listOf("pick"), id))
    }

    @Test fun otherwiseTheListedChannelsWithTheOneWatchedBefore() {
        assertEquals(listOf("a", "pick", "now"), L.zapList(listOf("now", "z"), "pick", "now", listOf("a", "pick", "a"), id))
        // one game only: two entries stay, so Up, Down and "last channel" work
        assertEquals(listOf("pick", "now"), L.zapList(listOf("now"), "pick", "now", listOf("pick"), id))
        // the channel watched until now is not in the list used before
        assertEquals(listOf("pick", "now"), L.zapList(listOf("pick", "z"), "pick", "now", listOf("pick"), id))
        // already among the listed ones: not twice
        assertEquals(listOf("now", "pick"), L.zapList(emptyList(), "pick", "now", listOf("now", "pick"), id))
        assertEquals(listOf("pick"), L.zapList(emptyList(), "pick", null, listOf("pick"), id))
    }
}
