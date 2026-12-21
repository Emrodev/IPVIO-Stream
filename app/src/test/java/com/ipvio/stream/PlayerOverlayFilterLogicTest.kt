package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class PlayerOverlayFilterLogicTest {
    private val all = listOf("a" to 0, "b" to 1, "c" to 0, "d" to 1)

    @Test fun emptySelectionKeepsEveryPlaylist() {
        assertSame(all, PlayerOverlayFilterLogic.filter(all, emptySet()) { it.second })
    }

    @Test fun onePlaylistShowsOnlyItsChannels() {
        assertEquals(listOf("a", "c"), PlayerOverlayFilterLogic.filter(all, setOf(0)) { it.second }.map { it.first })
    }

    @Test fun noPlaylistSelectedShowsNothing() {
        assertEquals(emptyList<Pair<String, Int>>(), PlayerOverlayFilterLogic.filter(all, setOf(-1)) { it.second })
    }
}
