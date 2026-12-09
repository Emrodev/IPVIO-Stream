package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class StartChannelLogicTest {
    private fun live(id: String, title: String) = Item(id, Kind.LIVE, title, null, "http://x/$id", null, "News")
    private fun movie(id: String) = Item(id, Kind.MOVIE, "Film $id", 2020, "http://x/$id", null, "Films")

    private val channels = listOf(live("1", "One"), live("2", "Two"), live("3", "Three"))

    @Test
    fun pickReturnsNullWhenNothingIsSaved() {
        assertNull(StartChannelLogic.pick("", channels))
    }

    @Test
    fun pickReturnsTheSavedChannel() {
        assertSame(channels[1], StartChannelLogic.pick("2", channels))
    }

    @Test
    fun pickFallsBackWhenTheChannelIsGone() {
        assertNull(StartChannelLogic.pick("9", channels))
    }

    @Test
    fun pickIgnoresAMovieWithTheSameId() {
        assertNull(StartChannelLogic.pick("5", listOf(movie("5"))))
    }

    @Test
    fun optionIndexIsZeroForNoneAndForAnUnknownChannel() {
        assertEquals(0, StartChannelLogic.optionIndex("", channels))
        assertEquals(0, StartChannelLogic.optionIndex("9", channels))
    }

    @Test
    fun optionIndexCountsFromOneInListOrder() {
        assertEquals(1, StartChannelLogic.optionIndex("1", channels))
        assertEquals(3, StartChannelLogic.optionIndex("3", channels))
    }
}
