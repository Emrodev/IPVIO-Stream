package com.ipvio.stream

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import okhttp3.Request
import java.util.concurrent.ConcurrentHashMap

// T-748: the tab "Knockout" of a league page: rounds as chips, below them the pairs. Rules are in SportBracketLogic.

internal const val KNOCKOUT_TAB = "K.-o.-Runden"

/** Games of whole months. A month that is over stays for the session; the shared day cache of [SportData] is not used. */
private object SportMonths {
    private class Month(val at: Long, val over: Boolean, val games: List<SportData.Game>)
    /** [ok] false = the request failed and the games are older or missing; [fresh] = just asked from the service. */
    class Loaded(val games: List<SportData.Game>, val ok: Boolean, val fresh: Boolean)
    private val cache = ConcurrentHashMap<String, Month>()
    private val flight = OneFlight<Loaded>()

    suspend fun load(l: SportData.League, yyyymm: String): Loaded = withContext(Dispatchers.IO) {
        val key = l.path + "|" + yyyymm
        flight.get(key) {
            val hit = cache[key]
            if (hit != null && (hit.over || System.currentTimeMillis() - hit.at < SportFeed.interval(l, hit.games))) Loaded(hit.games, true, false)
            else try {
                val req = Request.Builder().url(EspnLogic.month(l.path, yyyymm)).header("User-Agent", "IPVIO-Stream").build()
                Net.withTimeouts(8, 12).newCall(req).execute().use { r ->
                    if (!r.isSuccessful) Loaded(hit?.games.orEmpty(), false, false)
                    else {
                        val games = SportData.parse(r.body?.string().orEmpty(), l)
                        val now = System.currentTimeMillis()
                        val over = SportBracketLogic.monthOver(yyyymm, now / 1000) && games.none { it.state == 1 }
                        cache[key] = Month(now, over, games)
                        Loaded(games, true, true)
                    }
                }
            } catch (_: Exception) { Loaded(hit?.games.orEmpty(), false, false) }
        }
    }
}

/** Games of one round; [failed] = a month could not be loaded. */
internal class BracketData(val round: String, val games: List<SportData.Game>, val failed: Boolean)

/** Loads the months of [round] (null = tab not shown), one after the other; a running game is loaded again as in the feed. */
@Composable
internal fun bracketData(l: SportData.League, round: SportBracketLogic.Round?, retry: Int, hub: HubCtx): BracketData? {
    val owner = LocalLifecycleOwner.current
    val data by produceState<BracketData?>(null, l.path, round?.key, retry) {
        value = null
        if (round == null) return@produceState
        while (true) {
            val months = SportBracketLogic.months(round).map { SportMonths.load(l, it) }
            months.filter { it.fresh }.forEach { SportFeed.put(it.games) }   // here: the feed is read by the screen
            val games = SportBracketLogic.gamesOf(round, SportBracketLogic.calendar(l.path), months.flatMap { it.games })
            value = BracketData(round.key, games, months.any { !it.ok })
            if (current(games).none { it.state == 1 }) break
            delay(SportFeed.interval(l, current(games)))
            combine(snapshotFlow { hub.nav.stack.map { (it as? HubPage.League)?.l?.path } }, owner.lifecycle.currentStateFlow) { pages, state ->
                SportGamePageLogic.reloadNow(pages, l.path, state.isAtLeast(Lifecycle.State.STARTED))
            }.first { it }
        }
    }
    return data?.takeIf { it.round == round?.key }
}

/** German key of a round; a round without one is shown as the service names it. */
internal fun bracketName(key: String): String? = when (key) {
    "knockout-round-playoffs" -> "K.-o.-Playoffs"
    "second-round" -> "2. Runde"
    "third-round" -> "3. Runde"
    "fourth-round" -> "4. Runde"
    "fifth-round" -> "5. Runde"
    "round-of-32" -> "Sechzehntelfinale"
    "round-of-16" -> "Achtelfinale"
    "quarterfinals" -> "Viertelfinale"
    "semifinals" -> "Halbfinale"
    "3rd-place-match" -> "Spiel um Platz 3"
    "final" -> "Finale"
    else -> null
}

/** The rounds as chips in one row. The cursor enters the row at the chosen one. */
@Composable
internal fun BracketChips(rounds: List<SportBracketLogic.Round>, chosen: String, chip: FocusRequester, onPick: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth().focusProperties { enterTo { chip } }.focusGroup().horizontalScroll(rememberScrollState()).padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        rounds.forEach { r ->
            val on = r.key == chosen
            val key = bracketName(r.key)
            HubChip(key ?: r.label, null, on, (if (on) Modifier.focusRequester(chip) else Modifier).semantics { selected = on }, translate = key != null) { onPick(r.key) }
        }
    }
}

/** The pairs of the chosen round, or why there are none. */
internal fun LazyListScope.bracketItems(data: BracketData?, round: SportBracketLogic.Round, hub: HubCtx, per: Int, onRetry: () -> Unit) {
    if (SportHubPrefs.hideResults) item(key = "khide") {
        Text("Ergebnisse sind verborgen. Die Paarungen späterer Runden zeigen trotzdem, wer weitergekommen ist.",
            color = Tok.TextLow, fontSize = 13.sp, lineHeight = 17.sp, modifier = Modifier.padding(horizontal = 4.dp))
    }
    if (data == null) { item(key = "kload") { HubLoading("Lade Spiele …") }; return }
    val list = SportBracketLogic.matchups(current(data.games))
    if (data.failed) item(key = "kfail") { HubNotice(Lang.tr("Die Runde konnte nicht vollständig geladen werden."), "Erneut versuchen", onAction = onRetry) }
    if (list.isEmpty()) {
        if (!data.failed) item(key = "kempty") {
            val open = round.end > System.currentTimeMillis() / 1000
            HubEmpty(AIcon.Info, if (open) "Noch nicht ausgelost" else "Keine Spiele zu dieser Runde", "ESPN nennt für diese Runde keine Spiele.")
        }
        return
    }
    hubCells(list, per, { "k" + it.key }) { m, mod -> HubPairCell(m, mod, { hub.menu(m.legs.last()) }) { hub.open(m.legs.last()) } }
}

/**
 * One pair: a line per team with the score of each leg and, when the service gives it, the aggregate. The team that went
 * through is bold and has a check mark. OK opens the game, with two legs the latest one. "Hide results" leaves out the
 * scores of finished games, the aggregate, the shootout and the winner.
 */
@Composable
private fun HubPairCell(m: SportBracketLogic.Matchup, modifier: Modifier, onMenu: () -> Unit, onClick: () -> Unit) {
    val hide = SportHubPrefs.hideResults
    HubKey(onClick, modifier.heightIn(min = touchHeight(40.dp)), fill = Surf, onMenu = onMenu, alignment = Alignment.CenterStart) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 3.dp)) {
            PairLine(m, m.first, hide, m.aggregate?.first)
            PairLine(m, m.second, hide, m.aggregate?.second)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val live = m.legs.lastOrNull { statusKind(it) == 1 }
                if (live != null) LiveMark(statusText(live), 12)
                val info = m.legs.map { g ->
                    when (statusKind(g)) {
                        0 -> dayTime(g.start)
                        3, 4 -> dayLabel(g.start) + " " + statusText(g)
                        else -> dayLabel(g.start)
                    }
                } + listOfNotNull(m.shootout?.takeIf { !hide }?.let { Lang.tr("Elfmeterschießen") + " " + it.first + " : " + it.second })
                Text(raw = true, text = info.joinToString(" · "), color = hubLow(), fontSize = 12.sp, lineHeight = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun PairLine(m: SportBracketLogic.Matchup, t: SportData.Team, hide: Boolean, aggregate: Int?) {
    val id = t.id.ifBlank { t.name }
    val won = !hide && m.winnerId == id
    val lost = !hide && m.winnerId.isNotBlank() && !won && !LocalHubFocus.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        if (SportHubPrefs.rowCrests) LiveCrest(t.logo, t.abbr.ifBlank { t.short }, 18.dp)
        Text(raw = true, text = t.short, color = if (lost) Tok.TextLow else hubHi(), fontSize = 14.sp, lineHeight = 19.sp,
            fontWeight = if (won) FontWeight.Bold else FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        if (won) AppIcon(AIcon.Check, hubMark(), size = 12.dp)
        m.legs.forEach { g ->
            val side = if (g.home.id.ifBlank { g.home.name } == id) g.home else g.away
            val score = if (g.state == 0 || SportFilterLogic.hidesScore(hide, g.state)) "–" else side.score ?: "–"
            HubNum(score, if (m.twoLegs) hubLow() else hubHi(), 14.sp, Modifier.widthIn(min = 22.dp), align = TextAlign.End)
        }
        if (aggregate != null && !hide) HubNum(aggregate.toString(), hubHi(), 15.sp, Modifier.widthIn(min = 30.dp), align = TextAlign.End)
    }
}
