package com.ipvio.stream

// T-365: the progress note of the portal's own search next to the search hit count (SearchScreen, StalkerFindLogic.PROGRESS_NOTE).
// Format: de ¦ en ¦ tr ¦ bs ¦ hr ¦ sr ¦ es ¦ fr ¦ it ¦ nl ¦ ar ¦ pl ¦ zh ¦ pt ¦ he ¦ uk.
// Written by the assistant; not yet checked by native speakers.

/** Registers the rows of DictT365. Called once at app start (see Lang.kt). */
fun loadT365Texts() {
    I18nCore.load(DictT365)
}

val DictT365 = """
Portal {0}/{1}¦Portal {0}/{1}¦Portal {0}/{1}¦Portal {0}/{1}¦Portal {0}/{1}¦Portal {0}/{1}¦Portal {0}/{1}¦Portail {0}/{1}¦Portale {0}/{1}¦Portaal {0}/{1}¦البوابة {0}/{1}¦Portal {0}/{1}¦门户 {0}/{1}¦Portal {0}/{1}¦פורטל {0}/{1}¦Портал {0}/{1}
"""
