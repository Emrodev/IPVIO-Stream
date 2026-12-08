package com.ipvio.stream

/**
 * T-161: language prefixes at the start and a language tag at the end of movie and series titles, removed for display.
 * Pure logic, no Android imports, covered by JVM tests (`TitlePrefixLogicTest`).
 *
 * The parser's cleaning (`M3uParser.clean`) already removes "XX | " and "XX: ", and [TitleText.title] removes "|XX|" and
 * "[XX]". Providers also write "DE - Title", "BE - Title", "DE ┃ Title", "DE • Title", "EXYU | Title" or "Title | DE".
 * Those stayed in the title, so the same movie in two languages got two different titles and the language merge (T-099)
 * and the source merge (T-069) did not apply: the same movie showed as several cards.
 *
 * Only the shown title changes. The series key (and with it the series id) is still made by the parser's cleaning, and a
 * movie id is the hash of its address: favorites, history, progress and stored choices keep working.
 *
 * Rules:
 * - Only known codes ([LangTagLogic.isCode] plus [EXTRA]), written in capitals, 2 to 4 letters.
 * - Separators after the code: `| ┃ │ ｜ ¦ : • » › ➤ ▎ ★ ✪ / ~`, a closing bracket, or a dash followed by a space.
 * - A code that is also a word ("IT", "US", "DE" … see [LangTagLogic.isWordLike]) with a dash is removed only when it
 *   names the item's own language or the item has no language ("IT - Welcome to Derry" in an English category stays).
 * - At the end: " | XX" for every known code; " - XX" only when XX is the item's own language. Never US, USA, UK, GB at
 *   the end: there they tell two shows apart ("The Office - UK").
 * - At most two prefixes (e.g. "DE | NL | Title"). A title is never made empty.
 */
object TitlePrefixLogic {
    /** Codes removed as a title prefix besides [LangTagLogic]'s: "BE" (Belgium) is no language code there ("beIN"). */
    private val EXTRA = setOf("BE")

    /** Codes that stay at the end of a title: they name the country of a show, not the audio language. */
    private val END_KEEP = setOf("US", "USA", "UK", "GB")

    private const val BARS = "|┃│｜¦"
    private const val SEPS = "$BARS:•»›➤▎★✪/~"
    private const val DASHES = "-–—"
    private const val OPEN = "[($BARS"
    private const val CLOSE = "])$BARS"

    /** [title] without language prefixes and without a language tag at the end; [lang] = the item's language code. */
    fun strip(title: String, lang: String): String {
        var t = title
        repeat(2) { t = stripStart(t, lang) ?: return stripEnd(t, lang) }
        return stripEnd(t, lang)
    }

    /** Known prefix code (exactly as written, capitals). */
    internal fun known(code: String): Boolean = code in EXTRA || LangTagLogic.isCode(code)

    /** Language of a code, or null ("BE" has none). */
    private fun langOf(code: String): String? = LangTagLogic.langOfCode(code)

    private fun letter(c: Char) = c in 'A'..'Z' || c in 'a'..'z'

    private fun space(c: Char) = c == ' ' || c == '\t' || c == ' '

    private fun skip(t: String, from: Int): Int {
        var i = from
        while (i < t.length && space(t[i])) i++
        return i
    }

    /** Cheap condition: a separator, a closing bracket or a dash in the first 12 characters (most titles have none). */
    private fun maySep(t: String): Boolean {
        val end = minOf(t.length, 12)
        for (i in 0 until end) {
            val c = t[i]
            if (c in SEPS || c in DASHES || c in CLOSE) return true
        }
        return false
    }

    /** The title without one prefix, or null when it has none. */
    private fun stripStart(t: String, lang: String): String? {
        if (t.length < 4 || !maySep(t)) return null
        var i = skip(t, 0)
        val open = i < t.length && t[i] in OPEN
        if (open) i = skip(t, i + 1)
        val from = i
        while (i < t.length && letter(t[i]) && i - from < 5) i++
        val code = t.substring(from, i)
        if (code.length !in 2..4 || (i < t.length && letter(t[i]))) return null
        if (code != code.uppercase() || !known(code)) return null
        var j = skip(t, i)
        var closed = false
        if (open) {
            if (j >= t.length || t[j] !in CLOSE) return null
            j++
            closed = true
            j = skip(t, j)
        }
        when {
            j < t.length && t[j] in SEPS -> j++
            j + 1 < t.length && t[j] in DASHES && space(t[j + 1]) && j > i -> {
                if (LangTagLogic.isWordLike(code) && !(lang == LangTagLogic.UNKNOWN || langOf(code) == lang)) return null
                j++
            }
            closed -> {}
            else -> return null
        }
        // more separators after the first one ("DE ┃┃ Title", "[DE] | Title")
        while (j < t.length && (space(t[j]) || t[j] in SEPS || (t[j] in DASHES && j + 1 < t.length && space(t[j + 1])))) j++
        val rest = t.substring(j)
        return if (rest.any { it.isLetterOrDigit() }) rest else null
    }

    /** The title without a language tag at the end ("Title | DE", "Title - DE" in German), otherwise unchanged. */
    private fun stripEnd(t: String, lang: String): String {
        var e = t.length
        while (e > 0 && space(t[e - 1])) e--
        var s = e
        while (s > 0 && letter(t[s - 1]) && e - s < 5) s--
        val code = t.substring(s, e)
        if (code.length !in 2..4 || (s > 0 && letter(t[s - 1]))) return t
        if (code != code.uppercase() || !known(code) || code in END_KEEP) return t
        var k = s
        while (k > 0 && space(t[k - 1])) k--
        if (k == 0 || k == s) return t
        val c = t[k - 1]
        val ok = when {
            c in BARS -> true
            c in DASHES -> k >= 2 && space(t[k - 2]) && langOf(code) == lang
            else -> false
        }
        if (!ok) return t
        val rest = t.substring(0, k - 1).trimEnd()
        return if (rest.any { it.isLetterOrDigit() }) rest else t
    }
}
