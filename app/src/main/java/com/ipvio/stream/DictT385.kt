package com.ipvio.stream

// T-385: the slow title index of a Stalker portal in Settings > Playlists and Settings > Diagnostics (CatalogIndexLogic).
// Format: de ¦ en ¦ tr ¦ bs ¦ hr ¦ sr ¦ es ¦ fr ¦ it ¦ nl ¦ ar ¦ pl ¦ zh ¦ pt ¦ he ¦ uk.
// Written by the assistant; not yet checked by native speakers.

/** Registers the rows of DictT385. Called once at app start (see Lang.kt). */
fun loadT385Texts() {
    I18nCore.load(DictT385)
}

val DictT385 = """
Titelindex: {0}/{1} Seiten · noch {2}¦Title index: {0}/{1} pages · {2} left¦Başlık dizini: {0}/{1} sayfa · {2} kaldı¦Indeks naslova: {0}/{1} stranica · još {2}¦Indeks naslova: {0}/{1} stranica · još {2}¦Indeks naslova: {0}/{1} stranica · još {2}¦Índice de títulos: {0}/{1} páginas · quedan {2}¦Index des titres : {0}/{1} pages · encore {2}¦Indice dei titoli: {0}/{1} pagine · ancora {2}¦Titelindex: {0}/{1} pagina's · nog {2}¦فهرس العناوين: {0}/{1} صفحة · متبقٍ {2}¦Indeks tytułów: {0}/{1} stron · zostało {2}¦标题索引：{0}/{1} 页 · 剩余 {2}¦Índice de títulos: {0}/{1} páginas · faltam {2}¦אינדקס כותרים: {0}/{1} עמודים · נותרו {2}¦Індекс назв: {0}/{1} сторінок · ще {2}
Titelindex: {0} Titel, vollständig¦Title index: {0} titles, complete¦Başlık dizini: {0} başlık, tamamlandı¦Indeks naslova: {0} naslova, potpun¦Indeks naslova: {0} naslova, potpun¦Indeks naslova: {0} naslova, potpun¦Índice de títulos: {0} títulos, completo¦Index des titres : {0} titres, complet¦Indice dei titoli: {0} titoli, completo¦Titelindex: {0} titels, volledig¦فهرس العناوين: {0} عنوان، مكتمل¦Indeks tytułów: {0} tytułów, kompletny¦标题索引：{0} 个标题，已完成¦Índice de títulos: {0} títulos, completo¦אינדקס כותרים: {0} כותרים, מלא¦Індекс назв: {0} назв, повний
Titelindex pausiert¦Title index paused¦Başlık dizini duraklatıldı¦Indeks naslova pauziran¦Indeks naslova pauziran¦Indeks naslova pauziran¦Índice de títulos en pausa¦Index des titres en pause¦Indice dei titoli in pausa¦Titelindex gepauzeerd¦فهرس العناوين متوقف مؤقتًا¦Indeks tytułów wstrzymany¦标题索引已暂停¦Índice de títulos em pausa¦אינדקס כותרים מושהה¦Індекс назв призупинено
Titelindex¦Title index¦Başlık dizini¦Indeks naslova¦Indeks naslova¦Indeks naslova¦Índice de títulos¦Index des titres¦Indice dei titoli¦Titelindex¦فهرس العناوين¦Indeks tytułów¦标题索引¦Índice de títulos¦אינדקס כותרים¦Індекс назв
"""
