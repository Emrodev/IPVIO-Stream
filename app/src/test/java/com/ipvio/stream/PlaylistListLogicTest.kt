package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaylistListLogicTest {
    @Test fun parse_readsAllEntries() {
        val r = PlaylistListLogic.parse("""[{"name":"A","url":"http://a"},{"name":"B","url":"http://b"}]""")
        assertEquals(listOf("A" to "http://a", "B" to "http://b"), r)
    }

    @Test fun parse_skipsDamagedEntryAndKeepsTheOthers() {
        val r = PlaylistListLogic.parse("""[{"name":"A"},5,{"name":"B","url":"http://b"},{"url":"http://c"}]""")
        assertEquals(listOf("B" to "http://b", "" to "http://c"), r)
    }

    @Test fun parse_notAnArrayIsNull() {
        assertNull(PlaylistListLogic.parse("{oops"))
        assertNull(PlaylistListLogic.parse(null))
    }

    @Test fun parse_emptyArrayIsEmpty() = assertTrue(PlaylistListLogic.parse("[]")!!.isEmpty())

    @Test fun missing_addsOnlyNewAddresses() {
        val r = PlaylistListLogic.missing(listOf("http://a"), listOf("A" to "http://a", "B" to "http://b", "B2" to "http://b"))
        assertEquals(listOf("B" to "http://b"), r)
    }

    @Test fun kept_roundTripAndDamagedValue() {
        assertEquals(listOf("t1", "t2"), PlaylistListLogic.decodeKept(PlaylistListLogic.encodeKept(listOf("t1", "t2"))))
        assertTrue(PlaylistListLogic.decodeKept("not json").isEmpty())
        assertTrue(PlaylistListLogic.decodeKept(null).isEmpty())
    }

    @Test fun keep_noDuplicateAndLimit() {
        assertEquals(listOf("a"), PlaylistListLogic.keep(listOf("a"), "a"))
        var k = emptyList<String>()
        for (i in 1..7) k = PlaylistListLogic.keep(k, "t$i")
        assertEquals(PlaylistListLogic.MAX_KEPT, k.size)
        assertEquals("t3", k.first())
        assertEquals("t7", k.last())
    }

    @Test fun retries_coverAboutAMinute() {
        val total = PlaylistListLogic.RETRY_DELAYS_MS.sum()
        assertTrue(total in 45_000L..90_000L)
    }
}
