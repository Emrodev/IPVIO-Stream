=== install | start | scarica,apk,fire tv,firestick,google tv,android tv,downloader,4200542,vega
# Installa l'app su Fire TV o Android TV
Due minuti con l'app gratuita Downloader. Non serve un account.
## Che dispositivo hai?
? Scegli il tuo dispositivo per vedere come installare
= Fire TV
Alcuni modelli nuovi di Fire TV usano Vega OS invece di Android. Le app Android come questa non si possono installare su di loro.
1. Apri lo store delle app della TV e installa **Downloader** (di AFTVnews).
2. Apri Downloader e digita il codice **4200542**. Il file dell'app si scarica.
3. La TV chiede un permesso. Consenti [[Install unknown apps]] per Downloader.
4. Scegli **Install**, poi **Open**.
**Dove si trova il permesso?** Apri [[Settings > My Fire TV > Developer options > Install unknown apps]] e attiva Downloader. Se non vedi *Developer options*, apri [[My Fire TV > About]] e premi OK sette volte sul nome del dispositivo.
= Google TV, Android TV o box Android
1. Apri lo store delle app della TV e installa **Downloader** (di AFTVnews).
2. Apri Downloader e digita il codice **4200542**. Il file dell'app si scarica.
3. La TV chiede un permesso. Consenti [[Install unknown apps]] per Downloader.
4. Scegli **Install**, poi **Open**.
**Dove si trova il permesso?** Apri le impostazioni della TV e cerca [[Apps > Security & restrictions > Unknown sources]]. Attiva Downloader. I nomi cambiano un po' a seconda della marca.
= Telefono o tablet Android
Scarica il file dalla [pagina delle versioni](https://github.com/Emrodev/IPVIO-Stream/releases/latest) nel browser, aprilo e consenti l'installazione.
= Fire TV con Vega OS
**IPVIO qui non funziona.** Vega OS non è Android. Le app Android come questa non si possono installare su di esso.
= TV Samsung (Tizen) o TV LG (webOS)
**IPVIO qui non funziona.** Non esiste una versione per Samsung Tizen o LG webOS.
= Apple TV
**IPVIO qui non funziona.** Non esiste una versione per Apple TV.
! Serve Android 7.0 o successivo.
Vuoi essere sicuro del file? [Verifica l'APK](verify-apk).
Prossimo passo: [aggiungi la tua playlist](add-playlist).

=== add-playlist | start | m3u,xtream,stalker,mac,login,link,url,portale,demo,aggiungi playlist,quale link,user agent,identificativo,numero di serie,device id,paesi,riordinare,drm,clearkey,widevine,incompleta
# Aggiungi la tua playlist
IPVIO è solo un player. I canali vengono dalla tua playlist.
! L'app non contiene canali, film o serie, e non possiamo darti un link. L'accesso ti viene dato dal tuo fornitore IPTV.
## Che cosa ti ha dato il fornitore?
? Scegli cosa hai
= Un indirizzo web (M3U)
1. Scegli [[Inserisci qui]], poi [[Link M3U]].
2. Digita l'indirizzo completo, con *http://* o *https://*.
3. Scegli [[Aggiungi]].
= Server, nome utente e password (Xtream)
1. Scegli [[Inserisci qui]], poi [[Xtream-Login]].
2. Inserisci server, nome utente e password. Le maiuscole contano.
3. Scegli [[Aggiungi]].
= Indirizzo del portale e indirizzo MAC (Stalker)
1. Scegli [[Inserisci qui]], poi [[Portale Stalker]].
2. Inserisci l'indirizzo del portale e l'indirizzo MAC, per esempio *00:1A:79:12:34:56*.
3. Scegli [[Aggiungi]].
Il portale rifiuta l'accesso? Apri [[Avanzato]] e cambia *Campi vuoti: Automatico* in *Campi vuoti: Invia vuoto*. Fallo solo se il tuo fornitore lo richiede o se l'accesso altrimenti non riesce.
= Un file
Scegli [[Inserisci qui]], poi [[File dal dispositivo]]. Se la tua TV non ha un selettore di file, [invia il file dal telefono](phone-setup).
= Ancora niente
Scegli [[Continua senza playlist]]. Si apre una demo con canali di esempio, così puoi dare un'occhiata prima. Non viene salvato nulla.
{img:add-playlist|La schermata Aggiungi playlist}
## Digitare è troppo lungo?
Scansiona il codice QR accanto al modulo e [scrivi dal telefono](phone-setup). È il modo più semplice.
## Scegli solo ciò che ti serve
L'app chiede quali paesi e categorie caricare. All'inizio è tutto selezionato: togli quello che non vuoi. L'app parte così più in fretta e usa meno memoria. Puoi cambiarlo dopo in [[Impostazioni > Playlist > Scegli i contenuti]].
## Casi particolari
- **Il tuo fornitore accetta solo una certa app:** apri [[Avanzato]] e imposta l'identificativo su *Identificativo: personalizzato*. Più tardi lo trovi in [[Impostazioni > Playlist > Modifica]].
- **Canali protetti:** i canali con ClearKey funzionano. Widevine e PlayReady no. Questi flussi non si possono scaricare.
- **Troppo nella lista:** [[Impostazioni > Playlist > Riordina la playlist]] ti aiuta a fare ordine. [Come funziona](categories-languages)
- **Il tuo server di casa:** [Jellyfin e Tvheadend](own-servers)
Non si carica? Vai a [La playlist non si carica](playlist-not-loading).
[Ottieni il massimo da IPVIO](best-setup)

=== best-setup | start | impostazioni migliori,consigli,trucchi,consigliato,primi passi,configurare,ottimizzare,personalizzare,blog,come usare,profilo bambini,elenco dei passi
# Ottieni il massimo da IPVIO
Configura l'app una volta, nell'ordine giusto, e sembrerà fatta apposta per te.
! IPVIO Stream non fornisce alcun contenuto. Senza un fornitore IPTV non ci sono canali, film o serie. L'app è solo un lettore.
Non devi fare tutto. Prendi quello che ti piace e salta il resto. Poco tempo? I passi da 1 a 3 fanno la differenza maggiore.
## 1. Aggiungi la playlist e tieni solo quello che guardi
Senza playlist non c'è niente da vedere, quindi [aggiungila per prima](add-playlist). Poi fai subito ordine. Quali lingue parli? Quali categorie non aprirai mai? Tutto quello che lasci fuori rende l'app più veloce e ordinata.
- Hai cambiato idea? Scegli di nuovo con [[Playlist > Scegli i contenuti]] nelle impostazioni.
- Nascondi singole categorie in [[Impostazioni > Generi e categorie > Mostra e nascondi categorie]], oppure fatti aiutare da [[Impostazioni > Playlist > Riordina la playlist]].
- Decidi ogni quanto aggiornare la playlist in [[Impostazioni > Playlist > Aggiorna automaticamente]]. Una volta al giorno è un buon inizio.
## 2. Usa il telefono, non il telecomando
Ordinare, scrivere e scegliere i preferiti è molto più veloce sul telefono. Apri [[Ricerca dal telefono]] in fondo al menu e scansiona il codice QR. Non serve nessuna app. [Come collegare il telefono](phone-setup)
{img:shots/29-phone-setup-s|Configurazione sul telefono: playlist, categorie, squadre preferite e chiavi API}
## 3. Ti piacciono film e serie? Inserisci le chiavi API
Le chiavi sono gratuite e portano locandine, descrizioni, valutazioni e sottotitoli. Molti extra più sotto richiedono la chiave TMDB. Inseriscile sul telefono in [[Configurazione > Chiavi API]] o sulla TV in [[Impostazioni > Chiavi API]].
| Chiave | Cosa ottieni |
| TMDB | Locandine, descrizioni, cast, trailer, Discover e categorie intelligenti |
| OMDb | Valutazioni di IMDb e Rotten Tomatoes |
| OpenSubtitles, SubDL | [Sottotitoli da scaricare](find-subtitles) |
| MDBList | Altre valutazioni, per esempio Metacritic e Letterboxd |
Poi riavvia l'app una volta. [Dove trovare le chiavi](posters-ratings)
## 4. Film e serie come piacciono a te
- **Discover:** indica il tuo umore e il tempo che hai, e ti propone titoli dalla tua playlist. Ottimo per trovare film che non sapevi di avere. Attivalo in [[Impostazioni > Discover]].
- **Categorie intelligenti:** rapine, prigione, viaggi nel tempo, slasher e molte altre che i generi normali non hanno. Le trovi in [[Impostazioni > Generi e categorie > Categorie intelligenti]].
- **Titoli puliti:** [[Impostazioni > Generi e categorie > Pulisci i titoli]] nasconde i prefissi come *DE |* davanti ai nomi.
- **Ami gli anime?** Attiva la [[Sezione anime]]. Avrà una sua voce nel menu. L'interruttore è nella pagina delle categorie intelligenti.
- **Bambini in casa?** La [[Sezione bambini]], nella stessa pagina, mostra solo titoli per bambini e famiglie fino all'età che scegli.
- **Le tue liste:** importa la tua watchlist di Letterboxd o la tua MyAnimeList, oppure collega Trakt, in [[Impostazioni > Importa e Trakt]].
- **Subito alle categorie:** non ti servono le pagine iniziali di Film e Serie? Attiva [[Film e serie direttamente alle categorie]] in [[Impostazioni > Generale > All’avvio]].
{img:shots/13-discover-suggestion-s|Discover propone un titolo dalla tua playlist}
! L'area bambini non è un blocco. Il resto dell'app resta aperto. Per un'area chiusa, aggiungi un [profilo bambini](profiles-parental).
**Lo streaming si ferma di continuo?** Usa il pulsante di download nella pagina di un film o di un episodio e guardalo più tardi senza pause di caricamento. Scarica solo ciò che ti è permesso e controlla le condizioni del tuo fornitore.
## 5. Metti in ordine la TV in diretta
1. Sul telefono apri [[Configurazione > Categorie Live TV]]. Sposta in alto le tue categorie e nascondi le altre.
2. Cerca i tuoi canali sul telefono e tocca la stella. Ora sono nei tuoi [preferiti](favorites). Sulla TV, invece, tieni premuto **OK** sul canale.
3. Non ti servono le categorie dell'app per sport, film, documentari, bambini, notizie e musica? Disattiva [[Categorie di genere in Live TV]] in [[Impostazioni > TV in diretta e guida > Canali]].
4. Nella stessa pagina, [[Raggruppa le qualità dei canali]] decide se HD, FHD e 4K di un canale stanno in una sola riga.
5. Hai un tuo indirizzo XMLTV? Inseriscilo in [[Impostazioni > TV in diretta e guida > Guida TV]]. Riempie i vuoti della guida TV.
6. Scegli quali pulsanti del player vedere, e in che ordine, in [[Impostazioni > TV in diretta e guida > Controlli]].
{img:shots/03-live-list-s|L'elenco dei canali nella TV in diretta}
## 6. Crea il tuo Sports Hub
Partite in diretta, calendario, campionati e classifiche in un solo posto. Diventa davvero bello quando mostra solo il tuo sport.
1. In [[Impostazioni > Sports Hub > Sport]] disattiva tutti gli sport che non guardi. [[Competizioni]] fa lo stesso per singoli campionati e coppe.
2. Apri lo Sports Hub, vai alla tua squadra e scegli [[Aggiungi ai preferiti]]. Sul telefono è in [[Configurazione > Squadre preferite]].
3. Fai lo stesso con i tuoi campionati preferiti.
4. Con [[Personalizza Sports Hub]] ordini le schede o le nascondi. [Tutto sullo Sports Hub](sports-hub)
{img:shots/34-sports-favorites-s|Le tue squadre e i tuoi campionati nello Sports Hub}
Non guardi affatto lo sport? Nascondi lo Sports Hub nel menu, vedi il passo 8.
## 7. Imposta audio e sottotitoli una volta sola
Trovi tutto in [[Impostazioni > Audio e sottotitoli]].
- Scegli la tua lingua in [[Traccia audio]]. L'app poi la seleziona da sola.
- Preferisci la versione originale? Attiva [[Prima la lingua originale]].
- Vuoi sempre i sottotitoli? Imposta [[Sottotitoli]] su [[Sempre attivi]] e scegli la lingua.
- Scegli dimensione, colore e sfondo in [[Stile sottotitoli]]. Vedi subito il risultato.
## 8. Rendila bella
Vedi l'app ogni giorno, quindi scegli qualcosa che ti piace.
- **Colori e stile:** [[Impostazioni > Design e colore]]. I [[Temi pronti]] cambiano tutto l'aspetto in un colpo solo.
- **Menu:** nascondi quello che non usi mai e ordina il resto in [[Impostazioni > Menu]].
- **Schermata iniziale:** scegli le tue righe in [[Impostazioni > Personalizza la home]].
{img:shots/24-design-colour-s|Design e colore con anteprima dal vivo}
## 9. Alcune impostazioni che vale la pena guardare
- **Trailer:** nelle nuove installazioni sono spenti. Attivali per la schermata iniziale o per la pagina di un film o di una serie in [[Impostazioni > Generale > Trailer]].
- **Niente salvaschermo:** [[Tieni lo schermo acceso mentre navighi]], in [[Impostazioni > Generale > Controlli]], tiene accesa la TV finché l'app è aperta. Comodo se esci un attimo dalla stanza. Di solito è già attivo.
- **DNS e VPN:** puoi impostare un tuo server DNS o [usare una VPN](vpn) in [[Impostazioni > Generale > DNS & VPN]]. Alla maggior parte delle persone non serve.
## 10. Più TV? Tienile sincronizzate
Collega Google Drive in [[Impostazioni > Backup > Google Drive]] e attiva *Live sync* su ogni dispositivo. Preferiti e cronologia saranno uguali ovunque. [Come configurare Google Drive](google-drive)
È tutto. Buona visione!

=== phone-setup | start | telefono,codice qr,telecomando,tastiera,digitare,scansiona,codice a 4 cifre,smartphone,ricerca,codice a 6 cifre,scrivere con il telefono,incollare,dettare,tasti colorati
# Usa il telefono per scrivere, cercare e controllare
Scansiona un codice QR e il telefono diventa tastiera e telecomando. Non serve nessuna app sul telefono.
## Collegati
1. Assicurati che telefono e TV siano sulla **stessa Wi-Fi**.
2. Sulla TV apri [[Ricerca dal telefono]] in fondo al menu. Su una TV nuova, usa il codice QR della schermata *Aggiungi playlist*.
3. Scansiona il codice QR con la fotocamera del telefono.
4. Inserisci il **codice a 6 cifre** mostrato sulla TV. Il telefono lo ricorda finché l'app sulla TV non viene riavviata.
{img:phone-remote|Il telecomando sul telefono}
## Cosa puoi fare
- **Telecomando:** frecce, OK, volume, canali, pausa e salti. Durante la riproduzione puoi anche cambiare audio e sottotitoli o cercare sottotitoli online.
- **Ricerca:** trova un film, una serie o un canale e avvialo sulla TV.
- **Configurazione:** aggiungi, modifica ed elimina playlist, ordina e nascondi categorie, inserisci chiavi API, assegna i tasti colorati, cambia la lingua.
## Scrivere sulla TV con la tastiera del telefono
1. Collega il telefono una volta, come sopra.
2. Sulla TV vai su un campo di testo, per esempio la ricerca.
3. Il telefono mostra *Scrivi con il telefono*. Scrivi, incolla o detta, poi scegli *Fatto*.
Password, chiavi e indirizzi già presenti sulla TV non vengono mai mostrati sul telefono. Quello che scrivi li sostituisce. Un PIN si inserisce solo con il telecomando della TV.
## Inviare una playlist dal telefono
Lascia aperta la pagina del telefono dopo aver inviato la playlist. Quando la TV chiede i contenuti, li scegli direttamente lì.
! Il collegamento resta nella tua rete domestica e non è cifrato. Non usarlo su una Wi-Fi pubblica.
La pagina non si apre? Vai a [La pagina del telefono non si apre](phone-page).

=== remote-keys | start | telecomando,tasti,pulsanti,pressione lunga,tieni premuto ok,menu,cambio canale,scorciatoia,numeri,tasti colorati,tasto rosso,verde,giallo,blu,assegnare,personalizzare i tasti,ripristinare i tasti
# Cosa fanno i tasti del telecomando
Il trucco più utile: tieni premuto OK. Quasi ovunque apre un menu.
{remote}
## Il trucco: tieni premuto OK
Tieni premuto **OK** per mezzo secondo su un canale, un film, una categoria o una lista. Si apre un menu con *Aggiungi ai preferiti*, *Sposta su* e altro. Se il telecomando ha un **tasto menu**, funziona anche quello.
## Mentre guardi la TV in diretta
| Tasto | Cosa succede |
| Su / Giù | Canale precedente o successivo |
| Sinistra | Elenco dei canali |
| Destra | Guida TV |
| OK | Mostra i comandi |
| Tieni premuto OK o premi 0 | Torna all'ultimo canale |
| Numeri | Vai a quel numero di canale |
| Rosso, verde, giallo, blu | All'inizio niente. La funzione la scegli tu |
## Mentre guardi un film
| Tasto | Cosa succede |
| Sinistra / Destra | Indietro o avanti |
| OK | Pausa e riprendi |
| Su / Giù | Mostra i comandi |
| Da 0 a 9 | Salta dal 0 % al 90 % |
Su e Giù ti sembrano invertiti? Cambialo in [[Impostazioni > TV in diretta e guida > Controlli]].
## Dai ai tasti la tua funzione
I tasti colorati, OK tenuto premuto, le frecce tenute premute nel player della TV in diretta e tasti come Info, Guida e Menu possono fare quello che vuoi.
1. Apri [[Impostazioni > Generale > Telecomando]].
2. Scegli un tasto, poi [[Premi]] o [[Tieni premuto]], poi la funzione. Per esempio *Ultimo canale*, *Modalità in incognito sì/no* o *Info tecniche (sempre visibili)*.
3. Manca il tuo tasto? Scegli [[Aggiungi tasto]] e premilo. Se non succede nulla, il dispositivo tiene quel tasto per sé.
Puoi assegnare i tasti colorati anche [sul telefono](phone-setup), in *Configurazione*, *Tasti colorati*. Solo lì puoi scegliere un canale o una categoria precisi.
Tenere premuto non funziona con il tuo telecomando? Premi il tasto due volte in fretta. Vale come tenere premuto.
! Qualcosa non funziona più? Tieni premuto **Indietro** per 5 secondi nel player. Tutti i tasti tranne quelli colorati tornano normali.
Nessun tasto registra. Per registrare usa il [pulsante di registrazione nel player](rewind-record).

=== favorites | watch | preferito,preferiti,cuore,elenco canali,lista propria,ordinare,ordine,spostare
# Salva i preferiti e crea le tue liste di canali
Tieni premuto OK su un canale. Tutto parte da lì.
## Aggiungere un canale ai preferiti
1. Vai al canale in **TV in diretta**.
2. Tieni premuto **OK**.
3. Scegli [[Aggiungi ai preferiti]].
Per un film o una serie, aprilo e scegli [[Aggiungi ai preferiti]] nella sua pagina.
{img:hold-ok-menu|Il menu dopo aver tenuto premuto OK su un canale}
## Ordinare i preferiti
Tieni premuto **OK** su un preferito e scegli [[Sposta su]] o [[Sposta giù]]. I tasti su e giù del telecomando seguono questo ordine.
## Creare una lista tua
1. Tieni premuto **OK** su un canale e scegli [[Nuova lista canali …]].
2. Dai un nome alla lista, per esempio *Bambini* o *Notizie*.
3. Sugli altri canali, tieni di nuovo premuto **OK** e aggiungili alla lista.
## Preferiti o La mia lista?
I **preferiti** (cuore) sono ciò che ti piace, canali compresi. **La mia lista** (segnalibro) serve per film e serie che vuoi guardare più tardi.

=== tv-guide | watch | epg,guida,programmazione,orari,cosa c'è,promemoria,recupero,archivio,promemoria automatico,ricordami,registrare più tardi,evento,pay per view,ppv
# Aprire e usare la guida TV
Vedi cosa va in onda ora e dopo, imposta promemoria e guarda i programmi passati.
## Aprire la guida
Mentre un canale è in riproduzione, premi **Destra**.
Non la vedi nel menu? All'inizio è nascosta. Mostrala in [[Impostazioni > Menu]].
{img:tv-guide|La guida TV}
## Nella guida
- **Sinistra / Destra:** programmi precedenti e successivi
- **Su / Giù:** canali
- **OK su un programma in onda:** guardalo
- **OK su un programma futuro:** imposta un promemoria
- **Tenere premuto OK su un programma futuro:** [registrarlo](rewind-record) o ricordarlo ogni volta
- **OK su un programma passato:** guardalo dall'archivio, se il canale ne ha uno
## Promemoria automatici
L'app può ricordarti da sola un programma, una squadra o un campionato.
1. Nella guida TV tieni premuto **OK** su un programma e scegli [[Ricorda automaticamente …]].
2. Oppure inserisci dei nomi in [[Impostazioni > TV in diretta e guida > Promemoria]].
L'app cerca solo mentre è aperta, e solo nella guida TV caricata.
## Canali di eventi senza guida
Alcuni canali hanno la partita e l'ora nel nome. Attiva [[Orari degli eventi dai nomi dei canali]] in [[Impostazioni > TV in diretta e guida > Canali]]. L'evento appare allora come un programma, e la TV in diretta riceve la categoria *Eventi per orario*.
! Il tuo fornitore decide quali canali hanno un archivio e quanti giorni indietro arriva.
La guida è vuota o sbagliata? Vai a [La guida TV è vuota o sbagliata](guide-empty).

=== rewind-record | watch | registrare,registrazione,pausa,riavvolgi,timeshift,buffer,usb,tasto rosso,programmare registrazione,timer,tempo di riavvolgimento,ore,fat32,4 gb,nas,webdav,registrazione interrotta
# Mettere in pausa, riavvolgere e registrare la TV in diretta
Ferma la TV in diretta, torna indietro o conserva un programma per dopo.
## Pausa e riavvolgimento
1. Apri [[Impostazioni > TV in diretta e guida > Riavvolgi e registra]].
2. Attiva [[Riavvolgi la TV in diretta]]. In [[Tempo di riavvolgimento]] scegli da 30 minuti a 4 ore, oppure lascia *In base al buffer* e scegli una [[Dimensione del buffer]]. 512 MB bastano per circa 10-20 minuti in HD.
3. Ora puoi mettere in pausa un canale in diretta e tornare indietro con i tasti di riavvolgimento.
4. [[Torna al live]] ti riporta al presente.
5. Per saltare lontano, mostra i comandi e sali alla barra con **Su**. Tieni premuto Sinistra o Destra e premi OK. Sul telefono tocca o trascina la barra.
Un'ora richiede circa 2-7 GB. Se lo spazio scarseggia, puoi tornare meno indietro. Con una chiavetta USB o una scheda SD, sceglila in [[Posizione del buffer]].
! Funziona con i normali flussi in diretta, non con i flussi HLS. Il buffer viene cancellato quando cambi canale, chiudi il player o lasci l'app per 5 minuti. Le registrazioni continuano.
## Registrare
1. Mentre un canale è in riproduzione, premi **OK** e scegli il pulsante rotondo [[Registra]]. Il tasto rosso del telecomando non registra.
2. Il programma viene registrato fino alla sua fine nella guida TV.
3. Lo trovi in [[TV in diretta > Registrazioni]].
Scegli una chiavetta USB in [[Posizione delle registrazioni]], nelle stesse impostazioni.
! Registrare un canale mentre ne guardi un altro richiede una seconda connessione presso il tuo fornitore. Le registrazioni nella cartella dell'app vengono eliminate quando la disinstalli.
## Programmare una registrazione
1. Nella guida TV tieni premuto **OK** su un programma futuro e scegli [[Registra]].
2. Se vuoi, aggiungi minuti prima e dopo il programma.
3. Tutte le registrazioni programmate sono in [[Impostazioni > TV in diretta e guida > Riavvolgi e registra]].
Lascia il dispositivo acceso e l'app aperta. Non abbiamo provato se un dispositivo registra anche in standby o con l'app chiusa. Non puoi ancora programmare un'intera serie.
## Copiare le registrazioni
Nella stessa pagina puoi copiare le registrazioni finite su Google Drive o in una [cartella di rete a casa](own-servers). La registrazione sul dispositivo resta. Durante la copia su Google Drive appare una notifica. Android 15 limita la durata di una copia.
## Una registrazione si interrompe o non parte
| Messaggio | Cosa fare |
| Memoria quasi piena | Libera spazio o scegli un altro posto |
| Il file ha raggiunto il limite di 4 GB (FAT32) | La chiavetta o la scheda è formattata in FAT32. Usa la memoria interna o una chiavetta con un altro formato |
| Impossibile registrare: meno di 300 MB liberi nella posizione di archiviazione | Elimina vecchie registrazioni o usa un'altra chiavetta |
| non salvata completamente (app o dispositivo chiusi?) | Lascia il dispositivo acceso mentre registra |

=== audio-subtitles | watch | lingua,traccia audio,doppiaggio,originale,sottotitoli,cc,dimensione del testo,stile,più lingue,lingua originale,ritardo,fuori sincrono
# Cambiare lingua e sottotitoli
Solo per questo film, oppure come predefinito per tutto.
## Mentre guardi
1. Mostra i comandi: premi **Su** o **Giù** in un film, **OK** nella TV in diretta.
2. Apri [[Audio e sottotitoli]].
3. Scegli la traccia audio e i sottotitoli. L'app ricorda la scelta per questo titolo.
{img:audio-subtitles|Audio e sottotitoli nel player}
## Imposta il tuo predefinito
Apri [[Impostazioni > Audio e sottotitoli]]. Scegli la traccia audio preferita, una seconda scelta e la lingua dei sottotitoli. Lì trovi anche dimensione, colore e sfondo dei sottotitoli.
Preferisci l'originale? Attiva [[Prima la lingua originale]]. I film partono allora nella lingua originale, se il tuo fornitore ce l'ha.
## Un titolo in più lingue
Nella sua pagina, [[Riproduci]] avvia la lingua più adatta a te. Con [[Lingua]] ne scegli un'altra. Per una serie, tieni premuto **OK** in quell'elenco per scegliere una lingua senza riprodurre. *Automatico* annulla la scelta.
## L'audio o i sottotitoli arrivano troppo presto o troppo tardi
Apri [[Impostazioni]] nel player e cambia [[Ritardo audio]] o [[Ritardo sottotitoli]]. Sui canali in diretta l'app corregge da sola i sottotitoli con l'orario sbagliato.
## Ti manca la tua lingua?
Il flusso offre solo ciò che il tuo fornitore ci ha messo. Se non ci sono sottotitoli, puoi [cercarli online](find-subtitles).

=== find-subtitles | watch | subdl,opensubtitles,ricerca sottotitoli,senza chiave,scarica sottotitoli,limite giornaliero,cambiare ricerca,episodio sbagliato,eliminare chiave
# Cercare sottotitoli online
Il player può cercare sottotitoli su internet. Serve una chiave gratuita, una volta sola.
## Configuralo una volta
1. Crea un account gratuito su **subdl.com** e copia la tua **chiave API** dalla pagina del tuo account.
2. Sulla TV apri [[Impostazioni > Chiavi API > Sottotitoli]] e inseriscila in *SubDL*. La chiave è lunga, quindi [usa il telefono](phone-setup).
3. Premi [[Salva e verifica]]. Un *Chiave valida* verde significa che funziona.
## Cercare
1. Mentre il film è in riproduzione, apri [[Audio e sottotitoli]].
2. Scegli [[Cerca sottotitoli online]].
3. Scegli un risultato. La prossima volta l'app lo carica da sola.
Risultati sbagliati? Cambia il termine di ricerca sopra l'elenco, per esempio con un altro nome o con *S02E05*. Puoi cercare anche dal [telecomando sul telefono](phone-setup).
## Se non funziona
| Messaggio | Cosa fare |
| Nessuna chiave per la ricerca dei sottotitoli | Inserisci una chiave come descritto sopra |
| Limite giornaliero raggiunto | Aspetta domani oppure usa SubDL |
| Nessun risultato | Il servizio non ha sottotitoli per questo titolo o questa lingua |
Anche OpenSubtitles funziona, ma il suo accesso gratuito è molto limitato.

=== sports-hub | watch | sport,calcio,partite,risultati,punteggi,diretta,classifica,campionato,squadra,avviso gol,inizio,eliminazione diretta,multipartita,filtro,nascondere risultati,spoiler
# Sports Hub: partite, risultati e i tuoi canali
Vedi quale partita c'è adesso, su quale dei tuoi canali, e aprila con un tasto.
! Risultati e calendari arrivano da dati pubblici, soprattutto da ESPN. Possono arrivare tardi o mancare. Le partite che puoi vedere dipendono dalla tua playlist.
## Configurarlo
1. In [[Impostazioni > Sports Hub > Sport]] spegni ogni sport che non guardi. [[Competizioni]] fa lo stesso per campionati e coppe. Molti di quelli minori sono spenti all'inizio, per esempio pugilato, freccette, rugby e MotoGP.
2. Apri lo Sports Hub e aggiungi le tue squadre e i tuoi campionati ai preferiti.
3. Scegli [[Personalizza Sports Hub]]. In [[Modelli]] imposti tutto in un passo, per esempio [[Prima il live]] o [[Le mie squadre]].
Ti piaceva di più l'hub di prima? Scegli [[Classica]] in [[Impostazioni > Sports Hub > Vista dello Sports Hub]].
## Guardare una partita
- **OK su una partita:** apre la sua pagina con eventi, statistiche e classifica. [[Guarda in diretta]] avvia il canale.
- **Più canali:** i canali nelle tue lingue vengono prima. L'app usa le tue lingue audio e la lingua dell'app.
- **Canale sbagliato o nessuno?** Apri la partita e scegli [[Assegna canale]].
- **Più partite insieme:** nella scheda *Diretta* scegli [[Diretta gol]]. Ogni partita richiede una propria connessione presso il tuo fornitore.
- **Altre partite mentre guardi:** apri *Partite in corso* nel menu del player della TV in diretta. OK passa a quella partita.
## Mostrare solo quello che puoi vedere
Apri il pulsante del filtro in alto nell'hub.
- [[Sui miei canali]] mostra solo le partite trasmesse da uno dei tuoi canali.
- [[Nelle mie lingue]] mostra solo le partite su un canale nelle tue lingue.
- [[Salva questo filtro]] conserva la tua scelta con un nome. Un tasto la richiama. Tieni premuto **OK** su di essa per rinominarla o eliminarla.
L'elenco è vuoto? Scegli [[Reimposta filtri]]. L'app legge la lingua dai nomi del tuo fornitore, quindi può mancare o essere sbagliata.
## Trovare una squadra o guardare avanti
- **Ricerca:** la lente in alto trova squadre, competizioni, partite e programmi sportivi.
- **Tutta la settimana:** nella scheda *Calendario* cambia [[Giorno]] in [[Settimana]].
- **Partite di coppa:** la pagina di una coppa o di un torneo ha la scheda [[Fase a eliminazione]] appena quella fase inizia.
- **Partite combattute:** [[Ora avvincenti]] nella panoramica mostra le partite combattute poco prima della fine, per ora solo NBA, NHL e football universitario.
## Promemoria e avvisi gol
1. Attiva [[Risultati live]] in [[Impostazioni > Sports Hub]]. Senza, non ci sono avvisi.
2. In [[Avvisi]] scegli cosa vuoi sapere. [[Ricordami]] imposta con quanto anticipo: 5, 10, 15 o 30 minuti prima dell'inizio.
3. La competizione deve essere attiva. Il campionato di una squadra preferita conta sempre.
Partite e programmi segnati ti vengono ricordati anche con l'app chiusa. Il dispositivo deve essere acceso e l'app ha bisogno del permesso per le notifiche.
Gli avvisi arrivano prima del gol sul tuo schermo? Aumenta [[Ritardo]] nella stessa pagina.
## Niente spoiler
Attiva [[Nascondi i risultati]] in [[Impostazioni > Sports Hub > Schede di Sports Hub]]. Vale anche per la pagina di una partita finita e per il telecomando sul telefono. [[Mostra risultato]] mostra una sola partita. I titoli delle notizie possono comunque rivelare i risultati.
## Se manca qualcosa
? Cosa non va?
= Nessuna partita o nessun risultato
1. [[Risultati live]] è attivo in [[Impostazioni > Sports Hub]]?
2. La competizione è attiva in [[Competizioni]]?
3. Alcune competizioni minori non hanno il minuto in diretta e si caricano lentamente.
= Nessun canale per una partita
L'app confronta la partita con la tua guida TV e i nomi dei canali. La tua [guida TV è vuota](guide-empty)? Allora trova di meno. Puoi sempre usare [[Assegna canale]].
= Manca «Ora avvincenti»
Appare solo durante una partita combattuta, e mai con [[Nascondi i risultati]] attivo.

=== live-tv | watch | tv in diretta,elenco canali,cercare canale,nuovi canali,qualità,hd,4k,logo,picture in picture,vista multipla,visti di recente,pulsanti del player,incognito,schermo nero
# Ottieni di più dalla TV in diretta
Trova i canali più in fretta e sistema il player come piace a te.
## Trovare un canale
- **Cercare nell'elenco:** scegli [[Cerca canali]] sopra l'elenco dei canali. Funzionano anche più parole, per esempio *4K UK*. [[Chiudi]] mostra di nuovo tutto l'elenco.
- **Solo categorie o solo con archivio:** usa [[Solo categorie]] e [[Solo catch-up]] sopra il campo di testo.
- **Nuovi canali:** la categoria [[Nuovo]] mostra ciò che il tuo fornitore ha aggiunto negli ultimi 7 giorni. Appare solo se c'è qualcosa di nuovo.
## Qualità di un canale
[[Raggruppa le qualità dei canali]] riunisce HD, FHD e 4K di un canale in una riga. Tieni premuto **OK** sul canale per scegliere un'altra qualità. Con [[Qualità da tutte le categorie]] il menu mostra anche quelle delle altre categorie. Entrambi sono in [[Impostazioni > TV in diretta e guida > Canali]].
## Loghi e generi
Nella stessa pagina:
- [[Aggiungi loghi dei canali]] aggiunge i loghi mancanti. Per un solo canale, tieni premuto **OK** e scegli [[Logo proprio]].
- [[Usa dati aperti dei canali]] mette più canali nei generi e riconosce più canali per adulti.
Entrambi sono spenti all'inizio e caricano elenchi del progetto libero iptv-org.
## Sistemare il player
- **Pulsanti:** apri [[Impostazioni]] nel player e scegli [[Disponi i pulsanti]]. OK prende un pulsante, Sinistra e Destra lo spostano, Su lo nasconde.
- **Posizione:** [[Posizione dei pulsanti]] in [[Impostazioni > TV in diretta e guida > Controlli]] sposta i pulsanti a sinistra, al centro o a destra.
- **Visti di recente:** nascondi la riga con [[Mostra «Visti di recente»]] nella stessa pagina.
- **Schermo nero tra un canale e l'altro?** Lascia attivo [[Mantieni l’ultima immagine al cambio canale]] in [[Impostazioni > Player > Sorgente e qualità]].
## Guardare altro nello stesso momento
- **Finestra piccola sopra altre app:** apri [[Impostazioni]] nel player e scegli [[Picture-in-picture Android]]. Oppure attiva [[Picture-in-picture premendo Home]] in [[Impostazioni > Player > Sorgente e qualità]]. Non tutti i dispositivi ce l'hanno.
- **Più canali:** scegli [[Vista multipla]] nella TV in diretta. Ogni canale richiede una propria connessione.
## Non lasciare tracce
L'[[Modalità in incognito]] è nel menu del player e in [[Impostazioni > Archiviazione > Cronologia]]. Mentre è attiva, l'app non ricorda nulla di ciò che guardi o cerchi. Finisce quando chiudi l'app.

=== movies-series | watch | film,serie,episodi,trailer,scaricare,episodio successivo,continua a guardare,stagioni,discover,offline,spoiler
# Film e serie: episodi, trailer e download
Piccole impostazioni per una lunga serata.
## Serie
- **Episodio successivo:** parte da solo. Dopo tre episodi senza premere tasti l'app chiede [[Stai ancora guardando?]]. Lo spegni con [[Chiedi dopo tre episodi]] in [[Impostazioni > Player > Intro e episodio successivo]].
- **Nessuna attesa tra gli episodi:** [[Precarica l’episodio successivo]] nella stessa pagina è attivo all'inizio. Non funziona con i portali Stalker.
- **Disposizione:** scegli [[Due colonne]], [[Classica]] o *TIVIM8* in [[Impostazioni > Vista > Pagina della serie]].
- **Niente spoiler:** [[Nascondi le immagini degli episodi]] nella pagina della serie copre le immagini.
## Continua a guardare
Tieni premuto **OK** su un titolo per toglierlo dalla riga. [[Annulla]] lo riporta per qualche secondo.
## Trailer
Nelle nuove installazioni nessun trailer parte da solo. Attivali in [[Impostazioni > Generale > Trailer]]. Nella schermata iniziale puoi anche tenere premuto **OK** su un titolo e scegliere [[Trailer]]. Senza chiave TMDB ci sono trailer solo se il tuo fornitore Xtream li invia.
## Download
1. Apri il film o la serie e scegli [[Scarica]].
2. Lo trovi nel menu in [[Download]]. Si guarda senza internet.
3. In [[Impostazioni > Download]] scegli il posto, solo Wi-Fi e [[Elimina automaticamente]] dopo 14, 30 o 90 giorni.
Ogni profilo ha i suoi download. I flussi protetti non si possono scaricare. Scarica solo ciò che ti è permesso.
## Trovare qualcosa di nuovo
- **Discover** propone titoli dalla tua playlist. Con [[Mi piace]] e [[Non mi piace]] impara i tuoi gusti. Serve una [chiave TMDB](posters-ratings).
- **Dettagli mentre sfogli:** sulla TV la griglia mostra sopra le locandine anno, genere, valutazione e descrizione del titolo evidenziato.

=== posters-ratings | setup | tmdb,omdb,mdblist,chiave api,niente locandine,copertine,imdb,valutazione,trailer,descrizione,eliminare chiave,togliere chiave,trakt,letterboxd
# Ottieni locandine, descrizioni e valutazioni
Mancano le immagini? Due chiavi gratuite risolvono il problema.
## Ti serve?
Con un accesso Xtream l'app spesso riceve immagini e descrizioni dal tuo fornitore. Con un semplice indirizzo M3U di solito non ce ne sono. Allora aiuta una chiave TMDB.
## TMDB: locandine, cast, trailer
1. Crea un account gratuito su [themoviedb.org](https://www.themoviedb.org/signup) ed effettua l'accesso.
2. Apri la foto del profilo, poi **Settings > API**, e richiedi una chiave per uso personale.
3. Copia la **API Key** di 32 caratteri. Non il *Read Access Token*, che è lungo.
4. Sulla TV apri [[Impostazioni > Chiavi API]], inseriscila sotto *TMDB* e premi [[Salva e verifica]].
5. Riavvia l'app una volta.
## OMDb: valutazioni IMDb e Rotten Tomatoes
1. Richiedi una chiave **GRATUITA** su [omdbapi.com](https://www.omdbapi.com/apikey.aspx).
2. Clicca il **link di attivazione** nell'e-mail. Senza, la chiave non funziona.
3. Inseriscila sotto *OMDb* in [[Impostazioni > Chiavi API]].
## Cambiare o eliminare una chiave
Le chiavi sono mostrate come testo, così puoi controllarle. La **X** rossa dietro una chiave la elimina.
! Scrivere chiavi con il telecomando non è divertente. [Apri la pagina sul telefono](phone-setup) e incollale. Le chiavi restano sul tuo dispositivo.

=== categories-languages | setup | nascondi,categorie,lingua,filtro,gruppi,troppi canali,straniero,generi,fare ordine,pulire,prefisso,ordinare,più recenti prima,bambini,anime,categorie intelligenti,urdu,bengalese,portoghese
# Nascondi le categorie e le lingue che non ti servono
Migliaia di canali stranieri? Tieni solo i tuoi.
## Carica solo le tue lingue
1. Apri [[Impostazioni > Generi e categorie > Lingue dei contenuti]].
2. Disattiva le lingue che non ti servono, oppure scegli [[Solo la mia lingua]].
3. La playlist si ricarica. Ora è più piccola e più veloce.
L'app legge la lingua dai nomi delle categorie, per esempio *TR |*. I nomi che non conosce restano visibili.
## Fare ordine in un colpo solo
1. Apri [[Impostazioni > Playlist]] e scegli [[Riordina la playlist]].
2. Rispondi alle domande: paesi per la TV in diretta, categorie fatte solo di righe divisorie, nomi leggibili, doppioni, loghi.
3. Non cambia nulla finché non scegli [[Applica]]. [[Annulla il riordino]] riporta tutto com'era.
## Nascondi singole categorie
Apri [[Impostazioni > Generi e categorie > Mostra e nascondi categorie]]. Cerca un nome, per esempio *Sport*, e disattiva o attiva tutti i risultati insieme. Funziona subito.
Con molte categorie è più rapido [sul telefono](phone-setup), sotto *Configurazione*.
{img:hide-categories|Mostra e nascondi categorie}
## Ordina per genere
[[Generi automatici]] ordina film e serie in Drammatico, Commedia, Anime e così via. Serve una [chiave TMDB](posters-ratings) e la prima volta richiede qualche minuto.
## Categorie intelligenti, anime e bambini
In [[Impostazioni > Generi e categorie > Categorie intelligenti]] trovi raccolte come rapine o viaggi nel tempo. [[Sezione anime]] e [[Sezione bambini]] aggiungono una propria voce di menu. Tutte richiedono una chiave TMDB, e l'app chiede prima di caricare qualcosa.
## Nomi più corti
[[Impostazioni > Generi e categorie > Pulisci i titoli]] nasconde sigle come *DE |* o *NF -* davanti ai nomi. Puoi aggiungere le tue.
## Ordinare i titoli
- **Una categoria:** usa il pulsante [[Questa categoria]] sopra le locandine. [[Come ovunque]] lo annulla.
- **Tutte le categorie:** apri le impostazioni rapide nell'intestazione e usa [[Ordine dei titoli]]. [[Ordine delle categorie]] ordina i nomi delle categorie.

=== design-menu | setup | colore,tema,dimensione del testo,carattere,più grande,barra laterale,menu,ordine,schermata iniziale,tagliato,overscan,icona dell'app,logo,design pronti,stile delle schede,pagina della serie,ripristinare impostazioni
# Cambia l'aspetto, la dimensione del testo e il menu
Rendilo più grande, più calmo o semplicemente tuo.
| Vuoi | Vai a |
| Rendere tutto più grande o più piccolo | [[Impostazioni > Design e colore > Dimensione display]] |
| Cambiare i colori | [[Impostazioni > Design e colore > Tema colore]] |
| Scegliere uno stile più calmo | [[Impostazioni > Design e colore > Stile]] |
| Cambiare tutto l'aspetto in un passo | [[Impostazioni > Design e colore > Temi pronti]] |
| Scegliere un'altra icona dell'app | [[Impostazioni > Design e colore > Icona dell'app]] |
| Cambiare la disposizione della pagina della serie | [[Impostazioni > Vista > Pagina della serie]] |
| Avere schede dei canali colorate | [[Impostazioni > TV in diretta e guida > Canali > Stile delle schede]] |
| Sistemare un'immagine tagliata ai bordi | [[Impostazioni > Design e colore > Regola il bordo dello schermo]] |
| Ordinare o nascondere voci del menu | [[Impostazioni > Menu]] |
| Scegliere le righe della schermata iniziale | [[Impostazioni > Personalizza la home]] |
| Spostare il menu a destra o in alto | [[Impostazioni > Menu > Posizione]] |
{img:design|Design e colore}
Design pronti: 8 completi cambiano colori, carattere e stile, 15 cambiano solo i colori. Alcuni dispositivi mostrano la nuova icona solo dopo un riavvio.
## Qualcosa è andato storto?
Ogni pagina delle impostazioni ha in fondo [[Ripristina questa pagina]]. Ripristina tutte le impostazioni di quella pagina e nessun'altra. [[Impostazioni > Ripristina tutto]] lo fa per tutte le pagine. Playlist, preferiti e cronologia restano.

=== profiles-parental | setup | bambini,figli,pin,adulti,18,profilo,chi guarda,blocco,profilo bambini,controllo genitori,immagine del profilo,pin dimenticato,età consigliata,profilo principale
# Profili e controllo parentale
Preferiti separati per ciascuno, e un PIN per i contenuti per adulti.
## Aggiungere un profilo
1. Apri [[Impostazioni > Profili]] e scegli [[Aggiungi profilo]].
2. Attiva [[Chiedi all'avvio: chi guarda?]] se l'app deve chiederlo ogni volta.
3. Con [[Scegli immagine]] dai un'immagine al profilo.
Ogni profilo ha la sua cronologia, i suoi preferiti, i suoi download e il suo controllo genitori. Anche Trakt si collega per ogni profilo. La playlist è uguale per tutti. Se elimini un profilo, spariscono tutti i suoi dati.
## Aggiungere un profilo bambini
Un profilo bambini mostra solo film e serie fino all'età che scegli e i canali che selezioni tu. Non ci sono menu né impostazioni.
1. Inserisci una [chiave TMDB](posters-ratings). Senza, l'app non conosce le età consigliate.
2. Apri [[Impostazioni > Profili]] e scegli [[Aggiungi profilo bambini]]. Scegli l'età massima.
3. Imposta un PIN per il profilo principale, se non ce l'ha. **Scrivilo da qualche parte.**
4. Scegli [[Consenti classificazioni per età]], poi [[Scegli i canali per bambini]].
Per uscire, scegli [[Esci dal profilo bambini]] e inserisci il PIN del profilo principale. Vale anche dopo un riavvio.
! PIN dimenticato? L'unica via d'uscita è cancellare i dati dell'app nelle impostazioni del dispositivo e poi ripristinare un [backup](backup-transfer). Quindi fanne uno prima. Il profilo bambini blocca solo questa app, non la TV.
## Nascondere i contenuti per adulti
1. Apri [[Impostazioni > Controllo parentale]].
2. Attiva [[Nascondi contenuti per adulti]].
3. Scegli [[Imposta PIN]] così che nessuno possa disattivarlo di nuovo.
! Il filtro cerca parole come *XXX*, *Adult* o *18+* nei nomi. Non può prendere tutto. Controllalo tu prima che i bambini usino l'app.
## Bloccare gli altri profili
Dai un PIN al tuo profilo con [[Aggiungi PIN]]. Si potrà aprire solo con quel PIN. L'app deve chiederlo a ogni avvio? Attiva [[Chiedi sempre il PIN all’avvio]].

=== boomer-mode | setup | semplice,facile,genitori,nonni,anziani,riquadri grandi,uscire,bloccato,modalità semplice,boomer mode,modalità anziani,pin dimenticato
# Modalità semplice: facilissima per genitori e nonni
Riquadri grandi, niente menu, niente ricerca. Tu la prepari, loro scelgono e basta. Nelle versioni precedenti si chiamava *Boomer Mode*.
## Configurarlo
1. Apri [[Impostazioni > Modalità semplice]].
2. Usa [[Scegli i canali]] per scegliere i canali. Senza scelta si mostrano i tuoi preferiti.
3. Scegli film e serie e la dimensione dei riquadri.
4. Inizia con [[Avvia la modalità semplice]].
{img:boomer-mode|La modalità semplice}
## Come uscirne
Scegli [[Esci dalla modalità semplice]] in fondo, oppure tieni premuto **Indietro per 10 secondi**. Se [[PIN per uscire]] è attivo, inserisci il PIN. Sul telefono tieni premuto il titolo in alto.

=== autostart | setup | avvio con la TV,accensione,apri automaticamente,permesso,ultimo canale,canale di avvio,mostra sopra altre app,adb,nessuna pagina di impostazioni
# Apri l'app quando si accende la TV
E vai direttamente al tuo canale, se vuoi.
## Avvio con la TV
1. Apri [[Impostazioni > Generale > All’avvio]] e attiva [[Apri all'avvio del dispositivo]].
2. Se manca un permesso, scegli [[Apri impostazione]] e consenti *Mostra sopra le altre app* per IPVIO Stream.
3. Non si apre nulla? Scegli [[Istruzioni]]. L'app mostra allora la procedura a mano, con un comando per il computer (adb).
4. Torna nell'app. Controlla il permesso da sola.
! Alcuni dispositivi, per esempio certi modelli di Fire TV, lo bloccano ancora. L'app non può cambiarlo.
## Avvio con un canale
- **L'ultimo canale:** attiva *Riproduci l'ultimo canale all'avvio* in [[Impostazioni > Generale]].
- **Sempre lo stesso canale:** tieni premuto **OK** sul canale e scegli [[Imposta come canale di avvio]].

=== vpn | setup | vpn,wireguard,kill switch,conf,indirizzo ip,dns,ricollegare,vpn scollegata,tunnel
# Usare una VPN nell'app
Fai passare il traffico dal tuo fornitore VPN, con il tuo file WireGuard.
## Configurarla
1. Scarica un **file WireGuard** (.conf) dal tuo fornitore VPN. I file OpenVPN non funzionano.
2. Apri [[Impostazioni > Generale > DNS & VPN]].
3. Scegli [[Scegli file WireGuard]], oppure [[Avvia import via Wi-Fi]] per inviare il file dal telefono.
4. Scegli [[Collega VPN]] e accetta la domanda di Android.
! L'app non contiene un servizio VPN. Non l'abbiamo provata su tutti i dispositivi.
## Due interruttori utili
- [[Connetti all’avvio dell’app]]: l'app si collega da sola a ogni avvio.
- [[Kill switch]]: senza la VPN questa app non usa internet. Copre solo questa app, non i player esterni, le altre app o il dispositivo.
Entrambi sono spenti all'inizio. Funzionano meglio insieme.
## Se qualcosa non funziona
? Cosa mostra la TV?
= «VPN disconnessa»
Il tuo traffico non passa più dalla VPN. Spesso un'altra app VPN ha preso il posto, perché Android ne permette solo una alla volta. Chiudila e scegli [[Riconnetti]].
= «Il server VPN non risponde»
L'app al momento non ha internet.
1. Scegli [[Riconnetti]].
2. Ancora niente? Il server è guasto o il file è vecchio. Scarica dal tuo fornitore VPN un file per un altro server.
= «Nome del server VPN non trovato»
Controlla internet sulla TV. Se le altre app funzionano, scarica un nuovo file dal tuo fornitore VPN.
= «VPN non connessa»
Il kill switch blocca internet per l'app. Scegli [[Riconnetti]], oppure [[Continua senza VPN]] se ora non ti serve.
= «La VPN non è riuscita a connettersi. Vedi Impostazioni > Generale > DNS & VPN.»
L'app non è riuscita a collegarsi all'avvio. Apri la pagina e scegli [[Collega VPN]]. Forse Android chiede di nuovo il permesso.
= L'app avvisa che il file non invia tutto il traffico attraverso la VPN
Il file copre solo una parte del traffico. Il kill switch allora non protegge del tutto. Chiedi al tuo fornitore VPN un file per tutto il traffico.
= Niente video, elenchi o immagini con il kill switch attivo
La VPN non è collegata. Allora non partono nemmeno i video da un server di casa. Anche registrazioni e aggiornamenti con l'app chiusa si fermano.

=== own-servers | setup | jellyfin,tvheadend,nas,webdav,cartella di rete,smb,server di casa,server multimediale,proprio server
# Il tuo server: Jellyfin, Tvheadend, cartella di rete
Solo per chi ha un server in casa, per esempio su un computer o un NAS.
Trovi tutto in [[Impostazioni > Playlist > Server personali]].
! Queste funzioni non sono state provate con tutti i server. [Faccelo sapere](report-problem) se qualcosa non va.
## Jellyfin: i tuoi film e le tue serie
1. Scegli [[Apri Jellyfin]].
2. Inserisci l'indirizzo, per esempio *192.168.1.10:8096*, il tuo nome e la password.
3. Scegli un film o un episodio. Parte da dove ti eri fermato sul server.
L'app legge soltanto: i tuoi progressi non tornano a Jellyfin.
## Tvheadend: TV da antenna, cavo o satellite
Aggiungi l'elenco canali di Tvheadend come playlist M3U, per esempio *http://192.168.1.10:9981/playlist/channels*. La guida TV arriva da sola. L'accesso con nome e password non è supportato.
## Cartella di rete per le registrazioni
1. Scegli [[Imposta cartella]].
2. Inserisci l'indirizzo WebDAV, per esempio *http://192.168.1.10/webdav/recordings*, e l'accesso.
3. Con [[Copia automaticamente le registrazioni]] ogni registrazione finita viene copiata, solo su Wi-Fi o LAN.
Le condivisioni Windows (SMB) non funzionano. Con *http* invece di *https*, accesso e registrazione attraversano la rete senza cifratura.

=== backup-transfer | setup | backup,ripristino,tv nuova,spostare,secondo dispositivo,trasferire,esportare,password del backup,cifrato,ripristinare playlist,password dimenticata,chiavetta usb
# Spostare tutto su una TV nuova
Porta con te playlist, preferiti e cronologia. Non serve un account.
## Sulla vecchia TV
1. Apri [[Impostazioni > Backup > Telefono (Wi-Fi)]].
2. Scegli [[Avvia il trasferimento via Wi-Fi]] e scansiona il codice QR con il telefono.
3. Vuoi portare con te le playlist? Sulla TV scegli [[Consenti le playlist con password]] e scrivi una password di almeno 8 caratteri.
4. Scarica il backup sul telefono.
## Sulla TV nuova
1. Installa l'app. Nella schermata *Aggiungi playlist* scegli [[Ripristina backup]], poi [[Da telefono o computer (Wi-Fi)]].
2. Carica il file dal telefono. Se contiene playlist, scrivi la password sulla TV. L'app si riavvia e tutto è lì.
Anche una schermata iniziale vuota offre [[Ripristina backup]], e più tardi lo trovi in [[Impostazioni > Backup]]. Per una chiavetta USB usa lì la scheda [[File]].
{img:backup|La pagina Backup}
! Senza la password nessuno può aprire le playlist nel backup. Le versioni prima della 1.7 non le ripristinano da un file così. I vecchi backup non sono cifrati e contengono le tue password. Non mandarli a nessuno.
## Cosa non c'è nel backup
Il PIN del controllo genitori, la chiave MDBList, le registrazioni, i download e l'icona dell'app. L'indirizzo della tua guida TV è solo nel backup cifrato su Google Drive.
Vuoi che più TV restino sempre sincronizzate? Usa [Google Drive](google-drive).

=== google-drive | setup | sincronizzare,cloud,google,più TV,sincronizzazione diretta,password,dispositivi,backup giornaliero,backup automatico,sincronizzare playlist,sincronizzare impostazioni,annullare sincronizzazione
# Tieni più TV sincronizzate con Google Drive
Preferiti e cronologia ti seguono di stanza in stanza.
## Collegare
1. Apri [[Impostazioni > Backup > Google Drive]].
2. Scegli [[Collega con Google]]. La TV mostra un codice.
3. Sul telefono apri **google.com/device**, inserisci il codice e conferma.
4. Attiva *Live sync*.
5. Ripeti su ogni TV.
*Live sync* e [[Backup automatico giornaliero]] sono due interruttori separati. Il backup giornaliero si è fermato dopo un aggiornamento? Riattivalo.
## Sincronizzare più di preferiti e cronologia
In [[Sincronizza altre aree]] puoi attivare anche playlist e accessi, le tue liste, le categorie nascoste, l'ordine, la guida TV, i profili e le impostazioni. Fallo su ogni TV.
- Le modifiche degli altri dispositivi valgono dal prossimo avvio. Con [[Riavvia ora]] subito.
- Qualcosa è andato storto? Scegli [[Annulla le ultime modifiche applicate]].
- La sincronizzazione non elimina mai playlist o profili.
## Anche le playlist?
Playlist e chiavi API vengono salvate solo se lo vuoi. Sono cifrate con una **password di sincronizzazione** di almeno 8 caratteri. Usa la stessa password su tutti i dispositivi.
! Se dimentichi la password di sincronizzazione, le playlist su Drive non si possono più leggere. Nemmeno da noi.
L'app vede solo la sua cartella *IPVIO Stream Sync* nel tuo Drive.

=== playlist-not-loading | fix | caricamento,errore,401,403,404,512,884,timeout,server non trovato,xtream,stalker,interrotto,incompleta,titoli mancanti dopo il caricamento,429,458
# La playlist non si carica
Il messaggio sulla TV ti dice già molto.
## Cosa mostra la TV?
? Scegli il tuo messaggio
= Accesso negato (401 o 403) {401 403}
Il server non accetta il tuo accesso.
1. Controlla nome utente e password lettera per lettera. Le maiuscole contano.
2. Controlla se il tuo abbonamento è ancora attivo.
3. L'accesso funziona in un'altra app? Allora [segnalalo a noi](report-problem). Alcuni fornitori bloccano alcune app.
Ancora rifiutato? Alcuni fornitori accettano solo un certo [identificativo](add-playlist). Con un portale Stalker prova *Campi vuoti: Invia vuoto*.
= Non trovato (404) o server non trovato {404 dns}
L'indirizzo è sbagliato o non più aggiornato.
1. Cerca errori di battitura, spazi e una porta mancante come *:8080*.
2. Chiedi al tuo fornitore l'indirizzo attuale.
= 512 o connessione rifiutata {512 refused}
Il server ti rifiuta. Di solito l'indirizzo è vecchio o bloccato. Chiedi al tuo fornitore l'indirizzo attuale.
= Timeout, nessuna connessione o 5xx {timeout 5xx}
1. Apri un'altra app, per esempio YouTube, per controllare la tua connessione.
2. Riavvia il router e la TV.
3. Se internet funziona, il fornitore ha un problema. Riprova tra un'ora.
= Il fornitore limita le connessioni (429, 458, 509) {429 458 509}
1. Chiudi IPVIO e gli altri player su tutti i tuoi dispositivi.
2. Aspetta un minuto e carica di nuovo la playlist.
= Il certificato non corrisponde, o la connessione sicura è fallita {tls}
Chiedi al tuo fornitore l'indirizzo attuale. Controlla anche che data e ora della TV siano corrette.
= Troppo grande per la memoria di questo dispositivo {memory}
Carica meno lingue. L'app lo propone direttamente con *Scegli lingue*. Altro in [Nascondi categorie e lingue](categories-languages).
= Poco spazio libero {storage}
Elimina le app inutilizzate sulla TV e riprova.
= Il portale non ha restituito canali {portal empty}
Controlla l'indirizzo MAC con il tuo fornitore. Di solito inizia con *00:1A:79*.
= La playlist è arrivata incompleta
Il fornitore ha inviato solo una parte della lista.
1. Chiudi l'app sugli altri dispositivi che usano lo stesso accesso.
2. Aspetta qualche minuto e ricarica la playlist.
3. Ancora incompleta? Elimina la playlist e aggiungila di nuovo. L'app riparte allora da zero.
= Carica all'infinito
Le playlist grandi possono richiedere diversi minuti la prima volta. Se per molto tempo non succede nulla, annulla e scegli solo le tue lingue e categorie.
## Ancora niente?
Prova l'accesso su un altro dispositivo. Se fallisce anche lì, solo il tuo fornitore può aiutarti.

=== channel-not-playing | fix | canale,schermo nero,non parte,connessione persa,nuovo tentativo,numero massimo di connessioni,401,403,458,offline,immagine bloccata,altro dispositivo,drm,widevine,riprova,altra fonte,guasto,kill switch
# Un canale o un film non si riproduce
Prima scopri se è un solo canale o tutti.
## Cosa succede?
? È un canale o tutto?
= Solo questo canale o questo film
Probabilmente il fornitore è offline.
1. Aspetta qualche minuto e riprova.
2. Tieni premuto **OK** sul canale e scegli un'altra [[Qualità]], se c'è.
3. Scegli [[Ricarica]] in [[Impostazioni > Playlist]]. Il fornitore potrebbe aver cambiato indirizzo.
= Tutti i canali
1. Controlla la connessione con un'altra app.
2. Stai guardando su un altro dispositivo? Molti abbonamenti permettono solo **una connessione**. Fermala lì e aspetta un minuto.
3. Controlla se il tuo abbonamento è scaduto: [[Impostazioni > Playlist]] mostra la data se il tuo fornitore la invia.
4. C'è una VPN attiva? Spegnila per provare, o accendila se il tuo fornitore la richiede. Con il [kill switch](vpn) attivo non parte nulla finché la VPN non è collegata.
5. Errore 403 su ogni canale, ma la playlist si carica? [Installa l'ultima versione](update-fails). Se resta, imposta un [identificativo](add-playlist) che il tuo fornitore accetta.
= I film funzionano, la TV in diretta no
Spesso sono occupate tutte le connessioni. Disattiva [[Anteprima in diretta nella schermata iniziale]] in [[Impostazioni > Player > Rete e frequenza dei fotogrammi]]. Usa una seconda connessione.
= C'è audio ma lo schermo è nero
Il tuo dispositivo potrebbe non supportare questo formato video. Prova una [[Qualità]] più bassa. Se hai attivato *Tunneled playback*, disattivalo.
= Continua a dire "Connection lost, retrying"
Il flusso si interrompe. Vai a [L'immagine scatta o si ferma](buffering).
= Dice «Forse un altro dispositivo sta usando la connessione – nuovo tentativo …»
1. Ferma gli altri dispositivi che usano lo stesso accesso.
2. Aspetta. L'app riprova da sola, con pause più lunghe.
= L'immagine si blocca, l'audio continua
L'app riavvia l'immagine da sola. Se succede spesso, scegli una [[Qualità]] più bassa.
= Il canale è protetto (DRM)
I canali con ClearKey funzionano. Widevine e PlayReady no, e l'app non può cambiarlo.
= Il canale ha un segnale di avviso o è sparito
Non è partito più volte. Con [[Impostazioni > Player > Sorgente e qualità > Riprova i canali guasti]] l'app prova questi canali una volta alla settimana. Lascialo spento se il tuo accesso permette una sola connessione e usi più dispositivi.
= Nessuna immagine o forti scatti anche con internet veloce
Attiva [[Impostazioni > Player > Sorgente e qualità > Decoder FFmpeg per video H.264]]. Funziona solo sui dispositivi che hanno questo decoder.
## Quale messaggio mostra la TV?
? Scegli il tuo messaggio
= Accesso negato (401 o 403) {401 403}
1. Controlla il tuo abbonamento. Potrebbe essere scaduto: [[Impostazioni > Playlist]] mostra la data se il tuo fornitore la invia.
2. Controlla nome utente e password. Il fornitore ti ha dato dati nuovi? Allora cambiali nella playlist.
3. Spegni la VPN per provare, oppure accendila se il tuo fornitore la richiede.
= Questo canale o titolo rifiuta l'accesso (403) {geo}
Il tuo accesso va bene. Questo spesso è disponibile solo in alcuni paesi o solo sul sito dell'emittente. Prova un altro canale. Se fallisce anche quello, guarda *Accesso negato*.
= Non esiste più (404 o 410) {404 410}
Il fornitore lo ha rimosso o spostato. Scegli [[Ricarica]] in [[Impostazioni > Playlist]] e riprova.
= Numero massimo di connessioni raggiunto (429, 458, 509) {429 458 509}
1. Chiudi IPVIO e gli altri player su tutti i tuoi dispositivi.
2. Aspetta un minuto e riprova.
3. Succede spesso? Disattiva [[Anteprima in diretta nella schermata iniziale]] in [[Impostazioni > Player > Rete e frequenza dei fotogrammi]]. Usa una seconda connessione.
= Il server rifiuta la connessione (512) {512}
L'indirizzo del server di solito è vecchio o bloccato. Chiedi al tuo fornitore l'indirizzo attuale.
= Il fornitore ha un problema (da 500 a 599) {5xx}
Qui puoi solo aspettare. Riprova più tardi o scegli un altro canale.
= Nessuna connessione con il fornitore {timeout}
1. Apri un'altra app, per esempio YouTube, per controllare la tua connessione.
2. Riavvia il router e la TV.
3. Internet funziona? Allora il server del fornitore è giù. Riprova più tardi.
= Il certificato non corrisponde {tls}
Chiedi al tuo fornitore l'indirizzo attuale. Controlla anche che data e ora della TV siano corrette.
= Questo dispositivo non può riprodurre il formato, o il flusso è difettoso {format}
1. Tieni premuto **OK** sul canale o sul titolo e scegli una [[Qualità]] più bassa, per esempio HD invece di 4K.
2. Se hai attivato *Tunneled playback*, disattivalo.
3. Prova un altro canale. Se fallisce solo questo, il flusso è rotto presso il fornitore.
= Il portale non ha restituito un indirizzo di riproduzione {portal}
Aspetta qualche minuto e riprova. Se persiste, chiedi al tuo fornitore se il tuo indirizzo MAC è ancora attivo.
! Il tuo messaggio non c'è? Vedi [Cosa significano i messaggi di errore](error-messages).
## I pulsanti sotto il messaggio
| Pulsante | Cosa fa |
| Riprova | Avvia di nuovo il canale o il titolo |
| Altra fonte | Prende un'altra fonte dello stesso titolo, se c'è |
| Canale precedente | Torna al canale che guardavi prima |
| Indietro | Chiude il player |
Se un canale non parte, questi pulsanti compaiono dopo circa 30-50 secondi. L'app continua a provare in sottofondo.

=== error-messages | fix | errore,codice,401,403,404,410,429,458,509,512,500,503,certificato,formato,difettoso,vpn scollegata,vpn non collegata,registrazione interrotta,incompleta,altro dispositivo,invia vuoto
# Che cosa significano i messaggi di errore
Trova il tuo numero o il tuo testo. La maggior parte degli errori viene dal fornitore, non dall'app.
| Messaggio | Significato | Cosa fare |
| 401 / 403 Accesso negato | Accesso sbagliato o abbonamento scaduto | Controlla l'accesso, chiedi al fornitore |
| 404 / 410 Non esiste più | Il canale o il titolo è stato rimosso | [Ricarica](playlist-not-loading) la playlist |
| 429 / 458 / 509 Numero massimo di connessioni | Troppi dispositivi contemporaneamente | Ferma gli altri dispositivi, aspetta un minuto |
| Forse un altro dispositivo sta usando la connessione – nuovo tentativo … | Il tuo accesso è usato su un altro dispositivo | Fermalo lì. L'app continua a provare |
| 512 Connessione rifiutata | Indirizzo del server vecchio o bloccato | Chiedi l'indirizzo attuale |
| Da 500 a 599 | Il fornitore ha un problema | Riprova più tardi |
| Nessuna connessione con il fornitore | Internet o il server sono offline | Controlla internet, router e VPN |
| Il certificato non corrisponde | L'indirizzo non corrisponde al server | Chiedi l'indirizzo attuale |
| Impossibile riprodurre questo formato video | Troppo per questo dispositivo | Scegli una qualità più bassa, HD invece di 4K |
| Il flusso è difettoso o non supportato | Flusso rotto | Prova un'altra qualità o un altro canale |
| Poco spazio libero | La TV è piena | Elimina le app inutilizzate |
| Contenuto troppo grande per la memoria | Playlist troppo grande | [Carica meno lingue](categories-languages) |
| La playlist è arrivata incompleta. Riprova più tardi. | Il fornitore ha inviato solo una parte | [Ricaricala più tardi](playlist-not-loading) |
| Il portale ha rifiutato l'accesso. Controlla l'indirizzo e l'indirizzo MAC. | L'indirizzo del portale o il MAC è sbagliato | Controlla entrambi, poi prova [*Invia vuoto*](add-playlist) |
| Registrazione interrotta | Memoria piena, limite di 4 GB o nessuna connessione | [Vedi le registrazioni](rewind-record) |
| VPN non connessa | Il kill switch blocca internet per l'app | [Ricollega la VPN](vpn) |
| VPN disconnessa | La VPN è terminata | [Ricollega la VPN](vpn) |
| Il server VPN non risponde | Il server VPN è guasto o sbagliato | [Prova un altro server](vpn) |
## Chi può risolverlo?
L'app mostra solo ciò che invia il tuo fornitore. Con 401, 403, 458, 512 e 5xx può aiutare solo il fornitore.

=== buffering | fix | scatti,ritardo,buffer,blocco,internet lento,cerchio di caricamento,4k,tremolio,wifi,canale di riserva,canale sostitutivo,lettura anticipata,cambiare qualità,film che si fermano
# L'immagine scatta o si ferma
Di solito è la connessione. Provala in quest'ordine.
## Test rapido
1. Prova **un altro canale**. Se quello va liscio, il primo canale è il problema.
2. Scegli una **qualità più bassa**. Il 4K richiede molta velocità.
3. Avvicina la TV al router o usa un **cavo di rete**.
4. Riavvia router e TV.
## Impostazioni che aiutano
| Impostazione | Dove |
| Buffer più grande | [[Impostazioni > Player > Rete e frequenza dei fotogrammi > Buffer (per internet lento)]] |
| Attendere di più dopo una pausa | [[Impostazioni > Player > Rete e frequenza dei fotogrammi > Tentativi automatici]], scegli *Di più* |
| Limitare la qualità | [[Impostazioni > Player > Sorgente e qualità]] |
| Passare da sola a un'altra qualità | [[Impostazioni > Player > Sorgente e qualità > TV in diretta: altra qualità se scatta]] |
| Caricare i film con più anticipo | [[Impostazioni > Player > Rete e frequenza dei fotogrammi > Precaricamento esteso per i film (beta)]] |
| Alleggerire una chiavetta debole | [[Impostazioni > Generale > Prestazioni del dispositivo > Dispositivo poco potente]] |
La lettura anticipata funziona solo con Android 8.1 o successivo e più di 3 GB di memoria. Copre le interruzioni brevi. Non aiuta se la tua connessione è sempre troppo lenta.
## Scegliere un tuo canale di riserva
Se un canale va a scatti, si blocca o non parte, l'app può passare a un canale che scegli tu.
1. Tieni premuto **OK** sul canale e scegli [[Scegli canale di riserva]].
2. Tieni premuto **OK** sull'altro canale e scegli *Usa come riserva per «…»*.
3. Attiva [[TV in diretta: altra qualità se scatta]], vedi la tabella sopra.
Puoi sceglierne fino a tre. L'app torna indietro solo quando cambi canale.
## Solo la sera?
Allora il fornitore o la tua linea internet sono sovraccarichi. Un buffer più grande aiuta un po'. Il resto dipende dal fornitore.
## L'immagine trema nei film, senza caricamento?
Attiva [[Adatta frequenza fotogrammi]] nella stessa pagina del player.

=== no-sound | fix | suono,audio,muto,basso,silenzio,volume,ac3,dts,dolby,soundbar,forte,fuori sincrono,ritardo audio,audio in anticipo,audio in ritardo,l'audio si ferma
# Niente audio, o l'audio è troppo basso
Spesso basta una traccia audio sbagliata.
## Nessun audio
? Dove manca l'audio?
= Solo nella schermata iniziale
È previsto. La piccola anteprima nella schermata iniziale è sempre muta.
= Su un canale o un film
Apri [[Audio e sottotitoli]] nel player e scegli **un'altra traccia audio**.
= In tutta l'app
1. Controlla volume e muto sulla TV **e** sulla soundbar.
2. Hai premuto muto sul telecomando del telefono? Premilo di nuovo.
3. Imposta [[Impostazioni > Audio e sottotitoli > Livellamento audio]] su *Disattivato* per provare.
4. Riavvia la TV.
= Anche nelle altre app
Allora il problema è la TV o il cavo. Controlla l'uscita audio nelle impostazioni della TV.
## Troppo basso, o le voci si capiscono male
Apri [[Impostazioni > Audio e sottotitoli > Livellamento audio]] e scegli *Clear speech*. *Night mode* rende più tranquille le scene forti.
## Audio e immagine non corrispondono
Apri [[Impostazioni]] nel player e cambia [[Ritardo audio]]. Vale per tutti i titoli su questo dispositivo.
## Il player va in pausa da solo
Un'altra app o un assistente vocale ha preso l'audio. Premi play per continuare.

=== guide-empty | fix | niente epg,guida vuota,programma sbagliato,orario sbagliato,xmltv,nessuna informazione,fuso orario,guide pubbliche,xz,gz,scostamento orario,un'ora di differenza,ore sbagliate,configura guida
# La guida TV è vuota o sbagliata
Tre cause diverse, tre rimedi rapidi.
? Cosa non va?
= La guida è vuota per tutti i canali
1. Aspetta qualche minuto dopo aver caricato la playlist.
2. Scegli [[Configura la guida]] nella guida vuota, oppure apri [[Impostazioni > TV in diretta e guida > Guida TV]], e scegli [[Ricarica]].
3. Ancora vuota? Forse il tuo fornitore non invia una guida. Se ha un **indirizzo XMLTV**, inseriscilo lì e scegli [[Salva e carica]]. Vanno bene i file che finiscono in .xml, .gz e .xz.
4. Nessun indirizzo? Scegli fino a tre paesi in [[Guide TV libere]] nella stessa pagina. Questa raccolta gratuita riempie i canali senza guida. Può sparire in qualsiasi momento.
= Solo alcuni canali sono vuoti o mostrano un altro programma
1. Tieni premuto **OK** sul canale.
2. Scegli [[Scegli guida TV …]].
3. Scegli il canale corrispondente, anche se il nome è un po' diverso.
= Tutti gli orari sono sfasati di ore
1. Controlla il [[Fuso orario]] in [[Impostazioni > Lingua e regione]].
2. [[Correggi automaticamente il fuso orario della guida TV]] è attivo in [[Impostazioni > TV in diretta e guida > Guida TV]]? L'app confronta allora la guida con la guida breve del tuo fornitore e mostra la correzione rilevata. Non cambia la tua guida TV.
= Gli orari sono sbagliati solo su un canale
1. Tieni premuto **OK** sul canale e scegli *Sfasamento orario nella guida TV …*.
2. Scegli la riga con il programma che è davvero in onda adesso.
= I canali di eventi non hanno una guida
L'app può leggere la partita e l'ora dal nome del canale. [Come attivarlo](tv-guide)

=== titles-missing | fix | mancanti,non trovato,cerca,canali spariti,serie,episodi,categorie mancanti,scomparso,nascosti dalla tua scelta,carica tutto,incompleta,filtro del portale,continua a cercare
# Mancano canali, film o serie
Spesso sono solo filtrati.
## Controlla in quest'ordine
1. **Lingue:** apri [[Impostazioni > Generi e categorie > Lingue dei contenuti]]. La lingua è attiva?
2. **Categorie:** la categoria è nascosta in [[Mostra e nascondi categorie]]?
3. **Controllo parentale:** [[Nascondi contenuti per adulti]] può nascondere titoli per errore.
4. **Scelta durante l'aggiunta:** guarda la tua playlist in [[Impostazioni > Playlist]]. C'è scritto che la tua scelta nasconde delle voci? Apri [[Scegli i contenuti]] e scegli [[Carica tutto]].
5. **Titoli guasti:** [[Nascondi titoli guasti]] è attivo in [[Impostazioni > Player > Sorgente e qualità]]?
6. **Aggiorna:** scegli [[Ricarica]] in [[Impostazioni > Playlist]].
## Ancora mancanti?
Scegli [[Ricarica la playlist da zero]] in [[Impostazioni > Playlist]]. I tuoi preferiti e accessi restano.
L'app ha detto che la playlist è arrivata incompleta? [Cosa fare allora](playlist-not-loading)
## Usi un portale Stalker
All'inizio l'app carica solo una parte di ogni categoria. Usa la **ricerca**: trova anche i titoli sul portale. La pagina di ricerca mostra a che punto è l'indice dei titoli. Puoi cercare in tutto anche prima che sia finito.
Un filtro in una categoria continua a cercare da solo. Se chiede, scegli [[Continua la ricerca]].
## La playlist sparisce dopo un riavvio
Aggiorna all'ultima versione, poi carica di nuovo la playlist. Se succede ancora, per favore [segnalalo](report-problem).

=== app-slow | fix | lenta,lag,lentezza,crash,memoria,fire tv stick,blocco,archiviazione,cache
# L'app è lenta o si chiude
Le chiavette piccole hanno poca memoria. Questi passi aiutano di più.
1. Apri [[Impostazioni > Generale > Prestazioni del dispositivo]] e scegli [[Dispositivo poco potente]]. Così si disattivano animazioni e anteprime.
2. Carica [meno lingue e categorie](categories-languages). Con playlist grandi è più utile di tutto il resto.
3. Riavvia la TV: staccala per dieci secondi.
4. Libera spazio. Elimina le app che non usi e svuota la cache in [[Impostazioni > Archiviazione > Cache]].
5. [Installa l'ultima versione](update-fails).
! Dopo un aggiornamento l'app ordina la playlist una volta in background. Lasciala aperta per qualche minuto.
Si chiude ancora? [Mandaci il report](report-problem). Mostra cosa è successo.

=== phone-page | fix | qr,la pagina non si apre,codice sbagliato,bloccato,non connesso,wifi,rete ospiti,codice a 6 cifre,chiede di nuovo il codice
# La pagina del telefono non si apre
Nella maggior parte dei casi, telefono e TV non sono sulla stessa rete.
## Controlla questo
1. Telefono e TV usano la **stessa Wi-Fi**. Non una rete ospiti, né i dati mobili.
2. **VPN spenta** sul telefono.
3. L'app è **aperta** sulla TV.
4. Digita a mano l'indirizzo sotto il codice QR, esattamente come mostrato e con *http://*.
| Messaggio | Cosa fare |
| Codice errato | Leggi di nuovo il codice a 6 cifre sulla TV. Cambia quando l'app viene riavviata |
| Bloccato | Troppi codici sbagliati. Aspetta un minuto |
| Il dispositivo non è connesso a una Wi-Fi | Collega prima la TV alla tua rete domestica |
## Ancora niente?
Alcuni router separano i dispositivi tra loro. Cerca *AP isolation* o *client isolation* nel router e disattivalo.

=== update-fails | fix | aggiornamento,installazione,firma,play protect,bloccato,dannoso,origini sconosciute,non installata
# Installa un aggiornamento, o sistema quello che non va
Playlist e preferiti restano quando installi sopra la vecchia versione.
## Aggiornare
1. Apri [[Impostazioni > Aggiornamenti]].
2. Scegli [[Cerca aggiornamento ora]], poi [[Scarica e installa]].
## Se fallisce
? Cosa dice la TV?
= Non consentito / app sconosciute
Consenti [[Install unknown apps]] per **IPVIO Stream** nelle impostazioni della TV. [Dove trovarlo](install).
= La firma non corrisponde
La versione installata viene da un'altra fonte. Prima [fai un backup](backup-transfer), poi disinstallala e installa la [versione ufficiale](install).
= Play Protect blocca l'app
Controlla di aver scaricato il file ufficiale. Se ti fidi, scegli [[Install anyway]] sotto *Più dettagli*. Alcuni box non offrono questa opzione. Per loro non abbiamo ancora una soluzione.
= Download incompleto o checksum errato
Controlla lo spazio libero e riprova. Se fallisce di nuovo, usa il codice Downloader **4200542**.
! Non disinstallare l'app senza backup. Disinstallando si cancellano playlist, preferiti e registrazioni.

=== report-problem | fix | bug,contatto,aiuto,supporto,reddit,github,segnala,diagnostica,log
# Segnala un problema
Nulla ha aiutato? Allora dobbiamo sapere cosa vede la tua TV.
## Ottieni il report
1. Apri [[Impostazioni > Diagnostica]].
2. Scegli [[Apri sul telefono]] e scansiona il codice QR.
3. Copia il testo sul telefono.
Il report non contiene indirizzi, nomi utente o password.
## Inviarlo
{report}
Scrivi cosa hai fatto, cosa è successo e quale dispositivo usi. **Non pubblicare mai l'indirizzo della tua playlist né il tuo accesso.**

=== privacy | about | privacy,dati,tracciamento,cookie,sicurezza,crittografia,trakt,archiviazione,password,vpn,kill switch,incognito,iptv-org,epgshare01,jellyfin,webdav,live sync
# Privacy e sicurezza
Che cosa fanno l'app e questo sito con i tuoi dati.
## L'app
IPVIO Stream è gratuita e open source (GPL-3.0). Non ha account propri né server propri. Lo sviluppatore non riceve i tuoi dati, e l'app non ha analisi né pubblicità.
## Ciò che resta sul tuo dispositivo
- Playlist e i loro dati di accesso, preferiti, cronologia, impostazioni e chiavi API sono salvati solo sul tuo dispositivo.
- Gli indirizzi delle playlist con i loro dati di accesso sono cifrati con il keystore di Android, dove il dispositivo ne ha uno. Senza keystore sono salvati senza cifratura.
- Un file di backup viene creato solo quando lo chiedi. Scegli tu dove va: un file, il telefono o il tuo Google Drive, se lo attivi. Le playlist in un backup sono cifrate con la tua password. I backup fatti prima della versione 1.7 non sono cifrati.
- «Continua a guardare» viene salvato e sincronizzato senza indirizzi dei flussi. I backup fatti con la versione 1.5.8 o precedente li contengono ancora, e con essi i tuoi dati di accesso. Elimina quei file.
- **Modalità in incognito:** mentre è attiva, l'app non salva cronologia, punti di ripresa, segni di visto né ricerche. Il tuo fornitore vede comunque cosa guardi.
## A cosa si collega l'app
- **Il tuo fornitore di playlist** riceve le richieste necessarie per riprodurre e elencare i contenuti.
- **GitHub**: l'app controlla lì gli aggiornamenti.
- **TMDB, OMDb e i servizi di sottotitoli** si usano solo con le chiavi che inserisci tu. Ricevono i titoli che cerchi. TheIntroDB non richiede chiavi.
- **MDBList** (facoltativo): con una chiave, l'app invia ID dei titoli e indirizzi delle liste a api.mdblist.com per ottenere valutazioni ed elementi delle liste. Senza chiave non viene inviato nulla. La chiave è cifrata sul dispositivo e non fa parte dei backup.
- **I server di riserva Xtream** ricevono l'accesso della loro playlist. Aggiungi solo indirizzi di cui ti fidi.
- **TMDB, categorie intelligenti e bambini** (facoltativo): con il tuo consenso l'app chiede a TMDB elenchi generali di titoli. Per l'area e il profilo bambini chiede anche l'età consigliata dei titoli per bambini e famiglie, tramite il loro numero TMDB.
- **iptv-org** (facoltativo, spento all'inizio): loghi e dati aperti dei canali. Quel server e i server dei loghi vedono il tuo indirizzo IP.
- **epgshare01.online** (facoltativo, spento all'inizio): guide TV pubbliche per i paesi che scegli. Quel server vede il tuo indirizzo IP.
- **I tuoi server** (facoltativo): Jellyfin riceve una volta il tuo nome e la password, il modello del dispositivo e la versione dell'app. Una cartella di rete riceve le tue registrazioni e l'accesso che inserisci. Password e chiavi di accesso non sono in nessun backup.
- **Google Drive** (facoltativo): backup e Live sync vanno in una cartella dell'app nel tuo Drive. Playlist, accessi e chiavi API ci arrivano solo cifrati con la tua password di sincronizzazione. I nomi di categorie nascoste, liste e profili, e le impostazioni, lì non sono cifrati.
- **Codici QR di aiuto:** la TV non invia nulla. Il link contiene l'argomento, il codice di errore, la lingua, la versione dell'app e il modello del dispositivo.
## Trakt (facoltativo)
IPVIO Stream usa Trakt, ma non è approvata né certificata da Trakt. È disattivata finché non la colleghi in [[Impostazioni > Importa e Trakt]].
- L'app legge i film e gli episodi che hai visto e la tua watchlist. **Legge soltanto** e non cambia mai il tuo account Trakt. Ogni profilo ha il suo collegamento.
- I titoli vengono confrontati con la tua playlist sul dispositivo. Non si invia nulla a nessuno tranne che a Trakt.
- Accedi su trakt.tv dal telefono. Trakt rimanda poi il telefono a una [pagina di questo sito](https://emrodev.github.io/IPVIO-Stream/trakt-callback/) che mostra solo un codice monouso e non salva né invia nulla.
- Il token di accesso e quello di aggiornamento sono cifrati con il keystore di Android. Senza keystore non viene salvato nulla e l'accesso viene rifiutato. I token non fanno parte del file di backup.
- [[Disconnetti Trakt]] nella stessa pagina revoca il token su Trakt e lo cancella dal dispositivo.
## Cosa devi sapere
- Le pagine del **telecomando sul telefono** usano HTTP semplice nella tua rete locale e sono protette solo da un codice a 6 cifre. Usale solo sulla tua Wi-Fi fidata. Chi ha il codice può per esempio vedere e cambiare gli indirizzi delle playlist, che possono contenere password. Altri nella stessa rete possono leggere quello che scrivi sul telefono.
- Le **connessioni non cifrate** sono consentite nell'app, perché molti fornitori IPTV trasmettono i flussi via HTTP semplice.
- **Problemi di certificato:** se un certificato non corrisponde al nome del server, l'app può passare da HTTPS a HTTP senza avvisare. Questo serve per l'accesso Stalker, quindi i dati di accesso possono essere inviati senza cifratura.
- **VPN:** il kill switch è spento all'inizio. Senza, il traffico continua senza VPN se il tunnel cade. Copre solo questa app, non i player esterni o altre app. [Altro sulla VPN](vpn)
- **Server DNS proprio:** il DNS normale invia non cifrati i nomi degli host visitati. Usa un indirizzo https per ricerche cifrate. L'impostazione non copre il flusso video.
Tutti i punti noti sono elencati nelle [note di sicurezza](https://github.com/Emrodev/IPVIO-Stream/blob/main/docs/SECURITY.md). Questa pagina ne è un riassunto, insieme alla [informativa sulla privacy](https://github.com/Emrodev/IPVIO-Stream/blob/main/docs/PRIVACY.md).
## Questo sito
- Nessun cookie, nessuna analisi, nessuna pubblicità. Pagine, caratteri e immagini arrivano tutti da questo sito.
- L'**archiviazione locale** del browser conserva una sola cosa: la lingua, se clicchi il selettore della lingua.
- L'**archiviazione di sessione** conserva versione dell'app, dispositivo e codice d'errore di un codice QR dell'app, per precompilare una segnalazione di problema. Il browser la cancella quando chiudi la scheda.
- La **ricerca** viene eseguita nel tuo browser.
- La **segnalazione di problema** non invia nulla da sola. Se scegli Reddit o GitHub, il tuo testo fa parte del link che si apre lì.
- Il sito è ospitato da **GitHub Pages**. GitHub riceve ciò che riceve ogni server web, come il tuo indirizzo IP e l'indirizzo della pagina, incluso ciò che un codice QR dell'app vi aggiunge. Vedi l'[informativa sulla privacy di GitHub](https://docs.github.com/en/site-policy/privacy-policies/github-general-privacy-statement).
## Domande
Chiedi su [GitHub](https://github.com/Emrodev/IPVIO-Stream/issues). Non pubblicare mai l'indirizzo della tua playlist né il tuo accesso.

=== verify-apk | about | verifica,apk,firma,certificato,sha-256,checksum,attestazione,autentico,ufficiale
# Verifica l'APK
Controlla che il tuo IPVIO-Stream.apk sia firmato dal progetto.
Ti serve un computer e il file scaricato. Il file ufficiale è nella [pagina delle versioni](https://github.com/Emrodev/IPVIO-Stream/releases/latest).
## Controllare il certificato
Ogni APK di release è firmato con il certificato del progetto. Il digest SHA-256 di quel certificato è:
```
e447a64b67fa17ad8caf0372e93e8b52fc9809b9e4c17c75e8477538ebe8b560
```
Per controllare un file scaricato:
```
apksigner verify --print-certs IPVIO-Stream.apk
```
La riga *certificate SHA-256 digest* deve mostrare il digest qui sopra. *apksigner* fa parte dei build-tools dell'Android SDK.
! Se il digest è diverso, non installare il file.
## Controllare la build (facoltativo)
Le release compilate da GitHub Actions hanno anche un'attestazione di provenienza, che mostra che il file è stato compilato da questo repository dal suo flusso di rilascio. Controllala con la [CLI di GitHub](https://cli.github.com/):
```
gh attestation verify IPVIO-Stream.apk --repo Emrodev/IPVIO-Stream
```
Le release pubblicate prima dell'aggiunta del passaggio di attestazione non hanno attestazione.
Prossimo passo: [installa l'app](install).

=== quick-start-tv | start | tv,primo avvio,telecomando,principiante,installazione,lista di prova,fire tv,google tv,android tv
# Avvio rapido sulla TV
Dall'installazione al primo canale, passo dopo passo. Ti servono solo la TV e il telecomando.
! IPVIO Stream non fornisce alcun contenuto. Senza un fornitore IPTV non ci sono canali, film o serie. L'app è solo un lettore.
Con il telefono è più veloce: scansiona il codice QR sulla TV e scrivi lì l'indirizzo. Gli altri passaggi restano uguali.
## 1. Procurati l'indirizzo della lista
Il tuo fornitore ti dà un indirizzo web (M3U), oppure un server, un nome utente e una password (Xtream). Senza uno di questi, l'app non mostra canali.
Vuoi solo provare? Usa la lista di prova pubblica: https://iptv-org.github.io/iptv/index.m3u
È una lista pubblica e gratuita di un progetto della comunità. Contiene circa 11.000 canali da internet, non solo esempi. Non la gestiamo noi, e molti canali smettono di funzionare o cambiano. Usala solo per provare l'app.
## 2. Installa l'app sulla TV
IPVIO Stream funziona su Fire TV, Google TV e Android TV. Ecco come installarla: [Installa l'app](install).
## 3. Apri Add playlist
Apri IPVIO Stream sulla TV e scegli [[Aggiungi playlist]].
{img:quick-add-playlist|Add playlist, choosing Enter it here}
## 4. Inserisci la playlist
Scegli [[Inserisci qui]], poi [[Link M3U]] (o [[Xtream-Login]]). Scrivi l'indirizzo o i dati di accesso con il telecomando. Scegli [[Aggiungi]]. Poi la TV mostra una finestra "Choose on the phone" con un codice QR. Puoi continuare anche senza telefono: scegli [[Scegli sul televisore]] per chiuderla e proseguire.
{img:quick-m3u-form|M3U link form on the TV}
{img:quick-url-typed|Address typed into the field, then Add}
{img:quick-choose-on-phone|Choose on the phone dialog, closed with Choose on the TV}
## 5. Scegli i paesi e carica i canali
La TV mostra la schermata «Di quali paesi vuoi guardare qualcosa?». All'inizio è tutto selezionato. Togli i paesi che non ti servono, poi scegli [[Carica]]. Con [[Scegli singole categorie]] scegli in modo più preciso, con [[Scegli sul telefono]] lo fai sul telefono, e [[Carica tutto]] salta la domanda. Meno paesi si caricano più in fretta. Poi aspetta che appaia l'elenco dei canali.
{img:quick-countries|The country screen}
## 6. Se non succede nulla
- **"Not found (404) or server not found"**: l'indirizzo è sbagliato, oppure la TV non raggiunge il server. Controlla l'indirizzo lettera per lettera. Dettagli: [La lista non si carica](playlist-not-loading).
