package com.ipvio.stream.desktop.player

import com.ipvio.stream.desktop.player.live.ArchiveRules
import com.ipvio.stream.BrowserUa
import com.ipvio.stream.DeadLinkLogic
import com.ipvio.stream.DeviceUaLogic
import com.ipvio.stream.HelpLinkLogic
import com.ipvio.stream.LiveRecoverLogic
import com.ipvio.stream.PLAYER_STALLED
import com.ipvio.stream.PlaybackErrorCodes
import com.ipvio.stream.PlaybackTuningLogic
import com.ipvio.stream.PlayerRecoveryLogic
import com.ipvio.stream.PlayerUaLogic
import com.ipvio.stream.QualityLogic
import com.ipvio.stream.StallLogic
import com.ipvio.stream.StreamAccessLogic
import com.ipvio.stream.StreamHeaderLogic
import com.ipvio.stream.TrackLogic
import com.ipvio.stream.isPermanentHttp
import com.ipvio.stream.playbackErrorText
import com.ipvio.stream.desktop.player.subsearch.ExternalSubtitle
import com.ipvio.stream.desktop.player.subsearch.SubSearchRules
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.locks.ReentrantLock

/** What is played. */
data class Title(
    /** Stable id of the channel, movie or series (IPVIO's item id). */
    val id: String,
    val url: String,
    val live: Boolean,
    /** A show from a channel's archive. */
    val archive: Boolean = false,
    val startMs: Long = 0L,
    /** A tag for the log, never a name or address. */
    val logTag: String = "",
    /** The shown name, for "Continue watching". */
    val name: String = "",
    /** The address to remember; differs from [url] where the play address is made on the fly (Stalker portals). */
    val sourceUrl: String = url,
    val season: Int = 0,
    val episode: Int = 0,
)

/** The viewer's settings the playback reads; the same ones PlayerScreen reads on Android. */
data class PlaybackSettings(
    val appVersion: String = "",
    val bufferMode: Int = 0,
    val bufferLearned: Int = 0,
    /** "Automatic retries". */
    val retryLevel: Int = PlaybackTuningLogic.NORMAL,
    /** "Switch source on trouble". */
    val autoFallback: Boolean = true,
    /** "Live TV: other quality on stutter". */
    val liveFallback: Boolean = false,
    val autoNext: Boolean = true,
    val audioLanguage: String = "",
    val audioLanguage2: String = "",
    val subtitleLanguage: String = "",
    val subtitleMode: Int = TrackLogic.SUB_OFF,
    val captions: Boolean = false,
)

/** What the playback needs from the app around it (stores, settings, navigation). */
interface PlaybackHost {
    fun settings(): PlaybackSettings

    /** The shown playlists with their identifier choice and backup servers (PlayerUaHttp.sources on Android). */
    fun sources(): List<PlayerUaLogic.Source>

    /** Other sources of [title]: qualities of a live channel, or of a movie or episode. */
    fun copies(title: Title): List<StreamCopy>

    /** Remembered (audio, subtitle) languages of a title. */
    fun rememberedTracks(id: String): Pair<String?, String?>?

    /** A subtitle kept for this title from an earlier search, added again every time the stream opens. */
    fun savedSubtitle(title: Title): ExternalSubtitle? = null
    fun rememberTracks(id: String, audio: String?, subtitle: String?)

    fun saveProgress(title: Title, positionMs: Long, durationMs: Long)

    /** The title played to its end. */
    fun ended(title: Title)

    /** The address did not work; [permanent] as in IPVIO's dead link rule. */
    fun deadLink(url: String, permanent: Boolean)

    /** The address plays. */
    fun linkWorks(url: String)

    fun log(line: String)

    /** What mpv opens for [address]: the file of a finished download, otherwise [address] itself. */
    fun playAddress(address: String): String = address

    /**
     * Asked for every load: the address of the live buffer (timeshift) mpv reads instead, null = none. [live] false gives a
     * buffer up.
     */
    fun bufferAddress(address: String, live: Boolean): String? = null

    /** The live channel gets no data any more and is opened again. */
    fun bufferLost() {}
}

/**
 * A short message over the picture. [text] is one of IPVIO's UI strings, translated where it is shown. A final error
 * carries the code of its help page.
 */
data class PlayerNotice(val text: String, val final: Boolean = false, val httpStatus: Int = 0, val helpCode: String? = null)

/**
 * One player: opens titles on [engine] and keeps them playing, with IPVIO's rules and the ported ones.
 * The screen calls [tick] every [TICK_MS] and reads the state. All methods may be called from any thread.
 *
 * The app keeps one engine for its whole run and gives it to every playback: ffmpeg's log lines, the only source of the
 * HTTP status, reach only one mpv instance of a process. Without a status an error is retried like a lost connection.
 */
class DesktopPlayback(
    private val engine: MpvEngine,
    private val host: PlaybackHost,
    servers: ServerOrder = ServerOrder.None,
    private val clock: () -> Long = System::currentTimeMillis,
) : AutoCloseable {
    var title: Title? = null
        private set

    /** The address playing now (a backup server or another quality after a switch). */
    var url: String = ""
        private set

    var notice: PlayerNotice? = null
        private set

    /** Waiting for the first picture or for data. */
    var loading = false
        private set

    /** Counts up when the tracks of the open file are known or changed. */
    var tracksVersion = 0
        private set

    var speed = 1.0
        private set

    private var httpStatus = 0

    /** When an error without a status yet is decided, 0 = none waits. */
    private var errorDueAt = 0L
    private var certificateProblem = false
    private var manualTracks = false
    private var tracksKnown = false
    private var readyOnce = false

    /** The picture of the last open is there. */
    private var restarted = false
    private var retries = 0
    private var cutRetries = 0
    private var retryAt = 0L
    private var retryFrom = 0L
    private var lastPosition = 0L
    private var lastDuration = 0L
    private var ended = false
    private var browserTried = ""
    private var deviceTried = ""
    private var stalls = emptyList<Long>()
    private var wasWaiting = false
    private var waitingSince = 0L
    private var watchdogTries = 0
    private var lastSeek = 0L
    private var nextSecond = 0L
    private var nextSave = 0L
    private var unpauseAt = 0L
    private val triedCopies = HashSet<String>()

    private val recovery = MpvLiveRecovery(clock, servers, RecoveryHost())
    private val cushion = MpvLiveCushion(engine) { host.log(it) }
    private val keeper = ProgressKeeper { position, duration ->
        // After a switch to another source that one is remembered, as PlayerScreen does
        title?.let { host.saveProgress(if (url == it.url) it else it.copy(sourceUrl = url), position, duration) }
    }
    private val freeze = MpvFreezeGuard(
        target = ::freezeTarget,
        read = engine::property,
        nudge = ::nudge,
        reload = { recovery.trouble(LiveTrouble.FROZEN) },
        noData = { recovery.trouble(LiveTrouble.NO_DATA) },
        clock = clock,
        log = { host.log(it) },
    )
    private val events: AutoCloseable
    private val lock = ReentrantLock()
    private val pending = ConcurrentLinkedQueue<MpvEvent>()
    private var draining = false

    init {
        MpvSetup.configure(engine).forEach { host.log("mpv refused the option $it") }
        events = engine.events(::received)
    }

    private val liveNow: Boolean get() = title?.let { it.live && !it.archive } == true

    val position: Long get() = locked { lastPosition }
    val duration: Long get() = locked { lastDuration }
    val paused: Boolean get() = engine.property("pause") == "yes"

    val liveStatus: LiveStatus get() = locked { recovery.status }

    /** How far the stream is read ahead, in ms from the start of the title. */
    val buffered: Long get() = engine.property("demuxer-cache-time")?.toDoubleOrNull()?.let { (it * 1000).toLong() } ?: 0L

    /** Size, codecs and quality of the running picture, null before there is one. */
    fun picture(): PictureInfo.Info? = PictureInfo.read(engine)

    private inline fun <T> locked(action: () -> T): T {
        lock.lock()
        try {
            drain()
            return action()
        } finally {
            drain()
            lock.unlock()
        }
    }

    /**
     * mpv's thread must never wait here: the engine holds a lock of its own while it calls, and a call into the engine
     * from [tick] may need that lock. An event that finds the playback busy is handled by the thread that has it.
     */
    private fun received(event: MpvEvent) {
        pending.add(event)
        if (lock.isHeldByCurrentThread || !lock.tryLock()) return
        try {
            drain()
        } finally {
            lock.unlock()
        }
    }

    private fun drain() {
        // Not inside another call of this thread: an event that a load sends at once waits until the load is done
        if (lock.holdCount > 1 || draining) return
        draining = true
        try {
            while (true) onEvent(pending.poll() ?: break)
        } finally {
            draining = false
        }
    }

    /** Opens another title. The one before is saved first. */
    fun open(next: Title) = locked { openTitle(next) }

    private fun openTitle(next: Title) {
        saveNow()
        title = next
        notice = null
        retries = 0
        cutRetries = 0
        retryAt = 0
        ended = false
        browserTried = ""
        deviceTried = ""
        stalls = emptyList()
        readyOnce = false
        manualTracks = host.rememberedTracks(next.id) != null
        watchdogTries = 0
        triedCopies.clear()
        speed = 1.0
        lastPosition = next.startMs
        lastDuration = 0
        freeze.stop()
        load(next.url, next.startMs)
        if (liveNow) recovery.watch(next.url) else recovery.stop()
    }

    private fun load(address: String, startMs: Long) {
        val now = title ?: return
        val settings = host.settings()
        url = address
        httpStatus = 0
        errorDueAt = 0
        certificateProblem = false
        tracksKnown = false
        restarted = false
        loading = true
        wasWaiting = false
        waitingSince = 0
        unpauseAt = 0
        val open = host.bufferAddress(address, liveNow) ?: host.playAddress(address)
        val request = MpvSetup.request(open, host.sources(), settings.appVersion)
        MpvSetup.setStartReserve(engine, if (liveNow) MpvSetup.startReserveMs(settings.bufferMode, settings.bufferLearned) else 0)
        keeper.open(address, resumable = !now.live && !now.archive)
        val plan = MpvTracks.subtitlePlan(host.rememberedTracks(now.id), settings.subtitleMode, settings.subtitleLanguage)
        val audio = audioPreferences(now)
        val options = buildMap {
            if (audio.isNotEmpty()) put("alang", audio.joinToString(","))
            put("sid", if (plan.on) "auto" else "no")
            if (plan.on && plan.language.isNotBlank()) put("slang", plan.language)
            putAll(ArchiveRules.options(now.archive, startMs))
        }
        MpvSetup.open(engine, request, startMs, options)
        cushion.start(MpvLiveCushion.wanted(liveNow, settings.bufferMode, settings.bufferLearned))
        if (speed != 1.0 && !now.live) engine.setProperty("speed", speed.toString())
    }

    private fun audioPreferences(now: Title): List<String> {
        val settings = host.settings()
        return TrackLogic.audioPrefs(settings.audioLanguage, settings.audioLanguage2, host.rememberedTracks(now.id)?.first)
    }

    private fun onEvent(event: MpvEvent) {
        val now = title ?: return
        when (event) {
            is MpvEvent.Log -> {
                val status = MpvErrorLogic.httpStatus(event)
                if (status > 0) httpStatus = status
                if (MpvErrorLogic.isCertificateProblem(event)) certificateProblem = true
            }
            MpvEvent.FileLoaded -> {
                tracksKnown = true
                applyTracks(now)
                addSavedSubtitle(now)
                tracksVersion++
            }
            MpvEvent.PlaybackRestart -> {
                loading = false
                restarted = true
                if (!readyOnce) {
                    readyOnce = true
                    host.linkWorks(url)
                }
                keeper.started()
                if (!liveNow) {
                    notice = null
                    retries = 0
                }
            }
            is MpvEvent.EndFile -> when (event.reason) {
                EndReason.EOF -> onEnd(now)
                // mpv's log lines come on a thread of their own: the one with the HTTP status may still be on the way
                EndReason.ERROR -> if (httpStatus > 0) onError(now) else {
                    loading = true
                    errorDueAt = clock() + LOG_WAIT_MS
                }
                else -> {}
            }
        }
    }

    private fun onEnd(now: Title) {
        loading = false
        if (liveNow) {
            recovery.ended()
            showLiveStatus()
            return
        }
        if (!now.live && VodRules.wasCut(lastPosition, lastDuration, cutRetries)) {
            cutRetries++
            retryFrom = lastPosition
            retryAt = clock() + VodRules.CUT_WAIT_MS
            loading = true
            host.log("DesktopPlayer: stream cut at ${lastPosition / 1000} s of ${lastDuration / 1000} s, resuming (try $cutRetries)")
            return
        }
        finish(now)
    }

    private fun finish(now: Title) {
        if (ended) return
        ended = true
        keeper.update(if (lastDuration > 0) lastDuration else lastPosition, lastDuration)
        host.ended(now)
    }

    private fun onError(now: Title) {
        loading = false
        val status = httpStatus
        // A certificate does not get better by trying again: another source, or the message
        if (certificateProblem) {
            if (switchCopy("Quelle gestört", sameFirst = true)) return
            recovery.stop()
            fail(now, status)
            return
        }
        if (liveNow) {
            recovery.failed(status)
            showLiveStatus()
            return
        }
        val settings = host.settings()
        if (tryOtherAgent(url, status)) {
            retryFrom = lastPosition
            retryAt = clock() + MpvLiveRecovery.BROWSER_WAIT_MS
            loading = true
            return
        }
        val maxTries = PlaybackTuningLogic.errorRetries(settings.retryLevel, false)
        if (retries < maxTries && !isPermanentHttp(status) && !certificateProblem) {
            retries++
            notice = PlayerNotice(
                if (status > 0) "Serverfehler ($status) – neuer Versuch ($retries)"
                else "Verbindung unterbrochen – neuer Versuch ($retries/$maxTries)",
                httpStatus = status,
            )
            retryFrom = lastPosition
            retryAt = clock() + LiveRecoverLogic.retryDelayMs(false, retries, 0)
            loading = true
            return
        }
        if (switchCopy("Quelle gestört", sameFirst = true)) return
        fail(now, status)
    }

    /** A 403 gets one more request with another identifier; true when that try was set up now. */
    private fun tryOtherAgent(address: String, status: Int): Boolean = tryBrowserAgent(address, status) || tryDeviceAgent(address, status)

    /**
     * T-508: some providers refuse the VLC identifier for streams and accept Android's own. The Android app repeats a refused
     * request on the provider's host with the device's identifier; there is none on Windows, so one of the same form is sent.
     * When the repeat works, [BrowserUa] keeps it for the host until the app ends.
     */
    private fun tryDeviceAgent(address: String, status: Int): Boolean {
        val (clean, headers) = StreamHeaderLogic.split(address)
        val streamHost = PlayerUaLogic.hostOf(clean) ?: return false
        if (deviceTried == address) {
            // Refused with both: the identifier is not the reason
            if (status == 403 && BrowserUa.get(streamHost) == ANDROID_UA) {
                BrowserUa.clear(streamHost)
                DeviceUaLogic.refused(streamHost, clock())
            }
            return false
        }
        val own = headers.containsKey("User-Agent")
        if (!DeviceUaLogic.shouldTry(status, streamHost, streamHost, own, host.sources(), clock())) return false
        deviceTried = address
        BrowserUa.set(streamHost, ANDROID_UA)
        host.log("HTTP 403 on the provider's host: one retry with Android's identifier")
        return true
    }

    /** IPVIO's rule for a 403 of a host that is not the provider's: one try with a browser User-Agent. */
    private fun tryBrowserAgent(address: String, status: Int): Boolean {
        val (clean, headers) = StreamHeaderLogic.split(address)
        val streamHost = PlayerUaLogic.hostOf(clean) ?: return false
        val provider = StreamAccessLogic.isProviderHost(clean, host.sources())
        if (!StreamAccessLogic.shouldBrowserRetry(status, provider, headers.containsKey("User-Agent"), streamHost, browserTried == address)) return false
        browserTried = address
        BrowserUa.set(streamHost, StreamAccessLogic.BROWSER_UA)
        host.log("HTTP 403 on a third-party host: one retry with a browser User-Agent")
        return true
    }

    private fun providerHost(address: String): Boolean = StreamAccessLogic.isProviderHost(StreamHeaderLogic.split(address).first, host.sources())

    /** The final error text of IPVIO, and the dead link rule. */
    private fun fail(now: Title, status: Int) {
        if (status == 403 && browserTried == url) BrowserUa.clear(PlayerUaLogic.hostOf(StreamHeaderLogic.clean(url)))
        if (!now.archive && DeadLinkLogic.counts(status, decoderProblem = false, online = true)) host.deadLink(url, DeadLinkLogic.permanent(status))
        val code = if (status == 0) PlaybackErrorCodes.IO_NETWORK_CONNECTION_FAILED else 0
        val thirdParty = !providerHost(url)
        notice = PlayerNotice(
            ArchiveRules.errorText(now.archive) ?: playbackErrorText(code, status, now.live, certificateProblem, thirdParty), final = true, httpStatus = status,
            helpCode = HelpLinkLogic.playerCode(code, status, certificateProblem, thirdParty),
        )
        loading = false
    }

    /** IPVIO's "other source": on an error one of the same quality first, on stutter the next smaller one. */
    private fun switchCopy(reason: String, sameFirst: Boolean): Boolean {
        val now = title ?: return false
        val settings = host.settings()
        if (!PlaybackTuningLogic.mayFallback(settings.autoFallback, settings.liveFallback, now.live, now.archive)) return false
        val copies = host.copies(now)
        if (copies.size < 2) return false
        triedCopies.add(url)
        val current = copies.indexOfFirst { it.url == url }.coerceAtLeast(0)
        val tried = copies.indices.filter { copies[it].url in triedCopies }.toSet()
        val next = QualityLogic.fallback(copies.map { it.quality }, current, tried, sameFirst) ?: return false
        stalls = emptyList()
        retries = 0
        retryAt = 0
        notice = PlayerNotice(reason + " – wechsle auf " + (copies[next].quality ?: "andere Quelle"))
        val from = if (liveNow) 0L else lastPosition
        load(copies[next].url, from)
        if (liveNow) recovery.watch(copies[next].url)
        return true
    }

    /** The screen calls this every [TICK_MS]. */
    fun tick() = locked { step() }

    private fun step() {
        val now = title ?: return
        val time = clock()
        if (unpauseAt > 0 && time >= unpauseAt) {
            unpauseAt = 0
            engine.setProperty("pause", "no")
        }
        if (errorDueAt > 0) {
            if (time < errorDueAt) return
            errorDueAt = 0
            onError(now)
        }
        val secondsPosition = engine.property("time-pos")?.toDoubleOrNull()
        // While a new try loads mpv has no position: the old one stays for the resume
        if (secondsPosition != null && retryAt == 0L) lastPosition = (secondsPosition * 1000).toLong()
        engine.property("duration")?.toDoubleOrNull()?.let { lastDuration = (it * 1000).toLong() }

        if (liveNow) {
            recovery.tick()
            showLiveStatus()
        } else if (retryAt > 0) {
            if (time >= retryAt) {
                retryAt = 0
                load(url, retryFrom)
            }
            return
        } else {
            checkVodStall(time)
        }
        val waiting = engine.property("paused-for-cache") == "yes"
        checkStutter(time, waiting)

        if (time >= nextSecond) {
            nextSecond = time + 1_000
            if (liveNow) freeze.tick()
            cushion.tick()
        }
        if (time >= nextSave) {
            nextSave = time + ProgressKeeper.TICK_MS
            keeper.update(lastPosition, lastDuration, fromTick = true)
        }
        if (!now.live && !now.archive && readyOnce && VodRules.nearEnd(lastPosition, lastDuration, !paused)) finish(now)
    }

    /** A movie that waits for data for 30 s is opened again, as often as "Automatic retries" allows. */
    private fun checkVodStall(time: Long) {
        if (paused) {
            waitingSince = 0
            return
        }
        if (!loading && engine.property("paused-for-cache") != "yes") {
            waitingSince = 0
            // Data after all (or a reconnect that worked): the picture goes on and the count starts again, as on Android
            watchdogTries = 0
            if (notice?.text == PLAYER_STALLED) notice = null
            return
        }
        if (waitingSince == 0L) {
            waitingSince = time
            return
        }
        if (notice?.final == true) return
        val max = PlaybackTuningLogic.watchdogTries(host.settings().retryLevel)
        when (PlayerRecoveryLogic.onStall(false, time - waitingSince, watchdogTries, max)) {
            PlayerRecoveryLogic.Stall.WAIT -> return
            // T-489: nothing more happens by itself: the message stays and the screen offers its buttons
            PlayerRecoveryLogic.Stall.GIVE_UP -> {
                host.log("DesktopPlayer: stalled, no data after $watchdogTries reconnects")
                notice = PlayerNotice(PLAYER_STALLED, final = true)
                return
            }
            PlayerRecoveryLogic.Stall.RECONNECT -> {}
        }
        watchdogTries++
        notice = PlayerNotice("Verbindung hängt – neuer Versuch ($watchdogTries/$max)")
        load(url, lastPosition)
    }

    /** Three waits within two minutes: IPVIO changes to another source. */
    private fun checkStutter(time: Long, waiting: Boolean) {
        val started = waiting && !wasWaiting
        wasWaiting = waiting
        if (!started || !readyOnce || paused || time - lastSeek <= SEEK_QUIET_MS) return
        stalls = StallLogic.add(stalls, time)
        if (StallLogic.tooMany(stalls, time) && !switchCopy("Ruckelt", sameFirst = false)) stalls = emptyList()
    }

    private fun showLiveStatus() {
        val now = title ?: return
        val status = recovery.status
        // A new try has its picture: the message goes, although the recovery still waits to see it move
        if (restarted && !recovery.retryPending && status !is LiveStatus.Failed) {
            if (notice?.final != true) notice = null
            loading = false
            return
        }
        when (status) {
            LiveStatus.Fine -> if (notice?.final != true && !loading) notice = null
            is LiveStatus.Reconnecting -> {
                loading = true
                notice = if (!status.showMessage) null else PlayerNotice(
                    when {
                        status.httpStatus > 0 -> "Serverfehler (${status.httpStatus}) – neuer Versuch (${status.attempt})"
                        status.trouble == LiveTrouble.ENDED -> "Stream beendet – verbinde neu …"
                        status.trouble == LiveTrouble.STALLED -> "Verbindung hängt – neuer Versuch (${status.attempt})"
                        else -> "Verbindung unterbrochen – neuer Versuch (${status.attempt})"
                    },
                    httpStatus = status.httpStatus,
                )
            }
            is LiveStatus.BackupServer, is LiveStatus.OtherCopy -> loading = true
            is LiveStatus.Failed -> if (notice?.final != true) fail(now, status.httpStatus)
        }
    }

    private fun freezeTarget(): FreezeTarget? {
        val now = title ?: return null
        if (!liveNow || recovery.recovering || recovery.status is LiveStatus.Failed) return null
        return FreezeTarget(
            key = "${recovery.opens}",
            label = now.logTag,
            playing = !paused,
            waiting = engine.property("paused-for-cache") == "yes",
        )
    }

    private fun nudge() {
        engine.setProperty("pause", "yes")
        unpauseAt = clock() + NUDGE_MS
    }

    // ---------------------------------------------------------------- Controls

    fun togglePlay() = locked { flipPause() }

    private fun flipPause() {
        unpauseAt = 0
        val pause = !paused
        engine.setProperty("pause", if (pause) "yes" else "no")
        if (pause) saveNow()
    }

    /** Jumps to [positionMs] in a movie, an episode or an archive show. */
    fun seekTo(positionMs: Long) = locked { jumpTo(positionMs) }

    private fun jumpTo(positionMs: Long) {
        if (liveNow) return
        var target = positionMs.coerceAtLeast(0)
        if (lastDuration > 0) target = target.coerceAtMost((lastDuration - 1_000).coerceAtLeast(0))
        lastSeek = clock()
        lastPosition = target
        ended = false
        engine.command("seek", MpvSetup.secondsText(target), "absolute+exact")
    }

    /** Live TV with a buffer: opens the running channel again, at the place of the buffer the host chose. */
    fun reopenBuffered() = locked {
        if (liveNow && url.isNotEmpty()) {
            notice = null
            lastPosition = 0
            lastSeek = clock()
            load(url, 0L)
            recovery.watch(url)
        }
    }

    fun setSpeed(value: Double) = locked { changeSpeed(value) }

    private fun changeSpeed(value: Double) {
        if (liveNow) return
        speed = value
        engine.setProperty("speed", value.toString())
    }

    fun setAspect(mode: Int) = locked { AspectOptions.apply(engine, mode) }

    /** IPVIO's sync offsets in ms: positive = subtitles later, or the sound later than the picture. mpv counts the same way. */
    fun setDelays(subtitleMs: Int, audioMs: Int) = locked {
        engine.setProperty("sub-delay", (subtitleMs / 1000.0).toString())
        engine.setProperty("audio-delay", (audioMs / 1000.0).toString())
    }

    fun setSubtitleStyle(style: SubtitleStyle) = locked { style.properties().forEach { engine.setProperty(it.first, it.second) } }

    fun tracks(): List<MpvTrack> = MpvTracks.read(engine)

    /** A subtitle file from outside the stream, shown at once. */
    fun addSubtitle(path: String, language: String, label: String): Boolean = locked {
        val added = engine.command("sub-add", path, "select", label, language)
        if (added) {
            manualTracks = true
            tracksVersion++
        }
        added
    }

    /** mpv's own volume: the system volume of the PC stays as it is. */
    fun volumeStep(direction: Int) = locked { engine.command("add", "volume", (direction * VOLUME_STEP).toString()) }

    fun toggleMute() = locked { engine.command("cycle", "mute") }

    /** A choice in the track menu: applied and remembered for this title. [track] null = subtitles off. */
    fun chooseTrack(type: String, track: MpvTrack?) = locked { choose(type, track) }

    private fun choose(type: String, track: MpvTrack?) {
        val now = title ?: return
        MpvTracks.select(engine, type, track)
        manualTracks = true
        // Built from the choice itself: mpv reports the new selection a moment later
        val playing = MpvTracks.read(engine)
        val audio = if (type == MpvTracks.AUDIO) track?.language else MpvTracks.selectedAudioLanguage(playing)
        val sub = if (type == MpvTracks.SUB) track?.language else playing.firstOrNull { it.type == MpvTracks.SUB && it.selected }?.language
        host.rememberTracks(now.id, audio, sub)
        tracksVersion++
    }

    private fun applyTracks(now: Title) {
        val settings = host.settings()
        val tracks = MpvTracks.read(engine)
        val audio = MpvTracks.pickAudio(tracks, audioPreferences(now))
        if (audio != null && !audio.selected) MpvTracks.select(engine, MpvTracks.AUDIO, audio)

        val remembered = host.rememberedTracks(now.id)
        val plan = MpvTracks.subtitlePlan(remembered, settings.subtitleMode, settings.subtitleLanguage)
        var on = plan.on
        if (TrackLogic.autoSubsMayDecide(settings.subtitleMode, manualTracks, now.live, tracksKnown)) {
            val language = audio?.language ?: MpvTracks.selectedAudioLanguage(tracks)
            on = TrackLogic.subsWanted(settings.subtitleMode, language, settings.subtitleLanguage, settings.audioLanguage)
        }
        val subtitle = if (on) MpvTracks.pickSubtitle(tracks, plan.language, settings.captions) else null
        MpvTracks.select(engine, MpvTracks.SUB, subtitle)
    }

    /** After [applyTracks]: the kept subtitle goes on top unless subtitles are off for this title. */
    private fun addSavedSubtitle(now: Title) {
        if (now.live) return
        val sub = host.savedSubtitle(now) ?: return
        val select = SubSearchRules.switchOn(host.rememberedTracks(now.id))
        engine.command("sub-add", sub.path, if (select) "select" else "auto", sub.label, sub.language)
    }

    private fun saveNow() {
        keeper.update(lastPosition, lastDuration)
    }

    /** Saves and leaves the engine open (the owner of the engine closes it). */
    override fun close() = locked { shutDown() }

    /** Stops what plays, for a title with nothing to open: the stream before must not go on under its name (T-489). */
    fun halt() = locked {
        if (title == null) return@locked
        saveNow()
        title = null
        recovery.stop()
        freeze.stop()
        notice = null
        loading = false
        engine.command("stop")
    }

    private fun shutDown() {
        if (title == null) return
        saveNow()
        title = null
        recovery.stop()
        freeze.stop()
        events.close()
        engine.command("stop")
    }

    private inner class RecoveryHost : MpvLiveRecovery.Host {
        override fun reopen(url: String) {
            host.bufferLost()
            load(url, 0L)
        }

        override fun cachedBytes(): Long? = MpvFreezeGuard.cacheForwardBytes(engine.property("demuxer-cache-state"))

        override fun position(): Double? = engine.property("time-pos")?.toDoubleOrNull()

        override fun waiting(): Boolean = engine.property("paused-for-cache") == "yes"

        override fun paused(): Boolean = this@DesktopPlayback.paused

        override fun maxTries(): Int = PlaybackTuningLogic.errorRetries(host.settings().retryLevel, true)

        override fun copies(): List<StreamCopy> {
            val now = title ?: return emptyList()
            val settings = host.settings()
            if (!PlaybackTuningLogic.mayFallback(settings.autoFallback, settings.liveFallback, live = true, archive = false)) return emptyList()
            return host.copies(now)
        }

        override fun providerHost(url: String): Boolean = this@DesktopPlayback.providerHost(url)

        override fun browserRetry(url: String, status: Int): Boolean = tryOtherAgent(url, status)

        override fun log(line: String) = host.log(line)
    }

    companion object {
        const val TICK_MS = 500L

        const val VOLUME_STEP = 5

        /** What Android sends on its own, in the general form of it. Not tried against a provider that refuses VLC. */
        const val ANDROID_UA = "Dalvik/2.1.0 (Linux; U; Android 14)"

        /** How long an error waits for the log line that names the HTTP status. */
        const val LOG_WAIT_MS = 300L

        /** How long the pause of the freeze guard's pause and play lasts. */
        const val NUDGE_MS = 200L

        /** Waiting for data right after a jump is not stutter. */
        const val SEEK_QUIET_MS = 4_000L
    }
}
