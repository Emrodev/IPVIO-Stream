package com.ipvio.stream.desktop.player.multi

import com.ipvio.stream.desktop.player.MpvEngine
import com.ipvio.stream.desktop.player.MpvEvent
import com.ipvio.stream.desktop.player.MpvSetup
import com.ipvio.stream.desktop.player.RealMpv
import com.ipvio.stream.desktop.player.StreamRequest
import com.ipvio.stream.desktop.player.engine.MediampEngine
import com.ipvio.stream.desktop.player.live.ArchiveServer
import com.ipvio.stream.desktop.player.live.testTs
import com.ipvio.stream.pictureStatus
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test

class RealPicturesTest {
    private fun request(url: String) = StreamRequest(url, "test", null, emptyMap())

    @Test
    fun fourPicturesPlayAtOnceAndAllClose() {
        // The shared mpv first, as in the app: the main player is made before any extra picture
        assumeTrue("mpv cannot be loaded here", RealMpv.engine.isSuccess)
        val server = ArchiveServer(testTs(60))
        val made = ArrayList<MediampEngine>()
        val pictures = TilePlayers { MediampEngine(mapOf("ao" to "null", "vo" to "null")).also { made += it } }
        try {
            val playing = CountDownLatch(4)
            val open = List(4) { pictures.open(max = 4, small = true) as MpvEngine }
            open.forEachIndexed { i, mpv ->
                mpv.events { if (it == MpvEvent.PlaybackRestart) playing.countDown() }
                mpv.setProperty("mute", if (i == 0) "no" else "yes")
                MpvSetup.setStartReserve(mpv, 0)
                MpvSetup.open(mpv, request("${server.address}/file/$i.ts"), extra = mapOf("sid" to "no", "hls-bitrate" to "800000"))
            }
            assertTrue("not all pictures started", playing.await(30, TimeUnit.SECONDS))
            assertEquals(listOf("no", "yes", "yes", "yes"), open.map { it.property("mute") })
        } finally {
            pictures.closeAll()
            made.forEach { assertTrue(it.awaitClosed(10_000)) }
            server.stop()
        }
        assertEquals(0, pictures.count)
    }

    @Test
    fun theProviderIsAskedForItsAnswer() {
        val server = ArchiveServer(ByteArray(188))
        try {
            assertEquals(404, pictureStatus(request("${server.address}/missing/1.ts")))
            assertEquals(200, pictureStatus(request("${server.address}/file/1.ts")))
        } finally {
            server.stop()
        }
        assertEquals(0, pictureStatus(request("${server.address}/file/1.ts")))
        assertEquals(0, pictureStatus(request("udp://239.0.0.1:1234")))
    }
}
