package com.ipvio.stream

// T-747: the panel of the running games in the Live TV player.
// Format: de ¦ en ¦ tr ¦ bs ¦ hr ¦ sr ¦ es ¦ fr ¦ it ¦ nl ¦ ar ¦ pl ¦ zh ¦ pt ¦ he ¦ uk.
// Written by the assistant; not yet checked by native speakers.

/** Registers the rows of DictT747. Called once at app start (see Lang.kt). */
fun loadT747Texts() {
    I18nCore.load(DictT747)
}

val DictT747 = """
Laufende Spiele¦Running games¦Devam eden maçlar¦Utakmice u toku¦Utakmice u tijeku¦Утакмице у току¦Partidos en juego¦Matchs en cours¦Partite in corso¦Lopende wedstrijden¦المباريات الجارية¦Trwające mecze¦进行中的比赛¦Jogos a decorrer¦משחקים שמתקיימים כעת¦Поточні матчі
Gerade läuft kein Spiel¦No game is running right now¦Şu anda devam eden maç yok¦Trenutno nema utakmica u toku¦Trenutačno se ne igra nijedna utakmica¦Тренутно нема утакмица у току¦Ahora no hay ningún partido en juego¦Aucun match en cours pour le moment¦Al momento nessuna partita in corso¦Er is nu geen wedstrijd bezig¦لا توجد مباراة جارية الآن¦Teraz nie trwa żaden mecz¦当前没有进行中的比赛¦Nenhum jogo a decorrer neste momento¦אין כרגע משחק שמתקיים¦Зараз не триває жодного матчу
Kein laufendes Spiel auf deinen Sendern¦No running game on your channels¦Kanallarında devam eden maç yok¦Nijedna utakmica u toku nije na tvojim kanalima¦Nijedna utakmica u tijeku nije na tvojim kanalima¦Ниједна утакмица у току није на твојим каналима¦Ningún partido en juego en tus canales¦Aucun match en cours sur tes chaînes¦Nessuna partita in corso sui tuoi canali¦Geen lopende wedstrijd op je zenders¦لا توجد مباراة جارية على قنواتك¦Żaden trwający mecz nie leci na twoich kanałach¦你的频道上没有进行中的比赛¦Nenhum jogo a decorrer nos teus canais¦אין משחק שמתקיים כעת בערוצים שלך¦Жоден поточний матч не транслюється на твоїх каналах
Ergebnisse sind gerade nicht erreichbar¦Results are not available right now¦Sonuçlara şu anda ulaşılamıyor¦Rezultati trenutno nisu dostupni¦Rezultati trenutačno nisu dostupni¦Резултати тренутно нису доступни¦Los resultados no están disponibles ahora¦Les résultats sont indisponibles pour le moment¦I risultati non sono disponibili al momento¦Uitslagen zijn nu niet bereikbaar¦النتائج غير متاحة حاليًا¦Wyniki są teraz niedostępne¦暂时无法获取比分¦Os resultados não estão disponíveis neste momento¦התוצאות אינן זמינות כרגע¦Результати зараз недоступні
"""
