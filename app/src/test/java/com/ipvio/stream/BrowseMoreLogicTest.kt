package com.ipvio.stream

import com.ipvio.stream.BrowseMoreLogic.MAX_STEPS
import com.ipvio.stream.BrowseMoreLogic.Rest
import com.ipvio.stream.BrowseMoreLogic.Step
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-741: a filter in a portal category keeps loading pages until it has hits. */
class BrowseMoreLogicTest {
    /** Loads portions of 56 titles like the browse screen does, the cursor stays on the first card; returns loaded, hits, portions, last step. */
    private fun run(total: Int, start: Int, failAfter: Int = Int.MAX_VALUE, isHit: (Int) -> Boolean): List<Any> {
        var loaded = start
        var steps = 0
        while (true) {
            val hits = (0 until loaded).count(isHit)
            val rest = if (loaded >= total) Rest.NONE else if (steps >= failAfter) Rest.WAIT else Rest.OPEN
            val needed = BrowseMoreLogic.needed(loaded, hits, BrowseDbLogic.nearEnd(0, hits, StalkerMore.AHEAD))
            val step = BrowseMoreLogic.step(settled = true, loading = false, needed = needed, rest = rest, steps = steps)
            if (step != Step.LOAD) return listOf(loaded, hits, steps, step)
            steps++
            loaded = minOf(total, loaded + 56)
        }
    }

    @Test fun aFilterWithoutHitsInTheLoadedTitlesFindsTheOnesBehindThem() {
        // 600 titles, the last 150 match, 126 are loaded: before T-741 nothing more was asked
        val (loaded, hits, _, step) = run(600, 126) { it >= 450 }
        assertEquals(Step.STOP, step)
        assertTrue("hits: $hits", hits as Int > StalkerMore.AHEAD)
        assertTrue("not the whole category: $loaded", (loaded as Int) < 600)
    }

    @Test fun portionsWithoutANewHitDoNotEndTheSearch() {
        // One hit among the loaded titles: the number of hits stays 1 over several portions
        assertEquals(listOf(600, 2, 9, Step.STOP), run(600, 126) { it == 3 || it == 599 })
    }

    @Test fun aSearchWithoutHitsPausesInsteadOfReadingAHugeCategory() {
        assertEquals(listOf(126 + MAX_STEPS * 56, 0, MAX_STEPS, Step.PAUSE), run(15_844, 126) { false })
    }

    @Test fun aPortalThatDoesNotAnswerPausesTheSearch() {
        assertEquals(listOf(126 + 2 * 56, 0, 2, Step.PAUSE), run(600, 126, failAfter = 2) { false })
    }

    @Test fun aListWithEnoughTitlesAheadLoadsNothing() {
        assertEquals(listOf(126, 126, 0, Step.STOP), run(600, 126) { true })
    }

    @Test fun nothingIsAskedWhileAPortionOrTheNewListIsOnItsWay() {
        assertEquals(Step.KEEP, BrowseMoreLogic.step(settled = false, loading = false, needed = true, rest = Rest.OPEN, steps = 0))
        assertEquals(Step.KEEP, BrowseMoreLogic.step(settled = true, loading = true, needed = true, rest = Rest.OPEN, steps = 0))
    }

    @Test fun aListWithoutAnyTitleIsNotAPortalCategory() = assertFalse(BrowseMoreLogic.needed(0, 0, false))
}
