package com.ipvio.stream

import android.content.Context
import android.util.Base64
import android.util.Xml
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import java.io.BufferedInputStream
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.TimeZone
import java.util.zip.GZIPInputStream

private val FMT = object : ThreadLocal<HashMap<String, SimpleDateFormat>>() {
    override fun initialValue() = HashMap<String, SimpleDateFormat>()
}

private fun fmt(pattern: String): SimpleDateFormat {
    val loc = Lang.locale()
    val m = FMT.get()!!
    val f = m.getOrPut(pattern + "|" + loc.toLanguageTag()) { SimpleDateFormat(pattern, loc) }
    f.timeZone = epgZone()
    return f
}

/** Time zone for all clock times (setting "Time zone" under Language & Region; default: system time of the device). */
fun epgZone(): TimeZone = General.zone()

/** Clock time in the chosen format (24 h / 12 h) and in the chosen time zone. The formatters are reused per thread. */
fun hhmm(sec: Long): String = fmt(SettingsLogic.timePattern(General.timeFmt, General.sys24)).format(Date(sec * 1000))

/** Day "Mo 19.10." in the chosen time zone and language. */
fun dayLabel(sec: Long): String = fmt("EE dd.MM.").format(Date(sec * 1000))

/** Shared network access for program info: one client (connections are reused) and at most 6 requests at the same time. */
object EpgNet {
    val client = Net.withTimeouts(8, 12)
    val gate = Semaphore(6)

    suspend fun fetch(url: String): String? = gate.withPermit {
        withContext(Dispatchers.IO) {
            try {
                client.newCall(Request.Builder().url(url).build()).execute().use { r -> if (r.isSuccessful) r.body?.string() else null }
            } catch (e: Exception) {
                null
            }
        }
    }
}

object Xmltv {
    var status by mutableStateOf("Noch nicht geladen")
    var channelCount by mutableStateOf(0)
    private class Schedule(
        val programmes: Map<String, List<EpgEntry>> = emptyMap(),
        val redirects: Map<String, String> = emptyMap(),
        val matchedItems: Map<String, String> = emptyMap()
    ) {
        fun channel(id: String): List<EpgEntry>? {
            val key = id.lowercase()
            return programmes[key] ?: redirects[key]?.let(programmes::get)
        }

        fun item(item: Item): List<EpgEntry>? =
            if (item.tvgId != null) channel(item.tvgId) else matchedItems[item.id]?.let(programmes::get)
    }

    @Volatile private var schedule = Schedule()
    private val client = Net.withTimeouts(20, 180)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var job: Job? = null

    private fun prefs(c: Context) = c.getSharedPreferences("ipvio_epg", Context.MODE_PRIVATE)
    fun customUrl(c: Context): String = prefs(c).getString("custom", "") ?: ""
    fun setCustom(c: Context, u: String) { prefs(c).edit().putString("custom", u.trim()).apply() }

    fun has(id: String?): Boolean = id != null && schedule.channel(id) != null
    fun forChannel(id: String?): List<EpgEntry> = id?.let(schedule::channel).orEmpty()

    /** Program of a channel: by its tvg-id, or (T-067) by the guide channel its name was matched with. */
    fun forItem(i: Item): List<EpgEntry> = schedule.item(i).orEmpty()
    fun hasItem(i: Item): Boolean = schedule.item(i) != null

    /**
     * Loads the XMLTV program for the visible channels (hidden languages do not even arrive).
     * Schedule previews store a short description in memory. Longer descriptions use a bounded disk cache.
     */
    /** [delayMs]: at app start the guide waits a little so the home screen and the playlist get the CPU first. */
    fun start(c: Context, urls: List<String>, items: List<Item>, delayMs: Long = 0L) {
        val all = (urls + listOf(customUrl(c))).filter { it.startsWith("http") }.distinct()
        if (all.isEmpty()) { status = "Keine EPG-Adresse gefunden"; return }
        val liveItems = items.filter { it.kind == Kind.LIVE }
        val wanted = liveItems.mapNotNull { it.tvgId?.lowercase() }.toHashSet()
        // T-067: channels without tvg-id are matched by name, so a list without IDs can still get the program
        if (liveItems.isEmpty()) { status = "Playlist enthält keine Sender-IDs (tvg-id)"; return }
        val chans = liveItems.map { EpgMatchLogic.Channel(it.id, it.title, it.tvgId, it.lang) }
        job?.cancel()
        job = scope.launch {
            if (delayMs > 0) kotlinx.coroutines.delay(delayMs)
            status = "Wird geladen …"
            val map = HashMap<String, MutableList<EpgEntry>>()
            var err: String? = null
            truncated = false
            // Channels with archive (catchup): also keep past shows (at most 7 days, memory)
            val past = HashMap<String, Int>()
            for (it in items) {
                val id = it.tvgId ?: continue
                val d = Catchup.of(it)?.days ?: continue
                val k = id.lowercase()
                past[k] = maxOf(past[k] ?: 0, d.coerceAtMost(7))
            }
            val red = HashMap<String, String>()
            val bi = HashMap<String, String>()
            EpgDescriptions.create(c.cacheDir).use { descriptions ->
                for (u in all) {
                    currentCoroutineContext().ensureActive()
                    try {
                        parse(u, wanted, map, past, chans, red, bi, descriptions)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        err = if (e is PlaylistError) e.message else e.javaClass.simpleName
                    }
                }
                currentCoroutineContext().ensureActive()
                descriptions?.publish()
            }
            val programmes = map.mapValues { (_, entries) -> entries.sortedBy(EpgEntry::start) }
            currentCoroutineContext().ensureActive()
            schedule = Schedule(programmes, red, bi)
            // The next guide frame must use the published XMLTV data instead of a pre-refresh provider response.
            Epg.trim()
            EpgFull.trim()
            if (red.isNotEmpty() || bi.isNotEmpty()) Diag.note("Guide: ${red.size} channels matched by a similar ID or name, ${bi.size} channels without tvg-id matched by name")
            channelCount = programmes.size
            status = if (programmes.isEmpty()) "Keine Programmdaten erhalten (${err ?: "leer"})"
            else if (truncated) "Geladen: ${programmes.size} Sender mit Programm (gekürzt, Speicher knapp)"
            else "Geladen: ${programmes.size} Sender mit Programm"
        }
    }

    private const val MAX_PER_CHANNEL = 80

    /** Keeps the first [cap] shows per channel: on memory shortage the depth goes, not the channels. */
    private fun trim(out: MutableMap<String, MutableList<EpgEntry>>, cap: Int) {
        for (l in out.values) if (l.size > cap) l.subList(cap, l.size).clear()
    }
    private const val MAX_DESC = 400
    @Volatile private var truncated = false

    private fun shortDesc(d: String): String =
        if (d.length <= MAX_DESC) d else d.substring(0, d.lastIndexOf(' ', MAX_DESC).takeIf { it > MAX_DESC / 2 } ?: MAX_DESC) + " …"

    private suspend fun parse(
        url: String, wantedIds: Set<String>, out: HashMap<String, MutableList<EpgEntry>>, past: Map<String, Int> = emptyMap(),
        chans: List<EpgMatchLogic.Channel> = emptyList(), red: HashMap<String, String> = HashMap(), bi: HashMap<String, String> = HashMap(),
        descriptions: EpgDescriptions?
    ) {
        // T-067: the <channel> elements come before the programmes (XMLTV order); collected first, matched at the first programme
        val guide = HashMap<String, List<String>>()
        var wanted: Set<String> = wantedIds
        var matched = false
        // Shows kept per channel; halved when memory gets tight, so every channel keeps at least the next hours
        var cap = MAX_PER_CHANNEL
        client.newCall(Request.Builder().url(url).build()).execute().use { r ->
            if (!r.isSuccessful) throw PlaylistError("HTTP ${r.code}")
            var ins: InputStream = BufferedInputStream((r.body ?: throw PlaylistError("leer")).byteStream())
            ins.mark(2)
            val b1 = ins.read()
            val b2 = ins.read()
            ins.reset()
            if (b1 == 0x1f && b2 == 0x8b) ins = GZIPInputStream(ins)
            val p = Xml.newPullParser()
            p.setInput(ins, null)
            val now = System.currentTimeMillis() / 1000
            val pool = StringPool()
            var seen = 0
            var ev = p.eventType
            while (ev != XmlPullParser.END_DOCUMENT) {
                if (ev == XmlPullParser.START_TAG && p.name == "channel" && !matched) {
                    val id = p.getAttributeValue(null, "id")?.trim()
                    val names = ArrayList<String>(2)
                    var inner = p.next()
                    while (!(inner == XmlPullParser.END_TAG && p.name == "channel") && inner != XmlPullParser.END_DOCUMENT) {
                        // Plain text of the tag (never throws, unlike nextText() on a tag with child elements)
                        if (inner == XmlPullParser.START_TAG && p.name == "display-name" && names.size < 4) {
                            inner = p.next()
                            if (inner == XmlPullParser.TEXT) { p.text?.trim()?.takeIf { it.isNotEmpty() }?.let { names.add(it) } }
                            continue
                        }
                        inner = p.next()
                    }
                    if (!id.isNullOrEmpty()) guide[id] = names
                }
                if (ev == XmlPullParser.START_TAG && p.name == "programme" && !matched) {
                    matched = true
                    if (chans.isNotEmpty() && guide.isNotEmpty()) {
                        val m = EpgMatchLogic.match(chans, guide, red.keys + bi.keys)
                        red.putAll(m.redirect)
                        bi.putAll(m.byItem)
                        wanted = wantedIds + m.targets
                    }
                    guide.clear()
                }
                if (ev == XmlPullParser.START_TAG && p.name == "programme") {
                    val ch = p.getAttributeValue(null, "channel")?.lowercase()?.takeIf(wanted::contains)
                    val window = ch?.let {
                        val archiveDays = past[it] ?: 0
                        if ((out[it]?.size ?: 0) >= cap + archiveDays * 48) null
                        else xmltvProgrammeTimes(p.getAttributeValue(null, "start"), p.getAttributeValue(null, "stop"), now, archiveDays)
                    }
                    var title = ""
                    var desc = ""
                    val depth = p.depth
                    var inner = p.next()
                    while (!(inner == XmlPullParser.END_TAG && p.depth == depth) && inner != XmlPullParser.END_DOCUMENT) {
                        if (window != null && inner == XmlPullParser.START_TAG && p.depth == depth + 1) {
                            if (p.name == "title" && title.isEmpty()) title = p.nextText()
                            else if (p.name == "desc" && desc.isEmpty()) desc = p.nextText()
                        }
                        inner = p.next()
                    }
                    if (ch != null && window != null) {
                        val longDescription = if (desc.length > MAX_DESC) descriptions?.write(desc) else null
                        out.getOrPut(ch) { ArrayList() }.add(EpgEntry(pool.of(title), shortDesc(desc), window.first, window.second, longDescription))
                    }
                    // Memory is getting tight: first keep fewer shows per channel (the next hours stay), only then stop.
                    // Before, parsing stopped at once and the channels further down in the file had no program at all.
                    if (++seen % 5000 == 0) {
                        currentCoroutineContext().ensureActive()
                        if (Mem.heapTight(0.70)) {
                            if (cap > 12) { cap = maxOf(12, cap / 2); truncated = true; trim(out, cap) }
                            else { truncated = true; return }
                        }
                    }
                }
                ev = p.next()
            }
        }
    }
}

/** Small cache with an upper limit: the most recently used entries stay, the oldest drop out. */
class LruCache<K, V>(private val max: Int) {
    private val map = object : LinkedHashMap<K, V>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<K, V>?) = size > max
    }
    @Synchronized operator fun get(k: K): V? = map[k]
    @Synchronized operator fun set(k: K, v: V) { map[k] = v }
    @Synchronized fun clear() = map.clear()
}

object Epg {
    private val cache = LruCache<String, Pair<Long, List<EpgEntry>>>(400)
    fun trim() = cache.clear()
    private val LIVE_RE = Regex("""^(https?://[^/]+)/(?:live/)?([^/]+)/([^/]+)/(\d+)(?:\.\w+)?(?:\?.*)?$""")

    fun supported(item: Item): Boolean = LIVE_RE.matches(item.url) || Xmltv.hasItem(item)

    /** Address of the Xtream program query [action] for a channel or null if the channel has no Xtream address. */
    internal fun xtreamApi(item: Item, action: String): String? {
        val p = LIVE_RE.find(item.url)?.groupValues ?: return null
        return "${p[1]}/player_api.php?username=${p[2]}&password=${p[3]}&action=$action&stream_id=${p[4]}"
    }

    /** Xtream delivers title and description Base64-encoded, but some providers in plain text. */
    private fun decode(s: String): String {
        if (s.isBlank()) return ""
        return try {
            val d = String(Base64.decode(s, Base64.DEFAULT), Charsets.UTF_8)
            if (d.isBlank() || d.contains('\uFFFD')) s else d
        } catch (e: Exception) {
            s
        }
    }

    /** Reads "epg_listings" of an Xtream response; broken entries are skipped. Result sorted by start time. */
    internal fun parseListings(body: String, keep: (start: Long, end: Long) -> Boolean = { _, _ -> true }): List<EpgEntry> {
        val out = ArrayList<EpgEntry>()
        try {
            val a = JSONObject(body).optJSONArray("epg_listings")
            if (a != null) for (x in 0 until a.length()) {
                val o = a.getJSONObject(x)
                val s = o.optString("start_timestamp").toLongOrNull() ?: continue
                val e = o.optString("stop_timestamp").toLongOrNull() ?: continue
                if (!epgSane(s, e) || !keep(s, e)) continue
                out.add(EpgEntry(decode(o.optString("title")), decode(o.optString("description")), s, e))
            }
        } catch (e: Exception) {
        }
        out.sortBy { it.start }
        return out
    }

    /** Running and upcoming shows, with a fallback to another stream in the same channel bundle. */
    suspend fun now(item: Item, variants: List<Item>): List<EpgEntry> {
        if (variants.isEmpty()) return now(item)
        val now = System.currentTimeMillis() / 1000
        return withContext(Dispatchers.Default) {
            channelSchedule(item, variants, now, Xmltv::forItem) { now(it) }.filter { it.end > now }.take(8)
        }
    }

    /** Running and upcoming shows of a channel. Order: cache, loaded XMLTV (immediately), then Xtream query. */
    suspend fun now(item: Item): List<EpgEntry> {
        val nowMs = System.currentTimeMillis()
        val nowSec = nowMs / 1000
        cache[item.id]?.let { if (nowMs - it.first < 120_000) return it.second }
        // Everything below (XMLTV filter, JSON parsing, Base64) runs off the main thread, whoever calls this
        return withContext(Dispatchers.Default) { nowFresh(item, nowMs, nowSec) }
    }

    private suspend fun nowFresh(item: Item, nowMs: Long, nowSec: Long): List<EpgEntry> {
        val local = Xmltv.forItem(item).filter { it.end > nowSec }
        if (local.isNotEmpty() && current(local) != null) return local.take(8).also { cache[item.id] = nowMs to it }
        val url = xtreamApi(item, "get_short_epg")
        if (url != null) {
            val body = EpgNet.fetch("$url&limit=8")
            if (body != null) {
                val out = parseListings(body)
                if (out.isNotEmpty()) { cache[item.id] = nowMs to out; return out }
            }
        }
        return local.take(8)
    }

    /** Cached result of [now] if it is still fresh, without any lookup or network (cheap enough for composition). */
    fun peek(item: Item): List<EpgEntry>? {
        val c = cache[item.id] ?: return null
        return if (System.currentTimeMillis() - c.first < 120_000) c.second else null
    }

    fun current(list: List<EpgEntry>): EpgEntry? {
        val n = System.currentTimeMillis() / 1000
        return list.firstOrNull { n >= it.start && n < it.end }
    }
}

data class Seg(val label: String, val start: Long, val end: Long)

object IntroDb {
    private val client = Net.base

    suspend fun get(tmdbId: Int, season: Int, episode: Int, durMs: Long): List<Seg> {
        val tv = if (season > 0 && episode > 0) "&season=$season&episode=$episode" else ""
        val url = "https://api.theintrodb.org/v3/media?tmdb_id=$tmdbId$tv&duration_ms=$durMs"
        val body = withContext(Dispatchers.IO) {
            try {
                client.newCall(Request.Builder().url(url).build()).execute().use { r ->
                    if (r.isSuccessful) r.body?.string() else null
                }
            } catch (e: Exception) {
                null
            }
        } ?: return emptyList()
        val out = ArrayList<Seg>()
        try {
            val o = JSONObject(body)
            if (o.optInt("tmdb_id", tmdbId) != tmdbId ||
                (season > 0 && o.optInt("season", season) != season) ||
                (episode > 0 && o.optInt("episode", episode) != episode)) return emptyList()
            var lastStart = 0L
            // Only plausible sections (see SegLogic): missing end times for intro/recap or an "intro" in the middle of the episode
            // would otherwise lead to buttons that do not fit
            fun read(key: String, kind: Int, label: String) {
                val a = o.optJSONArray(key) ?: return
                for (x in 0 until a.length()) {
                    val s = a.optJSONObject(x) ?: continue
                    val st = if (!s.has("start_ms") || s.isNull("start_ms")) null else s.optLong("start_ms")
                    val en = if (!s.has("end_ms") || s.isNull("end_ms")) null else s.optLong("end_ms")
                    if (kind == SegLogic.CREDITS && st != null && st > lastStart) lastStart = st
                    SegLogic.clean(kind, st, en, durMs)?.let { (a0, b0) -> out.add(Seg(label, a0, b0)) }
                }
            }
            read("intro", SegLogic.INTRO, "Intro überspringen")
            read("recap", SegLogic.RECAP, "Rückblick überspringen")
            read("credits", SegLogic.CREDITS, "Abspann überspringen")
            if (!SegLogic.fitsTimeline(durMs, o.optLong("duration_ms").takeIf { it > 0 }, lastStart)) return emptyList()
        } catch (e: Exception) {
        }
        return out
    }
}
