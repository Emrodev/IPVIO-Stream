package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** T-156 (#112, option B): only host names are kept next to the encrypted playlist list (pure, no Android). */
class SavedListHintLogicTest {

    @Test
    fun encodeDecode_roundTripKeepsOrder() {
        val stored = SavedListHintLogic.encode(listOf("tv.example.com", "other.example.org"))
        assertEquals(listOf("tv.example.com", "other.example.org"), SavedListHintLogic.decode(stored))
    }

    @Test
    fun blanksAndDuplicatesAreDropped() {
        assertEquals(listOf("a.com", "b.com"), SavedListHintLogic.decode(SavedListHintLogic.encode(listOf("a.com", " ", "a.com", "b.com", ""))))
    }

    @Test
    fun atMostTenHostsAndLongNamesAreCut() {
        val many = (1..15).map { "h$it.com" }
        assertEquals(SavedListHintLogic.MAX_HOSTS, SavedListHintLogic.decode(SavedListHintLogic.encode(many)).size)
        assertEquals(100, SavedListHintLogic.decode("x".repeat(500)).single().length)
    }

    @Test
    fun nullOrEmptyStoredTextGivesNoHosts() {
        assertEquals(emptyList<String>(), SavedListHintLogic.decode(null))
        assertEquals(emptyList<String>(), SavedListHintLogic.decode(""))
    }

    @Test
    fun lineJoinsHostsAndIsNullWithoutHosts() {
        assertEquals("a.com, b.com", SavedListHintLogic.line(listOf("a.com", "b.com")))
        assertNull(SavedListHintLogic.line(emptyList()))
    }
}
