package com.ipvio.stream

/**
 * T-276d: names of the smart collections and the texts of their settings. Every text is a German dictionary key (`DictT276.kt`),
 * translated where it is drawn. Pure data, covered by `SmartCatTextsTest`.
 */
object SmartCatTexts {
    /** Settings groups: heading, then collection key ([CollectionRules.GENERAL]) and name, in the order of the rules. */
    val GROUPS: List<Pair<String, List<Pair<String, String>>>> = listOf(
        "Horror" to listOf(
            "slasher" to "Slasher", "zombies" to "Zombies", "vampires" to "Vampire und Werwölfe", "ghosts" to "Spukhäuser und Geister",
            "possession" to "Besessenheit und Exorzismus", "foundfootage" to "Found Footage", "creatures" to "Monster-Horror",
            "horrorcomedy" to "Horrorkomödien", "scifihorror" to "Sci-Fi-Horror"
        ),
        "Krimi und Thriller" to listOf(
            "psychothriller" to "Psychothriller", "serialkiller" to "Serienkiller", "heist" to "Raubüberfälle", "mafia" to "Mafia und Gangster",
            "prison" to "Gefängnis", "spies" to "Spione", "hitmen" to "Auftragskiller", "courtroom" to "Gerichtsdramen", "filmnoir" to "Film noir"
        ),
        "Science-Fiction und Fantasy" to listOf(
            "timetravel" to "Zeitreisen und Zeitschleifen", "dystopia" to "Dystopien", "apocalypse" to "Nach der Apokalypse",
            "robots" to "Roboter und KI", "space" to "Weltraum", "aliens" to "Außerirdische", "cyberpunk" to "Cyberpunk und virtuelle Welten",
            "superheroes" to "Superhelden", "dragons" to "Drachen", "magic" to "Magie und Hexen", "fairytales" to "Märchen", "dinosaurs" to "Dinosaurier"
        ),
        "Action, Sport und Geschichte" to listOf(
            "martialarts" to "Kampfkunst", "carracing" to "Autorennen", "sport" to "Sportdramen", "ww2" to "Zweiter Weltkrieg",
            "vietnam" to "Vietnamkrieg", "ancientrome" to "Antikes Rom", "pirates" to "Piraten", "disaster" to "Katastrophen",
            "actioncomedy" to "Actionkomödien"
        ),
        "Wahre Geschichten und Verfilmungen" to listOf(
            "truestory" to "Nach wahren Begebenheiten", "biography" to "Biografien", "videogame" to "Videospiel-Verfilmungen",
            "youngadult" to "Jugendbuch-Verfilmungen"
        ),
        "Komödie und Gefühl" to listOf(
            "romcom" to "Romantische Komödien", "darkcomedy" to "Schwarze Komödien", "parody" to "Parodien", "highschool" to "Highschool",
            "comingofage" to "Erwachsenwerden", "roadtrip" to "Roadtrips", "christmas" to "Weihnachten", "musicals" to "Musicals",
            "dance" to "Tanz", "lgbtq" to "LGBTQ+"
        )
    )

    /** T-276f: the categories of the Anime hub ([CollectionRules.ANIME]); they are not part of the settings chips. */
    val ANIME: List<Pair<String, String>> = listOf(
        "a_shounen" to "Shounen", "a_seinen" to "Seinen", "a_isekai" to "Isekai", "a_mecha" to "Mecha", "a_shoujo" to "Shoujo",
        "a_slice" to "Slice of Life", "a_school" to "Schule", "a_movies" to "Anime-Filme", "a_action" to "Action und Abenteuer",
        "a_fantasy" to "Science-Fiction und Fantasy", "a_comedy" to "Komödie", "a_drama" to "Drama", "a_mystery" to "Mystery",
        "a_family" to "Familie"
    )

    private val NAMES: Map<String, String> = (GROUPS.flatMap { it.second } + ANIME).toMap()
    fun name(key: String): String = NAMES[key] ?: key

    const val TAB = "Smart-Kategorien"
    const val MAIN = "Smart-Kategorien verwenden"
    const val MAIN_DESC = "Eigene Kategorien wie Slasher, Raubüberfälle oder Zeitreisen aus deiner Playlist: bei Filmen und Serien, auf der Startseite und in der Ansicht „Kategorien“ unter „Auto-Genres“. Aus: Es wird nichts geladen."
    const val NO_KEY = "Smart-Kategorien brauchen einen TMDB-Schlüssel (Einstellungen > API-Schlüssel)."
    const val ASK_TITLE = "Listen von TMDB laden?"
    fun askText(requests: Int) = "Die App fragt TMDB mit deinem Schlüssel nach Titellisten, höchstens $requests Anfragen, danach etwa einmal im Monat. Deine Playlist wird nicht gesendet. Das Laden läuft im Hintergrund und pausiert, während etwas läuft."
    const val AGREE = "Zustimmen und laden"
    const val CANCEL = "Abbrechen"
    fun loading(ready: Int, all: Int) = "Listen werden geladen … $ready von $all"
    fun loaded(ready: Int, all: Int) = "$ready von $all Listen sind geladen."
    fun coverage(withId: Int, all: Int) = "$withId von $all Titeln deiner Playlist sind bei TMDB erkannt. Nur sie können in einer Kategorie stehen."
    const val UPDATE = "Jetzt aktualisieren"
    fun minHint(min: Int) = "Eine Kategorie erscheint, sobald mindestens $min passende Titel in deiner Playlist sind."
    const val HOME_BLOCK = "Sammlungen"
    const val HOME_BLOCK_SUB = "Smart-Kategorien, jeden Tag andere"

    const val ANIME_HUB = "Anime-Bereich"
    const val ANIME_HUB_DESC = "Ein eigener Menüpunkt „Anime“: nur Anime-Filme und -Serien aus deiner Playlist, mit eigenen Kategorien."
    const val ANIME_POPULAR = "Beliebte Anime"

    /** Texts that already have a row in an older dictionary. */
    val REUSED = setOf("Horror", CANCEL, UPDATE, "Komödie", "Drama", "Mystery", "Familie")
    /** Every text above (numbers as examples): each needs a translation (test). */
    fun all(): List<String> = GROUPS.map { it.first } + NAMES.values + listOf(
        TAB, MAIN, MAIN_DESC, NO_KEY, ASK_TITLE, askText(2450), AGREE, CANCEL, loading(3, 80), loaded(3, 80), coverage(5, 9), UPDATE, minHint(8), HOME_BLOCK, HOME_BLOCK_SUB, ANIME_HUB, ANIME_HUB_DESC, ANIME_POPULAR
    )
}
