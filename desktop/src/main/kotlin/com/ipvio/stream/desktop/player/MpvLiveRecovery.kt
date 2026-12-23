/*
 * Ported to Kotlin from VesperTV (https://github.com/NoXqc/VesperTV), lib/services/desktop_live_recovery.dart.
 * Copyright (C) 2026 VesperTV contributors. SPDX-License-Identifier: GPL-3.0-only
 * Changed for IPVIO Stream (T-486, 2026-12-23): tick-based, IPVIO's order of servers and copies, IPVIO's rules for
 * refused streams and for giving up.
 */
package com.ipvio.stream.desktop.player

import com.ipvio.stream.LiveRecoverLogic
import com.ipvio.stream.QualityLogic
import com.ipvio.stream.isPermanentHttp

/** Order of the provider's servers for one address. IPVIO's HostFailover implements this. */
interface ServerOrder {
    /** Addresses to try, the last working server first; only [url] itself when it has no backup servers. */
    fun candidates(url: String): List<String>
    fun markWorking(url: String)
    fun markFailed(url: String)

    /** No backup servers. */
    object None : ServerOrder {
        override fun candidates(url: String): List<String> = listOf(url)
        override fun markWorking(url: String) {}
        override fun markFailed(url: String) {}
    }
}

/** Another source of the same channel. */
data class StreamCopy(val url: String, val quality: String?, val name: String)

/** Why a live stream is reconnected. */
enum class LiveTrouble {
    /** The server ended the stream. */
    ENDED,

    /** mpv gave up with an error. */
    ERROR,

    /** A reconnect could not open the address. */
    OPEN_FAILED,

    /** Waiting for data for [MpvLiveRecovery.STALL_MS]. */
    STALLED,

    /** The picture stands although data is there ([MpvFreezeGuard]). */
    FROZEN,

    /** The provider stopped sending, or a reconnect brought nearly nothing. */
    NO_DATA,

    /** A reconnect showed no picture. */
    NO_VIDEO,
}

sealed interface LiveStatus {
    /** Playing, or the first load of a channel. */
    data object Fine : LiveStatus

    /** A reconnect waits or runs. [showMessage] is false for the first quiet tries. */
    data class Reconnecting(val attempt: Int, val showMessage: Boolean, val httpStatus: Int, val trouble: LiveTrouble) : LiveStatus

    data class BackupServer(val number: Int, val total: Int) : LiveStatus

    data class OtherCopy(val name: String) : LiveStatus

    /** No further tries. */
    data class Failed(val httpStatus: Int) : LiveStatus
}

/**
 * Gets a live channel back without a key press. Waits of 2, 4, 8, 15 and 30 s; the same address twice, then the
 * provider's other servers one by one, then the channel's other copies, then its own address again.
 *
 * VesperTV measured the waits on mpv 0.36; not measured yet on 0.41.
 *
 * The caller reports what happens ([ended], [failed], [trouble]) and calls [tick] about twice a second.
 * Not thread safe: all calls come from one thread.
 */
class MpvLiveRecovery(
    private val clock: () -> Long,
    private val servers: ServerOrder,
    private val host: Host,
) {
    interface Host {
        /** Opens [url] (the address of the channel, of a backup server or of a copy) again. */
        fun reopen(url: String)

        /** Bytes mpv holds ahead of the picture, null = unknown. */
        fun cachedBytes(): Long?

        /** mpv's `time-pos` in seconds, null = no picture yet. */
        fun position(): Double?

        /** mpv waits for data. */
        fun waiting(): Boolean

        fun paused(): Boolean

        /** IPVIO's setting "Automatic retries". */
        fun maxTries(): Int

        /** Other copies of this channel, empty when the viewer did not allow switching. */
        fun copies(): List<StreamCopy>

        /** True when the address [url] is on the provider's own server. */
        fun providerHost(url: String): Boolean

        /** A 403 of a third-party host gets one try with a browser User-Agent; true when that try was set up now. */
        fun browserRetry(url: String, status: Int): Boolean

        fun log(line: String)
    }

    var status: LiveStatus = LiveStatus.Fine
        private set

    /** The address playing now (the channel's own, a backup server's or a copy's). */
    var currentUrl: String? = null
        private set

    private var channelUrl: String? = null
    private var attempt = 0
    private var ends = 0
    private var limitTries = 0
    private var readySince = 0L
    private var openedAt = 0L
    private var waitingSince = 0L
    private var retryAt = 0L
    private var lastTrouble = LiveTrouble.ENDED
    private var lastStatus = 0
    private var firstPosition: Double? = null
    private var started = false
    private var dataChecked = false

    /** A reconnect is running: between the trouble and the picture that moves again. */
    var recovering = false
        private set

    /** A reconnect is scheduled and waits for its time. */
    val retryPending: Boolean get() = retryAt > 0

    /** Counts every open of this channel; the freeze guard starts over on each. */
    var opens = 0
        private set

    private val triedServers = LinkedHashSet<String>()
    private var serverCount = 0
    private var serversDone = false
    private val triedCopies = HashSet<String>()

    /** Starts watching the channel at [url], which the caller has just opened. */
    fun watch(url: String) {
        stop()
        channelUrl = url
        currentUrl = url
        openedAt = clock()
        opens++
    }

    /** A movie, an archive show or nothing: no live recovery. */
    fun stop() {
        channelUrl = null
        currentUrl = null
        status = LiveStatus.Fine
        attempt = 0
        ends = 0
        limitTries = 0
        readySince = 0
        waitingSince = 0
        retryAt = 0
        recovering = false
        started = false
        firstPosition = null
        lastStatus = 0
        triedServers.clear()
        serverCount = 0
        serversDone = false
        triedCopies.clear()
    }

    /** The server ended the stream. */
    fun ended() {
        if (channelUrl == null || retryAt > 0) return
        ends = LiveRecoverLogic.nextEnds(ends, readySince, clock())
        readySince = 0
        if (ends > LiveRecoverLogic.MAX_ENDS) {
            fail(0)
            return
        }
        trouble(LiveTrouble.ENDED)
    }

    /** mpv gave up on the address; [httpStatus] is 0 when the server gave none. */
    fun failed(httpStatus: Int) {
        if (channelUrl == null || retryAt > 0) return
        readySince = 0
        trouble(if (recovering) LiveTrouble.OPEN_FAILED else LiveTrouble.ERROR, httpStatus)
    }

    fun trouble(reason: LiveTrouble, httpStatus: Int = 0) {
        val url = currentUrl ?: return
        if (retryAt > 0 || status is LiveStatus.Failed) return
        val now = clock()
        lastTrouble = reason
        lastStatus = httpStatus
        recovering = true
        waitingSince = 0
        readySince = 0

        // A server that does not answer or answers 5xx is marked, a 4xx is alive (as HostFailover's player wrapper does)
        val noAnswer = (reason == LiveTrouble.ERROR || reason == LiveTrouble.OPEN_FAILED) && (httpStatus == 0 || httpStatus >= 500)
        if (reason == LiveTrouble.NO_DATA || noAnswer) servers.markFailed(url)

        if (httpStatus > 0 && host.browserRetry(url, httpStatus)) {
            attempt++
            schedule(now, BROWSER_WAIT_MS)
            return
        }
        // Many providers answer 401 or 403 while the old connection of the login still counts
        if (LiveRecoverLogic.limitRetry(true, httpStatus, limitTries, host.providerHost(url))) {
            limitTries++
            attempt++
            schedule(now, LiveRecoverLogic.limitDelayMs(limitTries))
            return
        }
        val refused = httpStatus > 0 && isPermanentHttp(httpStatus)
        if (refused && !hasOtherServer(url) && nextCopy() == null) {
            fail(httpStatus)
            return
        }
        if (attempt >= host.maxTries()) {
            fail(httpStatus)
            return
        }
        attempt++
        // A refused address is not tried a second time: go on to another server or copy at once
        if (refused && attempt < SERVERS_FROM) attempt = SERVERS_FROM
        val toServer = attempt >= SERVERS_FROM && hasOtherServer(url)
        schedule(now, waitMs(reason, attempt, toServer))
    }

    private fun schedule(now: Long, waitMs: Long) {
        retryAt = now + waitMs
        status = LiveStatus.Reconnecting(attempt, LiveRecoverLogic.showMessage(true, attempt, 0), lastStatus, lastTrouble)
        host.log("DesktopLive: ${lastTrouble.name.lowercase()}, reconnect $attempt in ${waitMs / 1000.0} s")
    }

    private fun fail(httpStatus: Int) {
        retryAt = 0
        recovering = false
        waitingSince = 0
        status = LiveStatus.Failed(httpStatus)
        host.log("DesktopLive: gave up after $attempt tries" + if (httpStatus > 0) " (HTTP $httpStatus)" else "")
        // The picture is over for good: only a new watch starts again
        channelUrl = null
    }

    fun tick() {
        if (channelUrl == null) return
        val now = clock()
        if (retryAt > 0) {
            if (now >= retryAt) reopen()
            return
        }
        val position = host.position()
        if (position != null) {
            val first = firstPosition
            if (first == null || position < first) firstPosition = position
            else if (position - first >= MOVED_S) moving(now)
        }
        if (recovering) checkReopen(now) else checkStall(now)
    }

    private fun moving(now: Long) {
        if (!started) {
            started = true
            readySince = now
        }
        if (!recovering) return
        recovering = false
        readySince = now
        val url = currentUrl ?: return
        servers.markWorking(url)
        host.log("DesktopLive: playing again after try $attempt")
        attempt = 0
        limitTries = 0
        lastStatus = 0
        triedServers.clear()
        serversDone = false
        triedCopies.clear()
        status = LiveStatus.Fine
    }

    private fun checkStall(now: Long) {
        if (host.paused()) {
            waitingSince = 0
            if (!started) openedAt = now
            return
        }
        if (!started) {
            // A stream that never shows a picture (the freeze guard needs one)
            if (now - openedAt >= STALL_MS) trouble(LiveTrouble.STALLED)
            return
        }
        if (!host.waiting()) {
            waitingSince = 0
            return
        }
        if (waitingSince == 0L) waitingSince = now
        else if (now - waitingSince >= STALL_MS) trouble(LiveTrouble.STALLED)
    }

    private fun checkReopen(now: Long) {
        if (!dataChecked && now - openedAt >= NO_DATA_AFTER_MS) {
            dataChecked = true
            val bytes = host.cachedBytes()
            if (bytes != null && bytes < NO_DATA_BYTES && host.position() == null) {
                trouble(LiveTrouble.NO_DATA)
                return
            }
        }
        if (now - openedAt >= NO_VIDEO_MS) trouble(LiveTrouble.NO_VIDEO)
    }

    private fun reopen() {
        val own = channelUrl ?: return
        retryAt = 0
        var target = currentUrl ?: own
        if (attempt >= SERVERS_FROM) {
            val server = nextServer(target)
            if (server == null) serversDone = true
            if (server != null) {
                triedServers.add(target)
                triedServers.add(server)
                if (serverCount == 0) serverCount = servers.candidates(server).size - 1
                target = server
                status = LiveStatus.BackupServer((triedServers.size - 1).coerceIn(1, serverCount.coerceAtLeast(1)), serverCount.coerceAtLeast(1))
            } else {
                val copy = nextCopy()
                if (copy != null) {
                    triedCopies.add(copy.url)
                    target = copy.url
                    status = LiveStatus.OtherCopy(copy.name)
                } else {
                    target = own
                }
            }
        }
        currentUrl = target
        openedAt = clock()
        dataChecked = false
        firstPosition = null
        started = false
        opens++
        host.reopen(target)
    }

    /** Each server once per trouble, also after switching to a copy. */
    private fun nextServer(url: String): String? =
        if (serversDone) null else servers.candidates(url).firstOrNull { it != url && it !in triedServers }

    private fun hasOtherServer(url: String): Boolean = nextServer(url) != null

    /** IPVIO's order after an error: first another source as good as this one, then the next smaller. */
    private fun nextCopy(): StreamCopy? {
        val own = channelUrl ?: return null
        val copies = host.copies()
        if (copies.size < 2) return null
        val current = copies.indexOfFirst { it.url == currentUrl }.let { if (it >= 0) it else copies.indexOfFirst { c -> c.url == own } }.coerceAtLeast(0)
        val tried = copies.indices.filter { copies[it].url in triedCopies || copies[it].url == own }.toSet()
        val next = QualityLogic.fallback(copies.map { it.quality }, current, tried, sameFirst = true) ?: return null
        return copies[next]
    }

    companion object {
        /** Seconds before try 1, 2, 3, ...; the last value repeats. */
        private val WAITS = intArrayOf(2, 4, 8, 15, 30)

        /** After a try that brought nothing or could not open. */
        private val QUICK_WAITS = intArrayOf(2, 2, 4, 8, 15, 30)

        /** From this try on the other servers and copies are used. */
        const val SERVERS_FROM = 3

        /** Between two backup servers: not every address of a provider at once. */
        const val SERVER_WAIT_MS = 3_000L

        const val BROWSER_WAIT_MS = 250L

        /** Waiting for data this long without progress. */
        const val STALL_MS = 25_000L

        /** A reconnect with less than [NO_DATA_BYTES] after this time goes to the next try. */
        const val NO_DATA_AFTER_MS = 6_000L
        const val NO_DATA_BYTES = 256L * 1024

        /** A reconnect without a moving picture after this time goes to the next try. */
        const val NO_VIDEO_MS = 15_000L

        /** Position gain that counts as "playing". */
        const val MOVED_S = 1.0

        fun waitMs(reason: LiveTrouble, attempt: Int, server: Boolean): Long {
            if (server) return SERVER_WAIT_MS
            val waits = if (reason == LiveTrouble.NO_DATA || reason == LiveTrouble.OPEN_FAILED) QUICK_WAITS else WAITS
            return waits[(attempt - 1).coerceIn(0, waits.lastIndex)] * 1000L
        }
    }
}
