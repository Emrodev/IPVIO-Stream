package com.ipvio.stream

import com.ipvio.stream.SportFrameLogic.Line
import com.ipvio.stream.SportFrameLogic.Numbers
import com.ipvio.stream.SportFrameLogic.Zone
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** T-749: the frame of the Sports Hub: what fits into line 1, where the cursor goes, numbers and day keys. */
class SportFrameLogicTest {
    private fun line(width: Float) = SportFrameLogic.line(width, title = 60f, numbers = 110f, key = 36f)

    @Test fun aTvHasNumbersAndToolsInLineOne() = assertEquals(Line(numbers = true, tools = true, compact = false), line(838f))

    @Test fun withLessWidthTheNumbersGoFirstThenTheToolsThenTheNameOfTheFilter() {
        val seen = (900 downTo 200 step 5).map { line(it.toFloat()) }
        assertEquals(Line(true, true, false), seen.first())
        assertEquals(listOf(true, false), seen.map { it.tools }.distinct())
        assertEquals(listOf(false, true), seen.map { it.compact }.distinct())
        // Tools never stand beside a filter without a name
        assertTrue(seen.none { it.tools && it.compact })
        // The first thing that goes is the number, while the tools are still in line 1
        assertEquals(Line(false, true, false), seen.first { it != seen.first() })
    }

    @Test fun theToolsAlwaysHaveTheirLeastRoomInLineOne() {
        for (w in 200..1200) line(w.toFloat()).let { l ->
            if (l.tools) assertTrue(w - 60f - SportFrameLogic.FILTER_MAX - SportFrameLogic.KEYS * (36f + SportFrameLogic.GAP) - (if (l.numbers) 110f else 0f) >= SportFrameLogic.MIN_TOOLS)
        }
    }

    @Test fun aPhoneHeldUprightShowsTheFilterAsAnIcon() = assertEquals(Line(numbers = false, tools = false, compact = true), SportFrameLogic.line(352f, 60f, 110f, 48f))

    @Test fun theTitleGoesBeforeAKeyLeavesTheLine() {
        val narrow = SportFrameLogic.line(300f, title = 90f, numbers = 140f, key = 48f, text = 1.3f)
        assertEquals(Line(numbers = false, tools = false, compact = true, title = false), narrow)
        for (w in 230..1200) line(w.toFloat()).let { if (!it.compact) assertTrue(it.title) }
    }

    @Test fun withLargerTextTheToolsMoveEarlier() {
        assertTrue(SportFrameLogic.line(700f, 60f, 110f, 36f).tools)
        assertFalse(SportFrameLogic.line(700f, 78f, 143f, 36f, text = 1.3f).tools)
        assertEquals(line(838f), SportFrameLogic.line(838f, 60f, 110f, 36f, text = 0.85f))
    }

    @Test fun aLongTitleOrLongNumbersMoveTheToolsNotTheKeys() {
        assertTrue(line(700f).tools)
        assertEquals(false, SportFrameLogic.line(700f, title = 180f, numbers = 160f, key = 36f).tools)
    }

    @Test fun upFromTheContentReachesTheTabThenTheToolThenNothing() {
        assertEquals(Zone.TABS, SportFrameLogic.up(Zone.CONTENT, tools = true, below = false))
        assertEquals(Zone.TOOLS, SportFrameLogic.up(Zone.TABS, tools = true, below = false))
        assertNull(SportFrameLogic.up(Zone.TOOLS, tools = true, below = false))
    }

    @Test fun aTabWithoutToolsLeadsUpToTheFilter() {
        assertEquals(Zone.KEYS, SportFrameLogic.up(Zone.TABS, tools = false, below = false))
        assertEquals(Zone.KEYS, SportFrameLogic.up(Zone.TABS, tools = false, below = true))
        assertEquals(Zone.TABS, SportFrameLogic.up(Zone.CONTENT, tools = false, below = true))
    }

    @Test fun toolsBelowTheTabsLieBetweenContentAndTab() {
        assertEquals(Zone.TOOLS, SportFrameLogic.up(Zone.CONTENT, tools = true, below = true))
        assertEquals(Zone.TABS, SportFrameLogic.up(Zone.TOOLS, tools = true, below = true))
        assertEquals(Zone.KEYS, SportFrameLogic.up(Zone.TABS, tools = true, below = true))
    }

    @Test fun downGoesTheSameWayBack() {
        for (tools in listOf(true, false)) for (below in listOf(true, false)) for (z in Zone.entries) {
            if (z == Zone.TOOLS && !tools) continue   // no such place
            val up = SportFrameLogic.up(z, tools, below) ?: continue
            assertEquals("up from $z, tools=$tools, below=$below", z, SportFrameLogic.down(up, tools, below))
        }
        // From the keys beside the tools Down goes to the tab as well
        assertEquals(Zone.TABS, SportFrameLogic.down(Zone.KEYS, tools = true, below = false))
    }

    @Test fun backGoesFromTheContentToTheTabAndFromTheHeadToTheMenu() {
        assertEquals(SportHubLogic.Back.TO_TAB, SportHubLogic.back(hubFocused = true, inTabRow = false, pageOpen = false, quickOpen = false))
        assertEquals(SportHubLogic.Back.PASS, SportHubLogic.back(hubFocused = true, inTabRow = true, pageOpen = false, quickOpen = false))
    }

    @Test fun numbersCountRunningGamesAndAllOfToday() {
        assertEquals(Numbers(2, 5), SportFrameLogic.numbers(listOf(0, 1, 2, 1, 0)))
        assertEquals(Numbers(0, 1), SportFrameLogic.numbers(listOf(2)))
        assertNull(SportFrameLogic.numbers(emptyList()))
    }

    @Test fun theNumbersFollowTheFilter() {
        // (sport, state, on my channels)
        val games = listOf(Triple("soccer", 1, true), Triple("soccer", 0, true), Triple("tennis", 1, false), Triple("tennis", 1, true))
        fun count(sports: Set<String>, mine: Boolean) =
            SportFrameLogic.numbers(SportFilterLogic.filter(games.filter { !mine || it.third }, sports, false, { it.first }, { false }).map { it.second })
        assertEquals(Numbers(3, 4), count(emptySet(), false))
        assertEquals(Numbers(1, 2), count(setOf("soccer"), false))
        assertEquals(Numbers(1, 1), count(setOf("tennis"), true))
        assertNull(count(setOf("golf"), false))
    }

    @Test fun theBadgeIsMissingAtZeroAndStaysShort() {
        assertNull(SportFrameLogic.badge(null))
        assertNull(SportFrameLogic.badge(Numbers(0, 12)))
        assertEquals("6", SportFrameLogic.badge(Numbers(6, 18)))
        assertEquals("99+", SportFrameLogic.badge(Numbers(120, 300)))
    }

    @Test fun aDayKeyNamesTheWeekdayOnce() {
        fun text(d: Int) = SportFrameLogic.dayText(d, "Yesterday", "Today", "Tomorrow", "Sat 2 Jan")
        assertEquals(listOf("Yesterday", "Today", "Tomorrow"), (-1..1).map(::text))
        for (d in listOf(-7, -2, 2, 14)) assertEquals("Sat 2 Jan", text(d))
    }

    @Test fun theChosenDayIsScrolledIntoViewOnlyWhenNeeded() {
        assertEquals(40, SportFrameLogic.inView(now = 40, room = 300, start = 100, size = 80))
        assertEquals(20, SportFrameLogic.inView(now = 40, room = 300, start = 20, size = 80))
        assertEquals(180, SportFrameLogic.inView(now = 40, room = 300, start = 400, size = 80))
        assertEquals(400, SportFrameLogic.inView(now = 40, room = 60, start = 400, size = 80))
    }

    @Test fun theFilterIconCountsEveryChoice() {
        assertNull(SportFrameLogic.filterCount(0, favOnly = false, mine = false))
        assertEquals("2", SportFrameLogic.filterCount(2, favOnly = false, mine = false))
        assertEquals("3", SportFrameLogic.filterCount(1, favOnly = true, mine = true))
    }

    // The setting

    private fun restored(value: String): Any? =
        BackupCheckLogic.read(JSONObject("""{"ipvio_sportset_p2":{"density":["i",1]$value}}""")) { true }["ipvio_sportset_p2"]?.get("look")

    @Test fun aBackupKeepsTheViewAndOneWithoutItGivesTheNewView() {
        assertEquals(1, restored(""","look":["i",1]"""))
        assertNull(restored(""))
        // A value of the wrong type is left out instead of failing when the hub reads it
        assertNull(restored(""","look":["s","classic"]"""))
    }

    @Test fun theViewIsStoredPerProfileAndResetWithTheHub() {
        val dir = "src/main/java/com/ipvio/stream"
        val prefs = File(dir, "SportHubPrefs.kt").readText()
        assertTrue("p.getInt(\"look\", 0)" in prefs)
        assertTrue("Profiles.sp(c, \"ipvio_sportset\")" in prefs)
        assertTrue("fun resetLayout(c: Context) = apply(c, SportHubLogic.Layout())" in prefs)
        assertTrue("SportHubPrefs.resetLayout(ctx)" in File(dir, "SettingsReset.kt").readText())
        assertEquals(SportHubLogic.Look.NEW.id, SportHubLogic.Layout().look)
    }

    @Test fun switchingTheViewKeepsTheStoredChoice() {
        val before = SportHubPrefs.layout()
        SportHubPrefs.preview(before.copy(look = SportHubLogic.Look.CLASSIC.id))
        assertEquals(SportHubLogic.TABS, SportHubPrefs.tabOrder)
        SportHubPrefs.preview(before)
        assertEquals(SportHubLogic.NEW_TABS, SportHubPrefs.tabOrder)
    }
}
