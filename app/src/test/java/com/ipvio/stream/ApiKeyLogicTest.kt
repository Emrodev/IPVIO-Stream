package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Test

/** T-492: the delete button only belongs to a key the user stored. */
class ApiKeyLogicTest {
    @Test fun onlyStoredKeysCanBeDeleted() {
        assertEquals(setOf(ApiKeyLogic.OMDB), ApiKeyLogic.withKey(mapOf(ApiKeyLogic.TMDB to "", ApiKeyLogic.OMDB to "abc123")))
        assertEquals(emptySet<String>(), ApiKeyLogic.withKey(mapOf(ApiKeyLogic.TMDB to "  ")))
    }

    @Test fun everyServiceHasItsName() {
        assertEquals(listOf("TMDB", "OMDb", "OpenSubtitles", "SubDL", "MDBList"), ApiKeyLogic.SERVICES.map { ApiKeyLogic.name(it) })
    }
}
