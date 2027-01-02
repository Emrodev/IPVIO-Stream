package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StartupLogicTest {
    @Test fun delaysStayShort() {
        assertTrue(StartupLogic.CATCHUP_DELAY_MS in 1_000L..10_000L)
    }

    @Test fun startJobsKeepTheirOrder() {
        val o = StartupLogic.ORDER
        assertTrue(o.zipWithNext().all { (a, b) -> a < b })
    }

    @Test fun updateCheckNoLongerRunsWithTheSearchIndex() {
        assertTrue(StartupLogic.UPDATE_CHECK_DELAY_MS > StartupLogic.SEARCH_INDEX_DELAY_MS)
        assertTrue(StartupLogic.UPDATE_CHECK_DELAY_MS > DevicePerfLogic.GENRE_DELAY_MS)
    }

    @Test fun failedStartRefreshDoesNotCountAsDone() {
        assertFalse(StartupLogic.shouldMarkRefreshed(loadReturned = true, skipped = false, refreshError = "network"))
    }
    @Test fun successfulStartRefreshCountsAsDone() {
        assertTrue(StartupLogic.shouldMarkRefreshed(loadReturned = true, skipped = false, refreshError = null))
    }
    @Test fun skippedOrFailedLoadIsNeverMarked() {
        assertFalse(StartupLogic.shouldMarkRefreshed(loadReturned = true, skipped = true, refreshError = null))
        assertFalse(StartupLogic.shouldMarkRefreshed(loadReturned = false, skipped = false, refreshError = null))
    }

    // T-285a: a saved playlist shows the skeleton from the first frame, never "No channels yet"
    @Test fun savedPlaylistIsPendingFromTheFirstFrame() {
        assertTrue(StartupLogic.startupPending(hasSaved = true, resumeAdd = false))
    }
    @Test fun noPlaylistOrResumedAddIsNeverPending() {
        assertFalse(StartupLogic.startupPending(hasSaved = false, resumeAdd = false))
        assertFalse(StartupLogic.startupPending(hasSaved = true, resumeAdd = true))
    }
    @Test fun pendingStartWithEmptyListShowsSkeleton() {
        assertTrue(StartupLogic.showSkeleton(loading = false, startupPending = true, hasError = false, empty = true, computing = false))
    }
    @Test fun pendingStartWithListOnScreenShowsTheList() {
        assertFalse(StartupLogic.showSkeleton(loading = false, startupPending = true, hasError = false, empty = false, computing = false))
    }
    @Test fun pendingStartNeverHidesAnError() {
        assertFalse(StartupLogic.showSkeleton(loading = false, startupPending = true, hasError = true, empty = true, computing = false))
    }
    @Test fun afterTheStartEmptyListShowsTheEmptyState() {
        assertFalse(StartupLogic.showSkeleton(loading = false, startupPending = false, hasError = false, empty = true, computing = false))
    }
    @Test fun withoutPendingStartTheOldRuleHoldsForEveryCase() {
        for (loading in listOf(false, true)) for (error in listOf(false, true)) for (empty in listOf(false, true)) for (computing in listOf(false, true)) {
            assertEquals((loading && empty) || computing, StartupLogic.showSkeleton(loading, startupPending = false, hasError = error, empty = empty, computing = computing))
        }
    }
    @Test fun pendingStartWhileRowsAreComputedShowsSkeleton() {
        assertTrue(StartupLogic.showSkeleton(loading = false, startupPending = true, hasError = false, empty = false, computing = true))
    }
    @Test fun runningLoadWithAnErrorStillShowsSkeletonAsBefore() {
        assertTrue(StartupLogic.showSkeleton(loading = true, startupPending = true, hasError = true, empty = true, computing = false))
    }
    @Test fun runningLoadAndComputingKeepTheirOldRule() {
        assertTrue(StartupLogic.showSkeleton(loading = true, startupPending = false, hasError = false, empty = true, computing = false))
        assertTrue(StartupLogic.showSkeleton(loading = true, startupPending = false, hasError = true, empty = true, computing = false))
        assertFalse(StartupLogic.showSkeleton(loading = true, startupPending = false, hasError = false, empty = false, computing = false))
        assertTrue(StartupLogic.showSkeleton(loading = false, startupPending = false, hasError = false, empty = false, computing = true))
    }

    // T-285b: rows built from the empty list before the start-up load count as still computing
    @Test fun rowsBuiltFromTheEmptyListCountAsComputing() {
        assertTrue(StartupLogic.homeComputing(listEmpty = false, rowsEmpty = true))
    }
    @Test fun realRowsAreNotComputing() {
        assertFalse(StartupLogic.homeComputing(listEmpty = false, rowsEmpty = false))
    }
    @Test fun anEmptyListIsNotComputing() {
        assertFalse(StartupLogic.homeComputing(listEmpty = true, rowsEmpty = true))
    }
    @Test fun rowsBuiltFromTheEmptyListShowTheSkeletonAfterTheStart() {
        val computing = StartupLogic.homeComputing(listEmpty = false, rowsEmpty = true)
        assertTrue(StartupLogic.showSkeleton(loading = false, startupPending = false, hasError = false, empty = false, computing = computing))
    }

    @Test fun weakDeviceIndexWaitsForTheListRead() {
        assertTrue(StartupLogic.indexKeepsWaiting(weak = true, listRead = false, waitedMs = 0))
        assertFalse(StartupLogic.indexKeepsWaiting(weak = true, listRead = true, waitedMs = 0))
    }
    @Test fun indexNeverWaitsLongerThanTheCap() {
        assertTrue(StartupLogic.indexKeepsWaiting(true, false, StartupLogic.WEAK_INDEX_MAX_WAIT_MS - 1))
        assertFalse(StartupLogic.indexKeepsWaiting(true, false, StartupLogic.WEAK_INDEX_MAX_WAIT_MS))
    }
    @Test fun otherDevicesStartTheIndexAtOnce() {
        assertFalse(StartupLogic.indexKeepsWaiting(weak = false, listRead = false, waitedMs = 0))
    }

    // ---- T-548 (#367): the stored whole list after a failed download, the start after a late keystore ----

    private fun afterFailure(message: String, adding: Boolean = false, shown: Boolean = false, read: Boolean = false) =
        StartupLogic.readStoredAfterFailure(adding, shown, read, message)

    @Test fun withoutNetworkTheStoredListIsRead() {
        for (e in listOf(java.net.UnknownHostException("x"), java.net.ConnectException(), java.net.SocketTimeoutException(), java.io.IOException("reset")))
            assertTrue(e.toString(), afterFailure(PlaylistLogic.friendlyError(e)))
    }
    @Test fun aServerInTroubleDoesNotEmptyTheApp() {
        for (code in listOf(404, 429, 500, 502, 520)) assertTrue("$code", afterFailure(PlaylistLogic.httpError(code)))
        assertTrue(afterFailure("Das Portal antwortet nicht richtig (no connection). Adresse und MAC-Adresse prüfen."))
        assertTrue(afterFailure("Das Portal antwortet nicht richtig (HTTP 502). Adresse und MAC-Adresse prüfen."))
        assertTrue(afterFailure(PlaylistStore.MSG_INCOMPLETE))
    }
    @Test fun aRefusedLoginIsStillShown() {
        for (code in listOf(401, 403)) assertFalse("$code", afterFailure(PlaylistLogic.httpError(code)))
        assertFalse(afterFailure("Zugang abgelehnt. Benutzername, Passwort oder Abo prüfen."))
        assertFalse(afterFailure("Das Portal hat die Anmeldung abgelehnt. Adresse und MAC-Adresse prüfen."))
        assertFalse(afterFailure("Das Portal antwortet nicht richtig (HTTP 403). Adresse und MAC-Adresse prüfen."))
        assertFalse(afterFailure("Das Portal antwortet nicht richtig (Authorization failed). Adresse und MAC-Adresse prüfen."))
        assertFalse(afterFailure("Das Portal hat keine Sender geliefert. MAC-Adresse und Abo beim Anbieter prüfen."))
    }
    @Test fun aCancelOrAFullMemoryIsStillShown() {
        assertFalse(afterFailure(PlaylistStore.MSG_CANCEL))
        assertFalse(afterFailure(PlaylistStore.MSG_TOO_BIG))
        assertFalse(afterFailure(PlaylistLogic.TOO_BIG_HINT))
    }
    @Test fun theStoredListIsReadOnlyOnceAndOnlyForAnEmptyScreen() {
        val net = PlaylistLogic.friendlyError(java.net.ConnectException())
        assertFalse("it was read before the download", afterFailure(net, read = true))
        assertFalse("a list is on screen", afterFailure(net, shown = true))
        assertFalse("the form shows the error", afterFailure(net, adding = true))
    }

    @Test fun recoveredPlaylistsContinueTheStart() {
        assertTrue(StartupLogic.startAfterRecovery(adding = true, used = false, loading = false, listShown = false))
        assertTrue(StartupLogic.startAfterRecovery(adding = false, used = true, loading = false, listShown = false))
    }
    @Test fun recoveredPlaylistsDoNotDisturbTheViewer() {
        assertFalse("somebody is adding a playlist", StartupLogic.startAfterRecovery(adding = true, used = true, loading = false, listShown = false))
        assertFalse("a playlist sent from the phone loads", StartupLogic.startAfterRecovery(adding = true, used = false, loading = true, listShown = false))
        assertFalse("a list is shown", StartupLogic.startAfterRecovery(adding = false, used = false, loading = false, listShown = true))
    }

    // T-750b: read ahead while "Who's watching?" is on screen

    @Test fun startWithoutTheQuestionReadsAheadAsBefore() {
        assertTrue(StartupLogic.readAhead(question = false, listInMemory = false, loading = false))
        assertTrue(StartupLogic.readAhead(question = false, listInMemory = true, loading = true))
    }

    @Test fun theQuestionReadsAheadOnlyWithoutAListInMemory() {
        assertTrue(StartupLogic.readAhead(question = true, listInMemory = false, loading = false))
        assertFalse(StartupLogic.readAhead(question = true, listInMemory = true, loading = false))
        assertFalse(StartupLogic.readAhead(question = true, listInMemory = false, loading = true))
    }

    @Test fun storedCombineSeasonsCounts() {
        assertTrue(StartupLogic.mergeSeasons(stored = true, savedPlaylist = true))
        assertFalse(StartupLogic.mergeSeasons(stored = false, savedPlaylist = false))
    }

    @Test fun combineSeasonsWithoutAStoredValueIsOnForNewInstallsOnly() {
        assertTrue(StartupLogic.mergeSeasons(stored = null, savedPlaylist = false))
        assertFalse(StartupLogic.mergeSeasons(stored = null, savedPlaylist = true))
    }

    @Test fun memoryWarningWhileTheQuestionIsOpenDropsTheReadAhead() {
        val g = ReadAheadGate()
        g.begin(question = true)
        assertFalse(g.dropped)
        assertTrue(g.memoryWarning())
        assertTrue(g.dropped)
    }

    @Test fun memoryWarningAfterTheAnswerKeepsTheReadAhead() {
        val g = ReadAheadGate()
        g.begin(question = true)
        g.answered()
        assertFalse(g.memoryWarning())
        assertFalse(g.dropped)
    }

    @Test fun memoryWarningAtAStartWithoutTheQuestionKeepsTheReadAhead() {
        val g = ReadAheadGate()
        g.begin(question = false)
        assertFalse(g.memoryWarning())
        assertFalse(g.dropped)
    }

    @Test fun theNextReadAheadStartsAfresh() {
        val g = ReadAheadGate()
        g.begin(question = true)
        g.memoryWarning()
        g.answered()
        assertTrue(g.dropped)   // a read still running stays unwanted
        g.begin(question = false)
        assertFalse(g.dropped)
    }
}
