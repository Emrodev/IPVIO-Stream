package com.ipvio.stream.desktop.download

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DownloadRulesTest {
    @Test fun `names Windows refuses are changed`() {
        assertEquals("a b c", FileNames.safe("a<>:\"/\\|?*b\tc"))
        assertEquals("_CON", FileNames.safe("CON"))
        assertEquals("_lpt1.txt", FileNames.safe("lpt1.txt"))
        assertEquals("Console", FileNames.safe("Console"))
        assertEquals("dots", FileNames.safe(" ..dots.. "))
        assertEquals("download", FileNames.safe("???"))
        assertEquals(80, FileNames.safe("x".repeat(300)).length)
        assertNotEquals(FileNames.of("Same", "vod:1"), FileNames.of("Same", "vod:2"))
    }

    @Test fun `the extension comes from the address`() {
        assertEquals("mkv", FileNames.extension("http://h/movie/u/p/1.mkv?x=1.exe"))
        assertEquals("mp4", FileNames.extension("http://h/movie/1"))
        assertEquals("mp4", FileNames.extension("http://h/a.exe"))
    }

    private fun plan(text: String) = HlsCopy.plan(text) { "http://h/x/$it" }

    @Test fun `segments, key and init get local names`() {
        val p = plan(
            "#EXTM3U\n#EXT-X-MAP:URI=\"init.mp4\"\n#EXT-X-KEY:METHOD=AES-128,URI=\"k?id=1\"\n#EXTINF:2,\nA.m4s?t=1\n#EXTINF:2,\nb\n#EXT-X-ENDLIST\n"
        )!!
        assertEquals(listOf("init1.mp4", "key1.ts", "seg00001.m4s", "seg00002.m4s"), p.parts.map { it.file })
        assertEquals("http://h/x/k?id=1", p.parts[1].url)
        assertTrue(p.playlist, p.playlist.contains("URI=\"key1.ts\"") && !p.playlist.contains("http"))
    }

    @Test fun `live and protected streams are not stored`() {
        assertNull(plan("#EXTM3U\n#EXTINF:2,\na.ts\n"))
        assertNull(plan("#EXTM3U\n#EXT-X-KEY:METHOD=SAMPLE-AES,URI=\"k\"\n#EXTINF:2,\na.ts\n#EXT-X-ENDLIST\n"))
        assertNull(plan("#EXTM3U\n#EXT-X-KEY:METHOD=AES-128,URI=\"k\",KEYFORMAT=\"com.apple.streamingkeydelivery\"\n#EXTINF:2,\na.ts\n#EXT-X-ENDLIST\n"))
        assertNull(plan("<html></html>"))
    }
}
