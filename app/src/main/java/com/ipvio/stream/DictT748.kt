package com.ipvio.stream

// T-748: knockout rounds of a competition.
// Format: de ¦ en ¦ tr ¦ bs ¦ hr ¦ sr ¦ es ¦ fr ¦ it ¦ nl ¦ ar ¦ pl ¦ zh ¦ pt ¦ he ¦ uk.
// Written by the assistant; not yet checked by native speakers.

/** Registers the rows of DictT748. Called once at app start (see Lang.kt). */
fun loadT748Texts() {
    I18nCore.load(DictT748)
}

val DictT748 = """
K.-o.-Runden¦Knockout¦Eleme turları¦Nokaut faza¦Nokaut faza¦Нокаут фаза¦Eliminatorias¦Phase finale¦Fase a eliminazione¦Knock-out¦الأدوار الإقصائية¦Faza pucharowa¦淘汰赛¦Eliminatórias¦שלבי הנוק־אאוט¦Плей-оф
K.-o.-Playoffs¦Knockout playoffs¦Eleme play-off’u¦Doigravanje za nokaut fazu¦Doigravanje za nokaut fazu¦Плеј-оф за нокаут фазу¦Play-off de eliminatorias¦Barrages¦Spareggi¦Tussenronde¦ملحق الأدوار الإقصائية¦Baraże¦淘汰赛附加赛¦Play-off das eliminatórias¦פלייאוף לנוק־אאוט¦Стикові матчі
2. Runde¦Second round¦2. tur¦2. kolo¦2. kolo¦2. коло¦Segunda ronda¦2e tour¦Secondo turno¦Tweede ronde¦الدور الثاني¦2. runda¦第二轮¦2.ª eliminatória¦סיבוב שני¦2-й раунд
3. Runde¦Third round¦3. tur¦3. kolo¦3. kolo¦3. коло¦Tercera ronda¦3e tour¦Terzo turno¦Derde ronde¦الدور الثالث¦3. runda¦第三轮¦3.ª eliminatória¦סיבוב שלישי¦3-й раунд
4. Runde¦Fourth round¦4. tur¦4. kolo¦4. kolo¦4. коло¦Cuarta ronda¦4e tour¦Quarto turno¦Vierde ronde¦الدور الرابع¦4. runda¦第四轮¦4.ª eliminatória¦סיבוב רביעי¦4-й раунд
5. Runde¦Fifth round¦5. tur¦5. kolo¦5. kolo¦5. коло¦Quinta ronda¦5e tour¦Quinto turno¦Vijfde ronde¦الدور الخامس¦5. runda¦第五轮¦5.ª eliminatória¦סיבוב חמישי¦5-й раунд
Sechzehntelfinale¦Round of 32¦Son 32¦Šesnaestina finala¦Šesnaestina finala¦Шеснаестина финала¦Dieciseisavos de final¦Seizièmes de finale¦Sedicesimi di finale¦Zestiende finales¦دور الـ32¦1/16 finału¦32强赛¦16 avos de final¦שלב 32 האחרונות¦1/16 фіналу
Achtelfinale¦Round of 16¦Son 16¦Osmina finala¦Osmina finala¦Осмина финала¦Octavos de final¦Huitièmes de finale¦Ottavi di finale¦Achtste finales¦دور الـ16¦1/8 finału¦16强赛¦Oitavos de final¦שמינית הגמר¦1/8 фіналу
Viertelfinale¦Quarter-finals¦Çeyrek final¦Četvrtfinale¦Četvrtfinale¦Четвртфинале¦Cuartos de final¦Quarts de finale¦Quarti di finale¦Kwartfinales¦ربع النهائي¦Ćwierćfinały¦四分之一决赛¦Quartos de final¦רבע הגמר¦Чвертьфінали
Halbfinale¦Semi-finals¦Yarı final¦Polufinale¦Polufinale¦Полуфинале¦Semifinales¦Demi-finales¦Semifinali¦Halve finales¦نصف النهائي¦Półfinały¦半决赛¦Meias-finais¦חצי הגמר¦Півфінали
Spiel um Platz 3¦Third-place match¦Üçüncülük maçı¦Utakmica za 3. mjesto¦Utakmica za 3. mjesto¦Утакмица за 3. место¦Partido por el tercer puesto¦Match pour la 3e place¦Finale per il 3° posto¦Wedstrijd om de derde plaats¦مباراة المركز الثالث¦Mecz o 3. miejsce¦三四名决赛¦Jogo do 3.º lugar¦המשחק על המקום השלישי¦Матч за 3-тє місце
Finale¦Final¦Final¦Finale¦Finale¦Финале¦Final¦Finale¦Finale¦Finale¦النهائي¦Finał¦决赛¦Final¦הגמר¦Фінал
Elfmeterschießen¦Penalties¦Penaltılar¦Penali¦Penali¦Пенали¦Penaltis¦Tirs au but¦Rigori¦Strafschoppen¦ركلات الترجيح¦Rzuty karne¦点球大战¦Penáltis¦בעיטות עונשין¦Пенальті
Ergebnisse sind verborgen. Die Paarungen späterer Runden zeigen trotzdem, wer weitergekommen ist.¦Results are hidden. The pairs of later rounds still show who went through.¦Sonuçlar gizli. Sonraki turların eşleşmeleri yine de kimin tur atladığını gösterir.¦Rezultati su skriveni. Parovi kasnijih rundi ipak otkrivaju ko je prošao dalje.¦Rezultati su skriveni. Parovi kasnijih rundi ipak otkrivaju tko je prošao dalje.¦Резултати су сакривени. Парови каснијих рунди ипак откривају ко је прошао даље.¦Los resultados están ocultos. Los cruces de las rondas posteriores muestran aun así quién ha pasado.¦Les résultats sont masqués. Les affiches des tours suivants montrent tout de même qui s’est qualifié.¦I risultati sono nascosti. Gli accoppiamenti dei turni successivi mostrano comunque chi è passato.¦Uitslagen zijn verborgen. De duels van latere rondes laten toch zien wie doorging.¦النتائج مخفية. مع ذلك تُظهر مواجهات الأدوار التالية من تأهل.¦Wyniki są ukryte. Pary późniejszych rund i tak pokazują, kto awansował.¦比分已隐藏。后续轮次的对阵仍会显示谁已晋级。¦Os resultados estão ocultos. Os jogos das eliminatórias seguintes mostram mesmo assim quem passou.¦התוצאות מוסתרות. הזיווגים בשלבים הבאים עדיין מראים מי העפיל.¦Результати приховано. Пари наступних раундів усе одно показують, хто пройшов далі.
Die Runde konnte nicht vollständig geladen werden.¦The round could not be loaded completely.¦Tur tamamen yüklenemedi.¦Runda se nije mogla potpuno učitati.¦Runda se nije mogla potpuno učitati.¦Рунда није могла потпуно да се учита.¦La ronda no se ha podido cargar por completo.¦Le tour n’a pas pu être chargé entièrement.¦Non è stato possibile caricare tutto il turno.¦De ronde kon niet volledig worden geladen.¦تعذّر تحميل الدور بالكامل.¦Nie udało się w pełni wczytać rundy.¦无法完整加载该轮次。¦Não foi possível carregar a eliminatória por completo.¦לא ניתן היה לטעון את השלב במלואו.¦Не вдалося повністю завантажити раунд.
Noch nicht ausgelost¦Not drawn yet¦Kura henüz çekilmedi¦Žrijeb još nije obavljen¦Ždrijeb još nije obavljen¦Жреб још није обављен¦Aún sin sorteo¦Pas encore tiré au sort¦Non ancora sorteggiato¦Nog niet geloot¦لم تُجرَ القرعة بعد¦Jeszcze nie rozlosowano¦尚未抽签¦Ainda não sorteado¦ההגרלה טרם נערכה¦Жеребкування ще не відбулося
Keine Spiele zu dieser Runde¦No games for this round¦Bu tur için maç yok¦Nema utakmica za ovu rundu¦Nema utakmica za ovu rundu¦Нема утакмица за ову рунду¦No hay partidos de esta ronda¦Aucun match pour ce tour¦Nessuna partita per questo turno¦Geen wedstrijden voor deze ronde¦لا توجد مباريات في هذا الدور¦Brak meczów tej rundy¦本轮没有比赛¦Sem jogos nesta eliminatória¦אין משחקים בשלב זה¦Немає матчів цього раунду
ESPN nennt für diese Runde keine Spiele.¦ESPN lists no games for this round.¦ESPN bu tur için maç bildirmiyor.¦ESPN ne navodi utakmice za ovu rundu.¦ESPN ne navodi utakmice za ovu rundu.¦ESPN не наводи утакмице за ову рунду.¦ESPN no indica partidos para esta ronda.¦ESPN n’indique aucun match pour ce tour.¦ESPN non indica partite per questo turno.¦ESPN noemt geen wedstrijden voor deze ronde.¦لا تذكر ESPN مباريات لهذا الدور.¦ESPN nie podaje meczów tej rundy.¦ESPN 未列出本轮比赛。¦A ESPN não indica jogos para esta eliminatória.¦ESPN לא מציינת משחקים לשלב זה.¦ESPN не називає матчів цього раунду.
"""
