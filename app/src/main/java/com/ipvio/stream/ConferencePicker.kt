package com.ipvio.stream

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/** The games of the running conference and the most tiles it may have. */
private class Running(val channels: List<Item>, val max: Int)

/**
 * T-746: the key "Conference" of the Live tab with its two windows, the choice of the games and the pictures. [games] are the games
 * of the tab under the filter of the hub. Channels are only read as far as they are already there ([HubCtx.chansShown]), so
 * nothing is matched on the main thread.
 */
@Composable
internal fun HubConference(games: List<SportData.Game>, hub: HubCtx, height: Dp = 28.dp) {
    val ordered = ConferenceLogic.order(games, { it.state == 1 }, { SportHubFavs.isFavGame(it) }, { popularity(it) }, { it.start })
    val channelsOf: (SportData.Game) -> List<Item> = { hub.chansShown(it) }
    val offered = ConferenceLogic.offered(assignChannels(ordered, channelsOf))
    var picking by remember { mutableStateOf(false) }
    var running by remember { mutableStateOf<Running?>(null) }
    val key = remember { FocusRequester() }
    var closed by remember { mutableIntStateOf(0) }
    val touch = isTouch()
    // After closing, the cursor goes back to the key; if the games are over meanwhile, to the tab
    LaunchedEffect(closed) {
        if (closed == 0 || touch) return@LaunchedEffect
        delay(120)
        if (!focusSoon(600) { runCatching { key.requestFocus() }.getOrDefault(false) }) runCatching { ContentFocus.req.requestFocus() }
    }
    Box(Modifier.handsOverToTab(offered)) { if (offered) HubChip("Konferenz", null, false, Modifier.padding(end = 6.dp).focusRequester(key), aicon = AIcon.Grid, translate = true, height = height) { picking = true } }
    if (picking) ConferencePicker(ordered, channelsOf, onClose = { picking = false; closed++ }) { channels, max ->
        // No other picture and no kept player beside the tiles
        PlayerHandover.releaseKept("conference")
        LivePreviewHub.stopNow()
        picking = false
        running = Running(channels, max)
    }
    running?.let { r -> MultiViewScreen(hub.live, r.channels, r.max) { running = null; closed++ } }
}

/** One channel per game, none twice ([ConferenceLogic.assign]). */
private fun assignChannels(games: List<SportData.Game>, channelsOf: (SportData.Game) -> List<Item>) =
    ConferenceLogic.assign(games, channelsOf, { it.id }, { it.url })

/** The choice of the games: running games with score and channel, ticked in the order in which their pictures start. */
@Composable
private fun ConferencePicker(
    games: List<SportData.Game>, channelsOf: (SportData.Game) -> List<Item>, onClose: () -> Unit, onStart: (List<Item>, Int) -> Unit
) {
    val ctx = LocalContext.current
    var tryAnyway by remember { mutableStateOf(false) }
    val recordings = Recorder.active.filter { it.running }.map { it.channelId }.distinct().size
    val limit = ConferenceLogic.limit(lastMaxConnections, recordings, Mem.tier(ctx) == 0, tryAnyway)
    fun suggest(max: Int) = ConferenceLogic.suggested(assignChannels(games, channelsOf), max).map { it.key }
    var chosen by remember { mutableStateOf(suggest(limit.max)) }
    val byKey = games.associateBy { it.key }
    // A game that ended meanwhile drops out of the choice
    val ticked = chosen.filter { it in byKey }.take(limit.max)
    val tickedGames = ticked.mapNotNull { byKey[it] }
    val channels = assignChannels(tickedGames, channelsOf).mapNotNull { a -> a.channel?.let { a.game.key to it } }.toMap()
    // Games without a channel are not listed
    val rows = games.filter { it.key in ticked || channelsOf(it).isNotEmpty() }
    val canStart = channels.size >= ConferenceLogic.MIN
    AppDialog(onClose) {
        val first = rememberStartFocus(limit.max == 0)
        WindowCard(620.dp, gap = 10.dp, padding = PaddingValues(18.dp)) {
            WindowTitle("Konferenz")
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                if (limit.max > 0) Note("${ticked.size} von ${limit.max} gewählt")
                Note(when (limit.reason) {
                    ConferenceLogic.Reason.FOUR -> CONF_FOUR
                    ConferenceLogic.Reason.WEAK_DEVICE -> CONF_WEAK
                    ConferenceLogic.Reason.LOGIN -> conferenceLogin(lastMaxConnections)
                    ConferenceLogic.Reason.LOGIN_TOO_FEW -> CONF_TOO_FEW
                })
                if (recordings > 0) Note(CONF_RECORDING)
                if (limit.max > 0 && !canStart) Note(CONF_PICK_TWO)
            }
            if (limit.max > 0) LazyColumn(Modifier.weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                itemsIndexed(rows, key = { _, g -> g.key }) { i, g ->
                    val place = ticked.indexOf(g.key)
                    val channel = if (place >= 0) channels[g.key] else assignChannels(tickedGames + g, channelsOf).lastOrNull()?.takeIf { it.game.key == g.key }?.channel
                    GameRow(g, channel, place, if (i == 0 && !canStart) Modifier.focusRequester(first) else Modifier) {
                        chosen = ConferenceLogic.toggle(ticked, g.key, limit.max, channel != null)
                    }
                }
            }
            WindowButtons {
                if (limit.max == 0) {
                    PillButton("Abbrechen", Modifier.focusRequester(first)) { onClose() }
                    PillButton(CONF_TRY) {
                        tryAnyway = true
                        chosen = suggest(ConferenceLogic.SMALL)
                    }
                } else {
                    if (canStart) PillButton("Starten", Modifier.focusRequester(first), light = true) {
                        onStart(tickedGames.mapNotNull { channels[it.key] }, limit.max)
                    }
                    PillButton("Abbrechen") { onClose() }
                }
            }
        }
    }
}

@Composable
private fun Note(text: String) = Text(text, color = Tok.TextMid, fontSize = DS.TextSmall, lineHeight = 17.sp)

/** One running game of the choice: the two teams and the score, below it the channel; at the right the number of its picture. */
@Composable
private fun GameRow(g: SportData.Game, channel: Item?, place: Int, modifier: Modifier, onClick: () -> Unit) {
    val score = if (g.solo) null else SportFilterLogic.scoreParts(SportHubPrefs.hideResults, g.state, g.home.score, g.away.score)
    QuickRow(modifier, role = Role.Checkbox, onClick = onClick) { f ->
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(raw = true, text = gameTitle(g) + if (score == null) "" else " · " + score.first + " : " + score.second,
                color = Tok.TextHi, fontSize = DS.TextBody, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(raw = channel != null, text = channel?.title ?: CONF_TAKEN,
                color = if (f) Color.White else Tok.TextMid, fontSize = DS.TextSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (place >= 0) {
            AppIcon(AIcon.Check, if (f) Color.White else Accent2, size = 18.dp)
            Text(raw = true, text = (place + 1).toString(), color = Tok.TextHi, fontSize = DS.TextBody, fontWeight = FontWeight.Bold)
        }
    }
}
