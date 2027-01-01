package com.ipvio.stream

import android.content.Context
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** T-760: whether Settings > Help shows the page "Ask Vio". The settings header reads it for the title and the back arrow. */
internal object AskNav {
    var open by mutableStateOf(false)
    /** Row name for the settings search: Help opens with this page. */
    const val ROW = "ask"
}

/** A question and the sections found for it, best first; empty = no answer in the guides. */
internal class AskResult(val question: String, val hits: List<GuideSection>)

private const val MAX_QUESTION = 200

/** A wide button grows with the cursor; the box around it cuts off what sticks out. */
internal val ASK_ZOOM_ROOM = 10.dp

/**
 * T-760b: a question about the app, answered with a section of the guides. Works offline and without AI; nothing is sent.
 * [field] is the input field, where the cursor starts on TV.
 */
@Composable
internal fun AskPage(ctx: Context, field: FocusRequester) {
    val touch = isTouch()
    val scope = rememberCoroutineScope()
    val app = Lang.code()
    var question by remember { mutableStateOf("") }
    var result by remember(app) { mutableStateOf<AskResult?>(null) }
    var shown by remember(result) { mutableIntStateOf(0) }
    var job by remember { mutableStateOf<Job?>(null) }
    // null = still reading; a question asked meanwhile waits in [pending]
    val guide by produceState<Result<GuideLogic.Guide?>?>(null, app) { value = null; value = Result.success(AskGuide.load(ctx, app)) }
    var pending by remember { mutableStateOf<String?>(null) }
    val answer = remember { FocusRequester() }

    LaunchedEffect(pending, guide) {
        val q = pending ?: return@LaunchedEffect
        val g = guide ?: return@LaunchedEffect
        pending = null
        job?.cancel()
        job = scope.launch {
            result = AskResult(q, g.getOrNull()?.let { AskGuide.find(it, q) }.orEmpty())
            if (touch) return@launch
            // The field takes the cursor back when its keyboard closes; the answer gets it after that
            repeat(2) { withFrameNanos { } }
            focusSoon(FocusSwapLogic.MIN_WAIT_MS) { runCatching { answer.requestFocus() }.getOrDefault(false) }
        }
    }
    fun ask(text: String) { text.trim().takeIf { it.isNotEmpty() }?.let { pending = it } }

    var canVoice by remember { mutableStateOf(VoiceSearch.available(ctx)) }
    val voice = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.takeIf { it.isNotBlank() }?.let {
            question = it.take(MAX_QUESTION)
            ask(question)
        }
    }

    SettingBox {
        if (result == null) Text(ASK_HELLO, color = Tok.TextHi, fontSize = DS.TextLead, fontWeight = FontWeight.Bold)
        Hint(if (GuideLogic.langFor(app) == app) ASK_INTRO else ASK_ENGLISH)
        Field(
            question, { question = it.take(MAX_QUESTION) }, ASK_HINT, Modifier.padding(vertical = 4.dp), inner = Modifier.focusRequester(field),
            onDone = { ask(question) }, phone = PhoneKeyboardLogic.Mode.SHARED
        )
        PillRow(Alignment.CenterVertically) {
            PillButton(ASK_GO, light = true, icon = AIcon.Search) { ask(question) }
            if (canVoice) PillButton(ASK_SPEAK, icon = AIcon.Mic) {
                val intent = VoiceSearch.intent().putExtra(RecognizerIntent.EXTRA_PROMPT, Lang.tr(ASK_HINT))
                runCatching { voice.launch(intent) }.onFailure { canVoice = false }
            }
        }
    }
    val r = result
    when {
        pending != null -> LoadingLine("Lade …")
        r == null -> Unit
        r.hits.isEmpty() -> AskNothing(ctx, answer)
        else -> {
            AskAnswer(ctx, r.hits[shown.coerceIn(r.hits.indices)], answer)
            if (r.hits.size > 1) SettingBox {
                Hint(ASK_MORE)
                r.hits.forEachIndexed { i, hit ->
                    if (i != shown) GuideDirection(hit) {
                        ListButton(if (hit.title == hit.pageTitle) hit.title else hit.title + "  ·  " + hit.pageTitle, Modifier.fillMaxWidth().padding(horizontal = ASK_ZOOM_ROOM), raw = true) {
                            runCatching { answer.requestFocus() }   // first, because this button goes away
                            shown = i
                        }
                    }
                }
            }
        }
    }
}

/** One section of the guides with the way to the whole guide: QR code on TV, browser on touch. */
@Composable
private fun AskAnswer(ctx: Context, hit: GuideSection, focus: FocusRequester) {
    val touch = isTouch()
    val target = HelpLinkLogic.Target(hit.page)
    SettingBox {
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GuideDirection(hit) {
                    Text(hit.title, color = Tok.TextHi, fontSize = DS.TextLead, fontWeight = FontWeight.Bold, raw = true, modifier = Modifier.fillMaxWidth())
                    if (hit.pageTitle != hit.title) Text(hit.pageTitle, color = Accent2, fontSize = DS.TextHint, raw = true, modifier = Modifier.fillMaxWidth())
                    GuideLogic.pieces(hit.text).forEachIndexed { i, piece -> ReadingText(piece, if (i == 0) Modifier.focusRequester(focus) else Modifier) }
                }
                if (touch) PillButton(ASK_GUIDE, icon = AIcon.External) { openHelp(ctx, target) }
            }
            if (!touch) HelpQr(target, 150.dp)
        }
    }
}

@Composable
private fun AskNothing(ctx: Context, focus: FocusRequester) {
    val touch = isTouch()
    SettingBox {
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(ASK_NONE, color = Tok.TextHi, fontSize = DS.TextLead, fontWeight = FontWeight.Bold)
                ReadingText(Lang.tr(ASK_NONE_HINT), Modifier.focusRequester(focus))
                if (touch) PillButton("Hilfe im Browser öffnen") { openHelp(ctx, HelpLinkLogic.ALL) }
            }
            if (!touch) HelpQr(HelpLinkLogic.ALL, 150.dp)
        }
    }
}

/**
 * A text the cursor can stand on (TV), so that a long answer scrolls with the arrow keys. It does nothing on OK, so it has the white
 * ring of an input field and not the fill of a button. On touch it is plain text.
 */
@Composable
private fun ReadingText(text: String, modifier: Modifier) {
    var f by remember { mutableStateOf(false) }
    val cursor = if (isTouch()) Modifier else modifier.focusRing(f, DS.RadiusKey).onFocusChanged { f = it.isFocused }.focusable()
    Text(text, color = Tok.TextHi, fontSize = DS.TextBody, lineHeight = 23.sp, raw = true, modifier = cursor.fillMaxWidth().padding(4.dp))
}

/** English guides read from left to right, also in an app language that does not (Hebrew). */
@Composable
private fun GuideDirection(hit: GuideSection, content: @Composable () -> Unit) {
    if (hit.lang == GuideLogic.FALLBACK) CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr, content = content) else content()
}
