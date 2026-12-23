package com.ipvio.stream

import androidx.compose.foundation.border
import android.app.Activity
import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import kotlinx.coroutines.launch

/** T-392: parts of the setup pages (Add playlist, loading, content choice, Discover step): the same on TV and touch. */

/** Page of the setup: theme colour with slightly darker edges (DESIGN.md 4.6), one plain colour on a weak device. */
internal fun Modifier.setupPage(): Modifier =
    if (DevicePerf.reduceVisuals) background(Bg)
    else background(Bg).background(Brush.radialGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.35f)), radius = 1400f))

/**
 * Touch: the content ends above the open keyboard, so the field being edited scrolls into the free part (a phone in landscape keeps only about
 * half its height). The window reaches behind the system bars there, so it only reports the keyboard; without this mode Android may push the page as well.
 */
@Composable
internal fun Modifier.aboveKeyboard(): Modifier {
    if (!isTouch()) return this
    val window = (LocalContext.current as? Activity)?.window
    DisposableEffect(window) {
        val before = window?.attributes?.softInputMode
        @Suppress("DEPRECATION")   // the only mode that reports the keyboard height before Android 11
        window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        onDispose { if (before != null) window.setSoftInputMode(before) }
    }
    return imePadding()
}

/** One way to go on: icon, what it is, and one line that says who needs it. [primary] = the recommended one. */
@Composable
internal fun WayRow(icon: AIcon, title: String, sub: String, modifier: Modifier = Modifier, primary: Boolean = false, onClick: () -> Unit) {
    var f by remember { mutableStateOf(false) }
    val inGroup = keyInGroup()
    val back = keyStepsBack(f, primary)
    val c = keyButtonColors(f, primary, back)
    val shape = RoundedCornerShape(DS.RadiusKey)
    FocusInkScope(f) {
        Row(
            modifier.fillMaxWidth().keyRing(KeyGroupLogic.ring(f, primary, inGroup), DS.RadiusKey).keyClip(shape) { f }.background(c.bg).keyEdge()
                .border(DS.Line, c.line, shape).focusOutline(KeyGroupLogic.outline(f, primary, inGroup), shape)
                .onFocusChanged { f = it.isFocused }.clickable(role = Role.Button, onClick = onClick)
                .heightIn(min = touchHeight(64.dp)).padding(horizontal = 18.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AppIcon(icon, c.text, size = 26.dp)
            Column(Modifier.weight(1f)) {
                Text(title, color = c.text, fontSize = DS.TextLead, fontWeight = FontWeight.Bold)
                Text(sub, color = if ((primary && !back) || f) c.text else Tok.TextMid, fontSize = DS.TextHint, lineHeight = 20.sp)
            }
            AppIcon(AIcon.Right, c.text, size = 18.dp)
        }
    }
}

/**
 * What went wrong and what to do next, above the form: the message of the load, the next step ([ImportFlowLogic.help]) and its buttons.
 * [first] goes on the first button, so the cursor stands on the way out.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ProblemBox(message: String, help: ImportFlowLogic.Help, first: FocusRequester? = null, onAct: (ImportFlowLogic.Act) -> Unit) {
    val ink = if (help.calm) Accent2 else DS.Error
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(DS.RadiusKey)).background(Surf).padding(16.dp).semantics { liveRegion = LiveRegionMode.Polite },
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        AppIcon(if (help.calm) AIcon.Info else AIcon.Warning, ink, size = 24.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(message, color = Tok.TextHi, fontSize = DS.TextLead, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold)
            help.next?.let { Text(it, color = Tok.TextMid, fontSize = DS.TextBody, lineHeight = 22.sp) }
            val guide = HelpLinkLogic.forPlaylist(message)   // T-481
            if (help.acts.isNotEmpty() || guide != null) FlowRow(Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                help.acts.forEachIndexed { i, a ->
                    FocusButton(ImportFlowLogic.actText(a), if (i == 0 && first != null) Modifier.focusRequester(first) else Modifier, compact = true) { onAct(a) }
                }
                if (guide != null) HelpButton(guide)
            }
        }
    }
}

/**
 * The playlist is there: what was loaded per type, what the choice left out, and the way on. [firstPlaylist] adds the quiet line to the simple
 * mode ([onSimple] opens its settings with the preview; nothing is switched on here).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ImportResult(firstPlaylist: Boolean, first: FocusRequester, onDone: () -> Unit, onSimple: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val nf = remember { NumberFormat.getIntegerInstance(Lang.locale()) }
    val url = remember { PlaylistStore.savedUrl(ctx) }
    val busy = PlaylistStore.rechooseAsk != null || PlaylistStore.rechooseReading
    val left = remember(busy) { url?.let { ContentChoiceStore.get(ctx, it) }.orEmpty() }
    // The numbers were counted with this choice. A later change that is only applied to the stored list does not count again: then no numbers
    val counted = remember { left }
    val counts = remember(busy) { url?.let { PlaylistStore.typeCounts(ctx, it) } }?.takeIf { left == counted || ContentChoiceStore.onlyChosen(ctx, url.orEmpty()) }
    val mask = remember { url?.let { PlaylistMode.types(ctx, it) } ?: PlaylistModeLogic.ALL }
    val choice = remember(left) { url?.let { ImportFlowLogic.choice(ContentChoiceStore.seen(ctx, it), left) { n -> LangTagLogic.detect(n) ?: LangTagLogic.UNKNOWN } } }
    var note by remember { mutableStateOf<String?>(null) }

    Text("Deine Playlist ist da", color = Tok.TextHi, fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold)
    if (counts != null) Row(Modifier.padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(36.dp)) {
        listOf(Triple(PlaylistModeLogic.LIVE, "Live TV", counts.live), Triple(PlaylistModeLogic.MOVIES, "Filme", counts.movies), Triple(PlaylistModeLogic.SERIES, "Serien", counts.series)).forEach { (bit, label, n) ->
            val on = mask and bit != 0
            Column {
                if (on) Text(nf.format(n), color = Tok.TextHi, fontSize = 34.sp, lineHeight = 40.sp, fontWeight = FontWeight.Bold, style = TNUM, maxLines = 1, raw = true)
                else Text("Abgewählt", color = Tok.TextLow, fontSize = DS.TextLead, lineHeight = 40.sp)
                Text(label, color = Tok.TextMid, fontSize = DS.TextBody)
            }
        }
    }
    if (choice != null && (choice.left > 0 || choice.noCountry > 0)) Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(nf.format(choice.seen - choice.left) + " von " + nf.format(choice.seen) + " Kategorien gewählt", color = Tok.TextMid, fontSize = DS.TextBody)
        if (choice.noCountry > 0) Text(Lang.tr("Davon ohne erkennbares Land: {0}").replace("{0}", nf.format(choice.noCountry)), color = Tok.TextMid, fontSize = DS.TextBody, raw = true)
    }
    KeyGroup { group ->
        FlowRow(group.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            FocusButton("Los geht’s", Modifier.focusRequester(first), primary = true) { onDone() }
            if (url != null) FocusButton("Auswahl ändern") { if (!busy) scope.launch { note = PlaylistStore.rechoose(ctx, url) } }
        }
    }
    if (busy && PlaylistStore.rechooseAsk == null) LoadingLine("Kategorien werden gelesen …", keys = true)
    note?.let { Text(it, color = Tok.TextMid, fontSize = DS.TextBody, lineHeight = 22.sp) }
    if (ImportFlowLogic.offersSimple(firstPlaylist, Boomer.enabled)) {
        Column(Modifier.padding(top = 26.dp).widthIn(max = 620.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Richtest du die App für jemanden ein, der es einfach haben möchte? Dann gibt es eine Ansicht mit wenigen großen Kacheln und ohne Menü.", color = Tok.TextMid, fontSize = DS.TextBody, lineHeight = 23.sp)
            FocusButton("Einfachen Modus ansehen", compact = true) { onSimple() }
        }
    }
}

/** Live TV, Movies and Series while they load, one line each. Only for sources that deliver them in parts. */
@Composable
internal fun ImportSteps(states: List<ImportFlowLogic.State>, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(34.dp), verticalAlignment = Alignment.CenterVertically) {
        listOf("Live TV", "Filme", "Serien").forEachIndexed { i, label ->
            val s = states[i]
            val live = s == ImportFlowLogic.State.RUN
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                // State by shape, never by colour alone: check, filled key, empty key
                if (s == ImportFlowLogic.State.DONE) AppIcon(AIcon.Check, Accent2, size = 20.dp)
                else Spacer(Modifier.width(20.dp).size(20.dp).drawBehind {
                    val h = size.height * if (live) 0.62f else 0.16f
                    drawRect(if (live) Accent2 else DS.KeyTrack, Offset(size.width * 0.18f, (size.height - h) / 2f), Size(size.width * 0.64f, h))
                })
                Column {
                    Text(label, color = if (live || s == ImportFlowLogic.State.DONE) Tok.TextHi else Tok.TextLow, fontSize = DS.TextBody, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    Text(ImportFlowLogic.stateText(s), color = Tok.TextLow, fontSize = DS.TextHint, maxLines = 1)
                }
            }
        }
    }
}
