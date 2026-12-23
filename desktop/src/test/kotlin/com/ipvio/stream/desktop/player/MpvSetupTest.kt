package com.ipvio.stream.desktop.player

import com.ipvio.stream.BrowserUa
import com.ipvio.stream.PlayerUaLogic
import com.ipvio.stream.PlaylistUaLogic
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.CountDownLatch

class MpvSetupTest {
    @After
    fun forgetBrowserValues() = BrowserUa.clearAll()

    private val sources = listOf(PlayerUaLogic.Source("http://panel.example:8080/get.php", native = true))

    @Test
    fun baseOptionsKeepVesperValuesAndShowNoSubtitlesByThemselves() {
        val engine = FakeMpvEngine()
        assertTrue(MpvSetup.configure(engine).isEmpty())
        assertEquals("268435456", engine.options["demuxer-max-bytes"])
        assertEquals("33554432", engine.options["demuxer-max-back-bytes"])
        assertEquals("30", engine.options["network-timeout"])
        assertEquals(
            "reconnect=1,reconnect_streamed=1,reconnect_delay_max=5,rw_timeout=30000000",
            engine.options["demuxer-lavf-o"],
        )
        assertEquals("no", engine.options["sid"])
    }

    @Test
    fun refusedOptionsAreNamed() {
        val engine = FakeMpvEngine().apply { refuse = setOf("sub-create-cc-track") }
        assertEquals(listOf("sub-create-cc-track"), MpvSetup.configure(engine))
    }

    @Test
    fun userAgentFollowsThePlaylistOnTheSameHost() {
        val own = MpvSetup.request("http://panel.example:8080/live/u/p/1.ts", sources, "2.0")
        assertEquals("IPVIOStream/2.0", own.userAgent)
        val other = MpvSetup.request("http://cdn.example/1.m3u8", sources, "2.0")
        assertEquals(PlaylistUaLogic.VLC, other.userAgent)
    }

    @Test
    fun headersOfThePlaylistEntryWinAndTheAddressIsCleaned() {
        val request = MpvSetup.request(
            "http://cdn.example/1.m3u8|User-Agent=Box%2F1&Referer=http%3A%2F%2Fsite.example%2F&Origin=http%3A%2F%2Fsite.example",
            sources, "2.0",
        )
        assertEquals("http://cdn.example/1.m3u8", request.url)
        assertEquals("Box/1", request.userAgent)
        assertEquals("http://site.example/", request.referrer)
        assertEquals(mapOf("Origin" to "http://site.example"), request.headers)
        assertFalse(request.toString().contains("cdn.example"))
    }

    @Test
    fun aBrowserValueThatWorkedForAHostIsUsedAgain() {
        BrowserUa.set("cdn.example", "Mozilla/5.0 test")
        assertEquals("Mozilla/5.0 test", MpvSetup.request("http://cdn.example/1.m3u8", sources, "2.0").userAgent)
    }

    @Test
    fun aCookieIsBoundToTheHostOfTheStream() {
        assertEquals(
            "mac=00:1A; domain=host.example:8080; path=/\nstb_lang=en; domain=host.example:8080; path=/",
            MpvSetup.hostCookies("http://user:pw@host.example:8080/live/1.ts?a=/", "mac=00:1A; stb_lang=en"),
        )
        // A part cannot bring its own host, and without a host nothing is sent
        assertEquals("domain=other.example; domain=h; path=/", MpvSetup.hostCookies("http://h/a", "domain=other.example"))
        assertNull(MpvSetup.hostCookies("C:\\film.mp4", "a=1"))
        assertNull(MpvSetup.hostCookies("http://h/a", "junk"))
        assertNull(MpvSetup.hostCookies("http://h/a", null))
    }

    @Test
    fun onlyMpegTsReconnectsAtTheEndOfTheData() {
        assertTrue(MpvSetup.lavfOptions("http://h/live/u/p/1.TS?t=1").contains("reconnect_at_eof=1"))
        assertFalse(MpvSetup.lavfOptions("http://h/live/u/p/1.m3u8").contains("reconnect_at_eof"))
        assertFalse(MpvSetup.lavfOptions("http://h/live/u/p/1").contains("reconnect_at_eof"))
    }

    @Test
    fun openSetsEverythingMpvWouldKeepFromTheFileBefore() {
        val engine = FakeMpvEngine()
        engine.properties["speed"] = "0.96"
        engine.properties["pause"] = "yes"
        val request = MpvSetup.request("http://cdn.example/a|Cookie=a%3D1%2C2", sources, "2.0")
        MpvSetup.open(engine, request, startMs = 90_500)
        assertEquals("1", engine.properties["speed"])
        assertEquals("no", engine.properties["pause"])
        assertEquals("0", engine.properties["sub-delay"])
        assertEquals(listOf("change-list", "http-header-fields", "clr", ""), engine.commands.first())
        // The cookie is no header for every host: ffmpeg gets it for this host. The comma inside the value stays
        assertEquals(listOf("change-list", "stream-lavf-o", "append", "cookies=a=1,2; domain=cdn.example; path=/"), engine.commands.last())
        assertTrue(engine.commands.none { it.getOrNull(1) == "http-header-fields" && it.getOrNull(2) == "append" })
        val (url, options) = engine.loads.single()
        assertEquals("http://cdn.example/a", url)
        assertEquals("90.500", options["start"])
        assertEquals("", options["referrer"])
    }

    @Test
    fun startReserveFollowsTheBufferSetting() {
        assertEquals(0, MpvSetup.startReserveMs(bufferMode = 1, bufferLearned = 2))
        assertEquals(2000, MpvSetup.startReserveMs(bufferMode = 2, bufferLearned = 0))
        assertEquals(4000, MpvSetup.startReserveMs(bufferMode = 3, bufferLearned = 0))
        assertEquals(2000, MpvSetup.startReserveMs(bufferMode = 0, bufferLearned = 1))
        val engine = FakeMpvEngine()
        MpvSetup.setStartReserve(engine, 2000)
        assertEquals("yes", engine.properties["cache-pause-initial"])
        assertEquals("2.000", engine.properties["cache-pause-wait"])
        MpvSetup.setStartReserve(engine, 0)
        assertEquals("no", engine.properties["cache-pause-initial"])
    }

    @Test
    fun everyPlayerIsClosedOnce() {
        val players = MpvPlayers()
        val a = FakeMpvEngine()
        val b = FakeMpvEngine()
        players.add(a)
        players.add(b)
        players.close(a)
        players.close(a)
        players.closeAll()
        assertEquals(1, a.closed)
        assertEquals(1, b.closed)
        assertEquals(0, players.count)
    }

    @Test
    fun aStuckPlayerDoesNotKeepTheWindowOpen() {
        val release = CountDownLatch(1)
        val stuck = object : MpvEngine by FakeMpvEngine() {
            override fun close() {
                release.await()
            }
        }
        val players = MpvPlayers(timeoutMs = 100)
        players.add(stuck)
        val start = System.nanoTime()
        players.closeAll()
        assertTrue((System.nanoTime() - start) / 1_000_000 < 2_000)
        release.countDown()
    }

    @Test
    fun onlyTheStatusNumberIsTakenFromTheLog() {
        fun log(text: String) = MpvEvent.Log("warn", "ffmpeg", text)
        assertEquals(403, MpvErrorLogic.httpStatus(log("http: HTTP error 403 Forbidden")))
        assertEquals(404, MpvErrorLogic.httpStatus(log("https: HTTP error 404 Not Found")))
        assertEquals(0, MpvErrorLogic.httpStatus(log("tcp: Connection refused")))
        assertEquals(0, MpvErrorLogic.httpStatus(log("HTTP error 200")))
        assertTrue(MpvErrorLogic.isCertificateProblem(log("tls: certificate verify failed")))
        assertFalse(MpvErrorLogic.isCertificateProblem(log("opening the certificate")))
    }
}
