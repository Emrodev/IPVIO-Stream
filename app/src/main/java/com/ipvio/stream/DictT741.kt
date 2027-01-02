package com.ipvio.stream

// T-741: a filter in a portal category that still searches titles not loaded yet.
// Format: de ¦ en ¦ tr ¦ bs ¦ hr ¦ sr ¦ es ¦ fr ¦ it ¦ nl ¦ ar ¦ pl ¦ zh ¦ pt ¦ he ¦ uk.
// Written by the assistant; not yet checked by native speakers.

internal const val MORE_SEARCHING = "Weitere Titel werden durchsucht …"
internal const val MORE_NONE_YET = "Bisher keine Treffer"
internal const val MORE_GO_ON = "Weiter suchen"

/** Titles the filter has seen and titles of the category according to the portal ([total] null = it does not say). */
internal fun moreCount(loaded: Int, total: Int?) =
    if (total == null) "$loaded Titel durchsucht" else "${minOf(loaded, total)} von $total Titeln durchsucht"

/** Registers the rows of DictT741. Called once at app start (see Lang.kt). */
fun loadT741Texts() {
    I18nCore.load(DictT741)
}

val DictT741 = """
Weitere Titel werden durchsucht …¦Searching more titles …¦Diğer yapımlar aranıyor …¦Pretražuju se ostali naslovi …¦Pretražuju se ostali naslovi …¦Претражују се остали наслови …¦Buscando en más títulos …¦Recherche dans d’autres titres …¦Ricerca in altri titoli …¦Meer titels worden doorzocht …¦جارٍ البحث في مزيد من العناوين …¦Przeszukiwanie kolejnych tytułów …¦正在搜索更多影片 …¦A procurar em mais títulos …¦מחפש בכותרים נוספים …¦Пошук серед інших назв …
Bisher keine Treffer¦No results so far¦Şimdiye kadar sonuç yok¦Zasad nema rezultata¦Zasad nema rezultata¦Засад нема резултата¦Sin resultados por ahora¦Aucun résultat pour l’instant¦Finora nessun risultato¦Nog geen resultaten¦لا توجد نتائج حتى الآن¦Na razie brak wyników¦暂无结果¦Ainda sem resultados¦אין תוצאות עד כה¦Поки що немає результатів
Weiter suchen¦Keep searching¦Aramaya devam et¦Nastavi pretragu¦Nastavi pretraživanje¦Настави претрагу¦Seguir buscando¦Continuer la recherche¦Continua la ricerca¦Verder zoeken¦متابعة البحث¦Szukaj dalej¦继续搜索¦Continuar a procurar¦המשך לחפש¦Шукати далі
{#0} Titel durchsucht¦{#0} titles searched¦{#0} yapım arandı¦Pretraženo naslova: {#0}¦Pretraženo naslova: {#0}¦Претражено наслова: {#0}¦{#0} títulos revisados¦{#0} titres parcourus¦{#0} titoli esaminati¦{#0} titels doorzocht¦تم البحث في {#0} عنوان¦Przeszukane tytuły: {#0}¦已搜索 {#0} 部影片¦{#0} títulos pesquisados¦נבדקו {#0} כותרים¦Переглянуто назв: {#0}
{#0} von {#1} Titeln durchsucht¦{#0} of {#1} titles searched¦{#1} yapımdan {#0} tanesi arandı¦Pretraženo {#0} od {#1} naslova¦Pretraženo {#0} od {#1} naslova¦Претражено {#0} од {#1} наслова¦{#0} de {#1} títulos revisados¦{#0} titres sur {#1} parcourus¦{#0} titoli su {#1} esaminati¦{#0} van {#1} titels doorzocht¦تم البحث في {#0} من {#1} عنوان¦Przeszukano {#0} z {#1} tytułów¦已搜索 {#0} / {#1} 部影片¦{#0} de {#1} títulos pesquisados¦נבדקו {#0} מתוך {#1} כותרים¦Переглянуто {#0} з {#1} назв
"""
