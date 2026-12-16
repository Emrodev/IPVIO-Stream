package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BillboardPerfLogicTest {
    @Test fun missingEmptyOrBrokenTextGivesZero() {
        assertEquals(0, BillboardPerfLogic.parse(null))
        assertEquals(0, BillboardPerfLogic.parse(""))
        assertEquals(0, BillboardPerfLogic.parse("  "))
        assertEquals(0, BillboardPerfLogic.parse("abc"))
        assertEquals(0, BillboardPerfLogic.parse("-3"))
    }

    @Test fun decimalNumbersAreRead() {
        assertEquals(1, BillboardPerfLogic.parse("1"))
        assertEquals(5, BillboardPerfLogic.parse(" 5 "))
        assertEquals(15, BillboardPerfLogic.parse("15"))
    }

    @Test fun unknownBitsAreCutOff() {
        assertEquals(31, BillboardPerfLogic.parse("31"))
        assertEquals(255, BillboardPerfLogic.parse("255"))
        assertEquals(0, BillboardPerfLogic.parse("256"))
        assertEquals(1, BillboardPerfLogic.parse("257"))
    }

    @Test fun bitsAreTestedOneByOne() {
        val m = BillboardPerfLogic.NO_SETTLE or BillboardPerfLogic.NO_CHEAP_FADE
        assertTrue(BillboardPerfLogic.has(m, BillboardPerfLogic.NO_SETTLE))
        assertFalse(BillboardPerfLogic.has(m, BillboardPerfLogic.NO_BAKE))
        assertTrue(BillboardPerfLogic.has(m, BillboardPerfLogic.NO_CHEAP_FADE))
        assertFalse(BillboardPerfLogic.has(m, BillboardPerfLogic.DRAW_HIDDEN))
        assertFalse(BillboardPerfLogic.has(0, BillboardPerfLogic.OWN_LAYER))
    }

    @Test fun bitValuesAreTheOnesOfTheMeasurementPlan() {
        assertEquals(listOf(1, 2, 4, 8, 16), listOf(
            BillboardPerfLogic.NO_SETTLE, BillboardPerfLogic.NO_BAKE, BillboardPerfLogic.NO_CHEAP_FADE,
            BillboardPerfLogic.DRAW_HIDDEN, BillboardPerfLogic.OWN_LAYER))
    }

    @Test fun newHomeFrameBitsFollowTheOldOnes() {
        assertEquals(listOf(32, 64, 128), listOf(
            BillboardPerfLogic.NO_HERO_BAKE, BillboardPerfLogic.NO_HW_BITMAP, BillboardPerfLogic.NO_LEAN_CARDS))
        assertTrue(BillboardPerfLogic.describe(32 or 64 or 128).contains("Hero baking off, hardware bitmaps off, card underlay kept"))
    }

    @Test fun onlyDebugAndBenchBuildsAllowTheMask() {
        assertTrue(BillboardPerfLogic.allowed(true, "debug"))
        assertTrue(BillboardPerfLogic.allowed(false, "bench"))
        assertFalse(BillboardPerfLogic.allowed(false, "release"))
        assertFalse(BillboardPerfLogic.allowed(false, ""))
    }

    @Test fun describeNamesTheSwitchedBits() {
        assertEquals("Billboard mask: 0 (all new on)", BillboardPerfLogic.describe(0))
        assertEquals("Billboard mask: 5 (focus rest off, cheap fade off)", BillboardPerfLogic.describe(5))
        assertTrue(BillboardPerfLogic.describe(8).contains("covered backgrounds drawn"))
    }
}
