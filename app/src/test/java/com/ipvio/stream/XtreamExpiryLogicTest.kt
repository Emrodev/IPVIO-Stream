package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** #286: subscription end of an Xtream login (pure, org.json only). */
class XtreamExpiryLogicTest {
    private val L = XtreamExpiryLogic
    private val day = 86_400_000L

    @Test fun parse_readsTheEndDateAndTheStatus() {
        val e = L.parse("""{"user_info":{"auth":1,"status":"Active","exp_date":"1800000000"}}""")!!
        assertEquals(1_800_000_000L, e.untilSec)
        assertEquals("Active", e.status)
    }

    @Test fun parse_zeroEmptyOrNullEndDateMeansNoEnd() {
        assertNull(L.parse("""{"user_info":{"status":"Active","exp_date":null}}""")!!.untilSec)
        assertNull(L.parse("""{"user_info":{"status":"Active","exp_date":"0"}}""")!!.untilSec)
        assertNull(L.parse("""{"user_info":{"exp_date":""}}""")!!.untilSec)
    }

    @Test fun parse_withoutUserInfoOrBrokenGivesNull() {
        assertNull(L.parse("{}"))
        assertNull(L.parse("not json"))
    }

    @Test fun state_followsStatusAndDate() {
        val now = 1_700_000_000_000L
        assertEquals(L.State.ACTIVE, L.state(L.Expiry(1_700_000_000L + 10 * 86_400, "Active"), now))
        assertEquals(L.State.EXPIRED, L.state(L.Expiry(1_700_000_000L - 1, "Active"), now))
        assertEquals(L.State.EXPIRED, L.state(L.Expiry(1_800_000_000L, "Expired"), now))
        assertEquals(L.State.UNLIMITED, L.state(L.Expiry(null, "Active"), now))
        assertEquals(L.State.UNKNOWN, L.state(L.Expiry(null, null), now))
    }

    @Test fun daysLeft_roundsDownAndNeverGoesBelowZero() {
        val now = 1_700_000_000_000L
        assertEquals(9L, L.daysLeft(1_700_000_000L + 10 * 86_400 - 1, now))
        assertEquals(0L, L.daysLeft(1_700_000_000L - 5, now))
    }

    @Test fun cache_keepsAnAnswerForTenMinutes() {
        val e = L.Expiry(1L, "Active")
        L.Cache.put("k", e, 1_000L)
        assertEquals(e, L.Cache.get("k", 1_000L + 599_000L))
        assertNull(L.Cache.get("k", 1_000L + 601_000L))
    }
}
