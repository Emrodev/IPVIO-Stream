package com.ipvio.stream.desktop.player.multi

import android.content.DesktopContext
import com.ipvio.stream.Item
import com.ipvio.stream.Kind
import com.ipvio.stream.PlayReq
import com.ipvio.stream.Profiles
import com.ipvio.stream.desktop.player.ServerOrder
import com.ipvio.stream.desktop.player.FakeClock
import com.ipvio.stream.desktop.player.FakeMpvEngine
import com.ipvio.stream.desktop.player.PlayerController
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

/** Dual view: choosing, swapping and the sound of the main player. */
class DualViewTest {
    private val engine = FakeMpvEngine()

    @Before
    fun stores() {
        Profiles.init(DesktopContext)
    }

    private fun channel(n: Int) = Item("dual-$n", Kind.LIVE, "Channel $n", null, "http://host.example/live/$n.ts", null, "News")

    private val channels = listOf(channel(1), channel(2))

    private fun player() = PlayerController(
        DesktopContext, engine, PlayReq(channels[0].title, channels[0].url, channels[0].id, true, 0L), channels, channels, null,
        onLeave = {}, clock = FakeClock(), ui = { it() }, servers = ServerOrder.None,
    ).also { it.open(channels[0].url) }

    @Test
    fun thePickedChannelBecomesTheSecondPictureAndTheMainOneStays() {
        val c = player()
        c.chooseSecond()
        c.pickFromList(channels[1], channels)
        assertEquals(channels[1], c.dual.second)
        assertEquals(channels[0].url, c.cur.url)
        assertEquals(false, c.showChannels)
        // The next pick is an ordinary channel change again
        c.openChannels()
        c.pickFromList(channels[1], channels)
        assertEquals(channels[1].url, c.cur.url)
    }

    @Test
    fun swappingTurnsBothAround() {
        val c = player()
        c.swapSecond()
        assertNull(c.dual.second)
        c.chooseSecond()
        c.pickFromList(channels[1], channels)
        c.swapSecond()
        assertEquals(channels[0].id, c.dual.second?.id)
        assertEquals(channels[1].url, c.cur.url)
    }

    @Test
    fun theMainPlayerGetsItsSoundBackAsItWas() {
        val main = MainSound(engine)
        engine.properties["mute"] = "no"
        main.follow(true)
        main.follow(true)
        assertEquals("yes", engine.properties["mute"])
        main.follow(false)
        assertEquals("no", engine.properties["mute"])
        // Muted by the user before: stays muted
        engine.properties["mute"] = "yes"
        main.follow(true)
        main.follow(false)
        assertEquals("yes", engine.properties["mute"])
    }
}
