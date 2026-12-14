package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-272 (ADR 0008): the database as the default for every playlist: mode choice, small start window (T-288), low storage, migration. */
class DatabaseDefaultLogicTest {
    private fun movie(i: Int) = Item("m$i", Kind.MOVIE, "Movie $i", 2000, "http://h/movie/u/p/$i.mp4", null, "G", added = i.toLong() + 1)
    private fun series(i: Int) = Item("s_$i", Kind.SERIES, "Series $i", null, "", null, "S")
    private fun live(i: Int) = Item("l$i", Kind.LIVE, "Channel $i", null, "http://h/live/u/p/$i.ts", null, "L")

    @Test
    fun everyPlaylistUsesTheDatabaseWhateverItsSize() {
        assertTrue(CatalogModeLogic.useDatabase(allowed = true, forced = false, estimate = 1, budget = 100, everyPlaylist = true))
        assertTrue(CatalogModeLogic.useDatabase(allowed = true, forced = false, estimate = 0, budget = 100, everyPlaylist = true))
        // the rollback switch wins
        assertFalse(CatalogModeLogic.useDatabase(allowed = false, forced = false, estimate = 1, budget = 100, everyPlaylist = true))
        // without the default the old rule stays
        assertFalse(CatalogModeLogic.useDatabase(allowed = true, forced = false, estimate = 100, budget = 100, everyPlaylist = false))
        assertTrue(CatalogModeLogic.useDatabase(allowed = true, forced = false, estimate = 101, budget = 100, everyPlaylist = false))
    }

    @Test
    fun startWindowBudgetIsCappedForEveryList() {
        // T-288: a big heap no longer gives a list the whole budget; the cap is the small start window
        assertEquals(CatalogModeLogic.START_WINDOW_BUDGET, CatalogModeLogic.windowBudgetFor(300_000_000L, 512_000_000L))
        // a smaller budget stays as it is, a small heap still keeps room for the guide
        assertEquals(100L, CatalogModeLogic.windowBudgetFor(100L, 512_000_000L))
        assertEquals(50L, CatalogModeLogic.windowBudgetFor(100L, 268_000_000L))
    }

    @Test
    fun startWindowKeepsTheNewestThousandsAndEveryLiveChannelAndReference() {
        val w = CatalogModeLogic.Window(CatalogModeLogic.windowBudgetFor(300_000_000L, 512_000_000L), refs = setOf("m0", "s_0"))
        val live = 5_000
        for (i in 0 until live) w.offer(live(i))
        // 20,000 movies and 10,000 series, newer ones later in the list; m0 and s0 are the oldest and user references
        for (i in 0 until 20_000) w.offer(movie(i))
        for (i in 0 until 10_000) w.offer(series(i))
        val kept = w.items()
        assertEquals(live, kept.count { it.kind == Kind.LIVE })
        val vod = kept.count { it.kind != Kind.LIVE }
        assertTrue("window has $vod movies and series", vod <= CatalogModeLogic.startVodLimit() + 2)
        assertTrue(vod >= CatalogModeLogic.startVodLimit() - 2)
        assertTrue(kept.any { it.id == "m0" })   // user references always stay
        assertTrue(kept.any { it.id == "s_0" })
        assertTrue(w.dropped > 0)
    }

    @Test
    fun startVodLimitIsFiveThousandWithTodaysShares() {
        assertEquals(5_000, CatalogModeLogic.startVodLimit())
    }

    @Test
    fun aStoredWindowIsShrunkOnlyWhenLargerThanTheStartWindowCanBe() {
        val limit = CatalogModeLogic.startVodLimit()
        // the maintainer's list: 56,632 live channels, 220,394 stored titles
        assertTrue(CatalogModeLogic.shrinkStored(stored = 220_394, live = 56_632, refs = 120))
        // exactly as large as the small window can be: not rewritten (so it happens once)
        assertFalse(CatalogModeLogic.shrinkStored(stored = 56_632 + 120 + limit, live = 56_632, refs = 120))
        assertTrue(CatalogModeLogic.shrinkStored(stored = 56_632 + 120 + limit + 1, live = 56_632, refs = 120))
        // a small playlist is never rewritten, unknown live count: no rewrite
        assertFalse(CatalogModeLogic.shrinkStored(stored = 3_000, live = 200, refs = 0))
        assertFalse(CatalogModeLogic.shrinkStored(stored = 220_394, live = -1, refs = 0))
    }

    @Test
    fun lowStorageFallsBackToTheMemoryPathOnlyForListsThatFit() {
        assertTrue(CatalogModeLogic.lowStorageFallsBack(forced = true, everyPlaylist = true, estimate = 1_000, budget = 100))
        assertTrue(CatalogModeLogic.lowStorageFallsBack(forced = false, everyPlaylist = true, estimate = 100, budget = 100))
        assertTrue(CatalogModeLogic.lowStorageFallsBack(forced = false, everyPlaylist = true, estimate = 0, budget = 100))   // unknown
        assertFalse(CatalogModeLogic.lowStorageFallsBack(forced = false, everyPlaylist = true, estimate = 101, budget = 100))
        assertFalse(CatalogModeLogic.lowStorageFallsBack(forced = false, everyPlaylist = false, estimate = 1, budget = 100))
    }

    @Test
    fun migrationRunsOnceForAMemoryModePlaylistWithAStoredList() {
        fun m(every: Boolean = true, forced: Boolean = false, marker: Long = 0L, gz: Boolean = true, storage: Boolean = true, tried: Boolean = false, alone: Boolean = true) =
            CatalogModeLogic.migrate(every, forced, marker, gz, storage, tried, alone)
        assertTrue(m())
        assertFalse(m(every = false))
        assertFalse(m(forced = true))        // the test build builds before the start
        assertFalse(m(marker = 1234L))       // already in the database mode
        assertFalse(m(gz = false))           // nothing to build from: the next load downloads
        assertFalse(m(storage = false))      // low storage: the memory path stays
        assertFalse(m(tried = true))
        assertFalse(m(alone = false))        // several playlists or a sublist: the database does not serve the screens
    }

    @Test
    fun startKeepsTheStoredListForAMemoryPlaylistInTheDefaultMode() {
        // release build, default mode: not forced, so the stored list (memory mode) is the start; the migration follows
        assertEquals(CatalogModeLogic.Start.STORED,
            CatalogModeLogic.start(binExists = true, binWindow = false, dbValid = false, gz = true, forced = false))
        // a window with a valid database: stored window
        assertEquals(CatalogModeLogic.Start.STORED,
            CatalogModeLogic.start(binExists = true, binWindow = true, dbValid = true, gz = true, forced = false))
        // a window whose database is gone: built from the stored whole list, without a download
        assertEquals(CatalogModeLogic.Start.BUILD_FROM_STORED,
            CatalogModeLogic.start(binExists = true, binWindow = true, dbValid = false, gz = true, forced = false))
        // nothing stored: download
        assertEquals(CatalogModeLogic.Start.DOWNLOAD,
            CatalogModeLogic.start(binExists = false, binWindow = false, dbValid = false, gz = false, forced = false))
    }

    @Test
    fun migrationLineHasNumbersOnly() {
        assertEquals("Database mode: migration done, used from the next start (123 titles, 4500 ms)",
            CatalogModeLogic.migrateLine("done, used from the next start", 4500L, 123))
    }
}
