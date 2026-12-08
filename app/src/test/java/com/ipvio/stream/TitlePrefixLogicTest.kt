package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/** T-161: language prefixes are removed from movie and series titles; ids stay the same. */
class TitlePrefixLogicTest {
    private fun s(t: String, lang: String = "de") = TitlePrefixLogic.strip(t, lang)

    @Test fun prefixFormsTheCleaningMissedAreRemoved() {
        assertEquals("Inception", s("DE - Inception"))
        assertEquals("Inception", s("BE - Inception", "nl"))
        assertEquals("Inception", s("BE | Inception", "nl"))
        assertEquals("Inception", s("DE ┃ Inception"))
        assertEquals("Inception", s("DE │ Inception"))
        assertEquals("Inception", s("DE ｜ Inception"))
        assertEquals("Inception", s("DE ¦ Inception"))
        assertEquals("Inception", s("DE • Inception"))
        assertEquals("Inception", s("DE » Inception"))
        assertEquals("Inception", s("DE ➤ Inception"))
        assertEquals("Inception", s("DE ★ Inception"))
        assertEquals("Inception", s("DE / Inception"))
        assertEquals("Inception", s("EXYU | Inception", "yu"))
        assertEquals("Inception", s("KURD | Inception", "ku"))
        assertEquals("Inception", s("|DE| Inception"))
        assertEquals("Inception", s("[DE] Inception"))
        assertEquals("Inception", s("(NL) Inception", "nl"))
        assertEquals("Inception", s("DE | NL | Inception"))
        assertEquals("Inception", s("[DE] | Inception"))
    }

    @Test fun tagAtTheEndIsRemoved() {
        assertEquals("Inception", s("Inception | DE"))
        assertEquals("Inception", s("Inception ┃ NL", "nl"))
        assertEquals("Inception", s("Inception - DE"))
        // a dash at the end only for the item's own language
        assertEquals("Inception - TR", s("Inception - TR", "de"))
        // country of a show stays: it tells two shows apart
        assertEquals("The Office - UK", s("The Office - UK", "en"))
        assertEquals("The Office | US", s("The Office | US", "en"))
    }

    @Test fun titlesThatOnlyLookLikeAPrefixStay() {
        assertEquals("IT - Welcome to Derry", s("IT - Welcome to Derry", "en"))   // "IT" is a word: only in Italian lists
        assertEquals("Welcome to Derry", s("IT - Welcome to Derry", "it"))
        assertEquals("Us - 2019", s("Us - 2019", "en"))                         // not in capitals
        assertEquals("De Lift", s("De Lift", "nl"))
        assertEquals("Spider-Man - No Way Home", s("Spider-Man - No Way Home", "en"))
        assertEquals("Ant-Man", s("Ant-Man", "en"))
        assertEquals("CSI: Miami", s("CSI: Miami", "en"))
        assertEquals("NOS - Journaal", s("NOS - Journaal", "nl"))               // not a language code
        assertEquals("BE |", s("BE |", "nl"))                                   // never empty
        assertEquals("DE - ", s("DE - ", "de"))
        assertEquals("Dark", s("Dark"))
        assertEquals("", s(""))
        assertEquals("Mission: Impossible", s("Mission: Impossible", "en"))
        assertEquals("AC/DC: Let There Be Rock", s("AC/DC: Let There Be Rock", "en"))
    }

    @Test fun displayTitleOfTheParserUsesTheRule() {
        assertEquals("Inception", TitleText.title("DE - Inception", "de"))
        assertEquals("Inception", TitleText.title("|EN| Inception"))
        assertEquals("Tom & Jerry", TitleText.title("DE ┃ Tom &amp; Jerry", "de"))
    }

    private fun parse(m3u: String) = M3uParser.parse(m3u.trimIndent())

    @Test fun languageVersionsThatDifferedOnlyInThePrefixShareTheKey() {
        val items = parse("""
            #EXTM3U
            #EXTINF:-1 group-title="DE | Movies",DE - Inception (2010)
            http://h/movie/u/p/1.mkv
            #EXTINF:-1 group-title="NL | Movies",NL - Inception (2010)
            http://h/movie/u/p/2.mkv
        """)
        assertEquals(listOf("Inception", "Inception"), items.map { it.title })
        assertEquals(items[0].mk, items[1].mk)
        assertNotEquals(items[0].lang, items[1].lang)
        // T-099 then shows one card
        assertEquals(1, LangMergeLogic.merge(items, { it.mk }, { it.lang }, listOf("de")).size)
        // ids are the address hash as before
        assertEquals("http://h/movie/u/p/1.mkv".hashCode().toString(), items[0].id)
    }

    @Test fun seriesKeepTheirIdWhenThePrefixLeavesTheTitle() {
        val s = parse("""
            #EXTM3U
            #EXTINF:-1 group-title="DE | Series",DE - Dark S01E01
            http://h/series/u/p/5/1.mkv
            #EXTINF:-1 group-title="DE | Series",DE - Dark S01E02
            http://h/series/u/p/5/2.mkv
            #EXTINF:-1 group-title="NL | Series",NL - Dark S01E01
            http://h/series/u/p/6/1.mkv
        """).filter { it.kind == Kind.SERIES }
        assertEquals(2, s.size)
        val de = s.first { it.lang == "de" }
        // the id is made by the parser's cleaning, which keeps "de - " (as before T-161): progress and lists stay
        assertEquals("s_de - dark", de.id)
        assertEquals("Dark", de.title)
        assertEquals(2, de.episodes.size)
        assertEquals(de.mk, s.first { it.lang == "nl" }.mk)
    }

    @Test fun liveChannelNamesAreNotChanged() {
        val l = parse("""
            #EXTM3U
            #EXTINF:-1 group-title="DE | General",DE - One HD
            http://h/live/u/p/9.ts
        """).filter { it.kind == Kind.LIVE }
        assertEquals("DE - One HD", l.single().title)
    }
}
