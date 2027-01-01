package com.ipvio.stream

// T-774: the switch and the place of the "Exit app" button in the menu bar ("Oben" has its row already).
// Format: de ¦ en ¦ tr ¦ bs ¦ hr ¦ sr ¦ es ¦ fr ¦ it ¦ nl ¦ ar ¦ pl ¦ zh ¦ pt ¦ he ¦ uk.
// Written by the assistant; not yet checked by native speakers.

internal const val EXIT_SIDEBAR = "Beenden-Knopf im Menü"
internal const val EXIT_SIDEBAR_SUB = "Zeigt „App beenden“ in der Menüleiste. Der Knopf schließt die App sofort, ohne Rückfrage."
internal const val EXIT_PLACE = "Platz des Knopfs"

/** Registers the rows of DictT774. Called once at app start (see Lang.kt). */
fun loadT774Texts() {
    I18nCore.load(DictT774)
}

val DictT774 = """
Beenden-Knopf im Menü¦Exit button in the menu¦Menüde çıkış düğmesi¦Dugme za izlaz u meniju¦Gumb za izlaz u izborniku¦Дугме за излаз у менију¦Botón de salida en el menú¦Bouton Quitter dans le menu¦Pulsante di uscita nel menu¦Afsluitknop in het menu¦زر الخروج في القائمة¦Przycisk wyjścia w menu¦菜单中的退出按钮¦Botão de sair no menu¦כפתור יציאה בתפריט¦Кнопка виходу в меню
Zeigt „App beenden“ in der Menüleiste. Der Knopf schließt die App sofort, ohne Rückfrage.¦Shows “Exit app” in the menu bar. The button closes the app at once, without asking.¦Menü çubuğunda “Uygulamadan çık” gösterir. Düğme, sormadan uygulamayı hemen kapatır.¦Prikazuje „Izađi iz aplikacije“ u traci menija. Dugme odmah zatvara aplikaciju, bez pitanja.¦Prikazuje „Izađi iz aplikacije“ u traci izbornika. Gumb odmah zatvara aplikaciju, bez pitanja.¦Приказује „Изађи из апликације“ у траци менија. Дугме одмах затвара апликацију, без питања.¦Muestra «Salir de la app» en la barra de menú. El botón cierra la app al instante, sin preguntar.¦Affiche « Quitter l’application » dans la barre de menu. Le bouton ferme l’application aussitôt, sans confirmation.¦Mostra “Esci dall’app” nella barra del menu. Il pulsante chiude subito l’app, senza chiedere.¦Toont ‘App afsluiten’ in de menubalk. De knop sluit de app meteen, zonder te vragen.¦يعرض «الخروج من التطبيق» في شريط القائمة. يغلق الزر التطبيق فورًا دون سؤال.¦Pokazuje „Zamknij aplikację” na pasku menu. Przycisk zamyka aplikację od razu, bez pytania.¦在菜单栏中显示“退出应用”。按下后立即关闭应用，不再询问。¦Mostra “Sair do app” na barra de menu. O botão fecha o app na hora, sem perguntar.¦מציג את „יציאה מהאפליקציה” בסרגל התפריט. הכפתור סוגר את האפליקציה מיד, בלי לשאול.¦Показує «Вийти із застосунку» в панелі меню. Кнопка одразу закриває застосунок, без запитання.
Platz des Knopfs¦Button position¦Düğmenin yeri¦Mjesto dugmeta¦Mjesto gumba¦Место дугмета¦Posición del botón¦Position du bouton¦Posizione del pulsante¦Plaats van de knop¦موضع الزر¦Miejsce przycisku¦按钮位置¦Posição do botão¦מיקום הכפתור¦Місце кнопки
Unten¦Bottom¦Alt¦Dolje¦Dolje¦Доле¦Abajo¦En bas¦In basso¦Onder¦الأسفل¦Dół¦底部¦Embaixo¦למטה¦Унизу
"""
