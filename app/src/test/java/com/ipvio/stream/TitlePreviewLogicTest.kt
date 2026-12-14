package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** T-260: first episode for "Play" from the preview popup, and the trailer delay (pure, no Android). */
class TitlePreviewLogicTest {

    @Test
    fun noEpisodes_givesNull() {
        assertNull(TitlePreviewLogic.firstEpisode(emptyList()))
    }

    @Test
    fun lowestRegularSeasonAndEpisode_isFirst() {
        val keys = listOf(2 to 1, 1 to 3, 1 to 2, 2 to 5)
        assertEquals(1 to 2, TitlePreviewLogic.firstEpisode(keys))
    }

    @Test
    fun specialsAfterRegularSeasons() {
        val keys = listOf(0 to 1, 1 to 4, 2 to 1)
        assertEquals(1 to 4, TitlePreviewLogic.firstEpisode(keys))
    }

    @Test
    fun onlySpecials_usesThemAsFallback() {
        assertEquals(0 to 1, TitlePreviewLogic.firstEpisode(listOf(0 to 2, 0 to 1)))
    }

    @Test
    fun trailerDelayIsTwoSeconds() {
        assertEquals(2_000L, TitlePreviewLogic.TRAILER_DELAY_MS)
    }
}
