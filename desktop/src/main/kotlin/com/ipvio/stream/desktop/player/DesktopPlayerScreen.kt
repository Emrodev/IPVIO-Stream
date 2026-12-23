package com.ipvio.stream.desktop.player

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.focus.FocusDirection
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.ipvio.stream.AIcon
import com.ipvio.stream.Accent2
import com.ipvio.stream.AppIcon
import com.ipvio.stream.AppNav
import com.ipvio.stream.AppSettings
import com.ipvio.stream.Boomer
import com.ipvio.stream.BoomerPlayerKeys
import com.ipvio.stream.BoomerPlayerOverlay
import com.ipvio.stream.CatFavs
import com.ipvio.stream.Catchup
import com.ipvio.stream.ChannelLists
import com.ipvio.stream.ChannelMenu
import com.ipvio.stream.ChannelOverlay
import com.ipvio.stream.DS
import com.ipvio.stream.desktop.player.multi.MainSound
import com.ipvio.stream.pipModifier
import com.ipvio.stream.SecondStream
import com.ipvio.stream.DualPrefs
import com.ipvio.stream.DevicePerf
import com.ipvio.stream.Epg
import com.ipvio.stream.EpgFull
import com.ipvio.stream.Guide
import com.ipvio.stream.GuideCatsPrewarm
import com.ipvio.stream.GuideBack
import com.ipvio.stream.HelpLinkLogic
import com.ipvio.stream.IntroDb
import com.ipvio.stream.Item
import com.ipvio.stream.KeepScreenOn
import com.ipvio.stream.Library
import com.ipvio.stream.LiveBanner
import com.ipvio.stream.LiveChipSlot
import com.ipvio.stream.LiveInfoBlock
import com.ipvio.stream.LongOkLogic
import com.ipvio.stream.MetaRepo
import com.ipvio.stream.MiniSeekDock
import com.ipvio.stream.NextPill
import com.ipvio.stream.PChip
import com.ipvio.stream.PDiscButton
import com.ipvio.stream.PEndsAt
import com.ipvio.stream.PFilmKeys
import com.ipvio.stream.PKeyHints
import com.ipvio.stream.PIcon
import com.ipvio.stream.POverlays
import com.ipvio.stream.PRecChip
import com.ipvio.stream.PSeekBar
import com.ipvio.stream.PSkipPill
import com.ipvio.stream.PhoneRemoteLink
import com.ipvio.stream.PT
import com.ipvio.stream.PTimeRow
import com.ipvio.stream.Panel
import com.ipvio.stream.PillButton
import com.ipvio.stream.PlayReq
import com.ipvio.stream.PlayerButtonPrefs
import com.ipvio.stream.PlayerButtonsLogic
import com.ipvio.stream.PlayerFlash
import com.ipvio.stream.PlayerIcon
import com.ipvio.stream.PlayerLoading
import com.ipvio.stream.PlayerMessage
import com.ipvio.stream.PlayerRecoveryLogic
import com.ipvio.stream.PlayerSync
import com.ipvio.stream.RecentChannelsRow
import com.ipvio.stream.RecoveryButtons
import com.ipvio.stream.Recorder
import com.ipvio.stream.RemoteNav
import com.ipvio.stream.SPEEDS
import com.ipvio.stream.STALKER_NO_ADDRESS
import com.ipvio.stream.StalkerApi
import com.ipvio.stream.StalkerLogic
import com.ipvio.stream.SubStyle
import com.ipvio.stream.TNUM
import com.ipvio.stream.Text
import com.ipvio.stream.dayLabel
import com.ipvio.stream.digitOf
import com.ipvio.stream.fmtDelta
import com.ipvio.stream.hhmm
import com.ipvio.stream.openHelp
import com.ipvio.stream.playerFoot
import com.ipvio.stream.playerHead
import com.ipvio.stream.playerSurface
import com.ipvio.stream.repeatCount
import com.ipvio.stream.desktop.player.engine.MpvPicture
import com.ipvio.stream.desktop.window.DesktopWindow
import com.ipvio.stream.desktop.window.PointerArea
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.awt.Point
import java.awt.Toolkit
import java.awt.image.BufferedImage

/** The run-out of the dimming above the control bar, and the one of the live player, as in PlayerScreen. */
private val BAR_FADE = 36.dp
private val LIVE_FADE = 32.dp

private val noCursor: PointerIcon by lazy {
    PointerIcon(Toolkit.getDefaultToolkit().createCustomCursor(BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB), Point(0, 0), "none"))
}

/** The keys of the keyboard and of a remote as the player understands them. */
internal fun playerKey(key: Key): PlayerKey = when (key) {
    Key.MediaPlayPause, Key.Spacebar -> PlayerKey.PLAY_PAUSE
    Key.MediaPlay -> PlayerKey.PLAY
    Key.MediaPause -> PlayerKey.PAUSE
    Key.DirectionLeft -> PlayerKey.LEFT
    Key.DirectionRight -> PlayerKey.RIGHT
    Key.DirectionUp -> PlayerKey.UP
    Key.DirectionDown -> PlayerKey.DOWN
    Key.DirectionCenter, Key.Enter -> PlayerKey.OK
    Key.Menu -> PlayerKey.MENU
    Key.MediaNext -> PlayerKey.NEXT
    Key.MediaPrevious -> PlayerKey.PREVIOUS
    Key.ChannelUp, Key.PageUp -> PlayerKey.CHANNEL_UP
    Key.ChannelDown, Key.PageDown -> PlayerKey.CHANNEL_DOWN
    Key.MediaFastForward -> PlayerKey.FORWARD
    Key.MediaRewind -> PlayerKey.REWIND
    else -> if (digitOf(key) >= 0) PlayerKey.DIGIT else PlayerKey.OTHER
}

/** The focus targets of the screen. */
internal class PlayerFocus {
    val root = FocusRequester()
    val panel = FocusRequester()
    val channels = FocusRequester()
    val categories = FocusRequester()
    val header = FocusRequester()
    val guide = FocusRequester()
    val seek = FocusRequester()
    val play = FocusRequester()
    val liveFirst = FocusRequester()
    val stuck = FocusRequester()
    val buttons = Panel.entries.associateWith { FocusRequester() }
}

/** The player of the Windows app for live channels, movies, series and archive shows (T-486, W2). */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun DesktopPlayerScreen(
    req: PlayReq,
    zapList: List<Item>,
    liveAll: List<Item>,
    seriesItem: Item?,
    onBack: () -> Unit,
    engine: MpvEngine,
) {
    val ctx = LocalContext.current
    val leave by rememberUpdatedState(onBack)
    val c = remember {
        CatFavs.init(ctx)
        PlayerButtonPrefs.init(ctx)
        PlayerSync.init(ctx)
        PlayerController(ctx, engine, req, zapList, liveAll, seriesItem, onLeave = { leave() })
    }
    val focus = remember { PlayerFocus() }
    val scope = rememberCoroutineScope()
    val pointer = remember { PointerHide(System::currentTimeMillis) }
    var pointerHidden by remember { mutableStateOf(false) }
    var epName by remember { mutableStateOf<String?>(null) }
    var epBanner by remember { mutableStateOf(false) }
    val cur = c.cur
    val item = c.currentItem
    val obstructed = c.panel != Panel.NONE || c.showChannels || c.showGuide

    // ---------------------------------------------------------------- Dual view (W5b)

    val mainSound = remember { MainSound(engine) }
    DualPrefs.init(ctx)
    val secondHasSound = c.dual.second != null && DualPrefs.audioSecond
    LaunchedEffect(secondHasSound) { mainSound.follow(secondHasSound) }
    DisposableEffect(Unit) { onDispose { mainSound.follow(false) } }
    // The list closed without a pick: the next pick switches the channel again
    LaunchedEffect(c.showChannels) { if (!c.showChannels) c.dual.pick = false }

    // ---------------------------------------------------------------- Life of the player

    DisposableEffect(Unit) {
        AppNav.playing = true
        if (AppNav.openGuide) {
            AppNav.openGuide = false
            if (req.live) c.openGuide()
        }
        // What the mouse and the keyboard of the window package need to know
        DesktopWindow.playerOpen = { true }
        DesktopWindow.picture = {
            when {
                c.controls || c.panel != Panel.NONE || c.showChannels || c.showGuide -> null
                // With the buttons of a stuck title, a click is for the button under the pointer, not an OK on the picture
                c.stuck -> if (c.cur.live) PointerArea.PICTURE_LIVE_BUTTONS else null
                c.cur.live -> PointerArea.PICTURE_LIVE
                else -> PointerArea.PICTURE_VOD
            }
        }
        onDispose {
            DesktopWindow.playerOpen = { false }
            DesktopWindow.picture = { null }
            c.close()
        }
    }
    LaunchedEffect(Unit) {
        while (true) {
            c.tick()
            pointerHidden = pointer.hidden(c.controls, c.panel != Panel.NONE || c.showChannels || c.showGuide)
            delay(PlayerController.SCREEN_TICK_MS)
        }
    }
    LaunchedEffect(c.request) {
        // The subtitle delay is for one title only
        PlayerSync.resetSub()
        val wanted = c.cur
        val address = if (StalkerLogic.isItem(wanted.url)) StalkerApi.resolve(ctx, wanted.url) else wanted.url
        if (c.cur !== wanted) return@LaunchedEffect
        if (address == null) c.portalGaveNoAddress() else c.open(address)
    }
    LaunchedEffect(c.request, PlayerSync.subMs, PlayerSync.avMs) { c.playback.setDelays(PlayerSync.subMs, PlayerSync.avMs) }
    LaunchedEffect(c.request, AppSettings.subSize, AppSettings.subColor, AppSettings.subBg, AppSettings.subEdge) {
        c.playback.setSubtitleStyle(
            SubtitleStyle(
                SubStyle.SIZES[AppSettings.subSize].second, SubStyle.COLORS[AppSettings.subColor].second,
                SubStyle.BGS[AppSettings.subBg].second, AppSettings.subEdge,
            )
        )
    }
    // A minimized window pauses, as the app in the background does on Android; live comes back at the live picture
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        var resumeAfter = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    resumeAfter = !c.paused
                    c.setPlaying(false)
                }
                Lifecycle.Event.ON_RESUME -> if (resumeAfter) {
                    resumeAfter = false
                    c.resumeAfterAway()
                }
                else -> {}
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    // Colour keys of a media centre remote: the actions of PlayerScreen
    val actionStart = remember { RemoteNav.playerRequest?.first }
    LaunchedEffect(RemoteNav.playerRequest) {
        val wanted = RemoteNav.playerRequest ?: return@LaunchedEffect
        if (wanted.first != actionStart) c.remoteAction(wanted.second)
    }
    // The phone remote and the volume keys reach this player
    val forPhone = remember { PlayerForPhone(c) }
    PhoneRemoteLink(forPhone, cur)
    KeepScreenOn("player", !c.paused && c.message?.final != true)

    // ---------------------------------------------------------------- Data around the title

    LaunchedEffect(c.request) {
        val channel = c.currentItem
        if (c.cur.live && channel != null) while (true) {
            c.epg = Epg.now(channel)
            delay(60_000)
        }
    }
    LaunchedEffect(cur.archive?.chId) {
        val channel = c.currentItem
        c.archiveShows = if (cur.archive != null && channel != null) EpgFull.get(channel) else emptyList()
    }
    // The Archive page opened this channel for one show
    LaunchedEffect(item?.id) {
        val wanted = AppNav.archiveShow
        if (wanted != null && item != null && wanted.first == item.id) {
            AppNav.archiveShow = null
            c.playArchive(item, wanted.second)
        }
    }
    LaunchedEffect(c.request, c.dur > 0) {
        val now = c.cur
        if (!now.live && now.tmdbId > 0 && c.dur > 0 && AppSettings.skipIntro) c.segs = IntroDb.get(now.tmdbId, now.season, now.episode, c.dur)
    }
    LaunchedEffect(cur.itemId, cur.season, cur.episode) {
        epBanner = false
        epName = null
        if (cur.live || (cur.season <= 0 && cur.episode <= 0)) return@LaunchedEffect
        var name: String? = null
        if (cur.tmdbId > 0) name = runCatching { MetaRepo.season(cur.tmdbId, cur.season, null).firstOrNull { it.num == cur.episode }?.name }.getOrNull()
        if (name.isNullOrBlank()) {
            val t = c.episodes.firstOrNull { it.season == cur.season && it.num == cur.episode }?.title?.trim()
            name = t?.takeIf { it.isNotBlank() && !Regex("[Ss]\\d{1,3}\\s*[Ee]\\d{1,4}").containsMatchIn(it) && !it.equals(seriesItem?.title, true) }
        }
        epName = name
        epBanner = true
        delay(5_000)
        epBanner = false
    }

    // ---------------------------------------------------------------- Focus

    LaunchedEffect(c.controls, c.panel, c.showChannels, c.showCats, c.showGuide, c.stuck) {
        delay(40)
        repeat(12) {
            val ok = runCatching {
                when {
                    c.panel != Panel.NONE -> focus.panel.requestFocus()
                    c.showGuide -> focus.guide.requestFocus()
                    c.showChannels && c.showCats -> focus.categories.requestFocus()
                    c.showChannels -> focus.channels.requestFocus()
                    c.controls -> (
                        if (c.lastPanel != Panel.NONE) focus.buttons.getValue(c.lastPanel)
                        else if (c.focusSeek && !c.cur.live) focus.seek
                        else if (c.cur.live) focus.liveFirst else focus.play
                        ).requestFocus()
                    c.stuck && !Boomer.enabled -> focus.stuck.requestFocus()
                    else -> focus.root.requestFocus()
                }
            }.isSuccess
            if (ok) return@LaunchedEffect
            delay(70)
        }
    }

    // ---------------------------------------------------------------- Keys

    // Back can come as a key and from the system for the same press
    val lastBack = remember { longArrayOf(0L) }
    fun back() {
        val now = System.currentTimeMillis()
        if (now - lastBack[0] < 350) return
        lastBack[0] = now
        c.back(GuideBack.handler)
    }
    BackHandler { back() }

    // Long OK in live TV with nothing open = last channel (LongOkLogic, as PlayerScreen)
    val ok = remember { BooleanArray(2) }   // [0] armed, [1] long
    // T-489: which of the buttons of a stuck title has the focus
    var stuckIndex by remember { mutableIntStateOf(0) }
    val focusManager = LocalFocusManager.current

    Box(
        Modifier.fillMaxSize().background(Color.Black)
            .focusRequester(focus.root)
            .pointerHoverIcon(if (pointerHidden) noCursor else PointerIcon.Default, overrideDescendants = pointerHidden)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        if (event.type == PointerEventType.Move || event.type == PointerEventType.Press) pointer.moved()
                        // The wheel and clicks keep an open bar or list on the screen
                        if (event.type == PointerEventType.Press || event.type == PointerEventType.Scroll) c.interacted()
                    }
                }
            }
            .onPreviewKeyEvent { e ->
                c.interacted()
                when {
                    // Handled here: otherwise Compose first only removes the focus and the menu stays open
                    e.key == Key.Back || e.key == Key.Backspace -> {
                        if (e.type == KeyEventType.KeyUp) back()
                        true
                    }
                    // Space always means play and pause, also with a key of the control bar in focus
                    e.key == Key.Spacebar -> {
                        if (e.type == KeyEventType.KeyDown && e.nativeKeyEvent.repeatCount == 0) c.key(PlayerKey.PLAY_PAUSE)
                        true
                    }
                    else -> false
                }
            }
            .onKeyEvent { e ->
                if (e.key == Key.DirectionCenter || e.key == Key.Enter) {
                    if (e.type == KeyEventType.KeyUp) {
                        val jump = LongOkLogic.jumpOnRelease(ok[0], ok[1])
                        ok[0] = false
                        ok[1] = false
                        if (jump) {
                            c.controls = false
                            c.lastChannel()
                            return@onKeyEvent true
                        }
                    } else if (e.type == KeyEventType.KeyDown) {
                        val count = e.nativeKeyEvent.repeatCount
                        if (count == 0) {
                            ok[1] = false
                            ok[0] = LongOkLogic.armed(
                                c.cur.live, c.cur.archive != null, c.controls, c.panel != Panel.NONE, c.showChannels, c.showGuide,
                                c.digits.isNotEmpty(), Boomer.enabled,
                            )
                        } else if (ok[0] && LongOkLogic.isLongPress(count) && !ok[1]) {
                            ok[1] = true
                            c.controls = false
                        }
                        if (count > 0 && ok[0]) return@onKeyEvent true
                    }
                }
                if (e.type != KeyEventType.KeyDown) return@onKeyEvent false
                val kind = playerKey(e.key)
                if (kind == PlayerKey.OTHER) return@onKeyEvent false
                // T-489: Left and Right move between the buttons; at their ends the keys keep their meaning
                if (c.stuck && !c.controls && c.panel == Panel.NONE && !c.showChannels && !c.showGuide &&
                    (kind == PlayerKey.LEFT || kind == PlayerKey.RIGHT) &&
                    PlayerRecoveryLogic.movesFocus(kind == PlayerKey.RIGHT, stuckIndex, c.stuckChoices().size)
                ) {
                    focusManager.moveFocus(if (kind == PlayerKey.RIGHT) FocusDirection.Right else FocusDirection.Left)
                    return@onKeyEvent true
                }
                c.key(kind, repeat = e.nativeKeyEvent.repeatCount > 0, digit = digitOf(e.key))
            }
            .focusable()
    ) {
        // ---------------------------------------------------------------- Picture
        val second = c.dual.second
        val split = second != null && DualPrefs.split == 1
        MpvPicture(
            engine,
            if (c.showGuide) Modifier.align(Alignment.TopEnd).padding(top = 20.dp, end = 24.dp).size(width = 400.dp, height = 225.dp)
                .clip(RoundedCornerShape(DS.RadiusM))
            else if (split) Modifier.align(Alignment.CenterStart).fillMaxHeight().fillMaxWidth(0.5f)
            else Modifier.fillMaxSize(),
        )
        // Dual view (W5b): the second channel beside or inside the picture, on its own mpv
        if (second != null) SecondStream(
            second, split, DualPrefs.audioSecond,
            if (split) Modifier.align(Alignment.CenterEnd).fillMaxHeight().fillMaxWidth(0.5f) else pipModifier(),
        )
        // The mouse (W3): on the bare picture a click is OK, the right button long OK, the wheel changes the live channel.
        // Here only the click on the picture beside an open bar, menu or list, which closes it
        Box(
            Modifier.fillMaxSize().pointerInput(Unit) {
                detectTapGestures(onTap = {
                    when {
                        c.panel != Panel.NONE -> c.closeAllPanels()
                        c.showChannels -> {
                            c.showCats = false
                            c.showChannels = false
                        }
                        c.showGuide -> {}
                        c.controls -> c.controls = false
                        else -> c.key(PlayerKey.OK)
                    }
                })
            }
        )

        // ---------------------------------------------------------------- Messages
        if (c.loading && c.message == null && !c.showGuide) {
            PlayerLoading(Modifier.align(Alignment.Center)) { c.flash == null && c.seekTarget < 0 }
        }
        val text = if (c.noAddress) STALKER_NO_ADDRESS else c.message?.text
        if (text != null && !Boomer.enabled && !c.showGuide) {
            val help = HelpLinkLogic.forPlayer(text, c.message?.helpCode?.let { text to it })
            PlayerMessage(
                text, Modifier.align(Alignment.Center), detail = if (c.noAddress) StalkerApi.lastDetail else "", big = true,
                action = if (!c.stuck && help == null) null else ({
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (c.stuck) RecoveryButtons(c.stuckChoices(), focus.stuck, { stuckIndex = it }, c::choose)
                        help?.let { target -> PillButton("Hilfe") { openHelp(ctx, target) } }
                    }
                }),
            )
        }
        c.flash?.let { PlayerFlash(it.icon, it.text, Modifier.align(Alignment.Center)) }
        if (!cur.live) SeekCard(c, Modifier.align(Alignment.Center))
        if (AppSettings.showInfo && !c.showGuide && !cur.live && !c.controls && c.infoShown) {
            c.picture?.let {
                Text(
                    it.line, color = PT.T2, fontSize = DS.TextSmall, fontWeight = FontWeight.Medium, style = TNUM, raw = true,
                    modifier = Modifier.align(Alignment.TopEnd).padding(end = PT.MarginX, top = PT.MarginY)
                        .playerSurface(DS.RadiusBadge).padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
        if (epBanner && !Boomer.enabled && !c.controls && c.panel == Panel.NONE && !c.showGuide && !cur.live) {
            Column(
                Modifier.align(Alignment.TopStart).padding(start = PT.MarginX, top = PT.MarginY)
                    .widthIn(max = 640.dp).playerSurface(DS.RadiusKey).padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text("Staffel " + cur.season + " · Folge " + cur.episode, color = PT.T2, fontSize = DS.TextHint, fontWeight = FontWeight.SemiBold)
                epName?.let { Text(it, color = Color.White, fontSize = DS.TextLead, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, raw = true) }
            }
        }
        if (!c.controls && !cur.live) {
            MiniSeekDock({ (c.miniBar || c.seekTarget >= 0) && c.dur > 0 }, { shownPosition(c) }, { c.dur }, { c.buffered }, { c.segs })
        }
        val top = if (!c.controls) PT.MarginY else if (cur.live) 150.dp else 196.dp
        c.note?.takeIf { !Boomer.enabled }?.let {
            PlayerMessage(it, Modifier.align(Alignment.TopCenter).padding(top = top + 48.dp), icon = AIcon.Info)
        }
        if (c.digits.isNotEmpty()) {
            Text(
                c.digits, color = Color.White, fontSize = 56.sp, fontWeight = FontWeight.Bold, style = TNUM, raw = true,
                modifier = Modifier.align(Alignment.TopEnd).padding(top = PT.MarginY, end = PT.MarginX)
                    .playerSurface().padding(horizontal = 28.dp, vertical = 10.dp)
            )
        }
        if (c.banner && cur.live && !Boomer.enabled && !c.controls && !c.showChannels && !c.showGuide) {
            LiveBanner(item, cur.title, c.channelNumber, c.epg, Modifier.align(Alignment.BottomStart))
        }
        if (Boomer.enabled) BoomerPlayerOverlay(
            cur.title, c.request, live = c.isLiveNow, paused = c.paused, failed = c.noAddress || c.message?.final == true,
            keys = BoomerPlayerKeys({ leave() }, { c.togglePlay() }, { d -> if (c.cur.live) c.zap(d) else c.step(d) })
        )
        if ((AppSettings.clockOn || AppSettings.endOverlayOn) && !c.controls && c.panel == Panel.NONE) {
            POverlays({ shownPosition(c) }, { c.dur }) { SPEEDS[c.speedIndex] }
        }

        // ---------------------------------------------------------------- Skip and next episode
        val segment = c.activeSegment?.takeIf { c.segShown || c.controls }
        if ((segment != null || c.showNextCard) && !Boomer.enabled && !obstructed) {
            Column(
                Modifier.align(Alignment.BottomEnd).padding(end = PT.MarginX, bottom = if (!c.controls) 84.dp else 188.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Only one button: the credits marker and "Next episode" mean the same
                val outro = segment != null && segment.label.startsWith("Abspann") && c.hasNext
                if (segment != null && !outro) PSkipPill(segment.label + (if (!c.controls) "  (OK)" else "")) { c.skipSegment(segment) }
                if (outro || (c.showNextCard && !c.controls)) {
                    NextPill({ (c.dur - c.pos).coerceAtLeast(0L) }, AppSettings.autoNext, !c.controls) { c.nextEpisode() }
                }
            }
        }

        // ---------------------------------------------------------------- Control bar
        AnimatedVisibility(
            visible = c.controls && !c.showGuide,
            modifier = Modifier.fillMaxSize(),
            enter = if (DevicePerf.reduceVisuals) EnterTransition.None else fadeIn(tween(160)),
            exit = if (DevicePerf.reduceVisuals) ExitTransition.None else fadeOut(tween(120))
        ) {
            Box(Modifier.fillMaxSize()) {
                if (cur.live) LiveHead(c) else FilmHead(c, epName)
                Row(
                    Modifier.align(Alignment.TopEnd).padding(end = PT.MarginX, top = PT.MarginY),
                    horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically
                ) {
                    if (cur.live && Recorder.isRecording(cur.itemId)) PRecChip()
                    if (cur.live) LiveChipSlot { c.behindSec }
                    else c.picture?.badges?.forEachIndexed { i, b -> PChip(b, filled = i == 0 && b == "4K", raw = true) }
                }
                var label by remember { mutableStateOf("") }
                val fade = if (cur.live) LIVE_FADE else BAR_FADE
                Column(
                    Modifier.align(Alignment.BottomCenter).fillMaxWidth().playerFoot(fade)
                        .padding(start = PT.MarginX, end = PT.MarginX, top = fade, bottom = if (cur.live) PT.MarginY else PT.FilmMarginY)
                ) {
                    if (cur.live) LiveKeys(c, focus, { label = it }) { scope.launch { c.rewindLive() } }
                    else FilmKeys(c, focus) { label = it }
                }
                // The line about the keys, at the bottom left, as in PlayerScreen
                PKeyHints(
                    if (cur.live) "Links: Senderliste  ·  Rechts: TV-Guide  ·  Hoch und Runter wechseln den Sender" else label,
                    stacked = !cur.live, modifier = Modifier.align(Alignment.BottomStart)
                )
            }
        }

        // ---------------------------------------------------------------- Channel list and TV guide
        // T-525: the guide's categories, ready before it opens; only once the channel plays and nothing is pressed
        if (cur.live) {
            val all = overlayChannels(liveAll)
            GuideCatsPrewarm(all.ifEmpty { liveAll.ifEmpty { c.zapSrc } }, channel = cur.url, plays = !c.loading)
        }
        if (c.showChannels) {
            ChannelOverlay(
                overlayChannels(liveAll), cur.itemId, item,
                c.chanCat, { c.chanCat = it },
                c.showCats, { c.showCats = it },
                c.focusedCh, { c.focusedCh = it },
                c.inHeader, { c.inHeader = it },
                focus.channels, focus.categories, focus.header,
                { c.showChannels = false }
            ) { picked, list -> c.pickFromList(picked, list) }
        }
        if (c.showGuide) {
            val all = overlayChannels(liveAll)
            Guide(
                c.zapSrc, cur.itemId, focus.guide, onClose = { c.showGuide = false }, onArchive = { ch, e -> c.playArchive(ch, e) },
                all = all.ifEmpty { liveAll.ifEmpty { c.zapSrc } }, onPickIn = { ch, source -> c.switchTo(ch, source) },
                onSettings = { openLiveSettings(); leave() }
            ) { c.switchTo(it, c.zapSrc) }
        }

        // ---------------------------------------------------------------- Menus
        if (c.panel != Panel.NONE) PlayerPanel(c, focus, liveAll)
    }
}

internal fun shownPosition(c: PlayerController): Long = if (c.seekTarget >= 0) c.seekTarget else c.pos

/** Only direction and the collected time ("+0:30"), as PlayerScreen's seek card. */
@Composable
private fun SeekCard(c: PlayerController, modifier: Modifier) {
    if (c.seekTarget < 0) return
    val delta = c.seekTarget - c.seekStart
    Row(
        modifier.playerSurface().padding(horizontal = 22.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
    ) {
        PlayerIcon(if (delta >= 0) PIcon.Forward else PIcon.Replay, Color.White, size = 32.dp)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(fmtDelta(delta), color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold, style = TNUM, maxLines = 1, raw = true)
            if (c.seekLevel > 0) Text("Schnell " + "»".repeat(c.seekLevel), color = Accent2, fontSize = DS.TextHint, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

/** The channel and its programme at the top left. */
@Composable
private fun BoxScope.LiveHead(c: PlayerController) {
    Box(
        Modifier.align(Alignment.TopStart).fillMaxWidth().playerHead(LIVE_FADE)
            .padding(start = PT.MarginX, top = PT.MarginY, end = 220.dp, bottom = LIVE_FADE)
    ) { LiveInfoBlock(c.currentItem, c.cur.title, c.channelNumber, c.epg) }
}

@Composable
private fun BoxScope.FilmHead(c: PlayerController, epName: String?) {
    val cur = c.cur
    val base = if (cur.season > 0 && cur.episode > 0) cur.title.substringBeforeLast(" S" + cur.season + "E" + cur.episode) else cur.title
    Column(
        Modifier.align(Alignment.TopStart).fillMaxWidth().playerHead(56.dp).padding(start = PT.MarginX, top = PT.MarginY, end = 360.dp, bottom = 64.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(base, color = Color.White, fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, raw = cur.archive != null)
        cur.archive?.let { a ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                PChip("Archiv", icon = AIcon.Catchup)
                PChip(a.chTitle, raw = true)
                PChip(dayLabel(a.prog.start) + "  " + hhmm(a.prog.start) + "–" + hhmm(a.prog.end), raw = true)
            }
        }
        if (cur.season > 0 && cur.episode > 0) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                PChip("Staffel " + cur.season)
                PChip("Folge " + cur.episode)
            }
            epName?.let { Text(it, color = PT.T2, fontSize = DS.TextLead, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, raw = true) }
        }
    }
}

/** The recently watched channels and the keys of the live player. */
@Composable
private fun LiveKeys(c: PlayerController, focus: PlayerFocus, setLabel: (String) -> Unit, rewind: () -> Unit) {
    val ctx = LocalContext.current
    val cur = c.cur
    val item = c.currentItem
    RecentChannelsRow(c.liveAll, cur.itemId) { c.switchTo(it, c.zapSrc) }
    Row(
        Modifier.fillMaxWidth().offset(x = (-6).dp).horizontalScroll(rememberScrollState()).onPreviewKeyEvent { e ->
            if (e.type == KeyEventType.KeyDown && e.key == Key.DirectionDown) {
                c.controls = false
                true
            } else false
        }.padding(start = 6.dp, end = 6.dp, bottom = PT.LabelLine),
        horizontalArrangement = Arrangement.spacedBy(PT.BtnGap), verticalAlignment = Alignment.CenterVertically
    ) {
        val hasCatchup = Catchup.has(item)
        val rewindable = c.shiftable || (hasCatchup && cur.archive == null)
        val stepS = (c.seekStepMs / 1000).toString()
        val shown = PlayerButtonPrefs.live.filter { id ->
            when (id) {
                PlayerButtonsLogic.BACKLIVE, PlayerButtonsLogic.FAV, PlayerButtonsLogic.TRACKS, PlayerButtonsLogic.ASPECT -> true
                PlayerButtonsLogic.FROMSTART, PlayerButtonsLogic.ARCHIVE -> hasCatchup
                PlayerButtonsLogic.QUALITY -> c.sourceChoices().size > 1
                PlayerButtonsLogic.REC -> c.canRecord
                PlayerButtonsLogic.SECOND -> true
                // Score overlay and external player are not part of the Windows version yet
                else -> false
            }
        }
        val first = if (rewindable) "seekback" else "list"
        fun firstMod(id: String): Modifier = if (id == first) Modifier.focusRequester(focus.liveFirst) else Modifier

        if (rewindable) {
            PDiscButton(firstMod("seekback"), label = "$stepS Sekunden zurück", onLabel = setLabel, onClick = {
                if (c.shiftable) c.shift(-1) else rewind()
            }) { PlayerIcon(PIcon.Replay, it) }
        }
        if (c.shiftable) {
            PDiscButton(label = "$stepS Sekunden vor", onLabel = setLabel, onClick = { c.shift(1) }) { PlayerIcon(PIcon.Forward, it) }
        }
        // By mouse: the channel list and the TV guide are on Left and Right of the keyboard
        PDiscButton(firstMod("list"), label = "Senderliste", caption = "Senderliste", onLabel = setLabel, onClick = { c.controls = false; c.openChannels() }) {
            AppIcon(AIcon.Lists, it, size = 26.dp)
        }
        PDiscButton(label = "TV-Guide", caption = "TV-Guide", onLabel = setLabel, onClick = { c.openGuide() }) { AppIcon(AIcon.Grid, it, size = 26.dp) }
        for (id in shown) when (id) {
            PlayerButtonsLogic.BACKLIVE -> PDiscButton(label = "Zurück zu Live", caption = "Zurück zu Live", onLabel = setLabel, onClick = {
                c.goLive()
                c.setPlaying(true)
                c.controls = false
                c.flashText("LIVE")
            }) { PlayerIcon(PIcon.Play, it) }
            PlayerButtonsLogic.REC -> {
                val recOn = Recorder.isRecording(cur.itemId)
                val name = if (recOn) "Aufnahme beenden" else "Aufnehmen"
                PDiscButton(firstMod(id), label = name, caption = name, on = recOn, onLabel = setLabel, onClick = c::toggleRecording) { tint ->
                    Box(Modifier.size(20.dp).clip(CircleShape).background(if (recOn) DS.Error else tint))
                }
            }
            PlayerButtonsLogic.FROMSTART -> PDiscButton(label = "Von Anfang an", caption = "Von Anfang an", onLabel = setLabel, onClick = {
                val show = Epg.current(c.epg)
                if (item != null && show != null) c.playArchive(item, show) else c.flashText("Kein Programm bekannt")
            }) { AppIcon(AIcon.Catchup, it, size = 26.dp) }
            PlayerButtonsLogic.ARCHIVE -> PDiscButton(Modifier.focusRequester(focus.buttons.getValue(Panel.ARCHIVE)), label = "Archiv: verpasste Sendungen", caption = "Archiv", onLabel = setLabel, onClick = { c.openPanel(Panel.ARCHIVE) }) {
                AppIcon(AIcon.History, it, size = 26.dp)
            }
            PlayerButtonsLogic.FAV -> Box {
                var menu by remember { mutableStateOf(false) }
                val fav = Library.isFav(cur.itemId)
                PDiscButton(
                    label = if (ChannelLists.lists.isNotEmpty()) "Favoriten & Listen" else if (fav) "Aus Favoriten entfernen" else "Zu Favoriten hinzufügen",
                    caption = "Favoriten", on = fav, onLabel = setLabel,
                    onClick = { if (ChannelLists.lists.isNotEmpty() && item != null) menu = true else Library.toggleFav(ctx, cur.itemId) }
                ) { PlayerIcon(if (fav) PIcon.StarOn else PIcon.StarOff, it) }
                if (menu && item != null) ChannelMenu(item, null, null) { menu = false }
            }
            PlayerButtonsLogic.SECOND -> PDiscButton(Modifier.focusRequester(focus.buttons.getValue(Panel.SECOND)).then(firstMod(id)), label = "Zusatzbild", caption = "Zusatzbild", on = c.dual.second != null, onLabel = setLabel, onClick = {
                if (c.dual.second == null) c.chooseSecond() else c.openPanel(Panel.SECOND)
            }) { AppIcon(AIcon.Layers, it, size = 26.dp) }
            PlayerButtonsLogic.TRACKS -> {
                val name = if (hasSubtitles(c)) "Audio & Untertitel" else "Audio"
                PDiscButton(Modifier.focusRequester(focus.buttons.getValue(Panel.TRACKS)), label = name, caption = name, onLabel = setLabel, onClick = { c.openPanel(Panel.TRACKS) }) {
                    PlayerIcon(PIcon.AudioSubs, it)
                }
            }
            PlayerButtonsLogic.QUALITY -> PDiscButton(Modifier.focusRequester(focus.buttons.getValue(Panel.QUALITY)), label = "Qualität", caption = "Qualität", onLabel = setLabel, onClick = { c.openPanel(Panel.QUALITY) }) {
                AppIcon(AIcon.Sliders, it, size = 26.dp)
            }
            PlayerButtonsLogic.ASPECT -> PDiscButton(Modifier.focusRequester(focus.buttons.getValue(Panel.ASPECT)), label = "Bildformat", caption = "Bildformat", on = c.aspect != 0, onLabel = setLabel, onClick = { c.openPanel(Panel.ASPECT) }) {
                PlayerIcon(PIcon.Aspect, it)
            }
        }
        PDiscButton(Modifier.focusRequester(focus.buttons.getValue(Panel.MENU)), label = "Einstellungen", caption = "Einstellungen", onLabel = setLabel, onClick = { c.openPanel(Panel.MENU) }) {
            PlayerIcon(PIcon.Settings, it)
        }
    }
    Spacer(Modifier.height(24.dp))
}

/** Timeline and keys of a movie, an episode or an archive show. */
@Composable
private fun FilmKeys(c: PlayerController, focus: PlayerFocus, setLabel: (String) -> Unit) {
    val cur = c.cur
    val stepS = (c.seekStepMs / 1000).toString()
    // Down from the timeline goes back to the key the focus came from
    var lastKey by remember { mutableStateOf<FocusRequester?>(null) }

    @Composable
    fun Modifier.remembered(): Modifier {
        val own = remember { FocusRequester() }
        return focusRequester(own).onFocusChanged { if (it.isFocused) lastKey = own }
    }
    PSeekBar(
        Modifier.fillMaxWidth().focusRequester(focus.seek),
        pos = { shownPosition(c) }, dur = { c.dur }, buffered = { c.buffered }, segs = { c.segs },
        scrubbing = { c.seekTarget >= 0 },
        onFocus = { if (it) setLabel("Zeitleiste  ·  Links/Rechts = $stepS s springen  ·  Halten = weiter springen") },
        onDown = {
            val back = lastKey
            runCatching { focus.play.requestFocus() }
            if (back != null) runCatching { back.requestFocus() }
        },
        onSeekKey = { c.step(it) },
        onRepeat = { c.holdSeek(it) },
        onTouchSeek = { x, width -> if (width > 0 && c.dur > 0) c.seekTo((c.dur * (x / width).coerceIn(0f, 1f)).toLong()) }
    )
    PTimeRow({ shownPosition(c) }, { c.dur }, if (AppSettings.showEndTime) ({ PEndsAt({ shownPosition(c) }, { c.dur }) { SPEEDS[c.speedIndex] } }) else null)
    Spacer(Modifier.height(8.dp))
    val archive = cur.archive != null
    val previous = c.previousShow
    val next = c.nextShow
    val previousEpisode = if (c.hasPrevious) c.episodes[c.episodeIndex - 1] else null
    val nextEpisode = if (c.hasNext) c.episodes[c.episodeIndex + 1] else null
    val previousLabel = if (archive) (previous?.let { "Vorherige Sendung: " + hhmm(it.start) + "  " + it.title } ?: "Vorherige Sendung")
        else previousEpisode?.let { "Vorherige Folge: Staffel " + it.season + ", Folge " + it.num } ?: "Vorherige Folge"
    val nextLabel = if (archive) (next?.let { "Nächste Sendung: " + hhmm(it.start) + "  " + it.title } ?: "Nächste Sendung: Live")
        else nextEpisode?.let { "Nächste Folge: Staffel " + it.season + ", Folge " + it.num } ?: "Nächste Folge"
    Box(
        Modifier.fillMaxWidth().onPreviewKeyEvent { e ->
            if (e.type == KeyEventType.KeyDown && e.key == Key.DirectionUp) {
                runCatching { focus.seek.requestFocus() }
                true
            } else if (e.type == KeyEventType.KeyDown && e.key == Key.DirectionDown) {
                c.controls = false
                true
            } else false
        }
    ) {
        PFilmKeys(
            Modifier.fillMaxWidth().heightIn(min = PT.FilmBtnPrimary),
            gap = PT.FilmBtnGap,
            sideGap = PT.FilmBtnGap,
            transport = {
                PDiscButton(Modifier.remembered(), size = PT.FilmBtn, compact = true, enabled = if (archive) previous != null else c.hasPrevious, label = previousLabel, onLabel = setLabel, onClick = {
                    if (archive) c.previousInArchive() else c.previousEpisode()
                }) { PlayerIcon(PIcon.PrevEp, it) }
                PDiscButton(Modifier.remembered(), size = PT.FilmBtn, compact = true, label = "$stepS Sekunden zurück", onLabel = setLabel, onClick = { c.jump(-1) }) { color ->
                    Box(contentAlignment = Alignment.Center) {
                        PlayerIcon(PIcon.Replay, color, size = 30.dp)
                        Text(stepS, color = color, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.offset(y = 2.dp), raw = true)
                    }
                }
                PDiscButton(
                    Modifier.focusRequester(focus.play).remembered(), size = PT.FilmBtnPrimary, compact = true, main = true,
                    label = if (c.paused) "Abspielen" else "Pause", onLabel = setLabel, onClick = { c.togglePlay() }
                ) { PlayerIcon(if (c.paused) PIcon.Play else PIcon.Pause, it, size = 32.dp) }
                PDiscButton(Modifier.remembered(), size = PT.FilmBtn, compact = true, label = "$stepS Sekunden vor", onLabel = setLabel, onClick = { c.jump(1) }) { color ->
                    Box(contentAlignment = Alignment.Center) {
                        PlayerIcon(PIcon.Forward, color, size = 30.dp)
                        Text(stepS, color = color, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.offset(y = 2.dp), raw = true)
                    }
                }
                PDiscButton(Modifier.remembered(), size = PT.FilmBtn, compact = true, enabled = archive || c.hasNext, label = nextLabel, onLabel = setLabel, onClick = {
                    if (archive) c.nextInArchive() else c.nextEpisode()
                }) { PlayerIcon(PIcon.NextEp, it) }
            },
            side = {
                if (archive) {
                    PDiscButton(Modifier.remembered(), size = PT.FilmBtn, compact = true, label = "Zurück zu Live", caption = "Zurück zu Live", onLabel = setLabel, onClick = { c.backToLive() }) {
                        AppIcon(AIcon.Live, it, size = 26.dp)
                    }
                    PDiscButton(Modifier.focusRequester(focus.buttons.getValue(Panel.ARCHIVE)).remembered(), size = PT.FilmBtn, compact = true, label = "Archiv: verpasste Sendungen", caption = "Archiv", onLabel = setLabel, onClick = { c.openPanel(Panel.ARCHIVE) }) {
                        AppIcon(AIcon.History, it, size = 26.dp)
                    }
                }
                PDiscButton(Modifier.focusRequester(focus.buttons.getValue(Panel.TRACKS)).remembered(), size = PT.FilmBtn, compact = true, label = "Audio & Untertitel", caption = "Audio & Untertitel", onLabel = setLabel, onClick = { c.openPanel(Panel.TRACKS) }) {
                    PlayerIcon(PIcon.AudioSubs, it)
                }
                if (c.episodes.size > 1) {
                    PDiscButton(Modifier.focusRequester(focus.buttons.getValue(Panel.EPISODES)).remembered(), size = PT.FilmBtn, compact = true, label = "Folgen", caption = "Folgen", onLabel = setLabel, onClick = { c.openPanel(Panel.EPISODES) }) {
                        PlayerIcon(PIcon.Episodes, it)
                    }
                }
                PDiscButton(Modifier.focusRequester(focus.buttons.getValue(Panel.MENU)).remembered(), size = PT.FilmBtn, compact = true, label = "Einstellungen", caption = "Einstellungen", onLabel = setLabel, onClick = { c.openPanel(Panel.MENU) }) {
                    PlayerIcon(PIcon.Settings, it)
                }
            }
        )
    }
    Spacer(Modifier.height(PT.LabelLine))
}
