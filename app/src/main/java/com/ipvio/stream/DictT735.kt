package com.ipvio.stream

// T-735: VPN, connect when the app starts.
// Format: de ¦ en ¦ tr ¦ bs ¦ hr ¦ sr ¦ es ¦ fr ¦ it ¦ nl ¦ ar ¦ pl ¦ zh ¦ pt ¦ he ¦ uk.
// Written by the assistant; not yet checked by native speakers.

internal const val VPN_AUTO_TITLE = "Beim Start der App verbinden"
internal const val VPN_AUTO_DESC = "Das VPN verbindet sich bei jedem Start der App von selbst. Bis es verbunden ist, können Anfragen ohne VPN hinausgehen."
internal const val VPN_START_FAILED = "VPN konnte nicht verbunden werden. Siehe Einstellungen > Allgemein > DNS & VPN."

/** Registers the rows of DictT735. Called once at app start (see Lang.kt). */
fun loadT735Texts() {
    I18nCore.load(DictT735)
}

val DictT735 = """
Beim Start der App verbinden¦Connect when the app starts¦Uygulama açılınca bağlan¦Poveži pri pokretanju aplikacije¦Poveži pri pokretanju aplikacije¦Повежи при покретању апликације¦Conectar al abrir la app¦Se connecter au démarrage de l’appli¦Connetti all’avvio dell’app¦Verbinden bij het starten van de app¦الاتصال عند بدء التطبيق¦Połącz przy starcie aplikacji¦应用启动时连接¦Ligar ao abrir a app¦להתחבר בהפעלת האפליקציה¦Підключатися під час запуску застосунку
Das VPN verbindet sich bei jedem Start der App von selbst. Bis es verbunden ist, können Anfragen ohne VPN hinausgehen.¦The VPN connects by itself at every app start. Until it is connected, requests may go out without the VPN.¦VPN her uygulama açılışında kendiliğinden bağlanır. Bağlanana kadar istekler VPN olmadan gidebilir.¦VPN se sam povezuje pri svakom pokretanju aplikacije. Dok se ne poveže, zahtjevi mogu ići bez VPN-a.¦VPN se sam povezuje pri svakom pokretanju aplikacije. Dok se ne poveže, zahtjevi mogu ići bez VPN-a.¦VPN се сам повезује при сваком покретању апликације. Док се не повеже, захтеви могу ићи без VPN-а.¦La VPN se conecta sola cada vez que se abre la app. Hasta que esté conectada, las solicitudes pueden salir sin VPN.¦Le VPN se connecte tout seul à chaque démarrage de l’appli. Tant qu’il n’est pas connecté, des requêtes peuvent partir sans VPN.¦La VPN si connette da sola a ogni avvio dell’app. Finché non è connessa, le richieste possono uscire senza VPN.¦De VPN maakt bij elke start van de app zelf verbinding. Tot er verbinding is, kunnen verzoeken zonder VPN worden verstuurd.¦تتصل شبكة VPN تلقائيًا عند كل بدء للتطبيق. قد تُرسل الطلبات بدون VPN إلى أن يتم الاتصال.¦VPN łączy się sam przy każdym starcie aplikacji. Do czasu połączenia żądania mogą wychodzić bez VPN.¦每次启动应用时 VPN 会自动连接。连接完成之前，请求可能不经过 VPN 发出。¦A VPN liga-se sozinha sempre que a app é aberta. Até estar ligada, os pedidos podem sair sem VPN.¦ה-VPN מתחבר מעצמו בכל הפעלה של האפליקציה. עד שהוא מחובר, בקשות עלולות לצאת בלי VPN.¦VPN підключається сам під час кожного запуску застосунку. Поки він не підключений, запити можуть виходити без VPN.
VPN konnte nicht verbunden werden. Siehe Einstellungen > Allgemein > DNS & VPN.¦The VPN could not connect. See Settings > General > DNS & VPN.¦VPN bağlanamadı. Bkz. Ayarlar > Genel > DNS & VPN.¦VPN se nije mogao povezati. Pogledaj Postavke > Općenito > DNS & VPN.¦VPN se nije mogao povezati. Pogledaj Postavke > Općenito > DNS & VPN.¦VPN није могао да се повеже. Погледај Podešavanja > Općenito > DNS & VPN.¦No se pudo conectar la VPN. Ver Ajustes > General > DNS & VPN.¦Le VPN n’a pas pu se connecter. Voir Réglages > Général > DNS & VPN.¦La VPN non è riuscita a connettersi. Vedi Impostazioni > Generale > DNS & VPN.¦De VPN kon geen verbinding maken. Zie Instellingen > Algemeen > DNS & VPN.¦تعذّر الاتصال بشبكة VPN. راجع الإعدادات > عام > DNS & VPN.¦Nie udało się połączyć z VPN. Zobacz Ustawienia > Ogólne > DNS & VPN.¦VPN 连接失败。请查看 设置 > 常规 > DNS & VPN。¦Não foi possível ligar a VPN. Ver Configurações > Geral > DNS & VPN.¦לא ניתן היה להתחבר ל-VPN. ראה הגדרות > כללי > DNS & VPN.¦Не вдалося підключити VPN. Дивись Налаштування > Загальні > DNS & VPN.
"""
