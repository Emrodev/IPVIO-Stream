package com.ipvio.stream

// T-749: the view of the Sports Hub ("New" with the frame, "Classic" as before).
// Format: de ¦ en ¦ tr ¦ bs ¦ hr ¦ sr ¦ es ¦ fr ¦ it ¦ nl ¦ ar ¦ pl ¦ zh ¦ pt ¦ he ¦ uk.
// Written by the assistant; not yet checked by native speakers.

/** Name of the choice; also the id of its row in "Customize Sports Hub" and its entry in the settings search. */
internal const val SPORT_LOOK = "Ansicht des Sports Hub"
internal const val SPORT_LOOK_HINT = "„Neu“: Titel, Filter und die Reiter mit Symbolen stehen auf jedem Reiter gleich. „Klassisch“ ist der Sports Hub, wie er vorher war."
/** The values in the order of [SportHubLogic.Look]; both are existing texts of the app. */
internal val SPORT_LOOKS = listOf("Neu", "Klassisch")

/** Registers the rows of DictT749. Called once at app start (see Lang.kt). */
fun loadT749Texts() {
    I18nCore.load(DictT749)
}

val DictT749 = """
Ansicht des Sports Hub¦Sports Hub view¦Sports Hub görünümü¦Prikaz Sports Huba¦Prikaz Sports Huba¦Приказ Sports Hub-а¦Vista del Sports Hub¦Affichage du Sports Hub¦Vista dello Sports Hub¦Weergave van de Sports Hub¦عرض Sports Hub¦Widok Sports Hub¦Sports Hub 视图¦Visualização do Sports Hub¦תצוגת Sports Hub¦Вигляд Sports Hub
„Neu“: Titel, Filter und die Reiter mit Symbolen stehen auf jedem Reiter gleich. „Klassisch“ ist der Sports Hub, wie er vorher war.¦“New”: title, filter and the tabs with icons look the same on every tab. “Classic” is the Sports Hub as it was before.¦“Yeni”: başlık, filtre ve simgeli sekmeler her sekmede aynıdır. “Klasik”, Sports Hub’ın önceki hâlidir.¦„Novo“: naslov, filter i kartice s ikonama isti su na svakoj kartici. „Klasično“ je Sports Hub kakav je bio prije.¦„Novo“: naslov, filtar i kartice s ikonama isti su na svakoj kartici. „Klasično“ je Sports Hub kakav je bio prije.¦„Ново“: наслов, филтер и картице са иконама исти су на свакој картици. „Класично“ је Sports Hub какав је био раније.¦«Nuevo»: el título, el filtro y las pestañas con iconos son iguales en todas las pestañas. «Clásica» es el Sports Hub tal como era antes.¦« Nouveau » : le titre, le filtre et les onglets avec icônes sont identiques sur chaque onglet. « Classique » est le Sports Hub tel qu’il était avant.¦“Nuovo”: titolo, filtro e schede con icone sono uguali in ogni scheda. “Classica” è lo Sports Hub com’era prima.¦‘Nieuw’: titel, filter en de tabbladen met pictogrammen zijn op elk tabblad gelijk. ‘Klassiek’ is de Sports Hub zoals die eerder was.¦«جديد»: العنوان والفلتر والتبويبات ذات الأيقونات متماثلة في كل تبويب. «كلاسيكي» هو Sports Hub كما كان سابقًا.¦„Nowe”: tytuł, filtr i karty z ikonami wyglądają tak samo na każdej karcie. „Klasyczny” to Sports Hub w poprzedniej postaci.¦“新增”：每个标签页的标题、筛选和带图标的标签栏都相同。“经典”是之前的 Sports Hub。¦“Novo”: título, filtro e as abas com ícones são iguais em todas as abas. “Clássico” é o Sports Hub como era antes.¦„חדש”: הכותרת, המסנן והלשוניות עם הסמלים זהים בכל לשונית. „קלאסי” הוא ה־Sports Hub כפי שהיה קודם.¦«Нове»: заголовок, фільтр і вкладки з іконками однакові на кожній вкладці. «Класичний» — це Sports Hub, яким він був раніше.
sport ansicht layout neu klassisch reiter¦sport view layout new classic tabs¦spor görünüm düzen yeni klasik sekmeler¦sport prikaz raspored novo klasično kartice¦sport prikaz raspored novo klasično kartice¦спорт приказ распоред ново класично картице¦deporte vista diseño nuevo clásica pestañas¦sport affichage disposition nouveau classique onglets¦sport vista layout nuovo classica schede¦sport weergave indeling nieuw klassiek tabbladen¦رياضة عرض تخطيط جديد كلاسيكي تبويبات¦sport widok układ nowe klasyczny karty¦体育 视图 布局 新 经典 标签¦esporte visualização layout novo clássico abas¦ספורט תצוגה פריסה חדש קלאסי לשוניות¦спорт вигляд макет нове класичний вкладки
"""
