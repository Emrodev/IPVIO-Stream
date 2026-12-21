package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-364: with "Always show playback options" on, a title with choices opens with its trailer held, so the choices are seen. */
class TrailerHoldTest {
    private fun src(name: String) = java.io.File("src/main/java/com/ipvio/stream/$name").takeIf { it.exists() }?.readText()

    @Test
    fun theTrailerIsHeldWhenTheOptionsAreAlwaysShownAndTheTitleHasChoices() {
        assertTrue(DetailOptionsLogic.holdTrailer(alwaysShow = true, hasChoices = true, byUser = false))
    }

    @Test
    fun theTrailerPlaysWhenTheSettingIsOff() {
        assertFalse(DetailOptionsLogic.holdTrailer(alwaysShow = false, hasChoices = true, byUser = false))
    }

    @Test
    fun aTitleWithOneSourceKeepsItsTrailer() {
        assertFalse(DetailOptionsLogic.holdTrailer(alwaysShow = true, hasChoices = false, byUser = false))
    }

    @Test
    fun theTrailerIsLeftAloneOnceTheUserStartedOrStoppedIt() {
        assertFalse(DetailOptionsLogic.holdTrailer(alwaysShow = true, hasChoices = true, byUser = true))
    }

    @Test
    fun theTitlePageHoldsTheTrailerWhenChoicesAreKnown() {
        val detail = src("DetailScreen.kt") ?: return
        assertTrue(detail.contains("if (DetailOptionsLogic.holdTrailer(AppSettings.playOptsOpen, hasChoices, trailerByUser)) trailerPaused = true"))
        // The same condition as the "Playback options" button, so a title without choices keeps its trailer
        assertTrue(detail.contains("val hasChoices = (item.kind == Kind.MOVIE && movieAlts.size > 1) || multi || seriesLangs.isNotEmpty()"))
        assertTrue(detail.contains("(item.kind == Kind.MOVIE && movieAlts.size > 1 || multi || seriesLangs.isNotEmpty())"))
    }

    @Test
    fun everyWayTheUserStartsOrStopsTheTrailerCounts() {
        val detail = src("DetailScreen.kt") ?: return
        // "Stop trailer" / "Resume trailer" in both button rows, and Back while the trailer plays
        assertEquals(2, Regex(Regex.escape("{ trailerByUser = true; trailerPaused = !trailerPaused }")).findAll(detail).count())
        assertTrue(detail.contains("{ trailerByUser = true; trailerPaused = true }"))
        assertFalse(detail.contains("{ trailerPaused = !trailerPaused }"))
    }
}
