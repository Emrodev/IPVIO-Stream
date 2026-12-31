package com.ipvio.stream

import com.ipvio.stream.SportHubLogic.Tab
import com.ipvio.stream.SportSavedFilterLogic.Choice
import com.ipvio.stream.SportSavedFilterLogic.Saved
import com.ipvio.stream.SportSavedFilterLogic.State
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-754: saved filters of the Sports Hub. */
class SportSavedFilterLogicTest {
    private val L = SportSavedFilterLogic
    private val known = listOf("soccer", "tennis", "hockey", SPORT_OTHER)
    private val soccer = Choice(setOf("soccer"))
    private val german = Choice(setOf("soccer"), lang = true)
    private val none = emptySet<Int>()
    private fun back(list: List<Saved>) = L.decode(L.encode(list), known)

    @Test fun everyPartIsReadBack() {
        val list = listOf(
            Saved("Live soccer", german, Tab.LIVE),
            Saved("Mine", Choice(emptySet(), favOnly = true, mine = true)),
            Saved("Two", Choice(setOf("tennis", "hockey"), mine = true, lang = true), Tab.ARCHIVE)
        )
        assertEquals(list, back(list))
        assertEquals(emptyList<Saved>(), back(emptyList()))
    }

    @Test fun languagesDoNotTurnIntoOnMyChannels() = assertFalse(back(listOf(Saved("a", german))).single().choice.mine)

    @Test fun separatorsInNames() {
        assertEquals("a, b | c ; d", back(listOf(Saved("a, b | c ; d", soccer))).single().name)
        // a line break or a tab cannot make a second line or field
        assertEquals("a b c", back(listOf(Saved(" a\tb\r\nc ", soccer, Tab.LIVE))).single().name)
        assertEquals(L.MAX_NAME, L.cleanName("x".repeat(99)).length)
        assertEquals("", L.cleanName(" \n\t"))
    }

    @Test fun damagedLinesAreLeftOut() {
        val good = L.encode(listOf(Saved("Good", soccer)))
        val text = listOf("", "x", "f\tsoccer", "\tsoccer\tlive", "\tsoccer\t\t  ", "\t\tlive\tnothing chosen", good, "\t\t\t").joinToString("\n")
        assertEquals(listOf(Saved("Good", soccer)), L.decode(text, known))
        assertEquals(emptyList<Saved>(), L.decode(null, known))
        assertEquals(listOf("Good"), L.decode(good + "\r\n", known).map { it.name })
    }

    @Test fun unknownSports() {
        assertEquals(setOf("soccer"), L.decode("\tsoccer,quidditch\t\tA", known).single().choice.sports)
        // nothing known is left: the filter would show all sports, so it goes
        assertEquals(emptyList<Saved>(), L.decode("m\tquidditch\t\tA", known))
    }

    @Test fun unknownTabIsNoTab() = assertNull(L.decode("\tsoccer\tnew-tab\tA", known).single().tab)

    @Test fun atMostEight() {
        var list = emptyList<Saved>()
        repeat(10) { list = L.put(list, Saved("F$it", soccer)) }
        assertEquals((0..7).map { "F$it" }, list.map { it.name })
        assertEquals(State.FULL, L.state(list, Choice(setOf("tennis")), -1))
        assertEquals(L.MAX, L.decode((0..20).joinToString("\n") { "\tsoccer\t\tN$it" }, known).size)
        // replacing still works
        assertEquals("New", L.put(list, Saved("New", soccer), 3)[3].name)
    }

    @Test fun namesAreUnique() {
        val list = listOf(Saved("Soccer", soccer), Saved("soccer 2", german))
        assertEquals("Soccer 3", L.put(list, Saved("Soccer", soccer)).last().name)
        assertEquals("Soccer", L.put(list, Saved("Soccer", german), 0)[0].name)
        val long = "x".repeat(L.MAX_NAME)
        val next = L.freeName(long, listOf(Saved(long, soccer)))
        assertTrue(next.endsWith(" 2") && next.length <= L.MAX_NAME)
    }

    @Test fun aNameThatIsStoredTwiceGetsANumber() {
        val list = L.decode("m\t\t\tA\nl\t\t\ta", setOf("soccer"))
        assertEquals(listOf("A", "a 2"), list.map { it.name })
    }

    @Test fun severalSportsByName() {
        assertEquals(listOf("A"), L.sportNames(listOf("A")))
        assertEquals(listOf("A, B, C"), L.sportNames(listOf("A", "B", "C")))
        assertEquals(4, L.sportNames(listOf("A", "B", "C", "D")).size)
        assertEquals(emptyList<String>(), L.sportNames(emptyList()))
    }

    @Test fun renameAndRemove() {
        val list = listOf(Saved("A", soccer, Tab.LIVE), Saved("B", german))
        assertEquals(listOf("C", "B"), L.rename(list, 0, " C ").map { it.name })
        assertEquals(Tab.LIVE, L.rename(list, 0, "C")[0].tab)
        assertEquals(list, L.rename(list, 0, "  "))
        assertEquals(list, L.rename(list, 5, "C"))
        assertEquals(listOf("B"), L.remove(list, 0).map { it.name })
        assertEquals(list, L.remove(list, 5))
    }

    @Test fun isActive() {
        val list = listOf(Saved("Any tab", soccer), Saved("On Live", soccer, Tab.LIVE), Saved("Lang", german, Tab.SCHEDULE))
        assertEquals(1, L.active(list, soccer, Tab.LIVE, none))
        assertEquals(0, L.active(list, soccer, Tab.TEAMS, none))
        assertEquals(2, L.active(list, german, Tab.SCHEDULE, none))
        assertEquals("another tab is open", -1, L.active(list, german, Tab.LIVE, none))
        assertEquals("one more sport", -1, L.active(list, Choice(setOf("soccer", "tennis")), Tab.LIVE, none))
        assertEquals("favorites too", -1, L.active(list, soccer.copy(favOnly = true), Tab.LIVE, none))
        assertEquals("nothing chosen", -1, L.active(list, Choice(), Tab.LIVE, none))
        // "In my languages" includes "On my channels", whatever that switch was before
        assertEquals(2, L.active(list, german.copy(mine = true), Tab.SCHEDULE, none))
    }

    @Test fun hiddenTab() {
        val s = Saved("On Live", soccer, Tab.LIVE)
        assertEquals(Tab.LIVE, L.opens(s, none))
        val hidden = setOf(Tab.LIVE.index)
        assertNull(L.opens(s, hidden))
        assertEquals("applies on the open tab and is on there", 0, L.active(listOf(s), soccer, Tab.SCHEDULE, hidden))
    }

    @Test fun stateOfTheSaveRow() {
        assertEquals(State.EMPTY, L.state(emptyList(), Choice(), -1))
        assertEquals(State.CAN, L.state(emptyList(), soccer, -1))
        assertEquals(State.SAVED, L.state(listOf(Saved("A", soccer)), soccer, 0))
        // nothing chosen is never saved
        assertEquals(emptyList<Saved>(), L.put(emptyList(), Saved("A", Choice())))
    }

    @Test fun backups() {
        // the key is text and needs no entry in the list of types
        assertEquals("s", BackupCheckLogic.typeOf("ipvio_sportset_p2", "filters"))
        val text = L.encode(listOf(Saved("Live soccer", german, Tab.LIVE)))
        val now = BackupCheckLogic.read(JSONObject().put("ipvio_sportset", JSONObject().put("filters", org.json.JSONArray(listOf("s", text))))) { true }
        assertEquals("Live soccer", L.decode(now["ipvio_sportset"]?.get("filters") as String?, known).single().name)
        // a backup from before has no such key
        val old = BackupCheckLogic.read(JSONObject("""{"ipvio_sportset":{"mine":["b",true]}}""")) { true }
        assertEquals(emptyList<Saved>(), L.decode(old["ipvio_sportset"]?.get("filters") as String?, known))
    }
}
