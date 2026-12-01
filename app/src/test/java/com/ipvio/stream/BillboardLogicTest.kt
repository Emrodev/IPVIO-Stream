package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BillboardLogicTest {
    @Test fun titlesAreSmallerThanBefore() {
        assertEquals(64, BillboardLogic.titleSp(10))
        assertEquals(52, BillboardLogic.titleSp(30))
        assertEquals(42, BillboardLogic.titleSp(60))
        assertTrue(BillboardLogic.titleSp(1) < 84)
    }

    @Test fun longerTitlesNeverGetBigger() {
        var prev = Int.MAX_VALUE
        for (n in 0..80) { val s = BillboardLogic.titleSp(n); assertTrue(s <= prev); prev = s }
    }

    @Test fun lineHeightIsAboveTheSize() {
        for (n in listOf(5, 30, 60)) { val s = BillboardLogic.titleSp(n); assertTrue(BillboardLogic.titleLineSp(s) > s) }
    }

    @Test fun previewStaysInContinueWatchingMyListAndRecentlyWatched() {
        for (k in listOf("resume", "res1", "res2", "wl1", "wl2", "hr1", "hr2", "hist", "wl", "newm", "pop1")) assertTrue(k, BillboardLogic.showsFor(k))
    }

    @Test fun previewIsHiddenOnSlideshowTilesLiveAndHints() {
        for (k in listOf("hero", "top", "tiles", "chnow", "hero1", "top2", "hint1")) assertFalse(k, BillboardLogic.showsFor(k))
    }

    @Test fun descriptionGetsThreeLines() {
        assertEquals(3, BillboardLogic.DESC_LINES)
    }
}
