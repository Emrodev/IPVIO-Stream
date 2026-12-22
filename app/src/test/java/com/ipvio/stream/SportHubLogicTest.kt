package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SportHubLogicTest {
    private val today = SportHubLogic.Area.TODAY
    private val schedule = SportHubLogic.Area.SCHEDULE
    private val mine = SportHubLogic.Area.MINE
    private val channels = SportHubLogic.Area.CHANNELS

    @Test fun fourAreasInScreenOrder() = assertEquals(listOf(today, schedule, mine, channels), SportHubLogic.visible(emptySet()))

    @Test fun everyOldStartTabOpensTheAreaWithItsContent() =
        assertEquals(listOf(today, today, schedule, mine, mine, mine, channels, schedule), (0..7).map { SportHubLogic.areaOf(it) })

    @Test fun anUnknownStartTabOpensToday() = assertEquals(today, SportHubLogic.areaOf(42))

    @Test fun theStoredStartIndexLeadsBackToItsArea() =
        SportHubLogic.Area.entries.forEach { assertEquals(it, SportHubLogic.areaOf(it.stored)) }

    @Test fun everyOldTabBelongsToExactlyOneArea() =
        assertEquals((0 until SportHubLogic.TAB_COUNT).toList(), SportHubLogic.Area.entries.flatMap { it.tabs }.sorted())

    /** All 256 stored combinations: an area disappears only when all of its old tabs were hidden, and one area always stays. */
    @Test fun everyStoredHiddenSetMapsToTheRightAreas() {
        for (bits in 0 until 256) {
            val hidden = (0..7).filter { bits and (1 shl it) != 0 }.toSet()
            val want = SportHubLogic.Area.entries.filter { a -> a.tabs.any { it !in hidden } }.ifEmpty { SportHubLogic.Area.entries }
            assertEquals("hidden $hidden", want, SportHubLogic.visible(hidden))
            assertEquals(hidden, SportHubLogic.decode(SportHubLogic.encode(hidden)))
        }
    }

    /** Both directions: after switching an area the older app reads all of its tabs as hidden or shown, the other tabs keep their state. */
    @Test fun switchingAnAreaChangesAllItsOldTabsAndNoOther() {
        for (bits in 0 until 256) for (a in SportHubLogic.Area.entries) {
            val hidden = (0..7).filter { bits and (1 shl it) != 0 }.toSet()
            val off = SportHubLogic.withArea(hidden, a, shown = false)
            val on = SportHubLogic.withArea(hidden, a, shown = true)
            assertTrue(SportHubLogic.isHidden(a, off))
            assertTrue(a.tabs.none { it in on })
            assertEquals(hidden - a.tabs, off - a.tabs)
            assertEquals(hidden - a.tabs, on)
        }
    }

    @Test fun resolveKeepsAShownAreaAndMovesOffAHiddenOne() {
        assertEquals(mine, SportHubLogic.resolve(mine, setOf(1, 3)))
        assertEquals(schedule, SportHubLogic.resolve(today, setOf(0, 1)))
    }

    @Test fun aLinkIntoAHiddenAreaGetsItsTabWhileItIsOpen() {
        val hidden = setOf(2, 7)
        assertEquals(listOf(today, mine, channels), SportHubLogic.tabRow(hidden, today))
        assertEquals(listOf(today, schedule, mine, channels), SportHubLogic.tabRow(hidden, schedule))
    }

    @Test fun encodeDecodeRoundTripAndBadInput() {
        assertEquals(setOf(1, 4), SportHubLogic.decode(SportHubLogic.encode(setOf(4, 1))))
        assertEquals(setOf(2), SportHubLogic.decode("2,x,99,-1, "))
        assertEquals(emptySet<Int>(), SportHubLogic.decode(null))
    }
    @Test fun emptySportSelectionMeansAll() {
        assertTrue(SportHubLogic.sportShown(emptySet(), "tennis"))
        assertTrue(SportHubLogic.sportShown(setOf("soccer"), "soccer"))
        assertFalse(SportHubLogic.sportShown(setOf("soccer"), "tennis"))
    }

    // --- T-322 (maintainer): Back inside the hub goes up one level ---

    @Test fun backFromTheContentGoesToTheTabFirst() {
        assertEquals(SportHubLogic.Back.TO_TAB, SportHubLogic.back(hubFocused = true, inTabRow = false, pageOpen = false, quickOpen = false, subOpen = false))
    }

    @Test fun backFromTheTabRowIsLeftToHome() {
        // Home's handler then moves the focus to the sidebar, as before
        assertEquals(SportHubLogic.Back.PASS, SportHubLogic.back(hubFocused = true, inTabRow = true, pageOpen = false, quickOpen = false, subOpen = false))
    }

    @Test fun backInAListBelowAnAreaReturnsToTheArea() {
        assertEquals(SportHubLogic.Back.CLOSE_SUB, SportHubLogic.back(hubFocused = true, inTabRow = false, pageOpen = false, quickOpen = false, subOpen = true))
        assertEquals(SportHubLogic.Back.CLOSE_SUB, SportHubLogic.back(hubFocused = true, inTabRow = true, pageOpen = false, quickOpen = false, subOpen = true))
    }

    @Test fun pagesQuickSettingsAndTheSidebarKeepTheirOwnBack() {
        assertEquals(SportHubLogic.Back.PASS, SportHubLogic.back(hubFocused = false, inTabRow = false, pageOpen = false, quickOpen = false, subOpen = false))
        assertEquals(SportHubLogic.Back.PASS, SportHubLogic.back(hubFocused = true, inTabRow = false, pageOpen = true, quickOpen = false, subOpen = false))
        assertEquals(SportHubLogic.Back.PASS, SportHubLogic.back(hubFocused = true, inTabRow = false, pageOpen = false, quickOpen = true, subOpen = true))
    }
}
