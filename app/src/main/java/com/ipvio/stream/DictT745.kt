package com.ipvio.stream

// T-745: "Exciting now", the part of the Sports Hub overview with close games in their final phase.
// Format: de ¦ en ¦ tr ¦ bs ¦ hr ¦ sr ¦ es ¦ fr ¦ it ¦ nl ¦ ar ¦ pl ¦ zh ¦ pt ¦ he ¦ uk.
// Written by the assistant; not yet checked by native speakers.

internal const val SPORT_EXCITING = "Jetzt spannend"
/** Explanation of its row in "Customize Sports Hub". */
internal const val SPORT_EXCITING_HINT = "Knappe Spiele in der Schlussphase, noch nicht für jede Sportart. Sie stehen auch unter „Läuft jetzt“. Ist „Ergebnisse verbergen“ an, bleibt der Abschnitt weg."

/** Registers the rows of DictT745. Called once at app start (see Lang.kt). */
fun loadT745Texts() {
    I18nCore.load(DictT745)
}

val DictT745 = """
Jetzt spannend¦Exciting now¦Şimdi heyecanlı¦Sada napeto¦Sada napeto¦Сада напето¦Emoción ahora¦Suspense en cours¦Ora avvincenti¦Nu spannend¦مباريات مثيرة الآن¦Teraz emocje¦激战正酣¦Emoção agora¦מותח עכשיו¦Зараз напружено
Knappe Spiele in der Schlussphase, noch nicht für jede Sportart. Sie stehen auch unter „Läuft jetzt“. Ist „Ergebnisse verbergen“ an, bleibt der Abschnitt weg.¦Close games in their final phase, not for every sport yet. They are also listed under “On now”. With “Hide results” on, this section is not shown.¦Son bölümünde başa baş giden maçlar, henüz her spor için değil. “Şimdi yayında” altında da yer alırlar. “Sonuçları gizle” açıkken bu bölüm gösterilmez.¦Neizvjesne utakmice u završnici, još ne za svaki sport. Nalaze se i pod „Sada na programu“. Kad je uključeno „Sakrij rezultate“, ovaj odjeljak se ne prikazuje.¦Neizvjesne utakmice u završnici, još ne za svaki sport. Nalaze se i pod „Sada na programu“. Kad je uključeno „Sakrij rezultate“, ovaj se odjeljak ne prikazuje.¦Неизвесне утакмице у завршници, још не за сваки спорт. Налазе се и под „Sada na programu“. Када је укључено „Сакриј резултате“, овај одељак се не приказује.¦Partidos igualados en su tramo final, todavía no para todos los deportes. También aparecen en «En emisión». Con «Ocultar resultados» activado, esta sección no se muestra.¦Matchs serrés en fin de partie, pas encore pour tous les sports. Ils figurent aussi sous « En cours ». Si « Masquer les résultats » est activé, cette section n’est pas affichée.¦Partite equilibrate nella fase finale, non ancora per ogni sport. Compaiono anche in “In onda ora”. Con “Nascondi i risultati” attivo, questa sezione non viene mostrata.¦Spannende wedstrijden in de slotfase, nog niet voor elke sport. Ze staan ook onder ‘Loopt nu’. Als ‘Uitslagen verbergen’ aanstaat, wordt dit onderdeel niet getoond.¦مباريات متقاربة في مراحلها الأخيرة، وليس لكل الرياضات بعد. تظهر أيضًا ضمن «يُعرض الآن». عند تفعيل «إخفاء النتائج» لا يظهر هذا القسم.¦Wyrównane mecze w końcowej fazie, jeszcze nie dla każdego sportu. Są też w sekcji „Teraz w TV”. Gdy włączone jest „Ukryj wyniki”, ta sekcja się nie pojawia.¦比分接近且进入最后阶段的比赛，目前尚未支持所有运动。它们也会显示在“正在播出”中。开启“隐藏比分”后，不显示此部分。¦Jogos equilibrados na fase final, ainda não para todos os esportes. Eles também aparecem em “Passando agora”. Com “Ocultar resultados” ativado, esta seção não é exibida.¦משחקים צמודים בשלב הסיום, עדיין לא בכל ענפי הספורט. הם מופיעים גם תחת ”משודר עכשיו“. כאשר ”הסתר תוצאות“ פועל, החלק הזה אינו מוצג.¦Матчі з близьким рахунком на завершальному етапі, поки не для всіх видів спорту. Вони також є в розділі «Іде зараз». Якщо ввімкнено «Приховати результати», цей розділ не показується.
"""
