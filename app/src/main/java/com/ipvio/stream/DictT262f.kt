package com.ipvio.stream

// T-262f: texts of the Sports Hub Favorites and Channels tabs (and the T-262f reminder and "Hide results" rows). Format as in DictT247: main block
// de ¦ en ¦ tr ¦ bs ¦ hr ¦ sr ¦ es ¦ fr ¦ it, the other languages in their own blocks (German key ¦ text). Written by the assistant;
// not yet checked by native speakers. The German text is the translation key (CLAUDE.md section 5).

/** Registers the rows of T-262f and the columns for the other languages. Called once at app start (see Lang.kt). */
fun loadT262fTexts() {
    I18nCore.load(DictT262f)
    I18nCore.loadColumn(I18nCore.CODES.indexOf("nl"), DictT262fNl)
    I18nCore.loadColumn(I18nCore.CODES.indexOf("ar"), DictT262fAr)
    I18nCore.loadColumn(I18nCore.CODES.indexOf("pl"), DictT262fPl)
    I18nCore.loadColumn(I18nCore.CODES.indexOf("zh"), DictT262fZh)
    I18nCore.loadColumn(I18nCore.CODES.indexOf("pt"), DictT262fPt)
    I18nCore.loadColumn(I18nCore.CODES.indexOf("he"), DictT262fHe)
    I18nCore.loadColumn(I18nCore.CODES.indexOf("uk"), DictT262fUk)
}

val DictT262f = """
Nächste Spiele deiner Teams und Ligen¦Next games of your teams and leagues¦Takımlarının ve liglerinin sonraki maçları¦Sljedeće utakmice tvojih timova i liga¦Sljedeće utakmice tvojih momčadi i liga¦Следеће утакмице твојих тимова и лига¦Próximos partidos de tus equipos y ligas¦Prochains matchs de tes équipes et ligues¦Prossime partite delle tue squadre e dei tuoi campionati
Sportsender jetzt¦Sports channels now¦Şu an spor kanalları¦Sportski kanali sada¦Sportski kanali sada¦Спортски канали сада¦Canales deportivos ahora¦Chaînes de sport en ce moment¦Canali sportivi ora
Alle Sportsender¦All sports channels¦Tüm spor kanalları¦Svi sportski kanali¦Svi sportski kanali¦Сви спортски канали¦Todos los canales deportivos¦Toutes les chaînes de sport¦Tutti i canali sportivi
Kommende Sendungen¦Upcoming broadcasts¦Yaklaşan yayınlar¦Nadolazeći prijenosi¦Nadolazeći prijenosi¦Предстојећи преноси¦Próximas emisiones¦Prochaines diffusions¦Prossime trasmissioni
1 Sender¦1 channel¦1 kanal¦1 kanal¦1 kanal¦1 канал¦1 canal¦1 chaîne¦1 canale
{#0} Sender¦{#0} channels¦{#0} kanal¦{#0} kanala¦{#0} kanala¦{#0} канала¦{#0} canales¦{#0} chaînes¦{#0} canali
gegen¦vs¦vs.¦protiv¦protiv¦против¦contra¦contre¦contro
bei¦at¦deplasman:¦kod¦kod¦код¦en casa de¦chez¦a
Keine Teams für diese Sportart¦No teams for this sport¦Bu spor için takım yok¦Nema timova za ovaj sport¦Nema momčadi za ovaj sport¦Нема тимова за овај спорт¦No hay equipos de este deporte¦Aucune équipe pour ce sport¦Nessuna squadra per questo sport
"""

val DictT262fNl = """
Nächste Spiele deiner Teams und Ligen¦Volgende wedstrijden van je teams en competities
Sportsender jetzt¦Sportzenders nu
Alle Sportsender¦Alle sportzenders
Kommende Sendungen¦Komende uitzendingen
1 Sender¦1 zender
{#0} Sender¦{#0} zenders
gegen¦tegen
bei¦bij
Keine Teams für diese Sportart¦Geen teams voor deze sport
"""

val DictT262fAr = """
Nächste Spiele deiner Teams und Ligen¦المباريات القادمة لفرقك ودورياتك
Sportsender jetzt¦القنوات الرياضية الآن
Alle Sportsender¦كل القنوات الرياضية
Kommende Sendungen¦البث القادم
1 Sender¦قناة واحدة
{#0} Sender¦{#0} قنوات
gegen¦ضد
bei¦عند
Keine Teams für diese Sportart¦لا توجد فرق لهذه الرياضة
"""

val DictT262fPl = """
Nächste Spiele deiner Teams und Ligen¦Następne mecze twoich drużyn i lig
Sportsender jetzt¦Kanały sportowe teraz
Alle Sportsender¦Wszystkie kanały sportowe
Kommende Sendungen¦Nadchodzące transmisje
1 Sender¦1 kanał
{#0} Sender¦{#0} kanały
gegen¦z
bei¦u
Keine Teams für diese Sportart¦Brak drużyn dla tej dyscypliny
"""

val DictT262fZh = """
Nächste Spiele deiner Teams und Ligen¦你的球队和联赛的下一场比赛
Sportsender jetzt¦当前体育频道
Alle Sportsender¦所有体育频道
Kommende Sendungen¦即将播出
1 Sender¦1 个频道
{#0} Sender¦{#0} 个频道
gegen¦对
bei¦客场
Keine Teams für diese Sportart¦此运动没有球队
"""

val DictT262fPt = """
Nächste Spiele deiner Teams und Ligen¦Próximos jogos dos seus times e ligas
Sportsender jetzt¦Canais esportivos agora
Alle Sportsender¦Todos os canais esportivos
Kommende Sendungen¦Próximas transmissões
1 Sender¦1 canal
{#0} Sender¦{#0} canais
gegen¦contra
bei¦na casa do
Keine Teams für diese Sportart¦Nenhum time para este esporte
"""

val DictT262fHe = """
Nächste Spiele deiner Teams und Ligen¦המשחקים הבאים של הקבוצות והליגות שלך
Sportsender jetzt¦ערוצי ספורט עכשיו
Alle Sportsender¦כל ערוצי הספורט
Kommende Sendungen¦שידורים קרובים
1 Sender¦ערוץ אחד
{#0} Sender¦{#0} ערוצים
gegen¦נגד
bei¦אצל
Keine Teams für diese Sportart¦אין קבוצות לענף זה
"""

val DictT262fUk = """
Nächste Spiele deiner Teams und Ligen¦Наступні матчі твоїх команд і ліг
Sportsender jetzt¦Спортивні канали зараз
Alle Sportsender¦Усі спортивні канали
Kommende Sendungen¦Найближчі трансляції
1 Sender¦1 канал
{#0} Sender¦{#0} каналів
gegen¦проти
bei¦у
Keine Teams für diese Sportart¦Немає команд для цього виду спорту
"""
