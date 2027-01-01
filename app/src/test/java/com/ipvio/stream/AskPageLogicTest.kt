package com.ipvio.stream

import com.ipvio.stream.AskAiLogic.Service
import com.ipvio.stream.AskPageLogic.Step
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-760d: the AI answer on the page "Ask Vio", the choice of the service and the switch for Gemini. */
class AskPageLogicTest {
    private fun hit(title: String, text: String, page: String = "Recording") = GuideSection(title, text, "rewind-record", page, "en")

    // ---- Gemini on and off ----

    @Test fun geminiOn_offersAllThree() {
        val on = AskAiLogic.offered(gemini = true)
        assertEquals(listOf(Service.GEMINI, Service.CLAUDE, Service.GROQ), on)
        assertEquals(Service.GEMINI, AskAiLogic.active(Service.GEMINI, on))
        assertEquals(mapOf(Service.GEMINI to "k"), AskAiLogic.phoneKeys(mapOf("gemini" to "k"), on))
    }

    @Test fun geminiOff_isNeitherOfferedNorActiveNorTaken() {
        val off = AskAiLogic.offered(gemini = false)
        assertEquals(listOf(Service.CLAUDE, Service.GROQ), off)
        assertNull("no other service gets the question instead", AskAiLogic.active(Service.GEMINI, off))
        assertEquals(Service.GROQ, AskAiLogic.active(Service.GROQ, off))
        assertTrue(AskAiLogic.phoneKeys(mapOf("gemini" to "k"), off).isEmpty())
        assertTrue(AskAiLogic.toTest(off, Service.entries.toSet(), Service.entries.toSet(), emptySet(), all = true).none { it == Service.GEMINI })
    }

    /** Page, phone page and active service read the one constant; nothing else decides about Gemini. */
    @Test fun theConstantDecidesEverywhere() {
        assertEquals(AskAiLogic.offered(AskAiLogic.GEMINI_OFFERED), AskAiLogic.offered())
        assertEquals(AskAiLogic.GEMINI_OFFERED, Service.GEMINI.id in ApiKeyLogic.AI)
        assertEquals(AskAiLogic.GEMINI_OFFERED, PhoneImportLogic.keysPage(0, "1").contains("name=\"gemini\""))
        val hit = SETTING_HITS.single { it.label == AI_TITLE }
        assertEquals(AskAiLogic.GEMINI_OFFERED, hit.words.contains("gemini"))
        assertEquals(SettingsNav.API_KEYS, hit.page)
    }

    @Test fun noTextOfTheOtherServicesNamesGemini() {
        for (t in listOf(AI_TERMS, AI_TEST, AI_SERVICE_HELP, AI_HELP_CLAUDE, AI_HELP_GROQ, AI_WORDS, ASK_AI_SENT, ASK_AI_NOTE))
            assertFalse(t, t.contains("gemini", ignoreCase = true) || t.contains("google", ignoreCase = true))
    }

    // ---- Which service answers ----

    @Test fun theFirstKeyChoosesItsService_laterOnesDoNot() {
        assertTrue(AskAiLogic.keyChooses(null, emptySet()))
        assertTrue("chosen, but without a key", AskAiLogic.keyChooses(Service.GROQ, setOf(Service.CLAUDE)))
        assertFalse(AskAiLogic.keyChooses(Service.GROQ, setOf(Service.GROQ)))
    }

    @Test fun severalKeysAtOnce_keepTheChosenService() {
        assertEquals(listOf(Service.GROQ, Service.GEMINI, Service.CLAUDE), AskAiLogic.saveOrder(Service.entries.toSet(), Service.GROQ))
        assertEquals(listOf(Service.CLAUDE, Service.GROQ), AskAiLogic.saveOrder(setOf(Service.GROQ, Service.CLAUDE), null))
    }

    @Test fun saveAndCheck_testsOnlyWhatIsChanged_onTheOwnTabEveryStoredKey() {
        val all = Service.entries.toList()
        val keys = setOf(Service.CLAUDE, Service.GROQ)
        fun test(changed: Set<Service>, failed: Set<Service> = emptySet(), tab: Boolean) = AskAiLogic.toTest(all, keys, changed, failed, tab)
        assertTrue(test(emptySet(), tab = false).isEmpty())
        assertEquals(listOf(Service.GROQ), test(setOf(Service.GROQ), tab = false))
        assertEquals(listOf(Service.CLAUDE, Service.GROQ), test(emptySet(), tab = true))
        assertEquals("not stored: the old key is not tested", listOf(Service.CLAUDE), test(setOf(Service.GROQ), setOf(Service.GROQ), tab = true))
        assertTrue("a model without a key", test(setOf(Service.GEMINI), tab = false).isEmpty())
    }

    // ---- The page ----

    @Test fun withoutAKeyOrASection_thePageStaysAsItIs() {
        for (agreed in listOf(true, false)) {
            assertEquals(Step.GUIDE_ONLY, AskPageLogic.step(ready = false, agreed = agreed, hits = 3))
            assertEquals(Step.GUIDE_ONLY, AskPageLogic.step(ready = true, agreed = agreed, hits = 0))
        }
    }

    @Test fun theNoticeComesBeforeTheFirstQuestion() {
        assertEquals(Step.NOTICE, AskPageLogic.step(ready = true, agreed = false, hits = 1))
        assertEquals(Step.SEND, AskPageLogic.step(ready = true, agreed = true, hits = 1))
    }

    @Test fun theSameQuestionIsNotSentTwiceWhileItWaits() {
        assertTrue(AskPageLogic.repeats(" How? ", "How?", waiting = true))
        assertFalse(AskPageLogic.repeats("How?", "How?", waiting = false))
        assertFalse(AskPageLogic.repeats("Why?", "How?", waiting = true))
        assertFalse(AskPageLogic.repeats("Why?", null, waiting = false))
    }

    @Test fun theAiGetsTheSectionsWithTheNameOfTheirGuide() {
        val s = AskPageLogic.sections(listOf(hit("Record now", "Press it."), hit("Recording", "All about it.")))
        assertEquals(listOf(AskAiLogic.Section("Recording: Record now", "Press it."), AskAiLogic.Section("Recording", "All about it.")), s)
    }

    @Test fun usedCountsTheSectionsThatWereSent() {
        assertEquals(0, AskPageLogic.used(emptyList()))
        assertEquals(3, AskPageLogic.used(List(3) { hit("t$it", "text $it") }))
        // three full sections do not fit into the limit together with their titles, the third is cut but still read
        assertEquals(3, AskPageLogic.used(List(3) { hit("t$it", "x".repeat(AskAiLogic.MAX_SECTION_CHARS)) }))
        val long = List(4) { hit("t$it", "x".repeat(AskAiLogic.MAX_SECTION_CHARS)) }
        assertEquals("the fourth was not sent", 3, AskPageLogic.used(long))
    }

    @Test fun everyErrorHasItsOwnText() {
        val texts = AskAiLogic.Error.entries.map { AskAiTexts.error(it) }
        assertEquals(texts.size, texts.toSet().size)
        AskAiLogic.Error.entries.forEach { e ->
            val shown = AskAiTexts.error(e, Service.CLAUDE)
            assertFalse(shown, Regex("""\{\d}""").containsMatchIn(shown))
        }
        // in whatever language the app runs: the path with the names on screen
        assertTrue(AskAiTexts.error(AskAiLogic.Error.KEY_REJECTED, Service.CLAUDE).contains(Lang.tr("Einstellungen") + " > " + Lang.tr("API-Schlüssel")))
    }

    @Test fun theNoticesAtTheKeyFieldsSayWhatTheTermsSay() {
        I18nCore.load(DictT760d)
        fun en(t: String) = I18nCore.translate(t, 1)
        for (w in listOf("European Economic Area", "Switzerland", "United Kingdom", "Google project", "billing", "18 years", "cannot check")) assertTrue(w, en(AskAiTexts.notice(Service.GEMINI)!!).contains(w))
        assertTrue(en(AskAiTexts.help(Service.GROQ)).contains("18 years"))
        assertTrue(en(AI_TERMS).contains("not meant for consumers") && en(AI_TERMS).contains("not legal advice"))
    }
}
