package com.ipvio.stream

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.NumberFormat

/**
 * T-109c: the question for a playlist that was just added (plan docs/tasks/T-109-playlist-setup-choice.md). It is asked every
 * time a playlist is added while the setting "Choose content before loading" is on, whatever the size of the list.
 * Step 1: the languages the app found in the category names (those of the app language and English start selected).
 * Step 2: the categories without a language, in folders by their common beginning, with search and a filter by type.
 * Everything in step 2 starts selected: nothing is left out unless the user unchecks it. The answer is the set of categories
 * to leave out ([ContentChoiceLogic.excludedFor]).
 */
@Composable
fun ContentPicker(ask: PlaylistStore.ContentAsk) {
    val cats = ask.cats
    val langRows = remember(ask) { ContentChoiceLogic.languageRows(cats).filter { it.code != LangTagLogic.UNKNOWN } }
    val unknown = remember(ask) { cats.filter { it.lang == LangTagLogic.UNKNOWN } }
    var step by remember(ask) { mutableIntStateOf(if (langRows.isEmpty()) 1 else 0) }
    var chosen by remember(ask) { mutableStateOf(ContentChoiceLogic.preselectLanguages(cats, ask.appLang)) }
    var dropped by remember(ask) { mutableStateOf<Set<String>>(emptySet()) }
    // Back: step 2 returns to step 1; on the first step a hint, the second press cancels (the load stops, details stay saved)
    var lastBack by remember { mutableLongStateOf(0L) }
    BackHandler {
        val now = System.currentTimeMillis()
        if (step == 1 && langRows.isNotEmpty()) step = 0
        else if (now - lastBack < 3000) ask.choose(null) else lastBack = now
    }
    LaunchedEffect(lastBack) { if (lastBack > 0) { delay(3000); lastBack = 0L } }
    val backHint = System.currentTimeMillis() - lastBack < 3000
    val excluded = ContentChoiceLogic.excludedFor(cats, chosen, dropped)
    val kept = ContentChoiceLogic.keptSummary(cats, excluded)
    Box(
        Modifier.fillMaxSize().background(Brush.radialGradient(listOf(lerp(Bg, Color.White, 0.035f), lerp(Bg, Color.Black, 0.45f)), radius = 1500f)),
        contentAlignment = Alignment.TopCenter
    ) {
        if (step == 0) ContentLanguages(
            ask, langRows, chosen, hasNext = unknown.isNotEmpty(), keptCategories = kept.first, backHint = backHint,
            onChosen = { chosen = it },
            onNext = { if (unknown.isNotEmpty()) step = 1 else ask.choose(excluded) },
            onAll = { ask.choose(emptySet()) }
        ) else ContentCategories(
            ask, unknown, dropped, keptCategories = kept.first, backHint = backHint,
            onDropped = { dropped = it },
            onLoad = { ask.choose(excluded) },
            onAll = { ask.choose(emptySet()) }
        )
    }
}

/** Step 1: one tile per language (largest first). */
@Composable
private fun ContentLanguages(
    ask: PlaylistStore.ContentAsk, rows: List<ContentChoiceLogic.LangRow>, chosen: Set<String>, hasNext: Boolean,
    keptCategories: Int, backHint: Boolean, onChosen: (Set<String>) -> Unit, onNext: () -> Unit, onAll: () -> Unit
) {
    val nf = remember { NumberFormat.getIntegerInstance(Lang.locale()) }
    val go = remember { FocusRequester() }
    LaunchedEffect(Unit) { delay(150); runCatching { go.requestFocus() } }
    Column(
        Modifier.widthIn(max = 1000.dp).fillMaxHeight().padding(horizontal = DS.PageX, vertical = DS.PageY),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Welche Sprachen schaust du?", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text(
            "Die App hat " + nf.format(ask.cats.size) + " Kategorien in " + rows.size + " Sprachen gefunden. Nur die gewählten Sprachen werden geladen. Das geht schneller und braucht weniger Speicher.",
            color = Muted, fontSize = 15.sp, lineHeight = 21.sp
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            FocusButton(if (hasNext) "Weiter" else "Laden", Modifier.focusRequester(go), primary = true) { if (keptCategories > 0) onNext() }
            FocusButton("Alle auswählen") { onChosen(rows.map { it.code }.toSet()) }
            FocusButton("Keine auswählen") { onChosen(emptySet()) }
            FocusButton("Alles laden") { onAll() }
        }
        Text(
            if (backHint) "Noch einmal Zurück drücken zum Abbrechen"
            else if (keptCategories == 0) "Bitte mindestens eine Kategorie wählen." else "",
            color = if (keptCategories == 0) DS.Error else Accent2, fontSize = 13.sp
        )
        LazyVerticalGrid(
            GridCells.Fixed(3), Modifier.weight(1f),
            contentPadding = PaddingValues(4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(rows, key = { it.code }) { r ->
                LangTile(r.code, nf.format(r.categories) + " Kategorien", r.code in chosen) {
                    onChosen(if (r.code in chosen) chosen - r.code else chosen + r.code)
                }
            }
        }
    }
}

/** A row of step 2: a folder or one category. */
private sealed class CatRow {
    abstract val key: String
    class Folder(val label: String, val members: List<String>, val open: Boolean) : CatRow() { override val key = "f|$label" }
    class Cat(val name: String, val indent: Boolean) : CatRow() { override val key = "c|$name" }
}

/** Step 2: categories without a language: folders, search, filter by type, select all / none on what is shown. */
@Composable
private fun ContentCategories(
    ask: PlaylistStore.ContentAsk, unknown: List<ContentChoiceLogic.Category>, dropped: Set<String>, keptCategories: Int,
    backHint: Boolean, onDropped: (Set<String>) -> Unit, onLoad: () -> Unit, onAll: () -> Unit
) {
    val nf = remember { NumberFormat.getIntegerInstance(Lang.locale()) }
    val go = remember { FocusRequester() }
    LaunchedEffect(Unit) { delay(150); runCatching { go.requestFocus() } }
    val byName = remember(ask) { unknown.associateBy { it.name } }
    val keys = remember(ask) { unknown.associate { it.name to ContentChoiceLogic.searchKey(it.name) } }
    val layout = remember(ask) { ContentChoiceLogic.folders(unknown.map { it.name }) }
    var query by remember { mutableStateOf("") }
    var applied by remember { mutableStateOf("") }
    LaunchedEffect(query) { delay(250); applied = query }   // a short pause after typing, so 2,000 names are filtered once
    var kind by remember { mutableStateOf<Kind?>(null) }
    var openFolders by remember { mutableStateOf<Set<String>>(emptySet()) }
    val searching = applied.isNotBlank()
    // Names that pass the type filter and the search (every typed word must be part of the name)
    val visible = remember(applied, kind, ask) {
        val words = ContentChoiceLogic.searchKey(applied).split(' ').filter { it.isNotEmpty() }
        unknown.filter { c -> (kind == null || c.kind == kind) && words.all { w -> keys[c.name]?.contains(w) == true } }.map { it.name }
    }
    val visibleSet = remember(visible) { visible.toHashSet() }
    val rows = remember(visibleSet, openFolders, searching, ask) {
        val out = ArrayList<CatRow>()
        for (f in layout.first) {
            val m = f.members.filter { it in visibleSet }
            if (m.isEmpty()) continue
            val open = searching || f.label in openFolders
            out.add(CatRow.Folder(f.label, m, open))
            if (open) m.forEach { out.add(CatRow.Cat(it, indent = true)) }
        }
        for (n in layout.second) if (n in visibleSet) out.add(CatRow.Cat(n, indent = false))
        out
    }
    fun keep(n: String) = n !in dropped
    Column(
        Modifier.widthIn(max = 1000.dp).fillMaxHeight().padding(horizontal = DS.PageX, vertical = DS.PageY),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Kategorien ohne Sprache", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text(
            "Diese Kategorien konnte die App keiner Sprache zuordnen. Alles bleibt gewählt, bis du es abwählst. Mit OK wählst du ab, mit Rechts öffnest du einen Ordner.",
            color = Muted, fontSize = 15.sp, lineHeight = 21.sp
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            FocusButton("Laden", Modifier.focusRequester(go), primary = true) { if (keptCategories > 0) onLoad() }
            FocusButton("Alle auswählen") { onDropped(dropped - visibleSet) }
            FocusButton("Keine auswählen") { onDropped(dropped + visibleSet) }
            FocusButton("Alles laden") { onAll() }
            Text(
                if (backHint) "Noch einmal Zurück drücken zum Abbrechen"
                else if (keptCategories == 0) "Bitte mindestens eine Kategorie wählen."
                else nf.format(unknown.count { keep(it.name) }) + " von " + nf.format(unknown.size) + " Kategorien gewählt",
                color = if (keptCategories == 0) DS.Error else Accent2, fontSize = 14.sp
            )
        }
        Field(query, { query = it }, "Kategorien suchen, z. B. EU | DE", height = 52.dp)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            for ((label, k) in listOf("Alle" to null, "Live TV" to Kind.LIVE, "Filme" to Kind.MOVIE, "Serien" to Kind.SERIES)) {
                FocusButton(label, primary = kind == k, compact = true) { kind = k }
            }
        }
        if (rows.isEmpty()) Text("Keine Kategorie gefunden", color = Muted, fontSize = 15.sp)
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(rows, key = { it.key }) { r ->
                when (r) {
                    is CatRow.Folder -> {
                        val st = ContentChoiceLogic.folderState(r.members) { keep(it) }
                        ChoiceRow(
                            r.label, nf.format(r.members.size) + " Kategorien", st, indent = false, folder = true, open = r.open,
                            onToggle = { onDropped(if (st == ContentChoiceLogic.State.ALL) dropped + r.members else dropped - r.members.toSet()) },
                            onOpen = { openFolders = openFolders + r.label },
                            onClose = { openFolders = openFolders - r.label }
                        )
                    }
                    is CatRow.Cat -> {
                        val n = byName[r.name]
                        ChoiceRow(
                            r.name, if (n == null) "" else nf.format(n.count) + " Einträge",
                            if (keep(r.name)) ContentChoiceLogic.State.ALL else ContentChoiceLogic.State.NONE,
                            indent = r.indent, folder = false, open = false,
                            onToggle = { onDropped(if (keep(r.name)) dropped + r.name else dropped - r.name) },
                            onOpen = {}, onClose = {}
                        )
                    }
                }
            }
        }
    }
}

/** One row: check box (all / some / none), name and count. A folder opens with Right and closes with Left. */
@Composable
private fun ChoiceRow(
    title: String, count: String, state: ContentChoiceLogic.State, indent: Boolean, folder: Boolean, open: Boolean,
    onToggle: () -> Unit, onOpen: () -> Unit, onClose: () -> Unit
) {
    var f by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(DS.RadiusField)
    val checked = state != ContentChoiceLogic.State.NONE
    val bgC by animateColorAsState(if (f) DS.FocusFill else if (checked) lerp(Surf, Accent1, 0.12f) else Surf, focusTween(), label = "choiceBg")
    val ink = if (f) DS.FocusInk else Color.White
    val inkMuted = if (f) DS.FocusInk.copy(alpha = 0.7f) else Muted
    Row(
        Modifier.fillMaxWidth().padding(start = if (indent) 32.dp else 0.dp).height(52.dp).clip(shape)
            .background(bgC)
            .border(DS.Line, if (f) DS.FocusFill else DS.Hairline, shape)
            .onFocusChanged { f = it.isFocused }
            .onPreviewKeyEvent { e ->
                if (e.type != KeyEventType.KeyDown || !folder) false
                else when (e.key) {
                    Key.DirectionRight -> { onOpen(); true }
                    Key.DirectionLeft -> { onClose(); true }
                    else -> false
                }
            }
            .clickable(onClick = onToggle)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            Modifier.size(24.dp).clip(RoundedCornerShape(DS.RadiusBadge)).background(if (checked) Accent1 else DS.Overlay2),
            contentAlignment = Alignment.Center
        ) {
            if (state == ContentChoiceLogic.State.ALL) AppIcon(AIcon.Check, OnAccent, size = 18.dp)
            else if (state == ContentChoiceLogic.State.SOME) Box(Modifier.size(width = 12.dp, height = 3.dp).background(OnAccent))
        }
        Text(title, color = ink, fontSize = 16.sp, fontWeight = if (folder) FontWeight.SemiBold else FontWeight.Normal, maxLines = 1, modifier = Modifier.weight(1f), raw = true)
        Text(count, color = inkMuted, fontSize = 13.sp, maxLines = 1)
        if (folder) AppIcon(if (open) AIcon.Down else AIcon.Right, inkMuted, size = 16.dp)
    }
}
