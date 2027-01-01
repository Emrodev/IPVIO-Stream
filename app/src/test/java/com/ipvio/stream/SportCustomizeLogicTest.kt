package com.ipvio.stream

import com.ipvio.stream.SportHubLogic.Arrangement
import com.ipvio.stream.SportHubLogic.Layout
import com.ipvio.stream.SportHubLogic.Look
import com.ipvio.stream.SportHubLogic.Section
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** T-749 (step 4): the values of "Customize Sports Hub", its optional parts and the arrangements. */
class SportCustomizeLogicTest {
    private val usual = listOf(Section.FEATURED, Section.EXCITING, Section.LIVE, Section.UPCOMING, Section.FINALS, Section.NEWS)

    /** What the app reads from the stored texts ([SportHubPrefs.init]). */
    private fun read(sections: String?, off: String?, look: Int = 0) =
        Layout(sectionOrder = SportHubLogic.sectionOrder(sections), sectionsOff = SportHubLogic.offWith(off, sections), look = look)

    /** What [SportHubPrefs.apply] writes. */
    private fun write(l: Layout) = l.sectionOrder.joinToString(",") { it.id } to l.sectionsOff.sorted().joinToString(",")

    // The defaults are the hub as it was

    @Test fun withoutStoredValuesNothingIsNew() {
        val l = read("", "")
        assertEquals(Layout(), l)
        assertEquals(usual, l.sections)
        assertEquals(SportHubLogic.NavLabel.BOTH, SportHubLogic.navLabelOf(l.navLabel))
        assertEquals(SportHubLogic.Group.COMPETITION, SportHubLogic.groupOf(l.group))
        assertEquals(SportHubLogic.RowStyle.BOARD, SportHubLogic.rowStyleOf(l.rowStyle))
        assertEquals(listOf(0, 0), listOf(l.cols, l.sectionCount))
    }

    @Test fun unknownStoredNumbersAreTheDefault() {
        for (n in listOf(-1, 4, 7, 99)) {
            assertEquals(0, SportHubLogic.navLabelOf(n).id)
            assertEquals(0, SportHubLogic.groupOf(n).id)
            assertEquals(0, SportHubLogic.rowStyleOf(n).id)
            assertEquals(0, SportHubLogic.columnsOf(n))
            assertEquals(0, SportHubLogic.countOf(n))
        }
        assertEquals(listOf(3, 5, 8), listOf(3, 5, 8).map { SportHubLogic.countOf(it) })
    }

    // Optional parts

    @Test fun anOlderOrderOrBackupKeepsTheOptionalPartsOff() {
        // As earlier versions wrote them: the order of all their parts with every change, and the hidden ones
        for (sections in listOf(null, "", "featured,live,upcoming,finals,news", "news,finals,upcoming,live,exciting,featured")) for (off in listOf(null, "", "news", "news,exciting")) {
            val l = read(sections, off)
            assertTrue("$sections / $off", l.sections.none { it.optional })
            assertEquals(usual.toSet() - l.sections.toSet(), SportHubLogic.sectionsOff(off).map { id -> Section.entries.first { it.id == id } }.toSet())
        }
        assertEquals(listOf(Section.NEWS, Section.FINALS, Section.UPCOMING, Section.LIVE, Section.EXCITING, Section.FEATURED), read("news,finals,upcoming,live,exciting,featured", "").sections)
    }

    @Test fun anotherChangeDoesNotSwitchThemOn() {
        val (sections, off) = write(read("news,live", "finals").copy(density = 2))
        assertTrue(read(sections, off).sections.none { it.optional })
    }

    @Test fun anOptionalPartThatIsOnStaysOnAfterARestart() {
        val on = Layout().copy(sectionsOff = SportHubLogic.OPTIONAL - Section.TABLE.id)
        val (sections, off) = write(on)
        assertEquals(on.sections, read(sections, off).sections)
        assertEquals(listOf(Section.FINALS, Section.TABLE, Section.NEWS), read(sections, off).sections.takeLast(3))
    }

    @Test fun classicOffersAndShowsNoOptionalPartAndForgetsNone() {
        val all = Layout(sectionsOff = emptySet())
        val classic = all.copy(look = Look.CLASSIC.id)
        assertEquals(usual, classic.sections)
        assertEquals(usual, classic.offered)
        assertEquals(SportHubLogic.SECTIONS, classic.copy(look = Look.NEW.id).sections)
    }

    @Test fun movingInClassicSkipsTheOptionalPartsAndLeavesThemInPlace() {
        val classic = Layout(look = Look.CLASSIC.id)
        val moved = SportHubLogic.moveSection(classic.sectionOrder, classic.offered, Section.FINALS, -1)
        assertEquals(listOf(Section.FEATURED, Section.EXCITING, Section.LIVE, Section.FINALS, Section.UPCOMING, Section.NEWS), moved.filter { !it.optional })
        assertEquals(Section.AGAIN, moved[4])
        assertEquals(SportHubLogic.SECTIONS.toSet(), moved.toSet())
        // In the new view every part is one step
        val new = Layout()
        assertEquals(listOf(Section.FINALS, Section.AGAIN), SportHubLogic.moveSection(new.sectionOrder, new.offered, Section.FINALS, -1).subList(4, 6))
        assertEquals(new.sectionOrder, SportHubLogic.moveSection(new.sectionOrder, new.offered, Section.NEWS, 1))
    }

    // Arrangements

    @Test fun anArrangementIsRecognisedByItsValuesOnly() {
        assertNull(SportHubLogic.arrangementOf(Layout()))
        for (a in Arrangement.entries) {
            val l = SportHubLogic.arrange(a, Layout(density = 2, crests = false))
            assertEquals(a, SportHubLogic.arrangementOf(l))
            assertEquals(l, SportHubLogic.arrange(a, l))
            assertFalse(SportHubLogic.asItComes(l))
            assertNull(SportHubLogic.arrangementOf(l.copy(sectionCount = 3)))
            assertEquals(SportHubLogic.SECTIONS.toSet(), l.sectionOrder.toSet())
            assertEquals(a.on, l.sections)
        }
        assertEquals(SportHubLogic.SECTIONS, SportHubLogic.arrange(Arrangement.EVERYTHING, Layout()).sections)
    }

    @Test fun anArrangementLeavesTabsSizeAndRowContentAlone() {
        val own = Layout(
            ownOrder = SportHubLogic.tabOrder("archive,live"), hidden = setOf(3), start = 1, density = 1, crests = false, channel = false, league = false, navLabel = 2
        )
        for (a in Arrangement.entries) {
            val l = SportHubLogic.arrange(a, own)
            assertEquals(own, l.copy(sectionOrder = own.sectionOrder, sectionsOff = own.sectionsOff, yours = own.yours, cols = own.cols, group = own.group, rowStyle = own.rowStyle, sectionCount = own.sectionCount))
        }
    }

    @Test fun oneUndoTakesAnArrangementBack() {
        val own = Layout(sectionsOff = SportHubLogic.OPTIONAL + "news", cols = 1)
        val history = UndoHistory<Layout>().before("pick", own)
        assertEquals(own, history.undo(SportHubLogic.arrange(Arrangement.TV_GUIDE, own)).first)
    }

    @Test fun onlyAHubNobodyArrangedIsCalledDefault() {
        assertTrue(SportHubLogic.asItComes(Layout(density = 2, hidden = setOf(1), look = 1)))
        for (l in listOf(Layout(cols = 1), Layout(group = 2), Layout(rowStyle = 1), Layout(sectionCount = 5), Layout(yours = false), Layout(sectionsOff = emptySet()))) assertFalse(SportHubLogic.asItComes(l))
    }

    // Storage

    @Test fun theNewKeysHaveTheirTypeAndSurviveABackup() {
        for (key in listOf("navLabel", "cols", "group", "rowStyle", "sectionCount")) assertEquals(key, "i", BackupCheckLogic.typeOf("ipvio_sportset_p3", key))
        val file = BackupCheckLogic.read(JSONObject("""{"ipvio_sportset":{"cols":["i",1],"group":["s","time"],"sections":["s","table,live"],"sectionsOff":["s",""]}}""")) { true }["ipvio_sportset"]!!
        assertEquals(1, file["cols"])
        assertNull(file["group"])   // a wrong type is left out instead of failing when the hub reads it
        assertTrue(Section.TABLE in read(file["sections"] as String, file["sectionsOff"] as String).sections)
    }

    /** Every value of the arrangement is read, previewed and written: one that is missing would be lost at the next start or in an undo. */
    @Test fun everyNewValueIsReadPreviewedAndStored() {
        val src = File("src/main/java/com/ipvio/stream/SportHubPrefs.kt").readText()
        for (key in listOf("navLabel", "cols", "group", "rowStyle", "sectionCount")) {
            assertTrue(key, "p.getInt(\"$key\", 0)" in src)
            assertTrue(key, "$key = l.$key" in src)
            assertTrue(key, ".putInt(\"$key\", l.$key)" in src)
        }
        val before = SportHubPrefs.layout()
        val trial = before.copy(navLabel = 2, cols = 1, group = 2, rowStyle = 1, sectionCount = 8)
        SportHubPrefs.preview(trial)
        assertEquals(trial, SportHubPrefs.layout())
        SportHubPrefs.preview(before)
        assertNotEquals(trial, SportHubPrefs.layout())
    }

    // What the values do

    @Test fun columnsFollowTheChoiceWhereTheScreenAllowsIt() {
        fun columns(chose: Int, narrow: Boolean = false, wide: Boolean = false) = SportRowLogic.columns(chose, narrow, wide)
        assertEquals(listOf(2, 1, 1), listOf(columns(0), columns(0, narrow = true), columns(0, wide = true)))
        assertEquals(listOf(1, 1), listOf(columns(1), columns(1, wide = true)))
        assertEquals(listOf(2, 1, 2), listOf(columns(2), columns(2, narrow = true), columns(2, wide = true)))
    }

    @Test fun byTimeSortsByStartAndKeepsTheNewestResultFirst() {
        fun sort(vararg g: Pair<Int, Long>) = SportRowLogic.byTime(g.toList(), { it.first == 2 }, { it.second }).map { it.second }
        assertEquals(listOf(1L, 2L, 3L), sort(1 to 3L, 0 to 1L, 2 to 2L))
        assertEquals(listOf(9L, 5L, 7L), sort(2 to 9L, 2 to 5L, 2 to 7L))
        assertEquals(emptyList<Long>(), sort())
    }

    private fun once(order: List<Section>, count: Int = 0, again: List<String> = emptyList(), exciting: List<String> = emptyList()) = SportOverviewLogic.once(
        order, "l1", true, listOf("f1", "l2"), (1..12).map { "l$it" }, (1..12).map { "n$it" }, (1..12).map { "f$it" }, exciting, again = again, count = count
    ) { it }

    @Test fun theChosenNumberHoldsForEveryPart() {
        for (n in listOf(3, 5, 8)) once(SportHubLogic.SECTIONS, n, listOf("f3", "f4", "f5"), listOf("l3", "l4", "l5", "l6")).let { p ->
            assertEquals(listOf(n, n, n, 3, minOf(4, n)), listOf(p.live.size, p.upcoming.size, p.finals.size, p.again.size, p.exciting.size))
            assertEquals(2, p.yours?.size)
        }
        once(usual).let { assertEquals(listOf(6, 8, 8), listOf(it.live.size, it.upcoming.size, it.finals.size)) }
    }

    @Test fun aGameToWatchAgainStandsThereAndNotInTheResults() {
        val again = listOf("f1", "f2", "f4")
        val above = once(SportHubLogic.SECTIONS, again = again)
        assertEquals(listOf("f2", "f4"), above.again)   // f1 stands in "Today for you"
        assertEquals(listOf("f3", "f5"), above.finals.take(2))
        // Also when the results stand above it
        val below = once(listOf(Section.FEATURED, Section.FINALS, Section.AGAIN), again = again)
        assertEquals(listOf("f2", "f4"), below.again)
        assertEquals(listOf("f3", "f5"), below.finals.take(2))
        // Off: nothing changes
        assertEquals(once(usual).finals, once(usual, again = again).finals)
        assertEquals(emptyList<String>(), once(usual, again = again).again)
    }
}
