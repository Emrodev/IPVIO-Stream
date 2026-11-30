package com.ipvio.stream

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay

/**
 * Reviews of a title from TMDB. Written by TMDB users, mostly in English; the app shows them as they are.
 * Long reviews are shortened, OK shows the whole text.
 */
@Composable
fun ReviewsDialog(item: Item, onClose: () -> Unit) {
    val list by produceState<List<ReviewsLogic.Review>?>(null, item.id) { value = MetaRepo.reviews(item) }
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        val first = remember { FocusRequester() }
        val state = rememberLazyListState()
        var open by remember(item.id) { mutableStateOf<String?>(null) }
        Box(Modifier.fillMaxSize().background(Color(0xE6000000)), contentAlignment = Alignment.Center) {
            Column(
                Modifier.fillMaxWidth(0.72f).fillMaxHeight(0.86f).clip(RoundedCornerShape(DS.RadiusL))
                    .background(Tok.GlassStrong).padding(28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(Lang.tr("Kommentare") + "  ·  " + ShowName.of(item.title), raw = true, color = Tok.TextHi,
                    fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                val l = list
                when {
                    l == null -> Text("Wird geladen …", color = Muted, fontSize = 16.sp)
                    l.isEmpty() -> Text("Für diesen Titel gibt es bei TMDB noch keine Kommentare.", color = Muted, fontSize = 16.sp)
                    else -> {
                        LaunchedEffect(l) { delay(120); runCatching { first.requestFocus() } }
                        LazyColumn(Modifier.weight(1f), state = state, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(l, key = { it.author + it.date }) { r ->
                                val full = open == r.author + r.date
                                var f by remember { mutableStateOf(false) }
                                Column(
                                    Modifier.fillMaxWidth().clip(RoundedCornerShape(DS.RadiusM))
                                        .background(if (f) Color(0x1FFFFFFF) else Tok.Glass)
                                        .border(if (f) 2.dp else 0.dp, if (f) DS.FocusFill else Color.Transparent, RoundedCornerShape(DS.RadiusM))
                                        .then(if (r === l.first()) Modifier.focusRequester(first) else Modifier)
                                        .onFocusChanged { f = it.isFocused }
                                        .clickable { open = if (full) null else r.author + r.date }
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(r.author + (r.rating?.let { "  ·  ★ " + fmtRating(it) } ?: "") + "  ·  " + r.date,
                                        raw = true, color = Accent2, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                    Text(if (full) r.text else ReviewsLogic.short(r.text), raw = true, color = Tok.TextMid,
                                        fontSize = 16.sp, lineHeight = 24.sp)
                                    if (!full && r.text.length > ReviewsLogic.SHORT) Text("OK = mehr", color = Muted, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
                PillButton("Schließen", light = true) { onClose() }
            }
        }
    }
}

private fun fmtRating(v: Double): String = if (v % 1.0 == 0.0) v.toInt().toString() else String.format("%.1f", v)
