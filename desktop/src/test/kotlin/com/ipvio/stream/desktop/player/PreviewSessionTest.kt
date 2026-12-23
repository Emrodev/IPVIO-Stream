package com.ipvio.stream.desktop.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PreviewSessionTest {
    private val engine = FakeMpvEngine()
    private val session = PreviewSession { engine }

    private fun request(n: Int) = StreamRequest("http://host.example/live/$n.ts", "Agent", null, emptyMap())

    private fun stops() = engine.commands.count { it.first() == "stop" }

    @Test
    fun aPreviewPlaysWithoutSoundAndShowsAfterTheFirstPicture() {
        session.start("a", request(1))
        assertEquals("no", engine.loads.last().second["aid"])
        assertEquals("no", engine.loads.last().second["sid"])
        assertFalse(session.showing)
        engine.emit(MpvEvent.PlaybackRestart)
        assertTrue(session.showing)
        engine.emit(MpvEvent.EndFile(EndReason.ERROR, "loading failed"))
        assertFalse(session.showing)
    }

    @Test
    fun anOlderPreviewDoesNotStopTheNewerOne() {
        session.start("a", request(1))
        session.start("b", request(2))
        session.stop("a")
        assertEquals(0, stops())
        session.stop("b")
        assertEquals(1, stops())
        session.stop("b")
        assertEquals(1, stops())
    }

    @Test
    fun thePlayerHasTheEngineForItself() {
        session.start("a", request(1))
        session.block(true)
        assertEquals(1, stops())
        session.start("b", request(2))
        assertEquals(1, engine.loads.size)
        session.stop("a")
        assertEquals(1, stops())
        session.block(false)
        session.start("b", request(2))
        assertEquals(2, engine.loads.size)
    }
}
