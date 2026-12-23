/*
 * Ported to Kotlin from VesperTV (https://github.com/NoXqc/VesperTV), lib/services/desktop_stream_setup.dart.
 * Copyright (C) 2026 VesperTV contributors. SPDX-License-Identifier: GPL-3.0-only
 * Changed for IPVIO Stream (T-486, 2026-12-23): the User-Agent and the request headers follow IPVIO's own rules.
 */
package com.ipvio.stream.desktop.player

import com.ipvio.stream.BrowserUa
import com.ipvio.stream.BufferLogic
import com.ipvio.stream.PlayerUaLogic
import com.ipvio.stream.StalkerStreamLogic
import com.ipvio.stream.StreamHeaderLogic

/** One stream address with what goes with every request for it. */
class StreamRequest(
    /** The address without IPVIO's header suffix. */
    val url: String,
    val userAgent: String,
    val referrer: String?,
    /** Further headers, name to value (Origin, Cookie). */
    val headers: Map<String, String>,
) {
    val host: String? get() = PlayerUaLogic.hostOf(url)

    /** Never the address or a header value: this text may reach a log. */
    override fun toString(): String = "StreamRequest(headers=${headers.keys})"
}

/**
 * The mpv settings every desktop stream player starts with, and how one stream is handed to mpv.
 * VesperTV measured its values on mpv 0.36; MediaMP ships 0.41, so each value marked "not measured yet" has to be
 * checked on the real player before it counts as correct.
 */
object MpvSetup {
    /** Read-ahead. 32 MiB held only 3 to 6 s of a 40 to 80 Mbit/s 4K stream. Not measured yet (mpv 0.41). */
    const val CACHE_AHEAD_BYTES = 256L * 1024 * 1024

    /** Kept behind the picture for short jumps back. Not measured yet. */
    const val CACHE_BACK_BYTES = 32L * 1024 * 1024

    /** mpv's own read timeout. Some IPTV servers send live data in bursts with up to 10 s between. Not measured yet. */
    const val NETWORK_TIMEOUT_S = 30

    /**
     * ffmpeg options of the demuxer. VesperTV found (mpv 0.36) that the reconnect options do not reach mpv's own HTTP
     * connection, so a dropped live stream ends and [MpvLiveRecovery] reopens it. Not measured yet.
     */
    const val LAVF_OPTIONS = "reconnect=1,reconnect_streamed=1,reconnect_delay_max=5,rw_timeout=30000000"

    /**
     * The options for one address. VesperTV also reconnects at the end of the data. With an HLS playlist (mpv 0.41,
     * checked in RealPlaybackTest) ffmpeg then reloads the playlist for ever and never plays, so only MPEG-TS addresses
     * get it.
     */
    fun lavfOptions(url: String): String =
        if (url.substringBefore('?').endsWith(".ts", ignoreCase = true)) "$LAVF_OPTIONS,reconnect_at_eof=1" else LAVF_OPTIONS

    /**
     * PEM file of the trusted certificates ([TlsTrust]), set once before the first load. Without it mpv has only what its TLS
     * library finds on its own, on Windows nothing: then no HTTPS server is accepted.
     */
    @Volatile var caFile: String? = null

    /** How long closing one player may take before the app goes on without it. */
    const val CLOSE_TIMEOUT_MS = 2_000L

    /** Options set once, before the first load. */
    fun baseOptions(): List<Pair<String, String>> = listOf(
        "cache" to "yes",
        "demuxer-max-bytes" to CACHE_AHEAD_BYTES.toString(),
        "demuxer-max-back-bytes" to CACHE_BACK_BYTES.toString(),
        "network-timeout" to NETWORK_TIMEOUT_S.toString(),
        "demuxer-lavf-o" to LAVF_OPTIONS,
        // Closed captions inside the picture are listed as a track, but no subtitle is shown until a rule picks one
        "sub-create-cc-track" to "yes",
        "sid" to "no",
        // Neither is mpv's or MediaMP's default (W0): interlaced channels, and hardware decoding for every codec
        "deinterlace" to "auto",
        "hwdec-codecs" to "all",
    )

    /** Sets [baseOptions]; returns the names mpv refused. */
    fun configure(engine: MpvEngine): List<String> = baseOptions().filterNot { engine.option(it.first, it.second) }.map { it.first }

    /**
     * Start reserve of a live channel in ms, from IPVIO's "Buffer" setting (the same 2 s per level as BufferLogic on
     * Android). 0 = start at once.
     */
    fun startReserveMs(bufferMode: Int, bufferLearned: Int): Int =
        BufferLogic.scale(intArrayOf(0, 0, 0, 0, -1), BufferLogic.level(bufferMode, bufferLearned))[2]

    /**
     * The request for [url] with IPVIO's rules (the same as PlayerUaHttp on Android): headers the playlist wrote win,
     * then a browser value that worked for a third-party host, then the User-Agent of the playlist on that host.
     * A stream on the host of a Stalker login gets that login's cookie.
     */
    fun request(url: String, sources: List<PlayerUaLogic.Source>, appVersion: String): StreamRequest {
        val (clean, own) = StreamHeaderLogic.split(url)
        val agent = own["User-Agent"]
            ?: BrowserUa.get(PlayerUaLogic.hostOf(clean))
            ?: PlayerUaLogic.forStream(clean, sources, appVersion)
        val extra = LinkedHashMap<String, String>()
        own["Origin"]?.let { extra["Origin"] = it }
        val cookie = own["Cookie"] ?: StalkerStreamLogic.cookieFor(clean, sources.map { it.url })
        cookie?.let { extra["Cookie"] = it }
        return StreamRequest(clean, agent, own["Referer"], extra)
    }

    /**
     * A Cookie header as ffmpeg's `cookies` option: one line per cookie, bound to the host (and port) of [url]. ffmpeg
     * compares the end of the host name, so a host that ends like it also gets them. Null when there is nothing to send or
     * [url] has no host: then no cookie is sent at all.
     */
    fun hostCookies(url: String, cookie: String?): String? {
        if (cookie.isNullOrBlank()) return null
        val host = AUTHORITY.find(url)?.groupValues?.get(1)?.substringAfterLast('@')
        if (host.isNullOrBlank()) return null
        return cookie.split(';')
            .map { part -> part.filter { it >= ' ' }.trim() }
            .filter { it.indexOf('=') > 0 }
            .joinToString("\n") { "$it; domain=$host; path=/" }
            .ifEmpty { null }
    }

    private val AUTHORITY = Regex("^[A-Za-z][A-Za-z0-9+.-]*://([^/?#]*)")

    /**
     * Opens [request] on [engine]. Everything mpv would keep from the file before (headers, speed, pause, subtitle
     * delay) is set again. [startMs] > 0 opens at that position, [extra] are further per-file options.
     */
    fun open(engine: MpvEngine, request: StreamRequest, startMs: Long = 0L, extra: Map<String, String> = emptyMap()) {
        // One command per header: a comma inside a value must not split the list
        engine.command("change-list", "http-header-fields", "clr", "")
        for ((name, value) in request.headers) {
            if (name != "Cookie") engine.command("change-list", "http-header-fields", "append", "$name: $value")
        }
        // mpv sends header fields to every host a stream leads to (HLS segments, redirects). The cookie goes to ffmpeg's
        // own cookie list instead, which is bound to the stream's host, as on Android
        engine.command("change-list", "stream-lavf-o", "remove", "cookies")
        hostCookies(request.url, request.headers["Cookie"])?.let {
            engine.command("change-list", "stream-lavf-o", "append", "cookies=$it")
        }
        engine.setProperty("speed", "1")
        engine.setProperty("pause", "no")
        engine.setProperty("sub-delay", "0")
        engine.setProperty("demuxer-lavf-o", lavfOptions(request.url))
        // Certificates are checked, as on Android; mpv's own default is not to
        engine.setProperty("tls-ca-file", caFile.orEmpty())
        engine.setProperty("tls-verify", "yes")
        val options = LinkedHashMap<String, String>()
        options["user-agent"] = request.userAgent
        options["referrer"] = request.referrer.orEmpty()
        if (startMs > 0) options["start"] = secondsText(startMs)
        options.putAll(extra)
        engine.load(request.url, options)
    }

    /** Start reserve of the next load: mpv waits until that much is cached before it plays. */
    fun setStartReserve(engine: MpvEngine, ms: Int) {
        engine.setProperty("cache-pause-initial", if (ms > 0) "yes" else "no")
        engine.setProperty("cache-pause-wait", secondsText(if (ms > 0) ms.toLong() else 1_000L))
    }

    /** 90500 ms -> "90.500", independent of the system language. */
    fun secondsText(ms: Long): String {
        val v = ms.coerceAtLeast(0)
        return "${v / 1000}.${(v % 1000).toString().padStart(3, '0')}"
    }
}

/**
 * Every open mpv player of the app. Quitting closes them all before the window goes away: VesperTV saw a crash in
 * libmpv on every close with players still open. A stuck player never keeps the window open.
 */
class MpvPlayers(private val timeoutMs: Long = MpvSetup.CLOSE_TIMEOUT_MS) {
    private val open = LinkedHashSet<MpvEngine>()

    fun add(engine: MpvEngine) {
        synchronized(open) { open.add(engine) }
    }

    /** Closes [engine] once; a second call does nothing. */
    fun close(engine: MpvEngine) {
        if (!synchronized(open) { open.remove(engine) }) return
        closeAndWait(listOf(engine))
    }

    fun closeAll() {
        val all = synchronized(open) { open.toList().also { open.clear() } }
        closeAndWait(all)
    }

    val count: Int get() = synchronized(open) { open.size }

    /** All closes run side by side and share one time limit. */
    private fun closeAndWait(engines: List<MpvEngine>) {
        val threads = engines.map { engine ->
            Thread({ runCatching { engine.close() } }, "mpv-close").apply { isDaemon = true; start() }
        }
        val end = System.nanoTime() + timeoutMs * 1_000_000
        for (t in threads) {
            val left = (end - System.nanoTime()) / 1_000_000
            if (left > 0) t.join(left)
        }
    }
}
