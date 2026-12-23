package com.ipvio.stream.desktop.player.multi

import com.ipvio.stream.desktop.player.FakeMpvEngine
import com.ipvio.stream.desktop.player.PreviewSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TileRulesTest {
    @Test
    fun weakPcsGetTwoPictures() {
        assertEquals(4, TileRules.maxPictures(8, 16_000))
        assertEquals(4, TileRules.maxPictures(4, 7_900))
        assertEquals(2, TileRules.maxPictures(2, 16_000))
        assertEquals(2, TileRules.maxPictures(8, 3_900))
        // Unknown memory does not count against the PC
        assertEquals(4, TileRules.maxPictures(8, 0))
    }

    @Test
    fun gridPicturesAskForSmallerStreams() {
        assertEquals("800000", TileRules.hlsBitrate(small = true, grid = true, audioOn = false))
        assertEquals("2000000", TileRules.hlsBitrate(small = true, grid = true, audioOn = true))
        assertEquals("1200000", TileRules.hlsBitrate(small = true, grid = false, audioOn = false))
        assertEquals("max", TileRules.hlsBitrate(small = false, grid = false, audioOn = false))
    }

    @Test
    fun theHintFollowsTheAnswerOfTheProvider() {
        assertTrue(TileRules.tip(404).startsWith("Dieser Sender"))
        assertTrue(TileRules.tip(403).startsWith("Dein Anbieter"))
        assertTrue(TileRules.tip(0).startsWith("Die Verbindung"))
        assertTrue(TileRules.tip(200).startsWith("Probiere"))
    }

    @Test
    fun oneSecondTryUntilThePictureRanLongEnough() {
        val retry = TileRetry(goodMs = 30_000)
        assertTrue(retry.again(1_000))
        assertFalse(retry.again(2_000))

        retry.reset()
        assertTrue(retry.again(3_000))
        retry.playing(4_000)
        // Ran only a moment: the second try is used up
        assertFalse(retry.again(5_000))

        retry.playing(10_000)
        retry.playing(39_000)
        assertTrue(retry.again(41_000))
    }

    @Test
    fun noMorePicturesThanThePcTakesAndAllAreClosed() {
        val made = ArrayList<FakeMpvEngine>()
        val pictures = TilePlayers { FakeMpvEngine().also { made += it } }
        val first = pictures.open(max = 2, small = true)
        assertNotNull(first)
        assertNotNull(pictures.open(max = 2, small = true))
        assertNull(pictures.open(max = 2, small = true))
        assertEquals(2, made.size)
        assertEquals((32L * 1024 * 1024).toString(), made[0].options["demuxer-max-bytes"])
        assertEquals("0", made[0].options["demuxer-max-back-bytes"])

        pictures.close(first!!)
        pictures.close(first)
        assertEquals(1, made[0].closed)
        assertNotNull(pictures.open(max = 2, small = false))

        pictures.closeAll()
        assertEquals(0, pictures.count)
        assertTrue(made.all { it.closed == 1 })
    }

    @Test
    fun thePreviewStaysOffWhilePicturesAreOpen() {
        val session = PreviewSession { null }
        val first = session.hold()
        val second = session.hold()
        session.block(true)
        session.block(false)
        assertTrue(session.blocked)
        first.close()
        first.close()
        assertTrue(session.blocked)
        second.close()
        assertFalse(session.blocked)
    }
}
