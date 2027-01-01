package com.ipvio.stream

// T-771: sorting and filtering Films and Series by the rating of one platform.
// Format: de ¦ en ¦ tr ¦ bs ¦ hr ¦ sr ¦ es ¦ fr ¦ it ¦ nl ¦ ar ¦ pl ¦ zh ¦ pt ¦ he ¦ uk.
// Written by the assistant; not yet checked by native speakers.

/** Name of the filter tile and its first choice (the mixed rating as before). */
internal const val RATING_FROM = "Wertung von"
internal const val RATING_AUTO = "Automatisch"

/** How much of the list has a rating of the platform, and what the loading of the rest does. */
internal fun ratingCoverText(rated: Int, all: Int, state: PlatformRatings.State): String {
    val count = "$rated von $all Titeln mit Wertung"
    return when (state) {
        PlatformRatings.State.IDLE -> count
        PlatformRatings.State.LOADING -> "$count · Lade …"
        PlatformRatings.State.DAY_LIMIT -> "$count · Tageslimit erreicht"
        PlatformRatings.State.FAILED -> "$count · Keine Verbindung zum Server."
    }
}

/** Registers the rows of DictT771. Called once at app start (see Lang.kt). */
fun loadT771Texts() {
    I18nCore.load(DictT771)
}

val DictT771 = """
Wertung von¦Rating from¦Puan kaynağı¦Ocjena sa¦Ocjena sa¦Оцена са¦Valoración de¦Note de¦Voto di¦Beoordeling van¦التقييم من¦Ocena z¦评分来源¦Avaliação de¦דירוג מתוך¦Оцінка з
{#0} von {#1} Titeln mit Wertung¦{#0} of {#1} titles with a rating¦{#1} yapımdan {#0} tanesinin puanı var¦{#0} od {#1} naslova ima ocjenu¦{#0} od {#1} naslova ima ocjenu¦{#0} од {#1} наслова има оцену¦{#0} de {#1} títulos con valoración¦{#0} titres sur {#1} avec une note¦{#0} titoli su {#1} con un voto¦{#0} van {#1} titels met een beoordeling¦{#0} من {#1} عنوان لها تقييم¦{#0} z {#1} tytułów ma ocenę¦{#1} 部影片中 {#0} 部有评分¦{#0} de {#1} títulos com avaliação¦ל־{#0} מתוך {#1} כותרים יש דירוג¦{#0} з {#1} назв мають оцінку
"""
