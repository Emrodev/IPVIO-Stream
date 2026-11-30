package com.ipvio.stream

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun ProgrammeDescriptionDialog(channel: Item, programme: EpgEntry, onClose: () -> Unit) {
    val closeFocus = remember { FocusRequester() }
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val step = with(LocalDensity.current) { 112.dp.toPx() }
    val description by produceState<String?>(programme.desc.takeIf { programme.longDescription == null }, programme) {
        value = withContext(Dispatchers.IO) { programme.longDescription?.read() } ?: programme.desc
    }
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        LaunchedEffect(Unit) { focusSoon(500) { runCatching { closeFocus.requestFocus() }.getOrDefault(false) } }
        Column(
            Modifier.widthIn(max = 760.dp).fillMaxWidth(.86f).heightIn(max = 540.dp)
                .clip(RoundedCornerShape(DS.RadiusL)).background(Tok.GlassStrong).padding(24.dp)
                .onPreviewKeyEvent { event ->
                    if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    val distance = when (event.key) {
                        Key.DirectionUp -> -step
                        Key.DirectionDown -> step
                        Key.PageUp -> -step * 3
                        Key.PageDown -> step * 3
                        else -> return@onPreviewKeyEvent false
                    }
                    scope.launch { scroll.scrollBy(distance) }
                    true
                },
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(programme.title, raw = true, color = Tok.TextHi, fontSize = 26.sp, fontWeight = FontWeight.Bold, maxLines = 3)
                    Text("${ShowName.of(channel.title)} · ${hhmm(programme.start)} – ${hhmm(programme.end)}", raw = true,
                        color = Tok.TextMid, fontSize = 15.sp, maxLines = 2)
                }
                SmallPill("Schließen", Modifier.focusRequester(closeFocus), icon = AIcon.Close, onClick = onClose)
            }
            val body = description
            if (body == null) Spinner(Accent2)
            else Column(Modifier.weight(1f, fill = false).verticalScroll(scroll)) {
                Text(body, raw = true, color = Tok.TextHi, fontSize = 17.sp, lineHeight = 26.sp)
            }
        }
    }
}
