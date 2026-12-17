package com.ipvio.stream

// T-321a: texts of the redone Sports Hub Live screen. Format as in DictT262h: main block de ¦ en ¦ tr ¦ bs ¦ hr ¦ sr ¦ es ¦ fr ¦ it, the other
// languages in their own blocks (German key ¦ text). Written by the assistant; not yet checked by native speakers. The German text is
// the translation key (CLAUDE.md section 5). The channel count reuses the keys "1 Sender" and "{#0} Sender" (DictT262f), "Kein Sender" (DictT262).

/** Registers the rows of T-321a and the columns for the other languages. Called once at app start (see Lang.kt). */
fun loadT321Texts() {
    I18nCore.load(DictT321)
    I18nCore.loadColumn(I18nCore.CODES.indexOf("nl"), DictT321Nl)
    I18nCore.loadColumn(I18nCore.CODES.indexOf("ar"), DictT321Ar)
    I18nCore.loadColumn(I18nCore.CODES.indexOf("pl"), DictT321Pl)
    I18nCore.loadColumn(I18nCore.CODES.indexOf("zh"), DictT321Zh)
    I18nCore.loadColumn(I18nCore.CODES.indexOf("pt"), DictT321Pt)
    I18nCore.loadColumn(I18nCore.CODES.indexOf("he"), DictT321He)
    I18nCore.loadColumn(I18nCore.CODES.indexOf("uk"), DictT321Uk)
}

val DictT321 = """
Live-Spiele¦Live games¦Canlı maçlar¦Utakmice uživo¦Utakmice uživo¦Утакмице уживо¦Partidos en vivo¦Matchs en direct¦Partite in diretta
OK: Sender starten¦OK: start channel¦OK: Kanalı başlat¦OK: pokreni kanal¦OK: pokreni kanal¦OK: покрени канал¦OK: iniciar canal¦OK : lancer la chaîne¦OK: avvia canale
Lang OK: Match Center¦Long OK: Match Center¦Uzun OK: Match Center¦Dugi OK: Match Center¦Dugi OK: Match Center¦Дуги OK: Match Center¦OK largo: Match Center¦OK long : Match Center¦OK lungo: Match Center
"""

val DictT321Nl = """
Live-Spiele¦Live wedstrijden
OK: Sender starten¦OK: zender starten
Lang OK: Match Center¦Lang OK: Match Center
"""

val DictT321Ar = """
Live-Spiele¦مباريات مباشرة
OK: Sender starten¦موافق: تشغيل القناة
Lang OK: Match Center¦موافق مطوّلاً: Match Center
"""

val DictT321Pl = """
Live-Spiele¦Mecze na żywo
OK: Sender starten¦OK: uruchom kanał
Lang OK: Match Center¦Długie OK: Match Center
"""

val DictT321Zh = """
Live-Spiele¦直播比赛
OK: Sender starten¦确定：播放频道
Lang OK: Match Center¦长按确定：Match Center
"""

val DictT321Pt = """
Live-Spiele¦Jogos ao vivo
OK: Sender starten¦OK: iniciar canal
Lang OK: Match Center¦OK longo: Match Center
"""

val DictT321He = """
Live-Spiele¦משחקים בשידור חי
OK: Sender starten¦אישור: הפעל ערוץ
Lang OK: Match Center¦אישור ארוך: Match Center
"""

val DictT321Uk = """
Live-Spiele¦Матчі наживо
OK: Sender starten¦OK: запустити канал
Lang OK: Match Center¦Довге OK: Match Center
"""
