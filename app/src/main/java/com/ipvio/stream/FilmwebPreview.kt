package com.ipvio.stream

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import kotlinx.coroutines.delay

@Composable
internal fun rememberFilmwebPreview(item: Item, year: Int?, dwellMs: Long = 0): FilmwebLogic.Preview? {
    if (item.kind == Kind.LIVE || DemoMode.active) return null
    var preview by remember(item.id, year) { mutableStateOf(FilmwebCatalog.cachedPreview(item, year)) }
    LaunchedEffect(item.id, year) {
        if (preview == null && dwellMs > 0) delay(dwellMs)
        preview = FilmwebCatalog.preview(item, year)
    }
    return preview
}

@Composable
internal fun rememberFilmwebRating(item: Item, year: Int?, dwellMs: Long = 0): Double? {
    if (!General.filmwebRatings || item.kind == Kind.LIVE || DemoMode.active) return null
    val ctx = LocalContext.current
    LaunchedEffect(item.id, year) {
        if (dwellMs > 0) delay(dwellMs)
        Filmweb.fetch(ctx, item, year)
    }
    return remember(item.id, year, Filmweb.version) { Filmweb.cached(ctx, item, year) }
}

/** Overlay display-only fields. TMDB IDs and ratings remain on the original metadata. */
internal fun filmwebPreviewMeta(filmweb: FilmwebLogic.Preview?, tmdb: Meta?, tv: Boolean): Meta? {
    filmweb ?: return tmdb
    val base = tmdb ?: Meta(0, tv, null, null, null, null, null)
    return base.copy(
        overview = filmweb.overview ?: base.overview,
        runtime = filmweb.runtime ?: base.runtime,
        year = filmweb.year?.toString() ?: base.year,
        genres = filmweb.genres.ifEmpty { base.genres },
    )
}

internal fun previewArtwork(filmweb: FilmwebLogic.Preview?, backdrop: String?, poster: String? = null, playlistLogo: String? = null): List<String> =
    listOfNotNull(filmweb?.backdrop, backdrop, filmweb?.poster, poster, playlistLogo).filter(String::isNotBlank).distinct()

internal fun previewStarRating(meta: Meta?, showTmdb: Boolean): Double? {
    meta ?: return null
    if (showTmdb && meta.tmdbId > 0) return meta.rating
    return meta.rating.takeIf { meta.imdbRating == null && meta.rtRating == null }
}

/** A failed image falls through to the next source. The returned state starts the category trailer timer. */
@Composable
internal fun PreviewArtwork(sources: List<String>, modifier: Modifier, onEmpty: @Composable () -> Unit = {}): Boolean {
    var index by remember(sources) { mutableIntStateOf(0) }
    val url = sources.getOrNull(index)
    var ready by remember(sources, url) { mutableStateOf(false) }
    if (url == null) onEmpty()
    else AsyncImage(url, null, modifier, contentScale = ContentScale.Crop, alignment = Alignment.TopEnd,
        onSuccess = { ready = true }, onError = { index++ })
    return ready
}
