package com.ipvio.stream

/**
 * Genre of well-known Polish channels by name. The patterns of [LiveGenre] read the category and the name, which works
 * for channels like "TVP Sport", but not for names that say nothing ("Zoom TV", "Metro", "Stopklatka"). This table
 * decides for those; everything else keeps the pattern matching.
 *
 * The key is the channel name without quality words, country tag and provider tag (see [LiveBundleLogic.baseName]).
 */
object PlChannelGenres {
    private const val FUN = "GEN:fun"
    private const val MOV = "GEN:movies"
    private const val DOC = "GEN:doku"
    private const val KID = "GEN:kids"
    private const val NEWS = "GEN:news"
    private const val MUS = "GEN:music"
    private const val LIFE = "GEN:life"

    private val MAP: Map<String, String> = buildMap {
        fun add(genre: String, vararg names: String) { for (n in names) this[n.lowercase()] = genre }
        add(FUN, "zoom tv", "metro", "tv4", "tv6", "tv puls", "puls 2", "polsat 2", "polsat rodzina", "tvp rozrywka",
            "tvn 7", "tvn style", "fokus tv", "nowa tv", "antena hd", "tvp abc 2", "super polsat", "wp", "tv trwam",
            "polsat comedy central extra", "comedy central", "paramount network", "tlc fabuła", "polsat play")
        add(MOV, "stopklatka", "tvp kultura", "ale kino+", "canal+ premium", "canal+ film", "polsat film",
            "polsat seriale", "tvn fabuła", "tvp seriale", "kino tv", "kino polska", "kino polska muzyka",
            "13 ulica", "scifi", "romance tv", "zoom tv kino", "polsat crime + investigation")
        add(DOC, "tvp dokument", "tvp historia", "polsat doku", "canal+ discovery", "viasat nature", "da vinci",
            "planete+", "crime + investigation", "focus tv", "tvp nauka", "ttv")
        add(KID, "tvp abc", "polsat jim jam", "cartoonito", "da vinci kids", "tvp kids")
        add(NEWS, "polsat news", "polsat news 2", "tvp info", "tvn 24 bis", "wydarzenia 24", "tv republika",
            "wpolsce tv", "biznes24", "polsat biznes")
        add(MUS, "polo tv", "disco polo music", "vox music tv", "eska tv", "eska rock", "power tv", "4fun kids",
            "4fun dance", "stars tv", "nuta tv", "tvp rozrywka muzyka")
        add(LIFE, "tvn turbo", "domo+", "food network", "polsat café", "kuchnia+", "tvn meteo", "zdrowie tv",
            "fashion tv", "motowizja", "canal+ domo")
    }

    /** Genre key of this channel, or null when the table does not know it. */
    fun of(item: Item): String? {
        if (item.kind != Kind.LIVE) return null
        return MAP[LiveBundleLogic.baseName(item.title)]
    }
}
