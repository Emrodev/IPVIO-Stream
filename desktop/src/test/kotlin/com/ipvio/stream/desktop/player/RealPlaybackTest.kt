package com.ipvio.stream.desktop.player

import com.ipvio.stream.PLAYER_STALLED
import com.ipvio.stream.PlayerUaLogic
import com.ipvio.stream.desktop.player.engine.MediampEngine
import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import com.sun.net.httpserver.HttpsConfigurator
import com.sun.net.httpserver.HttpsServer
import java.net.HttpURLConnection
import java.net.URL
import java.security.KeyStore
import java.security.cert.X509Certificate
import javax.net.ssl.KeyManagerFactory
import javax.net.ssl.SSLContext
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.BeforeClass
import org.junit.Test
import java.io.File
import java.net.InetSocketAddress
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

/**
 * [DesktopPlayback] on a real mpv against a server on this machine, with streams that ffmpeg generates. The tests run in
 * real time. They are skipped where mpv (MediaMP's native library) or ffmpeg is missing. No picture and no sound output.
 */
class RealPlaybackTest {
    companion object {
        private const val CERTIFICATE_TEXT =
            "Das Zertifikat des Anbieters passt nicht zur Server-Adresse. Beim Anbieter nach einer aktuellen Adresse fragen."

        /** Long enough that a cut leaves more than [VodRules.CUT_MARGIN_MS]. */
        private const val MOVIE_S = 180
        private const val LIVE_S = 300
        private var movie = ByteArray(0)
        private var live = ByteArray(0)

        @JvmStatic
        @BeforeClass
        fun makeStreams() {
            val made = RealMpv.engine
            assumeTrue("mpv cannot be loaded here: ${made.exceptionOrNull()?.javaClass?.simpleName}", made.isSuccess)
            val folder = File(System.getProperty("java.io.tmpdir"), "ipvio-real-playback").apply { mkdirs() }
            movie = make(File(folder, "movie-$MOVIE_S.mp4"), MOVIE_S, "-movflags", "+faststart")
            live = make(File(folder, "live-$LIVE_S.ts"), LIVE_S, "-f", "mpegts")
        }

        private fun make(file: File, seconds: Int, vararg format: String): ByteArray {
            if (!file.exists()) {
                val part = File(file.parentFile, "part-" + file.name)
                val command = listOf(
                    "ffmpeg", "-hide_banner", "-loglevel", "error", "-y",
                    "-f", "lavfi", "-i", "testsrc=size=320x180:rate=25:duration=$seconds",
                    "-f", "lavfi", "-i", "sine=frequency=440:duration=$seconds",
                    "-c:v", "libx264", "-preset", "ultrafast", "-g", "25", "-b:v", "400k", "-pix_fmt", "yuv420p",
                    "-c:a", "aac", "-b:a", "64k", *format, part.path,
                )
                val done = runCatching { ProcessBuilder(command).inheritIO().start().waitFor(120, TimeUnit.SECONDS) }
                assumeTrue("ffmpeg is missing", done.getOrDefault(false) && part.length() > 0)
                part.renameTo(file)
            }
            return file.readBytes()
        }
    }

    /** A provider on this machine. The live stream runs on by the clock, as a channel does. */
    private class Server {
        /** The live stream breaks off and the server answers 503. */
        @Volatile var down = false

        /** Open live connections stay open but get no data. */
        @Volatile var silent = false

        /** The first live connection goes silent for good after this many seconds. */
        @Volatile var firstDiesAfterS = 0

        /** A movie request sends up to this part of the file, then nothing more while the connection stays open. */
        @Volatile var stallMovieAt = 1.0

        /** The first movie request ends after this part of the file. */
        @Volatile var cutMovieAt = 1.0

        /** After the cut the server answers 503 for this long. */
        @Volatile var refuseAfterCutMs = 0L
        private var cutTime = 0L

        val liveRequests = AtomicInteger()
        val movieRequests = AtomicInteger()

        private val born = System.currentTimeMillis()
        private val pool = Executors.newCachedThreadPool { Thread(it).apply { isDaemon = true } }
        private val http = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
            executor = pool
            createContext("/live/") { live(it) }
            createContext("/movie/") { movie(it) }
            createContext("/forbidden/") { status(it, 403) }
            createContext("/gone/") { status(it, 404) }
            createContext("/hls/") { hls(it) }
            start()
        }
        val address = "http://127.0.0.1:${http.address.port}"

        /** (host the request was for, path, cookie) of every HLS request. */
        val hlsRequests = CopyOnWriteArrayList<Triple<String, String, String?>>()

        /** A playlist on 127.0.0.1 whose second segment lies on another host name, which is this server too. */
        private fun hls(x: HttpExchange) {
            val path = x.requestURI.path
            hlsRequests.add(Triple(x.requestHeaders.getFirst("Host").orEmpty(), path, x.requestHeaders.getFirst("Cookie")))
            val body = if (path.endsWith(".m3u8")) ("#EXTM3U\n#EXT-X-VERSION:3\n#EXT-X-TARGETDURATION:10\n" +
                "#EXTINF:10,\n$address/hls/own.ts\n" +
                "#EXTINF:10,\nhttp://localhost:${http.address.port}/hls/other.ts\n#EXT-X-ENDLIST\n").toByteArray()
            else RealPlaybackTest.live.copyOf(188 * 2000)
            runCatching {
                x.sendResponseHeaders(200, body.size.toLong())
                x.responseBody.write(body)
            }
            x.close()
        }

        private fun status(x: HttpExchange, code: Int) {
            runCatching { x.sendResponseHeaders(code, -1) }
            x.close()
        }

        private fun live(x: HttpExchange) {
            if (down) return status(x, 503)
            val number = liveRequests.incrementAndGet()
            val rate = RealPlaybackTest.live.size / LIVE_S
            val opened = System.currentTimeMillis()
            runCatching {
                x.responseHeaders.add("Content-Type", "video/mp2t")
                x.sendResponseHeaders(200, 0)
                // Three seconds at once, then as fast as the channel runs
                var sent = ((opened - born) / 1000 * rate).toInt() / 188 * 188
                while (!down) {
                    val now = System.currentTimeMillis()
                    val dead = number == 1 && firstDiesAfterS > 0 && now - opened > firstDiesAfterS * 1000L
                    val due = ((((now - born) / 1000.0 + 3) * rate).toInt() / 188 * 188).coerceAtMost(RealPlaybackTest.live.size)
                    if (silent || dead) sent = sent.coerceAtLeast(due)
                    else if (due > sent) {
                        x.responseBody.write(RealPlaybackTest.live, sent, due - sent)
                        x.responseBody.flush()
                        sent = due
                    }
                    Thread.sleep(100)
                }
            }
            runCatching { x.close() }
        }

        private fun movie(x: HttpExchange) {
            val number = movieRequests.incrementAndGet()
            val data = RealPlaybackTest.movie
            if (number > 1 && System.currentTimeMillis() - cutTime < refuseAfterCutMs) return status(x, 503)
            val from = x.requestHeaders.getFirst("Range")?.removePrefix("bytes=")?.substringBefore('-')?.toIntOrNull() ?: 0
            runCatching {
                x.responseHeaders.add("Content-Type", "video/mp4")
                x.responseHeaders.add("Accept-Ranges", "bytes")
                if (from > 0) x.responseHeaders.add("Content-Range", "bytes $from-${data.size - 1}/${data.size}")
                x.sendResponseHeaders(if (from > 0) 206 else 200, (data.size - from).toLong())
                var end = if (number == 1) (data.size * cutMovieAt).toInt() else data.size
                if (stallMovieAt < 1.0) end = (data.size * stallMovieAt).toInt()
                if (end > from) x.responseBody.write(data, from, end - from)
                x.responseBody.flush()
                if (stallMovieAt < 1.0) {
                    while (!down && stallMovieAt < 1.0) Thread.sleep(100)
                    val rest = end.coerceAtLeast(from)
                    if (!down) x.responseBody.write(data, rest, data.size - rest)
                }
            }
            if (number == 1) cutTime = System.currentTimeMillis()
            // Closing with bytes left to send drops the connection, as a server that gives up does
            runCatching { x.close() }
        }

        fun stop() {
            down = true
            http.stop(0)
            pool.shutdownNow()
        }
    }

    private class Host(private val address: String) : PlaybackHost {
        val saved = CopyOnWriteArrayList<Long>()
        val finished = CopyOnWriteArrayList<String>()
        val dead = CopyOnWriteArrayList<Pair<String, Boolean>>()
        val lines = CopyOnWriteArrayList<String>()
        override fun settings() = PlaybackSettings(appVersion = "test", retryLevel = 2)
        override fun sources() = listOf(PlayerUaLogic.Source("$address/get.php", native = false))
        override fun copies(title: Title) = emptyList<StreamCopy>()
        override fun rememberedTracks(id: String): Pair<String?, String?>? = null
        override fun rememberTracks(id: String, audio: String?, subtitle: String?) {}
        override fun saveProgress(title: Title, positionMs: Long, durationMs: Long) {
            saved.add(positionMs)
        }
        override fun ended(title: Title) {
            finished.add(title.id)
        }
        override fun deadLink(url: String, permanent: Boolean) {
            dead.add(url to permanent)
        }
        override fun linkWorks(url: String) {}
        override fun log(line: String) {
            lines.add(line)
        }
    }

    private var engine: MediampEngine? = null
    private lateinit var server: Server
    private lateinit var host: Host
    private lateinit var playback: DesktopPlayback

    @Before
    fun start() {
        engine = RealMpv.engine.getOrThrow()
        server = Server()
        host = Host(server.address)
        playback = DesktopPlayback(engine!!, host)
    }

    @After
    fun stop() {
        val running = engine ?: return
        playback.close()
        // Says which rule acted; the lines hold no addresses
        host.lines.forEach { println("  $it") }
        running.command("stop")
        server.stop()
    }

    /** Ticks like the screen does until [condition] holds; the seconds it took. */
    private fun waitFor(what: String, seconds: Int, condition: () -> Boolean): Double {
        val started = System.currentTimeMillis()
        while (System.currentTimeMillis() - started < seconds * 1000L) {
            playback.tick()
            if (condition()) return (System.currentTimeMillis() - started) / 1000.0
            Thread.sleep(DesktopPlayback.TICK_MS / 2)
        }
        throw AssertionError("$what: not within $seconds s. Position ${playback.position}, notice ${playback.notice}, log ${host.lines.takeLast(12)}")
    }

    private fun keepRunning(seconds: Int) {
        val end = System.currentTimeMillis() + seconds * 1000L
        while (System.currentTimeMillis() < end) {
            playback.tick()
            Thread.sleep(DesktopPlayback.TICK_MS / 2)
        }
    }

    /** True once the picture has moved on by [ms] from where it was when this was made. */
    private fun movedOn(ms: Long): () -> Boolean {
        var first = -1L
        return {
            val position = engine!!.property("time-pos")?.toDoubleOrNull()?.let { (it * 1000).toLong() }
            if (position == null || position < first) first = -1L
            if (position != null && first < 0) first = position
            position != null && position - first >= ms && !playback.paused
        }
    }

    private fun movieTitle(startMs: Long = 0) = Title("m1", "${server.address}/movie/u/p/1.mp4", live = false, startMs = startMs)
    private fun channel() = Title("c1", "${server.address}/live/u/p/1.ts", live = true)

    /** T-489. The player's clock runs six times as fast: the 30 seconds before each reconnect are five here. */
    @Test
    fun aFilmThatStallsForGoodSaysSoAndGoesOnWhenDataComesAfterAll() {
        val born = System.currentTimeMillis()
        playback = DesktopPlayback(engine!!, host, clock = { born + (System.currentTimeMillis() - born) * 6 })
        // About nine of the 180 seconds
        server.stallMovieAt = 0.05
        playback.open(movieTitle())
        waitFor("the message of a stalled film", 60) { playback.notice?.text == PLAYER_STALLED }
        assertEquals(true, playback.notice?.final)
        val reached = playback.position
        server.stallMovieAt = 1.0
        waitFor("data after all", 30) { playback.notice == null && playback.position > reached + 2000 }
    }

    @Test
    fun aServerWithACertificateNobodySignedIsRefusedWithTheCertificateMessage() {
        val secure = SecureServer("ip:127.0.0.1")
        try {
            MpvSetup.caFile = caFile(TlsTrust.certificates())
            playback.open(Title("t1", "${secure.address}/movie/u/p/1.mp4", live = false))
            waitFor("certificate message", 20) { playback.notice?.final == true }
            assertEquals(CERTIFICATE_TEXT, playback.notice?.text)
            assertEquals(0, secure.requests.get())

            // A channel ends the same way, without trying again for ever
            playback.open(Title("t2", "${secure.address}/live/u/p/1.ts", live = true))
            waitFor("certificate message for a channel", 20) { playback.notice?.final == true }
            assertEquals(CERTIFICATE_TEXT, playback.notice?.text)
            assertEquals(0, secure.requests.get())
        } finally {
            secure.stop()
        }
    }

    @Test
    fun aTrustedCertificateOpensAndTheWrongNameDoesNot() {
        val right = SecureServer("ip:127.0.0.1")
        val wrong = SecureServer("dns:other.example")
        try {
            MpvSetup.caFile = caFile(TlsTrust.certificates() + right.certificate + wrong.certificate)
            playback.open(Title("t3", "${right.address}/movie/u/p/1.mp4", live = false))
            waitFor("trusted server", 20) { !playback.loading && playback.position > 1000 }
            playback.open(Title("t4", "${wrong.address}/movie/u/p/1.mp4", live = false))
            waitFor("wrong name", 20) { playback.notice?.final == true }
            assertEquals(0, wrong.requests.get())
        } finally {
            right.stop()
            wrong.stop()
        }
    }

    /** The check also holds for what a stream leads to: a redirect and the parts of an HLS playlist. */
    @Test
    fun redirectsAndPlaylistPartsAreCheckedToo() {
        val secure = SecureServer("ip:127.0.0.1")
        val plain = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        val asked = CopyOnWriteArrayList<String>()
        plain.createContext("/") { x ->
            asked.add(x.requestURI.path)
            if (x.requestURI.path.endsWith(".m3u8")) {
                val body = ("#EXTM3U\n#EXT-X-VERSION:3\n#EXT-X-TARGETDURATION:10\n#EXTINF:10,\n${secure.address}/live/part.ts\n#EXT-X-ENDLIST\n").toByteArray()
                x.sendResponseHeaders(200, body.size.toLong())
                x.responseBody.write(body)
            } else {
                x.responseHeaders.add("Location", "${secure.address}/movie/u/p/1.mp4")
                x.sendResponseHeaders(302, -1)
            }
            x.close()
        }
        plain.start()
        try {
            MpvSetup.caFile = caFile(TlsTrust.certificates())
            val base = "http://127.0.0.1:${plain.address.port}"
            for (path in listOf("/moved.mp4", "/list.m3u8")) {
                asked.clear()
                MpvSetup.open(engine!!, StreamRequest(base + path, "test", null, emptyMap()))
                val end = System.currentTimeMillis() + 6_000
                while (System.currentTimeMillis() < end) Thread.sleep(200)
                assertTrue("$path was not asked for", path in asked)
                assertEquals("$path led to an unchecked server", 0, secure.requests.get())
            }
        } finally {
            plain.stop(0)
            secure.stop()
        }
    }

    /** A public test stream with an ordinary certificate. Skipped where the address cannot be reached at all. */
    @Test
    fun aPublicHttpsAddressOpens() {
        val address = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
        val reachable = runCatching {
            (URL(address).openConnection() as HttpURLConnection).run { connectTimeout = 8000; readTimeout = 8000; responseCode == 200 }
        }.getOrDefault(false)
        assumeTrue("$address cannot be reached", reachable)
        MpvSetup.caFile = caFile(TlsTrust.certificates())
        playback.open(Title("t5", address, live = false))
        waitFor("public HTTPS", 40) { !playback.loading && playback.position > 0 }
    }

    private fun caFile(certificates: List<X509Certificate>): String {
        val file = File.createTempFile("ipvio-ca", ".pem").apply { deleteOnExit() }
        return TlsTrust.write(file, certificates)!!.path
    }

    /** An HTTPS server with a certificate made now for [name], signed by nobody. Serves the movie for every path. */
    private class SecureServer(name: String) {
        val requests = AtomicInteger()
        val certificate: X509Certificate
        private val http: HttpsServer
        val address: String

        init {
            val store = File.createTempFile("ipvio-test", ".p12").apply { delete(); deleteOnExit() }
            // A throwaway store for this run only
            val word = "testtest"
            val keytool = File(System.getProperty("java.home"), "bin/keytool").path
            val made = ProcessBuilder(
                keytool, "-genkeypair", "-keystore", store.path, "-storetype", "PKCS12", "-storepass", word, "-alias", "a",
                "-keyalg", "RSA", "-keysize", "2048", "-dname", "CN=ipvio test", "-ext", "SAN=$name", "-validity", "2",
            ).redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.DISCARD).start().waitFor(60, TimeUnit.SECONDS)
            check(made && store.isFile) { "keytool failed" }
            val keys = KeyStore.getInstance("PKCS12").apply { store.inputStream().use { load(it, word.toCharArray()) } }
            certificate = keys.getCertificate("a") as X509Certificate
            val managers = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm()).apply { init(keys, word.toCharArray()) }
            val context = SSLContext.getInstance("TLS").apply { init(managers.keyManagers, null, null) }
            http = HttpsServer.create(InetSocketAddress("127.0.0.1", 0), 0)
            http.httpsConfigurator = HttpsConfigurator(context)
            http.executor = Executors.newCachedThreadPool { Thread(it).apply { isDaemon = true } }
            http.createContext("/") { x ->
                requests.incrementAndGet()
                val data = RealPlaybackTest.movie
                val from = x.requestHeaders.getFirst("Range")?.removePrefix("bytes=")?.substringBefore('-')?.toIntOrNull() ?: 0
                runCatching {
                    x.responseHeaders.add("Accept-Ranges", "bytes")
                    if (from > 0) x.responseHeaders.add("Content-Range", "bytes $from-${data.size - 1}/${data.size}")
                    x.sendResponseHeaders(if (from > 0) 206 else 200, (data.size - from).toLong())
                    x.responseBody.write(data, from, data.size - from)
                }
                x.close()
            }
            http.start()
            address = "https://127.0.0.1:${http.address.port}"
        }

        fun stop() = http.stop(0)
    }

    @Test
    fun aCookieGoesToTheStreamsOwnHostOnly() {
        val request = StreamRequest("${server.address}/hls/index.m3u8", "test", null, mapOf("Cookie" to "mac=00:1A:79:00:00:01; stb_lang=en"))
        MpvSetup.open(engine!!, request)
        val end = System.currentTimeMillis() + 20_000
        while (server.hlsRequests.none { it.second.endsWith("other.ts") } && System.currentTimeMillis() < end) Thread.sleep(100)
        val own = server.hlsRequests.filter { it.first.startsWith("127.0.0.1") }
        val other = server.hlsRequests.filter { it.first.startsWith("localhost") }
        assertTrue("no request to the other host: ${server.hlsRequests.map { it.first to it.second }.distinct()}", other.isNotEmpty())
        assertTrue("own host without the cookie: $own", own.isNotEmpty() && own.all { it.third?.contains("mac=00:1A:79:00:00:01") == true && it.third?.contains("stb_lang=en") == true })
        assertTrue("another host got the cookie: $other", other.all { it.third == null })

        // The next file has no cookie: nothing of this one stays
        server.hlsRequests.clear()
        MpvSetup.open(engine!!, StreamRequest("${server.address}/hls/index.m3u8", "test", null, emptyMap()))
        val again = System.currentTimeMillis() + 20_000
        while (server.hlsRequests.none { it.second.endsWith("own.ts") } && System.currentTimeMillis() < again) Thread.sleep(100)
        assertTrue("the cookie stayed: ${server.hlsRequests}", server.hlsRequests.isNotEmpty() && server.hlsRequests.all { it.third == null })
    }

    @Test
    fun aMovieOpensAtTheStoredPositionAndSavesIt() {
        println("mpv: ${engine!!.property("mpv-version")}")
        assertTrue("${host.lines}", host.lines.none { it.startsWith("mpv refused") })
        playback.open(movieTitle(startMs = 20_000))
        waitFor("resume", 20) { playback.position >= 22_000 && !playback.loading }
        assertTrue("position ${playback.position}", playback.position in 22_000..35_000)
        assertTrue("duration ${playback.duration}", playback.duration in 179_000..181_000)
        playback.togglePlay()
        assertTrue("saved ${host.saved}", host.saved.last() >= 22_000)
    }

    @Test
    fun aMovieThatTheServerCutsGoesOn() {
        server.cutMovieAt = 0.2
        playback.open(movieTitle())
        waitFor("start", 20) { !playback.loading && playback.position > 0 }
        playback.setSpeed(4.0)
        val took = waitFor("past the cut", 40) { playback.position > 50_000 }
        println("cut movie: past 50 s after $took s, ${server.movieRequests.get()} requests")
        assertTrue("finished ${host.finished}", host.finished.isEmpty())
    }

    @Test
    fun aMovieThatStaysCutForAWhileResumesAtTheSamePlace() {
        server.cutMovieAt = 0.2
        server.refuseAfterCutMs = 15_000
        playback.open(movieTitle())
        waitFor("start", 20) { !playback.loading && playback.position > 0 }
        playback.setSpeed(4.0)
        val took = waitFor("past the cut", 60) { playback.position > 50_000 }
        println("cut movie, server away for 15 s: past 50 s after $took s, ${server.movieRequests.get()} requests")
        assertTrue("finished ${host.finished}", host.finished.isEmpty())
        assertEquals(null, playback.notice?.takeIf { it.final })
    }

    @Test
    fun aMissingMovieSaysSoAtOnce() {
        playback.open(Title("m2", "${server.address}/gone/u/p/2.mp4", live = false))
        waitFor("404", 20) { playback.notice?.final == true }
        assertEquals(404, playback.notice?.httpStatus)
        assertEquals("Dieser Titel ist beim Anbieter nicht mehr vorhanden.", playback.notice?.text)
        assertEquals(true, host.dead.single().second)
    }

    @Test
    fun aForbiddenMovieEndsWithTheStatus() {
        playback.open(Title("m3", "${server.address}/forbidden/u/p/3.mp4", live = false))
        waitFor("403", 40) { playback.notice?.final == true }
        assertEquals(403, playback.notice?.httpStatus)
    }

    @Test
    fun aMissingChannelGivesUp() {
        playback.open(Title("c2", "${server.address}/gone/u/p/2.ts", live = true))
        waitFor("live 404", 30) { playback.notice?.final == true }
        assertEquals(404, playback.notice?.httpStatus)
    }

    @Test
    fun aChannelThatIsGoneFor20SecondsComesBack() {
        playback.open(channel())
        waitFor("start", 20, movedOn(3_000))
        server.down = true
        keepRunning(20)
        server.down = false
        val took = waitFor("back after the outage", 60, movedOn(5_000))
        println("outage of 20 s: playing again $took s after the server was back (5 s of that watched)")
        waitFor("message gone", 10) { playback.notice == null && playback.liveStatus == LiveStatus.Fine }
    }

    @Test
    fun aChannelThatSendsNothingFor20SecondsGoesOn() {
        playback.open(channel())
        waitFor("start", 20, movedOn(3_000))
        server.silent = true
        keepRunning(20)
        server.silent = false
        val took = waitFor("back after the pause", 60, movedOn(5_000))
        println("silence of 20 s: playing again $took s after data was back (5 s of that watched)")
        waitFor("message gone", 10) { playback.notice == null }
    }

    @Test
    fun aChannelThatStandsStillIsOpenedAgain() {
        server.firstDiesAfterS = 4
        playback.open(channel())
        waitFor("start", 20, movedOn(2_000))
        val took = waitFor("second connection", 60) { server.liveRequests.get() >= 2 }
        waitFor("playing again", 30, movedOn(3_000))
        println("standing stream: reopened after $took s")
    }
}
