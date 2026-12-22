package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-393: the player menu has a short first level and no entry of the former single list got lost. */
class PlayerMenuLogicTest {
    private val bools = listOf(false, true)

    @Test fun firstLevelIsShortAndStartsWithTheFrequentOnes() {
        for (live in bools) for (last in bools) {
            val top = PlayerMenuLogic.top(live, last)
            assertTrue(top.size <= PlayerMenuLogic.MAX_TOP)
            assertEquals(listOf(PlayerMenuLogic.TRACKS, PlayerMenuLogic.ASPECT), top.take(2))
            assertEquals(PlayerMenuLogic.MORE, top.last())
        }
    }

    @Test fun everyFormerEntryIsStillThere() {
        for (live in bools) for (series in bools) for (last in bools) {
            // the single list before T-393 (20 = extra picture, 9 = last channel only live)
            val before = buildList {
                if (live) add(20)
                addAll(listOf(0, 1, 30, 31, 2, 3, 4))
                if (series) addAll(listOf(5, 13))
                addAll(listOf(6, 10, 14, 11, 8))
                if (live && last) add(9)
                add(7)
            }
            val now = PlayerMenuLogic.top(live, last) + PlayerMenuLogic.more(live, series)
            assertEquals("twice", now.size, now.toSet().size)
            assertEquals(before.toSet(), now.toSet() - setOf(PlayerMenuLogic.TRACKS, PlayerMenuLogic.MORE))
        }
    }

    @Test fun liveMenuHoldsOnlyWhatMakesSense() {
        val plain = PlayerMenuLogic.live(subtitles = false, quality = false, lastChannel = false, seekable = false, speed = false)
        assertEquals(
            listOf(PlayerMenuLogic.TRACKS, PlayerMenuLogic.AV_DELAY, PlayerMenuLogic.ASPECT, PlayerMenuLogic.SECOND, PlayerMenuLogic.SLEEP,
                PlayerMenuLogic.CLOCK, PlayerMenuLogic.TECH, PlayerMenuLogic.EXTERNAL),
            plain
        )
        val all = PlayerMenuLogic.live(subtitles = true, quality = true, lastChannel = true, seekable = true, speed = true)
        assertEquals("twice", all.size, all.toSet().size)
        assertEquals(
            setOf(PlayerMenuLogic.SUB_STYLE, PlayerMenuLogic.SUB_DELAY, PlayerMenuLogic.QUALITY, PlayerMenuLogic.LAST_CHANNEL,
                PlayerMenuLogic.SPEED, PlayerMenuLogic.STEP),
            all.toSet() - plain.toSet()
        )
        // films and series only
        for (id in listOf(PlayerMenuLogic.AUTO_NEXT, PlayerMenuLogic.SKIP_OUTRO, PlayerMenuLogic.BAR_END_TIME, PlayerMenuLogic.END_TIME, PlayerMenuLogic.MORE)) {
            assertFalse(id in all)
        }
    }

    @Test fun secondPictureMenuHasEverySetting() {
        assertEquals(setOf(21, 22, 23, 24, 25, 26), PlayerMenuLogic.second(split = false).toSet())
        assertEquals(setOf(21, 22, 23, 26), PlayerMenuLogic.second(split = true).toSet())
        assertEquals(PlayerMenuLogic.SECOND_OFF, PlayerMenuLogic.second(true).last())
    }

    @Test fun switchesAndQuietValues() {
        assertTrue(PlayerMenuLogic.isSwitch(PlayerMenuLogic.AUTO_NEXT))
        assertFalse("opens a page", PlayerMenuLogic.isSwitch(PlayerMenuLogic.CLOCK))
        assertFalse(PlayerMenuLogic.isActive("Aus")); assertFalse(PlayerMenuLogic.isActive(AvSyncLogic.label(0)))
        assertTrue(PlayerMenuLogic.isActive("30 min"))
    }

    @Test fun nameOfAKeyIsCentredAndStaysOnTheScreen() {
        assertEquals(480f, PlayerBarLogic.labelX(500f, 60, 100, 1920, 56), 0.01f)
        assertEquals("left edge", 56f, PlayerBarLogic.labelX(56f, 60, 300, 1920, 56), 0.01f)
        assertEquals("right edge", 1564f, PlayerBarLogic.labelX(1804f, 60, 300, 1920, 56), 0.01f)
        assertEquals("wider than the screen", 56f, PlayerBarLogic.labelX(500f, 60, 1900, 1920, 56), 0.01f)
    }
}
