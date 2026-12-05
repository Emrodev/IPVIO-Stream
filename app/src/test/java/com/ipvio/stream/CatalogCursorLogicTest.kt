package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogCursorLogicTest {
    @Test fun largeWindowFromAndroid9() {
        assertEquals(CatalogCursorLogic.WINDOW_BYTES, CatalogCursorLogic.windowBytes(28))
        assertEquals(CatalogCursorLogic.WINDOW_BYTES, CatalogCursorLogic.windowBytes(37))
    }

    @Test fun defaultWindowBeforeAndroid9() {
        assertEquals(0L, CatalogCursorLogic.windowBytes(24))
        assertEquals(0L, CatalogCursorLogic.windowBytes(27))
    }

    @Test fun windowHoldsTheSortPassesOfALargeList() {
        // about 70 to 100 bytes of window per row in the sort passes; 500,000 titles must need at most one refill
        assertTrue(CatalogCursorLogic.WINDOW_BYTES * 2 >= 500_000L * 100)
    }
}
