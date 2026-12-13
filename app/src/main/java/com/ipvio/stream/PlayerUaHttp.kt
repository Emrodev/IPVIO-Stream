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

    /** [http] with a User-Agent header per request; [sources] is asked per request. A header already set is kept. */
    fun wrap(http: DataSource.Factory, sources: () -> List<PlayerUaLogic.Source>): DataSource.Factory =
        ResolvingDataSource.Factory(http) { spec ->
            if (spec.httpRequestHeaders.keys.any { it.equals("User-Agent", true) }) spec
            else spec.withAdditionalHeaders(mapOf("User-Agent" to PlayerUaLogic.forStream(spec.uri.toString(), sources(), BuildConfig.VERSION_NAME)))
        }

    /** For a player or probe that lives for one stream: the playlists are read once, when it is built. */
    fun wrap(ctx: Context, http: DataSource.Factory): DataSource.Factory {
        val snapshot = sources(ctx)
        return wrap(http) { snapshot }
    }
}
