package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private typealias A = ColourKeyLogic.Action

/** T-160c: colour keys as shortcuts (stored string, defaults, press versus hold). */
class ColourKeyLogicTest {
    @Test fun defaults_when_nothing_is_stored() {
        assertEquals(ColourKeyLogic.DEFAULTS, ColourKeyLogic.parse(null))
        assertEquals(ColourKeyLogic.DEFAULTS, ColourKeyLogic.parse(""))
        assertEquals(A.LAST_CHANNEL, ColourKeyLogic.DEFAULTS[ColourKeyLogic.slot(0, false)])
        assertEquals(A.CONTINUE, ColourKeyLogic.DEFAULTS[ColourKeyLogic.slot(0, true)])
        assertEquals(A.SEARCH, ColourKeyLogic.DEFAULTS[ColourKeyLogic.slot(2, false)])
        assertEquals(A.GUIDE, ColourKeyLogic.DEFAULTS[ColourKeyLogic.slot(3, false)])
        assertEquals(ColourKeyLogic.SLOTS, ColourKeyLogic.DEFAULTS.size)
    }

    @Test fun unknown_or_damaged_slots_fall_back_one_by_one() {
        val l = ColourKeyLogic.parse("surprise,???,,mute")
        assertEquals(A.SURPRISE, l[0])
        assertEquals(ColourKeyLogic.DEFAULTS[1], l[1])
        assertEquals(ColourKeyLogic.DEFAULTS[2], l[2])
        assertEquals(A.MUTE, l[3])
        for (i in 4 until ColourKeyLogic.SLOTS) assertEquals(ColourKeyLogic.DEFAULTS[i], l[i])
        // Extra entries are ignored
        assertEquals(ColourKeyLogic.SLOTS, ColourKeyLogic.parse("none,none,none,none,none,none,none,none,none,none").size)
    }

    @Test fun write_and_parse_round_trip() {
        var l = ColourKeyLogic.DEFAULTS
        l = ColourKeyLogic.with(l, 5, A.NONE)
        l = ColourKeyLogic.with(l, 0, A.PHONE)
        val s = ColourKeyLogic.write(l)
        assertEquals("phone,cont,favs,mylist,search,none,guide,mute", s)
        assertEquals(l, ColourKeyLogic.parse(s))
    }

    @Test fun action_ids_are_unique_and_every_choice_is_listed() {
        assertEquals(A.entries.size, A.entries.map { it.id }.toSet().size)
        assertEquals(A.entries.toSet(), ColourKeyLogic.CHOICES.toSet())
        for (a in A.entries) assertEquals(a, A.of(a.id))
        assertNull(A.of("nope"))
    }

    @Test fun area_actions_open_menu_areas() {
        assertEquals(MenuLogic.SEARCH, ColourKeyLogic.tabOf(A.SEARCH))
        assertEquals(MenuLogic.FAVS, ColourKeyLogic.tabOf(A.FAVORITES))
        assertEquals(3, ColourKeyLogic.tabOf(A.LIVE))
        assertEquals(1, ColourKeyLogic.tabOf(A.MOVIES))
        assertEquals(2, ColourKeyLogic.tabOf(A.SERIES))
        for (a in listOf(A.NONE, A.LAST_CHANNEL, A.CONTINUE, A.GUIDE, A.MUTE, A.PHONE, A.SURPRISE)) assertNull("$a", ColourKeyLogic.tabOf(a))
    }

    @Test fun short_press_fires_on_key_up() {
        val t = ColourKeyLogic.Tracker()
        assertNull(t.down(0, 0, 1_000))
        assertEquals(false, t.up(0, 1_150))
    }

    @Test fun remote_with_repeats_fires_hold_once_and_not_the_press() {
        val t = ColourKeyLogic.Tracker()
        assertNull(t.down(1, 0, 0))
        assertNull(t.down(1, 1, 300))   // repeats before the hold time do nothing
        assertEquals(true, t.down(1, 2, ColourKeyLogic.HOLD_MS))
        assertNull(t.down(1, 3, ColourKeyLogic.HOLD_MS + 50))
        assertNull(t.up(1, ColourKeyLogic.HOLD_MS + 400))   // the hold already ran
    }

    @Test fun remote_without_repeats_decides_hold_on_key_up() {
        val t = ColourKeyLogic.Tracker()
        assertNull(t.down(2, 0, 0))
        assertEquals(true, t.up(2, ColourKeyLogic.HOLD_MS + 10))
        // The next press starts clean
        assertNull(t.down(2, 0, 5_000))
        assertEquals(false, t.up(2, 5_100))
    }

    @Test fun key_up_without_a_tracked_down_counts_as_a_press() {
        assertEquals(false, ColourKeyLogic.Tracker().up(3, 10))
        assertTrue(ColourKeyLogic.HOLD_MS in 400..1_000)
    }
}
