package com.ipvio.stream

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** T-262f: one sports show of the TV guide with its sport (key of the filter), the name of the sport and whether it names one of the user's teams. */
internal class ChShow(val s: SportLogic.Slot, val sport: String, val cat: String, val fav: Boolean)

/** T-390: the sports of the TV guide under the filter of the hub. [all] = shows before the filter (null = still being read). */
internal class SportShows(val all: List<ChShow>?, val now: List<SportLogic.Slot>, val soon: List<SportLogic.Slot>, private val cats: Map<Int, String>, val nowSec: Long) {
    fun category(s: SportLogic.Slot): String = cats[System.identityHashCode(s)]?.takeIf { it != SportLogic.catName(SportLogic.OTHER) }.orEmpty()
}

/**
 * Sports shows that run now and later (next 48 hours) on the user's channels, from the TV guide the hub reads ([SportWatch.slots]); no results
 * service needed. A show counts as a favourite when its title or description names one of the user's teams.
 */
@Composable
internal fun rememberSportShows(filter: HubFilter): SportShows {
    var tick by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) { while (true) { delay(30_000); tick++ } }
    // The slots change about once a minute (the hub recomputes them); reading the version recomposes the list then
    val version = SportWatch.version
    val favKey = SportHubFavs.teams.size + SportFavs.keys.size
    val shows by produceState<List<ChShow>?>(null, version, favKey) {
        val names = SportHubFavs.teamList().flatMap { listOf(it.name, it.short) }
        val slots = SportWatch.slots
        value = withContext(Dispatchers.Default) {
            slots.map { s ->
                val cat = SportLogic.catName(SportLogic.categoryOf(s.prog.title, s.ch.title + " " + s.ch.group))
                ChShow(s, SportFilterLogic.sportKeyOfCat(cat), cat, SportFilterLogic.mentionsAny(s.prog.title + " " + s.prog.desc, names))
            }
        }
    }
    val all = shows
    val nowSec = remember(tick, all) { System.currentTimeMillis() / 1000 }
    return remember(all, nowSec, filter.sport, filter.favOnly) {
        val view = SportFilterLogic.filter(all.orEmpty(), filter.sport, filter.favOnly, { it.sport }, { it.fav })
        val slots = SportLogic.current(view.map { it.s }, nowSec, 48 * 3600L)
        val (now, soon) = SportLogic.display(slots, 600)
        val byShow = view.associate { (it.s.ch.id + "|" + it.s.prog.start) to it.cat }
        SportShows(all, now, soon.distinctBy { it.ch.id + "|" + it.prog.start }, (now + soon).associate { System.identityHashCode(it) to byShow[it.ch.id + "|" + it.prog.start].orEmpty() }, nowSec)
    }
}

/** "On TV now": tiles of the running sports shows. Also the fallback of Today while there are no games or no results. */
internal fun LazyListScope.sportNowItems(hub: HubCtx, shows: SportShows, pad: Modifier, max: Int = 8, top: Dp = 20.dp) {
    item(key = "tvh") { HubHead("Sport im TV-Programm", pad, count = shows.now.size.takeIf { it > 0 }, top = top) }
    if (shows.all == null) item(key = "tvl") { Box(pad) { HubLoading("Lade …") } }
    else if (shows.now.isEmpty()) item(key = "tvn") {
        Text(if (Xmltv.channelCount == 0) "TV-Guide wird noch geladen" else "Gerade läuft keine passende Sendung.", color = Tok.TextLow, fontSize = 16.sp, modifier = pad.padding(vertical = 6.dp))
    } else item(key = "tvt") {
        Box(pad) {
            HubGrid(shows.now.take(max), 4) { s, m ->
                HubChannelTile(s.ch.title, s.prog.title, hhmm(s.prog.start) + " – " + hhmm(s.prog.end), SportFilterLogic.progress(s.prog.start, s.prog.end, shows.nowSec), m) {
                    hub.play(s.ch, shows.now.map { it.ch }.distinctBy { it.id })
                }
            }
        }
    }
}

/**
 * Channels (T-262f, T-390): the sports running now, what comes later (Menu key or long OK sets a reminder) and all sports channels. Works without the
 * results service. The earlier second channel page is gone: its calendar, teams, leagues and score window are in My teams & leagues and the settings.
 */
@Composable
internal fun HubChannels(hub: HubCtx, filter: HubFilter) {
    val ctx = LocalContext.current
    val live = hub.live
    val shows = rememberSportShows(filter)
    filter.Counts(SportFilterLogic.counts(shows.all.orEmpty(), filter.favOnly, { it.sport }, { it.fav }))
    // T-278 (ANR): the sports filter (patterns over every channel) runs in the background, once per list and shared with the hub's prewarm
    val channelsFor by produceState<Pair<Any, List<Item>>?>(SportWatch.readySportChannels(live)?.let { live to it }, IdentityKey(live)) {
        value = live to withContext(Dispatchers.IO) { SportWatch.sportChannelsInBackground(live) }   // T-337: waits for the filter lock, so not on the Default pool
    }
    val ready: List<Item>? = ListWorkLogic.forInput(channelsFor, live) ?: SportWatch.readySportChannels(live)
    val channels by produceState<List<Item>?>(null, IdentityKey(ready ?: Unit), filter.sport) {
        val sport = filter.sport
        value = if (ready == null) null else if (sport == null) ready
        else withContext(Dispatchers.Default) { ready.filter { SportFilterLogic.sportKeyOfCat(SportLogic.catName(SportLogic.categoryOf("", it.title + " " + it.group))) == sport } }
    }
    val touch = isTouch()
    var allSoon by remember { mutableStateOf(false) }
    val pad = Modifier.padding(horizontal = DS.PageX)
    val per = SportTouchLogic.columns(4, hubNarrow())
    val rows = remember(channels, per) { SportFilterLogic.rows(channels.orEmpty(), per) }
    val zone = General.zone()
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(top = 2.dp, bottom = 24.dp)) {
        if (shows.all != null && shows.all.isEmpty() && ready != null && ready.isEmpty()) {
            item(key = "nothing") {
                Box(pad) { HubEmpty(AIcon.Live, "Keine Sportsender gefunden", "Sportsender werden an Kategorie und Namen erkannt (z. B. „Sport“, „DAZN“, „Eurosport“). Sport-Sendungen erscheinen, sobald der TV-Guide geladen ist.") }
            }
            return@LazyColumn
        }
        sportNowItems(hub, shows, pad, top = 2.dp)
        if (shows.soon.isNotEmpty()) {
            item(key = "ut") { HubHead("Später", pad, action = if (shows.soon.size <= SOON) null else if (allSoon) "Weniger" else "Alle anzeigen") { allSoon = !allSoon } }
            items(shows.soon.take(if (allSoon) 60 else SOON), key = { "u" + it.ch.id + "|" + it.prog.start }) { s ->   // T-263: unique LazyColumn keys
                val today = SportLogic.startsIn(1, s.prog.start, shows.nowSec, zone)
                val rkey = SportReminderLogic.broadcastKey(s.ch.id, s.prog.start)
                Box(pad.padding(bottom = 6.dp)) {
                    HubBroadcastRow(
                        hhmm(s.prog.start), if (today) null else dayNumLabel(s.prog.start), Lang.tr(shows.category(s)), s.prog.title, s.ch.title, SportAlerts.hasReminder(rkey),
                        onMenu = {
                            val on = SportAlerts.toggleReminder(ctx, rkey, s.prog.start, s.prog.title + " · " + s.ch.title)
                            AppToast.show(ctx, Lang.tr(if (on) "Erinnerung gesetzt" else "Erinnerung entfernt"))
                        }
                    ) { hub.play(s.ch, shows.soon.map { it.ch }.distinctBy { it.id }) }
                }
            }
            if (!touch) item(key = "hint") { Text("Menü: Erinnern", color = Tok.TextLow, fontSize = 15.sp, modifier = pad.padding(top = 4.dp)) }
        }
        val list = channels
        item(key = "ch") { HubHead("Alle Sportsender", pad, count = list?.size?.takeIf { it > 0 }) }
        if (list == null) item(key = "cl") { Box(pad) { HubLoading("Lade …") } }
        else if (list.isEmpty()) item(key = "cn") { Text("Keine Treffer", color = Tok.TextLow, fontSize = 16.sp, modifier = pad) }
        else items(rows.size, key = { "c$it" }) { i ->
            Box(pad.padding(bottom = 9.dp)) { HubGrid(rows[i], 4) { c, m -> ChannelKey(c, m) { hub.play(c, list) } } }
        }
    }
}

/** Rows of "Later" before "Show all" is pressed, so the list of all channels stays within reach of the remote. */
private const val SOON = 6

/** Channel of the full list: logo and name. On a weak device the name only (up to four pictures per row less). */
@Composable
private fun ChannelKey(c: Item, modifier: Modifier, onClick: () -> Unit) {
    HubCardFrame(modifier, 52.dp, onClick, padV = 6.dp) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (!DevicePerf.reduceVisuals) LiveCrest(Xmltv.logoFor(c), c.title.take(2), 34.dp, disc = false)   // T-153: guide logo as fallback
            Text(raw = true, text = c.title, color = hubHi(), fontSize = 16.sp, lineHeight = 19.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}
