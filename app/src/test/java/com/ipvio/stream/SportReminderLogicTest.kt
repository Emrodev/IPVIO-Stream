package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SportReminderLogicTest {
    private fun r(k: String, s: Long, l: String = "A – B") = SportReminderLogic.Reminder(k, s, l)
    private val L = SportReminderLogic

    @Test fun encodeAndDecodeRoundTrip() {
        val list = listOf(r("soccer/ger.1|1", 1000, "Dortmund – Bayern"), r("ch|7|2000", 2000, "Snooker · Eurosport"))
        val back = L.decode(L.encode(list))
        assertEquals(list.map { it.key }, back.map { it.key }); assertEquals(list.map { it.start }, back.map { it.start }); assertEquals(list.map { it.label }, back.map { it.label })
    }
    @Test fun decodeOfNothingIsEmpty() { assertTrue(L.decode(null).isEmpty()); assertTrue(L.decode("").isEmpty()); assertTrue(L.decode("  ").isEmpty()) }
    @Test fun decodeSkipsDamagedLines() {
        val s = "k1\t100\tok\nbroken\nk2\tabc\tbad number\n\t50\tno key\nk3\t0\tzero start\nk4\t300\tfine"
        assertEquals(listOf("k1", "k4"), L.decode(s).map { it.key })
    }
    @Test fun decodeKeepsTheFirstLineOfAKey() = assertEquals(100L, L.decode("k\t100\ta\nk\t200\tb").single().start)
    @Test fun labelsWithTabsAndNewlinesStayOneLine() {
        val back = L.decode(L.encode(listOf(r("k", 5, "a\tb\nc"))))
        assertEquals(1, back.size); assertEquals("a b c", back[0].label)
    }
    @Test fun toggleAddsAndRemoves() {
        val one = L.toggle(emptyList(), r("k", 10)); assertTrue(L.has(one, "k"))
        assertFalse(L.has(L.toggle(one, r("k", 10)), "k"))
    }
    @Test fun toggleKeepsTheOtherReminders() = assertEquals(listOf("b"), L.toggle(listOf(r("a", 1), r("b", 2)), r("a", 1)).map { it.key })
    @Test fun toggleCapsTheListAndDropsTheEarliest() {
        var l = emptyList<SportReminderLogic.Reminder>()
        for (i in 1..(L.MAX + 5)) l = L.toggle(l, r("k$i", i.toLong()))
        assertEquals(L.MAX, l.size); assertFalse(L.has(l, "k1")); assertTrue(L.has(l, "k${L.MAX + 5}"))
    }
    @Test fun aNewReminderThatStartsFirstIsKeptInAFullList() {
        val full = (1..L.MAX).map { r("k$it", 100L + it) }
        val l = L.toggle(full, r("new", 1))
        assertEquals(L.MAX, l.size); assertTrue(L.has(l, "new")); assertFalse(L.has(l, "k1")); assertTrue(L.has(l, "k2"))
        assertEquals(l.map { it.start }.sorted(), l.map { it.start })
    }
    @Test fun dueFiresTenMinutesBeforeTheStart() {
        val now = 10_000L
        assertTrue(L.due(listOf(r("a", now + 600)), now, 600).isNotEmpty())
        assertTrue(L.due(listOf(r("a", now + 601)), now, 600).isEmpty())
    }
    @Test fun everyLeadIsDueToTheSecond() {
        val now = 10_000L
        assertEquals(listOf(5, 10, 15, 30), L.LEADS)
        for (min in L.LEADS) {
            val sec = min * 60L
            assertEquals("$min", 1, L.due(listOf(r("a", now + sec)), now, sec).size)
            assertTrue("$min", L.due(listOf(r("a", now + sec + 1)), now, sec).isEmpty())
            assertTrue("$min", L.soon(now + sec, now, sec)); assertFalse("$min", L.soon(now + sec + 1, now, sec)); assertFalse("$min", L.soon(now - 1, now, sec))
        }
    }
    @Test fun anUnknownLeadIsTheDefault() {
        assertEquals(10, L.lead(null)); assertEquals(10, L.lead(0)); assertEquals(10, L.lead(7)); assertEquals(10, L.lead(-5))
        L.LEADS.forEach { assertEquals(it, L.lead(it)) }
    }
    @Test fun theBackupKnowsTheLeadAsANumber() = assertEquals("i", BackupCheckLogic.typeOf("ipvio_sportalerts_p2", "lead"))
    @Test fun dueStillFiresShortlyAfterTheStart() = assertEquals(1, L.due(listOf(r("a", 10_000 - 120)), 10_000, 600).size)
    @Test fun staleReminderNeverFires() {
        val old = r("a", 10_000 - L.STALE_SEC - 1)
        assertTrue(L.due(listOf(old), 10_000, 600).isEmpty()); assertEquals(1, L.stale(listOf(old), 10_000).size)
    }
    @Test fun dueAreOrderedByStart() = assertEquals(listOf("b", "a"), L.due(listOf(r("a", 10_300), r("b", 10_100)), 10_000, 600).map { it.key })
    @Test fun aFutureReminderIsNeitherDueNorStale() {
        val f = listOf(r("a", 50_000)); assertTrue(L.due(f, 10_000, 600).isEmpty()); assertTrue(L.stale(f, 10_000).isEmpty())
    }
    @Test fun broadcastKeyHasChannelAndStart() = assertEquals("ch|42|1700", L.broadcastKey("42", 1700))

    // T-758: the notification while the app is closed
    private fun next(list: List<SportReminderLogic.Reminder>, now: Long, lead: Int = 10, on: Boolean = true, front: Boolean = false, may: Boolean = true) =
        L.nextAlarm(on, list, now, lead * 60L, front, may)

    @Test fun theAlarmComesAtTheLeadOfTheFirstReminder() {
        val l = listOf(r("b", 50_000), r("a", 40_000))
        for (min in L.LEADS) assertEquals("$min", 40_000L - min * 60, next(l, 10_000, min))
        assertEquals("removed", 50_000L - 600, next(l.filter { it.key != "a" }, 10_000))
    }
    @Test fun noAlarmWithoutARemainingReminder() {
        assertEquals(null, next(emptyList(), 10_000))
        assertEquals("stale", null, next(listOf(r("a", 10_000 - L.STALE_SEC - 1)), 10_000))
    }
    @Test fun noAlarmWhileTheSwitchIsOff() = assertEquals(null, next(listOf(r("a", 40_000), r("b", 10_100)), 10_000, on = false))
    @Test fun aDueReminderComesAtOnce() {   // marked inside its lead, or the device was off
        assertEquals(10_000L, next(listOf(r("a", 11_200)), 10_000, lead = 30))
        assertEquals(10_000L, next(listOf(r("a", 9_000)), 10_000))
    }
    @Test fun inFrontTheCardGetsAMinute() {
        assertEquals(10_000 + L.IN_FRONT_SEC, next(listOf(r("a", 10_300)), 10_000, front = true))
        assertEquals("the next one is nearer", 10_010L, next(listOf(r("a", 10_300), r("b", 10_610)), 10_000, front = true))
    }
    @Test fun withoutThePermissionNoAlarmForADueReminder() {
        assertEquals(null, next(listOf(r("a", 10_300)), 10_000, may = false))
        assertEquals(39_400L, next(listOf(r("a", 10_300), r("b", 40_000)), 10_000, may = false))
    }
    @Test fun aReminderComesOnce() {
        val l = listOf(r("due", 10_300), r("later", 40_000), r("old", 10_000 - L.STALE_SEC - 1))
        val rest = L.rest(l, L.dueIf(true, l, 10_000, 600), 10_000)
        assertEquals(listOf("later"), rest.map { it.key })
        assertTrue(L.due(rest, 10_000, 600).isEmpty()); assertEquals(39_400L, next(rest, 10_000))
        assertEquals("a longer lead does not bring it back", 38_200L, next(rest, 10_000, lead = 30))
    }
    @Test fun switchedOffKeepsWhatIsNotStale() {
        val l = listOf(r("due", 10_300), r("old", 10_000 - L.STALE_SEC - 1))
        assertEquals(listOf("due"), L.rest(l, L.dueIf(false, l, 10_000, 600), 10_000).map { it.key })
    }
    @Test fun aShowKnowsItsChannelAndAGameHasNone() {
        assertEquals("42", L.channelOf(L.broadcastKey("42", 1700))); assertEquals("a|b", L.channelOf(L.broadcastKey("a|b", 1700)))
        assertEquals(null, L.channelOf("soccer/ger.1|1")); assertEquals(null, L.channelOf("ch|")); assertEquals(null, L.channelOf("ch||5"))
    }
}
