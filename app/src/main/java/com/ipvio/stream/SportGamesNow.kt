package com.ipvio.stream

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** T-747: a running game and the channel of the playlist that shows it. */
internal class GameOnChannel(val game: SportData.Game, val channel: Item)

/**
 * [rows] = running games with a channel, in the order of the panel. [searching] = answers or the channel match are still
 * missing, [running] = a game runs at all (with or without a channel), [failed] = the results service did not answer.
 */
internal class GamesNow(val rows: List<GameOnChannel>, val searching: Boolean, val running: Boolean, val failed: Boolean)

/**
 * T-747: today's games of the switched-on competitions, loaded only while the caller is on screen (the intervals of
 * [SportFeed]) and the app is in front: nothing is asked after the panel is closed. The last loaded games show at once. The
 * channels are matched in the background against [liveAll], the list the Sports Hub uses, so both share the stored results.
 */
@Composable
internal fun rememberGamesNow(liveAll: List<Item>, sources: Set<Int>, playing: String): GamesNow {
    val ctx = LocalContext.current
    SportFavs.init(ctx)
    SportLeagues.init(ctx)
    SportHubFavs.init(ctx)
    SportFix.init(ctx)
    SportHubPrefs.init(ctx)
    HiddenCats.init(ctx)
    val owner = LocalLifecycleOwner.current
    val playingNow by rememberUpdatedState(playing)
    var games by remember { mutableStateOf(emptyList<SportData.Game>()) }
    var answered by remember { mutableStateOf(false) }
    var guideRead by remember { mutableStateOf(false) }
    // The rows and the running games they were made of: until both agree the search still runs
    var matched by remember { mutableStateOf<Pair<Set<String>, List<GameOnChannel>>?>(null) }
    val on = General.sportLive
    val leaguesKey = SportLeagues.off.joinToString("|")

    LaunchedEffect(on, leaguesKey) {
        if (!on) return@LaunchedEffect
        val leagues = SportLeagues.enabled()
        val byLeague = LinkedHashMap<String, List<SportData.Game>>()
        val today = SportData.ymd(0, General.zone())
        for (l in leagues) SportData.peek(l, today)?.let { byLeague[l.path] = it }
        games = byLeague.values.flatten()
        val done = HashSet<String>()
        answered = leagues.isEmpty()
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            for (l in leagues) launch {
                while (true) {
                    val r = SportData.fetch(l, SportData.ymd(0, General.zone()), 15_000)
                    byLeague[l.path] = r
                    done.add(l.path)
                    SportFeed.put(r)
                    games = byLeague.values.flatten()
                    answered = done.size >= leagues.size
                    delay(SportFeed.interval(l, r))
                }
            }
        }
    }
    // The shows of the TV guide, as the hub reads them: without this there are no guide matches when the hub was never open
    LaunchedEffect(on, liveAll) {
        if (!on) return@LaunchedEffect
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                val now = System.currentTimeMillis() / 1000
                withContext(BgWork.io) { SportWatch.setSlots(SportLogic.current(SportWatch.guideScan(liveAll, now), now, 48 * 3600L)) }
                guideRead = true
                delay(60_000)
            }
        }
    }
    // Matching runs off the main thread while the stream plays; a change meanwhile is taken up afterwards
    LaunchedEffect(liveAll, sources) {
        snapshotFlow { listOf(games.filter { it.state == 1 }, playingNow, SportWatch.version, SportFix.map.toMap(), HiddenCats.list.toList()) }
            .conflate()
            .collect {
                val running = games.filter { it.state == 1 }
                val now = playingNow
                val hidden = HiddenCats.list.toHashSet()
                matched = running.mapTo(HashSet()) { it.key } to withContext(BgWork.io) {
                    val ordered = SportGamesPanelLogic.order(running, { SportHubFavs.isFavGame(it) }, { popularity(it) }, { it.start })
                    if (ordered.isNotEmpty()) SportWatch.prepareChannelMatch(liveAll)
                    ordered.mapNotNull { g ->
                        SportGamesPanelLogic.channel(SportWatch.channels(g, liveAll), now, { it.id }) {
                            SportGamesPanelLogic.allowed(it.src, it.group, PrivateCats.isPrivate(it), sources, hidden)
                        }?.let { ch -> GameOnChannel(g, ch) }
                    }
                }
            }
    }
    val running = games.filter { it.state == 1 }.mapTo(HashSet()) { it.key }
    val searching = !answered || matched?.first != running || (running.isNotEmpty() && !guideRead)
    return GamesNow(matched?.second.orEmpty(), searching, running.isNotEmpty(), answered && running.isEmpty() && !SportData.lastOk)
}
