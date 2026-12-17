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
        // T-320a: 256 is a bit now; the first number above every bit (2^22) is cut off
        assertEquals(256, BillboardPerfLogic.parse("256"))
        assertEquals(0, BillboardPerfLogic.parse("4194304"))
        assertEquals(1, BillboardPerfLogic.parse("4194305"))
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

    @Test fun t320aBitsFollowTheOldOnesAndKeepTheirValues() {
        assertEquals(listOf(256, 512, 1024, 2048, 4096, 8192, 16384, 32768, 65536, 131072, 262144, 524288, 1048576, 2097152), listOf(
            BillboardPerfLogic.NO_HERO_PIC, BillboardPerfLogic.NO_HERO_TEXT, BillboardPerfLogic.NO_CARD_ZOOM, BillboardPerfLogic.NO_LIST_LAYER,
            BillboardPerfLogic.NO_LIST_CLIP, BillboardPerfLogic.NO_BB_INFO, BillboardPerfLogic.NO_BB_BACKDROP, BillboardPerfLogic.HERO_LOW_RES,
            BillboardPerfLogic.HERO_CUT, BillboardPerfLogic.HERO_CALM_KEYS, BillboardPerfLogic.NO_WIDE_ZOOM, BillboardPerfLogic.NO_PARALLAX,
            BillboardPerfLogic.NO_HERO_LAYER, BillboardPerfLogic.SCROLL_CUT))
        assertEquals(listOf(1, 2, 4, 8, 16, 32, 64, 128), listOf(
            BillboardPerfLogic.NO_SETTLE, BillboardPerfLogic.NO_BAKE, BillboardPerfLogic.NO_CHEAP_FADE, BillboardPerfLogic.DRAW_HIDDEN,
            BillboardPerfLogic.OWN_LAYER, BillboardPerfLogic.NO_HERO_BAKE, BillboardPerfLogic.NO_HW_BITMAP, BillboardPerfLogic.NO_LEAN_CARDS))
    }

    @Test fun diagnosisAndCandidateBitsDoNotOverlapAndCoverEveryNewBit() {
        assertEquals(0, BillboardPerfLogic.DIAGNOSIS and BillboardPerfLogic.CANDIDATES)
        assertEquals(0x3FFF00, BillboardPerfLogic.DIAGNOSIS or BillboardPerfLogic.CANDIDATES)
        assertEquals(0x3FFFFF, BillboardPerfLogic.ALL_BITS)
    }

    @Test fun everyBitIsNamedAndTheAllBitsMaskHasNoUnnamedPart() {
        val text = BillboardPerfLogic.describe(BillboardPerfLogic.ALL_BITS)
        // 22 bits, 22 names: separated by ", "
        assertEquals(22, text.substringAfter("(").substringBeforeLast(")").split(", ").size)
        assertTrue(text.contains("Hero picture off"))
        assertTrue(text.contains("scroll cut"))
    }

    @Test fun sweepStartsAtZeroHasEveryNewBitAloneAndEndsWithAllCandidates() {
        val m = BillboardPerfLogic.sweepMasks()
        assertEquals(0, m.first())
        assertEquals(BillboardPerfLogic.CANDIDATES, m.last())
        assertEquals(16, m.size)
        assertEquals(m.size, m.toSet().size)
        for (bit in listOf(256, 512, 1024, 2048, 4096, 8192, 16384, 32768, 65536, 131072, 262144, 524288, 1048576, 2097152)) assertTrue(bit in m)
        assertTrue(m.all { it == BillboardPerfLogic.parse(it.toString()) })
    }

    @Test fun describeNamesTheNewBits() {
        assertEquals("Billboard mask: 256 (Hero picture off)", BillboardPerfLogic.describe(256))
        assertEquals("Billboard mask: 65536 (Hero cut)", BillboardPerfLogic.describe(65536))
        assertTrue(BillboardPerfLogic.describe(BillboardPerfLogic.CANDIDATES).contains("Hero half resolution"))
    }
}
