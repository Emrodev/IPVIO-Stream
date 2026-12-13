package com.ipvio.stream

import android.content.Context
import android.net.Uri
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.HttpDataSource
import androidx.media3.datasource.okhttp.OkHttpDataSource

/** Use Media3's existing HTTP transport when protection is off and the scoped client when it is on. */
private fun streamHttpFactory(connectSec: Long, readSec: Long): HttpDataSource.Factory =
    if (VpnTraffic.enabled) {
        val client = Net.withTimeouts(connectSec, readSec).newBuilder().apply {
            // Media3's surrounding DataSource already handles provider failover.
            interceptors().remove(HostFailover.Interceptor)
        }.build()
        OkHttpDataSource.Factory(client)
    } else {
        DefaultHttpDataSource.Factory()
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs((connectSec * 1000).toInt())
            .setReadTimeoutMs((readSec * 1000).toInt())
    }

internal fun streamDataSourceFactory(context: Context, connectSec: Long, readSec: Long, dynamicUa: Boolean = false): DataSource.Factory {
    val base = DefaultDataSource.Factory(context, streamHttpFactory(connectSec, readSec))
    val withUa = if (dynamicUa) PlayerUaHttp.wrap(base) { PlayerUaHttp.sources(context) } else PlayerUaHttp.wrap(context, base)
    if (!VpnTraffic.enabled) return withUa
    val packageName = context.packageName
    return DataSource.Factory {
        val source = withUa.createDataSource()
        object : DataSource by source {
            override fun open(dataSpec: DataSpec): Long {
                if (!protectedStreamUri(dataSpec.uri, packageName)) throw VpnTrafficBlockedException()
                return source.open(dataSpec)
            }
        }
    }
}

internal fun protectedStreamUri(uri: Uri, packageName: String): Boolean = when (uri.scheme?.lowercase()) {
    null, "http", "https", "file", "asset", "data", "rawresource", "android.resource" -> true
    "content" -> uri.authority == "$packageName.fileprovider"
    else -> false
}
