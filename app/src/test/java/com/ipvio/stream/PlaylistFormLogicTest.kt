package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaylistFormLogicTest {
    // S16-13: "Add" with a saved address keeps what is stored there, unless the user changed it in the form
    @Test fun anUntouchedFormDoesNotWriteOverASavedPlaylist() {
        assertFalse(PlaylistFormLogic.writesBackups(isNew = false, typed = listOf(""), start = listOf("")))
        assertFalse(PlaylistFormLogic.writesBackups(isNew = false, typed = listOf("", ""), start = emptyList()))
        assertFalse(PlaylistFormLogic.writesIdentifier(isNew = false, chosen = false, start = false))
    }

    @Test fun aChangeInTheFormIsStoredForASavedPlaylist() {
        assertTrue(PlaylistFormLogic.writesBackups(false, listOf("http://b.example"), listOf("")))
        assertTrue(PlaylistFormLogic.writesBackups(false, listOf(""), listOf("http://b.example")))
        assertTrue(PlaylistFormLogic.writesIdentifier(false, true, false))
    }

    @Test fun aNewPlaylistIsAlwaysWritten() {
        assertTrue(PlaylistFormLogic.writesBackups(true, listOf(""), listOf("")))
        assertTrue(PlaylistFormLogic.writesIdentifier(true, false, false))
    }
}
