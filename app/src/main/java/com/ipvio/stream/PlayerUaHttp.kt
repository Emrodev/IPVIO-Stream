package com.ipvio.stream

import android.content.Context
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.ResolvingDataSource

/**
 * T-235 (#104, #108): Media3 HTTP requests (player, second picture, live preview, media info, downloads) carry the
 * User-Agent of the stream's playlist (PlayerUaLogic) instead of the Android default. The wrapped factory must not
 * have its own User-Agent set, because that would win over the request header.
 */
object PlayerUaHttp {

    /** The shown playlists with their identifier choice and their backup servers (HostFailover), read now. */
    fun sources(ctx: Context): List<PlayerUaLogic.Source> = PlayerUaLogic.withBackups(
        PlaylistStore.shownUrls(ctx).map { PlayerUaLogic.Source(it, PlaylistStore.nativeUa(ctx, it)) },
        HostFailover.groups()
    )

    /**
     * [http] with a User-Agent header per request; [sources] is asked per request. A header already set is kept.
     * #309: a stream on the host of a stored Stalker login also gets that login's MAC cookie (see [StalkerStreamLogic]).
     * T-377a: [holder] carries the headers the playlist asked for (`#EXTVLCOPT` and the like) for the stream the player plays now.
     * They go with EVERY request of that player (playlist, segments, keys, also on other hosts), as VLC does, and win over the
     * app's User-Agent and the Stalker cookie. A header Media3 set itself is kept.
     */
    fun wrap(http: DataSource.Factory, holder: StreamHeaderHolder? = null, sources: () -> List<PlayerUaLogic.Source>): DataSource.Factory =
        ResolvingDataSource.Factory(http) { spec ->
            val headers = HashMap<String, String>()
            // A playlist Cookie goes only to the stream's own host, never to other hosts the player asks (CDN, subtitles)
            val own = holder?.let { h -> StreamHeaderLogic.forRequest(h.headers, h.host, PlayerUaLogic.hostOf(spec.uri.toString())) }.orEmpty()
            for ((name, value) in own) {
                if (spec.httpRequestHeaders.keys.none { it.equals(name, true) }) headers[name] = value
            }
            val shown = sources()
            if (!own.containsKey("User-Agent") && spec.httpRequestHeaders.keys.none { it.equals("User-Agent", true) }) {
                // T-377b: a browser value that worked (or is tried) for this third-party host wins over the VLC default
                headers["User-Agent"] = BrowserUa.get(PlayerUaLogic.hostOf(spec.uri.toString()))
                    ?: PlayerUaLogic.forStream(spec.uri.toString(), shown, BuildConfig.VERSION_NAME)
            }
            if (!own.containsKey("Cookie") && spec.httpRequestHeaders.keys.none { it.equals("Cookie", true) }) {
                StalkerStreamLogic.cookieFor(spec.uri.toString(), shown.map { it.url })?.let { headers["Cookie"] = it }
            }
            if (headers.isEmpty()) spec else spec.withAdditionalHeaders(headers)
        }

    /** For a player or probe that lives for one stream: the playlists are read once, when it is built. */
    fun wrap(ctx: Context, http: DataSource.Factory, holder: StreamHeaderHolder? = null): DataSource.Factory {
        val snapshot = sources(ctx)
        return wrap(http, holder) { snapshot }
    }
}

/** T-377a: the playlist headers of the stream one player plays now; read per request by [PlayerUaHttp.wrap]. */
class StreamHeaderHolder {
    @Volatile var headers: Map<String, String> = emptyMap()
    /** Host of the stream the headers belong to (lower case, null = unknown); a Cookie is sent only there. */
    @Volatile var host: String? = null
}

/**
 * T-377a: which [StreamHeaderHolder] belongs to which player, so that [openStream] can set the headers of the stream it opens.
 * Weak keys: a released player takes its entry with it. A player without an entry (for example a probe) sends no playlist headers.
 */
object StreamHeaders {
    private val holders = java.util.Collections.synchronizedMap(java.util.WeakHashMap<Any, StreamHeaderHolder>())

    /** Registers [holder] for [player] (the same one that was given to [PlayerUaHttp.wrap]). */
    fun bind(player: Any, holder: StreamHeaderHolder) { holders[player] = holder }

    /** Sets the headers of the stream [player] opens next (empty = none); no-op for a player without a holder. */
    fun apply(player: Any, headers: Map<String, String>, host: String? = null) {
        val h = holders[player] ?: return
        h.host = host
        h.headers = headers
    }
}
