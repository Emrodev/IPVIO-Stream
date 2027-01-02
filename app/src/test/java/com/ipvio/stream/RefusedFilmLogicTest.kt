package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-789: a movie or episode the provider refuses for a moment. */
class RefusedFilmLogicTest {
    @Test fun aRefusedFilmIsTriedAgainAfterLongerPauses() {
        for (status in listOf(406, 458)) {
            val pauses = (1..3).map { LiveRecoverLogic.errorDelayMs(false, it, 2004, status, providerHost = true, limitTry = false) }
            assertEquals(listOf(5_000L, 10_000L, 15_000L), pauses)
        }
    }

    @Test fun liveTvAndOtherHostsKeepTheirPauses() {
        assertEquals(250L, LiveRecoverLogic.errorDelayMs(true, 1, 2004, 406, providerHost = true, limitTry = false))
        assertEquals(1_500L, LiveRecoverLogic.errorDelayMs(false, 1, 2004, 406, providerHost = false, limitTry = false))
        assertEquals(1_500L, LiveRecoverLogic.errorDelayMs(false, 1, 2004, 500, providerHost = true, limitTry = false))
    }

    @Test fun aTemporaryRefusalDoesNotCountAgainstTheTitle() {
        assertFalse(DeadLinkLogic.counts(406, decoderProblem = false, online = true))
        assertTrue(DeadLinkLogic.counts(404, decoderProblem = false, online = true))
    }
}
