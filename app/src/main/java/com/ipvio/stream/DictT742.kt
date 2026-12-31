package com.ipvio.stream

// T-742: "Hide results" on the game page: the key that shows one result, and the description of the switch.
// Format: de ¦ en ¦ tr ¦ bs ¦ hr ¦ sr ¦ es ¦ fr ¦ it ¦ nl ¦ ar ¦ pl ¦ zh ¦ pt ¦ he ¦ uk.
// Written by the assistant; not yet checked by native speakers.

internal const val RESULT_SHOW = "Ergebnis zeigen"
internal const val RESULTS_HIDE_HINT = "Zeigt – : – statt der Ergebnisse beendeter Spiele. Schlagzeilen unter Nachrichten können sie trotzdem nennen"

/** Registers the rows of DictT742. Called once at app start (see Lang.kt). */
fun loadT742Texts() {
    I18nCore.load(DictT742)
}

val DictT742 = """
Ergebnis zeigen¦Show result¦Sonucu göster¦Prikaži rezultat¦Prikaži rezultat¦Прикажи резултат¦Mostrar resultado¦Afficher le score¦Mostra risultato¦Uitslag tonen¦عرض النتيجة¦Pokaż wynik¦显示比分¦Mostrar resultado¦הצג תוצאה¦Показати результат
Zeigt – : – statt der Ergebnisse beendeter Spiele. Schlagzeilen unter Nachrichten können sie trotzdem nennen¦Shows – : – instead of the scores of finished games. Headlines under News can still name them¦Biten maçların skorları yerine – : – gösterir. Haberler altındaki başlıklar yine de sonucu söyleyebilir¦Prikazuje – : – umjesto rezultata završenih utakmica. Naslovi pod Vijesti ipak ih mogu otkriti¦Prikazuje – : – umjesto rezultata završenih utakmica. Naslovi pod Vijesti ipak ih mogu otkriti¦Приказује – : – уместо резултата завршених утакмица. Наслови под Вести ипак их могу открити¦Muestra – : – en lugar del resultado de los partidos terminados. Los titulares de Noticias pueden mencionarlo igualmente¦Affiche – : – au lieu du score des matchs terminés. Les titres sous Actualités peuvent tout de même le révéler¦Mostra – : – al posto del risultato delle partite finite. I titoli in Notizie possono comunque rivelarlo¦Toont – : – in plaats van de uitslag van afgelopen wedstrijden. Koppen onder Nieuws kunnen die toch noemen¦يعرض – : – بدل نتائج المباريات المنتهية. قد تذكرها العناوين ضمن أخبار رغم ذلك¦Pokazuje – : – zamiast wyników zakończonych meczów. Nagłówki w sekcji Wiadomości mogą je mimo to zdradzić¦已结束的比赛显示 – : – 而不是比分。“新闻”中的标题仍可能提到比分¦Mostra – : – em vez do resultado dos jogos encerrados. As manchetes em Notícias ainda podem revelá-lo¦מציג – : – במקום תוצאות של משחקים שהסתיימו. כותרות תחת חדשות עדיין עשויות לציין אותן¦Показує – : – замість результатів завершених матчів. Заголовки в розділі «Новини» все одно можуть їх назвати
"""
