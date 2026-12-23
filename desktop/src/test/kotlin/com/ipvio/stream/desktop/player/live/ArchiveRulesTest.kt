package com.ipvio.stream.desktop.player.live

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ArchiveRulesTest {
    @Test
    fun onlyAnArchiveShowNearItsStartIsReadUpToThePosition() {
        assertEquals(mapOf("force-seekable" to "yes"), ArchiveRules.options(archive = true, startMs = 0))
        assertEquals(mapOf("force-seekable" to "yes"), ArchiveRules.options(archive = true, startMs = ArchiveRules.READ_UP_TO_MS))
        assertEquals(emptyMap<String, String>(), ArchiveRules.options(archive = true, startMs = ArchiveRules.READ_UP_TO_MS + 1))
        assertEquals(emptyMap<String, String>(), ArchiveRules.options(archive = false, startMs = 0))
    }

    @Test
    fun onlyAnArchiveShowHasItsOwnMessage() {
        assertNull(ArchiveRules.errorText(archive = false))
        assertEquals("Diese Sendung ist im Archiv des Anbieters nicht abrufbar.  Zurück = Live-Sender.", ArchiveRules.errorText(archive = true))
    }
}
