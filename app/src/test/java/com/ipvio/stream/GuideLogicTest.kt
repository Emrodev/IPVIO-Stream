package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * T-760b: the search of "Ask IPVIO". The questions are in `src/test/resources/guide/questions-<lang>.txt` and were written before the
 * search existed; every file found there is checked. They run against the real guides of the app.
 */
class GuideLogicTest {
    private val assets = listOf(File("src/main/assets/guide"), File("app/src/main/assets/guide")).first { it.isDirectory }
    private val questions = listOf(File("src/test/resources/guide"), File("app/src/test/resources/guide")).first { it.isDirectory }
    private fun guide(lang: String) = GuideLogic.parse(File(assets, "$lang.md").readText(), lang)
    private fun rows(f: File) = f.readLines().filter { it.isNotBlank() && !it.startsWith("#") }

    private class Ask(val question: String, val right: List<Pair<String, String>>)

    private fun asks(f: File) = rows(f).map { line ->
        val (q, answers) = line.split(" => ")
        Ask(q.trim(), answers.split(" ; ").map { a -> a.split(" > ", limit = 2).let { it[0].trim() to it[1].trim() } })
    }

    private val questionFiles = questions.listFiles { f -> f.name.startsWith("questions-") || f.name.startsWith("control") }!!.sortedBy { it.name }

    @Test fun thereIsAGuideForEveryLanguage() =
        assertEquals(GuideLogic.LANGS.map { "$it.md" }.sorted(), assets.list()!!.sorted())

    /** A renamed heading has to be changed in the list of questions too, otherwise the hit rate would be wrong. */
    @Test fun theExpectedSectionsExist() = questionFiles.forEach { f ->
        val all = guide(f.lang()).sections.map { it.page to it.title }.toSet()
        val gone = asks(f).flatMap { it.right }.filter { it !in all }
        assertEquals("not in the guide (${f.name})", emptyList<Any>(), gone)
    }

    /** Acceptance criterion 1 of T-760: 90 % for the lists the search was made with. */
    @Test fun theRightSectionIsAmongTheFirstThree() {
        val files = questionFiles.filter { !it.name.startsWith("control2-") }
        assertTrue("at least 50 questions", files.sumOf { asks(it).size } >= 50)
        assertRate(files, 0.9)
    }

    /** Questions the search was not adjusted to: closer to what users get, so the limit is lower (measured 85 %, see the task file). */
    @Test fun unseenQuestionsMostlyFindTheirSection() = assertRate(questionFiles.filter { it.name.startsWith("control2-") }, 0.8)

    private fun assertRate(files: List<File>, least: Double) {
        val report = StringBuilder()
        var all = 0
        var hits = 0
        files.forEach { f ->
            val g = guide(f.lang())
            val found = asks(f).associateWith { GuideLogic.find(g, it.question) }
            val miss = found.filter { (a, hit) -> hit.none { (it.page to it.title) in a.right } }
            val first = found.count { (a, hit) -> hit.firstOrNull()?.let { (it.page to it.title) in a.right } == true }
            report.append("${f.name}: ${found.size - miss.size} of ${found.size} among the first three, $first first\n")
            miss.forEach { (a, hit) -> report.append("  ${a.question}\n     found: ${hit.map { it.page + " > " + it.title }}\n") }
            all += found.size
            hits += found.size - miss.size
        }
        report.append("together $hits of $all\n")
        println(report)
        assertTrue("less than $least:\n$report", hits >= all * least)
    }

    @Test fun aQuestionThatIsNotAboutTheAppFindsNothing() = rows(File(questions, "no-answer.txt")).forEach { line ->
        val (lang, q) = line.split(": ", limit = 2)
        assertEquals(q, emptyList<String>(), GuideLogic.find(guide(lang), q).map { it.page + " > " + it.title })
    }

    /** Every section of every language: readable text, nothing of the markup of the website. */
    @Test fun noMarkupIsLeft() = GuideLogic.LANGS.forEach { lang ->
        val g = guide(lang)
        assertEquals(lang, guide("en").sections.size, g.sections.size)
        g.sections.forEach { s ->
            val where = "$lang ${s.page} > ${s.title}"
            assertTrue(where, s.title.isNotBlank() && s.text.isNotBlank() && s.pageTitle.isNotBlank() && s.lang == lang)
            (listOf(s.title, s.pageTitle) + s.text.split("\n")).forEach { line ->
                listOf("[", "](", "**", "{", "```").forEach { assertFalse("$where: $line", it in line) }
                listOf("? ", "= ", "! ", "#", "- ", "| ").forEach { assertFalse("$where: $line", line.startsWith(it)) }
            }
        }
    }

    private val page = """
        === buffering | fix | stutter,wifi
        # The picture stutters
        Usually it is the **connection**.
        ? Which message?
        = Access denied (403) {401 403}
        1. Open [[Settings > Playlists]].
        - Read [the guide](no-sound) on [a page](https://example.com/a).
        = Timeout {timeout 5xx}
        Wait *a little*.
        ! Still nothing? Ask.
        {img:some/picture|A picture}
        ## Settings
        | Setting | Where |
        | Buffer | [[Player]] | large |
        ```
        adb install *.apk
        ```
        ## Empty
        {report}
    """.trimIndent()

    @Test fun aPageIsSplitIntoItsSections() {
        val s = GuideLogic.parse(page, "en").sections
        assertEquals(listOf("The picture stutters", "Access denied (403)", "Timeout", "Settings"), s.map { it.title })
        assertEquals("Still nothing? Ask.", s[0].text)   // the note after the choices belongs to all of them
        assertEquals("1. Open “Settings > Playlists”.\n• Read the guide on a page.", s[1].text)
        assertEquals("Wait a little.", s[2].text)
        assertEquals("• Buffer: “Player” – large\nadb install *.apk", s[3].text)
        assertTrue(s.all { it.page == "buffering" && it.pageTitle == "The picture stutters" && it.lang == "en" })
    }

    @Test fun errorCodesAreFoundByNumber() {
        val g = GuideLogic.parse(page, "en")
        assertEquals("Access denied (403)", GuideLogic.find(g, "error 401").first().title)
        assertEquals("Timeout", GuideLogic.find(g, "503").first().title)
        assertTrue(GuideLogic.find(g, "404").isEmpty())
    }

    @Test fun wordsFitWithEndingsPartsAndOneWrongLetter() {
        assertEquals(1.0, GuideLogic.fit("sound", "sound"), 0.0)
        listOf("stutters" to "stuttering", "key" to "keys", "subtitle" to "subtitles", "subtitels" to "subtitles", "smartphone" to "phone")
            .forEach { (a, b) -> assertTrue("$a $b", GuideLogic.fit(a, b) > 0.4) }
        listOf("403" to "401", "4200542" to "42", "tv" to "tvs", "cat" to "category", "pizza" to "piece").forEach { (a, b) -> assertEquals("$a $b", 0.0, GuideLogic.fit(a, b), 0.0) }
        assertEquals(listOf("altyazi", "ac", "strasse"), GuideLogic.words("Altyazı AÇ! Straße?"))
        assertEquals(GuideLogic.stem("kanallari", "tr"), GuideLogic.stem("kanala", "tr"))
    }

    @Test fun languagesWithoutGuidesReadEnglish() {
        val without = I18nCore.CODES.filter { GuideLogic.langFor(it) != it }
        assertEquals(listOf("bs", "hr", "sr", "zh", "he", "uk"), without)
        assertTrue(without.all { GuideLogic.langFor(it) == "en" })
    }

    @Test fun aLongTextIsReadInPiecesAndLosesNothing() = GuideLogic.LANGS.forEach { lang ->
        guide(lang).sections.forEach { s ->
            val p = GuideLogic.pieces(s.text)
            assertEquals(s.text, p.joinToString("\n"))
            assertTrue(s.title, p.all { it.length <= 420 || '\n' !in it })
        }
    }

    @Test fun emptyAndOddQuestionsFindNothing() {
        val g = guide("en")
        listOf("", "   ", "???", "how do I", "a").forEach { assertTrue(it, GuideLogic.find(g, it).isEmpty()) }
    }

    @Test fun aSplitGermanVerbFindsTheWholeOne() {
        val g = GuideLogic.parse("=== rewind-record | watch | pause\n# TV\nText\n## Aufnehmen\nRote Taste.\n## Pause\nAnhalten.", "de")
        assertEquals("Aufnehmen", GuideLogic.find(g, "Wie nehme ich das auf?").first().title)
    }

    private fun File.lang() = name.substringAfter('-').removeSuffix(".txt")
}
