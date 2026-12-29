package com.ipvio.stream

import com.ipvio.stream.SeriesLayoutLogic.Press
import com.ipvio.stream.SeriesLayoutLogic.Step
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-717 (B-1128): the three layouts of the series page on TV. */
class SeriesLayoutLogicTest {
    private val L = SeriesLayoutLogic

    @Test fun withoutAChoiceNothingChanges() {
        assertEquals(L.COLUMNS, L.sanitize(0))
        for (bad in listOf(-1, 3, 99)) assertEquals(L.COLUMNS, L.sanitize(bad))
        assertFalse(L.ownPage(L.COLUMNS, series = true, touch = false))
    }

    @Test fun onlyASeriesPageOnTvChanges() {
        for (l in listOf(L.CLASSIC, L.CARDS)) {
            assertEquals(l, L.of(l, series = true, touch = false, embedded = false))
            assertEquals(L.COLUMNS, L.of(l, series = false, touch = false, embedded = false))
            assertEquals(L.COLUMNS, L.of(l, series = true, touch = true, embedded = false))
            assertEquals(L.COLUMNS, L.of(l, series = true, touch = false, embedded = true))
            assertTrue(L.ownPage(l, series = true, touch = false))
            assertFalse(L.ownPage(l, series = false, touch = false))
            assertFalse(L.ownPage(l, series = true, touch = true))
        }
    }

    private fun step(k: Press, card: Int = 1, section: Int = 0, sections: Int = 1, season: Int = 0, seasons: Int = 3) =
        L.step(k, card, 10, section, sections, season, seasons)

    @Test fun upAndDownChangeTheSeason() {
        assertEquals(Step.NEXT, step(Press.DOWN)); assertEquals(Step.PREVIOUS, step(Press.UP, season = 1))
        // out of the seasons: buttons above, cast below
        assertEquals(Step.MOVE, step(Press.UP)); assertEquals(Step.MOVE, step(Press.DOWN, season = 2))
    }

    @Test fun aLongSeasonGoesThroughItsSectionsFirst() {
        assertEquals(Step.NEXT, step(Press.DOWN, sections = 2, seasons = 1))
        assertEquals(Step.PREVIOUS, step(Press.UP, section = 1, sections = 2, seasons = 1))
        assertEquals(Step.MOVE, step(Press.DOWN, section = 1, sections = 2, seasons = 1))
    }

    @Test fun leftOnTheFirstCardLeadsToTheButtonsAndTheLastCardIsTheEnd() {
        assertEquals(Step.BUTTONS, step(Press.BACKWARD, card = 0, season = 2)); assertEquals(Step.MOVE, step(Press.BACKWARD, card = 3))
        assertEquals(Step.MOVE, step(Press.FORWARD, card = 8)); assertEquals(Step.STAY, step(Press.FORWARD, card = 9))
    }

    @Test fun everyTextHasAllLanguages() {
        val rows = DictT717.lineSequence().filter { it.isNotBlank() }.map { it.split("¦") }.toList()
        rows.forEach { r ->
            assertEquals("row: " + r[0], I18nCore.CODES.size, r.size)
            assertTrue("empty text in row: " + r[0], r.all { it.isNotBlank() })
        }
    }
}
