package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-285c: the home snapshot (file names, the stored entries, when it is shown and written). */
class HomeSnapshotLogicTest {
    private val id: (String) -> String = { it }

    @Test fun profileZeroKeepsThePlainName() {
        assertEquals("pl_123.home", HomeSnapshotLogic.fileName(123, 0))
        assertEquals("pl_-45.home", HomeSnapshotLogic.fileName(-45, 0))
    }

    @Test fun otherProfilesGetTheirSuffix() {
        assertEquals("pl_123_p2.home", HomeSnapshotLogic.fileName(123, 2))
    }

    @Test fun everySnapshotFileGoesWithADeletedPlaylist() {
        for (n in listOf("pl_123.home", "pl_123_p3.home", "pl_123.home.tmp", "pl_-829043848.home", "pl_7_p12.home.tmp"))
            assertTrue(n, HomeSnapshotLogic.isSnapshotFile(n))
    }

    @Test fun otherFilesAreNotSnapshots() {
        for (n in listOf("pl_123.bin", "pl_123.m3u.gz", "pl_123.info", "pl_.home", "pl_123.home.bak", "stalker_more_123.tsv", "x_pl_123.home"))
            assertFalse(n, HomeSnapshotLogic.isSnapshotFile(n))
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
        assertFalse("favorites", use(tab = 7))
        assertFalse("settings", use(tab = 5))
        assertFalse("list is there", use(listEmpty = false))
        assertFalse("start-up load returned", use(pending = false))
        assertFalse("no snapshot", use(snap = false))
        assertFalse("loading screen", use(heavy = true))
        assertFalse("language or content question", use(ask = true))
        assertFalse("load error", use(err = true))
    }

    @Test fun writtenOnlyWithoutFilters() {
        assertTrue(HomeSnapshotLogic.writeAllowed(sublist = false, areaFiltered = false))
        assertFalse(HomeSnapshotLogic.writeAllowed(sublist = true, areaFiltered = false))
        assertFalse(HomeSnapshotLogic.writeAllowed(sublist = false, areaFiltered = true))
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

    // T-287: clicks, "Show all" and categories over the snapshot

    @Test fun clickOpensAtOnceWhenTheFullListIsThere() {
        assertEquals(HomeSnapshotLogic.Route.NOW, HomeSnapshotLogic.route(partial = false, dbReady = true))
        assertEquals(HomeSnapshotLogic.Route.NOW, HomeSnapshotLogic.route(partial = false, dbReady = false))
    }

    @Test fun clickOverTheSnapshotReadsTheDatabaseWhenItIsThere() {
        assertEquals(HomeSnapshotLogic.Route.DATABASE, HomeSnapshotLogic.route(partial = true, dbReady = true))
    }

    @Test fun clickOverTheSnapshotIsHeldWithoutDatabase() {
        assertEquals(HomeSnapshotLogic.Route.HOLD, HomeSnapshotLogic.route(partial = true, dbReady = false))
    }

    @Test fun foundTitleOpensAndMissingTitleStaysHeld() {
        assertEquals(HomeSnapshotLogic.Outcome.OPEN, HomeSnapshotLogic.afterLookup(found = true))
        assertEquals(HomeSnapshotLogic.Outcome.HOLD, HomeSnapshotLogic.afterLookup(found = false))
    }

    @Test fun showAllOverTheSnapshotOnlyFromTheDatabase() {
        assertTrue(HomeSnapshotLogic.browseAllowed(partial = true, dbReady = true, pagedFromDb = true))
        assertFalse(HomeSnapshotLogic.browseAllowed(partial = true, dbReady = true, pagedFromDb = false))
        assertFalse(HomeSnapshotLogic.browseAllowed(partial = true, dbReady = false, pagedFromDb = true))
    }

    @Test fun showAllWithTheFullListIsNeverBlocked() {
        assertTrue(HomeSnapshotLogic.browseAllowed(partial = false, dbReady = false, pagedFromDb = false))
        assertTrue(HomeSnapshotLogic.browseAllowed(partial = false, dbReady = true, pagedFromDb = true))
    }

    @Test fun categoriesOverTheSnapshotNeedTheDatabase() {
        assertTrue(HomeSnapshotLogic.categoriesAllowed(partial = true, dbReady = true))
        assertFalse(HomeSnapshotLogic.categoriesAllowed(partial = true, dbReady = false))
        assertTrue(HomeSnapshotLogic.categoriesAllowed(partial = false, dbReady = false))
    }

    // T-289: Live TV over the snapshot

    @Test fun liveTabIsNotComputingOverTheSnapshotOnceItsChannelsAreRead() {
        assertTrue(HomeSnapshotLogic.computing(listEmpty = false, rowsEmpty = false, partial = true, tab = 3))
        assertFalse(HomeSnapshotLogic.computing(listEmpty = false, rowsEmpty = false, partial = true, tab = 3, liveEarly = true))
    }

    @Test fun otherTabsStayOnTheSkeletonEvenWithEarlyLiveChannels() {
        for (tab in listOf(1, 2, 4, 5)) assertTrue(HomeSnapshotLogic.computing(listEmpty = false, rowsEmpty = false, partial = true, tab = tab, liveEarly = true))
    }

    @Test fun earlyLiveChangesNothingOnceTheFullListIsThere() {
        assertFalse(HomeSnapshotLogic.computing(listEmpty = false, rowsEmpty = false, partial = false, tab = 3, liveEarly = true))
        assertTrue(HomeSnapshotLogic.computing(listEmpty = false, rowsEmpty = true, partial = false, tab = 3, liveEarly = true))
    }

    @Test fun earlyLiveIsReadOnlyOnTheLiveTabOverTheSnapshotWithADatabase() {
        assertTrue(HomeSnapshotLogic.liveEarlyWanted(partial = true, tab = 3, dbReady = true))
        assertFalse(HomeSnapshotLogic.liveEarlyWanted(partial = true, tab = 3, dbReady = false))
        assertFalse(HomeSnapshotLogic.liveEarlyWanted(partial = true, tab = 0, dbReady = true))
        assertFalse(HomeSnapshotLogic.liveEarlyWanted(partial = false, tab = 3, dbReady = true))
    }

    // T-749d: Live TV as the start page

    @Test fun liveTvWorksOverTheSnapshotDuringThePendingStart() {
        fun use(pending: Boolean = true, snap: Boolean = true, heavy: Boolean = false, reparse: Boolean = false, err: Boolean = false) =
            HomeSnapshotLogic.use(HomeSnapshotLogic.LIVE_TAB, listEmpty = true, startupPending = pending, hasSnap = snap, heavyLoading = heavy, asking = false, hasError = err, reparsing = reparse)
        assertTrue(use())
        assertFalse("start-up load returned", use(pending = false))
        assertFalse("no snapshot", use(snap = false))
        assertFalse("load error", use(err = true))
        assertFalse("loading screen", use(heavy = true))
        assertFalse("parsed again: no early channels, the loading screen stays", use(heavy = true, reparse = true))
    }

    @Test fun earlyChannelsStayWhileOnlyTheSnapshotIsThere() {
        assertTrue(HomeSnapshotLogic.keepEarlyLive(tab = 3, partial = true, same = false))
    }

    @Test fun earlyChannelsStayWhenTheFullListHoldsTheSameOnes() {
        assertTrue(HomeSnapshotLogic.keepEarlyLive(tab = 3, partial = false, same = true))
        assertFalse("other channels in the full list", HomeSnapshotLogic.keepEarlyLive(tab = 3, partial = false, same = false))
    }

    @Test fun earlyChannelsAreLetGoWithTheTab() {
        assertFalse(HomeSnapshotLogic.keepEarlyLive(tab = 0, partial = true, same = true))
        assertFalse(HomeSnapshotLogic.keepEarlyLive(tab = 1, partial = false, same = true))
    }

    // T-338: the snapshot is written on every tab once the full list is shown

    @Test fun snapshotIsWantedForTheFullList() {
        assertTrue(HomeSnapshotLogic.writeWanted(listEmpty = false, partial = false, sublist = false, areaFiltered = false))
    }

    @Test fun snapshotIsNotWantedWhileTheListIsEmptyOrOnlyTheSnapshot() {
        assertFalse(HomeSnapshotLogic.writeWanted(listEmpty = true, partial = false, sublist = false, areaFiltered = false))
        assertFalse(HomeSnapshotLogic.writeWanted(listEmpty = false, partial = true, sublist = false, areaFiltered = false))
    }

    @Test fun snapshotKeepsTheOldWriteConditions() {
        assertFalse(HomeSnapshotLogic.writeWanted(false, false, sublist = true, areaFiltered = false))
        assertFalse(HomeSnapshotLogic.writeWanted(false, false, sublist = false, areaFiltered = true))
    }

    @Test fun heroCandidatesAreTheHomePageSelection() {
        val trend = (1..12).map { "t$it" }
        val movies = (1..40).map { "m$it" }
        val series = (1..30).map { "s$it" }
        val c = HomeSnapshotLogic.heroCandidates(trend, movies, series, 5L, id)
        assertEquals(HeroPickLogic.trending(trend, 5L, id), c.take(8))
        assertEquals((movies.takeLast(25) + series.takeLast(15)).toSet(), c.drop(8).toSet())
        assertEquals(48, c.size)
    }

    @Test fun heroCandidatesListEveryTitleOnce() {
        val c = HomeSnapshotLogic.heroCandidates(listOf("a", "b"), listOf("b", "m1"), listOf("m1", "s1"), 5L, id)
        assertEquals(listOf("a", "b", "m1", "s1"), c.sorted())
        assertEquals(setOf("a", "b"), c.take(2).toSet())
    }

    @Test fun heroCandidatesOfEmptyListsAreEmpty() {
        assertTrue(HomeSnapshotLogic.heroCandidates(emptyList<String>(), emptyList(), emptyList(), 5L, id).isEmpty())
    }

    @Test fun snapshotShowsWhileTheStoredListIsParsedAgain() {
        // T-367: after a profile switch the stored copy fits another language choice and is parsed again on the device
        fun use(heavy: Boolean = true, reparse: Boolean = true, ask: Boolean = false, err: Boolean = false, pending: Boolean = true, tab: Int = 0) =
            HomeSnapshotLogic.use(tab, listEmpty = true, startupPending = pending, hasSnap = true, heavyLoading = heavy, asking = ask, hasError = err, reparsing = reparse)
        assertTrue("re-parse of the stored list", use())
        assertFalse("download (loading screen stays)", use(reparse = false))
        assertFalse("language or content question wins", use(ask = true))
        assertFalse("load error wins", use(err = true))
        assertFalse("start-up load returned", use(pending = false))
        assertFalse("other tab", use(tab = 7))
    }

    // T-749d: Movies and Series over the snapshot

    @Test fun moviesAndSeriesWorkOverTheSnapshotDuringThePendingStart() {
        for (tab in listOf(1, 2)) {
            fun use(pending: Boolean = true, heavy: Boolean = false, reparse: Boolean = false, filtered: Boolean = false) =
                HomeSnapshotLogic.use(tab, listEmpty = true, startupPending = pending, hasSnap = true, heavyLoading = heavy, asking = false, hasError = false, reparsing = reparse, areaFiltered = filtered)
            assertTrue(use())
            assertTrue("parsed again, as on Home", use(heavy = true, reparse = true))
            assertFalse("loading screen", use(heavy = true))
            assertFalse("start-up load returned", use(pending = false))
            assertFalse("a playlist is chosen for this page", use(filtered = true))
        }
    }

    @Test fun thePlaylistChoiceOfAPageDoesNotConcernHome() {
        assertTrue(HomeSnapshotLogic.use(0, listEmpty = true, startupPending = true, hasSnap = true, heavyLoading = false, asking = false, hasError = false, areaFiltered = true))
    }

    @Test fun moviesAndSeriesShowTheRowsTheSnapshotHolds() {
        for (tab in listOf(1, 2)) {
            assertFalse(HomeSnapshotLogic.computing(listEmpty = false, rowsEmpty = false, partial = true, tab = tab, areaRows = true))
            assertTrue("no title of this page in it", HomeSnapshotLogic.computing(listEmpty = false, rowsEmpty = false, partial = true, tab = tab, areaRows = false))
        }
    }

    @Test fun snapshotRowsDoNotOpenOtherPages() {
        for (tab in listOf(4, 5, 7)) assertTrue(HomeSnapshotLogic.computing(listEmpty = false, rowsEmpty = false, partial = true, tab = tab, areaRows = true))
    }

    // T-749c: several playlists shown at the same time

    private fun source(key: Int, vararg hidden: String) = HomeSnapshotLogic.Source(key, hidden.toSet())
    private fun header(vararg s: HomeSnapshotLogic.Source) = HomeSnapshotLogic.headerHidden(s.toList())

    @Test fun onePlaylistKeepsTheHeaderOfBefore() {
        assertEquals(setOf("fr", "~live"), header(source(1, "fr", "~live")))
        assertEquals(emptySet<String>(), header(source(1)))
        assertEquals(setOf("fr", "~live"), HomeSnapshotLogic.readFilter(listOf(source(1, "fr", "~live"))))
    }

    @Test fun severalPlaylistsAddOneMarkToTheActiveOnesCodes() {
        val h = header(source(1, "fr"), source(2, "fr", "~vod"))
        assertEquals(2, h.size)
        assertTrue("fr" in h)
        val mark = h.single { it.startsWith(HomeSnapshotLogic.COMBINATION) }
        assertFalse("a comma would break the stored field", ',' in mark)
    }

    @Test fun theMarkIsTheSameForTheSameCombination() {
        assertEquals(header(source(1, "fr", "de"), source(2)), header(source(1, "de", "fr"), source(2)))
    }

    @Test fun everyChangeOfTheCombinationChangesTheHeader() {
        val base = header(source(1, "fr"), source(2, "fr"))
        assertNotEquals("a playlist switched off", base, header(source(1, "fr")))
        assertNotEquals("another one", base, header(source(1, "fr"), source(3, "fr")))
        assertNotEquals("one more", base, header(source(1, "fr"), source(2, "fr"), source(3, "fr")))
        assertNotEquals("another active one", base, header(source(2, "fr"), source(1, "fr")))
        assertNotEquals("content of the further one", base, header(source(1, "fr"), source(2, "fr", "~vod")))
        assertNotEquals("content choice of the further one", base, header(source(1, "fr"), source(2, "fr", "~cut:4")))
        assertNotEquals("language of the further one", base, header(source(1, "fr"), source(2)))
    }

    @Test fun severalPlaylistsAreNotFilteredByTheActiveOnesChoice() {
        assertTrue(HomeSnapshotLogic.readFilter(listOf(source(1, "~vod"), source(2))).isEmpty())
    }

    @Test fun theSignatureFollowsTheHeader() {
        val ids = listOf("a", "b")
        assertEquals(HomeSnapshotLogic.sig(ids), HomeSnapshotLogic.sig(ids, emptySet()))
        assertNotEquals(HomeSnapshotLogic.sig(ids, header(source(1), source(2))), HomeSnapshotLogic.sig(ids, header(source(1), source(3))))
    }

    @Test fun homeWaitsOnlyWhenEveryFurtherPlaylistHasAStoredCopy() {
        assertTrue(HomeSnapshotLogic.holdWanted(listOf(true, true)))
        assertFalse(HomeSnapshotLogic.holdWanted(listOf(true, false)))
        assertFalse("one playlist", HomeSnapshotLogic.holdWanted(emptyList()))
        assertEquals(10_000L, HomeSnapshotLogic.HOLD_MS)
    }

    @Test fun theStoredFileKeepsTheTitlesOfEveryPlaylist() {
        // the active playlist shows live channels only, the further one movies: its movie must survive the read
        val sources = listOf(source(1, "~vod"), source(2, "~live"))
        val url = "http://example.invalid/list.m3u"
        val items = listOf(
            Item("l", Kind.LIVE, "Channel", null, "http://example.invalid/l", null, "News"),
            Item("m", Kind.MOVIE, "Movie", 2000, "http://example.invalid/m", null, "Action")
        )
        val out = java.io.ByteArrayOutputStream()
        PlaylistCacheIO.write(out, url, items, emptyList(), emptyMap(), hidden = HomeSnapshotLogic.headerHidden(sources))
        val r = PlaylistCacheIO.read(out.toByteArray().inputStream(), url, HomeSnapshotLogic.readFilter(sources))!!
        assertEquals(listOf("l", "m"), r.items.map { it.id })
        assertEquals(HomeSnapshotLogic.headerHidden(sources), r.hidden)
        assertNotEquals("not used with one playlist", setOf("~vod"), r.hidden)
    }

    // T-749a: the reason of a start

    private fun reason(shown: Boolean = false, read: HomeSnapshotLogic.StartReason? = HomeSnapshotLogic.StartReason.USED,
                       asked: Boolean = false, simple: Boolean = false, startTab: Int = 0) =
        HomeSnapshotLogic.startReason(shown, read, asked, simple, startTab)

    @Test fun shownRowsCountAsUsedWhateverElseHolds() {
        assertEquals(HomeSnapshotLogic.StartReason.USED, reason(shown = true))
        assertEquals(HomeSnapshotLogic.StartReason.USED, reason(shown = true, read = null, asked = true, startTab = 3))
    }

    @Test fun nothingReadWithTheProfileQuestionNamesTheQuestion() {
        assertEquals(HomeSnapshotLogic.StartReason.PROFILE_QUESTION, reason(read = null, asked = true))
        assertEquals(HomeSnapshotLogic.StartReason.NOT_READ, reason(read = null))
    }

    @Test fun aReadDespiteTheQuestionNamesWhatItFound() {
        assertEquals(HomeSnapshotLogic.StartReason.SUBLIST, reason(read = HomeSnapshotLogic.StartReason.SUBLIST, asked = true))
        assertEquals(HomeSnapshotLogic.StartReason.NOT_SHOWN, reason(asked = true))
    }

    @Test fun theReasonOfTheReadComesBeforeTheStartPage() {
        for (r in listOf(
            HomeSnapshotLogic.StartReason.SUBLIST,
            HomeSnapshotLogic.StartReason.OTHER_CHOICE, HomeSnapshotLogic.StartReason.NO_SNAPSHOT,
            HomeSnapshotLogic.StartReason.NOT_READABLE, HomeSnapshotLogic.StartReason.NO_STORED_LIST
        )) assertEquals(r, reason(read = r, startTab = 1))
    }

    @Test fun aReadSnapshotOnAnotherStartPageNamesThePage() {
        assertEquals(HomeSnapshotLogic.StartReason.OTHER_START_PAGE, reason(startTab = 4))
        for (tab in 1..3) assertEquals(HomeSnapshotLogic.StartReason.NOT_SHOWN, reason(startTab = tab))
        assertEquals(HomeSnapshotLogic.StartReason.NOT_SHOWN, reason())
    }

    @Test fun simpleModeHasItsOwnHomeScreen() {
        assertEquals(HomeSnapshotLogic.StartReason.SIMPLE_MODE, reason(simple = true, read = HomeSnapshotLogic.StartReason.NO_SNAPSHOT))
    }

    @Test fun startLinesNameTheReason() {
        assertEquals("Start: home snapshot used", HomeSnapshotLogic.startLine(HomeSnapshotLogic.StartReason.USED))
        assertEquals("Start: home snapshot not used: sublist", HomeSnapshotLogic.startLine(HomeSnapshotLogic.StartReason.SUBLIST))
    }
}
