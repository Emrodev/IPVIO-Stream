package com.ipvio.stream

import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import java.util.Base64

class PortableLogicTest {
    @Test fun noUrlsInWatchHistoryOrOldSyncLogs() {
        val raw = """{"i":"abc","u":"https://example.test/movie/test-login/test-password/1.mkv","p":35000}"""
        val clean = PortableLogic.portable("ipvio_watch_p2", "e", "[$raw]")
        assertFalse(clean.contains("test-password"))
        assertTrue(clean.contains("35000"))
        val log = LiveSyncLogic.Log(mapOf("abc" to LiveSyncLogic.Rec(10, raw)), mapOf("gone" to 15L))
        val out = PortableLogic.sanitizeLog(log)
        assertFalse(LiveSyncLogic.toJson(out).toString().contains("test-login"))
        assertEquals(10L, out.items.getValue("abc").ts)
        assertEquals(log.gone, out.gone)
    }

    @Test fun encryptedBackupNeedsRightKeyAndPurpose() {
        val text = PortableLogic.seal("backup-v1", "fixture", "sample pass", Base64.getEncoder()::encodeToString)
        assertFalse(text.contains("fixture"))
        val o = JSONObject(text)
        assertEquals("fixture", PortableLogic.open("backup-v1", o, "sample pass", Base64.getDecoder()::decode))
        assertNull(PortableLogic.open("backup-v1", o, "wrong pass", Base64.getDecoder()::decode))
        o.put("ipvioEncrypted", "vpn-v1")
        assertNull(PortableLogic.open("vpn-v1", o, "sample pass", Base64.getDecoder()::decode))
    }

    @Test fun byteLimitIsEnforcedBeforeReadingEntireDocument() {
        val input = "ééabcdef".byteInputStream()
        assertThrows(IllegalArgumentException::class.java) { PortableLogic.read(input, 3) }
        assertEquals(6, input.available())
        assertEquals("éé", PortableLogic.read("éé".byteInputStream(), 4))
    }

    @Test fun useDriveAcknowledgementInsteadOfBytesSent() {
        assertEquals(30L, DriveLogic.acknowledged("bytes=0-29", 100, 50))
        assertEquals(0L, DriveLogic.acknowledged(null, 100, 100))
        assertEquals(100L, DriveLogic.acknowledged("bytes=0-99", 100, 100))
        assertThrows(IllegalArgumentException::class.java) { DriveLogic.acknowledged("bytes=1-50", 100, 60) }
        assertThrows(IllegalArgumentException::class.java) { DriveLogic.acknowledged("bytes=0-89", 100, 60) }
    }
}
