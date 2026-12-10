package com.ipvio.stream

// T-179 (issue #284): the two labels of the playback options button on the movie and series detail page. Format as in DictUi: de ¦ en ¦ tr ¦ bs ¦ hr ¦ sr ¦ es ¦ fr ¦ it.
// Written by the assistant; not yet checked by native speakers (queue D3 / maintainer review).

/** Registers the rows of T-179 and the columns for the other languages. Called once at app start (see Lang.kt). */
fun loadT179Texts() {
    I18nCore.load(DictT179)
    I18nCore.loadColumn(I18nCore.CODES.indexOf("nl"), DictT179Nl)
    I18nCore.loadColumn(I18nCore.CODES.indexOf("ar"), DictT179Ar)
    I18nCore.loadColumn(I18nCore.CODES.indexOf("pl"), DictT179Pl)
    I18nCore.loadColumn(I18nCore.CODES.indexOf("zh"), DictT179Zh)
    I18nCore.loadColumn(I18nCore.CODES.indexOf("pt"), DictT179Pt)
    I18nCore.loadColumn(I18nCore.CODES.indexOf("he"), DictT179He)
}

val DictT179 = """
Wiedergabe-Optionen¦Playback options¦Oynatma seçenekleri¦Opcije reprodukcije¦Opcije reprodukcije¦Opcije reprodukcije¦Opciones de reproducción¦Options de lecture¦Opzioni di riproduzione
Optionen ausblenden¦Hide options¦Seçenekleri gizle¦Sakrij opcije¦Sakrij opcije¦Sakrij opcije¦Ocultar opciones¦Masquer les options¦Nascondi le opzioni
"""

val DictT179Nl = """
Wiedergabe-Optionen¦Weergaveopties
Optionen ausblenden¦Opties verbergen
"""

val DictT179Ar = """
Wiedergabe-Optionen¦خيارات التشغيل
Optionen ausblenden¦إخفاء الخيارات
"""

val DictT179Pl = """
Wiedergabe-Optionen¦Opcje odtwarzania
Optionen ausblenden¦Ukryj opcje
"""

val DictT179Zh = """
Wiedergabe-Optionen¦播放选项
Optionen ausblenden¦隐藏选项
"""

val DictT179Pt = """
Wiedergabe-Optionen¦Opções de reprodução
Optionen ausblenden¦Ocultar opções
"""

val DictT179He = """
Wiedergabe-Optionen¦אפשרויות ניגון
Optionen ausblenden¦הסתר אפשרויות
"""
