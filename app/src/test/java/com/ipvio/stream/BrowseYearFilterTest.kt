package com.ipvio.stream

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BrowseYearFilterTest {
    @Test fun yearRangeIncludesBothBoundariesAndSkipsUnknownYears() {
        assertTrue(yearMatches("Alle", 2012, 2012..2023))
        assertTrue(yearMatches("Alle", 2023, 2012..2023))
        assertFalse(yearMatches("Alle", 2011, 2012..2023))
        assertFalse(yearMatches("Alle", 2024, 2012..2023))
        assertFalse(yearMatches("Alle", 0, 2012..2023))
    }
}
