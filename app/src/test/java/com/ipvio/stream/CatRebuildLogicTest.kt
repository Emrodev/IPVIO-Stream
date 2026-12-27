package com.ipvio.stream

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CatRebuildLogicTest {
    private val one = listOf("Main")
    private val two = listOf("Main", "Second")

    @Test fun unchangedPlaylistsKeepThePage() {
        assertFalse(CatRebuildLogic.stale(CatStamp(3, two), 3, two))
    }

    @Test fun playlistShownAfterThePageWasBuiltBuildsItAgain() {
        assertTrue(CatRebuildLogic.stale(CatStamp(3, one), 3, two))
    }

    @Test fun changedPlaylistChoiceBuildsItAgain() {
        assertTrue(CatRebuildLogic.stale(CatStamp(3, two), 4, two))
    }

    @Test fun emptiedListDoesNotEmptyThePage() {
        assertFalse(CatRebuildLogic.stale(CatStamp(3, two), 3, emptyList()))
    }

    @Test fun requestWithoutStampIsNeverRebuilt() {
        assertFalse(CatRebuildLogic.stale(null, 1, two))
    }
}
