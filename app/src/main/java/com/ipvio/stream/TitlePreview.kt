package com.ipvio.stream

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * T-260: "Play" from the preview popup, as the detail page does it: the resume point first (with its position), otherwise
 * the first episode of a series or the movie itself. Returns (title, address, start position) or null when nothing plays.
 */
private suspend fun playTarget(ctx: Context, item: Item): Triple<String, String, Long>? = withContext(BgWork.io) {
    val resume = WatchStore.entries.firstOrNull { it.itemId == item.id }
    if (resume != null) {
        val t = WatchStore.target(ctx, item, resume)
        return@withContext if (t.second.isBlank()) null else Triple(t.first, t.second, resume.pos)
    }
    if (item.kind != Kind.SERIES) {
        val url = DownloadStore.localUrlFor(ctx, item) ?: item.url
        return@withContext if (url.isBlank()) null else Triple(item.title, url, 0L)
    }
    val full = if (LazySeries.loaded(item)) LazySeries.full(item) else (LazySeries.load(ctx, item) ?: return@withContext null)
    val first = TitlePreviewLogic.firstEpisode(full.episodes.map { it.season to it.num }) ?: return@withContext null
    val ep = full.episodes.firstOrNull { it.season == first.first && it.num == first.second } ?: return@withContext null
    val pref = VariantPref.get(ctx, item.id)
    val url = pickVariant(ep, pref.first, pref.second, pref.third, PlaybackPrefs.cap(ctx)).url
    if (url.isBlank()) null else Triple(item.title + " S" + ep.season + "E" + ep.num, url, 0L)
}

/**
 * T-260: long OK (or long press on touch) on a title of the category grid. A cinema panel over the whole screen: the
 * picture (the trailer after [TitlePreviewLogic.TRAILER_DELAY_MS], before that the backdrop or the poster), the main facts
 * and all buttons of the detail page, in view without scrolling on TV (the buttons wrap on a narrow screen).
 * [onPlay] gets (title, address, start position); [onOpen] opens the detail page of the title. Back closes it.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TitlePreview(item: Item, onPlay: (String, String, Long) -> Unit, onOpen: () -> Unit, onClose: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val m = rememberFullMeta(item, rememberMeta(item))
    BackHandler(onBack = onClose)

    // Opening animation: fade in and grow from 96 % to 100 %, 160 ms (DESIGN.md 3)
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val appear by animateFloatAsState(if (shown) 1f else 0f, tween(160), label = "titlePreview")

    var trailerOn by remember { mutableStateOf(false) }
    LaunchedEffect(item.id) {
        delay(TitlePreviewLogic.TRAILER_DELAY_MS)
        trailerOn = true
    }

    // Button state is read again after each change (ver)
    var ver by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    val playFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { playFocus.requestFocus() } }

    val hasResume = remember(item.id) { WatchStore.entries.any { it.itemId == item.id } }
    val fav = remember(item.id, ver) { Library.isFav(item.id) }
    val inList = remember(item.id, ver) { Library.isWatch(item.id) }
    val seenMovie = remember(item.id, ver) { item.kind != Kind.SERIES && EpProgress.of(ctx, item.id)[ResumeLogic.key(0, 0)]?.done == true }

    val key = m?.trailerKey
    val picUrl = m?.backdrop?.let { smallBackdrop(it) } ?: m?.poster?.let { cardPoster(it) }

    // Picture box: always 16:9, the trailer replaces the still in the same place (nothing moves when it starts)
    val picture: @Composable (Modifier) -> Unit = { mod ->
        Box(mod.aspectRatio(16f / 9f).clip(RoundedCornerShape(DS.RadiusCard)).background(Muted.copy(alpha = 0.2f))) {
            if (trailerOn && key != null) {
                TrailerPreview(key, active = true, trailerLang = m?.trailerLang, modifier = Modifier.fillMaxSize())
            } else if (picUrl != null) {
                AsyncImage(picUrl, item.title, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            }
        }
    }

    // Title, facts, ratings and description
    val info: @Composable (Modifier) -> Unit = { mod ->
        Column(mod, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(item.title, color = Color.White, fontSize = spx(30), fontWeight = FontWeight.Bold, maxLines = 2, raw = true)
            val facts = listOfNotNull(
                m?.year,
                m?.runtime?.let { "$it min" },
                m?.genres?.take(3)?.joinToString(" · ")?.ifBlank { null }
            ).joinToString("  ·  ")
            if (facts.isNotEmpty()) Text(facts, color = Muted, fontSize = spx(16), raw = true)
            val ratings = listOfNotNull(
                m?.imdbRating?.let { "IMDb $it" },
                m?.rtRating?.let { "Rotten Tomatoes $it" }
            ).joinToString("   ")
            if (ratings.isNotEmpty()) Text(ratings, color = Color.White, fontSize = spx(16), raw = true)
            val overview = m?.overview
            if (!overview.isNullOrBlank()) Text(overview, color = Color.White.copy(alpha = 0.85f), fontSize = spx(16), maxLines = 5, raw = true)
        }
    }

    // Same buttons as the detail page; the series "Seen" choice (season or series) stays on the detail page
    val buttons: @Composable () -> Unit = {
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            FocusButton(if (hasResume) "Fortsetzen" else if (seenMovie) "Erneut abspielen" else "Abspielen",
                modifier = Modifier.focusRequester(playFocus), primary = true, compact = true) {
                if (!busy) {
                    busy = true
                    scope.launch {
                        val t = playTarget(ctx, item)
                        busy = false
                        if (t != null) onPlay(t.first, t.second, t.third)
                    }
                }
            }
            if (key != null) FocusButton(if (trailerOn) "Trailer stoppen" else "Trailer", compact = true) { trailerOn = !trailerOn }
            FocusButton(if (fav) "Favorit" else "Zu Favoriten", compact = true) { Library.toggleFav(ctx, item.id); ver++ }
            FocusButton(if (inList) "In Meiner Liste" else "Meine Liste", compact = true) { Library.toggleWatch(ctx, item.id); ver++ }
            if (item.kind == Kind.SERIES) {
                FocusButton("Gesehen", compact = true) { onOpen() }
            } else {
                FocusButton(if (seenMovie) "Als ungesehen markieren" else "Als gesehen markieren", compact = true) {
                    EpProgress.mark(ctx, item.id, listOf(ResumeLogic.key(0, 0)), !seenMovie)
                    ver++
                }
                if (item.url.isNotBlank()) FocusButton("Extern", compact = true) { openExternal(ctx, item.url, item.title) }
            }
            FocusButton("Details", compact = true) { onOpen() }
            PillButton("Zurück", light = true) { onClose() }
        }
    }

    BoxWithConstraints(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.72f * appear)).padding(horizontal = 40.dp, vertical = 28.dp)
    ) {
        val wide = maxWidth >= 600.dp   // TV and tablet: picture beside the text; phone: stacked
        Column(
            Modifier.align(Alignment.Center).fillMaxWidth()
                .graphicsLayer {
                    alpha = appear
                    scaleX = 0.96f + 0.04f * appear
                    scaleY = 0.96f + 0.04f * appear
                }
                .clip(RoundedCornerShape(DS.RadiusPanel))
                .background(Surf)
                .padding(28.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            if (wide) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                    picture(Modifier.weight(0.56f))
                    info(Modifier.weight(0.44f))
                }
            } else {
                picture(Modifier.fillMaxWidth())
                info(Modifier.fillMaxWidth())
            }
            buttons()
        }
    }
}
