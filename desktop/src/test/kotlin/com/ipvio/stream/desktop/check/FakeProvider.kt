package com.ipvio.stream.desktop.check

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import java.awt.Color
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import java.net.InetAddress
import java.net.InetSocketAddress
import java.util.concurrent.Executors
import javax.imageio.ImageIO

/**
 * A made-up provider on this computer that speaks M3U, Xtream and Stalker, so the check needs no real playlist. All names,
 * the login and the MAC are invented. While [online] is false every answer is "503".
 */
class FakeProvider : AutoCloseable {
    @Volatile var online = true
    private val http = HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0).apply {
        executor = Executors.newFixedThreadPool(8) { r -> Thread(r, "fake-provider").apply { isDaemon = true } }
        createContext("/") { x -> try { answer(x) } finally { x.close() } }
        start()
    }
    val base = "http://127.0.0.1:${http.address.port}"
    val m3u get() = "$base/list.m3u"
    val xtreamLogin = Triple(base, "check", "check")
    val mac = "00:1A:79:00:00:01"

    private fun answer(x: HttpExchange) {
        val q = x.requestURI.rawQuery.orEmpty().split('&').associate { it.substringBefore('=') to it.substringAfter('=', "") }
        if (!online) { x.sendResponseHeaders(503, -1); return }
        when (x.requestURI.path) {
            "/list.m3u" -> send(x, "audio/x-mpegurl", list())
            "/player_api.php" -> send(x, "application/json", xtream(q["action"]))
            "/portal.php" -> send(x, "application/json", "{\"js\":" + stalker(q) + "}")
            "/pic.png" -> send(x, "image/png", picture(q["n"].orEmpty()))
            else -> x.sendResponseHeaders(404, -1)
        }
    }

    private fun send(x: HttpExchange, type: String, body: String) = send(x, type, body.toByteArray())
    private fun send(x: HttpExchange, type: String, body: ByteArray) {
        x.responseHeaders.add("Content-Type", type); x.sendResponseHeaders(200, body.size.toLong()); x.responseBody.use { it.write(body) }
    }

    private fun pic(n: String) = "$base/pic.png?n=$n"
    private fun picture(n: String): ByteArray {
        val im = BufferedImage(200, 300, BufferedImage.TYPE_INT_RGB)
        im.createGraphics().apply { color = Color.getHSBColor((n.hashCode() and 0xff) / 255f, 0.6f, 0.7f); fillRect(0, 0, 200, 300); dispose() }
        return ByteArrayOutputStream().also { ImageIO.write(im, "png", it) }.toByteArray()
    }

    private fun list() = buildString {
        append("#EXTM3U\n")
        for (i in 1..LIVE) append("#EXTINF:-1 tvg-logo=\"${pic("l$i")}\" group-title=\"News\",Check Channel $i\n$base/live/check/check/$i.ts\n")
        for (i in 1..MOVIES) append("#EXTINF:-1 tvg-logo=\"${pic("m$i")}\" group-title=\"Drama\",Check Movie $i (20${10 + i})\n$base/movie/check/check/$i.mp4\n")
        for (s in 1..SERIES) for (e in 1..3) append("#EXTINF:-1 tvg-logo=\"${pic("s$s")}\" group-title=\"Serials\",Check Series $s S01E0$e\n$base/series/check/check/$s$e.mp4\n")
    }

    private fun arr(n: Int, f: (Int) -> String) = (1..n).joinToString(",", "[", "]") { f(it) }

    private fun xtream(action: String?): String = when (action) {
        null -> """{"user_info":{"auth":1,"status":"Active","username":"check","password":"check","exp_date":null,"max_connections":"2","active_cons":"0"},"server_info":{"url":"127.0.0.1","timezone":"UTC"}}"""
        "get_live_categories" -> """[{"category_id":"1","category_name":"News","parent_id":0}]"""
        "get_vod_categories" -> """[{"category_id":"2","category_name":"Drama","parent_id":0}]"""
        "get_series_categories" -> """[{"category_id":"3","category_name":"Serials","parent_id":0}]"""
        "get_live_streams" -> arr(LIVE) { """{"num":$it,"name":"Check Channel $it","stream_type":"live","stream_id":$it,"stream_icon":"${pic("l$it")}","category_id":"1"}""" }
        "get_vod_streams" -> arr(MOVIES) { """{"num":$it,"name":"Check Movie $it (20${10 + it})","stream_type":"movie","stream_id":$it,"stream_icon":"${pic("m$it")}","category_id":"2","container_extension":"mp4","added":"17000000$it"}""" }
        "get_series" -> arr(SERIES) { """{"num":$it,"name":"Check Series $it","series_id":$it,"cover":"${pic("s$it")}","category_id":"3","last_modified":"1700000000"}""" }
        "get_series_info" -> """{"info":{"name":"Check"},"episodes":{"1":${arr(3) { """{"id":"9$it","episode_num":$it,"title":"Episode $it","container_extension":"mp4","season":1}""" }}}}"""
        else -> "[]"
    }

    private fun stalker(q: Map<String, String>): String {
        fun page(total: Int, f: (Int) -> String) = if ((q["p"] ?: "1") == "1") """{"total_items":$total,"max_page_items":14,"data":${arr(total, f)}}""" else """{"total_items":$total,"max_page_items":14,"data":[]}"""
        return when (q["type"] + "." + q["action"]) {
            "stb.handshake" -> """{"token":"CHECK"}"""
            "stb.get_profile" -> """{"id":1,"name":"check"}"""
            "itv.get_genres" -> """[{"id":"*","title":"All"},{"id":"1","title":"News"}]"""
            "itv.get_all_channels" -> """{"data":${arr(LIVE) { """{"id":"$it","name":"Check Channel $it","number":"$it","cmd":"ffmpeg http://localhost/ch/$it","tv_genre_id":"1"}""" }}}"""
            "vod.get_categories" -> """[{"id":"*","title":"All"},{"id":"2","title":"Drama"}]"""
            "series.get_categories" -> """[{"id":"*","title":"All"},{"id":"3","title":"Serials"}]"""
            "vod.get_ordered_list" -> page(MOVIES) { """{"id":"$it","name":"Check Movie $it","year":"20${10 + it}","cmd":"/media/$it.mpg","category_id":"2"}""" }
            "series.get_ordered_list" -> page(SERIES) { """{"id":"$it","name":"Check Series $it","cmd":"","category_id":"3","series":[1,2,3]}""" }
            else -> "[]"
        }
    }

    override fun close() = http.stop(0)

    companion object { const val LIVE = 12; const val MOVIES = 9; const val SERIES = 4 }
}
