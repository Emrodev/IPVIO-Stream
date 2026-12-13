package com.ipvio.stream

import org.junit.Assert.*
import org.junit.Test

class PhoneEditLogicTest {
    private val row = PhoneEditLogic.Row(2, "<b>Playlist</b>", 0, PhoneEditLogic.KIND_XTREAM)
    private val form = mapOf("code" to "123456", "i" to "2", "name" to "Renamed", "mode" to "1")

    @Test fun acceptsNameAndContentModeOnlyForExistingPlaylists() {
        assertEquals(PhoneEditLogic.Save(2, "Renamed", 1), PhoneEditLogic.parseSave(form, listOf(row)))
        assertNull(PhoneEditLogic.parseSave(form, emptyList()))
        assertNull(PhoneEditLogic.parseSave(form + ("mode" to "3"), listOf(row)))
        assertNull(PhoneEditLogic.parseSave(form + ("name" to " "), listOf(row)))
    }

    @Test fun rejectsLegacyConnectionFieldsAndOmitsThemFromTheForm() {
        val html = PhoneEditLogic.editPage(listOf(row), "123456", PhoneEditLogic.MODE_LABELS)
        for (field in listOf("url", "portal", "mac", "sn", "id1", "id2", "model", "b", "clearBackups")) {
            assertFalse(html.contains("name=\"$field\""))
            assertNull(PhoneEditLogic.parseSave(form + (field to "synthetic"), listOf(row)))
        }
        assertTrue(html.contains("&lt;b&gt;Playlist&lt;/b&gt;"))
        assertTrue(html.contains("name=\"code\" value=\"123456\""))
    }
}
