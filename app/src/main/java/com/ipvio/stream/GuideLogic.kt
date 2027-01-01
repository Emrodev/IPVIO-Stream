package com.ipvio.stream

import java.text.Normalizer
import java.util.Locale
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min

/**
 * One section of the guides as the page "Ask IPVIO" shows it (T-760). [text] is readable plain text without the markup of the
 * website. [page] is the page name on the website (`buffering`), it goes into the QR code. [lang] is the language of the text.
 */
data class GuideSection(
    val title: String,
    val text: String,
    val page: String,
    val pageTitle: String,
    val lang: String
)

/**
 * T-760b: search in the guides of the website, without AI and without network. The guides are `assets/guide/<lang>.md`, a copy of
 * `_src/<lang>.md` on the branch `gh-pages` (`.claude/scripts/guide-sync.py`).
 *
 * Format: `=== page | group | search words`, `# title`, one line that sums the page up, then the text. `## ` starts a section,
 * `= ` a choice inside it (`{403 timeout}` at its end = error codes), `? ` is the question above the choices.
 *
 * A word of the question counts more the fewer pages have it, and more in a heading than in the text. Endings, compound words
 * and one wrong letter are accepted. Without Android, testable.
 */
object GuideLogic {
    /** Languages with guides; all others read [FALLBACK]. */
    val LANGS = setOf("en", "de", "es", "fr", "it", "pt", "tr", "pl", "nl", "ar")
    const val FALLBACK = "en"

    /** How many sections the page shows. */
    const val MAX_HITS = 3

    fun langFor(app: String): String = if (app in LANGS) app else FALLBACK

    // ---- Reading the guides ----

    /** A section with the words it is found by. */
    internal class Entry(val section: GuideSection, val codes: Set<String>, val pageWords: String, val summary: String)

    /** A guide prepared for the search. */
    class Guide internal constructor(val lang: String, internal val entries: List<Entry>) {
        val sections: List<GuideSection> get() = entries.map { it.section }
        internal val index by lazy { Index(entries, lang) }
        /** Builds the word lists now instead of at the first question. */
        fun prepare(): Guide = apply { index }
    }

    fun parse(source: String, lang: String): Guide {
        val out = ArrayList<Entry>()
        source.replace("\r\n", "\n").split(PAGE).drop(1).forEach { block ->
            val lines = block.trim().split("\n")
            val head = lines[0].split("|").map { it.trim() }
            val title = plain(lines.getOrElse(1) { "" }.removePrefix("# "))
            val summary = plain(lines.getOrElse(2) { "" })
            readPage(head[0], head.getOrElse(2) { "" }, title, summary, lines.drop(3), lang, out)
        }
        return Guide(lang, out)
    }

    private class Part(val title: String, val codes: Set<String> = emptySet()) { val lines = ArrayList<String>() }

    private fun readPage(page: String, words: String, title: String, summary: String, lines: List<String>, lang: String, out: MutableList<Entry>) {
        val parts = ArrayList<Part>()
        var group = Part(title).also { parts += it }   // the text before the first heading
        var open = group
        var code = false
        lines.forEachIndexed { i, raw ->
            val s = raw.trimEnd()
            when {
                s == "```" -> code = !code
                code -> open.lines += s
                s.startsWith("## ") -> { group = Part(plain(s.drop(3))); open = group; parts += group }
                s.startsWith("= ") -> {
                    val m = CODES.find(s)
                    val codes = m?.groupValues?.get(1)?.split(' ')?.toSet().orEmpty()
                    open = Part(plain(s.drop(2).removeSuffix(m?.value.orEmpty())), codes).also { parts += it }
                }
                // A note after the last choice belongs to all of them, as on the website
                s.startsWith("! ") -> { if (lines.getOrNull(i + 1)?.startsWith("= ") != true) open = group; open.lines += s }
                else -> open.lines += s
            }
        }
        parts.forEach { p ->
            val text = plainText(p.lines)
            if (text.isNotEmpty()) out += Entry(GuideSection(p.title, text, page, title, lang), p.codes, words, summary)
        }
    }

    /** Lines of a section as readable text: no markup, no pictures, tables as a list. */
    internal fun plainText(lines: List<String>): String {
        val out = ArrayList<String>()
        lines.forEachIndexed { i, s ->
            when {
                s.isBlank() || s.startsWith("? ") || BOX.matches(s) -> Unit
                s.startsWith("| ") -> {
                    // The first line of a table names its columns; the cells explain themselves
                    if (lines.getOrNull(i - 1)?.startsWith("| ") == true) {
                        val cells = s.trim().trim('|').split(" | ").map { plain(it.trim()) }
                        out += "• " + cells[0] + (if (cells.size > 1) ": " + cells.drop(1).joinToString(" – ") else "")
                    }
                }
                s.startsWith("- ") -> out += "• " + plain(s.drop(2))
                s.startsWith("! ") -> out += plain(s.drop(2))
                else -> out += plain(s)
            }
        }
        return out.joinToString("\n")
    }

    /** [text] in pieces of whole lines, each about [size] letters: on a TV the cursor goes from piece to piece, so a long text can be read. */
    fun pieces(text: String, size: Int = 420): List<String> {
        val out = ArrayList<StringBuilder>()
        text.split("\n").forEach { l ->
            val last = out.lastOrNull()
            if (last == null || last.length + 1 + l.length > size) out += StringBuilder(l) else last.append('\n').append(l)
        }
        return out.map { it.toString() }
    }

    /** One line without the markup of the website: `[[Settings > Menu]]`, `[text](link)`, `**bold**`, `*italic*`. */
    internal fun plain(s: String): String = s
        .replace(KEY) { "“" + it.groupValues[1].trim() + "”" }
        .replace(LINK) { it.groupValues[1] }
        .replace(BOLD) { it.groupValues[1] }
        .replace(ITALIC) { it.groupValues[1] }
        .trim()

    private val PAGE = Regex("(?m)^=== ")
    private val CODES = Regex(""" \{([a-z0-9 ]+)\}$""")
    private val BOX = Regex("""\{[a-z]+(:.*)?\}""")
    private val KEY = Regex("""\[\[(.+?)]]""")
    private val LINK = Regex("""\[([^\]]+)]\([^)]+\)""")
    private val BOLD = Regex("""\*\*(.+?)\*\*""")
    private val ITALIC = Regex("""\*([^*]+)\*""")

    // ---- Words ----

    /** Lower case without accents, one form for all kinds of i, Arabic letters in their basic form. */
    internal fun fold(s: String): String =
        Normalizer.normalize(s.lowercase(Locale.ROOT).replace('ı', 'i').replace("ß", "ss").replace('ł', 'l'), Normalizer.Form.NFD)
            .replace(MARKS, "").replace('ى', 'ي').replace('ة', 'ه')

    internal fun words(s: String): List<String> = fold(s).split(SPLIT).mapNotNull { w ->
        val t = if (w.length > 4) ARTICLES.firstOrNull { w.startsWith(it) }?.let { w.drop(it.length) } ?: w else w
        t.takeIf { it.length > 1 }
    }

    private val MARKS = Regex("\\p{M}+")
    private val SPLIT = Regex("[^\\p{L}\\p{N}]+")
    private val ARTICLES = listOf("وال", "بال", "ال", "لل")   // Arabic "the", joined to the word

    /** How well the word [q] of a question fits the word [t] of a guide, 0 = not at all. */
    internal fun fit(q: String, t: String): Double {
        if (q == t) return 1.0
        if (q.all(Char::isDigit) || t.all(Char::isDigit)) return 0.0
        val short = min(q.length, t.length)
        val long = max(q.length, t.length)
        if (short < 3) return 0.0
        var same = 0
        while (same < short && q[same] == t[same]) same++
        if (same == short) return when {
            long - short <= 1 || (short >= 4 && short * 2 >= long) -> 0.85
            short >= 4 -> 0.5
            else -> 0.0
        }
        // four equal letters are enough for a word of five only: otherwise too many short words look alike
        if (same >= (if (long <= 5) 4 else 5) && same >= long * 0.6) return 0.7
        if (short >= 5 && (if (q.length < t.length) t.contains(q) else q.contains(t))) return 0.5
        if (long >= 6 && long - short <= 1 && oneEdit(q, t)) return 0.6
        return 0.0
    }

    /** One letter more, less, different, or two neighbours swapped. */
    private fun oneEdit(a: String, b: String): Boolean {
        var i = 0
        while (i < a.length && i < b.length && a[i] == b[i]) i++
        val x = a.substring(i)
        val y = b.substring(i)
        return x.drop(1) == y.drop(1) || x.drop(1) == y || x == y.drop(1) ||
            (x.length >= 2 && y.length >= 2 && x[0] == y[1] && x[1] == y[0] && x.drop(2) == y.drop(2))
    }

    /** Turkish puts endings behind endings; both words are compared without them. Other languages stay as they are. */
    internal fun stem(w: String, lang: String): String {
        if (lang != "tr") return w
        var s = w
        while (true) s = s.dropLast(ENDINGS_TR.firstOrNull { s.length - it.length >= 3 && s.endsWith(it) }?.length ?: break)
        // The last letter gets soft before an ending (kaydet, kaydeder; kitap, kitaba)
        return when (s.last()) { 'd' -> s.dropLast(1) + 't'; 'b' -> s.dropLast(1) + 'p'; 'g' -> s.dropLast(1) + 'k'; else -> s }
    }

    private const val ENDINGS = "lari leri lar ler iyorum uyorum iyor uyor yor acak ecek dan den tan ten nin nun mak mek abil ebil yi yu ya ye da de ta te si su im um in un ir ur ar er di du ti tu ma me m i u a e"
    private val ENDINGS_TR = ENDINGS.split(' ')

    // ---- Search ----

    private const val HEADING = 3.0
    private const val PAGE_WORDS = 2.5
    private const val PAGE_TITLE = 2.0
    private const val TEXT = 1.5

    /** At least this share of the question (by weight of its words) has to be in a section. */
    private const val MIN_SHARE = 0.3
    /** Without a hit in a heading or the search words, so much of the question has to be in the text. */
    private const val MIN_TEXT_SHARE = 0.6
    /** Weight of a word that no guide has: it says that the question may be about something else. */
    private const val UNKNOWN = 1.0
    /** A word with the same meaning counts a little less than the word itself. */
    private const val SAME = 0.8

    internal class Index(val entries: List<Entry>, val lang: String) {
        val stop = GuideWords.stop(lang)
        val same = GuideWords.same(lang)
        val heading = entries.map { words(it.section.title).toSet() + it.codes }
        val title = entries.map { words(it.section.pageTitle).toSet() }
        val keys = entries.map { words(it.pageWords).toSet() }
        val text = entries.map { words(it.section.text).toSet() }
        val page = entries.map { it.section.page }
        val pages = page.distinct().size
        val vocabulary = (heading + title + keys + text).flatMapTo(LinkedHashSet()) { it }.associateWith { stem(it, lang) }

        /** The words of the guides that [q] stands for, each with its quality. [whole] = the same verb in one word ([joined]). */
        fun fits(q: String, whole: List<String>): Map<String, Double> {
            val out = HashMap<String, Double>()
            fun add(word: String, share: Double) {
                val stem = stem(word, lang)
                vocabulary.forEach { (t, s) ->
                    val v = share * max(fit(word, t), if (s == stem && word.none(Char::isDigit)) 0.75 else 0.0)
                    if (v > (out[t] ?: 0.0)) out[t] = v
                }
            }
            add(q, 1.0)
            whole.forEach { add(it, 1.0) }
            if (q.length == 3 && q[0] == '5' && q.all(Char::isDigit)) out["5xx"] = 0.8   // the guides write 5xx for 500 to 599
            same.filter { g -> g.any { fit(q, it) >= 0.7 || whole.any { w -> fit(w, it) >= 0.7 } || stem(q, lang) == stem(it, lang) || (it.length >= 5 && it in q) } }
                .forEach { g -> g.forEach { add(it, SAME) } }
            return out
        }
    }

    /** German and Dutch split verbs ("nehme ... auf"): [word] with the parts of the question that can stand before it. */
    private fun joined(word: String, all: List<String>, lang: String): List<String> =
        GuideWords.verbParts(lang).filter { it in all && it != word }.map { it + word }

    private fun best(words: Set<String>, fits: Map<String, Double>): Double {
        var v = 0.0
        if (fits.size < words.size) fits.forEach { (t, f) -> if (f > v && t in words) v = f }
        else words.forEach { w -> fits[w]?.let { if (it > v) v = it } }
        return v
    }

    /** The best sections for [question], best first; empty when the guides hold no answer. */
    fun find(guide: Guide, question: String, max: Int = MAX_HITS): List<GuideSection> {
        val ix = guide.index
        val n = ix.entries.size
        val all = words(question).distinct()
        val asked = all.filter { it !in ix.stop }
        if (asked.isEmpty()) return emptyList()
        val score = DoubleArray(n)
        val matched = DoubleArray(n)   // weight of the words found in the section
        val strong = BooleanArray(n)   // one of them is in a heading or among the search words
        var total = 0.0
        asked.forEach { q ->
            val fits = ix.fits(q, joined(q, all, guide.lang))
            val heading = DoubleArray(n) { best(ix.heading[it], fits) }
            val text = DoubleArray(n) { best(ix.text[it], fits) }
            val title = DoubleArray(n) { best(ix.title[it], fits) }
            val keys = DoubleArray(n) { best(ix.keys[it], fits) }
            // A word is worth more the fewer places have it: sections for heading and text, pages for title and search words
            val sections = (0 until n).count { heading[it] > 0 || text[it] > 0 }
            val pages = (0 until n).filter { title[it] > 0 || keys[it] > 0 }.mapTo(HashSet()) { ix.page[it] }.size
            val rareSection = ln((n + 1.0) / (sections + 0.5)) / ln(n + 1.0)
            val rarePage = ln((ix.pages + 1.0) / (pages + 0.5)) / ln(ix.pages + 1.0)
            val weight = if (sections + pages == 0) UNKNOWN else max(rareSection, rarePage)
            total += weight
            for (i in 0 until n) {
                score[i] += rareSection * (HEADING * heading[i] + TEXT * text[i]) + rarePage * (PAGE_WORDS * keys[i] + PAGE_TITLE * title[i])
                matched[i] += weight * maxOf(heading[i], text[i], title[i], keys[i])
                if (heading[i] > 0 || title[i] > 0 || keys[i] > 0) strong[i] = true
            }
        }
        return (0 until n)
            .filter { score[it] > 0 && matched[it] >= total * (if (strong[it]) MIN_SHARE else MIN_TEXT_SHARE) }
            .sortedByDescending { score[it] * matched[it] / total }
            .take(max).map { ix.entries[it].section }
    }
}
