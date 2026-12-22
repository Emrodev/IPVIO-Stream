package com.ipvio.stream

// T-382: label of a series in the search and note of the entries that cannot be hidden in Settings > Menu.
// Format: de ¦ en ¦ tr ¦ bs ¦ hr ¦ sr ¦ es ¦ fr ¦ it ¦ nl ¦ ar ¦ pl ¦ zh ¦ pt ¦ he ¦ uk.
// Written by the assistant; not yet checked by native speakers.

/** Registers the rows of DictT382. Called once at app start (see Lang.kt). */
fun loadT382Texts() {
    I18nCore.load(DictT382)
}

val DictT382 = """
TV-Serie¦Series¦Dizi¦Serija¦Serija¦Serija¦Serie¦Série¦Serie TV¦Serie¦مسلسل¦Serial¦剧集¦Série¦סדרה¦Серіал
Immer sichtbar¦Always shown¦Her zaman görünür¦Uvijek vidljivo¦Uvijek vidljivo¦Uvek vidljivo¦Siempre visible¦Toujours visible¦Sempre visibile¦Altijd zichtbaar¦ظاهر دائمًا¦Zawsze widoczne¦始终显示¦Sempre visível¦מוצג תמיד¦Завжди видно
"""
