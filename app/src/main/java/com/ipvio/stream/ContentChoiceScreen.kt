package com.ipvio.stream

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.items as gridItems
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
 * T-109c: the question for the content of a playlist (plan docs/tasks/T-109-playlist-setup-choice.md). It is asked every time a
 * playlist is added while "Choose content before loading" is on, whatever the size of the list, and it opens again from
 * Settings > Playlists > "Choose content" with the current choice.
 * Step 1 (first choice only): the languages found in the category names; those of the app language and English start
 * selected. A language tile keeps or drops all categories of that language.
 * Step 2: every category of the list, in folders by their common beginning ("DE", "FR", "4K" …), with a search for
 * characters and prefixes ("24/7", "EU | DE"), a filter by type and "Select all" / "Select none" for what the search shows.
 * One set of dropped categories ([excluded]) holds the whole choice; categories without a language start selected.
 * The answer is that set ([PlaylistStore.ContentAsk.choose]); null cancels.
 */
@Composable
fun ContentPicker(ask: PlaylistStore.ContentAsk) {
    val cats = ask.cats
    val langRows = remember(ask) { ContentChoiceLogic.languageRows(cats).filter { it.code != LangTagLogic.UNKNOWN } }
    val changing = ask.initial != null   // opened from the settings: straight to the categories, Back cancels
    var step by remember(ask) { mutableIntStateOf(if (langRows.isEmpty() || changing) 1 else 0) }
    var excluded by remember(ask) {
        mutableStateOf(ask.initial ?: ContentChoiceLogic.excludedFor(cats, ContentChoiceLogic.preselectLanguages(cats, ask.appLang), emptySet()))
    }
    // Back: step 2 returns to step 1; on the first screen a hint, the second press cancels (the load stops, details stay saved)
    var lastBack by remember { mutableLongStateOf(0L) }
    BackHandler {
        val now = System.currentTimeMillis()
        if (step == 1 && !changing && langRows.isNotEmpty()) step = 0
        else if (changing || now - lastBack < 3000) ask.choose(null) else lastBack = now
    }
    LaunchedEffect(lastBack) { if (lastBack > 0) { delay(3000); lastBack = 0L } }
    val backHint = System.currentTimeMillis() - lastBack < 3000
    val kept = ContentChoiceLogic.keptSummary(cats, excluded)
    Box(
        Modifier.fillMaxSize().background(Brush.radialGradient(listOf(lerp(Bg, Color.White, 0.035f), lerp(Bg, Color.Black, 0.45f)), radius = 1500f)),
        contentAlignment = Alignment.TopCenter
    ) {
        if (step == 0) ContentLanguages(
            ask, langRows, excluded, keptCategories = kept.first, backHint = backHint,
            onExcluded = { excluded = it },
            onNext = { step = 1 },
            onLoad = { ask.choose(excluded) },
            onAll = { ask.choose(emptySet()) }
        ) else ContentCategories(
            ask, excluded, keptCategories = kept.first, backHint = backHint,
            onExcluded = { excluded = it },
            onLoad = { ask.choose(excluded) },
            onAll = { ask.choose(emptySet()) }
        )
    }
}

/** Step 1: one tile per language (largest first). */
@Composable
private fun ContentLanguages(
    ask: PlaylistStore.ContentAsk, rows: List<ContentChoiceLogic.LangRow>, excluded: Set<String>,
    keptCategories: Int, backHint: Boolean, onExcluded: (Set<String>) -> Unit, onNext: () -> Unit, onLoad: () -> Unit, onAll: () -> Unit
) {
    val nf = remember { NumberFormat.getIntegerInstance(Lang.locale()) }
    val go = remember { FocusRequester() }
    LaunchedEffect(Unit) { delay(150); runCatching { go.requestFocus() } }
    val langNames = remember(ask) { rows.associate { it.code to ask.cats.filter { c -> c.lang == it.code }.map { c -> c.name } } }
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
            FocusButton("Laden", Modifier.focusRequester(go), primary = true) { if (keptCategories > 0) onLoad() }
            FocusButton("Weiter") { onNext() }
            FocusButton("Alle auswählen") { onExcluded(excluded - rows.flatMap { langNames[it.code].orEmpty() }.toSet()) }
            FocusButton("Keine auswählen") { onExcluded(excluded + rows.flatMap { langNames[it.code].orEmpty() }) }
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
            gridItems(rows, key = { it.code }) { r ->
                LangTile(r.code, nf.format(r.categories) + " Kategorien", ContentChoiceLogic.languageKept(ask.cats, excluded, r.code)) {
                    onExcluded(ContentChoiceLogic.toggleLanguage(ask.cats, excluded, r.code))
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

/** Step 2: every category: folders, search, filter by type, select all / none on what is shown. */
@Composable
private fun ContentCategories(
    ask: PlaylistStore.ContentAsk, excluded: Set<String>, keptCategories: Int,
    backHint: Boolean, onExcluded: (Set<String>) -> Unit, onLoad: () -> Unit, onAll: () -> Unit
) {
    val nf = remember { NumberFormat.getIntegerInstance(Lang.locale()) }
    val go = remember { FocusRequester() }
    LaunchedEffect(Unit) { delay(150); runCatching { go.requestFocus() } }
    val cats = ask.cats
    val byName = remember(ask) { cats.associateBy { it.name } }
    val keys = remember(ask) { cats.associate { it.name to ContentChoiceLogic.searchKey(it.name) } }
    val layout = remember(ask) { ContentChoiceLogic.folders(cats.map { it.name }) }
    val fresh = remember(ask) { ContentChoiceLogic.newCategories(cats, ask.known).map { it.name }.toHashSet() }
    var query by remember { mutableStateOf("") }
    var applied by remember { mutableStateOf("") }
    LaunchedEffect(query) { delay(250); applied = query }   // a short pause after typing, so thousands of names are filtered once
    var kind by remember { mutableStateOf<Kind?>(null) }
    var onlyNew by remember { mutableStateOf(false) }
    var openFolders by remember { mutableStateOf<Set<String>>(emptySet()) }
    val searching = applied.isNotBlank()
    // Names that pass the type filter, the search (every typed word must be part of the name) and "new only"
    val visible = remember(applied, kind, onlyNew, ask) {
        ContentChoiceLogic.visible(cats, keys, kind, applied).let { l -> if (onlyNew) l.filter { it in fresh } else l }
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
    fun keep(n: String) = n !in excluded
    Column(
        Modifier.widthIn(max = 1000.dp).fillMaxHeight().padding(horizontal = DS.PageX, vertical = DS.PageY),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Kategorien auswählen", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text(
            "Das sind alle Kategorien der Playlist. Gib Zeichen oder Präfixe ein, zum Beispiel „DE |“ oder „24/7“, und wähle die gefundenen Kategorien mit „Alle auswählen“ oder „Keine auswählen“. Mit OK wählst du eine Kategorie ab, mit Rechts öffnest du einen Ordner.",
            color = Muted, fontSize = 15.sp, lineHeight = 21.sp
        )
        if (fresh.isNotEmpty()) Text(
            nf.format(fresh.size) + " neue Kategorien seit deiner letzten Auswahl. Sie bleiben gewählt, bis du sie abwählst.",
            color = Accent2, fontSize = 14.sp
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            FocusButton("Laden", Modifier.focusRequester(go), primary = true) { if (keptCategories > 0) onLoad() }
            FocusButton("Alle auswählen") { onExcluded(ContentChoiceLogic.setKept(excluded, visible, keep = true)) }
            FocusButton("Keine auswählen") { onExcluded(ContentChoiceLogic.setKept(excluded, visible, keep = false)) }
            FocusButton("Alles laden") { onAll() }
            Text(
                if (backHint) "Noch einmal Zurück drücken zum Abbrechen"
                else if (keptCategories == 0) "Bitte mindestens eine Kategorie wählen."
                else nf.format(cats.count { keep(it.name) }) + " von " + nf.format(cats.size) + " Kategorien gewählt",
                color = if (keptCategories == 0) DS.Error else Accent2, fontSize = 14.sp
            )
        }
        Field(query, { query = it }, "Kategorien suchen, z. B. EU | DE", height = 52.dp)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            for ((label, k) in listOf("Alle" to null, "Live TV" to Kind.LIVE, "Filme" to Kind.MOVIE, "Serien" to Kind.SERIES)) {
                FocusButton(label, primary = kind == k, compact = true) { kind = k }
            }
            if (fresh.isNotEmpty()) FocusButton("Neue Kategorien", primary = onlyNew, compact = true) { onlyNew = !onlyNew }
            Text(nf.format(visible.size) + " Kategorien", color = Muted, fontSize = 14.sp)
        }
        if (rows.isEmpty()) Text("Keine Kategorie gefunden", color = Muted, fontSize = 15.sp)
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(rows, key = { it.key }) { r ->
                when (r) {
                    is CatRow.Folder -> {
                        val st = ContentChoiceLogic.folderState(r.members) { keep(it) }
                        ChoiceRow(
                            r.label, nf.format(r.members.size) + " Kategorien", "", st, indent = false, folder = true, open = r.open,
                            onToggle = { onExcluded(ContentChoiceLogic.setKept(excluded, r.members, keep = st != ContentChoiceLogic.State.ALL)) },
                            onOpen = { openFolders = openFolders + r.label },
                            onClose = { openFolders = openFolders - r.label }
                        )
                    }
                    is CatRow.Cat -> {
                        val n = byName[r.name]
                        ChoiceRow(
                            r.name, if (n == null || n.count <= 0) "" else nf.format(n.count) + " Einträge",   // counts are not known before the download
                            if (n == null || n.lang == LangTagLogic.UNKNOWN) "" else n.lang.uppercase(),
                            if (keep(r.name)) ContentChoiceLogic.State.ALL else ContentChoiceLogic.State.NONE,
                            indent = r.indent, folder = false, open = false,
                            onToggle = { onExcluded(ContentChoiceLogic.setKept(excluded, listOf(r.name), keep = !keep(r.name))) },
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
    title: String, count: String, tag: String, state: ContentChoiceLogic.State, indent: Boolean, folder: Boolean, open: Boolean,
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
        if (tag.isNotEmpty()) Text(tag, color = inkMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, raw = true)
        if (folder) AppIcon(if (open) AIcon.Down else AIcon.Right, inkMuted, size = 16.dp)
    }
}
