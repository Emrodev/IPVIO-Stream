package com.ipvio.stream

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class ChannelScheduleLogicTest {
    private val uhd = stream("uhd")
    private val fhd = stream("fhd")
    private val raw = stream("raw")
    private val current = EpgEntry("Current programme", "Description from EPG", 90L, 110L)
    private val past = EpgEntry("Earlier programme", "", 70L, 80L)

    @Test fun fallsBackToLocalGuideWithoutFetchingAltStreams() = runBlocking {
        val fetched = mutableListOf<String>()
        val result = channelSchedule(uhd, listOf(uhd, fhd, raw), 100L,
            local = { if (it == raw) listOf(past, current) else emptyList() },
            load = { fetched += it.id; listOf(past) },
        )

        assertEquals(listOf("uhd"), fetched)
        assertEquals(listOf(past, current), result)
    }

    @Test fun keepsOwnScheduleAndOnlyFetchesAnAlternateWhenNeeded() = runBlocking {
        val fetched = mutableListOf<String>()
        suspend fun scheduleOf(channel: Item) = channelSchedule(channel, listOf(uhd, fhd, raw), 100L,
            local = { emptyList() },
            load = { fetched += it.id; if (it == fhd) listOf(current) else emptyList() },
        )

        assertEquals(listOf(current), scheduleOf(fhd))
        assertEquals(listOf("fhd"), fetched)
        fetched.clear()
        assertEquals(listOf(current), scheduleOf(uhd))
        assertEquals(listOf("uhd", "fhd"), fetched)
    }

    private fun stream(id: String): Item =
        Item(id, Kind.LIVE, "Zoom TV ${id.uppercase()}", null, "https://example.org/live/$id", null, "TV")
}
