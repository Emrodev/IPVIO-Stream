package com.ipvio.stream

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// T-769 (#676): a channel of the playlist given to a team for good, and "Watch" on the page of the team.

/** The linked channel as found in the playlist; [channel] null = it is not there. */
private class TeamChannelFound(val link: SportTeamLinkLogic.Link, val channel: Item?)

/**
 * "Watch" and "Assign channel" on the overview of a team page. "Watch" needs no TV guide entry: these channels mostly have none. A
 * channel that is off outside match times is not tested beforehand; the player says so as for every channel.
 */
@Composable
internal fun TeamChannelRow(l: SportData.League, t: SportData.Team, hub: HubCtx) {
    val ctx = LocalContext.current
    SportHubFavs.init(ctx)
    val key = SportTeamLinkLogic.teamKey(l.sport, t.name)
    val link = SportHubFavs.links[key]
    // Looked up by name too, over the whole playlist: off the main thread
    // The last result stays while a reloaded playlist is looked through, so "Watch" does not blink away under the cursor
    val result by produceState<TeamChannelFound?>(null, link, IdentityKey(hub.live)) {
        if (link != null && hub.live.isNotEmpty()) value = TeamChannelFound(link, withContext(Dispatchers.Default) {
            SportTeamLinkLogic.resolve(link, hub.live, { it.id }, { it.title }, { it.group })
        })
    }
    val found = result?.takeIf { it.link == link }
    val channel = found?.channel
    var pick by remember { mutableStateOf(false) }
    val assign = remember { FocusRequester() }
    val scope = rememberCoroutineScope()
    val touch = isTouch()
    // "Watch" can go while the cursor is on it (the playlist no longer has the channel): the cursor takes the button next to it
    var onWatch by remember { mutableStateOf(false) }
    LaunchedEffect(channel == null) {
        if (channel == null && onWatch && !touch) focusSoon(600) { runCatching { assign.requestFocus() }.getOrDefault(false) }
        if (channel == null) onWatch = false
    }
    Column(Modifier.fillMaxWidth().padding(bottom = 4.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        KeyRow(Modifier, 9.dp) {
            // The list of the player is the category of the channel, as when it is started from Live TV
            if (channel != null) HeroButton("Ansehen", AIcon.Play, true, Modifier.onFocusChanged { if (it.isFocused) onWatch = true }, h = HUB_KEY) {
                hub.play(channel, hub.live.filter { it.group == channel.group })
            }
            HeroButton(
                if (link == null) "Sender zuordnen" else "Anderen Sender wählen", AIcon.Edit, false,
                Modifier.focusRequester(assign).onFocusChanged { if (it.isFocused) onWatch = false }, h = HUB_KEY, showText = true
            ) { pick = true }
        }
        if (channel != null) Text(raw = true, text = channel.title, color = Tok.TextMid, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (link != null && found != null && channel == null) {
            Text(TEAM_CHANNEL_MISSING, color = Tok.TextLow, fontSize = 13.sp, maxLines = 2)
            Text(raw = true, text = link.name, color = Tok.TextLow, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
    if (pick) TeamChannelPicker(t, channel, link != null, hub.live, { c ->
        SportHubFavs.setLink(ctx, key, c?.let { SportTeamLinkLogic.Link(it.id, it.title, it.group) })
    }) {
        pick = false
        if (!touch) scope.launch { focusSoon(FocusSwapLogic.waitMs(600)) { runCatching { assign.requestFocus() }.getOrDefault(false) } }
    }
}

/** The channels of the window: [ordered] = the whole playlist (linked, suggested, sports channels first), [plain] = without a search. */
private class TeamPool(val ordered: List<Item>, val plain: List<Item>)

/**
 * Choose the one channel of a team: the linked one and channels named like the team stand first. OK takes a channel and closes;
 * [onPick] null removes the link. Back empties the search first, then closes.
 */
@Composable
private fun TeamChannelPicker(t: SportData.Team, current: Item?, linked: Boolean, live: List<Item>, onPick: (Item?) -> Unit, onClose: () -> Unit) {
    val pool by produceState<TeamPool?>(null, IdentityKey(live)) {
        value = withContext(Dispatchers.IO) {   // waits for the filter lock of the sports channels, as ChannelPicker
            val sports = SportWatch.sportChannelsInBackground(live)
            val first = (listOfNotNull(current?.id) + SportTeamLinkLogic.suggest(t.name, t.short, live, { it.title }).map { it.id }).distinct()
            val ordered = SportChannelPickLogic.order(first, sports, live) { it.id }
            TeamPool(ordered, SportChannelPickLogic.withoutSearch(ordered, first, sports) { it.id })
        }
    }
    var query by remember { mutableStateOf("") }
    val wanted = query.isNotBlank()
    val hay by produceState<SportPickTexts<Item>?>(null, pool, wanted) {
        val p = pool
        if (wanted && p != null && value?.of(p.ordered) == null) value = withContext(Dispatchers.Default) { SportPickTexts(p.ordered) { SportShowGroupLogic.haystack(listOf(it.title, it.group)) } }
    }
    val found by produceState<Pair<String, List<Item>>?>(null, pool, hay, query) {
        val p = pool
        val h = p?.let { hay?.of(it.ordered) }
        val q = query
        if (q.isBlank() || p == null || h == null) return@produceState
        delay(150)
        value = q to withContext(Dispatchers.Default) { SportChannelPickLogic.search(p.ordered, h, q) }
    }
    val rows: List<Item>? = if (query.isBlank()) pool?.plain else found?.second
    val keys = remember(rows) { LazyKeysLogic.uniqueBy(rows.orEmpty()) { it.id } }
    val list = rememberLazyListState()
    LaunchedEffect(rows) { if (rows != null) list.scrollToItem(0) }
    var nowSec by remember { mutableLongStateOf(System.currentTimeMillis() / 1000) }
    LaunchedEffect(Unit) { while (true) { delay(60_000); nowSec = System.currentTimeMillis() / 1000 } }
    val search = remember { FocusRequester() }
    val touch = isTouch()
    LaunchedEffect(Unit) { if (!touch) focusSoon(FocusSwapLogic.waitMs(600)) { runCatching { search.requestFocus() }.getOrDefault(false) } }

    AppDialog({ if (query.isNotEmpty()) { query = ""; runCatching { search.requestFocus() } } else onClose() }) {
        WindowCard(760.dp, gap = 6.dp, padding = PaddingValues(14.dp)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("Sender zuordnen", color = Tok.TextHi, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text(raw = true, text = t.name, color = Tok.TextLow, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (linked) HubChip("Zuordnung entfernen", null, false, translate = true, maxName = 240.dp) { onPick(null); onClose() }
                HubChip("Fertig", null, false, translate = true) { onClose() }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Field(
                    query, { query = it }, "Sender oder Kategorie suchen …", modifier = Modifier.weight(1f), inner = Modifier.focusRequester(search),
                    height = touchHeight(32.dp), textSize = 13.sp, padStart = 10.dp, leading = { AppIcon(AIcon.Search, Tok.TextLow, size = 15.dp) },
                    phone = PhoneKeyboardLogic.Mode.SHARED
                )
                val spoken = Lang.tr("Suche löschen")
                HubKey({ query = ""; runCatching { search.requestFocus() } }, Modifier.size(touchHeight(32.dp)).semantics { contentDescription = spoken }, fill = Surf2) {
                    AppIcon(AIcon.Close, if (query.isEmpty()) hubLow() else hubHi(), size = 15.dp)
                }
            }
            if (rows == null) HubLoading("Lade …")
            else if (rows.isEmpty()) Text(if (query.isBlank()) "Keine Sender in der Playlist." else "Keine Treffer", color = Tok.TextLow, fontSize = 13.sp, modifier = Modifier.padding(6.dp))
            LazyColumn(Modifier.weight(1f, fill = false), state = list, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                val channels = rows.orEmpty()
                items(channels.size, key = { keys[it] }) { i ->
                    val c = channels[i]
                    PickRow(c, c.id == current?.id, nowSec) { onPick(c); onClose() }
                }
            }
        }
    }
}
