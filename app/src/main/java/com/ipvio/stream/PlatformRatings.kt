package com.ipvio.stream

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/**
 * T-771: the platform ratings of MDBList for sorting and filtering, fetched in batches and kept in "platform_ratings.txt"
 * (logic in [PlatformRatingLogic]). It is a cache: not in the backup, deleted with the MDBList key. IMDb, Rotten Tomatoes and
 * TMDB ratings the app already has ([Meta]) count without any request.
 */
object PlatformRatings {
    private const val FILE = "platform_ratings.txt"
    /** Daily counter, new keys beside the key itself ("ipvio_mdblist" is not in the backup). */
    private const val PREFS = "ipvio_mdblist"
    private const val DAY = "bulk_day"
    private const val USED = "bulk_used"
    private const val SAVE_EVERY = 10

    enum class State { IDLE, LOADING, DAY_LIMIT, FAILED }

    /** Counts up when stored ratings changed. */
    var version by mutableIntStateOf(0)
        private set
    var state by mutableStateOf(State.IDLE)
        private set

    private val entries = ConcurrentHashMap<String, PlatformRatingLogic.Entry>()
    private var loaded = false
    @Volatile private var batch = PlatformRatingLogic.BATCH

    private fun file(c: Context) = File(c.applicationContext.filesDir, FILE)

    /** Reads the file once. Blocking: not on the main thread. */
    @Synchronized
    fun load(c: Context) {
        if (loaded) return
        loaded = true
        runCatching {
            val f = file(c)
            if (f.isFile) f.useLines { lines ->
                for (l in lines) PlatformRatingLogic.decodeLine(l)?.let { (k, e) -> entries.putIfAbsent(k, e) }
            }
        }
    }

    @Synchronized
    private fun save(c: Context) {
        runCatching {
            val tmp = File(c.applicationContext.filesDir, "$FILE.tmp")
            tmp.bufferedWriter().use { w ->
                w.write(PlatformRatingLogic.encodeHeader()); w.write("\n")
                for ((k, e) in entries) { w.write(PlatformRatingLogic.encodeLine(k, e)); w.write("\n") }
            }
            tmp.renameTo(file(c))
        }
    }

    @Synchronized
    fun clear(c: Context) {
        entries.clear()
        runCatching { file(c).delete() }
        batch = PlatformRatingLogic.BATCH
        state = State.IDLE
        version++
    }

    private fun refOf(m: Meta): PlatformRatingLogic.Ref? = PlatformRatingLogic.ref(m.isTv, m.tmdbId, m.imdbId)

    /** 0..100, null = no rating of [p] known for this title. */
    fun score(i: Item, p: PlatformRatingLogic.Platform): Int? {
        val m = MetaRepo.cached(i) ?: return null
        PlatformRatingLogic.ownScore(p, m.imdbRating, m.rtRating, m.rating?.takeIf { m.tmdbId > 0 })?.let { return it }
        return refOf(m)?.let { entries[it.key]?.score(p) }
    }

    /** The answer for one opened title (detail page) also counts for the lists (written to the file with the next batch). */
    internal fun noted(c: Context, isTv: Boolean, tmdbId: Int?, imdbId: String?, body: String) {
        runCatching {
            load(c)
            val ref = PlatformRatingLogic.ref(isTv, tmdbId ?: 0, imdbId) ?: return
            val scores = PlatformRatingLogic.scoresOf(org.json.JSONObject(body).optJSONArray("ratings"))
            entries[ref.key] = PlatformRatingLogic.Entry(System.currentTimeMillis(), scores)
        }
    }

    /**
     * Asks MDBList for the titles of [items] that have no fresh entry, most voted first, one batch after the other, until all are
     * stored, the daily budget is used up or a request fails. Cancelled when the list is left.
     */
    suspend fun fill(c: Context, items: List<Item>) = withContext(Dispatchers.IO) {
        load(c)
        val key = MdbListApi.currentKey(c)
        if (key.isEmpty()) return@withContext
        val now = System.currentTimeMillis()
        val votes = HashMap<PlatformRatingLogic.Ref, Int>()
        for (i in items) {
            ensureActive()
            val m = MetaRepo.cached(i) ?: continue
            val ref = refOf(m) ?: continue
            val e = entries[ref.key]
            if (e == null || !PlatformRatingLogic.fresh(e, now)) votes[ref] = m.votes
        }
        var todo = votes.entries.sortedByDescending { it.value }.map { it.key }
        if (todo.isEmpty()) { state = State.IDLE; return@withContext }
        state = State.LOADING
        var sent = 0
        var end = State.IDLE
        try {
            while (todo.isNotEmpty()) {
                ensureActive()
                val t = System.currentTimeMillis()
                if (MdbListApi.paused(t)) { end = State.FAILED; break }
                if (!takeRequest(c, t)) { end = State.DAY_LIMIT; break }
                val asked = PlatformRatingLogic.batches(todo, batch)
                val (code, body) = post(PlatformRatingLogic.batchUrl(asked[0].byTmdb, asked[0].isTv, key) ?: break, PlatformRatingLogic.batchBody(asked))
                    ?: run { end = State.FAILED; null to "" }
                if (code == null) break
                sent++
                val outcome = MdbListLogic.outcome(code)
                val got = if (outcome == MdbListLogic.Outcome.OK) PlatformRatingLogic.parseBatch(body, asked) else null
                if (got == null) {
                    Diag.note("MDBList batch: HTTP $code, ${asked.size} ids, no ratings")
                    // The account may take fewer ids than asked: once more with ten, before the key or the server is blamed
                    if (code in 400..499 && code != 429 && asked.size > PlatformRatingLogic.SMALL_BATCH) { batch = PlatformRatingLogic.SMALL_BATCH; continue }
                    batch = PlatformRatingLogic.BATCH   // ten did not help either: the size was not the reason
                    MdbListApi.pauseFor(outcome, System.currentTimeMillis())
                    end = if (outcome == MdbListLogic.Outcome.LIMIT) State.DAY_LIMIT else State.FAILED
                    break
                }
                val cut = PlatformRatingLogic.cutToSmall(asked, got.keys)
                if (cut) batch = PlatformRatingLogic.SMALL_BATCH
                val at = System.currentTimeMillis()
                val none = List<Int?>(PlatformRatingLogic.Platform.entries.size) { null }
                val done = if (cut) asked.filter { it.key in got } else asked
                for (r in done) entries[r.key] = PlatformRatingLogic.Entry(at, got[r.key] ?: none)
                val gone = done.toHashSet()
                todo = todo.filter { it !in gone }
                version++
                if (sent % SAVE_EVERY == 0) save(c)
                delay(300)
            }
        } finally {
            if (sent > 0) save(c)
            state = end
        }
    }

    /** Counts one request against today's budget; false = used up. */
    private fun takeRequest(c: Context, nowMs: Long): Boolean {
        val p = c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val today = nowMs / 86_400_000L   // UTC days: the quota of MDBList resets at 00:00 UTC
        val left = PlatformRatingLogic.left(p.getLong(DAY, 0L), p.getInt(USED, 0), today)
        if (left <= 0) return false
        p.edit().putLong(DAY, today).putInt(USED, PlatformRatingLogic.DAILY_REQUESTS - left + 1).apply()
        return true
    }

    /** One POST (blocking): HTTP status and body (body only on success). null = no connection. The address holds the key: never log it. */
    private fun post(url: String, json: String): Pair<Int, String>? = try {
        val req = Request.Builder().url(url).header("User-Agent", "IPVIO Stream/" + BuildConfig.VERSION_NAME)
            .post(json.toRequestBody("application/json".toMediaType())).build()
        Net.base.newCall(req).execute().use { r -> r.code to (if (r.isSuccessful) r.body?.string().orEmpty() else "") }
    } catch (e: Exception) {
        null
    }
}
