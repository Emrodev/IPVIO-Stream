/*
 * Cases ported from VesperTV (https://github.com/NoXqc/VesperTV), test/desktop_live_quick_reconnect_test.dart and
 * test/desktop_live_stall_handover_test.dart. Copyright (C) 2026 VesperTV contributors. SPDX-License-Identifier: GPL-3.0-only
 */
package com.ipvio.stream.desktop.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MpvLiveRecoveryTest {
    private val clock = FakeClock()

    private class Host : MpvLiveRecovery.Host {
        val opened = ArrayList<String>()
        var bytes: Long? = null
        var pos: Double? = null
        var waits = false
        var isPaused = false
        var tries = 50
        var list = emptyList<StreamCopy>()
        var provider = true
        var browser = false
        override fun reopen(url: String) {
            opened.add(url)
            pos = null
        }
        override fun cachedBytes(): Long? = bytes
        override fun position(): Double? = pos
        override fun waiting(): Boolean = waits
        override fun paused(): Boolean = isPaused
        override fun maxTries(): Int = tries
        override fun copies(): List<StreamCopy> = list
        override fun providerHost(url: String): Boolean = provider
        override fun browserRetry(url: String, status: Int): Boolean = browser.also { browser = false }
        override fun log(line: String) {}
    }

    private class Servers(private val bases: List<String>) : ServerOrder {
        var active = 0
        val failed = ArrayList<String>()
        override fun candidates(url: String): List<String> {
            val base = bases.firstOrNull { url.startsWith(it) } ?: return listOf(url)
            val rest = url.removePrefix(base)
            return (listOf(active) + bases.indices.filter { it != active }).map { bases[it] + rest }
        }
        override fun markWorking(url: String) {
            active = bases.indexOfFirst { url.startsWith(it) }.coerceAtLeast(0)
        }
        override fun markFailed(url: String) {
            failed.add(url)
        }
    }

    private val host = Host()

    private fun recovery(servers: ServerOrder = ServerOrder.None) = MpvLiveRecovery(clock, servers, host)

    /** Ticks every 500 ms for [seconds]; with [plays] the position moves along. */
    private fun MpvLiveRecovery.run(seconds: Double, plays: Boolean = false) {
        repeat((seconds * 2).toInt()) {
            clock.advance(500)
            if (plays) host.pos = (host.pos ?: 0.0) + 0.5
            tick()
        }
    }

    private fun MpvLiveRecovery.startPlaying(url: String = "http://a.example/live/1.ts") {
        watch(url)
        run(3.0, plays = true)
    }

    @Test
    fun waitsGrowAndQuickOnesComeAfterNoData() {
        val quick = (1..7).map { MpvLiveRecovery.waitMs(LiveTrouble.NO_DATA, it, server = false) / 1000 }
        assertEquals(listOf(2L, 2L, 4L, 8L, 15L, 30L, 30L), quick)
        val normal = (1..6).map { MpvLiveRecovery.waitMs(LiveTrouble.ENDED, it, server = false) / 1000 }
        assertEquals(listOf(2L, 4L, 8L, 15L, 30L, 30L), normal)
        assertEquals(MpvLiveRecovery.SERVER_WAIT_MS, MpvLiveRecovery.waitMs(LiveTrouble.NO_DATA, 3, server = true))
    }

    @Test
    fun anEndedStreamIsReopenedAfterTwoSecondsAndPlayingClearsTheState() {
        val r = recovery()
        r.startPlaying()
        r.ended()
        assertTrue(r.recovering)
        r.run(1.5)
        assertTrue(host.opened.isEmpty())
        r.run(0.5)
        assertEquals(listOf("http://a.example/live/1.ts"), host.opened)
        r.run(2.0, plays = true)
        assertEquals(LiveStatus.Fine, r.status)
        assertEquals(false, r.recovering)
    }

    @Test
    fun theFirstTwoTriesAreQuietThenTheMessageShows() {
        val r = recovery()
        r.startPlaying()
        r.failed(0)
        assertEquals(false, (r.status as LiveStatus.Reconnecting).showMessage)
        r.run(2.0)
        r.failed(0)
        assertEquals(false, (r.status as LiveStatus.Reconnecting).showMessage)
        r.run(4.0)
        r.failed(0)
        assertEquals(true, (r.status as LiveStatus.Reconnecting).showMessage)
    }

    @Test
    fun aStreamThatNeverShowsAPictureIsReconnected() {
        val r = recovery()
        r.watch("http://a.example/live/1.ts")
        r.run(24.0)
        assertEquals(LiveStatus.Fine, r.status)
        r.run(1.5)
        assertEquals(LiveTrouble.STALLED, (r.status as LiveStatus.Reconnecting).trouble)
    }

    @Test
    fun waitingForDataForTwentyFiveSecondsReconnects() {
        val r = recovery()
        r.startPlaying()
        host.waits = true
        r.run(25.0)
        assertEquals(LiveStatus.Fine, r.status)
        r.run(1.0)
        assertTrue(r.status is LiveStatus.Reconnecting)
    }

    @Test
    fun waitingThatEndsInTimeAndAPlayingChannelAreLeftAlone() {
        val r = recovery()
        r.startPlaying()
        host.waits = true
        r.run(20.0)
        host.waits = false
        r.run(40.0, plays = true)
        assertEquals(LiveStatus.Fine, r.status)
        assertTrue(host.opened.isEmpty())
    }

    @Test
    fun aPauseIsNoStallAndAStoppedPlayerDoesNothing() {
        val r = recovery()
        r.watch("http://a.example/live/1.ts")
        host.isPaused = true
        r.run(60.0)
        assertEquals(LiveStatus.Fine, r.status)
        r.stop()
        host.isPaused = false
        host.waits = true
        r.run(60.0)
        assertTrue(host.opened.isEmpty())
    }

    @Test
    fun aReopenWithoutPictureGoesToTheNextTry() {
        val r = recovery()
        r.startPlaying()
        r.ended()
        r.run(2.0)
        r.run(15.5)
        assertEquals(2, (r.status as LiveStatus.Reconnecting).attempt)
        assertEquals(LiveTrouble.NO_VIDEO, (r.status as LiveStatus.Reconnecting).trouble)
    }

    @Test
    fun aReopenThatBringsNearlyNothingGoesOnAfterSixSeconds() {
        val r = recovery()
        r.startPlaying()
        r.ended()
        r.run(2.0)
        host.bytes = 10 * 1024
        r.run(6.5)
        assertEquals(LiveTrouble.NO_DATA, (r.status as LiveStatus.Reconnecting).trouble)
    }

    @Test
    fun fromTheThirdTryTheOtherServersThenTheOtherCopiesThenTheOwnAddress() {
        val servers = Servers(listOf("http://a.example", "http://b.example"))
        host.list = listOf(
            StreamCopy("http://a.example/live/1.ts", "FHD", "News FHD"),
            StreamCopy("http://a.example/live/2.ts", "FHD", "News FHD 2"),
        )
        val r = recovery(servers)
        r.startPlaying()
        r.failed(0)
        r.run(2.0)
        r.failed(0)
        r.run(4.0)
        r.failed(0)
        r.run(3.0)
        assertEquals("http://b.example/live/1.ts", host.opened.last())
        assertEquals(LiveStatus.BackupServer(1, 1), r.status)
        r.failed(0)
        r.run(15.0)
        assertEquals("http://a.example/live/2.ts", host.opened.last())
        assertEquals(LiveStatus.OtherCopy("News FHD 2"), r.status)
        r.failed(0)
        r.run(30.0)
        assertEquals("http://a.example/live/1.ts", host.opened.last())
    }

    @Test
    fun theServerThatPlaysAgainIsRemembered() {
        val servers = Servers(listOf("http://a.example", "http://b.example"))
        val r = recovery(servers)
        r.startPlaying()
        r.failed(0)
        r.run(2.0)
        r.failed(0)
        r.run(4.0)
        r.failed(0)
        r.run(3.0)
        r.run(2.0, plays = true)
        assertEquals(LiveStatus.Fine, r.status)
        assertEquals(1, servers.active)
    }

    @Test
    fun aChannelThatIsGoneStopsWithoutALoop() {
        val r = recovery()
        r.startPlaying()
        r.failed(404)
        assertEquals(LiveStatus.Failed(404), r.status)
        r.run(120.0)
        assertTrue(host.opened.isEmpty())
    }

    @Test
    fun aRefusedProviderStreamIsRetriedSlowlyAFewTimes() {
        val r = recovery()
        r.startPlaying()
        for (wait in listOf(3.0, 5.0, 8.0, 12.0)) {
            r.failed(403)
            r.run(wait - 0.5)
            val before = host.opened.size
            r.run(0.5)
            assertEquals(before + 1, host.opened.size)
        }
        r.failed(403)
        assertEquals(LiveStatus.Failed(403), r.status)
    }

    @Test
    fun aThirdPartyForbiddenGetsOneBrowserTryThenItsMessage() {
        host.provider = false
        host.browser = true
        val r = recovery()
        r.startPlaying()
        r.failed(403)
        r.run(0.5)
        assertEquals(1, host.opened.size)
        r.failed(403)
        assertEquals(LiveStatus.Failed(403), r.status)
    }

    @Test
    fun aRefusedAddressGoesToTheNextCopyAtOnce() {
        host.list = listOf(
            StreamCopy("http://a.example/live/1.ts", "FHD", "News FHD"),
            StreamCopy("http://a.example/live/2.ts", "HD", "News HD"),
        )
        val r = recovery()
        r.startPlaying()
        r.failed(404)
        r.run(8.0)
        assertEquals("http://a.example/live/2.ts", host.opened.last())
    }

    @Test
    fun theSettingForAutomaticRetriesEndsTheTries() {
        host.tries = 2
        val r = recovery()
        r.startPlaying()
        r.failed(0)
        r.run(2.0)
        r.failed(0)
        r.run(4.0)
        r.failed(0)
        assertEquals(LiveStatus.Failed(0), r.status)
    }

    @Test
    fun endsInARowStopTheChannelButAMinuteOfPlayStartsAgain() {
        val r = recovery()
        r.startPlaying()
        repeat(30) {
            r.ended()
            r.run(2.0)
            r.run(2.0, plays = true)
        }
        r.ended()
        assertEquals(LiveStatus.Failed(0), r.status)

        val s = recovery()
        s.startPlaying()
        repeat(40) {
            s.run(61.0, plays = true)
            s.ended()
            s.run(2.0)
            s.run(2.0, plays = true)
        }
        assertEquals(LiveStatus.Fine, s.status)
    }

    /** The case of the work package: the stream stops for 20 s and comes back. No key is pressed. */
    @Test
    fun aTwentySecondInterruptionRecoversByItself() {
        val r = recovery()
        r.startPlaying()
        val down = clock.now
        r.ended()
        var reopens = 0
        var recoveredAt = 0L
        while (clock.now - down < 90_000 && recoveredAt == 0L) {
            clock.advance(500)
            val back = clock.now - down >= 20_000
            if (back && host.opened.size > reopens) host.pos = (host.pos ?: 0.0) + 0.5
            r.tick()
            if (host.opened.size > reopens && !back) {
                reopens = host.opened.size
                r.failed(0)
            }
            if (r.status == LiveStatus.Fine) recoveredAt = clock.now
        }
        assertTrue("not recovered: ${r.status}", recoveredAt > 0)
        assertTrue("took ${(recoveredAt - down) / 1000} s", recoveredAt - down <= 45_000)
    }
}
