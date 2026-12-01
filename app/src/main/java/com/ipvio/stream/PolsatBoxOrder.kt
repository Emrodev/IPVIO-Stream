package com.ipvio.stream

/** The first advertised satellite position of each station in the Polsat Box lineup. */
internal object PolsatBoxOrder {
    const val KEY = "layout:polsat-box"
    const val LABEL = "Polsat-Box-Senderliste"
    private const val INTERNATIONAL_START = 915
    private val HD = Regex("""(?i)\bHD\b""")

    // Satellite lineup as published 2026-08-18 at https://tvpolsat.info/polsat-box/uklad-kanalow/
    private val positions = buildMap {
        LINEUP.lineSequence().filter { it.isNotBlank() }.forEach { line ->
            putIfAbsent(nameKey(line.substringAfter(' ')), line.substringBefore(' ').toInt())
        }
    }

    private val aliases = mapOf(
        "zoom" to "zoomtv", "discoverychannel" to "discovery", "discoveryid" to "id",
        "investigationdiscovery" to "id", "crime+investigation" to "crime+investigationpolsat",
        "paramountnetwork" to "paramountnetworkpolska", "tvrepublika" to "republika",
        "filmboxone" to "filmbox+one", "filmboxaction" to "filmbox+action",
        "filmboxcomedy" to "filmbox+comedy", "filmboxemotion" to "filmbox+emotion",
        "filmboxhits" to "filmbox+hits", "filmboxfestival" to "filmbox+festival",
        "kuchnia+" to "canal+kuchnia", "domo+" to "canal+domo",
        "tvp3" to "tvp3warszawa", "fox" to "fx", "viasatexplore" to "polsatviasatexplore",
        "viasatnature" to "polsatviasatnature", "viasathistory" to "polsatviasathistory",
    )

    fun channels(items: List<Item>, hidden: Set<String>): List<Item> {
        val hiddenGroups = HashMap<String, Boolean>()
        return items.asSequence().filter { it.kind == Kind.LIVE }.mapNotNull { item ->
            val key = nameKey(item.title)
            val position = positions[aliases[key] ?: key] ?: return@mapNotNull null
            // Shared European station names such as Eurosport 1 also occur in foreign bouquets.
            val language = LangTagLogic.detect(item.title) ?: LangTagLogic.detect(item.group) ?: item.lang
            if (language != "pl" && language != LangTagLogic.UNKNOWN && position < INTERNATIONAL_START) return@mapNotNull null
            if (hidden.isNotEmpty() && hiddenGroups.getOrPut(item.group) {
                    item.group in hidden || CatBundleLogic.display(item.group) in hidden
                }) return@mapNotNull null
            Positioned(item, position, LiveBundleLogic.liveRank(item))
        }.sortedWith(compareBy<Positioned> { it.position }.thenByDescending { it.quality }).map { it.item }.toList()
    }

    private class Positioned(val item: Item, val position: Int, val quality: Int)

    private fun nameKey(title: String): String {
        val name = LangTagLogic.stripLeadingTag(LiveBundleLogic.normalizeQualityLabels(title))
        // HD is part of TVP HD's station name. Other stations can carry any picture quality.
        val key = EpgMatchLogic.normName(LiveBundleLogic.displayName(name)).replace('ł', 'l')
        return if (key == "tvp" && HD.containsMatchIn(name)) "tvphd" else key
    }

    private const val LINEUP = """
0 Kanał Zero TV
1 Polsat
2 TV4
3 TVP 1
4 TVP 2
5 Polsat News
6 Wydarzenia 24
7 TVN7
8 TVN
9 Polsat Play
10 Polsat Cafe
11 Polsat Sport 1
12 Polsat Sport 2
13 Polsat Sport 3
14 Eurosport 1
15 Eurosport 2
16 Polsat Games
17 Polsat Sport Fight
18 TVP Sport
19 Polsat News 2
20 TVN 24
23 TVP INFO
25 TVN 24 BiS
26 Polsat Film
28 TV6
29 Polsat 2
30 TV Puls
31 Paramount Network Polska
32 Crime + Investigation Polsat
33 Zoom TV
34 Filmbox+ One
35 AXN
36 AXN White
37 AXN Black
38 FX
39 Comedy Central
40 Polsat Comedy Central Extra
41 Polsat Seriale
42 Super Polsat
43 Kino Polska
44 Warner TV
45 TV Okazje
46 ID
47 FX Comedy
48 TVP Seriale
49 Epic Drama
50 SciFi
51 13 Ulica
52 Polsat Rodzina
53 Filmbox+ Comedy
54 Filmbox+ Action
55 AMC
56 PULS 2
57 TVP Rozrywka
58 Stopklatka
63 Polsat News Polityka
67 Republika
68 TVP 3 Warszawa
70 Polsat Viasat Explore
71 BBC Earth
72 National Geographic
73 Discovery
74 Nat Geo Wild
75 Discovery Science
76 DTX
77 Discovery Historia
78 Travel Channel
79 History
82 Polsat Reality
83 TVN Turbo
85 TVS
86 Disney Channel
87 Polsat Jim Jam
88 Disney Junior
89 Cartoon Network
90 Disney XD
91 Nickelodeon
92 Cartoonito
93 Nick Jr
94 BBC CBeebies
95 TVP ABC
97 BBC Lifestyle
98 TVN Style
99 E! Entertainment
100 TLC
101 BBC Brit
102 Discovery Life
103 TTV
104 WP
105 HGTV
106 TVP Historia
107 TVP Kultura
108 TVP Polonia
109 Polsat Doku
110 Fokus TV
112 TVP HD
123 Golf Zone
132 HBO
133 HBO2
134 HBO3
135 Cinemax
136 Cinemax 2
140 AXN Spin
141 Filmbox+ Emotion
142 BBC First
143 Sundance
145 Romance TV
146 AleKino+
147 History 2
150 TVN Fabuła
156 Metro
158 Nowa TV
160 Nat Geo People
164 Animal Planet
165 Polsat Viasat Nature
170 Da Vinci
171 Nicktoons
174 Polsat Music
175 4Fun Kids
176 STARS.TV
177 MTV Polska
178 Eska TV
179 Polo TV
180 Disco Polo Music
181 Kino Polska Muzyka
182 4Fun.TV
183 4Fun Dance
187 VOX Music TV
188 Eska TV Extra
189 Eska Rock TV
190 Polsat X
191 Arte
192 TELE5
193 P1
194 Novela TV
195 Water Planet
196 wPolsce24
197 TVC
198 Mango
210 Polsat Sport Premium 1
211 Polsat Sport Premium 2
212 Polsat Sport Extra 1
213 Polsat Sport Extra 2
214 Polsat Sport Extra 3
215 Polsat Sport Extra 4
220 Eleven Sports 1
221 Eleven Sports 2
222 Eleven Sports 3
223 Eleven Sports 4
229 Polsat Film 2
244 Polsat Viasat History
307 Eurosport 3
308 Eurosport 4
333 Extreme Sports Channel
341 Fightbox
342 Motowizja
426 Viasat True Crime
439 Novelas +
445 SkyShowtime 1
446 SkyShowtime 2
450 Filmbox+ Hits
452 Filmbox+ Festival
503 Teen Nick
507 MiniMini+
508 Teletoon+
605 Planete+
630 Love Nature
631 Travelxp
705 Food Network
706 CANAL+ Kuchnia
709 CANAL+ Domo
720 INULTRA
721 myZen.tv
722 Museum 4K
770 Radionorba TV
771 102.5 HIT CH
790 RMF FM
792 RMF Classic
793 Jedynka – PR
794 Trójka – PR
795 Polskie Radio dla Zagranicy
796 RMF Maxx
797 Meloradio
798 Złote Przeboje
843 HOTBIRD 4K1
863 Hustler
891 Redlight
892 Private
895 Brazzers TV
896 Dorcel TV
897 Blue Hustler
915 Freedom
922 Newsmax Polska
930 CNN
931 BBC News (World)
932 Euronews
933 Bloomberg
934 CNBC Europe
935 France 24 English
936 CCTV News English
937 Al Jazeera english
938 VoA TV Europe
942 RTP Internacional
944 DW English
945 France 24
946 Rai News 24
947 Rai Scuola
948 Telesur
949 NHK World TV
952 TRT Türk
960 RAI 1
961 RAI 2
962 RAI 3
963 Telepace
964 Tele Padre Pio
966 KBS World
967 Kurdistan TV
969 Tunisia Nat 1
970 Rai Gulp
971 Rai Storia
972 Rai Nettuno Sat 1
978 TV Moda
980 RIK Sat
"""
}
