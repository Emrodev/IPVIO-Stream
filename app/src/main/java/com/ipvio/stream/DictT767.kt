package com.ipvio.stream

// T-767: the "Exit app" button in the settings.
// Format: de ¦ en ¦ tr ¦ bs ¦ hr ¦ sr ¦ es ¦ fr ¦ it ¦ nl ¦ ar ¦ pl ¦ zh ¦ pt ¦ he ¦ uk.
// Written by the assistant; not yet checked by native speakers.

internal const val EXIT_APP = "App beenden"

/** Registers the rows of DictT767. Called once at app start (see Lang.kt). */
fun loadT767Texts() {
    I18nCore.load(DictT767)
}

val DictT767 = """
App beenden¦Exit app¦Uygulamadan çık¦Izađi iz aplikacije¦Izađi iz aplikacije¦Изађи из апликације¦Salir de la app¦Quitter l’application¦Esci dall’app¦App afsluiten¦الخروج من التطبيق¦Zamknij aplikację¦退出应用¦Sair do app¦יציאה מהאפליקציה¦Вийти із застосунку
"""
