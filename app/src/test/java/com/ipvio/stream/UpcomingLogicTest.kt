package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Test

/** T-472: which coming shows stand below the preview, and how many of them. */
class UpcomingLogicTest {
    private fun show(start: Long, end: Long, title: String = "show $start") = EpgEntry(title, "", start, end)

    @Test fun showsAfterTheRunningOne() {
        val now = show(100, 200)
        val list = listOf(now, show(200, 300), show(300, 400))
        assertEquals(listOf(200L, 300L), UpcomingLogic.shows(list, now, 150).map { it.start })
    }

    @Test fun withoutARunningShowTheShowsThatAreNotOver() {
        val list = listOf(show(0, 100), show(300, 400))
        assertEquals(listOf(300L), UpcomingLogic.shows(list, null, 150).map { it.start })
        assertEquals(emptyList<EpgEntry>(), UpcomingLogic.shows(emptyList(), null, 150))
    }

    @Test fun theDayStandsOnlyAboveItsFirstShow() {
        assertEquals(listOf(null, null, "Wed", null, "Thu"), UpcomingLogic.dayHeads("Tue", listOf("Tue", "Tue", "Wed", "Wed", "Thu")))
        assertEquals(listOf("Wed", null), UpcomingLogic.dayHeads("Tue", listOf("Wed", "Wed")))
    }

    @Test fun onlyRowsThatFitCompletely() {
        val rows = listOf(40, 40, 40)
        assertEquals(3, UpcomingLogic.fit(rows, 6, 132))
        assertEquals(2, UpcomingLogic.fit(rows, 6, 131))
        assertEquals(1, UpcomingLogic.fit(rows, 6, 85))
        assertEquals(0, UpcomingLogic.fit(rows, 6, 39))
        assertEquals(0, UpcomingLogic.fit(emptyList(), 6, 100))
    }
}
