package com.ipvio.stream

import android.os.SystemClock
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

/** One title match is shared by Filmweb previews, ratings and trailers. */
object FilmwebCatalog {
    private const val LOOKUP_MS = 4_500L
    private const val MISS_MS = 60_000L
    private const val HIT_MS = 3_600_000L
    private val client by lazy { Net.base.newBuilder().followRedirects(false).build() }
    private val titles = LookupCache<FilmwebLogic.Hit>()
    private val previews = LookupCache<FilmwebLogic.Preview>()
    private val trailers = LookupCache<String>()

    private data class Cached<T>(val value: T?, val until: Long)

    private class LookupCache<T : Any> {
        private val cache = LruCache<String, Cached<T>>(64)
        private val lock = Mutex()

        fun cached(key: String): T? = cache[key]?.takeIf { it.until > SystemClock.elapsedRealtime() }?.value

        suspend fun find(key: String, deadline: Long, load: suspend () -> T?): T? = lock.withLock {
            val now = SystemClock.elapsedRealtime()
            cache[key]?.takeIf { it.until > now }?.let { return@withLock it.value }
            if (now >= deadline) return@withLock null
            val value = load()
            val ttl = if (value == null) MISS_MS else HIT_MS
            cache.put(key, Cached(value, SystemClock.elapsedRealtime() + ttl))
            value
        }
    }

    private fun key(item: Item, year: Int?): String? {
        if (item.kind == Kind.LIVE || DemoMode.active) return null
        return FilmwebLogic.cacheKey(item.kind, item.title, year)
    }

    fun cachedPreview(item: Item, year: Int?): FilmwebLogic.Preview? = key(item, year)?.let(previews::cached)

    suspend fun preview(item: Item, year: Int?): FilmwebLogic.Preview? {
        val key = key(item, year) ?: return null
        val deadline = SystemClock.elapsedRealtime() + LOOKUP_MS
        return previews.find(key, deadline) {
            val hit = title(item, year, key, deadline) ?: return@find null
            withContext(Dispatchers.IO) { FilmwebLogic.preview(get(FilmwebLogic.previewUrl(hit.id), "application/json", deadline), hit.id) }
        }
    }

    suspend fun rating(item: Item, year: Int?): Double? {
        val key = key(item, year) ?: return null
        val deadline = SystemClock.elapsedRealtime() + LOOKUP_MS
        val hit = title(item, year, key, deadline) ?: return null
        return withContext(Dispatchers.IO) { FilmwebLogic.rating(get(FilmwebLogic.ratingUrl(hit.id), "application/json", deadline)) }
    }

    suspend fun trailer(item: Item, year: Int?): String? {
        val key = key(item, year) ?: return null
        val deadline = SystemClock.elapsedRealtime() + LOOKUP_MS
        return trailers.find(key, deadline) {
            val hit = title(item, year, key, deadline) ?: return@find null
            withContext(Dispatchers.IO) {
                val videos = get(FilmwebLogic.videosUrl(hit, year, item.kind == Kind.SERIES), "text/html", deadline)
                    ?: return@withContext null
                FilmwebLogic.trailerPages(videos).take(3).firstNotNullOfOrNull { page ->
                    FilmwebLogic.trailerMedia(get(page, "text/html", deadline))
                }
            }
        }
    }

    private suspend fun title(item: Item, year: Int?, key: String, deadline: Long): FilmwebLogic.Hit? = titles.find(key, deadline) {
        withContext(Dispatchers.IO) {
            val tv = item.kind == Kind.SERIES
            val query = FilmwebLogic.searchTitle(item.title)
            val hits = FilmwebLogic.hits(get(FilmwebLogic.searchUrl(query), "application/json", deadline))
            FilmwebLogic.pick(hits, item.title, year, tv) {
                FilmwebLogic.infoYear(get(FilmwebLogic.infoUrl(it.id, tv), "application/json", deadline))
            }
        }
    }

    private fun get(url: String, accept: String, deadline: Long): String? {
        var address = url.toHttpUrlOrNull() ?: return null
        repeat(3) {
            val remaining = deadline - SystemClock.elapsedRealtime()
            if (remaining <= 0 || !address.isHttps || address.host != "www.filmweb.pl" || address.port != 443) return null
            val request = Request.Builder().url(address).header("Accept", accept).header("Accept-Language", "pl-PL,pl;q=0.9").build()
            val call = client.newCall(request)
            call.timeout().timeout(remaining, TimeUnit.MILLISECONDS)
            try {
                call.execute().use { response ->
                    if (!response.isRedirect) return if (response.isSuccessful) response.peekBody(1024L * 1024).string() else null
                    address = response.header("Location")?.let(address::resolve) ?: return null
                }
            } catch (_: IOException) {
                return null
            }
        }
        return null
    }
}
