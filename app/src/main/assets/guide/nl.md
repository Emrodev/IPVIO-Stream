=== install | start | downloaden,apk,fire tv,firestick,google tv,android tv,downloader,4200542,vega
# De app installeren op Fire TV of Android TV
Twee minuten met de gratis app Downloader. Je hebt geen account nodig.
## Welk apparaat heb je?
? Kies je apparaat om te zien hoe je installeert
= Fire TV
Sommige nieuwe Fire TV-modellen draaien op Vega OS in plaats van Android. Android-apps zoals deze kunnen daarop niet worden geïnstalleerd.
1. Open de appstore op je tv en installeer **Downloader** (van AFTVnews).
2. Open Downloader en voer de code **4200542** in. Het app-bestand wordt gedownload.
3. De tv vraagt om toestemming. Sta [[Install unknown apps]] toe voor Downloader.
4. Kies **Install** en daarna **Open**.
**Waar is de toestemming?** Open [[Settings > My Fire TV > Developer options > Install unknown apps]] en zet Downloader aan. Zie je *Developer options* niet? Open [[My Fire TV > About]] en druk zeven keer op OK op de naam van je apparaat.
= Google TV, Android TV of Android-box
1. Open de appstore op je tv en installeer **Downloader** (van AFTVnews).
2. Open Downloader en voer de code **4200542** in. Het app-bestand wordt gedownload.
3. De tv vraagt om toestemming. Sta [[Install unknown apps]] toe voor Downloader.
4. Kies **Install** en daarna **Open**.
**Waar is de toestemming?** Open de instellingen van de tv en zoek naar [[Apps > Security & restrictions > Unknown sources]]. Zet Downloader aan. De namen verschillen een beetje per merk.
= Android-telefoon of -tablet
Download het bestand via de [releasepagina](https://github.com/Emrodev/IPVIO-Stream/releases/latest) in je browser, open het en sta de installatie toe.
= Fire TV met Vega OS
**IPVIO werkt hier niet.** Vega OS is geen Android. Android-apps zoals deze kunnen daarop niet worden geïnstalleerd.
= Samsung-tv (Tizen) of LG-tv (webOS)
**IPVIO werkt hier niet.** Er is geen versie voor Samsung Tizen of LG webOS.
= Apple TV
**IPVIO werkt hier niet.** Er is geen versie voor Apple TV.
! Je hebt Android 7.0 of nieuwer nodig.
Wil je zeker weten dat het bestand klopt? [Controleer de APK](verify-apk).
Volgende stap: [voeg je playlist toe](add-playlist).

=== add-playlist | start | m3u,xtream,stalker,mac,inloggen,link,url,portaal,demo,playlist toevoegen,welke link,user agent,identificatie,serienummer,device id,landen,opruimen,drm,clearkey,widevine,onvolledig
# Voeg je playlist toe
IPVIO is alleen een speler. De zenders komen uit je eigen playlist.
! De app bevat geen zenders, films of series, en wij kunnen je geen link geven. De inloggegevens krijg je van je IPTV-aanbieder.
## Wat heeft je aanbieder je gegeven?
? Kies wat je hebt
= Een webadres (M3U)
1. Kies [[Hier invoeren]] en daarna [[M3U-link]].
2. Typ het volledige adres, met *http://* of *https://*.
3. Kies [[Toevoegen]].
= Server, gebruikersnaam en wachtwoord (Xtream)
1. Kies [[Hier invoeren]] en daarna [[Xtream-Login]].
2. Voer server, gebruikersnaam en wachtwoord in. Hoofdletters tellen mee.
3. Kies [[Toevoegen]].
= Portaaladres en MAC-adres (Stalker)
1. Kies [[Hier invoeren]] en daarna [[Stalker-portaal]].
2. Voer het portaaladres en het MAC-adres in, bijvoorbeeld *00:1A:79:12:34:56*.
3. Kies [[Toevoegen]].
Weigert het portaal de aanmelding? Open [[Geavanceerd]] en zet *Lege velden: Automatisch* op *Lege velden: Leeg verzenden*. Doe dit alleen als je aanbieder het vereist of als aanmelden anders niet lukt.
= Een bestand
Kies [[Hier invoeren]] en dan [[Bestand van het apparaat]]. Heeft je tv geen bestandskiezer, [stuur het bestand dan vanaf je telefoon](phone-setup).
= Nog niets
Kies [[Verder zonder afspeellijst]]. Er opent een demo met voorbeeldzenders, zodat je eerst rond kunt kijken. Er wordt niets opgeslagen.
{img:add-playlist|Het scherm Playlist toevoegen}
## Typen duurt te lang?
Scan de QR-code naast het formulier en [typ op je telefoon](phone-setup). Dat is de makkelijkste manier.
## Kies alleen wat je nodig hebt
De app vraagt welke landen en categorieën hij moet laden. In het begin is alles gekozen: laat weg wat je niet wilt. De app start dan sneller en gebruikt minder geheugen. Later wijzig je dit onder [[Instellingen > Playlists > Inhoud kiezen]].
## Bijzondere gevallen
- **Je aanbieder accepteert alleen een bepaalde app:** open [[Geavanceerd]] en zet de identificatie op *Identificatie: eigen*. Later vind je die onder [[Instellingen > Playlists > Bewerken]].
- **Beveiligde zenders:** zenders met ClearKey werken. Widevine en PlayReady niet. Zulke streams kun je niet downloaden.
- **Te veel in de lijst:** [[Instellingen > Playlists > Playlist opruimen]] helpt je opruimen. [Zo werkt het](categories-languages)
- **Je eigen server thuis:** [Jellyfin en Tvheadend](own-servers)
Laadt hij niet? Ga naar [De playlist laadt niet](playlist-not-loading).
[Haal alles uit IPVIO](best-setup)

=== best-setup | start | beste instellingen,tips,trucs,aanbevolen,eerste stappen,instellen,optimaliseren,personaliseren,aanpassen,blog,hoe gebruik,kinderprofiel,stappenlijst
# Haal alles uit IPVIO
Stel de app één keer in, in de juiste volgorde, en hij voelt alsof hij voor jou is gemaakt.
! IPVIO Stream levert geen inhoud. Zonder IPTV-aanbieder zijn er geen zenders, films of series. De app is alleen een afspeelprogramma.
Je hoeft niet alles te doen. Neem wat je leuk vindt en sla de rest over. Weinig tijd? Stap 1 tot en met 3 maken het grootste verschil.
## 1. Voeg je playlist toe en hou alleen wat je kijkt
Zonder playlist is er niets te zien, dus [voeg die eerst toe](add-playlist). Ruim daarna meteen op. Welke talen spreek je? Welke categorieën open je nooit? Alles wat je weglaat, maakt de app sneller en overzichtelijker.
- Toch van gedachten veranderd? Kies opnieuw met [[Playlists > Inhoud kiezen]] in de instellingen.
- Verberg losse categorieën onder [[Instellingen > Genres & categorieën > Categorieën tonen en verbergen]], of laat [[Instellingen > Playlists > Playlist opruimen]] je helpen.
- Hoe vaak de playlist wordt vernieuwd, stel je in onder [[Instellingen > Playlists > Automatisch bijwerken]]. Eén keer per dag is een goed begin.
## 2. Pak je telefoon, niet de afstandsbediening
Sorteren, typen en favorieten kiezen gaat veel sneller op je telefoon. Open [[Zoeken met je telefoon]] onderaan het menu en scan de QR-code. Je hebt geen app nodig. [Zo verbind je je telefoon](phone-setup)
{img:shots/29-phone-setup-s|Instellen op de telefoon: playlists, categorieën, favoriete teams en API-sleutels}
## 3. Hou je van films en series? Voer de API-sleutels in
De sleutels zijn gratis en geven je posters, beschrijvingen, beoordelingen en ondertitels. Veel extra's hieronder hebben de TMDB-sleutel nodig. Voer ze in op je telefoon onder [[Instellen > API-sleutel]] of op de tv onder [[Instellingen > API-sleutel]].
| Sleutel | Wat je krijgt |
| TMDB | Posters, beschrijvingen, cast, trailers, Discover en slimme categorieën |
| OMDb | Beoordelingen van IMDb en Rotten Tomatoes |
| OpenSubtitles, SubDL | [Ondertitels om te downloaden](find-subtitles) |
| MDBList | Meer beoordelingen, bijvoorbeeld van Metacritic en Letterboxd |
Start de app daarna één keer opnieuw. [Waar je de sleutels krijgt](posters-ratings)
## 4. Films en series naar jouw smaak
- **Discover:** geef je stemming en je tijd op, en je krijgt suggesties uit je eigen playlist. Ideaal om films te vinden waarvan je niet wist dat je ze had. Zet het aan onder [[Instellingen > Discover]].
- **Slimme categorieën:** overvallen, gevangenis, tijdreizen, slashers en nog veel meer die bij gewone genres ontbreken. Je vindt ze onder [[Instellingen > Genres & categorieën > Slimme categorieën]].
- **Schone titels:** [[Instellingen > Genres & categorieën > Titels opschonen]] verbergt voorvoegsels zoals *DE |* voor de namen.
- **Animefan?** Zet de [[Animehoek]] aan. Die krijgt een eigen plek in het menu. De schakelaar staat op de pagina van de slimme categorieën.
- **Kinderen in huis?** De [[Kinderhoek]] op dezelfde pagina toont alleen kinder- en familietitels tot de leeftijd die je kiest.
- **Je lijsten:** haal je Letterboxd-watchlist of je MyAnimeList binnen, of verbind Trakt, onder [[Instellingen > Lijsten importeren]].
- **Direct naar de categorieën:** heb je de startpagina's van Films en Series niet nodig? Zet [[Films en series direct naar de categorieën]] aan onder [[Instellingen > Algemeen > Bij het opstarten]].
{img:shots/13-discover-suggestion-s|Discover stelt een titel uit je playlist voor}
! Het kindergedeelte is geen slot. De rest van de app blijft open. Wil je een afgesloten gedeelte, voeg dan een [kinderprofiel](profiles-parental) toe.
**Stopt de stream steeds?** Gebruik de downloadknop op de pagina van een film of aflevering en kijk later zonder laadpauzes. Download alleen wat je mag downloaden en bekijk de voorwaarden van je provider.
## 5. Ruim Live-tv op
1. Open op je telefoon [[Instellen > Live tv-categorieën]]. Zet je eigen categorieën bovenaan en verberg de andere.
2. Zoek je zenders op de telefoon en tik op de ster. Ze staan nu in je [favorieten](favorites). Op de tv hou je daarvoor **OK** ingedrukt op de zender.
3. Heb je de eigen categorieën van de app voor sport, films, documentaires, kinderen, nieuws en muziek niet nodig? Zet [[Genrecategorieën in Live tv]] uit onder [[Instellingen > Live-tv & gids > Zenders]].
4. Op dezelfde pagina bepaalt [[Zenderkwaliteiten bundelen]] of HD, FHD en 4K van een zender op één rij staan.
5. Heb je een eigen XMLTV-adres? Voer het in onder [[Instellingen > Live-tv & gids > Tv-programma]]. Het vult gaten in de tv-gids.
6. Welke spelerknoppen je ziet, en in welke volgorde, kies je onder [[Instellingen > Live-tv & gids > Bediening]].
{img:shots/03-live-list-s|De zenderlijst in Live-tv}
## 6. Bouw je eigen Sports Hub
Livewedstrijden, speelschema, competities en ranglijsten op één plek. Hij wordt pas echt goed als hij alleen jouw sport toont.
1. Zet onder [[Instellingen > Sports Hub > Sporten]] alle sporten uit die je niet kijkt. [[Competities]] doet hetzelfde voor losse competities en bekers.
2. Open de Sports Hub, ga naar je team en kies [[Aan favorieten toevoegen]]. Op de telefoon staat het onder [[Instellen > Favoriete teams]].
3. Doe hetzelfde met je favoriete competities.
4. Met [[Sports Hub aanpassen]] sorteer of verberg je de tabbladen. [Alles over de Sports Hub](sports-hub)
{img:shots/34-sports-favorites-s|Je teams en competities in de Sports Hub}
Kijk je helemaal geen sport? Verberg de Sports Hub in het menu, zie stap 8.
## 7. Stel geluid en ondertitels één keer in
Dit staat allemaal onder [[Instellingen > Geluid & ondertitels]].
- Kies je taal onder [[Audiospoor]]. De app neemt die dan vanzelf.
- Kijk je liever in het origineel? Zet [[Originele taal eerst]] aan.
- Wil je altijd ondertitels? Zet [[Ondertitels]] op [[Altijd aan]] en kies de taal.
- Grootte, kleur en achtergrond kies je onder [[Ondertitelstijl]]. Je ziet het resultaat meteen.
## 8. Maak hem mooi
Je ziet de app elke dag, dus kies iets wat je mooi vindt.
- **Kleuren en stijl:** [[Instellingen > Ontwerp en kleur]]. [[Kant-en-klare thema's]] veranderen het hele uiterlijk in één keer.
- **Menu:** verberg wat je nooit gebruikt en sorteer de rest onder [[Instellingen > Menu]].
- **Startscherm:** kies je rijen onder [[Instellingen > Startpagina aanpassen]].
{img:shots/24-design-colour-s|Ontwerp en kleur met livevoorbeeld}
## 9. Een paar instellingen die de moeite waard zijn
- **Trailers:** bij nieuwe installaties staan ze uit. Zet ze aan voor het startscherm of voor de pagina van een film of serie onder [[Instellingen > Algemeen > Trailer]].
- **Geen schermbeveiliging:** [[Scherm aan houden tijdens het bladeren]] onder [[Instellingen > Algemeen > Bediening]] houdt de tv wakker zolang de app open is. Handig als je even de kamer uit gaat. Normaal staat het al aan.
- **DNS en VPN:** onder [[Instellingen > Algemeen > DNS & VPN]] kun je een eigen DNS-server instellen of [een VPN gebruiken](vpn). De meeste mensen hebben dit niet nodig.
## 10. Meerdere tv's? Hou ze gelijk
Verbind Google Drive onder [[Instellingen > Back-up > Google Drive]] en zet op elk apparaat *Live sync* aan. Favorieten en geschiedenis zijn dan overal gelijk. [Zo stel je Google Drive in](google-drive)
Dat was het. Veel kijkplezier!

=== phone-setup | start | telefoon,qr-code,afstandsbediening,toetsenbord,typen,scannen,4-cijferige code,smartphone,zoeken,6-cijferige code,typen met telefoon,plakken,dicteren,kleurtoetsen
# Gebruik je telefoon om te typen, zoeken en bedienen
Scan een QR-code en je telefoon wordt toetsenbord en afstandsbediening. Er is geen app op de telefoon nodig.
## Verbinden
1. Zorg dat telefoon en tv op **hetzelfde wifi-netwerk** zitten.
2. Open op de tv [[Zoeken met je telefoon]] onderaan het menu. Gebruik op een nieuwe tv de QR-code op het scherm *Playlist toevoegen*.
3. Scan de QR-code met de camera van je telefoon.
4. Voer de **6-cijferige code** in die op de tv staat. De telefoon onthoudt hem tot de app op de tv opnieuw start.
{img:phone-remote|De afstandsbediening op de telefoon}
## Wat je daar kunt doen
- **Afstandsbediening:** pijltjes, OK, volume, zenders, pauzeren en springen. Tijdens het afspelen kun je ook geluid en ondertitels wijzigen of online ondertitels zoeken.
- **Zoeken:** zoek een film, serie of zender en start die op de tv.
- **Instellen:** playlists toevoegen, wijzigen en verwijderen, categorieën sorteren en verbergen, API-sleutels invoeren, kleurtoetsen instellen, de taal wijzigen.
## Op de tv typen met het toetsenbord van je telefoon
1. Verbind de telefoon één keer, zoals hierboven.
2. Ga op de tv naar een invoerveld, bijvoorbeeld het zoekveld.
3. De telefoon toont *Typen met je telefoon*. Typ, plak of dicteer en kies dan *Klaar*.
Wachtwoorden, sleutels en adressen die al op de tv staan, zie je nooit op de telefoon. Wat je typt, vervangt ze. Een pincode voer je alleen met de afstandsbediening in.
## Een playlist vanaf de telefoon sturen
Laat de telefoonpagina open nadat je de playlist hebt gestuurd. Vraagt de tv naar de inhoud, dan kies je die meteen daar.
! De verbinding blijft in je thuisnetwerk en is niet versleuteld. Gebruik hem niet op openbaar wifi.
Opent de pagina niet? Ga naar [De telefoonpagina opent niet](phone-page).

=== remote-keys | start | afstandsbediening,knoppen,toetsen,lang indrukken,ok ingedrukt houden,menu,zappen,snelkoppeling,cijfers,kleurtoetsen,rode toets,groen,geel,blauw,toewijzen,toetsen aanpassen,toetsen resetten
# Wat de knoppen van de afstandsbediening doen
De handigste truc: houd OK ingedrukt. Dan opent bijna overal een menu.
{remote}
## De truc: OK ingedrukt houden
Houd **OK** een halve seconde ingedrukt op een zender, film, categorie of lijst. Er opent een menu met *Naar favorieten*, *Omhoog* en meer. Heeft je afstandsbediening een **menuknop**, dan werkt die ook.
## Tijdens live-tv
| Knop | Wat er gebeurt |
| Omhoog / Omlaag | Vorige of volgende zender |
| Links | Zenderlijst |
| Rechts | TV-gids |
| OK | Bedieningselementen tonen |
| OK ingedrukt houden of 0 indrukken | Terug naar de laatste zender |
| Cijfers | Naar dat zendernummer gaan |
| Rood, groen, geel, blauw | In het begin niets. Je kiest zelf de functie |
## Tijdens het afspelen van een film
| Knop | Wat er gebeurt |
| Links / Rechts | Terug- of vooruitspoelen |
| OK | Pauzeren en verder |
| Omhoog / Omlaag | Bedieningselementen tonen |
| 0 tot 9 | Springen naar 0 % tot 90 % |
Zijn Omhoog en Omlaag voor jou verkeerd om? Dat wijzig je onder [[Instellingen > Live-tv & gids > Bediening]].
## Geef de toetsen je eigen functie
Kleurtoetsen, OK vasthouden, pijltjes vasthouden in de live-tv-speler en toetsen als Info, Gids en Menu kunnen doen wat jij wilt.
1. Open [[Instellingen > Algemeen > Afstandsbediening]].
2. Kies een toets, dan [[Indrukken]] of [[Vasthouden]], en dan de functie. Bijvoorbeeld *Laatste zender*, *Incognitomodus aan/uit* of *Technische info (blijft staan)*.
3. Staat je toets er niet bij? Kies [[Toets toevoegen]] en druk erop. Gebeurt er niets, dan houdt het apparaat die toets voor zichzelf.
Kleurtoetsen kun je ook [op je telefoon](phone-setup) instellen onder *Instellen*, *Kleurtoetsen*. Alleen daar kies je een bepaalde zender of categorie.
Werkt vasthouden niet met jouw afstandsbediening? Druk twee keer snel op de toets. Dat telt als vasthouden.
! Werkt er iets niet meer? Houd **Terug** in de speler 5 seconden vast. Alle toetsen behalve de kleurtoetsen werken dan weer normaal.
Geen enkele toets neemt op. Gebruik daarvoor de [opnameknop in de speler](rewind-record).

=== favorites | watch | favoriet,favorieten,hartje,zenderlijst,eigen lijst,sorteren,volgorde,verplaatsen
# Favorieten opslaan en je eigen zenderlijsten maken
Houd OK ingedrukt op een zender. Alles begint daar.
## Een zender als favoriet toevoegen
1. Ga naar de zender bij **Live-tv**.
2. Houd **OK** ingedrukt.
3. Kies [[Naar favorieten]].
Voor een film of serie open je die en kies je [[Naar favorieten]] op de pagina.
{img:hold-ok-menu|Het menu na OK ingedrukt houden op een zender}
## Je favorieten sorteren
Houd **OK** ingedrukt op een favoriet en kies [[Omhoog]] of [[Omlaag]]. De knoppen omhoog en omlaag op de afstandsbediening volgen deze volgorde.
## Een eigen lijst maken
1. Houd **OK** ingedrukt op een zender en kies [[Nieuwe zenderlijst …]].
2. Geef de lijst een naam, bijvoorbeeld *Kinderen* of *Nieuws*.
3. Houd bij andere zenders opnieuw **OK** ingedrukt en voeg ze aan de lijst toe.
## Favorieten of Mijn lijst?
**Favorieten** (hartje) zijn wat je mooi vindt, ook zenders. **Mijn lijst** (bladwijzer) is voor films en series die je later wilt zien.

=== tv-guide | watch | epg,gids,programma,schema,wat is er,herinnering,terugkijken,archief,automatische herinnering,herinner mij,later opnemen,evenement,pay-per-view,ppv
# De TV-gids openen en gebruiken
Zie wat er nu en straks is, zet herinneringen en bekijk gemiste programma's.
## De gids openen
Druk tijdens het afspelen van een zender op **Rechts**.
Staat hij niet in het menu? Die is in het begin verborgen. Toon hem onder [[Instellingen > Menu]].
{img:tv-guide|De TV-gids}
## In de gids
- **Links / Rechts:** eerdere en latere programma's
- **Omhoog / Omlaag:** zenders
- **OK op een lopend programma:** bekijk het
- **OK op een later programma:** zet een herinnering
- **OK vasthouden op een later programma:** [opnemen](rewind-record) of elke keer laten herinneren
- **OK op een gemist programma:** bekijk het uit het archief, als de zender dat heeft
## Automatische herinneringen
De app kan je vanzelf herinneren aan een programma, een team of een competitie.
1. Houd in de tv-gids **OK** vast op een programma en kies [[Automatisch herinneren …]].
2. Of voer namen in onder [[Instellingen > Live-tv & gids > Herinneringen]].
De app zoekt alleen zolang hij open is, en alleen in de geladen tv-gids.
## Evenementzenders zonder gids
Bij sommige zenders staan de wedstrijd en de tijd in de naam. Zet [[Tijden van evenementen uit zendernamen]] aan onder [[Instellingen > Live-tv & gids > Zenders]]. Het evenement verschijnt dan als programma, en live-tv krijgt de categorie *Evenementen op tijd*.
! Je aanbieder bepaalt welke zenders een archief hebben en hoeveel dagen terug het gaat.
Is de gids leeg of onjuist? Ga naar [De TV-gids is leeg of onjuist](guide-empty).

=== rewind-record | watch | opnemen,opname,pauzeren,terugspoelen,timeshift,buffer,usb,rode knop,opname plannen,timer,terugspoeltijd,uren,fat32,4 gb,nas,webdav,opname afgebroken
# Live-tv pauzeren, terugspoelen en opnemen
Stop live-tv, spoel terug of bewaar een programma voor later.
## Pauzeren en terugspoelen
1. Open [[Instellingen > Live-tv & gids > Terugspoelen en opnemen]].
2. Zet [[Live-tv terugspoelen]] aan. Kies onder [[Terugspoeltijd]] 30 minuten tot 4 uur, of laat *Op buffergrootte* staan en kies een [[Buffergrootte]]. 512 MB is genoeg voor ongeveer 10 tot 20 minuten in HD.
3. Nu kun je een live-zender pauzeren en met de terugspoeltoetsen terugspringen.
4. [[Terug naar live]] brengt je terug naar het heden.
5. Ver springen? Toon de bediening en ga met **Omhoog** naar de balk. Houd Links of Rechts vast en druk op OK. Op een telefoon tik of sleep je op de balk.
Een uur kost ongeveer 2 tot 7 GB. Raakt de opslag vol, dan kun je minder ver terug. Een usb-stick of sd-kaart kies je onder [[Opslaglocatie voor de buffer]].
! Dit werkt met gewone livestreams, niet met HLS. De buffer wordt gewist als je van zender wisselt, de speler sluit of de app 5 minuten verlaat. Opnames gaan door.
## Opnemen
1. Druk op **OK** terwijl een zender speelt en kies de ronde knop [[Opnemen]]. De rode toets van de afstandsbediening neemt niet op.
2. Het programma wordt opgenomen tot het einde, volgens de TV-gids.
3. Vind het onder [[Live-tv > Opnames]].
Kies een usb-stick bij [[Opslaglocatie voor opnames]], in dezelfde instellingen.
! Een zender opnemen terwijl je een andere kijkt, vraagt een tweede verbinding bij je aanbieder. Opnames in de map van de app verdwijnen als je de app verwijdert.
## Een opname plannen
1. Houd in de tv-gids **OK** vast op een later programma en kies [[Opnemen]].
2. Voeg eventueel minuten ervoor en erna toe.
3. Alle geplande opnames staan onder [[Instellingen > Live-tv & gids > Terugspoelen en opnemen]].
Laat het apparaat aan en de app open. We hebben niet getest of een apparaat ook vanuit stand-by of met gesloten app opneemt. Een hele serie plannen kan nog niet.
## Opnames kopiëren
Op dezelfde pagina kopieer je voltooide opnames naar Google Drive of naar een [netwerkmap thuis](own-servers). De opname op het apparaat blijft. Tijdens het kopiëren naar Google Drive zie je een melding. Android 15 beperkt hoelang één kopie mag duren.
## Een opname stopt of start niet
| Melding | Wat te doen |
| Opslag bijna vol | Maak ruimte vrij of kies een andere plek |
| Bestand heeft de grens van 4 GB bereikt (FAT32) | De stick of kaart is geformatteerd met FAT32. Gebruik de interne opslag of een stick met een ander formaat |
| Opnemen niet mogelijk: minder dan 300 MB vrij op de opslaglocatie | Verwijder oude opnames of gebruik een andere stick |
| niet volledig opgeslagen (app of apparaat afgesloten?) | Laat het apparaat aan tijdens de opname |

=== audio-subtitles | watch | taal,audiospoor,nasynchronisatie,origineel,ondertitels,cc,lettergrootte,stijl,meerdere talen,originele taal,vertraging,niet synchroon
# Taal en ondertitels wijzigen
Alleen voor deze film, of als standaard voor alles.
## Tijdens het kijken
1. Toon de bedieningselementen: druk op **Omhoog** of **Omlaag** bij een film, op **OK** bij live-tv.
2. Open [[Audio & ondertitels]].
3. Kies het audiospoor en de ondertitels. De app onthoudt je keuze voor deze titel.
{img:audio-subtitles|Audio en ondertitels in de speler}
## Je standaard instellen
Open [[Instellingen > Geluid & ondertitels]]. Kies je favoriete geluidsspoor, een tweede keuze en de taal van de ondertitels. Grootte, kleur en achtergrond van de ondertitels staan daar ook.
Liever het origineel? Zet [[Originele taal eerst]] aan. Films starten dan in hun originele taal als je aanbieder die heeft.
## Eén titel in meerdere talen
Op de pagina start [[Afspelen]] de taal die het best bij je past. Met [[Taal]] kies je een andere. Bij een serie houd je in die lijst **OK** vast om een taal te kiezen zonder af te spelen. *Automatisch* maakt de keuze ongedaan.
## Geluid of ondertitels komen te vroeg of te laat
Open [[Instellingen]] in de speler en wijzig [[Vertraging geluid]] of [[Vertraging ondertitels]]. Bij livezenders corrigeert de app ondertitels met een verkeerde klok vanzelf.
## Je taal ontbreekt?
De stream biedt alleen wat je aanbieder erin heeft gezet. Zijn er geen ondertitels, dan kun je [online naar ondertitels zoeken](find-subtitles).

=== find-subtitles | watch | subdl,opensubtitles,ondertitels zoeken,geen sleutel,ondertitels downloaden,daglimiet,zoekterm wijzigen,verkeerde aflevering,sleutel verwijderen
# Ondertitels online zoeken
De speler kan op internet naar ondertitels zoeken. Je hebt eenmalig een gratis sleutel nodig.
## Eenmalig instellen
1. Maak een gratis account aan op **subdl.com** en kopieer je **API-sleutel** van je accountpagina.
2. Open op de tv [[Instellingen > API-sleutel > Ondertitels]] en voer de sleutel in bij *SubDL*. De sleutel is lang, dus [gebruik je telefoon](phone-setup).
3. Druk op [[Opslaan en controleren]]. Een groene *Sleutel geldig* betekent dat het werkt.
## Zoeken
1. Open [[Audio & ondertitels]] terwijl de film speelt.
2. Kies [[Ondertitels online zoeken]].
3. Kies een resultaat. De volgende keer laadt de app het vanzelf.
Verkeerde resultaten? Wijzig de zoekterm boven de lijst, bijvoorbeeld in een andere naam of *S02E05*. Je kunt ook zoeken op de [afstandsbediening op je telefoon](phone-setup).
## Als het niet werkt
| Melding | Wat te doen |
| Geen sleutel voor de ondertitelzoeker | Voer een sleutel in zoals hierboven beschreven |
| Daglimiet bereikt | Wacht tot morgen of gebruik SubDL |
| Geen resultaten | De dienst heeft geen ondertitels voor deze titel of taal |
OpenSubtitles werkt ook, maar de gratis toegang is erg beperkt.

=== sports-hub | watch | sport,voetbal,wedstrijden,uitslagen,scores,live,stand,competitie,team,doelpuntmelding,aftrap,knock-out,meerdere wedstrijden,filter,uitslagen verbergen,spoiler
# Sports Hub: wedstrijden, uitslagen en je zenders
Zie welke wedstrijd nu bezig is, op welke van je zenders, en open hem met één druk.
! Uitslagen en schema's komen uit openbare gegevens, meestal van ESPN. Ze kunnen laat zijn of ontbreken. Welke wedstrijden je kunt kijken, hangt af van je playlist.
## Instellen
1. Zet onder [[Instellingen > Sports Hub > Sporten]] elke sport uit die je niet kijkt. [[Competities]] doet hetzelfde voor competities en bekers. Veel kleinere staan eerst uit, bijvoorbeeld boksen, darts, rugby en MotoGP.
2. Open de Sports Hub en voeg je teams en competities toe als favorieten.
3. Kies [[Sports Hub aanpassen]]. Onder [[Sjablonen]] stel je alles in één stap in, bijvoorbeeld [[Eerst live]] of [[Mijn teams]].
Vond je de oude hub fijner? Kies [[Klassiek]] onder [[Instellingen > Sports Hub > Weergave van de Sports Hub]].
## Een wedstrijd kijken
- **OK op een wedstrijd:** opent de pagina met gebeurtenissen, statistieken en de stand. [[Live kijken]] start de zender.
- **Meerdere zenders:** zenders in jouw talen staan vooraan. De app gebruikt je geluidstalen en de taal van de app.
- **Verkeerde zender of geen?** Open de wedstrijd en kies [[Zender koppelen]].
- **Meerdere wedstrijden tegelijk:** kies op het tabblad *Live* [[Conferentie]]. Elke wedstrijd vraagt een eigen verbinding bij je aanbieder.
- **Andere wedstrijden terwijl je kijkt:** open *Lopende wedstrijden* in het menu van de live-tv-speler. OK gaat naar die wedstrijd.
## Alleen tonen wat je kunt kijken
Open de filterknop bovenaan de hub.
- [[Op mijn zenders]] toont alleen wedstrijden die een van je zenders uitzendt.
- [[In mijn talen]] toont alleen wedstrijden op een zender in jouw talen.
- [[Dit filter opslaan]] bewaart je keuze onder een naam. Eén druk haalt hem terug. Houd er **OK** op vast om hem te hernoemen of te verwijderen.
Is de lijst leeg? Kies [[Filter herstellen]]. De app leest de taal uit de namen van je aanbieder, dus die kan ontbreken of fout zijn.
## Een team vinden of vooruitkijken
- **Zoeken:** het vergrootglas bovenaan vindt teams, competities, wedstrijden en sportprogramma's.
- **Hele week:** zet op het tabblad *Speelschema* [[Dag]] op [[Week]].
- **Bekerwedstrijden:** de pagina van een beker of toernooi heeft het tabblad [[Knock-out]] zodra die ronde begint.
- **Spannende wedstrijden:** [[Nu spannend]] in het overzicht toont spannende wedstrijden vlak voor het einde, voorlopig alleen NBA, NHL en college football.
## Herinneringen en doelpuntmeldingen
1. Zet [[Live resultaten]] aan onder [[Instellingen > Sports Hub]]. Zonder dat zijn er geen meldingen.
2. Kies onder [[Meldingen]] wat je wilt weten. [[Herinneren]] bepaalt hoe vroeg: 5, 10, 15 of 30 minuten voor het begin.
3. De competitie moet aanstaan. De eigen competitie van een favoriet team telt altijd.
Gemarkeerde wedstrijden en programma's herinneren je ook als de app gesloten is. Het apparaat moet aanstaan, en de app heeft toestemming voor meldingen nodig.
Komt de melding vóór het doelpunt op je scherm? Verhoog [[Vertraging]] op dezelfde pagina.
## Geen spoilers
Zet [[Uitslagen verbergen]] aan onder [[Instellingen > Sports Hub > Tabbladen van de Sports Hub]]. Dat geldt ook voor de pagina van een afgelopen wedstrijd en de telefoonbediening. [[Uitslag tonen]] toont één wedstrijd. Koppen in het nieuws kunnen uitslagen toch noemen.
## Als er iets ontbreekt
? Wat is er mis?
= Geen wedstrijden of geen uitslagen
1. Staat [[Live resultaten]] aan onder [[Instellingen > Sports Hub]]?
2. Staat de competitie aan onder [[Competities]]?
3. Sommige kleinere competities hebben geen live minuut en laden traag.
= Geen zender voor een wedstrijd
De app vergelijkt de wedstrijd met je tv-gids en de zendernamen. Is je [tv-gids leeg](guide-empty)? Dan vindt hij minder. [[Zender koppelen]] kan altijd.
= ‘Nu spannend’ ontbreekt
Het verschijnt alleen tijdens een spannende wedstrijd, en nooit met [[Uitslagen verbergen]] aan.

=== live-tv | watch | live-tv,zenderlijst,zender zoeken,nieuwe zenders,kwaliteit,hd,4k,logo,beeld-in-beeld,meerdere beelden,recent bekeken,spelerknoppen,incognito,zwart beeld
# Haal meer uit live-tv
Vind zenders sneller en richt de speler in zoals jij wilt.
## Een zender vinden
- **In de lijst zoeken:** kies [[Zenders zoeken]] boven de zenderlijst. Meerdere woorden kan ook, bijvoorbeeld *4K UK*. [[Sluiten]] toont weer de hele lijst.
- **Alleen categorieën of alleen met archief:** gebruik [[Alleen categorieën]] en [[Alleen catch-up]] boven het invoerveld.
- **Nieuwe zenders:** de categorie [[Nieuw]] toont wat je aanbieder de laatste 7 dagen heeft toegevoegd. Ze verschijnt alleen als er iets nieuws is.
## Kwaliteiten van een zender
[[Zenderkwaliteiten bundelen]] zet HD, FHD en 4K van een zender op één regel. Houd **OK** vast op de zender om een andere kwaliteit te kiezen. Met [[Kwaliteiten uit alle categorieën]] toont het menu ook die uit andere categorieën. Beide staan onder [[Instellingen > Live-tv & gids > Zenders]].
## Logo's en genres
Op dezelfde pagina:
- [[Zenderlogo’s aanvullen]] vult ontbrekende logo's aan. Voor één zender houd je er **OK** op vast en kies je [[Eigen logo]].
- [[Open zendergegevens gebruiken]] deelt meer zenders in bij de genres en herkent meer zenders voor volwassenen.
Beide staan eerst uit en laden lijsten van het vrije project iptv-org.
## De speler inrichten
- **Knoppen:** open [[Instellingen]] in de speler en kies [[Knoppen indelen]]. OK pakt een knop op, Links en Rechts verplaatsen hem, Omhoog verbergt hem.
- **Positie:** [[Positie van de knoppen]] onder [[Instellingen > Live-tv & gids > Bediening]] zet de knoppen links, in het midden of rechts.
- **Recent bekeken:** verberg de rij met [[‘Recent bekeken’ tonen]] op dezelfde pagina.
- **Zwart beeld tussen zenders?** Laat [[Laatste beeld houden bij zappen]] aan onder [[Instellingen > Speler > Bron & kwaliteit]].
## Tegelijk iets anders kijken
- **Klein venster boven andere apps:** open [[Instellingen]] in de speler en kies [[Android beeld-in-beeld]]. Of zet [[Beeld-in-beeld bij Home]] aan onder [[Instellingen > Speler > Bron & kwaliteit]]. Niet elk apparaat heeft dit.
- **Meerdere zenders:** kies [[Multiview]] in live-tv. Elke zender vraagt een eigen verbinding.
## Geen sporen achterlaten
De [[Incognitomodus]] staat in het menu van de speler en onder [[Instellingen > Opslag > Geschiedenis]]. Zolang die aanstaat, onthoudt de app niets van wat je kijkt of zoekt. Hij stopt als je de app sluit.

=== movies-series | watch | films,series,afleveringen,trailer,downloaden,volgende aflevering,verder kijken,seizoenen,discover,offline,spoiler
# Films en series: afleveringen, trailers en downloads
Kleine instellingen voor een lange avond.
## Series
- **Volgende aflevering:** die start vanzelf. Na drie afleveringen zonder toetsdruk vraagt de app [[Kijk je nog?]]. Zet dat uit met [[Vragen na drie afleveringen]] onder [[Instellingen > Speler > Intro en volgende aflevering]].
- **Niet wachten tussen afleveringen:** [[Volgende aflevering vooraf laden]] op dezelfde pagina staat eerst aan. Bij Stalker-portalen werkt het niet.
- **Indeling:** kies [[Twee kolommen]], [[Klassiek]] of *TIVIM8* onder [[Instellingen > Weergave > Seriepagina]].
- **Geen spoilers:** [[Afbeeldingen van afleveringen verbergen]] op de pagina van de serie bedekt de afbeeldingen.
## Verder kijken
Houd **OK** vast op een titel om hem uit de rij te halen. [[Ongedaan maken]] haalt hem een paar seconden lang terug.
## Trailers
Bij nieuwe installaties start geen trailer vanzelf. Zet dat aan onder [[Instellingen > Algemeen > Trailer]]. Op het startscherm kun je ook **OK** vasthouden op een titel en [[Trailer]] kiezen. Zonder TMDB-sleutel zijn er alleen trailers als je Xtream-aanbieder ze meestuurt.
## Downloads
1. Open de film of serie en kies [[Downloaden]].
2. Je vindt hem in het menu onder [[Downloads]]. Hij speelt zonder internet.
3. Onder [[Instellingen > Downloads]] kies je de plek, alleen wifi en [[Automatisch verwijderen]] na 14, 30 of 90 dagen.
Elk profiel heeft eigen downloads. Beveiligde streams kun je niet downloaden. Download alleen wat je mag bewaren.
## Iets nieuws vinden
- **Discover** stelt titels uit je playlist voor. Met [[Vind ik leuk]] en [[Vind ik niet leuk]] leert het je smaak kennen. Je hebt een [TMDB-sleutel](posters-ratings) nodig.
- **Details tijdens het bladeren:** op de tv toont het raster boven de posters het jaar, genre, de score en de beschrijving van de gemarkeerde titel.

=== posters-ratings | setup | tmdb,omdb,mdblist,api-sleutel,geen posters,hoezen,imdb,beoordeling,trailer,beschrijving,sleutel verwijderen,sleutel wissen,trakt,letterboxd
# Posters, beschrijvingen en beoordelingen ophalen
Afbeeldingen ontbreken? Twee gratis sleutels lossen dat op.
## Heb je dit nodig?
Met een Xtream-login haalt de app vaak afbeeldingen en beschrijvingen bij je aanbieder op. Met een gewoon M3U-adres zijn er meestal geen. Dan helpt een TMDB-sleutel.
## TMDB: posters, cast, trailers
1. Maak een gratis account aan op [themoviedb.org](https://www.themoviedb.org/signup) en log in.
2. Open je profielfoto, dan **Settings > API**, en vraag een sleutel aan voor persoonlijk gebruik.
3. Kopieer de **API Key** van 32 tekens. Niet de *Read Access Token*, die is lang.
4. Open op de tv [[Instellingen > API-sleutel]], voer hem in onder *TMDB* en druk op [[Opslaan en controleren]].
5. Start de app één keer opnieuw.
## OMDb: IMDb- en Rotten Tomatoes-beoordelingen
1. Vraag een **GRATIS** sleutel aan op [omdbapi.com](https://www.omdbapi.com/apikey.aspx).
2. Klik op de **activeringslink** in de e-mail. Zonder die link werkt de sleutel niet.
3. Voer hem in onder *OMDb* in [[Instellingen > API-sleutel]].
## Een sleutel wijzigen of verwijderen
De sleutels staan er als tekst, dus je kunt ze controleren. De rode **X** achter een sleutel verwijdert hem.
! Sleutels typen met de afstandsbediening is niet leuk. [Open de pagina op je telefoon](phone-setup) en plak ze. De sleutels blijven op je apparaat.

=== categories-languages | setup | verbergen,categorieën,taal,filter,groepen,te veel zenders,buitenlands,genres,opruimen,opschonen,voorvoegsel,sorteren,nieuwste eerst,kinderen,anime,slimme categorieën,urdu,bengaals,portugees
# Categorieën en talen verbergen die je niet nodig hebt
Duizenden buitenlandse zenders? Hou alleen die van jou over.
## Laad alleen je talen
1. Open [[Instellingen > Genres & categorieën > Talen van de inhoud]].
2. Zet de talen uit die je niet nodig hebt, of kies [[Alleen mijn taal]].
3. De playlist laadt opnieuw. Hij is nu kleiner en sneller.
De app leest de taal uit de namen van de categorieën, bijvoorbeeld *TR |*. Namen die hij niet kent, blijven zichtbaar.
## In één keer opruimen
1. Open [[Instellingen > Playlists]] en kies [[Playlist opruimen]].
2. Loop de vragen door: landen voor live-tv, categorieën met alleen scheidingslijnen, leesbare namen, dubbele zenders, logo's.
3. Er verandert niets voordat je [[Toepassen]] kiest. [[Opruimen ongedaan maken]] zet alles terug.
## Losse categorieën verbergen
Open [[Instellingen > Genres & categorieën > Categorieën tonen en verbergen]]. Zoek op een naam, bijvoorbeeld *Sport*, en zet alle treffers in één keer uit of aan. Dit werkt meteen.
Bij veel categorieën gaat het sneller [op je telefoon](phone-setup), onder *Instellen*.
{img:hide-categories|Categorieën tonen en verbergen}
## Sorteren op genre
[[Automatische genres]] sorteert films en series in Drama, Komedie, Anime en zo verder. Het heeft een [TMDB-sleutel](posters-ratings) nodig en duurt de eerste keer een paar minuten.
## Slimme categorieën, anime en kinderen
Onder [[Instellingen > Genres & categorieën > Slimme categorieën]] vind je verzamelingen zoals overvallen of tijdreizen. [[Animehoek]] en [[Kinderhoek]] krijgen een eigen menupunt. Ze hebben allemaal een TMDB-sleutel nodig, en de app vraagt het voordat hij iets laadt.
## Kortere namen
[[Instellingen > Genres & categorieën > Titels opschonen]] verbergt aanduidingen zoals *DE |* of *NF -* voor de namen. Je kunt eigen aanduidingen toevoegen.
## Titels sorteren
- **Eén categorie:** gebruik de knop [[Deze categorie]] boven de posters. [[Zoals overal]] maakt dat ongedaan.
- **Alle categorieën:** open de snelle instellingen bovenaan en gebruik [[Sortering van titels]]. [[Volgorde van categorieën]] sorteert de namen van de categorieën.

=== design-menu | setup | kleur,thema,tekstgrootte,lettertype,groter,zijbalk,menu,volgorde,startscherm,afgesneden,overscan,app-pictogram,logo,kant-en-klare ontwerpen,kaartstijl,seriepagina,instellingen resetten
# Het uiterlijk, de tekstgrootte en het menu aanpassen
Maak het groter, rustiger of gewoon van jou.
| Je wilt | Ga naar |
| Alles groter of kleiner maken | [[Instellingen > Ontwerp en kleur > Weergavegrootte]] |
| De kleuren veranderen | [[Instellingen > Ontwerp en kleur > Kleurthema]] |
| Een rustigere stijl kiezen | [[Instellingen > Ontwerp en kleur > Stijl]] |
| Het hele uiterlijk in één keer wijzigen | [[Instellingen > Ontwerp en kleur > Kant-en-klare thema's]] |
| Een ander app-pictogram kiezen | [[Instellingen > Ontwerp en kleur > App-pictogram]] |
| De indeling van de seriepagina wijzigen | [[Instellingen > Weergave > Seriepagina]] |
| Gekleurde zenderkaarten | [[Instellingen > Live-tv & gids > Zenders > Kaartstijl]] |
| Een afgesneden beeld aan de rand repareren | [[Instellingen > Ontwerp en kleur > Schermrand instellen]] |
| Menu-items sorteren of verbergen | [[Instellingen > Menu]] |
| De rijen op het startscherm kiezen | [[Instellingen > Startpagina aanpassen]] |
| Het menu naar rechts of boven zetten | [[Instellingen > Menu > Positie]] |
{img:design|Ontwerp en kleur}
Kant-en-klare ontwerpen: 8 complete wijzigen kleuren, lettertype en stijl, 15 wijzigen alleen de kleuren. Sommige apparaten tonen een nieuw pictogram pas na opnieuw opstarten.
## Iets ging mis?
Elke instellingenpagina heeft onderaan [[Deze pagina resetten]]. Dat zet alle instellingen van die pagina terug en geen andere. [[Instellingen > Alles resetten]] doet het voor alle pagina's. Je playlists, favorieten en geschiedenis blijven.

=== profiles-parental | setup | kinderen,pincode,volwassenen,18,profiel,wie kijkt,vergrendelen,kinderprofiel,ouderlijk toezicht,profielfoto,pincode vergeten,leeftijdsgrens,hoofdprofiel
# Profielen en ouderlijk toezicht
Aparte favorieten voor iedereen, en een pincode voor volwassen inhoud.
## Een profiel toevoegen
1. Open [[Instellingen > Profielen]] en kies [[Profiel toevoegen]].
2. Zet [[Bij het starten vragen: Wie kijkt er?]] aan als de app het elke keer moet vragen.
3. Met [[Afbeelding kiezen]] geef je het profiel een afbeelding.
Elk profiel heeft een eigen geschiedenis, favorieten, downloads en ouderlijk toezicht. Ook Trakt verbind je per profiel. De playlist is voor iedereen gelijk. Verwijder je een profiel, dan verdwijnen al zijn gegevens.
## Een kinderprofiel toevoegen
Een kinderprofiel toont alleen films en series tot de leeftijd die je kiest, en de zenders die jij uitzoekt. Er is geen menu en er zijn geen instellingen.
1. Voer een [TMDB-sleutel](posters-ratings) in. Zonder sleutel kent de app de leeftijdsgrenzen niet.
2. Open [[Instellingen > Profielen]] en kies [[Kinderprofiel toevoegen]]. Kies de hoogste leeftijd.
3. Stel een pincode in voor het hoofdprofiel als dat er geen heeft. **Schrijf hem op.**
4. Kies [[Leeftijdsclassificaties toestaan]] en dan [[Zenders voor kinderen kiezen]].
Om eruit te gaan, kies je [[Kinderprofiel verlaten]] en voer je de pincode van het hoofdprofiel in. Dat geldt ook na opnieuw opstarten.
! Pincode vergeten? De enige uitweg is de app-gegevens wissen in de instellingen van het apparaat en daarna een [back-up](backup-transfer) terugzetten. Maak er dus eerst een. Het kinderprofiel vergrendelt alleen deze app, niet de tv.
## Volwassen inhoud verbergen
1. Open [[Instellingen > Kinderslot]].
2. Zet [[Inhoud voor volwassenen verbergen]] aan.
3. Kies [[Pincode instellen]] zodat niemand het weer kan uitzetten.
! Het filter zoekt in de namen naar woorden als *XXX*, *Adult* of *18+*. Het vangt niet alles. Controleer het zelf voordat kinderen de app gebruiken.
## Andere profielen vergrendelen
Geef je eigen profiel een pincode met [[PIN toevoegen]]. Het gaat dan alleen nog met die pincode open. Moet de app er bij elke start om vragen? Zet [[Bij het starten altijd om de pincode vragen]] aan.

=== boomer-mode | setup | eenvoudig,makkelijk,ouders,grootouders,senioren,grote tegels,weggaan,vastzitten,eenvoudige modus,boomer mode,seniorenmodus,pincode vergeten
# Eenvoudige modus: heel makkelijk voor ouders en grootouders
Grote tegels, geen menu, geen zoekfunctie. Jij stelt het in, zij kiezen alleen. In eerdere versies heette dit *Boomer Mode*.
## Instellen
1. Open [[Instellingen > Eenvoudige modus]].
2. Gebruik [[Zenders kiezen]] om de zenders te kiezen. Zonder keuze worden je favorieten getoond.
3. Kies films en series en de grootte van de tegels.
4. Begin met [[Eenvoudige modus starten]].
{img:boomer-mode|De eenvoudige modus}
## Zo verlaat je hem
Kies helemaal onderaan [[Eenvoudige modus afsluiten]], of houd de **Terug-toets 10 seconden** vast. Staat [[Pincode bij afsluiten]] aan, voer dan je pincode in. Op een telefoon houd je de titel bovenaan ingedrukt.

=== autostart | setup | starten met de tv,opstarten,automatisch openen,toestemming,laatste zender,startzender,weergeven over andere apps,adb,geen instellingenpagina
# De app openen als de tv aangaat
En ga zo nodig meteen naar je zender.
## Starten met de tv
1. Open [[Instellingen > Algemeen > Bij het opstarten]] en zet [[Openen bij het inschakelen van het apparaat]] aan.
2. Ontbreekt een toestemming, kies dan [[Instelling openen]] en sta *Weergeven over andere apps* toe voor IPVIO Stream.
3. Gaat er niets open? Kies [[Uitleg]]. De app toont dan de weg met de hand, met een opdracht voor een computer (adb).
4. Ga terug naar de app. Hij controleert de toestemming vanzelf.
! Sommige apparaten, bijvoorbeeld bepaalde Fire TV-modellen, blokkeren dit nog steeds. De app kan dat niet veranderen.
## Starten met een zender
- **De laatste zender:** zet *Laatste zender afspelen bij het starten* aan in [[Instellingen > Algemeen]].
- **Altijd dezelfde zender:** houd **OK** ingedrukt op de zender en kies [[Instellen als startzender]].

=== vpn | setup | vpn,wireguard,kill switch,conf,ip-adres,dns,opnieuw verbinden,vpn verbroken,tunnel
# Een VPN gebruiken in de app
Stuur het verkeer via je VPN-aanbieder, met je eigen WireGuard-bestand.
## Instellen
1. Download een **WireGuard-bestand** (.conf) bij je VPN-aanbieder. OpenVPN-bestanden werken niet.
2. Open [[Instellingen > Algemeen > DNS & VPN]].
3. Kies [[WireGuard-bestand kiezen]], of [[Import via wifi starten]] om het bestand vanaf je telefoon te sturen.
4. Kies [[VPN verbinden]] en sta de vraag van Android toe.
! De app bevat geen VPN-dienst. We hebben het niet op elk apparaat getest.
## Twee handige schakelaars
- [[Verbinden bij het starten van de app]]: de app verbindt bij elke start vanzelf.
- [[Kill switch]]: zonder de VPN gebruikt deze app geen internet. Dit geldt alleen voor deze app, niet voor externe spelers, andere apps of het apparaat.
Beide staan eerst uit. Samen werken ze het best.
## Als iets niet werkt
? Wat toont de tv?
= ‘VPN-verbinding verbroken’
Je verkeer gaat niet meer via de VPN. Vaak heeft een andere VPN-app het overgenomen, want Android staat er maar één tegelijk toe. Sluit die en kies [[Opnieuw verbinden]].
= ‘De VPN-server antwoordt niet’
De app heeft op dit moment geen internet.
1. Kies [[Opnieuw verbinden]].
2. Nog steeds niets? De server is uitgevallen of het bestand is verouderd. Download bij je VPN-aanbieder een bestand voor een andere server.
= ‘De naam van de VPN-server is niet gevonden’
Controleer het internet van de tv. Werken andere apps, download dan een nieuw bestand bij je VPN-aanbieder.
= ‘VPN niet verbonden’
De kill switch blokkeert het internet van de app. Kies [[Opnieuw verbinden]], of [[Doorgaan zonder VPN]] als je hem nu niet nodig hebt.
= ‘De VPN kon geen verbinding maken. Zie Instellingen > Algemeen > DNS & VPN.’
De app kon bij de start niet verbinden. Open de pagina en kies [[VPN verbinden]]. Misschien vraagt Android opnieuw om toestemming.
= De app waarschuwt dat het bestand niet al het verkeer via de VPN stuurt
Het bestand geldt maar voor een deel van het verkeer. De kill switch beschermt dan niet volledig. Haal bij je VPN-aanbieder een bestand voor al het verkeer.
= Geen video, lijsten of afbeeldingen met de kill switch aan
De VPN is niet verbonden. Video's van een server thuis spelen dan ook niet. Opnames en updates bij een gesloten app pauzeren ook.

=== own-servers | setup | jellyfin,tvheadend,nas,webdav,netwerkmap,smb,thuisserver,mediaserver,eigen server
# Je eigen server: Jellyfin, Tvheadend, netwerkmap
Alleen voor wie thuis een server heeft, bijvoorbeeld op een computer of NAS.
Je vindt alles onder [[Instellingen > Playlists > Eigen servers]].
! Deze functies zijn niet met elke server getest. [Laat het ons weten](report-problem) als iets niet werkt.
## Jellyfin: je eigen films en series
1. Kies [[Jellyfin openen]].
2. Voer het adres in, bijvoorbeeld *192.168.1.10:8096*, en je naam en wachtwoord.
3. Kies een film of aflevering. Hij start waar je op de server was gebleven.
De app leest alleen: je voortgang gaat niet terug naar Jellyfin.
## Tvheadend: tv via antenne, kabel of satelliet
Voeg de zenderlijst van Tvheadend toe als M3U-playlist, bijvoorbeeld *http://192.168.1.10:9981/playlist/channels*. De tv-gids komt vanzelf. Aanmelden met naam en wachtwoord wordt niet ondersteund.
## Netwerkmap voor opnames
1. Kies [[Map instellen]].
2. Voer het WebDAV-adres in, bijvoorbeeld *http://192.168.1.10/webdav/recordings*, en de aanmelding.
3. Met [[Opnames automatisch kopiëren]] wordt elke voltooide opname gekopieerd, alleen via wifi of LAN.
Windows-shares (SMB) werken niet. Met *http* in plaats van *https* gaan aanmelding en opname onversleuteld door je netwerk.

=== backup-transfer | setup | back-up,herstellen,nieuwe tv,verplaatsen,tweede apparaat,overzetten,exporteren,back-upwachtwoord,versleuteld,playlists terugzetten,wachtwoord vergeten,usb-stick
# Alles naar een nieuwe tv verplaatsen
Neem je playlists, favorieten en geschiedenis mee. Je hebt geen account nodig.
## Op de oude tv
1. Open [[Instellingen > Back-up > Telefoon (wifi)]].
2. Kies [[Overdracht via wifi starten]] en scan de QR-code met je telefoon.
3. Wil je de playlists meenemen? Kies op de tv [[Afspeellijsten met wachtwoord vrijgeven]] en typ een wachtwoord van minstens 8 tekens.
4. Download de back-up naar je telefoon.
## Op de nieuwe tv
1. Installeer de app. Kies op het scherm *Playlist toevoegen* [[Back-up herstellen]] en dan [[Vanaf telefoon of computer (wifi)]].
2. Upload het bestand vanaf je telefoon. Zitten er playlists in, typ dan het wachtwoord op de tv. De app start opnieuw en alles staat er.
Ook een leeg startscherm biedt [[Back-up herstellen]] aan, en later vind je het onder [[Instellingen > Back-up]]. Voor een usb-stick gebruik je daar het tabblad [[Bestand]].
{img:backup|De back-uppagina}
! Zonder het wachtwoord kan niemand de playlists in de back-up openen. Versies vóór 1.7 zetten ze niet terug uit zo'n bestand. Oudere back-ups zijn niet versleuteld en bevatten je wachtwoorden. Stuur ze naar niemand.
## Wat niet in de back-up zit
De pincode van het ouderlijk toezicht, de MDBList-sleutel, opnames, downloads en het app-pictogram. Het adres van je eigen tv-gids zit alleen in de versleutelde back-up in Google Drive.
Wil je dat meerdere tv's altijd gelijk blijven? Gebruik [Google Drive](google-drive).

=== google-drive | setup | synchroniseren,cloud,google,meerdere tv's,live synchroniseren,wachtwoord,apparaten,dagelijkse back-up,automatische back-up,playlists synchroniseren,instellingen synchroniseren,synchronisatie ongedaan maken
# Meerdere tv's gelijk houden met Google Drive
Favorieten en geschiedenis volgen je van kamer naar kamer.
## Verbinden
1. Open [[Instellingen > Back-up > Google Drive]].
2. Kies [[Met Google verbinden]]. De tv toont een code.
3. Open op je telefoon **google.com/device**, voer de code in en bevestig.
4. Zet *Live sync* aan.
5. Doe hetzelfde op elke tv.
*Live sync* en [[Dagelijks automatisch back-uppen]] zijn twee aparte schakelaars. Is de dagelijkse back-up na een update gestopt? Zet hem weer aan.
## Meer synchroniseren dan favorieten en geschiedenis
Onder [[Meer onderdelen synchroniseren]] kun je ook playlists en aanmeldingen, eigen lijsten, verborgen categorieën, de volgorde, de tv-gids, profielen en instellingen aanzetten. Doe dat op elke tv.
- Wijzigingen van andere apparaten gelden vanaf de volgende start. Met [[Nu opnieuw starten]] meteen.
- Ging er iets mis? Kies [[Laatst toegepaste wijzigingen ongedaan maken]].
- De synchronisatie verwijdert nooit playlists of profielen.
## Ook de playlists?
Playlists en API-sleutels worden alleen opgeslagen als je dat wilt. Ze worden versleuteld met een **synchronisatiewachtwoord** van minstens 8 tekens. Gebruik op alle apparaten hetzelfde wachtwoord.
! Als je het synchronisatiewachtwoord vergeet, kunnen de playlists in Drive niet meer worden gelezen. Ook niet door ons.
De app ziet alleen zijn eigen map *IPVIO Stream Sync* in je Drive.

=== playlist-not-loading | fix | laden,mislukt,401,403,404,512,884,time-out,server niet gevonden,xtream,stalker,onderbroken,onvolledig,titels ontbreken na laden,429,458
# De playlist laadt niet
Het bericht op de tv vertelt al veel.
## Wat toont de tv?
? Kies je melding
= Toegang geweigerd (401 of 403) {401 403}
De server accepteert je inlog niet.
1. Controleer gebruikersnaam en wachtwoord letter voor letter. Hoofdletters tellen mee.
2. Controleer of je abonnement nog actief is.
3. Werkt de inlog in een andere app? Dan [meld het bij ons](report-problem). Sommige aanbieders blokkeren bepaalde apps.
Nog steeds geweigerd? Sommige aanbieders accepteren alleen een bepaalde [identificatie](add-playlist). Probeer bij een Stalker-portaal *Lege velden: Leeg verzenden*.
= Niet gevonden (404) of server niet gevonden {404 dns}
Het adres is verkeerd of verouderd.
1. Zoek naar typfouten, spaties en een ontbrekende poort zoals *:8080*.
2. Vraag je aanbieder om het huidige adres.
= 512 of verbinding geweigerd {512 refused}
De server weigert je. Meestal is het adres oud of geblokkeerd. Vraag je aanbieder om het huidige adres.
= Time-out, geen verbinding of 5xx {timeout 5xx}
1. Open een andere app, bijvoorbeeld YouTube, om je internet te controleren.
2. Start je router en tv opnieuw.
3. Werkt het internet wel, dan heeft de aanbieder een probleem. Probeer het over een uur opnieuw.
= De aanbieder beperkt de verbindingen (429, 458, 509) {429 458 509}
1. Stop IPVIO en andere spelers op al je apparaten.
2. Wacht een minuut en laad de playlist opnieuw.
= Het certificaat past niet, of de beveiligde verbinding is mislukt {tls}
Vraag je aanbieder om het huidige adres. Controleer ook of de datum en tijd op de tv kloppen.
= Te groot voor het geheugen van dit apparaat {memory}
Laad minder talen. De app biedt dit direct aan met *Talen kiezen*. Meer in [Categorieën en talen verbergen](categories-languages).
= Te weinig vrije opslag {storage}
Verwijder ongebruikte apps op de tv en probeer het opnieuw.
= Het portaal gaf geen zenders terug {portal empty}
Controleer het MAC-adres bij je aanbieder. Het begint meestal met *00:1A:79*.
= De playlist kwam onvolledig aan
De aanbieder stuurde maar een deel van de lijst.
1. Sluit de app op andere apparaten met dezelfde aanmelding.
2. Wacht een paar minuten en laad de playlist opnieuw.
3. Nog steeds onvolledig? Verwijder de playlist en voeg hem opnieuw toe. De app begint dan helemaal opnieuw.
= Het laadt eindeloos
Grote playlists kunnen de eerste keer een paar minuten duren. Als er lang niets gebeurt, annuleer dan en kies alleen je talen en categorieën.
## Nog steeds niets?
Test de inlog op een ander apparaat. Mislukt het daar ook, dan kan alleen je aanbieder helpen.

=== channel-not-playing | fix | zender,zwart beeld,start niet,verbinding verbroken,opnieuw proberen,maximum aantal verbindingen,401,403,458,offline,bevroren beeld,ander apparaat,drm,widevine,opnieuw proberen,andere bron,defect,kill switch
# Een zender of film speelt niet af
Zoek eerst uit of het één zender is of alle zenders.
## Wat gebeurt er?
? Is het één zender of alles?
= Alleen deze zender of film
Hij ligt waarschijnlijk bij de aanbieder eruit.
1. Wacht een paar minuten en probeer het opnieuw.
2. Houd **OK** ingedrukt op de zender en kies een andere [[Kwaliteit]] als die er is.
3. Kies [[Opnieuw laden]] onder [[Instellingen > Playlists]]. De aanbieder heeft het adres misschien gewijzigd.
= Alle zenders
1. Controleer je internet met een andere app.
2. Kijk je op een ander apparaat? Veel abonnementen staan maar **één verbinding** toe. Stop het daar en wacht een minuut.
3. Controleer of je abonnement is verlopen: [[Instellingen > Playlists]] toont de datum als je aanbieder die stuurt.
4. Staat er een VPN aan? Zet hem uit om te testen, of aan als je aanbieder er een vereist. Met de [kill switch](vpn) aan speelt er niets zolang de VPN niet verbonden is.
5. Fout 403 op elke zender, maar de playlist laadt wel? [Installeer de nieuwste versie](update-fails). Blijft het zo, stel dan een [identificatie](add-playlist) in die je aanbieder accepteert.
= Films werken, live-tv niet
Vaak zijn alle verbindingen bezet. Zet [[Livevoorbeeld op het startscherm]] uit onder [[Instellingen > Speler > Netwerk en beeldsnelheid]]. Die gebruikt een tweede verbinding.
= Er is geluid maar het beeld is zwart
Je apparaat ondersteunt dit videoformaat misschien niet. Probeer een lagere [[Kwaliteit]]. Heb je *Tunneled playback* aangezet, zet het dan weer uit.
= Er staat steeds "Connection lost, retrying"
De stream valt weg. Ga naar [Het beeld hapert of stopt](buffering).
= Er staat ‘Mogelijk gebruikt een ander apparaat de verbinding – opnieuw proberen …’
1. Stop andere apparaten met dezelfde aanmelding.
2. Wacht. De app probeert het vanzelf opnieuw, met langere pauzes.
= Het beeld bevriest, het geluid gaat door
De app start het beeld vanzelf opnieuw. Gebeurt het vaak, kies dan een lagere [[Kwaliteit]].
= De zender is beveiligd (DRM)
Zenders met ClearKey werken. Widevine en PlayReady niet, en de app kan dat niet veranderen.
= De zender heeft een waarschuwingsteken of is weg
Hij speelde meerdere keren niet. Met [[Instellingen > Speler > Bron & kwaliteit > Gestoorde zenders opnieuw proberen]] test de app zulke zenders één keer per week. Laat het uit als je aanmelding maar één verbinding toestaat en je meerdere apparaten gebruikt.
= Geen beeld of veel haperingen ondanks snel internet
Zet [[Instellingen > Speler > Bron & kwaliteit > FFmpeg-decoder voor H.264-video]] aan. Dit werkt alleen op apparaten met deze decoder.
## Welke melding toont de tv?
? Kies je melding
= Toegang geweigerd (401 of 403) {401 403}
1. Controleer je abonnement. Het kan verlopen zijn: [[Instellingen > Playlists]] toont de datum als je aanbieder die stuurt.
2. Controleer gebruikersnaam en wachtwoord. Heeft je aanbieder nieuwe gegeven? Verander ze dan in de playlist.
3. Zet een VPN uit om te testen, of aan als je aanbieder die nodig heeft.
= Deze zender of titel weigert de toegang (403) {geo}
Je inlog is in orde. Deze is vaak alleen in sommige landen beschikbaar, of alleen op de website van de omroep. Probeer een andere zender. Lukt die ook niet, kijk dan bij *Toegang geweigerd*.
= Bestaat niet meer (404 of 410) {404 410}
Je aanbieder heeft hem verwijderd of verplaatst. Kies [[Opnieuw laden]] onder [[Instellingen > Playlists]] en probeer het opnieuw.
= Maximum aantal verbindingen bereikt (429, 458, 509) {429 458 509}
1. Stop IPVIO en andere spelers op al je apparaten.
2. Wacht een minuut en probeer het opnieuw.
3. Gebeurt dit vaak? Zet [[Livevoorbeeld op het startscherm]] uit onder [[Instellingen > Speler > Netwerk en beeldsnelheid]]. Die gebruikt een tweede verbinding.
= De server weigert de verbinding (512) {512}
Het serveradres is meestal oud of geblokkeerd. Vraag je aanbieder om het huidige adres.
= De aanbieder heeft een probleem (500 tot 599) {5xx}
Hier kun je alleen wachten. Probeer het later opnieuw of kies een andere zender.
= Geen verbinding met de aanbieder {timeout}
1. Open een andere app, bijvoorbeeld YouTube, om je internet te controleren.
2. Start je router en tv opnieuw.
3. Werkt het internet wel? Dan is de server van de aanbieder uitgevallen. Probeer het later opnieuw.
= Het certificaat past niet {tls}
Vraag je aanbieder om het huidige adres. Controleer ook of de datum en tijd op de tv kloppen.
= Dit apparaat kan het formaat niet afspelen, of de stream is defect {format}
1. Houd **OK** ingedrukt op de zender of titel en kies een lagere [[Kwaliteit]], bijvoorbeeld hd in plaats van 4K.
2. Heb je *Tunneled playback* aangezet, zet het dan weer uit.
3. Probeer een andere zender. Faalt alleen deze, dan is de stream bij de aanbieder kapot.
= Het portaal gaf geen afspeeladres terug {portal}
Wacht een paar minuten en probeer het opnieuw. Blijft het zo, vraag je aanbieder dan of je MAC-adres nog actief is.
! Staat je melding er niet bij? Kijk bij [Wat de foutmeldingen betekenen](error-messages).
## De knoppen onder de melding
| Knop | Wat hij doet |
| Opnieuw proberen | Start de zender of titel opnieuw |
| Andere bron | Neemt een andere bron van dezelfde titel, als die er is |
| Vorige zender | Gaat terug naar de zender die je hiervoor keek |
| Terug | Sluit de speler |
Start een zender niet, dan verschijnen deze knoppen na ongeveer 30 tot 50 seconden. De app blijft het op de achtergrond proberen.

=== error-messages | fix | fout,code,401,403,404,410,429,458,509,512,500,503,certificaat,formaat,defect,vpn verbroken,vpn niet verbonden,opname afgebroken,onvolledig,ander apparaat,leeg verzenden
# Wat de foutmeldingen betekenen
Zoek je nummer of tekst op. De meeste fouten komen van de aanbieder, niet van de app.
| Melding | Betekenis | Wat te doen |
| 401 / 403 Toegang geweigerd | Inlog fout of abonnement verlopen | Controleer de inlog, vraag de aanbieder |
| 404 / 410 Bestaat niet meer | De zender of titel is verwijderd | [Laad](playlist-not-loading) de playlist opnieuw |
| 429 / 458 / 509 Maximum aantal verbindingen | Te veel apparaten tegelijk | Stop andere apparaten, wacht een minuut |
| Mogelijk gebruikt een ander apparaat de verbinding – opnieuw proberen … | Je aanmelding wordt op een ander apparaat gebruikt | Stop het daar. De app blijft het proberen |
| 512 Verbinding geweigerd | Serveradres oud of geblokkeerd | Vraag het huidige adres |
| 500 tot 599 | De aanbieder heeft een probleem | Probeer het later opnieuw |
| Geen verbinding met de aanbieder | Internet of server is uitgevallen | Controleer internet, router en VPN |
| Certificaat past niet | Het adres past niet bij de server | Vraag het huidige adres |
| Dit videoformaat kan niet worden afgespeeld | Te veel voor dit apparaat | Kies een lagere kwaliteit, hd in plaats van 4K |
| Stream is defect of niet ondersteund | Kapotte stream | Probeer een andere kwaliteit of zender |
| Te weinig vrije opslag | De tv is vol | Verwijder ongebruikte apps |
| Inhoud te groot voor het geheugen | Playlist te groot | [Laad minder talen](categories-languages) |
| De playlist kwam onvolledig binnen. Probeer het later opnieuw. | De aanbieder stuurde maar een deel | [Laad hem later opnieuw](playlist-not-loading) |
| De portal heeft de aanmelding geweigerd. Controleer het adres en het MAC-adres. | Portaaladres of MAC-adres is fout | Controleer beide en probeer dan [*Leeg verzenden*](add-playlist) |
| Opname afgebroken | Opslag vol, grens van 4 GB of geen verbinding | [Zie opnames](rewind-record) |
| VPN niet verbonden | De kill switch blokkeert het internet van de app | [Verbind de VPN opnieuw](vpn) |
| VPN-verbinding verbroken | De VPN is gestopt | [Verbind de VPN opnieuw](vpn) |
| De VPN-server antwoordt niet | De VPN-server is uitgevallen of fout | [Probeer een andere server](vpn) |
## Wie kan het oplossen?
De app toont alleen wat je aanbieder stuurt. Bij 401, 403, 458, 512 en 5xx kan alleen de aanbieder helpen.

=== buffering | fix | haperen,vertraging,buffer,vastlopen,traag internet,laadcirkel,4k,trillen,wifi,reservezender,vervangende zender,vooruit laden,kwaliteit wisselen,films stoppen
# Het beeld hapert of stopt
Meestal ligt het aan de verbinding. Test in deze volgorde.
## Snelle test
1. Probeer **een andere zender**. Loopt die soepel, dan is de eerste zender het probleem.
2. Kies een **lagere kwaliteit**. 4K heeft veel snelheid nodig.
3. Zet de tv dichter bij de router of gebruik een **netwerkkabel**.
4. Start router en tv opnieuw.
## Instellingen die helpen
| Instelling | Waar |
| Grotere buffer | [[Instellingen > Speler > Netwerk en beeldsnelheid > Buffer (bij traag internet)]] |
| Langer proberen na een pauze | [[Instellingen > Speler > Netwerk en beeldsnelheid > Automatische nieuwe pogingen]], kies *Meer* |
| De kwaliteit beperken | [[Instellingen > Speler > Bron & kwaliteit]] |
| Vanzelf naar een andere kwaliteit gaan | [[Instellingen > Speler > Bron & kwaliteit > Live-tv: andere kwaliteit bij haperen]] |
| Films verder vooruit laden | [[Instellingen > Speler > Netwerk en beeldsnelheid > Verder vooruit laden bij films (bèta)]] |
| Een zwakke stick ontlasten | [[Instellingen > Algemeen > Apparaatprestaties > Zwak apparaat]] |
Vooruit laden werkt alleen met Android 8.1 of nieuwer en meer dan 3 GB geheugen. Het overbrugt korte onderbrekingen. Is je verbinding altijd te traag, dan helpt het niet.
## Kies je eigen reservezender
Hapert een zender, loopt hij vast of start hij niet, dan kan de app naar een zender gaan die jij kiest.
1. Houd **OK** vast op de zender en kies [[Reservezender kiezen]].
2. Houd **OK** vast op de andere zender en kies *Als reserve voor „…“*.
3. Zet [[Live-tv: andere kwaliteit bij haperen]] aan, zie de tabel hierboven.
Je kunt er hoogstens drie kiezen. De app gaat pas terug als je van zender wisselt.
## Alleen 's avonds?
Dan is de aanbieder of je internetlijn overbelast. Een grotere buffer helpt een beetje. De rest ligt bij de aanbieder.
## Het beeld trilt bij films, zonder laden?
Zet [[Beeldsnelheid aanpassen]] aan op dezelfde spelerpagina.

=== no-sound | fix | geluid,audio,gedempt,zacht,stil,volume,ac3,dts,dolby,soundbar,hard,niet synchroon,geluidsvertraging,geluid te vroeg,geluid te laat,geluid stopt
# Geen geluid, of het geluid is te zacht
Vaak is het gewoon één verkeerd audiospoor.
## Helemaal geen geluid
? Waar ontbreekt het geluid?
= Alleen op het startscherm
Dat hoort zo. De kleine voorvertoning op het startscherm is altijd stil.
= Bij één zender of film
Open [[Audio & ondertitels]] in de speler en kies **een ander audiospoor**.
= Overal in de app
1. Controleer het volume en de demping op de tv **en** op de soundbar.
2. Heb je op de afstandsbediening van de telefoon gedempt? Druk nog eens.
3. Zet [[Instellingen > Audio & ondertitels > Geluid egaliseren]] op *Uit* om te testen.
4. Start de tv opnieuw.
= Ook in andere apps
Dan ligt het aan de tv of de kabel. Controleer de geluidsuitgang in de instellingen van de tv.
## Te zacht, of stemmen zijn moeilijk te verstaan
Open [[Instellingen > Audio & ondertitels > Geluid egaliseren]] en kies *Clear speech*. *Night mode* maakt luide scènes zachter.
## Geluid en beeld passen niet bij elkaar
Open [[Instellingen]] in de speler en wijzig [[Vertraging geluid]]. Dat geldt voor alle titels op dit apparaat.
## De speler pauzeert vanzelf
Een andere app of een spraakassistent nam het geluid over. Druk op afspelen om verder te gaan.

=== guide-empty | fix | geen epg,lege gids,verkeerd programma,verkeerde tijd,xmltv,geen informatie,tijdzone,openbare gidsen,xz,gz,tijdverschil,een uur verkeerd,uren verschoven,gids instellen
# De TV-gids is leeg of onjuist
Drie verschillende oorzaken, drie snelle oplossingen.
? Wat klopt niet?
= De gids is leeg voor alle zenders
1. Wacht een paar minuten nadat je de playlist hebt geladen.
2. Kies [[Tv-gids instellen]] in de lege gids, of open [[Instellingen > Live-tv & gids > Tv-programma]], en kies [[Opnieuw laden]].
3. Nog steeds leeg? Misschien stuurt je aanbieder geen gids. Heeft hij een **XMLTV-adres**, voer het daar dan in en kies [[Opslaan & laden]]. Bestanden die eindigen op .xml, .gz en .xz werken.
4. Geen adres? Kies op dezelfde pagina onder [[Vrije tv-gidsen]] hoogstens drie landen. Deze gratis verzameling vult zenders zonder gids. Ze kan op elk moment verdwijnen.
= Alleen sommige zenders zijn leeg of tonen een ander programma
1. Houd **OK** ingedrukt op de zender.
2. Kies [[TV-gids kiezen …]].
3. Kies de passende zender, ook als de naam iets anders is.
= Alle tijden kloppen niet, met uren verschil
1. Controleer de [[Tijdzone]] onder [[Instellingen > Taal & regio]].
2. Staat [[Tijdzone van de tv-gids automatisch corrigeren]] aan onder [[Instellingen > Live-tv & gids > Tv-programma]]? De app vergelijkt de gids dan met de korte gids van je aanbieder en toont de gevonden correctie. Je eigen tv-gids verandert hij niet.
= De tijden kloppen alleen bij één zender niet
1. Houd **OK** vast op de zender en kies *Tijdverschuiving in de tv-gids …*.
2. Kies de regel met het programma dat nu echt bezig is.
= Evenementzenders hebben geen gids
De app kan de wedstrijd en de tijd uit de zendernaam lezen. [Zo zet je het aan](tv-guide)

=== titles-missing | fix | ontbreekt,niet gevonden,zoeken,zenders weg,series,afleveringen,categorieën ontbreken,verdwenen,verborgen door jouw keuze,alles laden,onvolledig,portaalfilter,verder zoeken
# Zenders, films of series ontbreken
Vaak zijn ze gewoon uitgefilterd.
## Controleer in deze volgorde
1. **Talen:** open [[Instellingen > Genres & categorieën > Talen van de inhoud]]. Staat de taal aan?
2. **Categorieën:** is de categorie verborgen onder [[Categorieën tonen en verbergen]]?
3. **Ouderlijk toezicht:** [[Inhoud voor volwassenen verbergen]] kan ook per ongeluk titels verbergen.
4. **Keuze bij het toevoegen:** kijk naar je playlist onder [[Instellingen > Playlists]]. Staat daar dat jouw keuze items verbergt? Open [[Inhoud kiezen]] en kies [[Alles laden]].
5. **Defecte titels:** staat [[Gestoorde titels verbergen]] aan onder [[Instellingen > Speler > Bron & kwaliteit]]?
6. **Vernieuwen:** kies [[Opnieuw laden]] onder [[Instellingen > Playlists]].
## Nog steeds weg?
Kies [[Playlist volledig opnieuw laden]] onder [[Instellingen > Playlists]]. Je favorieten en aanmeldingen blijven.
Zei de app dat de playlist onvolledig aankwam? [Wat je dan doet](playlist-not-loading)
## Je gebruikt een Stalker-portaal
In het begin laadt de app maar een deel van elke categorie. Gebruik **zoeken**: dat vindt ook titels op het portaal. De zoekpagina laat zien hoever de titelindex is. Je kunt al in alles zoeken voordat hij klaar is.
Een filter in een categorie zoekt vanzelf verder. Vraagt hij erom, kies dan [[Verder zoeken]].
## Je playlist is weg na een herstart
Werk bij naar de nieuwste versie en laad de playlist opnieuw. Gebeurt het weer, [meld het dan](report-problem) alsjeblieft.

=== app-slow | fix | traag,lag,sloom,crash,geheugen,fire tv stick,vastlopen,opslag,cache
# De app is traag of crasht
Kleine sticks hebben weinig geheugen. Deze stappen helpen het meest.
1. Open [[Instellingen > Algemeen > Apparaatprestaties]] en kies [[Zwak apparaat]]. Dat zet animaties en voorvertoningen uit.
2. Laad [minder talen en categorieën](categories-languages). Dat helpt bij grote playlists meer dan al het andere.
3. Start de tv opnieuw: haal de stekker tien seconden uit het stopcontact.
4. Maak ruimte vrij. Verwijder ongebruikte apps en leeg de cache onder [[Instellingen > Opslag > Cache]].
5. [Installeer de nieuwste versie](update-fails).
! Na een update sorteert de app je playlist één keer op de achtergrond. Laat hem een paar minuten openstaan.
Crasht hij nog steeds? [Stuur ons het rapport](report-problem). Daarin staat wat er gebeurde.

=== phone-page | fix | qr,pagina opent niet,verkeerde code,vergrendeld,niet verbonden,wifi,gastennetwerk,6-cijferige code,vraagt opnieuw om de code
# De telefoonpagina opent niet
In de meeste gevallen zitten telefoon en tv niet op hetzelfde netwerk.
## Controleer dit
1. Telefoon en tv gebruiken **hetzelfde wifi-netwerk**. Niet een gastennetwerk, niet mobiele data.
2. **VPN uit** op de telefoon.
3. De app staat **open** op de tv.
4. Typ het adres onder de QR-code met de hand over, precies zoals het wordt getoond en met *http://*.
| Melding | Wat te doen |
| Verkeerde code | Lees de 6-cijferige code op de tv opnieuw. Hij verandert als de app opnieuw start |
| Vergrendeld | Te veel verkeerde codes. Wacht een minuut |
| Het apparaat is niet met wifi verbonden | Verbind eerst de tv met je thuisnetwerk |
## Nog steeds niets?
Sommige routers scheiden apparaten van elkaar. Zoek in de router naar *AP isolation* of *client isolation* en zet dat uit.

=== update-fails | fix | update,installeren,handtekening,play protect,geblokkeerd,schadelijk,onbekende bronnen,niet geïnstalleerd
# Een update installeren, of een mislukte update repareren
Je playlists en favorieten blijven behouden als je over de oude versie installeert.
## Bijwerken
1. Open [[Instellingen > Updates]].
2. Kies [[Nu op updates controleren]] en dan [[Downloaden en installeren]].
## Als het mislukt
? Wat zegt de tv?
= Niet toegestaan / onbekende apps
Sta [[Install unknown apps]] toe voor **IPVIO Stream** in de instellingen van de tv. [Waar je dat vindt](install).
= De handtekening klopt niet
Je geïnstalleerde versie komt van een andere bron. Maak eerst [een back-up](backup-transfer), verwijder hem daarna en installeer de [officiële versie](install).
= Play Protect blokkeert de app
Controleer of je het officiële bestand hebt gedownload. Als je het vertrouwt, kies dan [[Install anyway]] onder *Meer details*. Sommige boxen bieden dat niet. Voor die boxen hebben we nog geen oplossing.
= Download onvolledig of controlegetal klopt niet
Controleer de vrije opslag en probeer het opnieuw. Mislukt het weer, gebruik dan de Downloader-code **4200542**.
! Verwijder de app niet zonder back-up. Verwijderen wist playlists, favorieten en opnames.

=== report-problem | fix | bug,contact,hulp,ondersteuning,reddit,github,melden,diagnose,log
# Een probleem melden
Niets geholpen? Dan moeten we weten wat je tv ziet.
## Het rapport ophalen
1. Open [[Instellingen > Diagnose]].
2. Kies [[Openen op telefoon]] en scan de QR-code.
3. Kopieer de tekst op je telefoon.
Het rapport bevat geen adressen, gebruikersnamen of wachtwoorden.
## Versturen
{report}
Schrijf wat je deed, wat er gebeurde en welk apparaat je gebruikt. **Plaats nooit je playlistadres of inlog.**

=== privacy | about | privacy,gegevens,tracking,cookies,beveiliging,versleuteling,trakt,opslag,wachtwoord,vpn,kill switch,incognito,iptv-org,epgshare01,jellyfin,webdav,live sync
# Privacy en beveiliging
Wat de app en deze website met je gegevens doen.
## De app
IPVIO Stream is gratis en open source (GPL-3.0). Het heeft geen eigen accounts en geen eigen server. De ontwikkelaar ontvangt je gegevens niet, en de app heeft geen analyse en geen advertenties.
## Wat op je apparaat blijft
- Playlists en hun inloggegevens, favorieten, kijkgeschiedenis, instellingen en API-sleutels worden alleen op je apparaat opgeslagen.
- Playlistadressen met hun inloggegevens worden versleuteld met de Android-sleutelopslag als het apparaat die heeft. Zonder sleutelopslag worden ze onversleuteld opgeslagen.
- Een back-upbestand wordt alleen gemaakt als je erom vraagt. Jij kiest waar het heen gaat: een bestand, je telefoon of je eigen Google Drive als je dat aanzet. Playlists in een back-up zijn versleuteld met je wachtwoord. Back-ups van vóór versie 1.7 zijn niet versleuteld.
- ‘Verder kijken’ wordt zonder streamadressen opgeslagen en gesynchroniseerd. Back-ups van versie 1.5.8 of ouder bevatten die nog, en daarmee je aanmelding. Verwijder zulke bestanden.
- **Incognitomodus:** zolang die aanstaat, bewaart de app geen geschiedenis, hervatpunten, bekeken-markeringen of zoektermen. Je aanbieder ziet nog steeds wat je afspeelt.
## Waarmee de app verbinding maakt
- **Je playlistaanbieder** ontvangt de verzoeken die nodig zijn om inhoud af te spelen en weer te geven.
- **GitHub**: de app zoekt daar naar updates.
- **TMDB, OMDb en ondertitelservices** worden alleen gebruikt met sleutels die jij invoert. Zij ontvangen de titels die je opzoekt. TheIntroDB heeft geen sleutel nodig.
- **MDBList** (optioneel): met een sleutel stuurt de app titel-ID's en lijstadressen naar api.mdblist.com om beoordelingen en lijstitems op te halen. Zonder sleutel wordt niets verstuurd. De sleutel wordt op het apparaat versleuteld en zit niet in back-ups.
- **Xtream-back-upservers** krijgen de aanmelding van hun playlist. Voeg alleen adressen toe die je vertrouwt.
- **TMDB, slimme categorieën en kinderen** (optioneel): na je toestemming vraagt de app TMDB om algemene lijsten met titels. Voor het kindergedeelte en het kinderprofiel vraagt hij ook de leeftijdsgrens van kinder- en familietitels, op TMDB-nummer.
- **iptv-org** (optioneel, staat eerst uit): zenderlogo's en open zendergegevens. Die server en de servers van de logo's zien je IP-adres.
- **epgshare01.online** (optioneel, staat eerst uit): openbare tv-gidsen voor de landen die je kiest. Die server ziet je IP-adres.
- **Je eigen servers** (optioneel): Jellyfin krijgt één keer je naam en wachtwoord, en het model van het apparaat en de app-versie. Een netwerkmap krijgt je opnames en de aanmelding die je invoert. Wachtwoorden en toegangssleutels zitten in geen enkele back-up.
- **Google Drive** (optioneel): back-ups en Live sync gaan naar een map van de app in je eigen Drive. Playlists, aanmeldingen en API-sleutels komen daar alleen versleuteld met je synchronisatiewachtwoord. Namen van verborgen categorieën, lijsten en profielen, en instellingen, zijn daar niet versleuteld.
- **QR-codes voor hulp:** de tv stuurt niets. De link bevat het onderwerp, de foutcode, de taal, de app-versie en het model van het apparaat.
## Trakt (optioneel)
IPVIO Stream gebruikt Trakt, maar wordt niet door Trakt goedgekeurd of gecertificeerd. Het staat uit totdat je het verbindt onder [[Instellingen > Lijsten importeren]].
- De app leest je bekeken films en afleveringen en je kijklijst. Hij **leest alleen** en wijzigt je Trakt-account nooit. Elk profiel heeft een eigen verbinding.
- De titels worden op het apparaat vergeleken met je playlist. Er wordt niets anders dan naar Trakt verstuurd.
- Je logt op trakt.tv in op je telefoon. Trakt stuurt de telefoon dan door naar een [pagina van deze website](https://emrodev.github.io/IPVIO-Stream/trakt-callback/) die alleen een eenmalige code toont en niets opslaat of verstuurt.
- Het toegangs- en het vernieuwingstoken worden versleuteld met de Android-sleutelopslag. Zonder sleutelopslag wordt niets opgeslagen en wordt de aanmelding geweigerd. De tokens zitten niet in het back-upbestand.
- [[Trakt ontkoppelen]] op dezelfde pagina trekt het token bij Trakt in en verwijdert het van het apparaat.
## Wat je moet weten
- De pagina's van de **telefoonbediening** gebruiken gewoon HTTP in je thuisnetwerk en zijn alleen beveiligd met een 6-cijferige code. Gebruik ze alleen op je eigen, vertrouwde wifi. Wie de code heeft, kan bijvoorbeeld playlistadressen zien en wijzigen, en die kunnen wachtwoorden bevatten. Wat je op de telefoon typt, kunnen anderen in hetzelfde netwerk meelezen.
- **Onversleutelde verbindingen** zijn in de app toegestaan, omdat veel IPTV-aanbieders hun streams via gewoon HTTP aanbieden.
- **Certificaatproblemen:** als een certificaat niet bij de servernaam past, kan de app zonder waarschuwing van HTTPS naar HTTP overschakelen. Dat wordt gebruikt voor de Stalker-inlog, dus inloggegevens kunnen onversleuteld worden verstuurd.
- **VPN:** de kill switch staat eerst uit. Zonder die schakelaar gaat het verkeer zonder VPN verder als de tunnel wegvalt. Hij geldt alleen voor deze app, niet voor externe spelers of andere apps. [Meer over de VPN](vpn)
- **Eigen DNS-server:** gewone DNS stuurt de namen van bezochte hosts onversleuteld. Gebruik een https-adres voor versleutelde opzoekingen. De instelling dekt de videostream niet.
Alle bekende punten staan in de [beveiligingsnotities](https://github.com/Emrodev/IPVIO-Stream/blob/main/docs/SECURITY.md). Deze pagina is een samenvatting daarvan en van de [privacytekst](https://github.com/Emrodev/IPVIO-Stream/blob/main/docs/PRIVACY.md).
## Deze website
- Geen cookies, geen analyse, geen advertenties. Pagina's, lettertypen en afbeeldingen komen allemaal van deze website.
- **Lokale opslag** in je browser bewaart één ding: de taal, als je op de taalkeuze klikt.
- **Sessieopslag** bewaart de appversie, het apparaat en de foutcode uit een QR-code van de app, om een probleemmelding vooraf in te vullen. De browser wist die als je het tabblad sluit.
- De **zoekfunctie** draait in je browser.
- De **probleemmelding** verstuurt zelf niets. Kies je Reddit of GitHub, dan is je tekst onderdeel van de link die daar opent.
- De site wordt gehost door **GitHub Pages**. GitHub ontvangt wat elke webserver ontvangt, zoals je IP-adres en het adres van de pagina, inclusief wat een QR-code van de app daaraan toevoegt. Zie de [privacyverklaring van GitHub](https://docs.github.com/en/site-policy/privacy-policies/github-general-privacy-statement).
## Vragen
Stel je vraag op [GitHub](https://github.com/Emrodev/IPVIO-Stream/issues). Plaats nooit je playlistadres of inlog.

=== verify-apk | about | controleren,apk,handtekening,certificaat,sha-256,controlegetal,attestatie,echt,officieel
# De APK controleren
Controleer of je IPVIO-Stream.apk door het project is ondertekend.
Je hebt een computer nodig en het gedownloade bestand. Het officiële bestand staat op de [releasepagina](https://github.com/Emrodev/IPVIO-Stream/releases/latest).
## Het certificaat controleren
Elke release-APK is ondertekend met het certificaat van het project. De SHA-256-digest van dat certificaat is:
```
e447a64b67fa17ad8caf0372e93e8b52fc9809b9e4c17c75e8477538ebe8b560
```
Om een gedownload bestand te controleren:
```
apksigner verify --print-certs IPVIO-Stream.apk
```
De regel *certificate SHA-256 digest* moet de digest hierboven tonen. *apksigner* hoort bij de build-tools van de Android SDK.
! Is de digest anders, installeer dan het bestand niet.
## De build controleren (optioneel)
Releases die door GitHub Actions zijn gebouwd, hebben ook een herkomstattestatie. Die laat zien dat het bestand uit deze repository is gebouwd door de releaseworkflow. Controleer dat met de [GitHub CLI](https://cli.github.com/):
```
gh attestation verify IPVIO-Stream.apk --repo Emrodev/IPVIO-Stream
```
Releases die zijn gepubliceerd voordat de attestatiestap is toegevoegd, hebben geen attestatie.
Volgende stap: [installeer de app](install).

=== quick-start-tv | start | tv,eerste start,afstandsbediening,beginner,instellen,testlijst,fire tv,google tv,android tv
# Snelstart op je tv
Van de installatie tot de eerste zender, stap voor stap. Je hebt alleen je tv en de afstandsbediening nodig.
! IPVIO Stream levert geen inhoud. Zonder IPTV-aanbieder zijn er geen zenders, films of series. De app is alleen een afspeelprogramma.
Met je telefoon gaat het sneller: scan de QR-code op de tv en typ daar het adres in. De overige stappen blijven gelijk.
## 1. Haal het adres van je lijst op
Je aanbieder geeft je een webadres (M3U), of een server, gebruikersnaam en wachtwoord (Xtream). Zonder een van deze toont de app geen zenders.
Alleen even uitproberen? Gebruik de openbare testlijst: https://iptv-org.github.io/iptv/index.m3u
Dit is een gratis openbare lijst van een communityproject. Ze bevat ongeveer 11.000 zenders van internet, niet alleen voorbeelden. Wij beheren de lijst niet, en veel zenders werken niet meer of veranderen. Gebruik hem alleen om de app te proberen.
## 2. Installeer de app op je tv
IPVIO Stream werkt op Fire TV, Google TV en Android TV. Zo installeer je de app: [App installeren](install).
## 3. Open Add playlist
Open IPVIO Stream op je tv en kies [[Playlist toevoegen]].
{img:quick-add-playlist|Add playlist, choosing Enter it here}
## 4. Voer de playlist in
Kies [[Hier invoeren]], dan [[M3U-link]] (of [[Xtream-Login]]). Typ het adres of de inloggegevens met de afstandsbediening. Kies [[Toevoegen]]. Daarna toont de tv een venster "Choose on the phone" met een QR-code. Het kan ook zonder telefoon: kies [[Kies op de tv]] om het venster te sluiten en verder te gaan.
{img:quick-m3u-form|M3U link form on the TV}
{img:quick-url-typed|Address typed into the field, then Add}
{img:quick-choose-on-phone|Choose on the phone dialog, closed with Choose on the TV}
## 5. Kies landen en laad de zenders
De tv toont het scherm ‘Uit welke landen wil je iets kijken?’. In het begin is alles gekozen. Laat de landen weg die je niet nodig hebt en kies dan [[Laden]]. Met [[Losse categorieën kiezen]] kies je preciezer, met [[Kies op de telefoon]] doe je het op je telefoon, en [[Alles laden]] slaat de vraag over. Minder landen laden sneller. Wacht daarna tot de zenderlijst verschijnt.
{img:quick-countries|The country screen}
## 6. Als er niets gebeurt
- **"Not found (404) or server not found"**: het adres is fout, of de tv bereikt de server niet. Controleer het adres letter voor letter. Details: [De lijst laadt niet](playlist-not-loading).
