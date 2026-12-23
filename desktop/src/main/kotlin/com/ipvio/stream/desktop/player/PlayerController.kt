package com.ipvio.stream.desktop.player

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.ipvio.stream.AppNav
import com.ipvio.stream.AppSettings
import com.ipvio.stream.ASPECTS
import com.ipvio.stream.ArchiveRef
import com.ipvio.stream.BuildConfig
import com.ipvio.stream.Catchup
import com.ipvio.stream.CatchupLogic
import com.ipvio.stream.CatchupSeekLogic
import com.ipvio.stream.ChannelLists
import com.ipvio.stream.ColourKeyLogic
import com.ipvio.stream.DeadLinks
import com.ipvio.stream.DesktopRecording
import com.ipvio.stream.DetailReturn
import com.ipvio.stream.Diag
import com.ipvio.stream.DownloadStore
import com.ipvio.stream.Entry
import com.ipvio.stream.EpProgress
import com.ipvio.stream.Episode
import com.ipvio.stream.Epg
import com.ipvio.stream.EpgEntry
import com.ipvio.stream.EpgFull
import com.ipvio.stream.FAV_CAT
import com.ipvio.stream.General
import com.ipvio.stream.History
import com.ipvio.stream.HostFailover
import com.ipvio.stream.Item
import com.ipvio.stream.Kind
import com.ipvio.stream.Lang
import com.ipvio.stream.Library
import com.ipvio.stream.LiveBundleLogic
import com.ipvio.stream.LiveSettings
import com.ipvio.stream.PIcon
import com.ipvio.stream.Panel
import com.ipvio.stream.PlayReq
import com.ipvio.stream.PlayerRecoveryLogic
import com.ipvio.stream.PlaybackPrefs
import com.ipvio.stream.PlaybackSummaryLogic
import com.ipvio.stream.PlayerUaHttp
import com.ipvio.stream.PlayerUaLogic
import com.ipvio.stream.Recorder
import com.ipvio.stream.SLEEP_MIN
import com.ipvio.stream.SPEEDS
import com.ipvio.stream.Seg
import com.ipvio.stream.TrackLogic
import com.ipvio.stream.TrackMemory
import com.ipvio.stream.Variant
import com.ipvio.stream.VariantPref
import com.ipvio.stream.WatchStore
import com.ipvio.stream.ZapContext
import com.ipvio.stream.dayLabel
import com.ipvio.stream.hhmm
import com.ipvio.stream.pickVariant
import com.ipvio.stream.desktop.player.multi.DualState
import com.ipvio.stream.desktop.player.subsearch.keptSubtitle
import com.ipvio.stream.desktop.player.live.Timeshift
import java.io.File
import javax.swing.SwingUtilities

/** IPVIO's backup servers of a playlist, for the live recovery. */
object HostFailoverOrder : ServerOrder {
    override fun candidates(url: String): List<String> = HostFailover.candidates(url)
    override fun markWorking(url: String) = HostFailover.markWorking(url)
    override fun markFailed(url: String) = HostFailover.markFailed(url)
}

/** A short confirmation in the middle of the picture. */
internal data class ScreenFlash(val icon: PIcon?, val text: String?)

private fun onUiThread(action: () -> Unit) {
    if (SwingUtilities.isEventDispatchThread()) action() else SwingUtilities.invokeLater(action)
}

/**
 * The state and the actions of the Windows player screen, as PlayerScreen keeps them on Android, without any drawing.
 * The screen calls [tick] about every [SCREEN_TICK_MS]; everything here runs on the UI thread.
 */
internal class PlayerController(
    private val ctx: Context,
    engine: MpvEngine,
    req: PlayReq,
    zapList: List<Item>,
    val liveAll: List<Item>,
    private val seriesItem: Item?,
    private val onLeave: () -> Unit,
    private val clock: () -> Long = System::currentTimeMillis,
    private val ui: (() -> Unit) -> Unit = ::onUiThread,
    servers: ServerOrder = HostFailoverOrder,
) : PlaybackHost, AutoCloseable {
    var cur by mutableStateOf(req)
        private set
    var zapSrc by mutableStateOf(zapList)
        private set

    /** Counts up for every new request, so the screen opens it (also the same address again). */
    var request by mutableIntStateOf(1)
        private set

    var controls by mutableStateOf(true)
    var focusSeek by mutableStateOf(false)
    var panel by mutableStateOf(Panel.NONE)
        private set
    var panelParent by mutableStateOf(Panel.NONE)
        private set
    private var panelGrand = Panel.NONE

    /** The key of the control bar that gets the focus again after its menu closed. */
    var lastPanel by mutableStateOf(Panel.NONE)
        private set
    var menuSel by mutableIntStateOf(0)
    var showChannels by mutableStateOf(false)

    /** Dual view (W5b). */
    internal val dual = DualState()
    var showCats by mutableStateOf(false)
    var showGuide by mutableStateOf(false)
    var inHeader by mutableStateOf(false)
    var focusedCh by mutableStateOf<Item?>(null)

    /** Started from an own channel list or the favorites: that selection; otherwise the channel's category. */
    var chanCat by mutableStateOf(
        ZapContext.key?.takeIf { k -> (k == FAV_CAT || ChannelLists.byKey(k) != null) && zapList.any { it.id == req.itemId } }
            ?: liveAll.firstOrNull { it.id == req.itemId }?.group ?: "ALL"
    )
    private var playCat = chanCat

    var digits by mutableStateOf("")
        private set
    var lastChannelId by mutableStateOf<String?>(null)
        private set
    var flash by mutableStateOf<ScreenFlash?>(null)
        private set

    /** A short message at the top (source switched, note of the page that started the player). */
    var note by mutableStateOf(req.note)
        private set

    /** The message of the playback: a retry or the final error. */
    var message by mutableStateOf<PlayerNotice?>(null)
        private set
    var loading by mutableStateOf(true)
        private set
    var paused by mutableStateOf(false)
        private set
    var pos by mutableLongStateOf(0L)
        private set
    var dur by mutableLongStateOf(0L)
        private set
    var buffered by mutableLongStateOf(0L)
        private set
    var behindSec by mutableLongStateOf(0L)
        private set
    var tracksVersion by mutableIntStateOf(0)
        private set
    var picture by mutableStateOf<PictureInfo.Info?>(null)
        private set

    /** The line about the picture is shown for some seconds. */
    var infoShown by mutableStateOf(false)
        private set
    var speedIndex by mutableIntStateOf(2)
        private set
    var sleepIndex by mutableIntStateOf(0)
        private set
    var aspect by mutableIntStateOf(General.defaultAspect)
        private set
    var banner by mutableStateOf(false)
        private set
    var miniBar by mutableStateOf(false)
        private set
    var nextDismissed by mutableStateOf(false)
        private set
    var segs by mutableStateOf<List<Seg>>(emptyList())
    var segShown by mutableStateOf(false)
        private set
    var seekTarget by mutableLongStateOf(-1L)
        private set
    var seekStart by mutableLongStateOf(0L)
        private set
    var seekLevel by mutableIntStateOf(0)
        private set

    /** The schedule of the channel whose archive show is playing. */
    var archiveShows by mutableStateOf<List<EpgEntry>>(emptyList())
    var epg by mutableStateOf<List<EpgEntry>>(emptyList())

    /** The portal gave no play address. */
    var noAddress by mutableStateOf(false)
        private set

    private val scrub = SeekScrub(clock)
    private val autoHide = ControlsAutoHide(clock) { AppSettings.hideSec * 1000L }

    private var sleepAt = 0L
    private var lastInteraction = clock()
    private var nextPlaybackTick = 0L
    private var nextSecond = 0L
    private var flashUntil = 0L
    private var noteUntil = if (req.note != null) clock() + NOTE_MS else 0L
    private var infoUntil = 0L
    private var infoFor = ""
    private var bannerUntil = 0L
    private var miniUntil = 0L
    private var digitsUntil = 0L
    private var segUntil = 0L
    private var segSeen: Seg? = null

    /** Series: the episodes in order, for previous, next and the episode menu. */
    val episodes: List<Episode> =
        if (seriesItem != null && seriesItem.kind == Kind.SERIES) seriesItem.episodes.sortedWith(compareBy({ it.season }, { it.num })) else emptyList()

    // Pause and rewind of live TV; a running recording shares its buffer
    private val timeshift = Timeshift(ctx) { DesktopRecording.relayFor(it) != null }

    /** The live picture runs through the buffer: the keys to wind it are shown. */
    var shiftable by mutableStateOf(false)
        private set

    // Declared after everything the host methods read: the playback calls them from its constructor on
    val playback = DesktopPlayback(engine, this, servers, clock)

    val currentItem: Item? get() = liveAll.firstOrNull { it.id == cur.itemId } ?: zapSrc.firstOrNull { it.id == cur.itemId }
    val channelNumber: Int get() = zapSrc.indexOfFirst { it.id == cur.itemId } + 1
    val episodeIndex: Int get() = if (cur.live) -1 else episodes.indexOfFirst { it.season == cur.season && it.num == cur.episode }
    val hasPrevious: Boolean get() = episodeIndex > 0
    val hasNext: Boolean get() = episodeIndex >= 0 && episodeIndex < episodes.lastIndex
    val isLiveNow: Boolean get() = cur.live && cur.archive == null
    val seekStepMs: Long get() = AppSettings.seekStep * 1000L
    val showNextCard: Boolean get() = hasNext && !cur.live && dur > 0 && dur - pos < VodRules.NEXT_CARD_MS && !nextDismissed
    val activeSegment: Seg? get() = segs.firstOrNull { pos >= it.start && pos < it.end - 1000 }

    val previousShow: EpgEntry? get() = neighbourShow(-1)
    val nextShow: EpgEntry? get() = neighbourShow(1)

    private fun neighbourShow(direction: Int): EpgEntry? = cur.archive?.let { a ->
        CatchupLogic.neighbour(archiveShows, a.prog.start, direction)?.takeIf { Catchup.canPlay(currentItem, it, clock() / 1000) }
    }

    // ---------------------------------------------------------------- Opening

    /** Plays [cur] under [address] (the request's own address, or the one the portal gave). */
    fun open(address: String) {
        val now = cur
        noAddress = false
        playback.open(
            Title(
                now.itemId, address, now.live, now.archive != null, now.startMs, PlaybackSummaryLogic.tagOf(now.itemId),
                now.title, now.url, now.season, now.episode,
            )
        )
        playback.setAspect(aspect)
        if (now.live && now.archive == null) DesktopRecording.otherRunningNotice(now.itemId)?.let {
            note = it
            noteUntil = clock() + NOTE_MS
        }
        if (speedIndex != 2 && !now.live) playback.setSpeed(SPEEDS[speedIndex].toDouble())
        sync()
    }

    fun portalGaveNoAddress() {
        playback.halt()
        timeshift.stop()
        noAddress = true
        loading = false
    }

    // ---------------------------------------------------------------- Stuck for good (T-489, PlayerRecoveryLogic)

    /** Nothing more happens by itself: a final message, or no address at all. */
    val stuck: Boolean get() = noAddress || message?.final == true

    fun stuckChoices(): List<PlayerRecoveryLogic.Choice> =
        PlayerRecoveryLogic.choices(cur.live, sourceChoices().size, zapSrc.any { it.id == lastChannelId })

    fun choose(choice: PlayerRecoveryLogic.Choice) {
        when (choice) {
            PlayerRecoveryLogic.Choice.RETRY -> tryAgain()
            PlayerRecoveryLogic.Choice.SOURCE -> openPanel(Panel.QUALITY)
            PlayerRecoveryLogic.Choice.PREVIOUS_CHANNEL -> lastChannel()
            PlayerRecoveryLogic.Choice.BACK -> back()
        }
    }

    /** "Try again": opens the title anew at the same place (a portal address is fetched again). */
    fun tryAgain() {
        val at = PlayerRecoveryLogic.retryAt(cur.live, playback.position, cur.startMs)
        playback.halt()
        // A buffer that got nothing is built anew, as on Android
        timeshift.stop()
        play(cur.copy(startMs = at, note = null))
    }

    private fun play(next: PlayReq) {
        cur = next
        request++
        epg = emptyList()
        archiveShows = emptyList()
        segs = emptyList()
        segSeen = null
        segShown = false
        picture = null
        infoFor = ""
        infoShown = false
        nextDismissed = false
        message = null
        noAddress = false
        loading = true
        pos = 0
        dur = 0
        buffered = 0
        behindSec = 0
        scrub.cancel()
        syncSeek()
    }

    // ---------------------------------------------------------------- Live: recording (the record button, as on Android)

    val canRecord: Boolean get() = cur.live && cur.archive == null && DesktopRecording.canRecord(playback.url.ifEmpty { cur.url })

    /** Recordings seen running, to tell when one breaks off because the drive is full. */
    private var runningRecordings = emptyList<Recorder.Rec>()

    fun toggleRecording() {
        val channel = currentItem ?: return flashText("Sender unbekannt")
        val outcome = DesktopRecording.toggle(ctx, channel, playback.url.ifEmpty { cur.url }, Epg.current(epg))
        runningRecordings = Recorder.active.filter { it.running }
        // Opened anew: while recording, the player and the recording share one connection to the provider. A picture that
        // already runs through the buffer shares it as it is
        if (outcome.reload && !(timeshift.active && LiveSettings.timeshift)) reload()
        flashText(outcome.message)
    }

    private fun watchRecordings() {
        if (runningRecordings.any(DesktopRecording::endedForSpace)) flashText("Zu wenig freier Speicher")
        runningRecordings = Recorder.active.filter { it.running }
    }

    // ---------------------------------------------------------------- Live: pause and rewind (timeshift)

    /** A jump by the seek step inside the buffer, as PlayerScreen's keys of the live bar. */
    fun shift(direction: Int) {
        if (!timeshift.seekBy(direction * seekStepMs)) return
        playback.reopenBuffered()
        sync()
        showFlash(if (direction < 0) PIcon.Replay else PIcon.Forward, (if (direction < 0) "−" else "+") + seekStepMs / 1000 + " s")
    }

    /** "Back to live": from the buffer, or by opening the channel again. */
    fun goLive() {
        if (timeshift.goLive()) {
            playback.reopenBuffered()
            behindSec = 0
            sync()
        } else reload()
    }

    // ---------------------------------------------------------------- Live: channels

    /** Turns the second picture and the main one around. */
    fun swapSecond() {
        val other = dual.second ?: return
        val main = currentItem ?: return
        dual.second = main
        closeAllPanels()
        switchTo(other, zapSrc)
    }

    /** "Second picture" without one: the channel list opens and the picked channel becomes it. */
    fun chooseSecond() {
        closeAllPanels()
        controls = false
        dual.pick = true
        openChannels()
    }

    fun openChannels() {
        focusedCh = currentItem
        showCats = false
        chanCat = playCat
        showChannels = true
        interacted()
    }

    fun switchTo(item: Item, source: List<Item>) {
        if ((cur.live || cur.archive != null) && cur.itemId != item.id) lastChannelId = cur.itemId
        History.add(ctx, item.id)
        play(PlayReq(item.title, item.url, item.id, true, 0L))
        zapSrc = source
        showChannels = false
        showCats = false
        showGuide = false
        controls = false
        showBanner()
    }

    /** A channel picked in the channel list. */
    fun pickFromList(item: Item, source: List<Item>) {
        playCat = chanCat
        if (dual.take(item)) {
            showChannels = false
            showCats = false
        } else switchTo(item, source)
    }

    fun zap(step: Int) {
        if (zapSrc.size < 2) return
        val i = zapSrc.indexOfFirst { it.id == cur.itemId }.coerceAtLeast(0)
        switchTo(zapSrc[(i + step + zapSrc.size) % zapSrc.size], zapSrc)
    }

    fun lastChannel() {
        val item = zapSrc.firstOrNull { it.id == lastChannelId } ?: return
        switchTo(item, zapSrc)
    }

    fun typeDigit(digit: Int) {
        if (digits.length < 4) digits += digit
        digitsUntil = clock() + DIGITS_MS
    }

    fun commitDigits() {
        val n = digits.toIntOrNull() ?: 0
        digits = ""
        if (n in 1..zapSrc.size) switchTo(zapSrc[n - 1], zapSrc) else if (n > 0) showFlash(null, "Kein Kanal mit dieser Nummer")
    }

    // ---------------------------------------------------------------- Episodes and archive

    fun playEpisode(episode: Episode) {
        val series = seriesItem ?: return
        val saved = VariantPref.get(ctx, series.id)
        val variant = pickVariant(episode, saved.first, saved.second, saved.third, PlaybackPrefs.cap(ctx))
        History.add(ctx, series.id)
        play(PlayReq(series.title + " S" + episode.season + "E" + episode.num, variant.url, series.id, false, 0L, cur.tmdbId, episode.season, episode.num))
        miniShow()
    }

    fun nextEpisode() {
        if (hasNext) playEpisode(episodes[episodeIndex + 1])
    }

    fun previousEpisode() {
        if (hasPrevious) playEpisode(episodes[episodeIndex - 1])
    }

    /** Plays a show from the archive of channel [channel] (also the running one from its start). */
    fun playArchive(channel: Item, show: EpgEntry, startMs: Long = 0L) {
        val url = Catchup.urlFor(channel, show)
        if (url == null) {
            showFlash(null, "Nicht im Archiv verfügbar")
            return
        }
        if (cur.live && cur.itemId != channel.id) lastChannelId = cur.itemId
        play(PlayReq(show.title, url, channel.id, false, startMs, archive = ArchiveRef(channel.id, channel.title, show)))
        showGuide = false
        showChannels = false
        showCats = false
        closeAllPanels()
        controls = false
        showFlash(null, dayLabel(show.start) + "  " + hhmm(show.start))
    }

    /** Back by one jump on a live channel with catch-up: the show on air then, from the archive. */
    suspend fun rewindLive() {
        val channel = currentItem ?: return
        val now = clock() / 1000
        val pick = CatchupSeekLogic.pick(EpgFull.get(channel), CatchupSeekLogic.target(now, seekStepMs / 1000))
        if (pick == null || !Catchup.canPlay(channel, pick.show, now)) showFlash(null, "Nicht im Archiv verfügbar")
        else playArchive(channel, pick.show, pick.offsetSec * 1000L)
    }

    fun backToLive() {
        val channel = currentItem ?: return
        switchTo(channel, zapSrc)
        showFlash(PIcon.Play, "LIVE")
    }

    fun nextInArchive() {
        val channel = currentItem
        val show = nextShow
        if (channel != null && show != null) playArchive(channel, show) else backToLive()
    }

    fun previousInArchive() {
        val channel = currentItem ?: return
        previousShow?.let { playArchive(channel, it) }
    }

    fun dismissNext() {
        nextDismissed = true
    }

    /** The playback reached the end of [title]. */
    private fun onEnded(title: Title) {
        if (title.id != cur.itemId || title.season != cur.season || title.episode != cur.episode || title.archive != (cur.archive != null)) return
        when {
            // Archive: go on with the next show, otherwise back to the live picture
            cur.archive != null && currentItem != null -> nextInArchive()
            !cur.live && hasNext && AppSettings.autoNext && !nextDismissed -> nextEpisode()
            // Nothing to play next: back to the page the title was started from, as Back does
            !cur.live -> onLeave()
        }
    }

    // ---------------------------------------------------------------- Playing

    fun togglePlay() {
        playback.togglePlay()
        sync()
    }

    fun setPlaying(play: Boolean) {
        if (play == playback.paused) togglePlay()
    }

    /** Opens the running title anew: a live channel at its live picture. */
    fun reload() = play(cur.copy(startMs = if (cur.live) 0L else playback.position, note = null))

    /** After the window was minimized. */
    fun resumeAfterAway() {
        if (isLiveNow) reload() else setPlaying(true)
    }

    private fun seek(direction: Int, amount: Long = seekStepMs, fromBar: Boolean = true) {
        scrub.step(direction, playback.position, playback.duration, amount)
        syncSeek()
        if (fromBar && controls && panel == Panel.NONE) controls = false
        miniShow()
    }

    /** A jump from a key of the control bar: the bar stays. */
    fun jump(direction: Int) = seek(direction, fromBar = false)

    /** The same from the timeline or the keys over the picture. */
    fun step(direction: Int) = seek(direction)

    fun holdSeek(direction: Int) {
        scrub.repeat(direction, playback.position, playback.duration, seekStepMs)
        syncSeek()
        if (controls && panel == Panel.NONE) controls = false
        miniShow()
    }

    fun seekTo(ms: Long) {
        scrub.cancel()
        syncSeek()
        playback.seekTo(ms)
        pos = playback.position
        miniShow()
    }

    private fun syncSeek() {
        seekTarget = scrub.target
        if (scrub.active) seekStart = scrub.start
        seekLevel = scrub.level
    }

    fun skipSegment(segment: Seg) {
        segShown = false
        controls = false
        if (segment.label.startsWith("Abspann") && hasNext) nextEpisode() else seekTo(segment.end)
    }

    // ---------------------------------------------------------------- Menus and Back

    fun openPanel(next: Panel, parent: Panel = Panel.NONE) {
        if (parent == Panel.NONE) {
            lastPanel = next
            focusSeek = false
        }
        panelGrand = if (parent == Panel.NONE) Panel.NONE else panelParent
        panelParent = parent
        panel = next
        interacted()
    }

    fun closePanel() {
        val parent = panelParent
        panelParent = panelGrand
        panelGrand = Panel.NONE
        panel = parent
    }

    fun closeAllPanels() {
        panel = Panel.NONE
        panelParent = Panel.NONE
        panelGrand = Panel.NONE
    }

    fun openGuide() {
        controls = false
        showGuide = true
        interacted()
    }

    /** One step back, in the order of PlayerScreen. [guideBack] is the guide's own step, null without one. */
    fun back(guideBack: (() -> Unit)? = null) {
        val open = BackKeyRule.Open(
            seeking = scrub.active, panel = panel != Panel.NONE, guide = showGuide, categories = showCats, channels = showChannels,
            controls = controls, nextCard = showNextCard, archive = cur.archive != null && currentItem != null,
        )
        when (BackKeyRule.step(open)) {
            BackKeyRule.Step.CANCEL_SEEK -> {
                scrub.cancel()
                syncSeek()
            }
            BackKeyRule.Step.CLOSE_PANEL -> closePanel()
            BackKeyRule.Step.GUIDE_BACK -> guideBack?.invoke() ?: run { showGuide = false }
            BackKeyRule.Step.CLOSE_CATEGORIES -> showCats = false
            BackKeyRule.Step.CLOSE_CHANNELS -> showChannels = false
            BackKeyRule.Step.HIDE_CONTROLS -> controls = false
            BackKeyRule.Step.DISMISS_NEXT -> nextDismissed = true
            BackKeyRule.Step.BACK_TO_LIVE -> backToLive()
            BackKeyRule.Step.LEAVE -> onLeave()
        }
    }

    fun keyState() = KeyState(
        live = cur.live, archive = cur.archive != null, controls = controls, panel = panel != Panel.NONE, channelList = showChannels,
        guide = showGuide, digitsTyped = digits.isNotEmpty(), nextCard = showNextCard, hasNext = hasNext, hasPrevious = hasPrevious,
        seeking = scrub.active, seekedRecently = scrub.recent, hasDuration = dur > 0, upIsNext = LiveSettings.upIsNext,
    )

    /** A key over the player. True = used; false = the focused control gets it. */
    fun key(key: PlayerKey, repeat: Boolean = false, digit: Int = -1): Boolean {
        // The winding keys of a remote work in live TV only with the buffer, as on Android
        if (shiftable && isLiveNow && (key == PlayerKey.REWIND || key == PlayerKey.FORWARD)) {
            shift(if (key == PlayerKey.REWIND) -1 else 1)
            return true
        }
        val segment = activeSegment
        if (key == PlayerKey.OK && !repeat && segShown && segment != null && !keyState().open && !showNextCard) {
            skipSegment(segment)
            return true
        }
        when (val action = PlayerKeys.action(key, keyState(), repeat, digit)) {
            PlayerAction.Pass -> return false
            PlayerAction.Ignore -> {}
            PlayerAction.TogglePlay -> togglePlay()
            PlayerAction.Play -> setPlaying(true)
            PlayerAction.Pause -> setPlaying(false)
            is PlayerAction.Seek -> step(action.direction)
            is PlayerAction.SeekHeld -> holdSeek(action.direction)
            PlayerAction.ConfirmSeek -> {
                scrub.take()?.let { seekTo(it) }
                syncSeek()
                setPlaying(true)
            }
            is PlayerAction.Zap -> zap(action.step)
            PlayerAction.LastChannel -> lastChannel()
            is PlayerAction.TypeDigit -> typeDigit(action.digit)
            PlayerAction.CommitDigits -> commitDigits()
            is PlayerAction.JumpPercent -> {
                seekTo(dur * action.tenth / 10)
                showFlash(null, (action.tenth * 10).toString() + " %")
            }
            PlayerAction.OpenChannels -> openChannels()
            PlayerAction.OpenGuide -> openGuide()
            is PlayerAction.ShowControls -> {
                focusSeek = action.focusSeekBar
                controls = true
            }
            PlayerAction.NextEpisode -> nextEpisode()
            PlayerAction.PreviousEpisode -> previousEpisode()
            PlayerAction.NextShow -> nextInArchive()
            PlayerAction.PreviousShow -> previousInArchive()
            PlayerAction.OkPlayPause -> {
                val was = !playback.paused
                togglePlay()
                showFlash(if (was) PIcon.Pause else PIcon.Play, null)
                if (was) {
                    focusSeek = false
                    controls = true
                }
            }
        }
        return true
    }

    /** Any key, click or wheel step: open bars stay a while longer. */
    fun interacted() {
        lastInteraction = clock()
        autoHide.touched()
    }

    // ---------------------------------------------------------------- Menu choices

    fun chooseSpeed(index: Int) {
        speedIndex = index
        playback.setSpeed(SPEEDS[index].toDouble())
    }

    fun chooseAspect(mode: Int) {
        aspect = mode
        playback.setAspect(mode)
    }

    fun chooseSleep(index: Int) {
        sleepIndex = index
        sleepAt = if (index == 0) 0L else clock() + SLEEP_MIN[index] * 60_000L
    }

    fun chooseTrack(type: String, track: MpvTrack?) {
        playback.chooseTrack(type, track)
        sync()
    }

    /** A subtitle from the phone search: shown and remembered for this title, as PlayerScreen does. */
    fun addSubtitle(file: File, language: String, label: String): Boolean {
        if (!playback.addSubtitle(file.path, language, label)) return false
        val remembered = TrackLogic.afterSubAttach(TrackMemory.get(ctx, cur.itemId), language, label)
        TrackMemory.set(ctx, cur.itemId, remembered.first, remembered.second)
        showNote(Lang.tr("Untertitel geladen") + ": " + label)
        sync()
        return true
    }

    /** Another source of the running title, picked in the quality menu. */
    fun chooseSource(url: String) {
        if (url == cur.url) return
        val at = if (cur.live) 0L else playback.position
        play(cur.copy(url = url, startMs = at, note = null))
    }

    /** Further sources of the running title: live qualities, or the sources of a movie or an episode. */
    fun sourceChoices(): List<Variant> = when {
        cur.live -> liveQualities()
        cur.alts.isNotEmpty() -> cur.alts
        cur.season > 0 || cur.episode > 0 -> episodes.firstOrNull { it.season == cur.season && it.num == cur.episode }?.variants.orEmpty()
        else -> emptyList()
    }

    private var qualitiesOf = ""
    private var qualities: List<Variant> = emptyList()

    /** The same channel in several qualities (4K, Full HD, HD, SD as separate playlist entries), best first. */
    private fun liveQualities(): List<Variant> {
        if (qualitiesOf == cur.itemId) return qualities
        qualitiesOf = cur.itemId
        val me = liveAll.firstOrNull { it.id == cur.itemId }
        val base = me?.let { LiveBundleLogic.baseName(it.title) }.orEmpty()
        qualities = if (me == null || base.isEmpty()) emptyList()
        else liveAll.filter { it.lang == me.lang && LiveBundleLogic.baseName(it.title) == base }
            .sortedByDescending { LiveBundleLogic.rank(it.title, it.quality) }
            .map { v ->
                val q = when (LiveBundleLogic.rank(v.title, v.quality)) {
                    8 -> "8K"
                    7 -> "4K"
                    5 -> "Full HD"
                    4 -> "HD"
                    2 -> "SD"
                    else -> "Standard"
                }
                Variant(v.url, q + "  ·  " + v.title, v.quality ?: q, v.lang)
            }
        return qualities
    }

    /** A colour key with an action for the player (Settings > Remote). */
    fun remoteAction(action: ColourKeyLogic.Action) {
        when (action) {
            ColourKeyLogic.Action.PLAYER_INFO -> picture?.let { showNote(it.line) }
            ColourKeyLogic.Action.PLAYER_END_TIME ->
                AppSettings.setPlayerExtra(ctx, AppSettings.autoNext, AppSettings.hideSec, !AppSettings.showEndTime, AppSettings.autoSkipIntro)
            ColourKeyLogic.Action.PLAYER_SUBS -> {
                val tracks = playback.tracks().filter { it.type == MpvTracks.SUB }
                val on = tracks.any { it.selected }
                val plan = MpvTracks.subtitlePlan(rememberedTracks(cur.itemId), AppSettings.subMode, AppSettings.subLangEffective())
                if (tracks.isNotEmpty()) chooseTrack(MpvTracks.SUB, if (on) null else MpvTracks.pickSubtitle(tracks, plan.language, AppSettings.ccPref) ?: tracks.first())
            }
            ColourKeyLogic.Action.PLAYER_AUDIO -> {
                val tracks = playback.tracks().filter { it.type == MpvTracks.AUDIO }
                if (tracks.size > 1) chooseTrack(MpvTracks.AUDIO, tracks[(tracks.indexOfFirst { it.selected } + 1) % tracks.size])
            }
            ColourKeyLogic.Action.PLAYER_ASPECT -> {
                chooseAspect((aspect + 1) % ASPECTS.size)
                showNote(Lang.tr(ASPECTS[aspect].substringBefore(" (")))
            }
            ColourKeyLogic.Action.PLAYER_SLEEP -> {
                chooseSleep((sleepIndex + 1) % SLEEP_MIN.size)
                showNote(Lang.tr("Sleep-Timer") + ": " + if (sleepIndex == 0) Lang.tr("Aus") else SLEEP_MIN[sleepIndex].toString() + " min")
            }
            ColourKeyLogic.Action.PLAYER_CHANNELS -> if (cur.live) {
                controls = false
                openChannels()
            }
            ColourKeyLogic.Action.PLAYER_GUIDE -> if (cur.live) openGuide()
            ColourKeyLogic.Action.PLAYER_FAV -> if (cur.live) {
                Library.toggleFav(ctx, cur.itemId)
                showNote(Lang.tr(if (Library.isFav(cur.itemId)) "Zu Favoriten hinzugefügt" else "Aus Favoriten entfernt"))
            }
            ColourKeyLogic.Action.PLAYER_SUB_SEARCH -> if (!cur.live) openPanel(Panel.SUBSEARCH)
            // The score overlay is not part of the Windows version yet
            else -> {}
        }
    }

    private fun showNote(text: String) {
        note = text
        noteUntil = clock() + NOTE_MS
    }

    // ---------------------------------------------------------------- Time

    fun tick() {
        val now = clock()
        if (now >= nextPlaybackTick) {
            nextPlaybackTick = now + DesktopPlayback.TICK_MS
            playback.tick()
        }
        sync()
        scrub.due()?.let { target ->
            playback.seekTo(target)
            pos = target
        }
        syncSeek()

        if (flash != null && now >= flashUntil) flash = null
        if (note != null && now >= noteUntil) note = null
        if (infoShown && now >= infoUntil) infoShown = false
        if (banner && now >= bannerUntil) banner = false
        if (miniBar && now >= miniUntil) miniBar = false
        if (digits.isNotEmpty() && now >= digitsUntil) commitDigits()
        if (showChannels && now - lastInteraction >= CHANNELS_IDLE_MS) showChannels = false
        if (!showChannels) inHeader = false
        if (showGuide && now - lastInteraction >= GUIDE_IDLE_MS) showGuide = false
        if (autoHide.shouldHide(controls, !paused, cur.live, panel != Panel.NONE || showChannels || showGuide)) controls = false
        if (!controls) {
            lastPanel = Panel.NONE
            focusSeek = false
        }
        segments(now)
        if (sleepAt > 0 && now >= sleepAt) {
            sleepAt = 0
            sleepIndex = 0
            setPlaying(false)
            showFlash(PIcon.Pause, "Sleep-Timer")
        }
        if (now >= nextSecond) {
            nextSecond = now + 1_000
            // Without a live buffer the player is behind by the time it was paused
            if (isLiveNow && paused && !timeshift.active) behindSec++
            readPicture(now)
            watchRecordings()
        }
    }

    private fun segments(now: Long) {
        val segment = activeSegment
        if (segment != segSeen) {
            segSeen = segment
            segShown = segment != null
            segUntil = now + SEGMENT_MS
            if (segment != null && AppSettings.autoSkipIntro && segment.label.startsWith("Intro")) seekTo(segment.end)
            if (segment != null && AppSettings.autoSkipOutro && segment.label.startsWith("Abspann") && hasNext && !nextDismissed && !paused) nextEpisode()
        }
        if (segShown && now >= segUntil) segShown = false
    }

    private fun sync() {
        val notice = playback.notice
        message = notice
        loading = playback.loading && !noAddress
        paused = playback.paused
        if (playback.title != null) {
            pos = playback.position
            dur = playback.duration
            buffered = playback.buffered
        }
        tracksVersion = playback.tracksVersion
        shiftable = timeshift.active && isLiveNow
        if (shiftable) {
            if (!loading) timeshift.sample(playback.position)
            behindSec = timeshift.behindMs() / 1000
        }
        if (timeshift.takeNoSpace()) showNote(Lang.tr("Zu wenig freier Speicher für den Live-Puffer"))
    }

    private fun readPicture(now: Long) {
        val info = playback.picture() ?: return
        picture = info
        val key = cur.url + "|" + info.quality
        if (infoFor != key) {
            infoFor = key
            infoShown = true
            infoUntil = now + INFO_MS
        }
    }

    private fun showFlash(icon: PIcon?, text: String?) {
        flash = ScreenFlash(icon, text)
        flashUntil = clock() + FLASH_MS
    }

    fun flashText(text: String) = showFlash(null, text)

    private fun miniShow() {
        miniBar = true
        miniUntil = clock() + MINI_MS
    }

    fun showBanner() {
        if (!cur.live || controls) return
        banner = true
        bannerUntil = clock() + BANNER_MS
    }

    /** The player is left: saves, remembers the place to return to and frees mpv for the next title. */
    override fun close() {
        if (!cur.live && cur.archive == null) DetailReturn.set(cur.itemId, cur.season, cur.episode)
        playback.close()
        timeshift.close()
        AppNav.playing = false
    }

    // ---------------------------------------------------------------- What the playback needs from the app

    override fun settings() = PlaybackSettings(
        appVersion = BuildConfig.VERSION_NAME,
        bufferMode = AppSettings.bufferMode,
        bufferLearned = AppSettings.bufferLearned,
        retryLevel = PlaybackPrefs.retryLevel,
        autoFallback = PlaybackPrefs.autoFallback,
        liveFallback = PlaybackPrefs.liveFallback,
        autoNext = AppSettings.autoNext,
        audioLanguage = AppSettings.audioLang,
        audioLanguage2 = AppSettings.audioLang2,
        subtitleLanguage = AppSettings.subLangEffective(),
        subtitleMode = AppSettings.subMode,
        captions = AppSettings.ccPref,
    )

    override fun sources(): List<PlayerUaLogic.Source> = PlayerUaHttp.sources(ctx)

    override fun copies(title: Title): List<StreamCopy> = sourceChoices().map { StreamCopy(it.url, it.quality, it.label) }

    override fun rememberedTracks(id: String): Pair<String?, String?>? = TrackMemory.get(ctx, id)

    override fun rememberTracks(id: String, audio: String?, subtitle: String?) = TrackMemory.set(ctx, id, audio, subtitle)

    override fun savedSubtitle(title: Title) = keptSubtitle(ctx, title.id, title.season, title.episode)

    override fun saveProgress(title: Title, positionMs: Long, durationMs: Long) = ui { save(title, positionMs, durationMs) }

    /** As PlayerScreen's saveProgress: "Continue watching", the episode marks and the next episode. */
    private fun save(title: Title, positionMs: Long, durationMs: Long) {
        if (title.live || title.archive || positionMs <= 0) return
        val now = clock()
        var next: Entry? = null
        val series = seriesItem
        if (series != null && (title.season > 0 || title.episode > 0)) {
            EpProgress.put(ctx, title.id, title.season, title.episode, positionMs, durationMs)
            val i = episodes.indexOfFirst { it.season == title.season && it.num == title.episode }
            if (i >= 0 && i < episodes.lastIndex) {
                val following = episodes[i + 1]
                val saved = VariantPref.get(ctx, series.id)
                next = Entry(
                    title.id, series.title + " S" + following.season + "E" + following.num,
                    pickVariant(following, saved.first, saved.second, saved.third, PlaybackPrefs.cap(ctx)).url,
                    0L, 0L, now, following.season, following.num, true,
                )
            }
        }
        if (series == null && title.season == 0 && title.episode == 0) EpProgress.put(ctx, title.id, 0, 0, positionMs, durationMs)
        WatchStore.save(ctx, Entry(title.id, title.name, title.sourceUrl, positionMs, durationMs, now, title.season, title.episode), next)
    }

    override fun ended(title: Title) = ui { onEnded(title) }

    override fun deadLink(url: String, permanent: Boolean) = DeadLinks.fail(ctx, url, permanent)

    override fun linkWorks(url: String) = DeadLinks.ok(ctx, url)

    override fun playAddress(address: String): String = DownloadStore.playAddress(address)

    override fun bufferAddress(address: String, live: Boolean): String? = timeshift.address(address, live)

    override fun bufferLost() = timeshift.kick()

    override fun log(line: String) = Diag.note(line)

    companion object {
        const val SCREEN_TICK_MS = 100L

        // The times of PlayerScreen
        const val FLASH_MS = 900L
        const val NOTE_MS = 5_000L
        const val INFO_MS = 6_000L
        const val BANNER_MS = 4_000L
        const val MINI_MS = 1_800L
        const val DIGITS_MS = 1_800L
        const val SEGMENT_MS = 10_000L
        const val CHANNELS_IDLE_MS = 15_000L
        const val GUIDE_IDLE_MS = 180_000L
    }
}
