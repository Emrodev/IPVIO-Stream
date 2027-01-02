package com.ipvio.stream

import com.ipvio.stream.AskAiLogic.Error
import com.ipvio.stream.AskAiLogic.REMOVED
import com.ipvio.stream.AskAiLogic.Section
import com.ipvio.stream.AskAiLogic.Service
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-760c. No test calls a real service: request forms and answers follow the pages of the services (see the task file). */
class AskAiLogicTest {
    private val key = "test-key-123"
    private val sections = listOf(Section("Recording", "Settings > Recording > Folder"), Section("Guide", "Press OK on a show."))

    private fun call(
        s: Service, question: String = "How do I record?", model: String? = null, key: String = this.key,
        sections: List<Section> = this.sections, lang: String = "en",
    ) = AskAiLogic.call(s, key, model, question, sections, lang)

    private fun ready(p: AskAiLogic.Prepared) = (p as AskAiLogic.Ready).call
    private fun refused(p: AskAiLogic.Prepared) = (p as AskAiLogic.Refused).error
    private fun error(s: Service, code: Int, body: String = "") = (AskAiLogic.result(s, code, body) as AskAiLogic.Failed).error
    private fun answer(s: Service, body: String) = AskAiLogic.result(s, 200, body) as AskAiLogic.Answer
    private fun keys(o: JSONObject) = o.keys().asSequence().toSet()

    // ---- Request ----

    @Test fun claude_usesItsOwnFormat() {
        val c = ready(call(Service.CLAUDE))
        assertEquals("https://api.anthropic.com/v1/messages", c.url)
        assertEquals(mapOf("x-api-key" to key, "anthropic-version" to "2026-10-21"), c.headers)
        val b = JSONObject(c.body)
        assertEquals(setOf("model", "max_tokens", "system", "messages", "output_config"), keys(b))
        assertEquals("claude-haiku-5-5", b.getString("model"))
        assertEquals(AskAiLogic.MAX_OUTPUT_TOKENS, b.getInt("max_tokens"))
        assertEquals("low", b.getJSONObject("output_config").getString("effort"))
        assertEquals(1, b.getJSONArray("messages").length())
        assertEquals("user", b.getJSONArray("messages").getJSONObject(0).getString("role"))
    }

    @Test fun geminiAndGroq_useTheChatFormat() {
        val gemini = ready(call(Service.GEMINI))
        assertEquals("https://generativelanguage.googleapis.com/v1beta/openai/chat/completions", gemini.url)
        assertEquals(mapOf("Authorization" to "Bearer $key"), gemini.headers)
        val g = JSONObject(gemini.body)
        assertEquals(setOf("model", "messages"), keys(g))
        assertEquals("gemini-3.5-flash-lite", g.getString("model"))

        val groq = ready(call(Service.GROQ))
        assertEquals("https://api.groq.com/openai/v1/chat/completions", groq.url)
        assertEquals(mapOf("Authorization" to "Bearer $key"), groq.headers)
        val q = JSONObject(groq.body)
        assertEquals(setOf("model", "messages", "max_completion_tokens", "reasoning_effort", "include_reasoning"), keys(q))
        assertEquals("openai/gpt-oss-20b", q.getString("model"))

        for (b in listOf(g, q)) assertEquals(listOf("system", "user"), (0..1).map { b.getJSONArray("messages").getJSONObject(it).getString("role") })
    }

    @Test fun typedModel_isUsed_withoutTheExtrasOfTheDefault() {
        val c = JSONObject(ready(call(Service.CLAUDE, model = " claude-haiku-4-5 ")).body)
        assertEquals("claude-haiku-4-5", c.getString("model"))
        assertFalse(c.has("output_config"))
        val q = JSONObject(ready(call(Service.GROQ, model = "qwen/qwen3.8-27b")).body)
        assertEquals("qwen/qwen3.8-27b", q.getString("model"))
        assertFalse(q.has("reasoning_effort") || q.has("include_reasoning"))
    }

    @Test fun unusableModel_givesTheDefault() {
        for (m in listOf(null, "", "  ", "a model", "x\"y", "/x", "a".repeat(101))) assertEquals(Service.GEMINI.defaultModel, AskAiLogic.model(Service.GEMINI, m))
    }

    @Test fun body_holdsOnlyInstructionsSectionsAndQuestion() {
        for (s in Service.entries) {
            val c = ready(call(s, lang = "tr"))
            val b = JSONObject(c.body)
            val turns = b.getJSONArray("messages")
            val user = turns.getJSONObject(turns.length() - 1)
            assertEquals(setOf("role", "content"), keys(user))
            assertEquals(
                "Guide section 1: Recording\nSettings > Recording > Folder\n\nGuide section 2: Guide\nPress OK on a show.\n\nQuestion: How do I record?",
                user.getString("content"))
            val system = if (s == Service.CLAUDE) b.getString("system") else turns.getJSONObject(0).getString("content")
            assertEquals(AskAiLogic.instructions("tr"), system)
            assertTrue(system.contains("Answer in Turkish"))
            assertFalse("the key is in the header only", c.body.contains(key))
            assertFalse("no key in the address", c.url.contains(key))
        }
    }

    @Test fun language_onlyAppLanguagesGetIntoTheRequest() {
        for (l in I18nCore.CODES) assertEquals(l, l == "en", AskAiLogic.instructions(l).contains("Answer in English"))
        assertEquals(AskAiLogic.instructions("en"), AskAiLogic.instructions("http://private.example"))
        // it has a name, but is no person
        assertTrue(AskAiLogic.instructions("en").let { it.contains("You are $VIO,") && it.contains("You are an AI. Never claim or suggest that you are a person.") })
    }

    @Test fun textForm_ofARequest_showsNoKeyAndNoQuestion() {
        val p = call(Service.CLAUDE)
        for (t in listOf(p.toString(), ready(p).toString())) assertFalse(t, t.contains(key) || t.contains("record"))
    }

    @Test fun key_losesSpacesAndLineBreaks() {
        assertEquals("sk-abc", AskAiLogic.cleanKey(" sk-\r\nabc\u00a0\u200b "))
        assertEquals("Bearer ab", ready(call(Service.GROQ, key = "a\r\nb")).headers["Authorization"])
    }

    // ---- Nothing to send ----

    @Test fun withoutSections_nothingIsSent() {
        for (s in Service.entries) {
            assertEquals(Error.NO_SECTIONS, refused(call(s, sections = emptyList())))
            assertEquals(Error.NO_SECTIONS, refused(call(s, sections = listOf(Section("Only a title", "  ")))))
        }
    }

    @Test fun withoutKeyOrQuestion_nothingIsSent() {
        assertEquals(Error.NO_KEY, refused(call(Service.GROQ, key = " \n")))
        for (q in listOf("", "  ", "?!", "http://a.example/get.php?username=u&password=p"))
            assertEquals(q, Error.NO_QUESTION, refused(call(Service.GROQ, question = q)))
    }

    // ---- Addresses and login data ----

    @Test fun addressesAndLogins_areRemoved() {
        val secrets = listOf(
            "http://tv.example:8080/get.php?username=joe&password=s3cret&type=m3u",
            "HTTPS://joe:s3cret@tv.example/list.m3u",
            "http://tv.example/live/joe/s3cret/123.ts",
            "rtsp://tv.example/s3cret",
            "tv.example:8080",
            "tv.example/get.php?username=joe&password=s3cret",
            "joe:s3cret@tv.example",
            "joe@tv.example",
            "192.168.1.20:8080/c/s3cret", "10.0.0.5",
            "00:1A:79:AB:cd:12", "00-1A-79-AB-CD-12",
            "sk-ant-api03-abcdefghijklmnop", "gsk_abcdefghijklmnop1234", "AIzaSyAabcdefghijklmnop",
        )
        for (s in secrets) {
            val q = AskAiLogic.cleanQuestion("Why does $s stutter")
            assertEquals(s, "Why does $REMOVED stutter", q)
        }
    }

    @Test fun namedLogins_areRemoved_alsoInPieces() {
        assertEquals("username=$REMOVED password: $REMOVED fails", AskAiLogic.cleanQuestion("username=joe password: s3cret fails"))
        assertEquals("username=$REMOVED&password=$REMOVED", AskAiLogic.cleanQuestion("username=joe&password=s3cret"))
    }

    @Test fun ordinaryQuestions_stayAsTheyAre() {
        for (q in listOf("How do I record a show?", "Kanalım donuyor, ne yapmalıyım?", "Since 1.7 no sound, e.g. on ESPN.", "What is m3u/Xtream?",
            "Error P-12: at 20:15 the picture stops", "What does 16:9 do?", "לא עובד לי הצליל")) assertEquals(q, AskAiLogic.cleanQuestion(q))
    }

    @Test fun hiddenCharacters_doNotProtectAnAddress() {
        assertEquals("see $REMOVED", AskAiLogic.cleanQuestion("see ht\u200btp://joe:s3cret@tv.example"))
        assertEquals("a b", AskAiLogic.cleanQuestion(" a\n\n\tb\u0000 "))
    }

    @Test fun theSectionsKeepTheirExamples() {
        val text = "Enter http://server:8080 as address"
        assertEquals(text, AskAiLogic.usedSections(listOf(Section("t", text))).single().text)
    }

    // ---- Limits ----

    @Test fun question_isCut() {
        assertEquals(AskAiLogic.MAX_QUESTION, AskAiLogic.cleanQuestion("word ".repeat(300)).length)
        // The cut of a very long text falls into an address: no piece of it stays
        val q = AskAiLogic.cleanQuestion("http://" + "x".repeat(3970) + " help joe:s3cret@tv.example more")
        assertFalse(q, q.contains("joe") || q.contains("s3cret"))
        assertEquals("", AskAiLogic.cleanQuestion("x".repeat(5000)))
    }

    @Test fun cut_doesNotSplitACharacterPair() {
        val q = AskAiLogic.cleanQuestion("a" + "\uD83D\uDE00".repeat(400))
        assertFalse(q.last().isHighSurrogate())
        assertEquals(AskAiLogic.MAX_QUESTION - 1, q.length)
    }

    @Test fun sections_stayWithinTheLimits() {
        val long = List(9) { Section("T$it", "$it".repeat(6_000)) }
        val used = AskAiLogic.usedSections(long)
        assertEquals(listOf("T0", "T1", "T2"), used.map { it.title })
        assertEquals(AskAiLogic.MAX_SECTION_CHARS, used[0].text.length)
        assertEquals(AskAiLogic.MAX_SECTIONS_TOTAL, used.sumOf { it.title.length + it.text.length })
        assertEquals(AskAiLogic.MAX_SECTIONS, AskAiLogic.usedSections(List(9) { Section("T$it", "x") }).size)
    }

    // ---- Answers ----

    @Test fun claudeAnswer_isReadByTypeOfBlock() {
        val a = answer(Service.CLAUDE, """{"type":"message","content":[{"type":"thinking","thinking":"","signature":"s"},{"type":"text","text":" Open "},{"type":"text","text":"Settings. "}],"stop_reason":"end_turn"}""")
        assertEquals(AskAiLogic.Answer("Open Settings.", false), a)
        assertTrue(answer(Service.CLAUDE, """{"content":[{"type":"text","text":"Open"}],"stop_reason":"max_tokens"}""").cut)
    }

    @Test fun chatAnswer_isRead() {
        for (s in listOf(Service.GEMINI, Service.GROQ)) {
            assertEquals(AskAiLogic.Answer("Open Settings.", false),
                answer(s, """{"choices":[{"index":0,"message":{"role":"assistant","content":"Open Settings.\n"},"finish_reason":"stop"}]}"""))
            assertTrue(answer(s, """{"choices":[{"message":{"content":"Open"},"finish_reason":"length"}]}""").cut)
        }
        assertEquals("Open", answer(Service.GROQ, """{"choices":[{"message":{"content":"<think>a\nb</think>\nOpen"}}]}""").text)
    }

    @Test fun declinedAnswer_isItsOwnKind() {
        assertEquals(Error.REFUSED, error(Service.CLAUDE, 200, """{"content":[],"stop_reason":"refusal"}"""))
        assertEquals(Error.REFUSED, error(Service.GEMINI, 200, """{"choices":[{"message":{},"finish_reason":"content_filter"}]}"""))
    }

    @Test fun emptyOrBrokenAnswer_isBadAnswer() {
        val bodies = listOf("", "   ", "null", "[]", "{", "<html>Sign in</html>", "{}", """{"content":[]}""", """{"content":[{"type":"text","text":"  "}]}""",
            """{"content":[{"type":"text","text":null}]}""", """{"content":"text"}""", """{"choices":[]}""", """{"choices":[{}]}""",
            """{"choices":[{"message":{"content":null}}]}""", """{"choices":[{"message":{"content":"<think>never done"}}]}""")
        for (s in Service.entries) for (b in bodies) assertEquals("$s $b", Error.BAD_ANSWER, error(s, 200, b))
    }

    @Test fun longAnswer_isCut() {
        val a = answer(Service.GROQ, """{"choices":[{"message":{"content":"${"x".repeat(5_000)}"},"finish_reason":"stop"}]}""")
        assertEquals(AskAiLogic.MAX_ANSWER, a.text.length)
        assertTrue(a.cut)
    }

    // ---- Errors ----

    @Test fun status_givesTheKindOfError() {
        for (s in Service.entries) for (b in listOf("", "<html>", """{"error":{"message":"x"}}""", """{"error":"x"}""")) {
            assertEquals(Error.KEY_REJECTED, error(s, 401, b))
            assertEquals(Error.KEY_REJECTED, error(s, 403, b))
            assertEquals(Error.ACCOUNT, error(s, 402, b))
            assertEquals(Error.MODEL_UNKNOWN, error(s, 404, b))
            assertEquals(Error.LIMIT, error(s, 429, b))
            for (c in listOf(302, 400, 413, 422, 498, 500, 502, 503, 504, 529)) assertEquals("$c", Error.SERVICE, error(s, c, b))
        }
    }

    @Test fun codeInTheBody_makesTheKindMoreExact() {
        assertEquals(Error.ACCOUNT, error(Service.CLAUDE, 429,
            """{"type":"error","error":{"type":"rate_limit_error","message":"m","details":{"error_code":"enforced_spend_limit_reached"}}}"""))
        assertEquals(Error.KEY_REJECTED, error(Service.GEMINI, 400,
            """[{"error":{"code":400,"message":"m","status":"INVALID_ARGUMENT","details":[{"reason":"API_KEY_INVALID"}]}}]"""))
        assertEquals(Error.ACCOUNT, error(Service.GEMINI, 400, """{"error":{"code":400,"status":"FAILED_PRECONDITION"}}"""))
        assertEquals(Error.MODEL_UNKNOWN, error(Service.GROQ, 400, """{"error":{"message":"m","type":"invalid_request_error","code":"model_decommissioned"}}"""))
    }

    @Test fun logLine_holdsServiceKindAndStatusOnly() {
        assertEquals("Ask AI: Groq, LIMIT, HTTP 429", AskAiLogic.logLine(Service.GROQ, Error.LIMIT, 429))
        assertEquals("Ask AI: Claude, NO_NETWORK", AskAiLogic.logLine(Service.CLAUDE, Error.NO_NETWORK, 0))
    }

    @Test fun services_haveFixedHttpsAddressesAndStoredNames() {
        assertEquals(listOf("gemini", "claude", "groq"), Service.entries.map { it.id })
        for (s in Service.entries) {
            assertTrue(s.url.startsWith("https://"))
            assertEquals(s, Service.of(s.id))
            assertEquals(s.defaultModel, AskAiLogic.model(s, s.defaultModel))
        }
        assertEquals(null, Service.of("other"))
        assertEquals(null, Service.of(null))
    }
}
