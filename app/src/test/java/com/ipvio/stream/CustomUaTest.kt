package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Test

/** T-628 (#507): an own identifier per playlist. */
class CustomUaTest {
    private val own = PlayerUaLogic.Source("http://list.example/a.m3u", native = false, custom = "qqlive")
    private val plain = PlayerUaLogic.Source("http://other.example/b.m3u", native = false)

    @Test fun theOwnIdentifierWinsOverBothStandardOnes() {
        assertEquals("qqlive", PlaylistUaLogic.pick(true, "1.6", "qqlive"))
        assertEquals("IPVIOStream/1.6", PlaylistUaLogic.pick(true, "1.6"))
        assertEquals(PlaylistUaLogic.VLC, PlaylistUaLogic.pick(false, "1.6", ""))
    }

    @Test fun onlyWhatAHeaderCanCarryIsKept() {
        assertEquals("qqlive", PlaylistUaLogic.clean("  qqlive\n "))
        assertEquals("ab", PlaylistUaLogic.clean("a\r\nöb"))
        assertEquals(PlaylistUaLogic.MAX, PlaylistUaLogic.clean("x".repeat(500)).length)
    }

    @Test fun streamsOfThePlaylistAndOfItsCdnGetIt() {
        assertEquals("qqlive", PlayerUaLogic.forStream("http://list.example/1.ts", listOf(own, plain), "1.6"))
        assertEquals("qqlive", PlayerUaLogic.forStream("http://cdn.example/seg.ts", listOf(own, plain), "1.6"))
        assertEquals(PlaylistUaLogic.VLC, PlayerUaLogic.forStream("http://other.example/1.ts", listOf(own, plain), "1.6"))
        val second = PlayerUaLogic.Source("http://third.example/c.m3u", native = false, custom = "abc")
        assertEquals(PlaylistUaLogic.VLC, PlayerUaLogic.forStream("http://cdn.example/seg.ts", listOf(own, second), "1.6"))
    }

    @Test fun backupServersAndProviderRequestsCarryIt() {
        val all = PlayerUaLogic.withBackups(listOf(own), listOf(listOf("http://list.example", "http://backup.example")))
        assertEquals("qqlive", all.last().custom)
        assertEquals("qqlive", ProviderUaLogic.uaFor("http://list.example/xmltv.php", all, "1.6"))
    }
}
