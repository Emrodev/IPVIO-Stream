package com.ipvio.stream

// T-769 (#676): channel of a team.
// Format: de ¦ en ¦ tr ¦ bs ¦ hr ¦ sr ¦ es ¦ fr ¦ it ¦ nl ¦ ar ¦ pl ¦ zh ¦ pt ¦ he ¦ uk.
// Written by the assistant; not yet checked by native speakers.

internal const val TEAM_CHANNEL_MISSING = "Der zugeordnete Sender ist in dieser Playlist gerade nicht vorhanden."

/** Registers the rows of DictT769. Called once at app start (see Lang.kt). */
fun loadT769Texts() {
    I18nCore.load(DictT769)
}

val DictT769 = """
Der zugeordnete Sender ist in dieser Playlist gerade nicht vorhanden.¦The assigned channel is not in this playlist right now.¦Atanan kanal şu anda bu oynatma listesinde yok.¦Dodijeljeni kanal trenutno nije na ovoj playlisti.¦Dodijeljeni kanal trenutačno nije na ovom popisu za reprodukciju.¦Додељени канал тренутно није на овој плејлисти.¦El canal asignado no está ahora en esta lista de reproducción.¦La chaîne associée n’est pas dans cette playlist pour le moment.¦Il canale assegnato al momento non è in questa playlist.¦De toegewezen zender staat nu niet in deze afspeellijst.¦القناة المرتبطة غير موجودة حاليًا في قائمة التشغيل هذه.¦Przypisanego kanału nie ma teraz na tej liście odtwarzania.¦已分配的频道当前不在此播放列表中。¦O canal atribuído não está nesta playlist no momento.¦הערוץ המשויך לא נמצא כרגע ברשימת ההשמעה הזו.¦Призначеного каналу зараз немає в цьому плейлисті.
"""
