package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** T-743: decision per game of the filter "On my channels". */
class SportOnlyMineLogicTest {
    private val now = 1_000_000L
    private val day = 24 * 3600L

    private fun shown(
        state: Int = 0, start: Long = now + 3600, channel: Boolean? = null, assigned: Boolean = false,
        found: Boolean = false, searched: Boolean = false
    ) = SportOnlyMineLogic.shown(state, start, now, channel, assigned, found, searched)

    @Test fun aGameWithAChannelIsShown() {
        assertTrue(shown(channel = true))
        assertTrue(shown(state = 1, start = now - 3600, channel = true))
    }

    @Test fun aGameStillSearchedIsShown() {
        assertTrue(shown(channel = null))
        assertTrue(shown(state = 1, start = now - 3600, channel = null))
    }

    @Test fun aGameWithoutAChannelIsHidden() {
        assertFalse(shown(channel = false))
        assertFalse(shown(state = 1, start = now - 3600, channel = false))
        assertFalse(shown(start = now + 2 * day - 1, channel = false))
    }

    @Test fun beyondTheGuideNothingIsKnown() {
        assertTrue(shown(start = now + 2 * day, channel = false))
        assertTrue(SportOnlyMineLogic.beyondGuide(0, now + 2 * day, now))
        assertFalse(SportOnlyMineLogic.beyondGuide(0, now + 2 * day - 1, now))
        assertFalse(SportOnlyMineLogic.beyondGuide(2, now + 3 * day, now))
    }

    @Test fun aFinishedGameCountsByItsArchiveShow() {
        val past = now - 3 * 3600
        assertTrue("nobody has searched", shown(state = 2, start = past, channel = false))
        assertTrue(shown(state = 2, start = past, found = true, searched = true))
        assertFalse(shown(state = 2, start = past, searched = true))
        assertFalse("a live channel does not help", shown(state = 2, start = past, channel = true, searched = true))
        assertTrue("chosen by hand", shown(state = 2, start = past, assigned = true, searched = true))
    }

    @Test fun noneCountsOnlyWithMatchAndGuide() {
        assertEquals(true, SportOnlyMineLogic.channelKnown(1, matchReady = false, guideKnown = false))
        assertNull(SportOnlyMineLogic.channelKnown(0, matchReady = false, guideKnown = true))
        assertNull(SportOnlyMineLogic.channelKnown(0, matchReady = true, guideKnown = false))
        assertEquals(false, SportOnlyMineLogic.channelKnown(0, matchReady = true, guideKnown = true))
    }

    @Test fun theGuideIsPendingOnlyWhileNothingIsThereAndSomethingCanCome() {
        assertTrue(SportOnlyMineLogic.guidePending(0, loading = true))
        assertFalse("no address or failed load", SportOnlyMineLogic.guidePending(0, loading = false))
        assertFalse(SportOnlyMineLogic.guidePending(12, loading = true))
    }

    private fun label(names: List<String>, fav: Boolean, mine: Boolean) =
        SportFilterLogic.filterLabel(names, fav, "All sports", "Sports", "Favorites only", "Favorites", mine, "On my channels", "My channels")

    @Test fun theButtonNamesTheFilter() {
        assertEquals("On my channels", label(emptyList(), fav = false, mine = true))
        assertEquals("Football · My channels", label(listOf("Football"), fav = false, mine = true))
        assertEquals("Favorites · My channels", label(emptyList(), fav = true, mine = true))
        assertEquals("Sports · 2 · Favorites · My channels", label(listOf("Football", "Tennis"), fav = true, mine = true))
        assertEquals("Favorites only", label(emptyList(), fav = true, mine = false))
    }

    @Test fun resetSwitchesTheFilterOff() {
        val dir = listOf("src/main/java/com/ipvio/stream", "app/src/main/java/com/ipvio/stream").map(::File).first { it.isDirectory }
        assertTrue("reset of all settings", "SportHubPrefs.setMine(ctx, false)" in File(dir, "SettingsReset.kt").readText())
        assertTrue("reset of the filter", "pickMine(false)" in File(dir, "SportBar.kt").readText())
        assertTrue("off by default", "p.getBoolean(\"mine\", false)" in File(dir, "SportHubPrefs.kt").readText())
        assertEquals("b", BackupCheckLogic.typeOf("ipvio_sportset", "mine"))
    }
}
