package com.ipvio.stream

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.unit.dp

/**
 * T-747: the panel "Running games" over the live picture: game, score, minute and channel. The running channel is marked and
 * its game shows no score (the stream is behind the results). OK: [onPick] with the channel and the channels of all rows.
 */
@Composable
internal fun BoxScope.SportGamesPanel(
    liveAll: List<Item>, sources: Set<Int>, playing: String, focus: FocusRequester,
    hint: String, leftBack: Boolean, onClose: () -> Unit, onPick: (Item, List<Item>) -> Unit
) {
    val now = rememberGamesNow(liveAll, sources, playing)
    val on = General.sportLive
    val rows = if (on) now.rows else emptyList()
    val keys = rows.map { it.game.key }
    // The list changes while the cursor is on it: a row that leaves hands the cursor to its neighbour
    var cursor by remember { mutableStateOf<String?>(null) }
    val before = remember { arrayOf(emptyList<String>()) }
    val target = cursor?.takeIf { it in keys } ?: SportGamePageLogic.heir(before[0], keys, cursor) ?: keys.firstOrNull()
    LaunchedEffect(keys) {
        val lost = cursor == null || cursor !in keys
        before[0] = keys
        if (lost) {
            cursor = target
            focusSoon(600) { runCatching { focus.requestFocus() }.getOrDefault(false) }
        }
    }
    PSimplePanel(520.dp, "Laufende Spiele", hint, onClose, leftBack = leftBack) {
        if (rows.isEmpty()) Text(
            when {
                !on -> "Live-Ergebnisse sind aus"
                now.searching -> if (now.running) "Sender wird gesucht" else "Lade Spiele …"
                now.failed -> "Ergebnisse sind gerade nicht erreichbar"
                now.running -> "Kein laufendes Spiel auf deinen Sendern"
                else -> "Gerade läuft kein Spiel"
            },
            color = PT.T2, fontSize = DS.TextBody, modifier = Modifier.focusRequester(focus).focusable().padding(16.dp)
        ) else LazyColumn(verticalArrangement = Arrangement.spacedBy(PT.RowGap)) {
            items(rows, key = { it.game.key }) { row ->
                val g = row.game
                val here = row.channel.id == playing
                val score = when {
                    g.solo -> null
                    here -> SportFilterLogic.HIDDEN_SCORE
                    else -> SportFilterLogic.scoreParts(false, g.state, g.home.score, g.away.score)?.let { it.first + " : " + it.second }
                }
                PPanelRow(
                    gameTitle(g), here,
                    (if (g.key == target) Modifier.focusRequester(focus) else Modifier).onFocusChanged { if (it.isFocused) cursor = g.key },
                    tinted = true, raw = true, sub = statusText(g) + "  ·  " + row.channel.title, value = score
                ) { onPick(row.channel, rows.map { it.channel }) }
            }
        }
    }
}
