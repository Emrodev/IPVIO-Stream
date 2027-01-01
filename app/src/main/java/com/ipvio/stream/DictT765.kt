package com.ipvio.stream

// T-765: the search inside a Movies or Series list.
// Format: de ¦ en ¦ tr ¦ bs ¦ hr ¦ sr ¦ es ¦ fr ¦ it ¦ nl ¦ ar ¦ pl ¦ zh ¦ pt ¦ he ¦ uk.
// Written by the assistant; not yet checked by native speakers.

/** Key, window title and field hint of the search; the translations are in DictT688. */
internal const val BROWSE_SEARCH = "Titel suchen"
internal const val BROWSE_SEARCH_NONE = "Kein Titel in dieser Liste passt zur Suche."

/** Registers the rows of DictT765. Called once at app start (see Lang.kt). */
fun loadT765Texts() {
    I18nCore.load(DictT765)
}

val DictT765 = """
Kein Titel in dieser Liste passt zur Suche.¦No title in this list matches the search.¦Bu listede aramayla eşleşen başlık yok.¦Nijedan naslov na ovoj listi ne odgovara pretrazi.¦Nijedan naslov na ovom popisu ne odgovara pretrazi.¦Ниједан наслов на овој листи не одговара претрази.¦Ningún título de esta lista coincide con la búsqueda.¦Aucun titre de cette liste ne correspond à la recherche.¦Nessun titolo di questo elenco corrisponde alla ricerca.¦Geen titel in deze lijst komt overeen met de zoekopdracht.¦لا يوجد عنوان في هذه القائمة يطابق البحث.¦Żaden tytuł na tej liście nie pasuje do wyszukiwania.¦此列表中没有与搜索匹配的标题。¦Nenhum título desta lista corresponde à busca.¦אין בכותרים ברשימה זו התאמה לחיפוש.¦Жодна назва в цьому списку не відповідає пошуку.
"""
