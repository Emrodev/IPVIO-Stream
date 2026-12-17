package com.ipvio.stream

// T-262b/T-262c/T-262e: texts of the new Sports Hub (Overview, Live). Format as in DictT222: de ¦ en ¦ tr ¦ bs ¦ hr ¦ sr ¦ es ¦ fr ¦ it. Other languages show
// the English text until they are added (TRANSLATION-QUEUE, T-262). Written by the assistant; not yet checked by native speakers.

/** Registers the rows of T-262b and T-262c. Called once at app start (see Lang.kt). */
fun loadT262Texts() {
    I18nCore.load(DictT262)
}

val DictT262 = """
Deine Ligen¦Your leagues¦Liglerin¦Tvoje lige¦Tvoje lige¦Tvoje lige¦Tus ligas¦Tes ligues¦I tuoi campionati
{0} live · {1} heute¦{0} live · {1} today¦{0} canlı · {1} bugün¦{0} uživo · {1} danas¦{0} uživo · {1} danas¦{0} uživo · {1} danas¦{0} en vivo · {1} hoy¦{0} en direct · {1} aujourd’hui¦{0} live · {1} oggi
Kein Sender¦No channel¦Kanal yok¦Nema kanala¦Nema kanala¦Нема канала¦Sin canal¦Aucune chaîne¦Nessun canale
Weitere Wettbewerbe¦Other competitions¦Diğer yarışmalar¦Ostala takmičenja¦Ostala natjecanja¦Остала такмичења¦Otras competiciones¦Autres compétitions¦Altre competizioni
"""
