package com.ipvio.stream

import android.content.Context
import android.os.SystemClock
import android.util.LruCache
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.Request

/**
 * Filmweb ratings for the detail page ([FilmwebLogic]). Only one open title is looked up at a time. Successful ratings
 * are saved. Missing results are retried on a later visit after a short cooldown.
 */
object Filmweb {
    private const val PREFS = "ipvio_filmweb"
    /** Pause between two titles, so the site is not asked in bursts. */
    private const val GAP_MS = 700L
    private const val RETRY_MS = 60_000L

    private val lock = Mutex()
    private val retryAfter = LruCache<String, Long>(128)
    @Volatile private var last = 0L
    @Volatile private var mem: MutableMap<String, String>? = null

    /** Changes with every new answer, so the open page shows it. */
    var version by mutableIntStateOf(0)
        private set

    private fun httpGet(url: String): String? = try {
        val req = Request.Builder().url(url).header("Accept", "application/json").header("Accept-Language", "pl-PL,pl;q=0.9").build()
        Net.base.newCall(req).execute().use { r -> if (r.isSuccessful) r.body?.string() else null }
    } catch (e: Exception) {
        null
    }

    private fun prefs(c: Context) = c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun load(c: Context): MutableMap<String, String> = mem ?: synchronized(this) {
        mem ?: java.util.concurrent.ConcurrentHashMap<String, String>().also { m ->
            prefs(c).all.forEach { (k, v) -> if (v is String) m[k] = v }
            mem = m
        }
    }

    private fun key(item: Item, year: Int?) = MatchLogic.norm(MatchLogic.searchTitle(item.title)) + "|" + (year ?: 0)

    /** Known rating of this title, or null (not asked yet, or nothing found). */
    fun cached(c: Context, item: Item, year: Int?): Double? =
        load(c)[key(item, year)]?.toDoubleOrNull()

    /**
     * Fetches the rating of one title. Does nothing when the setting is off, the title has a cached rating or
     * it is a live channel.
     */
    suspend fun fetch(c: Context, item: Item, year: Int?) {
        if (!General.filmwebRatings || item.kind == Kind.LIVE || DemoMode.active) return
        val query = FilmwebLogic.searchTitle(item.title)
        if (query.isBlank()) return
        val ctx = c.applicationContext
        val k = key(item, year)
        val saved = load(ctx)
        if (saved[k]?.toDoubleOrNull() != null) return
        lock.withLock {
            val now = SystemClock.elapsedRealtime()
            if (saved[k]?.toDoubleOrNull() != null || now < (retryAfter[k] ?: 0L)) return
            val wait = GAP_MS - (now - last)
            if (wait > 0) kotlinx.coroutines.delay(wait)
            val tv = item.kind == Kind.SERIES
            val value = withContext(Dispatchers.IO) {
                val hits = FilmwebLogic.hits(httpGet(FilmwebLogic.searchUrl(query)))
                val hit = FilmwebLogic.pick(hits, item.title, year, tv) {
                    FilmwebLogic.infoYear(httpGet(FilmwebLogic.infoUrl(it.id, tv)))
                }
                hit?.let { FilmwebLogic.rating(httpGet(FilmwebLogic.ratingUrl(it.id))) }
            }
            last = SystemClock.elapsedRealtime()
            if (value == null) {
                retryAfter.put(k, last + RETRY_MS)
                Diag.note("Filmweb: no rating for " + item.title.take(60))
                return
            }
            val v = value.toString()
            saved[k] = v
            prefs(ctx).edit().putString(k, v).apply()
            version++
        }
    }
}
