package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-215: colour of accent marks on the page background (ThemeMath.markRgb). */
class AccentMarkTest {
    private val navy = 0x0B0F19
    private val graphite = 0x121316
    private val deepBlue = 0x070B14

    @Test fun ipvioGreenOnNavy_keepsColourOne() {
        assertEquals(0x4ADE80, ThemeMath.markRgb(0x4ADE80, 0x86EFAC, navy))
    }

    @Test fun slateOnGraphite_usesColourTwo() {
        // "Slate": colour 1 #475569 is 2.45:1 on Graphite, colour 2 #E2E8F0 is far above 3:1
        assertEquals(0xE2E8F0, ThemeMath.markRgb(0x475569, 0xE2E8F0, graphite))
    }

    @Test fun purpleOnDeepBlue_usesColourTwo() {
        assertEquals(0xE879F9, ThemeMath.markRgb(0x7E22CE, 0xE879F9, deepBlue))
    }

    @Test fun colourOneAtTheLimit_isKept() {
        // a grey that just reaches 3:1 on black stays colour 1
        var g = 0x40
        while (ThemeMath.contrast(g * 0x010101, 0x000000) < ThemeMath.MARK_MIN) g++
        val grey = g * 0x010101
        assertEquals(grey, ThemeMath.markRgb(grey, 0xFFFFFF, 0x000000))
    }

    @Test fun bothColoursTooDark_takesTheOneThatStandsOutMore() {
        assertEquals(0x303030, ThemeMath.markRgb(0x202020, 0x303030, 0x000000))
        assertEquals(0x303030, ThemeMath.markRgb(0x303030, 0x202020, 0x000000))
    }

    @Test fun mark_neverStandsOutLessThanColourOne() {
        val samples = listOf(0x000000, 0x202020, 0x475569, 0x7E22CE, 0x0E7490, 0x4ADE80, 0xFFFFFF, 0xC72F8F)
        val bgs = listOf(0x000000, navy, graphite, deepBlue, 0x2E3440, 0x282A36)
        for (f in samples) for (h in samples) for (bg in bgs) {
            val m = ThemeMath.markRgb(f, h, bg)
            assertTrue("$f $h $bg", ThemeMath.contrast(m, bg) >= ThemeMath.contrast(f, bg))
        }
    }
}
