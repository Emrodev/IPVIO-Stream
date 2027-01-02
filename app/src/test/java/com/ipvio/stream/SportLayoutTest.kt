package com.ipvio.stream

import com.ipvio.stream.SportHubLogic.Layout
import com.ipvio.stream.SportHubLogic.Section
import com.ipvio.stream.SportHubLogic.Tab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-404: order, hiding, start tab and restore of the user's own Sports Hub. */
class SportLayoutTest {
    @Test fun defaultsAreTheNewViewWithEverythingShown() {
        val l = Layout()
        assertEquals(SportHubLogic.Look.NEW.id, l.look)
        assertEquals(SportHubLogic.NEW_TABS, l.tabs)
        assertEquals(SportHubLogic.SECTIONS.filter { !it.optional }, l.sections)
        assertEquals(Tab.OVERVIEW, l.startTab)
        assertEquals(SportHubLogic.Density.COMPACT, SportHubLogic.densityOf(l.density))
        assertTrue(l.yours && l.crests && l.channel && l.league)
    }

    // T-749: each view has a default order; an order of the user's own applies to both
    @Test fun withoutAStoredOrderTheViewDecides() {
        assertEquals(listOf(Tab.OVERVIEW, Tab.LIVE, Tab.SCHEDULE, Tab.FAVORITES, Tab.LEAGUES, Tab.TEAMS, Tab.CHANNELS, Tab.ARCHIVE), Layout().tabOrder)
        assertEquals(SportHubLogic.TABS, Layout(look = SportHubLogic.Look.CLASSIC.id).tabOrder)
        for (text in listOf(null, "", " ", "future,x")) assertEquals(null, SportHubLogic.ownOrder(text))
        assertEquals("", SportHubLogic.encodeOrder(null))
    }

    @Test fun aStoredOrderStaysInBothViews() {
        // The earlier versions wrote the old order with every change, also of the size: it stays until "Reset"
        val old = SportHubLogic.TABS.joinToString(",") { it.id }
        for (text in listOf(old, "archive,overview")) for (look in SportHubLogic.Look.entries) {
            val l = Layout(ownOrder = SportHubLogic.ownOrder(text), look = look.id)
            assertEquals(SportHubLogic.tabOrder(text), l.tabOrder)
            assertEquals(l.ownOrder, SportHubLogic.ownOrder(SportHubLogic.encodeOrder(l.ownOrder)))
        }
    }

    @Test fun changingTheViewKeepsEverythingElse() {
        val l = Layout(hidden = setOf(Tab.TEAMS.index), start = Tab.LIVE.index, density = 1, crests = false)
        val classic = l.copy(look = SportHubLogic.Look.CLASSIC.id)
        assertEquals(l.startTab, classic.startTab)
        assertEquals(l.tabs.toSet(), classic.tabs.toSet())
        assertEquals(l, classic.copy(look = SportHubLogic.Look.NEW.id))
    }

    @Test fun aMissingOrInvalidViewIsTheNewOne() {
        assertEquals(SportHubLogic.Look.NEW, SportHubLogic.lookOf(0))
        assertEquals(SportHubLogic.Look.CLASSIC, SportHubLogic.lookOf(1))
        for (id in listOf(-1, 2, 99)) assertEquals(SportHubLogic.Look.NEW, SportHubLogic.lookOf(id))
    }

    @Test fun aStoredOrderIsRead() {
        val text = Tab.entries.reversed().joinToString(",") { it.id }
        assertEquals(Tab.entries.reversed(), SportHubLogic.tabOrder(text))
        assertEquals(listOf(Section.NEWS, Section.FEATURED, Section.EXCITING, Section.LIVE, Section.UPCOMING, Section.FINALS), Layout(sectionOrder = SportHubLogic.sectionOrder("news,featured,exciting,live,upcoming,finals")).sections)
    }

    /** T-745: an order or a backup stored before "Exciting now" keeps its order; the new part stands behind the featured game. */
    @Test fun anOrderWithoutExcitingNowKeepsItsOrder() {
        assertEquals(listOf(Section.LIVE, Section.NEWS, Section.FEATURED, Section.EXCITING, Section.FINALS, Section.UPCOMING), Layout(sectionOrder = SportHubLogic.sectionOrder("live,news,featured,finals,upcoming")).sections)
        assertEquals(setOf("exciting"), SportHubLogic.sectionsOff("exciting"))
    }

    @Test fun noOrUnknownStoredValuesGiveTheDefault() {
        assertEquals(SportHubLogic.TABS, SportHubLogic.tabOrder(null))
        assertEquals(SportHubLogic.TABS, SportHubLogic.tabOrder("future,,x"))
        assertEquals(SportHubLogic.SECTIONS, SportHubLogic.sectionOrder(""))
        assertEquals(setOf("news"), SportHubLogic.sectionsOff("news,future"))
        assertEquals(SportHubLogic.Density.COMPACT, SportHubLogic.densityOf(7))
    }

    @Test fun aMissingEntryStandsBehindItsNeighbourAndNoneIsDoubled() {
        // An older value without "archive" and "live": "live" goes behind "overview", "archive" behind "channels"
        val order = SportHubLogic.tabOrder("channels,overview,schedule,leagues,teams,favorites,channels")
        assertEquals(listOf(Tab.CHANNELS, Tab.ARCHIVE, Tab.OVERVIEW, Tab.LIVE, Tab.SCHEDULE, Tab.LEAGUES, Tab.TEAMS, Tab.FAVORITES), order)
        assertEquals(Tab.entries.size, order.toSet().size)
        assertEquals(Section.FEATURED, SportHubLogic.sectionOrder("news,live").first())
    }

    @Test fun hidingKeepsTheOrderAndTheLastTabStays() {
        val order = SportHubLogic.tabOrder("live,overview")
        val l = Layout(ownOrder = order, hidden = setOf(Tab.OVERVIEW.index))
        assertFalse(Tab.OVERVIEW in l.tabs)
        assertEquals(Tab.LIVE, l.tabs.first())
        val allButOne = Tab.entries.filter { it != Tab.TEAMS }.map { it.index }.toSet()
        assertFalse(SportHubLogic.canHide(allButOne, Tab.TEAMS))
        assertTrue(SportHubLogic.canHide(allButOne, Tab.LIVE))
        assertTrue(SportHubLogic.canHide(emptySet(), Tab.TEAMS))
        // A damaged value that hides everything shows everything
        assertEquals(SportHubLogic.NEW_TABS, Layout(hidden = Tab.entries.map { it.index }.toSet()).tabs)
    }

    @Test fun aHiddenStartTabOpensTheFirstShownOne() {
        val l = Layout(ownOrder = SportHubLogic.tabOrder("schedule,overview"), hidden = setOf(Tab.LIVE.index), start = Tab.LIVE.index)
        assertEquals(l.tabs.first(), l.startTab)
        assertEquals(Tab.TEAMS, l.copy(start = Tab.TEAMS.index).startTab)
        // A link to a hidden tab still has a place in the row, at its position in the user's order
        assertEquals(l.tabOrder, SportHubLogic.tabRow(l.hidden, Tab.LIVE, l.tabOrder))
    }

    @Test fun sectionsSwitchedOffAreLeftOut() {
        val l = Layout(sectionOrder = SportHubLogic.sectionOrder("news,featured"), sectionsOff = SportHubLogic.OPTIONAL + setOf("live", "finals"))
        assertEquals(listOf(Section.NEWS, Section.FEATURED, Section.EXCITING, Section.UPCOMING), l.sections)
        assertTrue(Layout(sectionsOff = Section.entries.map { it.id }.toSet()).sections.isEmpty())
    }

    @Test fun thePreviewFollowsTheMarkedRow() {
        val l = Layout(hidden = setOf(Tab.LIVE.index), start = Tab.TEAMS.index)
        assertEquals(Tab.SCHEDULE, SportHubLogic.previewTab(SportHubLogic.tabKey(Tab.SCHEDULE), l))
        assertEquals(Tab.OVERVIEW, SportHubLogic.previewTab(SportHubLogic.tabKey(Tab.LIVE), l))
        assertEquals(Tab.TEAMS, SportHubLogic.previewTab(SportHubLogic.START_KEY, l))
        assertEquals(Tab.OVERVIEW, SportHubLogic.previewTab(SportHubLogic.sectionKey(Section.NEWS), l.copy(hidden = setOf(Tab.OVERVIEW.index))))
        assertEquals(Tab.OVERVIEW, SportHubLogic.previewTab(null, l))
    }

    @Test fun undoRestoresTheWholeArrangement() {
        val before = Layout()
        val after = before.copy(hidden = setOf(Tab.LIVE.index), density = 2, look = SportHubLogic.Look.CLASSIC.id, ownOrder = SportHubLogic.tabOrder("live"))
        val history = UndoHistory<Layout>().before("x", before)
        assertEquals(before, history.undo(after).first)
    }
}
