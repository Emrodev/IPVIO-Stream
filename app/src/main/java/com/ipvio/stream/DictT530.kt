package com.ipvio.stream

// T-530: Play buttons per language (PlayLangLogic).
// Format: de ¦ en ¦ tr ¦ bs ¦ hr ¦ sr ¦ es ¦ fr ¦ it ¦ nl ¦ ar ¦ pl ¦ zh ¦ pt ¦ he ¦ uk.
// Written by the assistant; not yet checked by native speakers.

/** Registers the rows of DictT530. Called once at app start (see Lang.kt). */
fun loadT530Texts() {
    I18nCore.load(DictT530)
}

internal const val MORE_LANGUAGES = "Weitere Sprachen"

val DictT530 = """
Weitere Sprachen¦More languages¦Diğer diller¦Više jezika¦Više jezika¦Više jezika¦Más idiomas¦Autres langues¦Altre lingue¦Meer talen¦لغات أخرى¦Więcej języków¦更多语言¦Mais idiomas¦שפות נוספות¦Інші мови
"""
