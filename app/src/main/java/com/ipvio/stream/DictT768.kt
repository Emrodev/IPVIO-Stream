package com.ipvio.stream

// T-768: the language of the trailers (#693).
// Format: de ¦ en ¦ tr ¦ bs ¦ hr ¦ sr ¦ es ¦ fr ¦ it ¦ nl ¦ ar ¦ pl ¦ zh ¦ pt ¦ he ¦ uk.
// Written by the assistant; not yet checked by native speakers.

internal const val TRAILER_LANG = "Trailer-Sprache"
internal const val TRAILER_LANG_APP = "Wie die App-Sprache"
internal const val TRAILER_LANG_HELP = "Gilt für Trailer von TMDB. Gibt es keinen in dieser Sprache, kommt ein englischer, möglichst mit Untertiteln in deiner Sprache, sonst einer in der Originalsprache."

/** Registers the rows of DictT768. Called once at app start (see Lang.kt). */
fun loadT768Texts() {
    I18nCore.load(DictT768)
}

val DictT768 = """
Trailer-Sprache¦Trailer language¦Fragman dili¦Jezik trejlera¦Jezik trailera¦Језик трејлера¦Idioma de los tráileres¦Langue des bandes-annonces¦Lingua dei trailer¦Taal van trailers¦لغة المقاطع الدعائية¦Język zwiastunów¦预告片语言¦Idioma dos trailers¦שפת הטריילרים¦Мова трейлерів
Wie die App-Sprache¦Same as app language¦Uygulama diliyle aynı¦Isto kao jezik aplikacije¦Isto kao jezik aplikacije¦Исто као језик апликације¦Igual que el idioma de la app¦Comme la langue de l’application¦Come la lingua dell’app¦Zelfde als de app-taal¦مثل لغة التطبيق¦Jak język aplikacji¦与应用语言相同¦Igual ao idioma do app¦כמו שפת האפליקציה¦Як мова застосунку
Gilt für Trailer von TMDB. Gibt es keinen in dieser Sprache, kommt ein englischer, möglichst mit Untertiteln in deiner Sprache, sonst einer in der Originalsprache.¦Applies to trailers from TMDB. If there is none in this language, an English one plays, with subtitles in your language where possible, otherwise one in the original language.¦TMDB fragmanları için geçerlidir. Bu dilde fragman yoksa İngilizcesi, mümkünse seçtiğin dilde altyazıyla oynatılır; o da yoksa orijinal dildeki fragman açılır.¦Vrijedi za trejlere s TMDB-a. Ako ga nema na ovom jeziku, pušta se engleski, po mogućnosti s titlovima na tvom jeziku, inače trejler na originalnom jeziku.¦Vrijedi za trailere s TMDB-a. Ako ga nema na ovom jeziku, pušta se engleski, po mogućnosti s titlovima na tvom jeziku, inače trailer na izvornom jeziku.¦Важи за трејлере са TMDB-а. Ако га нема на овом језику, пушта се енглески, по могућству са титловима на твом језику, иначе трејлер на оригиналном језику.¦Se aplica a los tráileres de TMDB. Si no hay ninguno en este idioma, se reproduce uno en inglés, con subtítulos en tu idioma si es posible; si no, uno en el idioma original.¦S’applique aux bandes-annonces de TMDB. S’il n’y en a pas dans cette langue, une version anglaise est lue, sous-titrée dans votre langue si possible, sinon une version originale.¦Vale per i trailer di TMDB. Se non ce n’è uno in questa lingua, ne parte uno in inglese, con sottotitoli nella tua lingua se possibile, altrimenti uno in lingua originale.¦Geldt voor trailers van TMDB. Is er geen in deze taal, dan speelt een Engelse, zo mogelijk met ondertitels in je eigen taal, en anders een in de originele taal.¦ينطبق على المقاطع الدعائية من TMDB. إذا لم يوجد مقطع بهذه اللغة، يُشغَّل مقطع بالإنجليزية مع ترجمة بلغتك إن أمكن، وإلا فمقطع باللغة الأصلية.¦Dotyczy zwiastunów z TMDB. Jeśli nie ma zwiastuna w tym języku, odtwarzany jest angielski, w miarę możliwości z napisami w Twoim języku, a w przeciwnym razie w języku oryginału.¦适用于来自 TMDB 的预告片。如果没有该语言的预告片，则播放英语版，并尽可能显示你所选语言的字幕；否则播放原声版。¦Vale para os trailers do TMDB. Se não houver um neste idioma, toca um em inglês, com legendas no seu idioma quando possível; caso contrário, um no idioma original.¦חל על טריילרים מ־TMDB. אם אין טריילר בשפה זו, יופעל טריילר באנגלית, עם כתוביות בשפה שלך אם אפשר, ואחרת טריילר בשפת המקור.¦Діє для трейлерів із TMDB. Якщо трейлера цією мовою немає, відтворюється англійський, за можливості з субтитрами вашою мовою, інакше — мовою оригіналу.
trailer sprache language¦trailer language¦fragman dil¦trejler jezik¦trailer jezik¦трејлер језик¦tráiler idioma¦bande-annonce langue¦trailer lingua¦trailer taal¦مقطع دعائي لغة¦zwiastun język¦预告片 语言¦trailer idioma¦טריילר שפה¦трейлер мова
"""
