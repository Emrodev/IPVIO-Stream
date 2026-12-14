package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-277: the home snapshot (file names, the stored entries, when it is shown and written). */
class HomeSnapshotLogicTest {
    private val id: (String) -> String = { it }

    @Test fun profileZeroKeepsThePlainName() {
        assertEquals("pl_123.home", HomeSnapshotLogic.fileName(123, 0))
        assertEquals("pl_-45.home", HomeSnapshotLogic.fileName(-45, 0))
    }

    @Test fun otherProfilesGetTheirSuffix() {
        assertEquals("pl_123_p2.home", HomeSnapshotLogic.fileName(123, 2))
    }

    @Test fun filesOfThePlaylistAreFoundInEveryProfile() {
        assertTrue(HomeSnapshotLogic.isFileOf("pl_123.home", 123))
        assertTrue(HomeSnapshotLogic.isFileOf("pl_123_p3.home", 123))
        assertTrue(HomeSnapshotLogic.isFileOf("pl_123.home.tmp", 123))
        assertTrue(HomeSnapshotLogic.isFileOf("pl_-829043848.home", -829043848))
    }

    @Test fun filesOfOtherPlaylistsAndOtherFilesAreNotMatched() {
        assertFalse(HomeSnapshotLogic.isFileOf("pl_1234.home", 123))
        assertFalse(HomeSnapshotLogic.isFileOf("pl_12.home", 123))
        assertFalse(HomeSnapshotLogic.isFileOf("pl_123.bin", 123))
        assertFalse(HomeSnapshotLogic.isFileOf("pl_-123.home", 123))
    }

    @Test fun filesOfADeletedProfileAreFoundInEveryPlaylist() {
        assertTrue(HomeSnapshotLogic.isProfileFile("pl_123_p1.home", 1))
        assertTrue(HomeSnapshotLogic.isProfileFile("pl_-829043848_p1.home", 1))
        assertTrue(HomeSnapshotLogic.isProfileFile("pl_123_p1.home.tmp", 1))
    }

    @Test fun profileFilesOfOtherProfilesAndTheMainProfileAreKept() {
        assertFalse(HomeSnapshotLogic.isProfileFile("pl_123_p12.home", 1))
        assertFalse(HomeSnapshotLogic.isProfileFile("pl_123_p2.home", 1))
        assertFalse(HomeSnapshotLogic.isProfileFile("pl_123.home", 1))
        assertFalse(HomeSnapshotLogic.isProfileFile("pl_123_p1.bin", 1))
        assertFalse(HomeSnapshotLogic.isProfileFile("pl_123.home", 0))
    }

    @Test fun subsetKeepsTheOrderOfTheList() {
        val all = listOf("a", "b", "c", "d", "e")
        assertEquals(listOf("b", "d", "e"), HomeSnapshotLogic.subset(all, listOf("e", "b", "d"), id))
    }

    @Test fun entriesMissingFromTheListComeFirst() {
        val all = listOf("a", "b", "c")
        assertEquals(listOf("x", "y", "a", "c"), HomeSnapshotLogic.subset(all, listOf("c", "x", "a", "y"), id))
    }

    @Test fun subsetTakesEveryEntryOnce() {
        val all = listOf("a", "b", "a")
        assertEquals(listOf("a", "b"), HomeSnapshotLogic.subset(all, listOf("a", "b", "a", "b"), id))
    }

    @Test fun subsetIsCapped() {
        val all = (1..10).map { "i$it" }
        val out = HomeSnapshotLogic.subset(all, all.reversed(), id, max = 3)
        assertEquals(listOf("i8", "i9", "i10"), out)
    }

    @Test fun signatureFollowsIdsAndOrder() {
        assertEquals(HomeSnapshotLogic.sig(listOf("a", "b")), HomeSnapshotLogic.sig(listOf("a", "b")))
        assertNotEquals(HomeSnapshotLogic.sig(listOf("a", "b")), HomeSnapshotLogic.sig(listOf("b", "a")))
        assertNotEquals(HomeSnapshotLogic.sig(listOf("a")), HomeSnapshotLogic.sig(listOf("a", "b")))
    }

    @Test fun snapshotShowsOnTheHomeTabDuringThePendingStart() {
        assertTrue(HomeSnapshotLogic.use(0, listEmpty = true, startupPending = true, hasSnap = true, heavyLoading = false, asking = false, hasError = false))
    }

    @Test fun snapshotNeverShowsOutsideItsCase() {
        fun use(tab: Int = 0, listEmpty: Boolean = true, pending: Boolean = true, snap: Boolean = true, heavy: Boolean = false, ask: Boolean = false, err: Boolean = false) =
            HomeSnapshotLogic.use(tab, listEmpty, pending, snap, heavy, ask, err)
        assertFalse("other tab", use(tab = 1))
        assertFalse("Live TV", use(tab = 3))
        assertFalse("list is there", use(listEmpty = false))
        assertFalse("start-up load returned", use(pending = false))
        assertFalse("no snapshot", use(snap = false))
        assertFalse("loading screen", use(heavy = true))
        assertFalse("language or content question", use(ask = true))
        assertFalse("load error", use(err = true))
    }

    @Test fun writtenOnlyForOnePlaylistWithoutFilters() {
        assertTrue(HomeSnapshotLogic.writeAllowed(1, sublist = false, areaFiltered = false))
        assertFalse(HomeSnapshotLogic.writeAllowed(2, sublist = false, areaFiltered = false))
        assertFalse(HomeSnapshotLogic.writeAllowed(1, sublist = true, areaFiltered = false))
        assertFalse(HomeSnapshotLogic.writeAllowed(1, sublist = false, areaFiltered = true))
    }

    @Test fun snapshotRowsAreNotComputingOnTheHomeTab() {
        assertFalse(HomeSnapshotLogic.computing(listEmpty = false, rowsEmpty = false, partial = true, tab = 0))
    }

    @Test fun snapshotRowsShowTheSkeletonOnOtherTabs() {
        assertTrue(HomeSnapshotLogic.computing(listEmpty = true, rowsEmpty = false, partial = true, tab = 1))
        assertTrue(HomeSnapshotLogic.computing(listEmpty = false, rowsEmpty = false, partial = true, tab = 2))
    }

    @Test fun fullRowsKeepTheT260Rule() {
        assertTrue(HomeSnapshotLogic.computing(listEmpty = false, rowsEmpty = true, partial = false, tab = 0))
        assertFalse(HomeSnapshotLogic.computing(listEmpty = false, rowsEmpty = false, partial = false, tab = 1))
        assertFalse(HomeSnapshotLogic.computing(listEmpty = true, rowsEmpty = true, partial = false, tab = 0))
    }

    @Test
    fun cachedRowsWaitForTheCoverIndexOnlyBriefly() {
        // the rows must never wait long for the stored covers (a weak device reads them in seconds)
        org.junit.Assert.assertTrue(HomeSnapshotLogic.INDEX_WAIT_MS in 1..500)
    }

    @Test fun snapshotShowsWhileTheStoredListIsParsedAgain() {
        // T-282: after a profile switch the stored copy fits another language choice and is parsed again on the device
        fun use(heavy: Boolean = true, reparse: Boolean = true, ask: Boolean = false, err: Boolean = false, pending: Boolean = true, tab: Int = 0) =
            HomeSnapshotLogic.use(tab, listEmpty = true, startupPending = pending, hasSnap = true, heavyLoading = heavy, asking = ask, hasError = err, reparsing = reparse)
        assertTrue("re-parse of the stored list", use())
        assertFalse("download (loading screen stays)", use(reparse = false))
        assertFalse("language or content question wins", use(ask = true))
        assertFalse("load error wins", use(err = true))
        assertFalse("start-up load returned", use(pending = false))
        assertFalse("other tab", use(tab = 1))
    }
}
