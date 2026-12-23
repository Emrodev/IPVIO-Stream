package com.ipvio.stream.desktop.platform

import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

/** Connection for pictures (Coil), separate from the playlist requests so many posters never slow a playlist down. */
object ImageHttp {
    val client: OkHttpClient by lazy { OkHttpClient.Builder().connectTimeout(15, TimeUnit.SECONDS).readTimeout(30, TimeUnit.SECONDS).build() }
}
