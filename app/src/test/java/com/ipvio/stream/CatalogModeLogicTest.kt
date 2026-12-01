package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-108f/g: mode choice, the in-memory window of the database mode, storage check, start and clean-up rules. */
class CatalogModeLogicTest {
    private fun movie(i: Int, added: Long = 0L) = Item("m$i", Kind.MOVIE, "Movie $i", 2000, "http://h/movie/u/p/$i.mp4", null, "G", added = added)
    private fun series(i: Int) = Item("s_$i", Kind.SERIES, "Series $i", null, "", null, "S")
    private fun live(i: Int) = Item("l$i", Kind.LIVE, "Ch $i", null, "http://h/u/p/$i", null, "L")

    @Test
    fun databaseModeOnlyWhenTooBigOrForced() {
        assertFalse(CatalogModeLogic.useDatabase(allowed = true, forced = false, estimate = 100, budget = 100))
        assertTrue(CatalogModeLogic.useDatabase(allowed = true, forced = false, estimate = 101, budget = 100))
        assertTrue(CatalogModeLogic.useDatabase(allowed = true, forced = true, estimate = 1, budget = 100))
        assertFalse(CatalogModeLogic.useDatabase(allowed = false, forced = true, estimate = 1_000, budget = 100))
    }

    @Test
    fun windowKeepsLiveRefsAndNewestInParseOrder() {
        // Budget so small that only the minimum per kind fits
        val w = CatalogModeLogic.Window(budget = 1_000L, refs = setOf("m5"))
        val all = ArrayList<Item>()
        for (i in 0 until 3) all.add(live(i))
        for (i in 0 until CatalogModeLogic.MIN_PER_KIND + 100) all.add(movie(i, added = i.toLong() + 1))
        for (i in 0 until 10) all.add(series(i))
        all.forEach { w.offer(it) }
        val kept = w.items()
        // live channels and the referenced old movie stay
        assertTrue(kept.take(3).all { it.kind == Kind.LIVE })
        assertTrue(kept.any { it.id == "m5" })
        // movies: the newest MIN_PER_KIND (dates 101 … MIN+100) plus the reference
        val movies = kept.filter { it.kind == Kind.MOVIE }
        assertEquals(CatalogModeLogic.MIN_PER_KIND + 1, movies.size)
        assertTrue(movies.filter { it.id != "m5" }.all { it.added > 100 })
        // parse order kept
        val idx = kept.map { all.indexOf(it) }
        assertEquals(idx.sorted(), idx)
        assertEquals(listOf(3, CatalogModeLogic.MIN_PER_KIND + 100, 10), w.total.toList())
        assertEquals(99, w.dropped)
    }

    @Test
    fun undatedListKeepsItsEndLikeNewestN() {
        val w = CatalogModeLogic.Window(budget = 1_000L, refs = emptySet())
        val all = (0 until CatalogModeLogic.MIN_PER_KIND + 50).map { movie(it) }
        all.forEach { w.offer(it) }
        val kept = w.items()
        assertEquals(all.takeLast(CatalogModeLogic.MIN_PER_KIND), kept)
        // the newest 40 of the window are the newest 40 of the whole list (Home row "Newly added")
        assertEquals(RecentSortLogic.newestN(all, 40) { it.added }, RecentSortLogic.newestN(kept, 40) { it.added })
    }

    @Test
    fun datedWindowGivesTheSameNewestRowAsTheWholeList() {
        val w = CatalogModeLogic.Window(budget = 1_000L, refs = emptySet())
        val all = (0 until CatalogModeLogic.MIN_PER_KIND * 2).map { movie(it, added = ((it * 7919) % 5000).toLong()) }
        all.forEach { w.offer(it) }
        assertEquals(RecentSortLogic.newestN(all, 40) { it.added }, RecentSortLogic.newestN(w.items(), 40) { it.added })
    }

    @Test
    fun largeBudgetKeepsEverything() {
        val w = CatalogModeLogic.Window(budget = 1L shl 40, refs = emptySet())
        val all = (0 until 5_000).map { movie(it) } + (0 until 50).map { series(it) }
        all.forEach { w.offer(it) }
        assertEquals(all, w.items())
        assertEquals(0, w.dropped)
    }

    @Test
    fun storageCheckGrowsWithTheList() {
        assertTrue(CatalogModeLogic.enoughStorage(CatalogLogic.MIN_FREE_BYTES, 0))
        val big = 165L * 1024 * 1024   // about 500,000 titles of text
        val need = CatalogModeLogic.neededBytes(big)
        assertTrue(need > 300L * 1024 * 1024)
        assertFalse(CatalogModeLogic.enoughStorage(need - 1, big))
        assertTrue(CatalogModeLogic.enoughStorage(need, big))
    }

    @Test
    fun startRules() {
        val s = CatalogModeLogic::start
        // memory mode: the stored list as today
        assertEquals(CatalogModeLogic.Start.STORED, s(true, false, false, true, false))
        // database mode with a valid database: the stored window
        assertEquals(CatalogModeLogic.Start.STORED, s(true, true, true, true, false))
        // database missing: build it from the stored whole list, no download
        assertEquals(CatalogModeLogic.Start.BUILD_FROM_STORED, s(true, true, false, true, false))
        assertEquals(CatalogModeLogic.Start.BUILD_FROM_STORED, s(true, false, false, true, true))
        // forced without a stored whole list: today's list
        assertEquals(CatalogModeLogic.Start.STORED, s(true, false, false, false, true))
        // a window without its database and without the whole list: download
        assertEquals(CatalogModeLogic.Start.DOWNLOAD, s(true, true, false, false, false))
        assertEquals(CatalogModeLogic.Start.DOWNLOAD, s(false, false, false, false, false))
    }

    @Test
    fun cleanupOnlyWhenSwitchedOnAndVerified() {
        assertFalse(CatalogModeLogic.cleanup(enabled = false, dbValid = true, gzExists = true))
        assertFalse(CatalogModeLogic.cleanup(enabled = true, dbValid = false, gzExists = true))
        assertFalse(CatalogModeLogic.cleanup(enabled = true, dbValid = true, gzExists = false))
        assertTrue(CatalogModeLogic.cleanup(enabled = true, dbValid = true, gzExists = true))
    }
}
