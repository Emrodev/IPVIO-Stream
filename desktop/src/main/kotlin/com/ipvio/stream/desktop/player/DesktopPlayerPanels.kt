package com.ipvio.stream.desktop.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.ipvio.stream.AIcon
import com.ipvio.stream.ASPECTS
import com.ipvio.stream.AppNav
import com.ipvio.stream.AppSettings
import com.ipvio.stream.ArchivePanel
import com.ipvio.stream.AreaSource
import com.ipvio.stream.AvDelayPanel
import com.ipvio.stream.Catchup
import com.ipvio.stream.ClockPanel
import com.ipvio.stream.DeadLinks
import com.ipvio.stream.EndTimePanel
import com.ipvio.stream.EpisodesPanel
import com.ipvio.stream.Item
import com.ipvio.stream.MenuEntry
import com.ipvio.stream.PChoiceList
import com.ipvio.stream.PColumnHeader
import com.ipvio.stream.PPanelRow
import com.ipvio.stream.PSimplePanel
import com.ipvio.stream.PT
import com.ipvio.stream.Panel
import com.ipvio.stream.DualPrefs
import com.ipvio.stream.PlayerMenuLogic
import com.ipvio.stream.PlayerOverlayFilterLogic
import com.ipvio.stream.PlayerSync
import com.ipvio.stream.PlaylistMode
import com.ipvio.stream.PlaylistStore
import com.ipvio.stream.QuickPanelLogic
import com.ipvio.stream.SLEEP_MIN
import com.ipvio.stream.SPEEDS
import com.ipvio.stream.SectionSourceLogic
import com.ipvio.stream.SeekStepPanel
import com.ipvio.stream.SettingsNav
import com.ipvio.stream.SubDelayPanel
import com.ipvio.stream.SubStylePanel
import com.ipvio.stream.speedLabel
import com.ipvio.stream.SubSearchLogic
import com.ipvio.stream.desktop.player.subsearch.SubSearchMenu
import com.ipvio.stream.desktop.player.subsearch.SubSearchRules

/** The channel list and the guide follow the playlists chosen for Live TV. */
@Composable
internal fun overlayChannels(liveAll: List<Item>): List<Item> {
    val ctx = LocalContext.current
    val sources = remember(AreaSource.version, PlaylistMode.version, PlaylistStore.sourceNames) { AreaSource.sources(ctx, SectionSourceLogic.SECTION_LIVE) }
    return remember(liveAll, sources) { PlayerOverlayFilterLogic.filter(liveAll, sources) { it.src } }
}

/** The guide's settings key: Settings > Live TV opens when the player is left. */
internal fun openLiveSettings() {
    SettingsNav.openPage = QuickPanelLogic.PAGE_LIVE
    AppNav.settingsAfterPlayer = true
}

/** mpv lists a closed caption track for nearly every video, also without captions: it alone does not count as subtitles. */
internal fun realSubtitles(tracks: List<MpvTrack>): Boolean =
    tracks.any { it.type == MpvTracks.SUB && !(it.codec == CAPTION_CODEC && it.lang == null && it.title == null) }

private const val CAPTION_CODEC = "eia_608"

@Composable
internal fun hasSubtitles(c: PlayerController): Boolean = remember(c.tracksVersion) { realSubtitles(c.playback.tracks()) }

/** The open menu of the player; what stands in "Settings" comes from IPVIO's PlayerMenuLogic. */
@Composable
internal fun BoxScope.PlayerPanel(c: PlayerController, focus: PlayerFocus, liveAll: List<Item>) {
    val ctx = LocalContext.current
    val sub = c.panelParent != Panel.NONE
    val back = if (sub) "Links = zurück" else "Zurück schließt das Menü"
    val close = { c.closePanel() }
    when (c.panel) {
        Panel.TRACKS -> TracksMenu(c, focus, back, sub)
        Panel.QUALITY -> PSimplePanel(440.dp, "Videoqualität", back, close, leftBack = sub, scroll = true) {
            val sources = c.sourceChoices()
            Column(Modifier.verticalScroll(rememberScrollState())) {
                val current = sources.indexOfFirst { it.url == c.cur.url }.coerceAtLeast(0)
                if (sources.size < 2) {
                    PPanelRow("Keine Auswahl verfügbar (feste Qualität).", false, Modifier.focusRequester(focus.panel)) { c.closePanel() }
                } else sources.forEachIndexed { i, a ->
                    PPanelRow(
                        a.label.ifBlank { a.quality ?: "Quelle ${i + 1}" }, i == current,
                        if (i == current) Modifier.focusRequester(focus.panel) else Modifier,
                        trailingIcon = if (DeadLinks.isDead(a.url)) AIcon.Warning else null, raw = a.label.isNotBlank(),
                    ) {
                        c.chooseSource(a.url)
                        c.closePanel()
                    }
                }
            }
        }
        Panel.ARCHIVE -> {
            val channels = remember(c.zapSrc, liveAll, Catchup.version) { c.zapSrc.filter { Catchup.has(it) }.ifEmpty { liveAll.filter { Catchup.has(it) } } }
            ArchivePanel(c.currentItem, channels, c.cur.archive?.prog?.start, focus.panel, close) { channel, show -> c.playArchive(channel, show) }
        }
        Panel.SPEED -> PSimplePanel(400.dp, "Wiedergabe-Tempo", back, close, leftBack = sub) {
            PChoiceList(SPEEDS.map { speedLabel(it) }, c.speedIndex, focus.panel) { c.chooseSpeed(it) }
        }
        Panel.SLEEP -> PSimplePanel(400.dp, "Sleep-Timer", back, close, leftBack = sub) {
            PChoiceList(SLEEP_MIN.map { if (it == 0) "Aus" else "$it min" }, c.sleepIndex, focus.panel) { c.chooseSleep(it) }
        }
        Panel.ASPECT -> PSimplePanel(440.dp, "Bildformat", back, close, leftBack = sub) {
            PChoiceList(ASPECTS, c.aspect, focus.panel) { c.chooseAspect(it) }
        }
        Panel.CLOCK -> ClockPanel(ctx, back, sub, focus.panel, close)
        Panel.ENDOV -> EndTimePanel(ctx, back, sub, focus.panel, close)
        Panel.SUBSTYLE -> SubStylePanel(ctx, back, sub, focus.panel, close)
        Panel.SUBDELAY -> SubDelayPanel(back, sub, focus.panel, close)
        Panel.AVDELAY -> AvDelayPanel(ctx, back, sub, focus.panel, close)
        Panel.STEP -> SeekStepPanel(ctx, back, sub, focus.panel, close)
        Panel.EPISODES -> EpisodesPanel(c.episodes, c.cur.season, c.cur.episode, focus.panel, close) { episode ->
            c.closeAllPanels()
            c.controls = false
            c.playEpisode(episode)
        }
        Panel.MENU, Panel.SECOND -> key(c.panel) { SettingsMenu(c, focus, back, sub) }
        Panel.SUBSEARCH -> SubSearchMenu(
            SubSearchLogic.query(c.cur.title, c.cur.tmdbId, c.cur.season, c.cur.episode, AppSettings.subSearchLangs()),
            SubSearchRules.key(c.cur.itemId, c.cur.season, c.cur.episode), focus.panel, back, close,
            attach = { c.addSubtitle(it.file, it.lang, it.label) }, onAttached = { c.closeAllPanels() },
        )
        Panel.NONE, Panel.SECOND -> {}
    }
}

/** Sound and subtitles of the running title, read from mpv. */
@Composable
private fun BoxScope.TracksMenu(c: PlayerController, focus: PlayerFocus, back: String, sub: Boolean) {
    val tracks = remember(c.tracksVersion) { c.playback.tracks() }
    val audio = tracks.filter { it.type == MpvTracks.AUDIO }
    val subtitles = tracks.filter { it.type == MpvTracks.SUB }
    PSimplePanel(440.dp, "Audio & Untertitel", back, { c.closePanel() }, leftBack = sub, scroll = true) {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(PT.RowGap)) {
            val first = audio.indexOfFirst { it.selected }.coerceAtLeast(0)
            PColumnHeader("Audio")
            audio.forEachIndexed { i, track ->
                PPanelRow(
                    MpvTracks.label(track, i + 1), track.selected,
                    if (i == first) Modifier.focusRequester(focus.panel) else Modifier, raw = track.title != null,
                ) { c.chooseTrack(MpvTracks.AUDIO, track) }
            }
            PColumnHeader("Untertitel")
            val off = subtitles.none { it.selected }
            PPanelRow("Aus", off, if (audio.isEmpty()) Modifier.focusRequester(focus.panel) else Modifier) { c.chooseTrack(MpvTracks.SUB, null) }
            subtitles.forEachIndexed { i, track ->
                val captions = track.codec == "eia_608" && track.lang == null && track.title == null
                PPanelRow(
                    if (captions) "CC" else MpvTracks.label(track, i + 1), track.selected, raw = captions || track.title != null,
                ) { c.chooseTrack(MpvTracks.SUB, track) }
            }
            if (!c.cur.live) {
                PPanelRow("Untertitel online suchen", false, chevron = true) { c.openPanel(Panel.SUBSEARCH, Panel.TRACKS) }
            }
            PPanelRow("Untertitel-Stil", false, chevron = true) { c.openPanel(Panel.SUBSTYLE, Panel.TRACKS) }
        }
    }
}

/** The menu entries of IPVIO that work on Windows. */
internal val DESKTOP_MENU = setOf(
    PlayerMenuLogic.TRACKS, PlayerMenuLogic.ASPECT, PlayerMenuLogic.QUALITY, PlayerMenuLogic.SPEED, PlayerMenuLogic.SLEEP,
    PlayerMenuLogic.LAST_CHANNEL, PlayerMenuLogic.STEP, PlayerMenuLogic.SUB_STYLE, PlayerMenuLogic.SUB_DELAY, PlayerMenuLogic.AV_DELAY,
    PlayerMenuLogic.AUTO_NEXT, PlayerMenuLogic.SKIP_OUTRO, PlayerMenuLogic.BAR_END_TIME, PlayerMenuLogic.CLOCK, PlayerMenuLogic.END_TIME,
    PlayerMenuLogic.SECOND, PlayerMenuLogic.SECOND_SOUND, PlayerMenuLogic.SECOND_LAYOUT, PlayerMenuLogic.SECOND_SIZE,
    PlayerMenuLogic.SECOND_CORNER, PlayerMenuLogic.SECOND_SWAP, PlayerMenuLogic.SECOND_OFF,
)

@Composable
private fun BoxScope.SettingsMenu(c: PlayerController, focus: PlayerFocus, back: String, sub: Boolean) {
    val ctx = LocalContext.current
    val subtitles = hasSubtitles(c)
    val sources = c.sourceChoices().size
    val here = c.panel
    val second = here == Panel.SECOND
    PSimplePanel(440.dp, if (second) "Zusatzbild" else "Einstellungen", back, { c.closePanel() }, leftBack = sub) {
        val ids = (if (second) PlayerMenuLogic.second(DualPrefs.split == 1) else if (!c.cur.live) PlayerMenuLogic.film(c.episodes.size > 1) else PlayerMenuLogic.live(
            subtitles, quality = sources > 1, lastChannel = c.lastChannelId != null, seekable = c.shiftable || Catchup.has(c.currentItem),
            speed = false,
        )).filter { it in DESKTOP_MENU && (it != PlayerMenuLogic.QUALITY || sources > 1) }
        fun toggle(id: Int, label: String, on: Boolean) = MenuEntry(id, label, if (on) "An" else "Aus", false, on)
        val entries = ids.map { id ->
            when (id) {
                PlayerMenuLogic.TRACKS -> MenuEntry(id, if (c.cur.live && !subtitles) "Audio" else "Audio & Untertitel", null, true)
                PlayerMenuLogic.ASPECT -> MenuEntry(id, "Bildformat", ASPECTS[c.aspect].substringBefore(" ("), true)
                PlayerMenuLogic.QUALITY -> MenuEntry(id, "Videoqualität", "$sources Quellen", true)
                PlayerMenuLogic.SPEED -> MenuEntry(id, "Wiedergabe-Tempo", speedLabel(SPEEDS[c.speedIndex]), true)
                PlayerMenuLogic.SLEEP -> MenuEntry(id, "Sleep-Timer", if (c.sleepIndex == 0) "Aus" else SLEEP_MIN[c.sleepIndex].toString() + " min", true)
                PlayerMenuLogic.LAST_CHANNEL -> MenuEntry(id, "Letzter Kanal", null, false)
                PlayerMenuLogic.STEP -> MenuEntry(id, "Sprungweite", "${c.seekStepMs / 1000} s", true)
                PlayerMenuLogic.SECOND -> MenuEntry(id, "Zusatzbild", c.dual.second?.title ?: "Aus", true)
                PlayerMenuLogic.SECOND_LAYOUT -> MenuEntry(id, "Anordnung", if (DualPrefs.split == 1) "Geteilt" else "Bild-in-Bild", false)
                PlayerMenuLogic.SECOND_SOUND -> MenuEntry(id, "Ton von", if (DualPrefs.audioSecond) "Zusatzbild" else "Hauptstream", false)
                PlayerMenuLogic.SECOND_SIZE -> MenuEntry(id, "Fenstergröße", DualPrefs.SIZE_NAMES[DualPrefs.size], false)
                PlayerMenuLogic.SECOND_CORNER -> MenuEntry(id, "Position", DualPrefs.CORNER_NAMES[DualPrefs.corner], false)
                PlayerMenuLogic.SECOND_SWAP -> MenuEntry(id, "Streams tauschen", null, false)
                PlayerMenuLogic.SECOND_OFF -> MenuEntry(id, "Zusatzbild ausschalten", null, false)
                PlayerMenuLogic.SUB_STYLE -> MenuEntry(id, "Untertitel-Stil", null, true)
                PlayerMenuLogic.SUB_DELAY -> MenuEntry(id, "Untertitel-Verzögerung", PlayerSync.label(PlayerSync.subMs), true)
                PlayerMenuLogic.AV_DELAY -> MenuEntry(id, "Ton-Verzögerung", PlayerSync.label(PlayerSync.avMs), true)
                PlayerMenuLogic.AUTO_NEXT -> toggle(id, "Nächste Folge automatisch", AppSettings.autoNext)
                PlayerMenuLogic.SKIP_OUTRO -> toggle(id, "Abspann überspringen", AppSettings.autoSkipOutro)
                PlayerMenuLogic.BAR_END_TIME -> toggle(id, "Endzeit anzeigen", AppSettings.showEndTime)
                PlayerMenuLogic.CLOCK -> MenuEntry(id, "Uhrzeit im Bild", if (AppSettings.clockOn) "An" else "Aus", true)
                else -> MenuEntry(PlayerMenuLogic.END_TIME, "Endzeit im Bild", if (AppSettings.endOverlayOn) "An" else "Aus", true)
            }
        }
        val focusAt = (if (second) c.dual.menuSel else c.menuSel).coerceIn(0, entries.lastIndex)
        LazyColumn(state = rememberLazyListState(maxOf(focusAt - 3, 0)), verticalArrangement = Arrangement.spacedBy(PT.RowGap)) {
            itemsIndexed(entries) { i, e ->
                PPanelRow(
                    e.label, false, if (i == focusAt) Modifier.focusRequester(focus.panel) else Modifier.padding(0.dp),
                    trailing = e.trailing, chevron = e.chevron, tinted = true, switch = if (PlayerMenuLogic.isSwitch(e.id)) e.on else null
                ) {
                    if (second) c.dual.menuSel = i else c.menuSel = i
                    when (e.id) {
                        PlayerMenuLogic.SECOND ->
                            if (c.dual.second == null) c.chooseSecond()
                            else {
                                c.dual.menuSel = 0
                                c.openPanel(Panel.SECOND, here)
                            }
                        PlayerMenuLogic.SECOND_OFF -> {
                            c.dual.second = null
                            c.closePanel()
                        }
                        PlayerMenuLogic.SECOND_LAYOUT -> DualPrefs.set(ctx, split = 1 - DualPrefs.split)
                        PlayerMenuLogic.SECOND_SOUND -> DualPrefs.set(ctx, audio = !DualPrefs.audioSecond)
                        PlayerMenuLogic.SECOND_SIZE -> DualPrefs.set(ctx, size = (DualPrefs.size + 1) % DualPrefs.SIZES.size)
                        PlayerMenuLogic.SECOND_CORNER -> DualPrefs.set(ctx, corner = (DualPrefs.corner + 1) % DualPrefs.CORNER_NAMES.size)
                        PlayerMenuLogic.SECOND_SWAP -> c.swapSecond()
                        PlayerMenuLogic.TRACKS -> c.openPanel(Panel.TRACKS, here)
                        PlayerMenuLogic.STEP -> c.openPanel(Panel.STEP, here)
                        PlayerMenuLogic.SUB_STYLE -> c.openPanel(Panel.SUBSTYLE, here)
                        PlayerMenuLogic.QUALITY -> c.openPanel(Panel.QUALITY, here)
                        PlayerMenuLogic.SPEED -> c.openPanel(Panel.SPEED, here)
                        PlayerMenuLogic.ASPECT -> c.openPanel(Panel.ASPECT, here)
                        PlayerMenuLogic.SLEEP -> c.openPanel(Panel.SLEEP, here)
                        PlayerMenuLogic.CLOCK -> c.openPanel(Panel.CLOCK, here)
                        PlayerMenuLogic.END_TIME -> c.openPanel(Panel.ENDOV, here)
                        PlayerMenuLogic.SUB_DELAY -> c.openPanel(Panel.SUBDELAY, here)
                        PlayerMenuLogic.AV_DELAY -> c.openPanel(Panel.AVDELAY, here)
                        PlayerMenuLogic.SKIP_OUTRO -> AppSettings.setAutoOutro(ctx, !AppSettings.autoSkipOutro)
                        PlayerMenuLogic.LAST_CHANNEL -> {
                            c.closeAllPanels()
                            c.lastChannel()
                        }
                        PlayerMenuLogic.AUTO_NEXT -> AppSettings.setPlayerExtra(ctx, !AppSettings.autoNext, AppSettings.hideSec, AppSettings.showEndTime, AppSettings.autoSkipIntro)
                        PlayerMenuLogic.BAR_END_TIME -> AppSettings.setPlayerExtra(ctx, AppSettings.autoNext, AppSettings.hideSec, !AppSettings.showEndTime, AppSettings.autoSkipIntro)
                    }
                }
            }
        }
    }
}
