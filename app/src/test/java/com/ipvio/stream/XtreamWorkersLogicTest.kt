package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class XtreamWorkersLogicTest {
    @Test fun maxConnectionsFromTextAndNumber() {
        assertEquals(2, XtreamWorkersLogic.parseMaxConnections("2"))
        assertEquals(2, XtreamWorkersLogic.parseMaxConnections(" 2 "))
        assertEquals(2, XtreamWorkersLogic.parseMaxConnections(2))
        assertEquals(2, XtreamWorkersLogic.parseMaxConnections(2.0))
        assertEquals(5, XtreamWorkersLogic.parseMaxConnections("5"))
    }

    @Test fun maxConnectionsUnknownIsZero() {
        assertEquals(0, XtreamWorkersLogic.parseMaxConnections(null))
        assertEquals(0, XtreamWorkersLogic.parseMaxConnections(""))
        assertEquals(0, XtreamWorkersLogic.parseMaxConnections("null"))
        assertEquals(0, XtreamWorkersLogic.parseMaxConnections("abc"))
        assertEquals(0, XtreamWorkersLogic.parseMaxConnections("0"))
        assertEquals(0, XtreamWorkersLogic.parseMaxConnections(-3))
        assertEquals(0, XtreamWorkersLogic.parseMaxConnections(Double.NaN))
    }

    @Test fun workersFollowTheLimitClampedToOneToThree() {
        assertEquals(1, XtreamWorkersLogic.workers(1))
        assertEquals(2, XtreamWorkersLogic.workers(2))
        assertEquals(3, XtreamWorkersLogic.workers(3))
        assertEquals(3, XtreamWorkersLogic.workers(10))
        assertEquals(3, XtreamWorkersLogic.workers(10_000))
    }

    @Test fun unknownLimitUsesThreeWorkers() {
        assertEquals(3, XtreamWorkersLogic.workers(0))
        assertEquals(3, XtreamWorkersLogic.workers(XtreamWorkersLogic.parseMaxConnections(null)))
    }

    @Test fun failedCategoryIsAskedAgainAtMostTwice() {
        assertTrue(XtreamWorkersLogic.retry(1, 0))
        assertTrue(XtreamWorkersLogic.retry(2, 0))
        assertFalse(XtreamWorkersLogic.retry(3, 0))
        assertFalse(XtreamWorkersLogic.retry(0, 0))
    }

    @Test fun noRetryAfterEntriesArrived() {
        assertFalse(XtreamWorkersLogic.retry(1, 1))
    }

    @Test fun backoffGrows() {
        assertTrue(XtreamWorkersLogic.backoffMs(2) > XtreamWorkersLogic.backoffMs(1))
    }

    @Test fun roundNeverExceedsWorkersOrCategoriesLeft() {
        assertEquals(1, XtreamWorkersLogic.round(1, 10))
        assertEquals(3, XtreamWorkersLogic.round(3, 10))
        assertEquals(2, XtreamWorkersLogic.round(3, 2))
        assertEquals(0, XtreamWorkersLogic.round(3, 0))
        assertEquals(1, XtreamWorkersLogic.round(0, 5))
    }

    @Test fun noteHasNumbersOnly() {
        assertEquals("Xtream: 1 parallel requests, max_connections 1, 0 refused or repeated", XtreamWorkersLogic.note(1, 1, 0))
        assertTrue(XtreamWorkersLogic.note(3, 0, 2).contains("max_connections unknown"))
    }
}
