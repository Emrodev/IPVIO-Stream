package com.ipvio.stream

/**
 * T-760b: word lists of the search in the guides ([GuideLogic.find]), per language of the guides. [stop] = words the search leaves
 * out: question words, pronouns, articles, helping verbs and the app itself. [same] = words people use for the same thing, so that an everyday word
 * finds the word of the guides. Without Android, testable.
 */
internal object GuideWords {
    fun stop(lang: String): Set<String> = WORDS[lang].orEmpty().let { s -> GuideLogic.words(s).toSet() }

    private val WORDS = mapOf(
        "en" to "new app ipvio a an the and or but if so of in on at to for from with by as into over about up out off is are was were be been am do does did " +
            "done have has had can could will would should may might must i me my mine we us our you your he she it its they them their this that " +
            "these those there here what which who whom when where why how not no any some all every each very too just also only than then get " +
            "gets got want wants like please always still isn aren don doesn didn won can cannot ve ll re",
        "tr" to "görüyorum görmek geliyor gelmiyor oluyor olmuyor istemiyorum yeni uygulama uygulamayı uygulamada uygulamanın uygulamaya ipvio bir bu şu o ve veya ya da de ki mi mı mu mü ne nasıl neden niye niçin nerede nereye nereden hangi kim ben benim bana beni sen " +
            "biz bizim siz onlar için ile ama fakat çok az daha en gibi kadar her hiç var yok olarak sonra önce ise istiyorum miyim mıyım lütfen değil şey",
        "de" to "sehe sehen siehe geht gehen kommt kommen komme paar ganzen ab los weg ein neu neue neuer neuen neues app ipvio der die das den dem des ein eine einen einem einer eines und oder aber wenn dass so von im in an am auf zu zum zur für aus mit bei " +
            "als ist sind war waren sein bin hat habe haben hatte kann kannst können könnte soll sollen will wollen muss müssen darf wird werden ich " +
            "mich mir mein meine meinen meinem meiner du dich dir dein deine wir uns unser er sie es ihr sich man dies diese dieser dieses da dort " +
            "hier was welche welcher wer wann wo wohin woher warum wieso wie nicht kein keine keinen nur auch noch schon sehr mehr mal immer bitte damit",
        "es" to "nuevo nueva app aplicación ipvio el la los las un una unos unas y o pero si de del en a al por para con sin es son era ser estar está están hay he ha han haber puedo " +
            "puede quiero yo me mi mis tú te tu tus nos se su sus lo le les este esta esto estos eso esa que qué cuál quién cuándo dónde cómo por qué no muy más también ya",
        "fr" to "nouveau nouvelle nouvel app appli application ipvio le la les un une des du de et ou mais si en à au aux dans sur par pour avec sans est sont était être ai as a ont avoir peux peut veux " +
            "je me moi mon ma mes tu te ton ta tes nous vous il elle on ils elles se sa son ses ce cet cette ces ça que quoi qui quel quelle quand où " +
            "comment pourquoi ne pas plus très aussi est-ce y",
        "it" to "nuovo nuova app applicazione ipvio il lo la i gli le un uno una e o ma se di del della dei delle in nel nella a al alla da dal su per con senza è sono era essere ho ha " +
            "hanno avere posso può voglio io mi mio mia miei tu ti tuo tua noi ci si suo sua questo questa questi che cosa chi quale quando dove come perché non più molto anche già",
        "pt" to "novo nova app aplicativo ipvio o a os as um uma uns umas e ou mas se de do da dos das em no na nos nas ao à por para com sem é são era ser estar está estão há tem " +
            "tenho ter posso pode quero eu me meu minha meus minhas tu você seu sua nós isso isto este esta esse essa que quê quem qual quando onde como por porque não mais muito também já",
        "pl" to "nowy nowa nowe aplikacja aplikację aplikacji ipvio i a ale lub albo czy jeśli w we z ze na do od po za o u dla przez jest są był być mam ma mieć mogę można chcę ja mnie mi mój moja moje " +
            "ty ci twój my nas on ona ono oni się to ten ta te tego tym co kto który która kiedy gdzie jak dlaczego czemu nie tak bardzo też już tylko",
        "nl" to "zie zien gaat gaan komt komen werkt nieuw nieuwe app ipvio de het een en of maar als dat van in op aan te ten voor uit met bij is zijn was waren ben heb hebt heeft hebben kan kunnen wil moet " +
            "zou wordt worden ik me mij mijn je jij jouw u uw wij we ons hij zij ze er zich dit deze die wat welke wie wanneer waar waarom hoe niet geen ook nog al heel meer",
        "ar" to "جديد جديدة تطبيق ipvio في من إلى على عن مع أو ثم لكن إذا أن إن كان هو هي هم أنا أنت نحن هذا هذه ذلك التي الذي ما ماذا من متى أين كيف لماذا هل لا لم لن ليس كل أي بعض جدا أيضا فقط قد يمكنني أريد لدي"
    )

    /** Parts a verb can lose to the end of the sentence. */
    fun verbParts(lang: String): List<String> = when (lang) {
        "de" -> listOf("ab", "an", "auf", "aus", "ein", "los", "mit", "um", "zu")
        "nl" -> listOf("aan", "af", "in", "mee", "op", "over", "uit")
        else -> emptyList()
    }

    /** Groups of words with the same meaning here. */
    fun same(lang: String): List<List<String>> = SAME[lang].orEmpty().split('|').map { GuideLogic.words(it) }.filter { it.size > 1 }

    private val SAME = mapOf(
        "en" to "stutter freeze lag buffering choppy hang stuck|sound audio volume voices speech actors dialogue|picture image screen video|update upgrade newer|" +
            "hide remove delete rid block|guide epg schedule programme|previous last|past yesterday archive missed earlier|movie film|phone mobile smartphone cell|" +
            "password login username credentials|posters covers artwork|everyone person family profile member|crash closes quits|language dubbed|text font letters|" +
            "playlist list subscription|link address url|missing find found disappeared gone vanished|record save tape|sort order move|sync synchronise same|kids children|" +
            "tv television|switch turn|pause stop hold|leave exit quit|problem bug fault",
        "de" to "ruckeln stocken hängen einfrieren stehenbleiben puffern|ton sound audio lautstärke stimmen dialoge|bild video bildschirm|update aktualisieren neuere|" +
            "ausblenden entfernen löschen loswerden sperren|guide epg programm programmzeitschrift fernsehprogramm|letzter vorheriger voriger|vergangene gestern archiv verpasst|" +
            "handy telefon smartphone|passwort kennwort zugangsdaten login|poster plakat cover|familie person jeder profil|absturz abstürzen|sprache synchronisation englisch deutsch|" +
            "schrift text buchstaben|playlist liste abo|link adresse url internetadresse|fehlen finden verschwunden weg|aufnehmen aufzeichnen mitschneiden|sortieren reihenfolge verschieben|" +
            "zeit uhrzeit|fernseher tv|anhalten pausieren stoppen|verlassen beenden raus|fehler problem|kinder kind",
        "tr" to "donma takılma kasma durma|ses konuşma sesler|görüntü ekran resim|güncelleme güncellemek sürüm|gizle kaldır sil engelle|rehber epg yayın akışı program|" +
            "önceki son|geçmiş dün arşiv kaçırdım|telefon cep|parola şifre giriş|afiş kapak poster|aile kişi herkes profil|çökme kapanıyor|dil dublaj türkçe|yazı harf metin|" +
            "liste playlist|bağlantı link adres url|eksik bulunamadı kayboldu çıkmıyor görünmüyor|kaydet kayıt|sırala sıra taşı|saat zaman|televizyon tv|duraklat durdur|" +
            "çıkılır çıkmak çıkarım|hata sorun|çocuk çocuklar|basit kolay sade|büyük büyüt küçük",
        "es" to "entrecorta congela para buffer tirones|sonido audio volumen voces|imagen vídeo pantalla|actualizar actualización versión|ocultar quitar eliminar borrar bloquear|guía epg programación|" +
            "último anterior|pasado ayer archivo|móvil teléfono celular|contraseña clave acceso usuario|póster carátula portada|familia persona perfil|idioma doblaje|texto letra|lista playlist|" +
            "enlace dirección url|falta encontrar desaparecido|grabar grabación|ordenar orden mover|hora horario|televisor tele tv|pausar detener|salir cerrar|error problema|niños hijos",
        "fr" to "saccade fige coupe rame|son audio volume voix|image vidéo écran|mise jour mettre actualiser version|masquer supprimer enlever bloquer|guide epg programme|dernière précédente|" +
            "passé hier archive raté|téléphone portable smartphone|passe identifiant connexion|affiche jaquette poster|famille personne profil|langue doublage|texte police écriture|liste playlist|" +
            "lien adresse url|manque trouver disparu|enregistrer enregistrement|trier ordre déplacer|heure horaire|télé téléviseur tv|pause arrêter|quitter sortir|erreur problème|enfants",
        "it" to "scatta blocca buffer interrompe|audio suono volume voci|immagine video schermo|aggiornare aggiornamento versione|nascondere togliere eliminare bloccare|guida epg programmi|" +
            "ultimo precedente|passato ieri archivio perso|telefono cellulare smartphone|password accesso utente|locandina copertina poster|famiglia persona profilo|lingua doppiaggio|testo carattere scritte|" +
            "lista playlist|link indirizzo url|manca trovare sparito|registrare registrazione|ordinare ordine spostare|ora orario|televisore tv|pausa fermare|uscire chiudere|errore problema|bambini figli",
        "pt" to "trava congela engasga buffer|som áudio volume vozes|imagem vídeo tela|atualizar atualização versão|ocultar remover apagar bloquear|guia epg programação|último anterior|" +
            "passado ontem arquivo perdi|celular telefone smartphone|senha login usuário|pôster capa cartaz|família pessoa perfil|idioma dublagem língua|texto letra fonte|lista playlist|" +
            "link endereço url|falta encontrar sumiu|gravar gravação|ordenar ordem mover|hora horário|televisão tv|pausar parar|sair fechar|erro problema|crianças filhos",
        "pl" to "zacina tnie buforuje zawiesza|dźwięk audio głośność głosy|obraz wideo ekran|aktualizacja zaktualizować wersja|ukryć usunąć zablokować|przewodnik epg program|ostatni poprzedni|" +
            "przeszłe wczoraj archiwum|telefon komórka smartfon|hasło login logowanie|plakat okładka|rodzina osoba profil|język dubbing|tekst czcionka litery|lista playlista|link adres url|" +
            "brakuje znaleźć zniknęły|nagrać nagranie nagrywać|sortować kolejność przenieść|czas godzina|telewizor tv|pauza zatrzymać|wyjść zamknąć|błąd problem|dzieci",
        "nl" to "hapert stottert hangt buffert bevriest|geluid audio volume stemmen|beeld video scherm|update bijwerken versie|verbergen verwijderen blokkeren|gids epg programma|laatste vorige|" +
            "voorbij gisteren archief gemist|telefoon mobiel smartphone|wachtwoord login inloggegevens|poster hoes|gezin familie persoon profiel|taal nasynchronisatie|tekst letters lettertype|lijst playlist afspeellijst|" +
            "link adres url|ontbreekt vinden verdwenen|opnemen opname|sorteren volgorde verplaatsen|tijd uur|televisie tv|pauzeren stoppen|verlaten afsluiten|fout probleem|kinderen",
        "ar" to "تقطيع يتقطع يتجمد تجمد|صوت الصوت أصوات|صورة شاشة فيديو|تحديث إصدار|إخفاء حذف إزالة حظر|دليل epg برنامج|الأخيرة السابقة|أمس أرشيف فائت|هاتف جوال موبايل|" +
            "كلمة مرور دخول|ملصق غلاف بوستر|عائلة شخص ملف|لغة دبلجة|نص خط حجم|قائمة تشغيل|رابط عنوان url|مفقود ناقص اختفى|تسجيل سجل|ترتيب نقل|وقت توقيت|تلفاز تلفزيون tv|إيقاف مؤقت|خروج مغادرة|خطأ مشكلة|أطفال"
    )
}
