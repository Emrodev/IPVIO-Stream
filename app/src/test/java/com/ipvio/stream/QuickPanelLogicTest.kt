package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-387: the rules of the shared quick settings panel hold on every page and in every state. */
class QuickPanelLogicTest {
    private val on = listOf(true, false)
    private val pages: List<List<QuickPanelLogic.Row>> =
        on.flatMap { listOf(QuickPanelLogic.home(it), QuickPanelLogic.live(it), QuickPanelLogic.guide(it), QuickPanelLogic.categories(it), QuickPanelLogic.vod(it)) }

    @Test fun noPageHasMoreThanSevenRows() {
        pages.forEach { assertTrue(it.toString(), it.size in 2..QuickPanelLogic.MAX_ROWS) }
        assertTrue(SportQuickLogic.ROWS.size <= QuickPanelLogic.MAX_ROWS)
    }

    @Test fun onlyTheLastRowOpensASettingsPage() =
        pages.forEach { p -> assertEquals(p.toString(), listOf(p.last()), p.filter { it in QuickPanelLogic.LINKS }) }

    @Test fun everyRowAndTitleAppearsOncePerPage() = pages.forEach { p -> assertEquals(p.size, p.map { it.title }.toSet().size) }

    @Test fun rowsWithoutEffectAreLeftOut() {
        assertFalse(QuickPanelLogic.Row.BANNER in QuickPanelLogic.home(banner = false))
        assertFalse(QuickPanelLogic.Row.PLAYLIST in QuickPanelLogic.live(playlists = false))
        assertFalse(QuickPanelLogic.Row.GUIDE_PREVIEW in QuickPanelLogic.guide(touch = true))
        assertFalse(QuickPanelLogic.Row.COLUMNS in QuickPanelLogic.categories(listView = false))
        assertTrue(QuickPanelLogic.Row.BANNER in QuickPanelLogic.home(banner = true))
        assertFalse(QuickPanelLogic.Row.BANNER in QuickPanelLogic.vod(banner = false))
        assertTrue(QuickPanelLogic.Row.PLAYLIST in QuickPanelLogic.live(playlists = true))
        assertTrue(QuickPanelLogic.Row.GUIDE_PREVIEW in QuickPanelLogic.guide(touch = false))
        assertTrue(QuickPanelLogic.Row.COLUMNS in QuickPanelLogic.categories(listView = true))
    }

    @Test fun linksLeadToTheMatchingSettingsPage() {
        assertEquals(SettingsNav.HOME, QuickPanelLogic.settingsPage(QuickPanelLogic.home(true).last()))
        assertEquals(8, QuickPanelLogic.settingsPage(QuickPanelLogic.live(true).last()))
        assertEquals(8, QuickPanelLogic.settingsPage(QuickPanelLogic.guide(true).last()))
        assertEquals(2, QuickPanelLogic.settingsPage(QuickPanelLogic.categories(true).last()))
        assertEquals(2, QuickPanelLogic.settingsPage(QuickPanelLogic.vod(true).last()))
    }

    @Test fun unknownStoredValueShowsTheFirstOption() {
        assertEquals(2, QuickPanelLogic.index(listOf(0, 6, 9, 15), 9))
        assertEquals(0, QuickPanelLogic.index(listOf(0, 6, 9, 15), 12))
    }

    @Test fun onlyALowTouchScreenIsCompact() {
        assertTrue(QuickPanelLogic.compact(touch = true, heightDp = 537f))
        assertFalse(QuickPanelLogic.compact(touch = true, heightDp = 800f))
        assertFalse(QuickPanelLogic.compact(touch = false, heightDp = 540f))
    }

    @Test fun liveButtonNeverLiesOnCardsOrOnTheTouchSearch() {
        assertTrue(LiveTouchLogic.quickButton(touch = false, home = true, atTop = true, search = false))
        assertFalse(LiveTouchLogic.quickButton(touch = false, home = true, atTop = false, search = false))
        assertTrue(LiveTouchLogic.quickButton(touch = false, home = false, atTop = false, search = true))
        assertFalse(LiveTouchLogic.quickButton(touch = true, home = false, atTop = false, search = true))
    }

    @Test fun nameInTheHeaderNeedsRoom() {
        assertTrue(HeaderCompactLogic.quickText(1600f, emptyList(), true, false, true, 14))
        assertFalse(HeaderCompactLogic.quickText(900f, emptyList(), true, true, true, 14))
    }
}
