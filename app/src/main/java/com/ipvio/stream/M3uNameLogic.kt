package com.ipvio.stream

/**
 * T-135: the name of an M3U entry from its `#EXTINF` line (pure logic, no Android).
 *
 * The name is everything after the first comma that is not inside a quoted attribute:
 * `#EXTINF:-1 tvg-name="A, B" group-title="Films",Twilight, chapitre 2 : Tentation` → `Twilight, chapitre 2 : Tentation`.
 * Before T-135 the parser took the text after the *last* comma, so a title with a comma lost its first part
 * ("chapitre 2 : Tentation").
 */
object M3uNameLogic {
    /** Display name of the entry. Falls back to [legacy] when the quotes of the attributes do not pair up. */
    fun name(line: String): String {
        var quoted = false
        for (i in line.indices) {
            when (line[i]) {
                '"' -> quoted = !quoted
                ',' -> if (!quoted) return line.substring(i + 1).trim()
            }
        }
        return legacy(line)
    }

    /**
     * The name as parsers before T-135 read it (text after the last comma). Series keys (= series IDs) are still made from
     * it, so "Continue watching", "My list" and progress of series with a comma in the name stay with their series.
     */
    fun legacy(line: String): String = line.substringAfterLast(',').trim()
}
