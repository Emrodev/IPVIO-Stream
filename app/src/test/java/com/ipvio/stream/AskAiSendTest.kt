package com.ipvio.stream

import com.ipvio.stream.AskAiLogic.Error
import com.ipvio.stream.AskAiLogic.Section
import com.ipvio.stream.AskAiLogic.Service
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.io.IOException

/** T-760c: sending of [AskAi] with a stand-in for the service inside the client. Nothing leaves the computer. */
class AskAiSendTest {
    private val asked = mutableListOf<Request>()
    private val question = "How do I record?"

    @Before fun setUp() = NetGate.reset()
    @After fun tearDown() = NetGate.reset()

    private fun client(answer: (Request) -> Pair<Int, String>) = OkHttpClient.Builder().addInterceptor(Interceptor { chain ->
        asked.add(chain.request())
        val (code, body) = answer(chain.request())
        Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1).code(code).message("m")
            .body(body.toResponseBody("application/json".toMediaType())).build()
    }).build()

    private fun prepared(s: Service, sections: List<Section> = listOf(Section("t", "text"))) = AskAiLogic.call(s, "k1", null, question, sections, "en")

    @Test fun oneQuestion_isOneRequestWithTheHeadersOfTheService() = runBlocking {
        val c = client { 200 to """{"content":[{"type":"text","text":"Yes"}],"stop_reason":"end_turn"}""" }
        assertEquals(AskAiLogic.Answer("Yes", false), AskAi.send(c, Service.CLAUDE, prepared(Service.CLAUDE)))
        val r = asked.single()
        assertEquals("POST", r.method)
        assertEquals(Service.CLAUDE.url, r.url.toString())
        assertEquals(setOf("user-agent", "x-api-key", "anthropic-version"), r.headers.names().map { it.lowercase() }.toSet())
        assertEquals("IPVIO Stream/" + BuildConfig.VERSION_NAME, r.header("User-Agent"))
        assertEquals("application/json", r.body!!.contentType().toString())
        assertEquals((prepared(Service.CLAUDE) as AskAiLogic.Ready).call.body, Buffer().also { r.body!!.writeTo(it) }.readUtf8())
    }

    @Test fun withoutSections_noRequestIsSent() = runBlocking {
        for (s in Service.entries)
            assertEquals(AskAiLogic.Failed(Error.NO_SECTIONS), AskAi.send(client { 200 to "{}" }, s, prepared(s, emptyList())))
        assertTrue(asked.isEmpty())
    }

    @Test fun anErrorIsNotTriedAgain() = runBlocking {
        assertEquals(AskAiLogic.Failed(Error.LIMIT), AskAi.send(client { 429 to "" }, Service.GROQ, prepared(Service.GROQ)))
        assertEquals(1, asked.size)
    }

    @Test fun noConnection_isItsOwnKind() = runBlocking {
        assertEquals(AskAiLogic.Failed(Error.NO_NETWORK), AskAi.send(client { throw IOException("x") }, Service.GEMINI, prepared(Service.GEMINI)))
    }

    /** The real client of the app: refused by the kill switch before a name is looked up. */
    @Test fun closedKillSwitch_stopsTheRequest() = runBlocking {
        NetGate.configure(switchOn = true, stored = true)
        assertTrue(NetGate.blocked)
        for (s in Service.entries) assertEquals(AskAiLogic.Failed(Error.NO_NETWORK), AskAi.send(AskAi.client, s, prepared(s)))
    }

    @Test fun theClientIsGated_andFollowsNoRedirects() {
        assertTrue(NetGate.interceptor in AskAi.client.interceptors)
        assertTrue(NetGate.interceptor in AskAi.client.networkInterceptors)
        assertFalse(AskAi.client.followRedirects)
        assertFalse(AskAi.client.followSslRedirects)
    }

    /** Reads the source, like SettingsResetCoverageTest: the keystore itself works on a device only. */
    @Test fun keysAreStoredEncryptedOnly_andStayOutOfTheBackup() {
        val dir = listOf("src/main/java/com/ipvio/stream", "app/src/main/java/com/ipvio/stream").map(::File).first { it.isDirectory }
        val source = File(dir, "AskAi.kt").readText()
        assertTrue(source.contains("val enc = Secrets.encrypt(k)\n        if (enc == null || "))
        assertEquals("one place writes a key", 1, Regex("""putString\(KEY""").findAll(source).count())
        assertTrue(source.contains("putString(KEY + s.id, enc)"))
        assertFalse(File(dir, "Backup.kt").readText().contains("ipvio_askai"))
    }
}
