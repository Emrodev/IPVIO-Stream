package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackgroundRefreshTest {
    private var stops = 0
    private val refresh = BackgroundRefresh { stops++ }

    @Test
    fun aRefreshThatStillDownloadsIsStopped() {
        assertTrue(refresh.askToStop())
        assertEquals(1, stops)
    }

    @Test
    fun aStoppedRefreshReplacesNothing() {
        refresh.askToStop()
        assertFalse(refresh.startStoring())
    }

    @Test
    fun aRefreshThatStoresIsNotStopped() {
        assertTrue(refresh.startStoring())
        assertFalse(refresh.askToStop())
        assertEquals(0, stops)
    }

    @Test
    fun storingGoesOnOverSeveralFiles() {
        assertTrue(refresh.startStoring())
        assertFalse(refresh.askToStop())
        assertTrue(refresh.startStoring())
    }

    @Test
    fun aSecondAskDoesNotStopAgain() {
        refresh.askToStop()
        assertTrue(refresh.askToStop())
        assertEquals(1, stops)
    }

    @Test
    fun noRefreshStartsWhileTheScreenTakesTheLock() {
        val until = 1_000L + BackgroundRefresh.HOLD_OFF_MS
        assertFalse(BackgroundRefresh.mayStart(1_000L, until))
        assertTrue(BackgroundRefresh.mayStart(until, until))
        assertTrue(BackgroundRefresh.mayStart(1_000L, 0L))
    }
}
