package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** #112 / T-158: an unreadable saved playlist list is kept and comes back once (pure, no Android). */
class PlaylistKeepLogicTest {

    @Test
    fun oldSingleTokenValue_readsAsListOfOne() {
        assertEquals(listOf("v1:aa:bb"), PlaylistKeepLogic.decode("v1:aa:bb"))
    }

    @Test
    fun missingOrBlankValue_readsAsEmpty() {
        assertEquals(emptyList<String>(), PlaylistKeepLogic.decode(null))
        assertEquals(emptyList<String>(), PlaylistKeepLogic.decode(" \n "))
    }

    @Test
    fun encodeAndDecode_roundTrip() {
        val tokens = listOf("v1:a:b", "v1:c:d")
        assertEquals(tokens, PlaylistKeepLogic.decode(PlaylistKeepLogic.encode(tokens)))
    }

    @Test
    fun emptyList_encodesToNull() {
        assertNull(PlaylistKeepLogic.encode(emptyList()))
    }

    @Test
    fun add_keepsEveryDifferentToken() {
        val kept = PlaylistKeepLogic.add(listOf("v1:a:b"), "v1:c:d")
        assertEquals(listOf("v1:a:b", "v1:c:d"), kept)
    }

    @Test
    fun add_ignoresDuplicateToken() {
        assertEquals(listOf("v1:a:b"), PlaylistKeepLogic.add(listOf("v1:a:b"), "v1:a:b"))
    }

    @Test
    fun add_dropsOldestBeyondLimit() {
        val kept = PlaylistKeepLogic.add(listOf("t1", "t2", "t3"), "t4", max = 3)
        assertEquals(listOf("t2", "t3", "t4"), kept)
    }

    @Test
    fun add_rejectsTokenWithLineBreak() {
        assertEquals(listOf("t1"), PlaylistKeepLogic.add(listOf("t1"), "bad\ntoken"))
    }

    @Test
    fun startToken_isKeptEvenWhenReadableAgain() {
        // The case that lost lists before: the key failed at start, works again at the next save
        assertTrue(PlaylistKeepLogic.mustKeep("v1:old", "v1:old", prevReadableNow = true))
    }

    @Test
    fun unreadableToken_isKept() {
        assertTrue(PlaylistKeepLogic.mustKeep("v1:x", null, prevReadableNow = false))
    }

    @Test
    fun readableTokenOfThisSession_isNotKept() {
        assertFalse(PlaylistKeepLogic.mustKeep("v1:new", "v1:old", prevReadableNow = true))
    }

    @Test
    fun noSavedList_isNotKept() {
        assertFalse(PlaylistKeepLogic.mustKeep(null, "v1:old", prevReadableNow = false))
    }

    @Test
    fun missing_addsOnlyUnknownAddresses() {
        val current = listOf("A" to "http://a/1", "B" to "http://b/1")
        val recovered = listOf("A old" to "http://a/1", "C" to "http://c/1", "C again" to "http://c/1")
        assertEquals(listOf("C" to "http://c/1"), PlaylistKeepLogic.missing(current, recovered) { it.second })
    }

    @Test
    fun missing_withEmptyCurrent_returnsAllInOrder() {
        val recovered = listOf("A" to "u1", "B" to "u2")
        assertEquals(recovered, PlaylistKeepLogic.missing(emptyList(), recovered) { it.second })
    }

    @Test
    fun recoveredLine_hasNumbersOnly() {
        assertEquals(
            "Saved playlist list readable again: 1 kept list(s) read, 2 playlist(s) added, 0 still kept",
            PlaylistKeepLogic.recoveredLine(1, 2, 0)
        )
    }
}
