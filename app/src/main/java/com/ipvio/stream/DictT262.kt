package com.ipvio.stream

// T-262b: texts of the new Sports Hub Overview. Format as in DictT222: de ¦ en ¦ tr ¦ bs ¦ hr ¦ sr ¦ es ¦ fr ¦ it. Other languages show
// the English text until they are added (TRANSLATION-QUEUE, T-262). Written by the assistant; not yet checked by native speakers.

/** Registers the rows of T-262b. Called once at app start (see Lang.kt). */
fun loadT262Texts() {
    I18nCore.load(DictT262)
}

val DictT262 = """
Deine Ligen¦Your leagues¦Liglerin¦Tvoje lige¦Tvoje lige¦Tvoje lige¦Tus ligas¦Tes ligues¦I tuoi campionati
{0} live · {1} heute¦{0} live · {1} today¦{0} canlı · {1} bugün¦{0} uživo · {1} danas¦{0} uživo · {1} danas¦{0} uživo · {1} danas¦{0} en vivo · {1} hoy¦{0} en direct · {1} aujourd’hui¦{0} live · {1} oggi
"""
