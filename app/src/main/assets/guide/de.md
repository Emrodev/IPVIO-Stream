=== install | start | download,apk,fire tv,firestick,google tv,android tv,downloader,4200542,vega,installieren
# App auf Fire TV oder Android TV installieren
Zwei Minuten mit der kostenlosen App „Downloader“. Ohne Konto.
## Welches Gerät hast du?
? Wähle dein Gerät und sieh, wie du installierst
= Fire TV
Einige neue Fire-TV-Modelle laufen mit Vega OS statt Android. Dort lassen sich Android-Apps wie diese nicht installieren.
1. Öffne den App-Store auf deinem Fernseher und installiere **Downloader** (von AFTVnews).
2. Öffne Downloader und gib den Code **4200542** ein. Die App wird geladen.
3. Der Fernseher fragt nach einer Erlaubnis. Erlaube Downloader, [[Unbekannte Apps zu installieren]].
4. Wähle **Installieren**, dann **Öffnen**.
**Wo ist diese Erlaubnis?** Öffne [[Einstellungen > Mein Fire TV > Entwickleroptionen > Unbekannte Apps installieren]] und schalte Downloader ein. Fehlen die *Entwickleroptionen*? Öffne [[Mein Fire TV > Info]] und drücke siebenmal OK auf den Namen deines Geräts.
= Google TV, Android TV oder Android-Box
1. Öffne den App-Store auf deinem Fernseher und installiere **Downloader** (von AFTVnews).
2. Öffne Downloader und gib den Code **4200542** ein. Die App wird geladen.
3. Der Fernseher fragt nach einer Erlaubnis. Erlaube Downloader, [[Unbekannte Apps zu installieren]].
4. Wähle **Installieren**, dann **Öffnen**.
**Wo ist diese Erlaubnis?** Suche in den Einstellungen des Fernsehers nach [[Apps > Sicherheit & Einschränkungen > Unbekannte Quellen]]. Schalte Downloader ein. Die Namen sind je nach Marke etwas anders.
= Android-Handy oder -Tablet
Lade die Datei im Browser von der [Download-Seite](https://github.com/Emrodev/IPVIO-Stream/releases/latest), öffne sie und erlaube die Installation.
= Fire TV mit Vega OS
**IPVIO läuft hier nicht.** Vega OS ist kein Android. Android-Apps wie diese lassen sich dort nicht installieren.
= Samsung-Fernseher (Tizen) oder LG-Fernseher (webOS)
**IPVIO läuft hier nicht.** Für Samsung Tizen und LG webOS gibt es keine Version.
= Apple TV
**IPVIO läuft hier nicht.** Für Apple TV gibt es keine Version.
! Du brauchst Android 7.0 oder neuer.
Du willst bei der Datei sichergehen? [APK prüfen](verify-apk).
Nächster Schritt: [Playlist hinzufügen](add-playlist).

=== add-playlist | start | m3u,xtream,stalker,mac,login,link,url,portal,demo,hinzufügen,welcher link,anmelden,user agent,kennung,seriennummer,device id,länder,aufräumen,drm,clearkey,widevine,unvollständig
# Playlist hinzufügen
IPVIO ist nur der Player. Die Sender kommen aus deiner eigenen Playlist.
! Die App enthält keine Sender, Filme oder Serien, und wir können dir keinen Link geben. Die Zugangsdaten bekommst du von deinem IPTV-Anbieter.
## Was hast du vom Anbieter bekommen?
? Wähle, was du hast
= Eine Internetadresse (M3U)
1. Wähle [[Hier eintragen]], dann [[M3U-Link]].
2. Gib die ganze Adresse ein, auch *http://* oder *https://*.
3. Wähle [[Hinzufügen]].
= Server, Benutzername und Passwort (Xtream)
1. Wähle [[Hier eintragen]], dann [[Xtream-Login]].
2. Gib Server, Benutzername und Passwort ein. Groß- und Kleinschreibung zählt.
3. Wähle [[Hinzufügen]].
= Portal-Adresse und MAC-Adresse (Stalker)
1. Wähle [[Hier eintragen]], dann [[Stalker-Portal]].
2. Gib die Portal-Adresse und die MAC-Adresse ein, zum Beispiel *00:1A:79:12:34:56*.
3. Wähle [[Hinzufügen]].
Das Portal lehnt die Anmeldung ab? Öffne [[Erweitert]] und ändere *Leere Felder: Automatisch* auf *Leere Felder: Leer senden*. Mach das nur, wenn dein Anbieter es verlangt oder die Anmeldung sonst nicht klappt.
= Eine Datei
Wähle [[Hier eintragen]], dann [[Datei vom Gerät]]. Hat dein Fernseher keine Dateiauswahl, [schick die Datei vom Handy](phone-setup).
= Noch nichts
Wähle [[Weiter ohne Playlist]]. Es öffnet sich eine Demo mit Beispielen, damit du dich umsehen kannst. Gespeichert wird nichts.
{img:add-playlist|Die Seite „Playlist hinzufügen“}
## Tippen dauert zu lange?
Scanne den QR-Code neben dem Formular und [tippe am Handy](phone-setup). Das ist der leichteste Weg.
## Nur laden, was du brauchst
Die App fragt, welche Länder und Kategorien sie laden soll. Am Anfang ist alles ausgewählt: Lass weg, was du nicht willst. Dann startet die App schneller und braucht weniger Speicher. Später änderst du das unter [[Einstellungen > Playlists > Inhalte wählen]].
## Sonderfälle
- **Dein Anbieter lässt nur eine bestimmte App zu:** Öffne [[Erweitert]] und stell die Kennung auf *Kennung: eigene*. Später findest du sie unter [[Einstellungen > Playlists > Bearbeiten]].
- **Geschützte Sender:** Sender mit ClearKey laufen. Widevine und PlayReady laufen nicht. Solche Streams lassen sich nicht herunterladen.
- **Zu viel in der Liste:** [[Einstellungen > Playlists > Playlist aufräumen]] hilft beim Aufräumen. [So geht es](categories-languages)
- **Eigener Server zu Hause:** [Jellyfin und Tvheadend](own-servers)
Lädt sie nicht? Weiter zu [Die Playlist lädt nicht](playlist-not-loading).
[So holst du alles aus IPVIO heraus](best-setup)

=== best-setup | start | beste einstellungen,tipps,tricks,empfohlen,erste schritte,einrichten,optimieren,personalisieren,anpassen,blog,einstieg,kinderprofil,checkliste
# So holst du alles aus IPVIO heraus
Einmal in der richtigen Reihenfolge eingerichtet, fühlt sich die App an wie für dich gemacht.
! IPVIO Stream liefert keinen Inhalt. Ohne IPTV-Anbieter gibt es keine Sender, Filme oder Serien. Die App ist nur ein Abspielprogramm.
Du musst nicht alles machen. Nimm, was dir gefällt, und lass den Rest weg. Wenig Zeit? Die Schritte 1 bis 3 bringen am meisten.
## 1. Playlist hinzufügen und nur behalten, was du schaust
Ohne Playlist gibt es nichts zu sehen, also [füge sie zuerst hinzu](add-playlist). Räum dann gleich auf. Welche Sprachen sprichst du? Welche Kategorien öffnest du nie? Alles, was du weglässt, macht die App schneller und übersichtlicher.
- Doch anders überlegt? Wähle neu mit [[Playlists > Inhalte wählen]] in den Einstellungen.
- Blende einzelne Kategorien unter [[Einstellungen > Genres & Kategorien > Kategorien ein- und ausblenden]] aus, oder lass dir von [[Einstellungen > Playlists > Playlist aufräumen]] helfen.
- Wie oft die Playlist neu geladen wird, stellst du ein unter [[Einstellungen > Playlists > Automatisch aktualisieren]]. Einmal am Tag ist ein guter Anfang.
## 2. Nimm das Handy statt der Fernbedienung
Sortieren, tippen und Favoriten wählen geht am Handy viel schneller. Öffne [[Handy-Suche]] unten im Menü und scanne den QR-Code. Du brauchst keine App. [So verbindest du dein Handy](phone-setup)
{img:shots/29-phone-setup-s|Einrichtung am Handy: Playlists, Kategorien, Lieblingsteams und API-Schlüssel}
## 3. Du magst Filme und Serien? Trag die API-Schlüssel ein
Die Schlüssel sind kostenlos und bringen Poster, Beschreibungen, Wertungen und Untertitel. Viele Extras weiter unten brauchen den TMDB-Schlüssel. Trag sie am Handy ein unter [[Einrichtung > API-Schlüssel]] oder am Fernseher unter [[Einstellungen > API-Schlüssel]].
| Schlüssel | Das bekommst du |
| TMDB | Poster, Beschreibungen, Besetzung, Trailer, Discover und Smart-Kategorien |
| OMDb | Wertungen von IMDb und Rotten Tomatoes |
| OpenSubtitles, SubDL | [Untertitel zum Herunterladen](find-subtitles) |
| MDBList | Weitere Wertungen, zum Beispiel von Metacritic und Letterboxd |
Starte die App danach einmal neu. [Hier bekommst du die Schlüssel](posters-ratings)
## 4. Filme und Serien nach deinem Geschmack
- **Discover:** Sag, wie du dich fühlst und wie viel Zeit du hast, und du bekommst Vorschläge aus deiner eigenen Playlist. So findest du Filme, von denen du gar nicht wusstest, dass du sie hast. Einschalten unter [[Einstellungen > Discover]].
- **Smart-Kategorien:** Raubüberfälle, Gefängnis, Zeitreisen, Slasher und viele mehr, die es bei normalen Genres nicht gibt. Du findest sie unter [[Einstellungen > Genres & Kategorien > Smart-Kategorien]].
- **Saubere Titel:** [[Einstellungen > Genres & Kategorien > Titel bereinigen]] blendet Kürzel wie *DE |* vor den Namen aus.
- **Anime-Fan?** Schalte den [[Anime-Bereich]] ein. Er bekommt einen eigenen Menüpunkt. Der Schalter ist auf der Seite der Smart-Kategorien.
- **Kinder im Haus?** Der [[Kinderbereich]] auf derselben Seite zeigt nur Kinder- und Familientitel bis zu dem Alter, das du wählst.
- **Deine Listen:** Hol deine Letterboxd-Watchlist oder deine MyAnimeList in die App oder verbinde Trakt, unter [[Einstellungen > Import & Trakt]].
- **Direkt zu den Kategorien:** Du brauchst die Startseiten von Filmen und Serien nicht? Schalte [[Filme und Serien direkt zu den Kategorien]] ein unter [[Einstellungen > Allgemein > Beim Start]].
{img:shots/13-discover-suggestion-s|Discover schlägt einen Titel aus deiner Playlist vor}
! Der Kids-Bereich ist keine Sperre. Der Rest der App bleibt offen. Für einen abgesperrten Bereich leg ein [Kinderprofil](profiles-parental) an.
**Der Stream bleibt ständig stehen?** Nimm den Download-Knopf auf der Seite eines Films oder einer Folge und schau später ohne Ladepausen. Lade nur, was du laden darfst, und beachte die Bedingungen deines Anbieters.
## 5. Räum Live-TV auf
1. Öffne am Handy [[Einrichtung > Live-TV-Kategorien]]. Schieb deine Kategorien nach oben und blende die anderen aus.
2. Such am Handy deine Sender und tipp auf den Stern. Sie sind jetzt in deinen [Favoriten](favorites). Am Fernseher hältst du dafür **OK** auf dem Sender gedrückt.
3. Du brauchst die eigenen Kategorien der App für Sport, Filme, Dokus, Kinder, Nachrichten und Musik nicht? Schalte [[Genre-Kategorien in Live TV]] aus unter [[Einstellungen > Live-TV & Guide > Sender]].
4. Auf derselben Seite entscheidet [[Sender-Qualitäten bündeln]], ob HD, FHD und 4K eines Senders in einer Zeile stehen.
5. Du hast eine eigene XMLTV-Adresse? Trag sie ein unter [[Einstellungen > Live-TV & Guide > TV-Programm]]. Sie füllt Lücken im TV-Guide.
6. Welche Player-Tasten du siehst und in welcher Reihenfolge, wählst du unter [[Einstellungen > Live-TV & Guide > Bedienung]].
{img:shots/03-live-list-s|Die Senderliste in Live-TV}
## 6. Bau dir deinen Sports Hub
Live-Spiele, Spielplan, Ligen und Tabellen an einem Ort. Richtig gut wird er, wenn er nur deinen Sport zeigt.
1. Schalte unter [[Einstellungen > Sports Hub > Sportarten]] alles aus, was du nicht schaust. [[Wettbewerbe]] macht dasselbe für einzelne Ligen und Pokale.
2. Öffne den Sports Hub, geh zu deinem Team und wähle [[Als Favorit merken]]. Am Handy geht es unter [[Einrichtung > Lieblingsteams]].
3. Mach dasselbe mit deinen Lieblingsligen.
4. Mit [[Sports Hub anpassen]] sortierst du die Reiter oder blendest sie aus. [Alles über den Sports Hub](sports-hub)
{img:shots/34-sports-favorites-s|Deine Teams und Ligen im Sports Hub}
Du schaust gar keinen Sport? Blende den Sports Hub im Menü aus, siehe Schritt 8.
## 7. Ton und Untertitel einmal einstellen
Das alles findest du unter [[Einstellungen > Ton & Untertitel]].
- Wähle deine Sprache unter [[Tonspur]]. Die App nimmt sie dann von selbst.
- Du schaust lieber im Original? Schalte [[Originalsprache zuerst]] ein.
- Du willst immer Untertitel? Stell [[Untertitel]] auf [[Immer an]] und wähle die Sprache.
- Größe, Farbe und Hintergrund wählst du unter [[Untertitel-Stil]]. Du siehst das Ergebnis sofort.
## 8. Mach sie schön
Du siehst die App jeden Tag, also such dir etwas aus, das dir gefällt.
- **Farben und Stil:** [[Einstellungen > Design und Farbe]]. [[Fertige Designs]] ändern den ganzen Look auf einmal.
- **Menü:** Blende aus, was du nie brauchst, und sortiere den Rest unter [[Einstellungen > Menü]].
- **Startseite:** Wähle deine Reihen unter [[Einstellungen > Startseite anpassen]].
{img:shots/24-design-colour-s|Design und Farbe mit Live-Vorschau}
## 9. Ein paar Einstellungen, die sich lohnen
- **Trailer:** Bei neuen Installationen sind sie aus. Schalte sie für die Startseite oder für die Seite eines Films oder einer Serie unter [[Einstellungen > Allgemein > Trailer]] ein.
- **Kein Bildschirmschoner:** [[Bildschirm beim Stöbern wach halten]] unter [[Einstellungen > Allgemein > Bedienung]] hält den Fernseher wach, solange die App offen ist. Praktisch, wenn du kurz aus dem Zimmer gehst. Normalerweise ist es schon an.
- **DNS und VPN:** Unter [[Einstellungen > Allgemein > DNS & VPN]] kannst du einen eigenen DNS-Server eintragen oder [ein VPN nutzen](vpn). Die meisten brauchen das nicht.
## 10. Mehrere Fernseher? Halte sie gleich
Verbinde Google Drive unter [[Einstellungen > Sicherung > Google Drive]] und schalte auf jedem Gerät *Live sync* ein. Favoriten und Verlauf sind dann überall gleich. [So richtest du Google Drive ein](google-drive)
Das war es. Viel Spaß beim Schauen!

=== phone-setup | start | handy,qr-code,fernbedienung,tastatur,tippen,scannen,4-stelliger code,smartphone,6-stelliger code,mit dem handy tippen,einfügen,diktieren,farbtasten
# Mit dem Handy tippen, suchen und steuern
QR-Code scannen, und dein Handy ist Tastatur und Fernbedienung. Ohne App auf dem Handy.
## Verbinden
1. Handy und Fernseher müssen im **selben WLAN** sein.
2. Öffne am Fernseher [[Handy-Suche]] ganz unten im Menü. Bei einem neuen Gerät nimmst du den QR-Code auf der Seite *Playlist hinzufügen*.
3. Scanne den QR-Code mit der Handy-Kamera.
4. Gib den **6-stelligen Code** ein, den der Fernseher zeigt. Das Handy merkt ihn sich, bis die App am Fernseher neu startet.
{img:phone-remote|Die Fernbedienung am Handy}
## Das geht am Handy
- **Fernbedienung:** Pfeile, OK, Lautstärke, Sender, Pause und Spulen. Läuft etwas, kannst du auch Ton und Untertitel wechseln oder online nach Untertiteln suchen.
- **Suche:** Film, Serie oder Sender finden und am Fernseher starten.
- **Einrichtung:** Playlists hinzufügen, ändern und löschen, Kategorien sortieren und ausblenden, API-Schlüssel eintragen, Farbtasten belegen, Sprache ändern.
## Am Fernseher mit der Handy-Tastatur tippen
1. Verbinde das Handy einmal wie oben.
2. Geh am Fernseher auf ein Eingabefeld, zum Beispiel die Suche.
3. Das Handy zeigt *Mit dem Handy tippen*. Tippe, füge ein oder diktiere, dann wähle *Fertig*.
Passwörter, Schlüssel und Adressen, die schon am Fernseher stehen, zeigt das Handy nie an. Was du tippst, ersetzt sie. Eine PIN gibst du nur mit der Fernbedienung ein.
## Eine Playlist vom Handy schicken
Lass die Handy-Seite offen, nachdem du die Playlist geschickt hast. Fragt der Fernseher nach den Inhalten, wählst du sie gleich dort aus.
! Die Verbindung bleibt in deinem Heimnetz und ist nicht verschlüsselt. Nutze sie nicht im öffentlichen WLAN.
Die Seite öffnet sich nicht? Weiter zu [Die Handy-Seite öffnet sich nicht](phone-page).

=== remote-keys | start | fernbedienung,tasten,knöpfe,lange drücken,ok halten,menü,umschalten,zappen,zahlen,farbtasten,rote taste,grün,gelb,blau,belegen,tasten anpassen,tasten zurücksetzen
# Was die Tasten der Fernbedienung machen
Der wichtigste Trick: OK gedrückt halten. Das öffnet fast überall ein Menü.
{remote}
## Der Trick: OK halten
Halte **OK** eine halbe Sekunde auf einem Sender, Film, einer Kategorie oder Liste. Ein Menü öffnet sich mit *Zu Favoriten*, *Nach oben* und mehr. Hat deine Fernbedienung eine **Menü-Taste**, geht es auch damit.
## Während Live-TV läuft
| Taste | Was passiert |
| Hoch / Runter | Voriger oder nächster Sender |
| Links | Senderliste |
| Rechts | TV-Guide |
| OK | Steuerung zeigen |
| OK halten oder 0 | Zurück zum letzten Sender |
| Zahlen | Direkt zu dieser Sendernummer |
| Rot, Grün, Gelb, Blau | Am Anfang nichts. Du wählst die Funktion selbst |
## Während ein Film läuft
| Taste | Was passiert |
| Links / Rechts | Zurück oder vor spulen |
| OK | Pause und weiter |
| Hoch / Runter | Steuerung zeigen |
| 0 bis 9 | Springt zu 0 % bis 90 % |
Sind Hoch und Runter für dich verkehrt herum? Das änderst du unter [[Einstellungen > Live-TV & Guide > Bedienung]].
## Gib den Tasten eine eigene Funktion
Farbtasten, gehaltenes OK, gehaltene Pfeile im Live-TV-Player und Tasten wie Info, Guide und Menü können tun, was du möchtest.
1. Öffne [[Einstellungen > Allgemein > Fernbedienung]].
2. Wähle eine Taste, dann [[Drücken]] oder [[Halten]], dann die Funktion. Zum Beispiel *Letzter Sender*, *Inkognito-Modus ein/aus* oder *Technische Infos (bleiben an)*.
3. Deine Taste fehlt? Wähle [[Taste hinzufügen]] und drück sie. Passiert nichts, behält das Gerät diese Taste für sich.
Die Farbtasten kannst du auch [am Handy](phone-setup) unter *Einrichtung*, *Farbtasten* belegen. Nur dort wählst du einen bestimmten Sender oder eine Kategorie.
Halten funktioniert mit deiner Fernbedienung nicht? Drück die Taste zweimal schnell. Das zählt als Halten.
! Geht etwas nicht mehr? Halte im Player 5 Sekunden lang **Zurück**. Danach sind alle Tasten außer den Farbtasten wieder normal.
Keine Taste nimmt auf. Zum Aufnehmen nutzt du den [Aufnahme-Knopf im Player](rewind-record).

=== favorites | watch | favorit,favoriten,herz,senderliste,eigene liste,sortieren,reihenfolge,verschieben
# Favoriten speichern und eigene Senderlisten anlegen
Halte OK auf einem Sender. Alles beginnt dort.
## Sender als Favorit
1. Geh in **Live-TV** auf den Sender.
2. Halte **OK** gedrückt.
3. Wähle [[Zu Favoriten]].
Bei Filmen und Serien: Titel öffnen und dort [[Zu Favoriten]] wählen.
{img:hold-ok-menu|Das Menü nach langem OK auf einem Sender}
## Favoriten sortieren
Halte **OK** auf einem Favoriten und wähle [[Nach oben]] oder [[Nach unten]]. In dieser Reihenfolge schaltest du auch um.
## Eigene Liste anlegen
1. Halte **OK** auf einem Sender und wähle [[Neue Senderliste …]].
2. Gib der Liste einen Namen, zum Beispiel *Kinder* oder *Nachrichten*.
3. Halte bei weiteren Sendern wieder **OK** und füge sie zur Liste hinzu.
## Favoriten oder Meine Liste?
**Favoriten** (Herz) sind Dinge, die du magst, auch Sender. **Meine Liste** (Lesezeichen) ist für Filme und Serien, die du später sehen willst.

=== tv-guide | watch | epg,guide,programm,sendung,was läuft,erinnerung,archiv,catchup,verpasst,automatische erinnerung,erinnern,später aufnehmen,event,pay-per-view,ppv
# TV-Guide öffnen und benutzen
Sehen, was jetzt und später läuft, erinnern lassen und Verpasstes nachholen.
## Guide öffnen
Drücke **Rechts**, während ein Sender läuft.
Du willst ihn im Menü haben? Dort ist er am Anfang ausgeblendet. Blende ihn ein unter [[Einstellungen > Menü]].
{img:tv-guide|Der TV-Guide}
## Im Guide
- **Links / Rechts:** frühere und spätere Sendungen
- **Hoch / Runter:** Sender
- **OK auf laufender Sendung:** ansehen
- **OK auf späterer Sendung:** erinnern lassen
- **OK halten auf einer späteren Sendung:** [aufnehmen](rewind-record) oder jedes Mal erinnern lassen
- **OK auf vergangener Sendung:** aus dem Archiv ansehen, falls der Sender eines hat
## Automatische Erinnerungen
Die App kann dich von selbst an eine Sendung, ein Team oder eine Liga erinnern.
1. Halte im TV-Guide **OK** auf einer Sendung und wähle [[Automatisch erinnern …]].
2. Oder trag Namen unter [[Einstellungen > Live-TV & Guide > Erinnerungen]] ein.
Die App sucht nur, solange sie offen ist, und nur im geladenen TV-Guide.
## Event-Sender ohne TV-Guide
Bei manchen Sendern stehen Spiel und Uhrzeit im Namen. Schalte [[Uhrzeiten aus Sendernamen lesen]] unter [[Einstellungen > Live-TV & Guide > Sender]] ein. Das Event erscheint dann als Sendung, und Live-TV bekommt die Kategorie *Events nach Uhrzeit*.
! Dein Anbieter bestimmt, welche Sender ein Archiv haben und wie viele Tage es reicht.
Guide leer oder falsch? Weiter zu [Der TV-Guide ist leer oder falsch](guide-empty).

=== rewind-record | watch | aufnehmen,aufnahme,pause,zurückspulen,timeshift,puffer,usb,rote taste,aufnahme planen,timer,rückspulzeit,stunden,fat32,4 gb,nas,webdav,aufnahme abgebrochen
# Live-TV anhalten, zurückspulen und aufnehmen
Live-TV stoppen, zurückspringen oder eine Sendung für später behalten.
## Anhalten und zurückspulen
1. Öffne [[Einstellungen > Live-TV & Guide > Zurückspulen und Aufnehmen]].
2. Schalte [[Live TV zurückspulen]] ein. Wähle unter [[Rückspulzeit]] 30 Minuten bis 4 Stunden, oder lass *Nach Puffergröße* stehen und wähle eine [[Puffergröße]]. 512 MB reichen für etwa 10 bis 20 Minuten in HD.
3. Jetzt kannst du einen Sender anhalten und mit den Spultasten zurückspringen.
4. Mit [[Zurück zu Live]] bist du wieder in der Gegenwart.
5. Für weite Sprünge zeigst du die Steuerung und gehst mit **Hoch** auf die Leiste. Halte Links oder Rechts und drück OK. Am Handy tippst oder ziehst du auf der Leiste.
Eine Stunde braucht etwa 2 bis 7 GB. Wird der Speicher knapp, kommst du weniger weit zurück. Einen USB-Stick oder eine SD-Karte wählst du unter [[Speicherort für den Puffer]].
! Das geht bei normalen Live-Streams, nicht bei HLS. Der Puffer wird gelöscht, wenn du den Sender wechselst, den Player schließt oder die App 5 Minuten verlässt. Aufnahmen laufen weiter.
## Aufnehmen
1. Drück **OK**, während ein Sender läuft, und wähle den runden Knopf [[Aufnehmen]]. Die rote Taste der Fernbedienung nimmt nicht auf.
2. Die Sendung wird bis zu ihrem Ende laut TV-Guide aufgenommen.
3. Du findest sie unter [[Live TV > Aufnahmen]].
Einen USB-Stick wählst du dort in den Einstellungen unter [[Speicherort für Aufnahmen]].
! Einen Sender aufnehmen und einen anderen schauen braucht eine zweite Verbindung bei deinem Anbieter. Aufnahmen im App-Ordner werden gelöscht, wenn du die App deinstallierst.
## Eine Aufnahme planen
1. Halte im TV-Guide **OK** auf einer späteren Sendung und wähle [[Aufnehmen]].
2. Wenn du magst, gib Minuten davor und danach dazu.
3. Alle geplanten Aufnahmen stehen unter [[Einstellungen > Live-TV & Guide > Zurückspulen und Aufnehmen]].
Lass das Gerät an und die App offen. Wir haben nicht getestet, ob ein Gerät auch aus dem Standby oder bei geschlossener App aufnimmt. Eine ganze Serie kannst du noch nicht planen.
## Aufnahmen kopieren
Auf derselben Seite kannst du fertige Aufnahmen auf Google Drive oder in einen [Netzwerkordner zu Hause](own-servers) kopieren. Die Aufnahme auf dem Gerät bleibt. Während der Kopie zu Google Drive siehst du eine Benachrichtigung. Android 15 begrenzt, wie lange eine Kopie dauern darf.
## Eine Aufnahme bricht ab oder startet nicht
| Meldung | Was du tun kannst |
| Speicher fast voll | Mach Speicher frei oder wähle einen anderen Ort |
| Datei an der 4-GB-Grenze (FAT32) | Stick oder Karte sind mit FAT32 formatiert. Nimm den internen Speicher oder einen Stick mit anderem Format |
| Aufnahme nicht möglich: am Speicherort sind weniger als 300 MB frei | Lösche alte Aufnahmen oder nimm einen anderen Stick |
| nicht fertig gespeichert (App oder Gerät beendet?) | Lass das Gerät während der Aufnahme an |

=== audio-subtitles | watch | sprache,tonspur,original,untertitel,cc,schriftgröße,stil,synchron,mehrere sprachen,originalsprache,verzögerung,asynchron
# Sprache und Untertitel ändern
Nur für diesen Film oder als Standard für alles.
## Beim Ansehen
1. Zeig die Steuerung: im Film mit **Hoch** oder **Runter**, bei Live-TV mit **OK**.
2. Öffne [[Audio & Untertitel]].
3. Wähle Tonspur und Untertitel. Die App merkt sich das für diesen Titel.
{img:audio-subtitles|Audio und Untertitel im Player}
## Standard festlegen
Öffne [[Einstellungen > Ton & Untertitel]]. Wähle deine bevorzugte Tonspur, eine zweite Wahl und die Sprache der Untertitel. Größe, Farbe und Hintergrund der Untertitel stehen auch dort.
Du magst lieber das Original? Schalte [[Originalsprache zuerst]] ein. Filme starten dann in ihrer Originalsprache, wenn dein Anbieter sie hat.
## Ein Titel in mehreren Sprachen
Auf seiner Seite startet [[Abspielen]] die Sprache, die am besten zu dir passt. Mit [[Sprache]] wählst du eine andere. Bei einer Serie hältst du in dieser Liste **OK**, um eine Sprache zu wählen, ohne abzuspielen. *Automatisch* hebt die Wahl auf.
## Ton oder Untertitel kommen zu früh oder zu spät
Öffne im Player [[Einstellungen]] und ändere [[Ton-Verzögerung]] oder [[Untertitel-Verzögerung]]. Bei Live-Sendern korrigiert die App Untertitel mit falscher Uhr von selbst.
## Deine Sprache fehlt?
Es gibt nur, was dein Anbieter in den Stream gepackt hat. Fehlen Untertitel, kannst du sie [online suchen](find-subtitles).

=== find-subtitles | watch | subdl,opensubtitles,untertitel suchen,kein schlüssel,herunterladen,tageslimit,suchbegriff ändern,falsche folge,schlüssel löschen
# Untertitel online finden
Der Player kann im Internet nach Untertiteln suchen. Dafür brauchst du einmal einen kostenlosen Schlüssel.
## Einmal einrichten
1. Leg auf **subdl.com** ein kostenloses Konto an und kopiere deinen **API-Schlüssel** von der Kontoseite.
2. Öffne am Fernseher [[Einstellungen > API-Schlüssel > Untertitel]] und trag ihn bei *SubDL* ein. Der Schlüssel ist lang, [nimm also dein Handy](phone-setup).
3. Drücke [[Speichern und prüfen]]. Ein grünes *Schlüssel gültig* heißt: Es klappt.
## Suchen
1. Öffne im laufenden Film [[Audio & Untertitel]].
2. Wähle [[Untertitel online suchen]].
3. Wähle einen Treffer. Beim nächsten Mal lädt die App ihn von selbst.
Falsche Treffer? Ändere den Suchbegriff über der Liste, zum Beispiel auf einen anderen Namen oder auf *S02E05*. Du kannst auch auf der [Handy-Fernbedienung](phone-setup) suchen.
## Wenn es nicht klappt
| Meldung | Was tun |
| Kein Schlüssel für die Untertitel-Suche | Schlüssel eintragen wie oben |
| Tageslimit erreicht | Bis morgen warten oder SubDL nehmen |
| Keine Ergebnisse | Der Dienst hat für diesen Titel oder diese Sprache nichts |
OpenSubtitles geht auch, ist kostenlos aber stark begrenzt.

=== sports-hub | watch | sport,fußball,spiele,match,ergebnisse,live,tabelle,liga,team,tor-hinweis,anstoß,k.o.-runde,konferenz,filter,ergebnisse verbergen,spoiler
# Sports Hub: Spiele, Ergebnisse und deine Sender
Sieh, welches Spiel gerade auf welchem deiner Sender läuft, und öffne es mit einem Druck.
! Ergebnisse und Spielpläne kommen aus öffentlichen Daten, meist von ESPN. Sie können zu spät kommen oder fehlen. Welche Spiele du sehen kannst, hängt von deiner Playlist ab.
## Einrichten
1. Schalte unter [[Einstellungen > Sports Hub > Sportarten]] jede Sportart aus, die du nicht schaust. [[Wettbewerbe]] macht dasselbe für Ligen und Pokale. Viele kleinere sind am Anfang aus, zum Beispiel Boxen, Darts, Rugby und MotoGP.
2. Öffne den Sports Hub und merk dir deine Teams und Ligen als Favoriten.
3. Wähle [[Sports Hub anpassen]]. Unter [[Vorlagen]] richtest du alles in einem Schritt ein, zum Beispiel [[Live zuerst]] oder [[Meine Teams]].
Dir gefiel der Hub vorher besser? Wähle [[Klassisch]] unter [[Einstellungen > Sports Hub > Ansicht des Sports Hub]].
## Ein Spiel schauen
- **OK auf einem Spiel:** öffnet seine Seite mit Ereignissen, Statistik und Tabelle. [[Live ansehen]] startet den Sender.
- **Mehrere Sender:** Sender in deinen Sprachen stehen vorn. Die App nimmt deine Tonsprachen und die Sprache der App.
- **Falscher Sender oder keiner?** Öffne das Spiel und wähle [[Sender zuordnen]].
- **Mehrere Spiele gleichzeitig:** Wähle im Reiter *Live* [[Konferenz]]. Jedes Spiel braucht eine eigene Verbindung bei deinem Anbieter.
- **Andere Spiele beim Schauen:** Öffne *Laufende Spiele* im Menü des Live-TV-Players. OK wechselt zu dem Spiel.
## Nur zeigen, was du sehen kannst
Öffne oben im Hub den Filter-Knopf.
- [[Auf meinen Sendern]] zeigt nur Spiele, die einer deiner Sender zeigt.
- [[In meinen Sprachen]] zeigt nur Spiele auf einem Sender in deinen Sprachen.
- [[Diesen Filter speichern]] merkt sich deine Auswahl unter einem Namen. Ein Druck holt sie zurück. Halte **OK** darauf, um sie umzubenennen oder zu löschen.
Die Liste ist leer? Wähle [[Filter zurücksetzen]]. Die App liest die Sprache aus den Namen deines Anbieters, sie kann also fehlen oder falsch sein.
## Ein Team finden oder vorausschauen
- **Suche:** Die Lupe oben findet Teams, Wettbewerbe, Spiele und Sportsendungen.
- **Ganze Woche:** Stell im Reiter *Spielplan* [[Tag]] auf [[Woche]].
- **Pokalspiele:** Die Seite eines Pokals oder Turniers hat den Reiter [[K.-o.-Runden]], sobald diese Runde beginnt.
- **Knappe Spiele:** [[Jetzt spannend]] in der Übersicht zeigt knappe Spiele kurz vor dem Ende, bisher nur NBA, NHL und College Football.
## Erinnerungen und Tor-Hinweise
1. Schalte [[Live-Ergebnisse]] unter [[Einstellungen > Sports Hub]] ein. Ohne sie gibt es keine Hinweise.
2. Wähle unter [[Hinweise]], was du wissen willst. [[Erinnern]] legt fest, wie früh: 5, 10, 15 oder 30 Minuten vor dem Start.
3. Der Wettbewerb muss eingeschaltet sein. Die eigene Liga eines Lieblingsteams zählt immer.
An gemerkte Spiele und Sendungen erinnert dich die App auch, wenn sie geschlossen ist. Das Gerät muss an sein, und die App braucht die Erlaubnis für Benachrichtigungen.
Kommt der Hinweis vor dem Tor auf deinem Bildschirm? Erhöhe auf derselben Seite [[Verzögerung]].
## Keine Spoiler
Schalte [[Ergebnisse verbergen]] unter [[Einstellungen > Sports Hub > Reiter des Sports Hub]] ein. Das gilt auch für die Seite eines beendeten Spiels und die Handy-Fernbedienung. [[Ergebnis zeigen]] zeigt ein einzelnes Spiel. Schlagzeilen in den News können Ergebnisse trotzdem nennen.
## Wenn etwas fehlt
? Was stimmt nicht?
= Keine Spiele oder keine Ergebnisse
1. Ist [[Live-Ergebnisse]] unter [[Einstellungen > Sports Hub]] an?
2. Ist der Wettbewerb unter [[Wettbewerbe]] an?
3. Manche kleineren Wettbewerbe haben keine Live-Minute und laden langsam.
= Kein Sender für ein Spiel
Die App vergleicht das Spiel mit deinem TV-Guide und den Sendernamen. Ist dein [TV-Guide leer](guide-empty)? Dann findet sie weniger. Mit [[Sender zuordnen]] geht es immer.
= „Jetzt spannend“ fehlt
Es erscheint nur, solange ein knappes Spiel läuft, und nie, wenn [[Ergebnisse verbergen]] an ist.

=== live-tv | watch | live-tv,senderliste,sender suchen,neue sender,qualität,hd,4k,logo,bild-in-bild,mehrfachansicht,zuletzt gesehen,player-tasten,inkognito,schwarzes bild
# Mehr aus Live-TV herausholen
Finde Sender schneller und richte den Player so ein, wie du ihn magst.
## Einen Sender finden
- **In der Liste suchen:** Wähle [[Sender suchen]] über der Senderliste. Mehrere Wörter gehen auch, zum Beispiel *4K UK*. [[Schließen]] zeigt wieder die ganze Liste.
- **Nur Kategorien oder nur mit Archiv:** Nimm [[Nur Kategorien]] und [[Nur Catch-up]] über dem Eingabefeld.
- **Neue Sender:** Die Kategorie [[Neu]] zeigt, was dein Anbieter in den letzten 7 Tagen hinzugefügt hat. Sie erscheint nur, wenn es etwas Neues gibt.
## Qualitäten eines Senders
[[Sender-Qualitäten bündeln]] fasst HD, FHD und 4K eines Senders in einer Zeile zusammen. Halte **OK** auf dem Sender, um eine andere Qualität zu wählen. Mit [[Qualitäten aus allen Kategorien]] zeigt das Menü auch die aus anderen Kategorien. Beides steht unter [[Einstellungen > Live-TV & Guide > Sender]].
## Logos und Genres
Auf derselben Seite:
- [[Senderlogos ergänzen]] ergänzt fehlende Logos. Für einen einzelnen Sender hältst du **OK** darauf und wählst [[Eigenes Logo]].
- [[Freie Senderdaten nutzen]] sortiert mehr Sender in die Genres ein und erkennt mehr Sender für Erwachsene.
Beides ist am Anfang aus und lädt Listen des freien Projekts iptv-org.
## Den Player einrichten
- **Tasten:** Öffne im Player [[Einstellungen]] und wähle [[Tasten anordnen]]. OK nimmt eine Taste auf, Links und Rechts verschieben sie, Hoch blendet sie aus.
- **Position:** [[Position der Tasten]] unter [[Einstellungen > Live-TV & Guide > Bedienung]] setzt die Tasten nach links, in die Mitte oder nach rechts.
- **Zuletzt gesehen:** Blende die Reihe auf derselben Seite mit [[„Zuletzt gesehen“ zeigen]] aus.
- **Schwarzes Bild beim Umschalten?** Lass [[Letztes Bild beim Senderwechsel]] unter [[Einstellungen > Player > Quelle & Qualität]] an.
## Nebenbei etwas anderes sehen
- **Kleines Fenster über anderen Apps:** Öffne im Player [[Einstellungen]] und wähle [[Android-Bild-in-Bild]]. Oder schalte [[Bild-in-Bild beim Drücken von Home]] unter [[Einstellungen > Player > Quelle & Qualität]] ein. Nicht jedes Gerät kann das.
- **Mehrere Sender:** Wähle in Live-TV [[Mehrfachansicht]]. Jeder Sender braucht eine eigene Verbindung.
## Keine Spuren hinterlassen
Den [[Inkognito-Modus]] findest du im Menü des Players und unter [[Einstellungen > Speicher > Verlauf]]. Solange er an ist, merkt sich die App nichts, was du schaust oder suchst. Er endet, wenn du die App schließt.

=== movies-series | watch | filme,serien,folgen,trailer,herunterladen,download,nächste folge,weiterschauen,staffeln,discover,offline,spoiler
# Filme und Serien: Folgen, Trailer und Downloads
Kleine Einstellungen für einen langen Abend.
## Serien
- **Nächste Folge:** Sie startet von selbst. Nach drei Folgen ohne Tastendruck fragt die App [[Schaust du noch?]]. Das schaltest du mit [[Nach drei Folgen nachfragen]] unter [[Einstellungen > Player > Intro und nächste Folge]] ab.
- **Keine Pause zwischen den Folgen:** [[Nächste Folge vorab laden]] auf derselben Seite ist am Anfang an. Bei Stalker-Portalen geht das nicht.
- **Aufbau:** Wähle [[Zwei Spalten]], [[Klassisch]] oder *TIVIM8* unter [[Einstellungen > Ansicht > Serienseite]].
- **Keine Spoiler:** [[Folgenbilder ausblenden]] auf der Seite der Serie verdeckt die Bilder.
## Weiterschauen
Halte **OK** auf einem Titel, um ihn aus der Reihe zu nehmen. [[Rückgängig]] holt ihn ein paar Sekunden lang zurück.
## Trailer
Bei neuen Installationen startet kein Trailer von selbst. Schalte das unter [[Einstellungen > Allgemein > Trailer]] ein. Auf der Startseite kannst du auch **OK** auf einem Titel halten und [[Trailer]] wählen. Ohne TMDB-Schlüssel gibt es Trailer nur, wenn dein Xtream-Anbieter sie mitschickt.
## Downloads
1. Öffne den Film oder die Serie und wähle [[Herunterladen]].
2. Du findest ihn im Menü unter [[Downloads]]. Er läuft ohne Internet.
3. Unter [[Einstellungen > Downloads]] wählst du den Ort, nur WLAN und [[Automatisch löschen]] nach 14, 30 oder 90 Tagen.
Jedes Profil hat eigene Downloads. Geschützte Streams lassen sich nicht herunterladen. Lade nur herunter, was du darfst.
## Etwas Neues finden
- **Discover** schlägt Titel aus deiner Playlist vor. Mit [[Mag ich]] und [[Mag ich nicht]] lernt es deinen Geschmack. Du brauchst einen [TMDB-Schlüssel](posters-ratings).
- **Details beim Stöbern:** Am Fernseher zeigt das Raster über den Postern Jahr, Genre, Bewertung und Beschreibung des markierten Titels.

=== posters-ratings | setup | tmdb,omdb,mdblist,api-schlüssel,keine poster,cover,imdb,bewertung,trailer,beschreibung,bilder,schlüssel löschen,schlüssel entfernen,trakt,letterboxd
# Poster, Beschreibungen und Bewertungen
Bilder fehlen? Zwei kostenlose Schlüssel lösen das.
## Brauchst du das?
Mit einem Xtream-Login bekommt die App Bilder und Texte oft vom Anbieter. Bei einer einfachen M3U-Adresse gibt es meist keine. Dann hilft ein TMDB-Schlüssel.
## TMDB: Poster, Besetzung, Trailer
1. Leg ein kostenloses Konto auf [themoviedb.org](https://www.themoviedb.org/signup) an und melde dich an.
2. Öffne dein Profilbild, dann **Einstellungen > API**, und fordere einen Schlüssel für private Nutzung an.
3. Kopiere den **API-Schlüssel** mit 32 Zeichen. Nicht den langen *Read Access Token*.
4. Öffne am Fernseher [[Einstellungen > API-Schlüssel]], trag ihn bei *TMDB* ein und drücke [[Speichern und prüfen]].
5. Starte die App einmal neu.
## OMDb: Bewertungen von IMDb und Rotten Tomatoes
1. Fordere auf [omdbapi.com](https://www.omdbapi.com/apikey.aspx) einen **FREE**-Schlüssel an.
2. Klick auf den **Aktivierungslink** in der E-Mail. Ohne ihn geht der Schlüssel nicht.
3. Trag ihn bei *OMDb* unter [[Einstellungen > API-Schlüssel]] ein.
## Einen Schlüssel ändern oder löschen
Die Schlüssel stehen als Text da, du kannst sie also prüfen. Das rote **X** hinter einem Schlüssel löscht ihn.
! Schlüssel mit der Fernbedienung tippen macht keinen Spaß. [Öffne die Seite am Handy](phone-setup) und füge sie ein. Die Schlüssel bleiben auf deinem Gerät.

=== categories-languages | setup | ausblenden,kategorien,sprache,filter,gruppen,zu viele sender,ausländische,genres,aufräumen,präfix,kürzel,sortieren,neueste zuerst,kids,anime,smarte kategorien,urdu,bengali,portugiesisch
# Kategorien und Sprachen ausblenden
Tausende fremde Sender? Behalte nur deine.
## Nur deine Sprachen laden
1. Öffne [[Einstellungen > Genres & Kategorien > Sprachen der Inhalte]].
2. Schalte Sprachen aus, die du nicht brauchst, oder wähle [[Nur meine Sprache]].
3. Die Playlist lädt neu. Sie ist jetzt kleiner und schneller.
Die App liest die Sprache aus den Namen der Kategorien, zum Beispiel *TR |*. Namen, die sie nicht kennt, bleiben sichtbar.
## In einem Rutsch aufräumen
1. Öffne [[Einstellungen > Playlists]] und wähle [[Playlist aufräumen]].
2. Geh die Fragen durch: Länder für Live-TV, Kategorien nur aus Trennzeilen, lesbare Namen, doppelte Sender, Logos.
3. Nichts ändert sich, bevor du [[Übernehmen]] wählst. [[Aufräumen rückgängig machen]] holt alles zurück.
## Einzelne Kategorien ausblenden
Öffne [[Einstellungen > Genres & Kategorien > Kategorien ein- und ausblenden]]. Such nach einem Namen, zum Beispiel *Sport*, und schalte alle Treffer auf einmal aus oder ein. Das wirkt sofort.
Bei vielen Kategorien geht es [am Handy](phone-setup) unter *Einrichtung* schneller.
{img:hide-categories|Kategorien ein- und ausblenden}
## Nach Genre sortieren
[[Automatische Genres]] sortiert Filme und Serien nach Drama, Komödie, Anime und so weiter. Das braucht einen [TMDB-Schlüssel](posters-ratings) und dauert beim ersten Mal einige Minuten.
## Smarte Kategorien, Anime und Kids
Unter [[Einstellungen > Genres & Kategorien > Smart-Kategorien]] bekommst du Sammlungen wie Raubzüge oder Zeitreisen. [[Anime-Bereich]] und [[Kinderbereich]] bekommen einen eigenen Menüpunkt. Alle brauchen einen TMDB-Schlüssel, und die App fragt, bevor sie etwas lädt.
## Kürzere Namen
[[Einstellungen > Genres & Kategorien > Titel bereinigen]] blendet Kürzel wie *DE |* oder *NF -* vor den Namen aus. Eigene kannst du ergänzen.
## Titel sortieren
- **Eine Kategorie:** Nimm den Knopf [[Diese Kategorie]] über den Postern. [[Wie überall]] macht es rückgängig.
- **Alle Kategorien:** Öffne oben die Schnelleinstellungen und nutze [[Sortierung der Titel]]. [[Sortierung der Kategorien]] sortiert die Namen der Kategorien.

=== design-menu | setup | farbe,thema,textgröße,schrift,größer,seitenleiste,menü,reihenfolge,startseite,abgeschnitten,rand,app-symbol,icon,logo,fertige designs,kartenstil,serienseite,einstellungen zurücksetzen
# Aussehen, Schriftgröße und Menü ändern
Größer, ruhiger oder einfach nach deinem Geschmack.
| Du willst | Geh zu |
| Alles größer oder kleiner | [[Einstellungen > Design und Farbe > Anzeigegröße]] |
| Andere Farben | [[Einstellungen > Design und Farbe > Farbthema]] |
| Einen ruhigeren Stil | [[Einstellungen > Design und Farbe > Stil]] |
| Den ganzen Look auf einmal ändern | [[Einstellungen > Design und Farbe > Fertige Designs]] |
| Ein anderes App-Symbol wählen | [[Einstellungen > Design und Farbe > App-Symbol]] |
| Den Aufbau der Serienseite ändern | [[Einstellungen > Ansicht > Serienseite]] |
| Farbige Senderkarten | [[Einstellungen > Live-TV & Guide > Sender > Kartenstil]] |
| Der Rand ist abgeschnitten | [[Einstellungen > Design und Farbe > Bildschirmrand einstellen]] |
| Menüpunkte ordnen oder ausblenden | [[Einstellungen > Menü]] |
| Reihen der Startseite wählen | [[Einstellungen > Startseite anpassen]] |
| Das Menü rechts oder oben haben | [[Einstellungen > Menü > Position]] |
{img:design|Design und Farbe}
Fertige Designs: 8 komplette ändern Farben, Schrift und Stil, 15 ändern nur die Farben. Manche Geräte zeigen ein neues App-Symbol erst nach einem Neustart.
## Etwas verstellt?
Jede Einstellungsseite hat unten [[Diese Seite zurücksetzen]]. Das setzt alle Einstellungen dieser Seite zurück, sonst nichts. [[Einstellungen > Alles zurücksetzen]] macht das für alle Seiten. Playlists, Favoriten und Verlauf bleiben.

=== profiles-parental | setup | kinder,pin,erwachsene,18,profil,wer schaut,sperre,jugendschutz,kindersicherung,kinderprofil,kindersicherung,profilbild,pin vergessen,altersfreigabe,hauptprofil
# Profile und Jugendschutz
Eigene Favoriten für jeden und eine PIN für Inhalte ab 18.
## Profil anlegen
1. Öffne [[Einstellungen > Profile]] und wähle [[Profil hinzufügen]].
2. Schalte [[Beim Start fragen: Wer schaut?]] ein, wenn die App jedes Mal fragen soll.
3. Mit [[Bild wählen]] gibst du dem Profil ein Bild.
Jedes Profil hat eigenen Verlauf, eigene Favoriten, eigene Downloads und eine eigene Kindersicherung. Auch Trakt verbindest du pro Profil. Die Playlist ist für alle gleich. Löschst du ein Profil, sind alle seine Daten weg.
## Ein Kinderprofil anlegen
Ein Kinderprofil zeigt nur Filme und Serien bis zum gewählten Alter und die Sender, die du aussuchst. Es gibt kein Menü und keine Einstellungen.
1. Trag einen [TMDB-Schlüssel](posters-ratings) ein. Ohne ihn kennt die App die Altersfreigaben nicht.
2. Öffne [[Einstellungen > Profile]] und wähle [[Kinderprofil hinzufügen]]. Wähle das höchste Alter.
3. Leg eine PIN für das Hauptprofil fest, falls es keine hat. **Schreib sie auf.**
4. Wähle [[Altersfreigaben erlauben]], dann [[Sender für Kinder auswählen]].
Zum Verlassen wählst du [[Kinderprofil verlassen]] und gibst die PIN des Hauptprofils ein. Das gilt auch nach einem Neustart.
! PIN vergessen? Der einzige Ausweg: Lösche die App-Daten in den Einstellungen des Geräts und spiel dann eine [Sicherung](backup-transfer) ein. Leg also vorher eine an. Das Kinderprofil sperrt nur diese App, nicht den Fernseher.
## Inhalte für Erwachsene ausblenden
1. Öffne [[Einstellungen > Jugendschutz]].
2. Schalte [[Inhalte für Erwachsene ausblenden]] ein.
3. Wähle [[PIN festlegen]], damit es niemand wieder ausschaltet.
! Der Filter sucht nach Wörtern wie *XXX*, *Adult* oder *18+* in den Namen. Alles kann er nicht finden. Prüf es selbst, bevor Kinder die App benutzen.
## Andere Profile sperren
Gib deinem eigenen Profil mit [[PIN hinzufügen]] eine PIN. Dann lässt es sich nur noch mit dieser PIN öffnen. Soll die App bei jedem Start danach fragen? Schalte [[Beim Start immer nach der PIN fragen]] ein.

=== boomer-mode | setup | einfach,eltern,großeltern,senioren,oma,opa,große kacheln,verlassen,beenden,komme nicht raus,einfacher modus,boomer mode,seniorenmodus,pin vergessen
# Einfacher Modus: ganz leicht für Eltern und Großeltern
Große Kacheln, kein Menü, keine Suche. Du richtest ein, sie wählen nur noch aus. In früheren Versionen hieß er *Boomer Mode*.
## Einrichten
1. Öffne [[Einstellungen > Einfacher Modus]].
2. Wähle mit [[Sender auswählen]] die Sender. Ohne Auswahl erscheinen deine Favoriten.
3. Wähle Filme und Serien und die Größe der Kacheln.
4. Starte mit [[Einfachen Modus starten]].
{img:boomer-mode|Der Einfache Modus}
## So kommst du wieder raus
Wähle ganz unten [[Einfachen Modus beenden]] oder halte **10 Sekunden lang die Zurück-Taste**. Ist [[PIN beim Beenden]] an, gibst du deine PIN ein. Am Handy berührst du lange die Überschrift oben.

=== autostart | setup | mit tv starten,automatisch öffnen,einschalten,berechtigung,letzter sender,startsender,über anderen apps einblenden,adb,keine einstellungsseite
# App beim Einschalten öffnen
Und auf Wunsch gleich deinen Sender.
## Mit dem Fernseher starten
1. Öffne [[Einstellungen > Allgemein > Beim Start]] und schalte [[Beim Einschalten des Geräts öffnen]] ein.
2. Fehlt eine Berechtigung, wähle [[Einstellung öffnen]] und erlaube IPVIO Stream *Über anderen Apps einblenden*.
3. Es öffnet sich nichts? Wähle [[Anleitung]]. Die App zeigt dann den Weg von Hand, mit einem Befehl für den Computer (adb).
4. Geh zurück zur App. Sie prüft die Berechtigung von selbst.
! Manche Geräte, zum Beispiel einzelne Fire-TV-Modelle, blockieren das trotzdem. Das kann die App nicht ändern.
## Mit einem Sender starten
- **Der letzte Sender:** Schalte [[Letzten Sender beim Start abspielen]] unter [[Einstellungen > Allgemein]] ein.
- **Immer derselbe Sender:** Halte **OK** auf dem Sender und wähle [[Als Startsender festlegen]].

=== vpn | setup | vpn,wireguard,kill-switch,conf,ip-adresse,dns,neu verbinden,vpn getrennt,tunnel
# Ein VPN in der App nutzen
Schick den Verkehr über deinen VPN-Anbieter, mit deiner eigenen WireGuard-Datei.
## Einrichten
1. Lade bei deinem VPN-Anbieter eine **WireGuard-Datei** (.conf) herunter. OpenVPN-Dateien gehen nicht.
2. Öffne [[Einstellungen > Allgemein > DNS & VPN]].
3. Wähle [[WireGuard-Datei auswählen]], oder [[Import im WLAN starten]], um die Datei vom Handy zu schicken.
4. Wähle [[VPN verbinden]] und erlaube die Frage von Android.
! Die App enthält keinen VPN-Dienst. Wir haben es nicht auf jedem Gerät getestet.
## Zwei nützliche Schalter
- [[Beim Start der App verbinden]]: Die App verbindet sich bei jedem Start von selbst.
- [[Kill-Switch]]: Ohne VPN nutzt diese App kein Internet. Er gilt nur für diese App, nicht für externe Player, andere Apps oder das Gerät.
Beide sind am Anfang aus. Zusammen wirken sie am besten.
## Wenn etwas nicht klappt
? Was zeigt der Fernseher?
= „VPN getrennt“
Dein Verkehr läuft nicht mehr über das VPN. Oft hat eine andere VPN-App übernommen, denn Android erlaubt nur eine zur selben Zeit. Schließ sie und wähle [[Neu verbinden]].
= „Der VPN-Server antwortet nicht“
Die App hat gerade kein Internet.
1. Wähle [[Neu verbinden]].
2. Immer noch nichts? Der Server ist gestört oder die Datei ist veraltet. Lade bei deinem VPN-Anbieter eine Datei für einen anderen Server herunter.
= „Der Name des VPN-Servers wurde nicht gefunden“
Prüfe das Internet des Fernsehers. Gehen andere Apps, lade bei deinem VPN-Anbieter eine neue Datei herunter.
= „VPN nicht verbunden“
Der Kill-Switch sperrt das Internet der App. Wähle [[Neu verbinden]], oder [[Ohne VPN weiter]], wenn du es gerade nicht brauchst.
= „VPN konnte nicht verbunden werden. Siehe Einstellungen > Allgemein > DNS & VPN.“
Die App konnte sich beim Start nicht verbinden. Öffne die Seite und wähle [[VPN verbinden]]. Vielleicht fragt Android noch einmal nach der Erlaubnis.
= Die App warnt, dass die Datei nicht den ganzen Verkehr durch das VPN schickt
Die Datei gilt nur für einen Teil des Verkehrs. Der Kill-Switch schützt dann nicht vollständig. Hol dir bei deinem VPN-Anbieter eine Datei für den ganzen Verkehr.
= Keine Videos, Listen oder Bilder bei eingeschaltetem Kill-Switch
Das VPN ist nicht verbunden. Auch Videos von einem Server zu Hause laufen dann nicht. Aufnahmen und Aktualisierungen bei geschlossener App pausieren ebenfalls.

=== own-servers | setup | jellyfin,tvheadend,nas,webdav,netzwerkordner,netzwerkfreigabe,smb,heimserver,medienserver,eigener server
# Eigener Server: Jellyfin, Tvheadend, Netzwerkordner
Nur nötig, wenn du zu Hause einen Server betreibst, zum Beispiel auf einem Computer oder NAS.
Alles steht unter [[Einstellungen > Playlists > Eigene Server]].
! Diese Funktionen sind nicht mit jedem Server getestet. [Sag uns bitte Bescheid](report-problem), wenn etwas nicht geht.
## Jellyfin: deine eigenen Filme und Serien
1. Wähle [[Jellyfin öffnen]].
2. Gib die Adresse ein, zum Beispiel *192.168.1.10:8096*, dazu deinen Namen und dein Passwort.
3. Wähle einen Film oder eine Folge. Es geht dort weiter, wo du auf dem Server aufgehört hast.
Die App liest nur: Dein Fortschritt geht nicht an Jellyfin zurück.
## Tvheadend: Fernsehen über Antenne, Kabel oder Satellit
Füge die Senderliste von Tvheadend als M3U-Playlist hinzu, zum Beispiel *http://192.168.1.10:9981/playlist/channels*. Der TV-Guide kommt von selbst. Ein Login mit Name und Passwort geht nicht.
## Netzwerkordner für Aufnahmen
1. Wähle [[Ordner einrichten]].
2. Gib die WebDAV-Adresse ein, zum Beispiel *http://192.168.1.10/webdav/recordings*, und den Login.
3. Mit [[Aufnahmen automatisch kopieren]] wird jede fertige Aufnahme kopiert, nur im WLAN oder LAN.
Windows-Freigaben (SMB) gehen nicht. Mit *http* statt *https* gehen Login und Aufnahme unverschlüsselt durch dein Netzwerk.

=== backup-transfer | setup | sicherung,backup,wiederherstellen,neuer fernseher,umziehen,zweites gerät,übertragen,backup-passwort,verschlüsselt,playlists wiederherstellen,passwort vergessen,usb-stick
# Alles auf einen neuen Fernseher mitnehmen
Playlists, Favoriten und Verlauf ziehen mit um. Ohne Konto.
## Am alten Fernseher
1. Öffne [[Einstellungen > Sicherung > Handy (WLAN)]].
2. Wähle [[Übertragung im WLAN starten]] und scanne den QR-Code mit dem Handy.
3. Du willst die Playlists mitnehmen? Wähle am Fernseher [[Playlists mit Passwort freigeben]] und tippe ein Passwort mit mindestens 8 Zeichen.
4. Lade die Sicherung auf dein Handy.
## Am neuen Fernseher
1. Installiere die App. Wähle auf der Seite *Playlist hinzufügen* [[Sicherung wiederherstellen]], dann [[Vom Handy oder Computer (WLAN)]].
2. Lade die Datei vom Handy hoch. Sind Playlists drin, tippst du am Fernseher das Passwort. Die App startet neu und alles ist da.
Auch eine leere Startseite bietet [[Sicherung wiederherstellen]] an, und später findest du es unter [[Einstellungen > Sicherung]]. Für einen USB-Stick nimmst du dort den Reiter [[Datei]].
{img:backup|Die Seite „Sicherung“}
! Ohne das Passwort kann niemand die Playlists in der Sicherung öffnen. Versionen vor 1.7 stellen sie aus so einer Datei nicht wieder her. Ältere Sicherungen sind nicht verschlüsselt und enthalten deine Passwörter. Schick sie niemandem.
## Was nicht in der Sicherung ist
Die PIN der Kindersicherung, der MDBList-Schlüssel, Aufnahmen, Downloads und das App-Symbol. Die Adresse deines eigenen TV-Programms ist nur in der verschlüsselten Sicherung in Google Drive.
Mehrere Fernseher sollen immer gleich bleiben? Nimm [Google Drive](google-drive).

=== google-drive | setup | sync,cloud,google,mehrere fernseher,abgleich,passwort,geräte,synchronisieren,tägliche sicherung,automatische sicherung,playlists synchronisieren,einstellungen synchronisieren,rückgängig
# Mehrere Fernseher mit Google Drive abgleichen
Favoriten und Verlauf kommen mit von Zimmer zu Zimmer.
## Verbinden
1. Öffne [[Einstellungen > Sicherung > Google Drive]].
2. Wähle [[Mit Google verbinden]]. Der Fernseher zeigt einen Code.
3. Öffne am Handy **google.com/device**, gib den Code ein und bestätige.
4. Schalte *Live sync* ein.
5. Mach dasselbe auf jedem Fernseher.
*Live sync* und [[Täglich automatisch sichern]] sind zwei getrennte Schalter. Kommt die tägliche Sicherung seit einem Update nicht mehr? Schalte sie wieder ein.
## Mehr als Favoriten und Verlauf abgleichen
Unter [[Weitere Bereiche synchronisieren]] kannst du auch Playlists und Zugangsdaten, eigene Listen, ausgeblendete Kategorien, die Reihenfolge, das TV-Programm, Profile und Einstellungen einschalten. Mach das an jedem Fernseher.
- Änderungen von anderen Geräten gelten ab dem nächsten Start. Mit [[Jetzt neu starten]] geht es sofort.
- Etwas ging schief? Wähle [[Letzte Übernahme rückgängig]].
- Der Abgleich löscht nie Playlists oder Profile.
## Auch die Playlists?
Playlists und API-Schlüssel werden nur gesichert, wenn du es willst. Sie sind mit einem **Sync-Passwort** aus mindestens 8 Zeichen verschlüsselt. Nimm auf allen Geräten dasselbe.
! Vergisst du das Sync-Passwort, lassen sich die Playlists in Drive nicht mehr lesen. Auch wir können das nicht.
Die App sieht in deinem Drive nur ihren eigenen Ordner *IPVIO Stream Sync*.

=== playlist-not-loading | fix | laden,fehlgeschlagen,401,403,404,512,884,zeitüberschreitung,server nicht gefunden,xtream,stalker,abgebrochen,unvollständig,titel fehlen nach dem laden,429,458
# Die Playlist lädt nicht
Die Meldung am Fernseher verrät schon viel.
## Was zeigt der Fernseher?
? Wähle deine Meldung
= Zugang abgelehnt (401 oder 403) {401 403}
Der Server nimmt deine Zugangsdaten nicht an.
1. Prüfe Benutzername und Passwort Zeichen für Zeichen. Groß- und Kleinschreibung zählt.
2. Prüfe, ob dein Abo noch läuft.
3. Geht der Login in einer anderen App? Dann [melde es uns](report-problem). Manche Anbieter sperren bestimmte Apps.
Immer noch abgelehnt? Manche Anbieter lassen nur eine bestimmte [Kennung](add-playlist) zu. Bei einem Stalker-Portal versuchst du *Leere Felder: Leer senden*.
= Nicht gefunden (404) oder Server nicht gefunden {404 dns}
Die Adresse ist falsch oder veraltet.
1. Such nach Tippfehlern, Leerzeichen und einem fehlenden Port wie *:8080*.
2. Frag deinen Anbieter nach der aktuellen Adresse.
= 512 oder Verbindung abgelehnt {512 refused}
Der Server weist dich ab. Meist ist die Adresse alt oder gesperrt. Frag deinen Anbieter nach der aktuellen.
= Zeitüberschreitung, keine Verbindung oder 5xx {timeout 5xx}
1. Öffne eine andere App, zum Beispiel YouTube, und prüfe so dein Internet.
2. Starte Router und Fernseher neu.
3. Geht das Internet, hat der Anbieter ein Problem. Versuch es in einer Stunde wieder.
= Der Anbieter begrenzt die Verbindungen (429, 458, 509) {429 458 509}
1. Beende IPVIO und andere Player auf allen Geräten.
2. Warte eine Minute und lade die Playlist noch einmal.
= Das Zertifikat passt nicht, oder die sichere Verbindung ist fehlgeschlagen {tls}
Frag deinen Anbieter nach der aktuellen Adresse. Prüfe auch, ob Datum und Uhrzeit am Fernseher stimmen.
= Zu groß für den Speicher dieses Geräts {memory}
Lade weniger Sprachen. Die App bietet dafür gleich [[Sprachen wählen]] an. Mehr unter [Kategorien und Sprachen ausblenden](categories-languages).
= Zu wenig freier Speicherplatz {storage}
Lösch unbenutzte Apps auf dem Fernseher und versuch es noch einmal.
= Das Portal hat keine Sender geliefert {portal empty}
Prüfe die MAC-Adresse mit deinem Anbieter. Sie beginnt meist mit *00:1A:79*.
= Die Playlist kam unvollständig an
Der Anbieter hat nur einen Teil der Liste geschickt.
1. Schließ die App auf anderen Geräten mit demselben Login.
2. Warte ein paar Minuten und lade die Playlist neu.
3. Immer noch unvollständig? Lösche die Playlist und füge sie neu hinzu. Dann fängt die App frisch an.
= Es lädt ewig
Große Playlists brauchen beim ersten Mal mehrere Minuten. Bewegt sich lange nichts, brich ab und wähle nur deine Sprachen und Kategorien.
## Immer noch nichts?
Teste den Login auf einem anderen Gerät. Geht er dort auch nicht, kann nur dein Anbieter helfen.

=== channel-not-playing | fix | sender,schwarzes bild,startet nicht,verbindung unterbrochen,neuer versuch,maximale verbindungen,401,403,458,offline,bild friert ein,anderes gerät,drm,widevine,erneut versuchen,andere quelle,gestört,kill-switch
# Ein Sender oder Film startet nicht
Finde zuerst heraus, ob es einer ist oder alle.
## Was passiert?
? Betrifft es einen Sender oder alles?
= Nur diesen Sender oder Film
Wahrscheinlich ist er beim Anbieter gestört.
1. Warte ein paar Minuten und versuch es wieder.
2. Halte **OK** auf dem Sender und wähle eine andere [[Qualität]], falls es eine gibt.
3. Wähle [[Neu laden]] unter [[Einstellungen > Playlists]]. Vielleicht hat der Anbieter die Adresse geändert.
= Alle Sender
1. Prüfe dein Internet mit einer anderen App.
2. Läuft es gerade auf einem anderen Gerät? Viele Abos erlauben nur **eine Verbindung**. Beende es dort und warte eine Minute.
3. Ist dein Abo abgelaufen? [[Einstellungen > Playlists]] zeigt das Datum, wenn dein Anbieter es sendet.
4. Ist ein VPN an? Schalte es zum Testen aus, oder ein, falls dein Anbieter eins verlangt. Mit eingeschaltetem [Kill-Switch](vpn) läuft nichts, solange das VPN nicht verbunden ist.
5. Fehler 403 auf jedem Sender, aber die Playlist lädt? [Installiere die neueste Version](update-fails). Bleibt es so, trag eine [Kennung](add-playlist) ein, die dein Anbieter annimmt.
= Filme gehen, Live-TV nicht
Oft sind alle Verbindungen belegt. Schalte [[Live-Vorschau auf der Startseite]] aus, unter [[Einstellungen > Player > Netzwerk und Bildrate]]. Sie braucht eine zweite Verbindung.
= Ton ist da, das Bild bleibt schwarz
Vielleicht kann dein Gerät dieses Format nicht. Probier eine niedrigere [[Qualität]]. Hast du die *Tunneling-Wiedergabe* eingeschaltet, schalte sie wieder aus.
= Es steht immer „Verbindung unterbrochen – neuer Versuch“
Der Stream bricht ab. Weiter zu [Das Bild ruckelt oder bleibt stehen](buffering).
= Es steht „Vielleicht nutzt gerade ein anderes Gerät die Verbindung – neuer Versuch …“ da
1. Stoppe andere Geräte mit demselben Login.
2. Warte. Die App versucht es von selbst weiter, mit längeren Pausen.
= Das Bild friert ein, der Ton läuft weiter
Die App startet das Bild von selbst neu. Passiert es oft, wähle eine niedrigere [[Qualität]].
= Der Sender ist geschützt (DRM)
Sender mit ClearKey laufen. Widevine und PlayReady laufen nicht, und die App kann das nicht ändern.
= Der Sender hat ein Warnzeichen oder ist weg
Er lief mehrmals nicht. Mit [[Einstellungen > Player > Quelle & Qualität > Gestörte Sender erneut prüfen]] prüft die App solche Sender einmal pro Woche. Lass es aus, wenn dein Login nur eine Verbindung erlaubt und du mehrere Geräte nutzt.
= Kein Bild oder starkes Ruckeln trotz schnellem Internet
Schalte [[Einstellungen > Player > Quelle & Qualität > FFmpeg-Decoder für H.264-Video]] ein. Das wirkt nur auf Geräten, die diesen Decoder haben.
## Welche Meldung zeigt der Fernseher?
? Wähle deine Meldung
= Zugang abgelehnt (401 oder 403) {401 403}
1. Prüfe dein Abo. Vielleicht ist es abgelaufen: [[Einstellungen > Playlists]] zeigt das Datum, wenn dein Anbieter es sendet.
2. Prüfe Benutzername und Passwort. Hast du neue Zugangsdaten bekommen? Dann ändere sie in der Playlist.
3. Schalte ein VPN zum Testen aus. Oder ein, falls dein Anbieter eines verlangt.
= Dieser Sender oder Titel verweigert den Zugriff (403) {geo}
Dein Zugang ist in Ordnung. Oft gibt es diesen Sender nur in einigen Ländern oder nur auf der Website des Senders. Probiere einen anderen. Geht der auch nicht, schau bei *Zugang abgelehnt*.
= Nicht mehr vorhanden (404 oder 410) {404 410}
Dein Anbieter hat ihn entfernt oder verschoben. Wähle [[Neu laden]] unter [[Einstellungen > Playlists]] und versuche es noch einmal.
= Maximale Verbindungen erreicht (429, 458, 509) {429 458 509}
1. Beende IPVIO und andere Player auf allen Geräten.
2. Warte eine Minute und versuche es noch einmal.
3. Passiert das oft? Schalte [[Live-Vorschau auf der Startseite]] unter [[Einstellungen > Player > Netzwerk und Bildrate]] aus. Sie braucht eine zweite Verbindung.
= Der Server lehnt die Verbindung ab (512) {512}
Meist ist die Server-Adresse alt oder gesperrt. Frag deinen Anbieter nach der aktuellen Adresse.
= Der Anbieter hat ein Problem (500 bis 599) {5xx}
Hier hilft nur warten. Versuche es später noch einmal oder wähle einen anderen Sender.
= Keine Verbindung zum Anbieter {timeout}
1. Öffne eine andere App, zum Beispiel YouTube, und prüfe dein Internet.
2. Starte Router und Fernseher neu.
3. Das Internet geht? Dann ist der Server des Anbieters gestört. Versuche es später noch einmal.
= Das Zertifikat passt nicht {tls}
Frag deinen Anbieter nach der aktuellen Adresse. Prüfe auch, ob Datum und Uhrzeit am Fernseher stimmen.
= Das Gerät kann das Format nicht abspielen, oder der Stream ist fehlerhaft {format}
1. Halte **OK** auf dem Sender oder Titel und wähle eine niedrigere [[Qualität]], zum Beispiel HD statt 4K.
2. Hast du die *Tunneling-Wiedergabe* eingeschaltet? Schalte sie wieder aus.
3. Probiere einen anderen Sender. Geht nur dieser nicht, ist der Stream beim Anbieter kaputt.
= Das Portal hat keine Abspiel-Adresse geliefert {portal}
Warte ein paar Minuten und versuche es noch einmal. Bleibt es so, frag deinen Anbieter, ob deine MAC-Adresse noch aktiv ist.
! Deine Meldung ist nicht dabei? Schau bei [Was die Fehlermeldungen bedeuten](error-messages).
## Die Knöpfe unter der Meldung
| Knopf | Was er macht |
| Erneut versuchen | Startet den Sender oder Titel noch einmal |
| Andere Quelle | Nimmt eine andere Quelle desselben Titels, wenn es eine gibt |
| Vorheriger Sender | Geht zurück zu dem Sender, den du davor geschaut hast |
| Zurück | Schließt den Player |
Startet ein Sender nicht, erscheinen diese Knöpfe nach etwa 30 bis 50 Sekunden. Die App versucht es im Hintergrund weiter.

=== error-messages | fix | fehler,code,401,403,404,410,429,458,509,512,500,503,zertifikat,format,fehlerhaft,vpn getrennt,vpn nicht verbunden,aufnahme abgebrochen,unvollständig,anderes gerät,leer senden
# Was die Fehlermeldungen bedeuten
Such deine Nummer oder deinen Text. Die meisten Fehler kommen vom Anbieter, nicht von der App.
| Meldung | Bedeutung | Was tun |
| 401 / 403 Zugang abgelehnt | Login falsch oder Abo abgelaufen | Login prüfen, Anbieter fragen |
| 404 / 410 Nicht mehr vorhanden | Sender oder Titel wurde entfernt | Playlist [[Neu laden]] |
| 429 / 458 / 509 Maximale Verbindungen | Zu viele Geräte gleichzeitig | Andere Geräte beenden, eine Minute warten |
| Vielleicht nutzt gerade ein anderes Gerät die Verbindung – neuer Versuch … | Dein Login läuft auf einem anderen Gerät | Stoppe es dort. Die App versucht es weiter |
| 512 Verbindung abgelehnt | Server-Adresse alt oder gesperrt | Nach der aktuellen Adresse fragen |
| 500 bis 599 | Der Anbieter hat ein Problem | Später wieder versuchen |
| Keine Verbindung zum Anbieter | Internet oder Server ist weg | Internet, Router und VPN prüfen |
| Zertifikat passt nicht | Adresse passt nicht zum Server | Nach der aktuellen Adresse fragen |
| Videoformat nicht abspielbar | Zu viel für dieses Gerät | Niedrigere Qualität, HD statt 4K |
| Stream fehlerhaft oder nicht unterstützt | Kaputter Stream | Andere Qualität oder anderen Sender probieren |
| Zu wenig freier Speicherplatz | Der Fernseher ist voll | Unbenutzte Apps löschen |
| Inhalte zu groß für den Speicher | Playlist zu groß | [Weniger Sprachen laden](categories-languages) |
| Die Playlist kam nur unvollständig an. Bitte später erneut versuchen. | Der Anbieter hat nur einen Teil geschickt | [Lade sie später neu](playlist-not-loading) |
| Das Portal hat die Anmeldung abgelehnt. Adresse und MAC-Adresse prüfen. | Portal-Adresse oder MAC-Adresse ist falsch | Prüfe beide, dann versuch [*Leer senden*](add-playlist) |
| Aufnahme abgebrochen | Speicher voll, 4-GB-Grenze oder keine Verbindung | [Siehe Aufnahmen](rewind-record) |
| VPN nicht verbunden | Der Kill-Switch sperrt das Internet der App | [Verbinde das VPN neu](vpn) |
| VPN getrennt | Das VPN ist beendet | [Verbinde das VPN neu](vpn) |
| Der VPN-Server antwortet nicht | Der VPN-Server ist gestört oder falsch | [Nimm einen anderen Server](vpn) |
## Wer kann es beheben?
Die App zeigt nur, was dein Anbieter schickt. Bei 401, 403, 458, 512 und 5xx kann nur er helfen.

=== buffering | fix | ruckeln,stockt,puffer,hängt,langsames internet,ladekreis,4k,wlan,bleibt stehen,fallback-sender,ersatzsender,vorauslesen,qualität wechseln,filme stocken
# Das Bild ruckelt oder bleibt stehen
Meist liegt es an der Verbindung. Teste in dieser Reihenfolge.
## Schnelltest
1. Probier einen **anderen Sender**. Läuft der gut, liegt es am ersten Sender.
2. Wähle eine **niedrigere Qualität**. 4K braucht viel Tempo.
3. Stell den Fernseher näher an den Router oder nimm ein **Netzwerkkabel**.
4. Starte Router und Fernseher neu.
## Einstellungen, die helfen
| Einstellung | Wo |
| Größerer Puffer | [[Einstellungen > Player > Netzwerk und Bildrate > Puffer (bei langsamem Internet)]] |
| Nach Abbruch länger versuchen | [[Einstellungen > Player > Netzwerk und Bildrate > Automatische Neuversuche]], dort *Mehr* |
| Qualität begrenzen | [[Einstellungen > Player > Quelle & Qualität]] |
| Von selbst die Qualität wechseln | [[Einstellungen > Player > Quelle & Qualität > Live TV: bei Ruckeln andere Qualität]] |
| Filme weiter im Voraus laden | [[Einstellungen > Player > Netzwerk und Bildrate > Größeres Vorauslesen für Filme (Beta)]] |
| Schwachen Stick entlasten | [[Einstellungen > Allgemein > Geräteleistung > Schwaches Gerät]] |
Das Vorauslesen geht nur mit Android 8.1 oder neuer und mehr als 3 GB Arbeitsspeicher. Es überbrückt kurze Aussetzer. Ist deine Leitung immer zu langsam, hilft es nicht.
## Einen eigenen Ersatzsender wählen
Ruckelt ein Sender, hängt er oder startet er nicht, kann die App auf einen Sender wechseln, den du bestimmst.
1. Halte **OK** auf dem Sender und wähle [[Fallback-Sender wählen]].
2. Halte **OK** auf dem anderen Sender und wähle *Als Fallback für „…“*.
3. Schalte [[Live TV: bei Ruckeln andere Qualität]] ein, siehe Tabelle oben.
Bis zu drei sind möglich. Zurück geht die App erst, wenn du den Sender wechselst.
## Nur am Abend?
Dann ist der Anbieter oder deine Leitung überlastet. Ein größerer Puffer hilft etwas. Der Rest liegt beim Anbieter.
## Filme zucken, ohne zu laden?
Schalte auf derselben Player-Seite [[Bildrate anpassen]] ein.

=== no-sound | fix | ton,kein ton,stumm,leise,lautstärke,ac3,dts,dolby,soundbar,laut,asynchron,ton-verzögerung,ton zu früh,ton zu spät,ton hört auf
# Kein Ton oder zu leise
Oft ist nur die falsche Tonspur gewählt.
## Gar kein Ton
? Wo fehlt der Ton?
= Nur auf der Startseite
Das ist so gewollt. Die kleine Vorschau auf der Startseite ist immer stumm.
= Bei einem Sender oder Film
Öffne im Player [[Audio & Untertitel]] und wähle **eine andere Tonspur**.
= Überall in der App
1. Prüfe Lautstärke und Stummschaltung am Fernseher **und** an der Soundbar.
2. Hast du am Handy auf Stumm gedrückt? Drück noch einmal.
3. Stell zum Testen [[Einstellungen > Ton & Untertitel > Ton angleichen]] auf *Aus*.
4. Starte den Fernseher neu.
= Auch in anderen Apps
Dann liegt es am Fernseher oder am Kabel. Prüfe die Tonausgabe in den Einstellungen des Fernsehers.
## Zu leise oder schwer zu verstehen
Öffne [[Einstellungen > Ton & Untertitel > Ton angleichen]] und wähle *Klare Sprache*. Der *Nachtmodus* macht laute Szenen leiser.
## Ton und Bild passen nicht zusammen
Öffne im Player [[Einstellungen]] und ändere [[Ton-Verzögerung]]. Das gilt für alle Titel auf diesem Gerät.
## Der Player hält von selbst an
Eine andere App oder ein Sprachassistent hat den Ton übernommen. Drück auf Wiedergabe, dann geht es weiter.

=== guide-empty | fix | kein epg,leer,falsches programm,falsche zeit,xmltv,keine informationen,zeitzone,öffentliche tv-guides,xz,gz,zeitversatz,eine stunde falsch,stunden verschoben,guide einrichten
# Der TV-Guide ist leer oder falsch
Drei Ursachen, drei schnelle Lösungen.
? Was stimmt nicht?
= Der Guide ist bei allen Sendern leer
1. Warte nach dem Laden der Playlist ein paar Minuten.
2. Wähle im leeren Guide [[TV-Guide einrichten]] oder öffne [[Einstellungen > Live-TV & Guide > TV-Programm]] und wähle [[Neu laden]].
3. Immer noch leer? Vielleicht schickt dein Anbieter kein Programm. Hat er eine **XMLTV-Adresse**, trag sie dort ein und wähle [[Speichern & laden]]. Dateien mit den Endungen .xml, .gz und .xz gehen.
4. Keine Adresse? Wähle auf derselben Seite unter [[Freie TV-Guides]] bis zu drei Länder. Diese freie Sammlung füllt Sender ohne Programm. Sie kann jederzeit verschwinden.
= Nur einzelne Sender sind leer oder zeigen das falsche Programm
1. Halte **OK** auf dem Sender.
2. Wähle [[TV-Guide wählen …]].
3. Such den passenden Sender aus, auch wenn er etwas anders heißt.
= Alle Zeiten sind um Stunden verschoben
1. Prüfe die [[Zeitzone]] unter [[Einstellungen > Sprache & Region]].
2. Ist [[Zeitzone des TV-Guides automatisch korrigieren]] unter [[Einstellungen > Live-TV & Guide > TV-Programm]] an? Die App vergleicht dann den Guide mit dem Kurzprogramm deines Anbieters und zeigt die erkannte Korrektur. Dein eigenes TV-Programm ändert sie nicht.
= Nur bei einem Sender stimmen die Zeiten nicht
1. Halte **OK** auf dem Sender und wähle *Zeitversatz im TV-Guide …*.
2. Wähle die Zeile mit der Sendung, die gerade wirklich läuft.
= Event-Sender haben kein Programm
Die App kann Spiel und Uhrzeit aus dem Sendernamen lesen. [So schaltest du es ein](tv-guide)

=== titles-missing | fix | fehlt,fehlen,nicht gefunden,suche,sender weg,serien,folgen,kategorien fehlen,verschwunden,durch deine auswahl ausgeblendet,alles laden,unvollständig,portal-filter,weiter suchen
# Sender, Filme oder Serien fehlen
Oft sind sie nur ausgefiltert.
## Prüfe in dieser Reihenfolge
1. **Sprachen:** Ist die Sprache unter [[Einstellungen > Genres & Kategorien > Sprachen der Inhalte]] an?
2. **Kategorien:** Ist die Kategorie unter [[Kategorien ein- und ausblenden]] ausgeblendet?
3. **Jugendschutz:** [[Inhalte für Erwachsene ausblenden]] trifft manchmal auch falsche Titel.
4. **Auswahl beim Hinzufügen:** Schau unter [[Einstellungen > Playlists]] auf deine Playlist. Steht dort, dass deine Auswahl Einträge ausblendet? Öffne [[Inhalte wählen]] und wähle [[Alles laden]].
5. **Gestörte Titel:** Ist [[Gestörte Titel ausblenden]] unter [[Einstellungen > Player > Quelle & Qualität]] an?
6. **Neu laden:** Wähle [[Neu laden]] unter [[Einstellungen > Playlists]].
## Fehlt immer noch etwas?
Wähle [[Playlist komplett neu laden]] unter [[Einstellungen > Playlists]]. Favoriten und Zugangsdaten bleiben.
Die App meldet, dass die Playlist unvollständig ankam? [Das hilft](playlist-not-loading)
## Du nutzt ein Stalker-Portal
Am Anfang lädt die App nur einen Teil jeder Kategorie. Nimm die **Suche**: Sie findet auch Titel im Portal. Die Suchseite zeigt, wie weit der Titelindex ist. Suchen kannst du schon vorher in allem.
Ein Filter in einer Kategorie sucht von selbst weiter. Fragt er nach, wähle [[Weiter suchen]].
## Die Playlist ist nach einem Neustart weg
Installiere die neueste Version und lade die Playlist noch einmal. Passiert es wieder, [melde es bitte](report-problem).

=== app-slow | fix | langsam,träge,absturz,speicher,fire tv stick,hängt,cache,stürzt ab
# Die App ist langsam oder stürzt ab
Kleine Sticks haben wenig Speicher. Das hilft am meisten.
1. Öffne [[Einstellungen > Allgemein > Geräteleistung]] und wähle [[Schwaches Gerät]]. Das schaltet Animationen und Vorschauen aus.
2. Lade [weniger Sprachen und Kategorien](categories-languages). Bei großen Playlists hilft das mehr als alles andere.
3. Starte den Fernseher neu: zehn Sekunden vom Strom nehmen.
4. Schaff Platz. Lösche unbenutzte Apps und leere den Zwischenspeicher unter [[Einstellungen > Speicher > Zwischenspeicher]].
5. [Installiere die neueste Version](update-fails).
! Nach einem Update ordnet die App deine Playlist einmal im Hintergrund neu. Lass sie ein paar Minuten offen.
Stürzt sie weiter ab? [Schick uns den Bericht](report-problem). Er zeigt, was passiert ist.

=== phone-page | fix | qr,seite öffnet nicht,falscher code,gesperrt,nicht verbunden,wlan,gastnetz,6-stelliger code,fragt wieder nach dem code
# Die Handy-Seite öffnet sich nicht
Meistens sind Handy und Fernseher nicht im selben Netz.
## Prüfe das
1. Handy und Fernseher nutzen das **selbe WLAN**. Kein Gastnetz, keine mobilen Daten.
2. **VPN aus** am Handy.
3. Die App ist am Fernseher **offen**.
4. Tipp die Adresse unter dem QR-Code von Hand ein, genau wie angezeigt und mit *http://*.
| Meldung | Was tun |
| Falscher Code | Lies den 6-stelligen Code am Fernseher noch einmal ab. Er ändert sich, wenn die App neu startet |
| Gesperrt | Zu viele falsche Codes. Eine Minute warten |
| Das Gerät ist nicht mit einem WLAN verbunden | Zuerst den Fernseher mit dem Heimnetz verbinden |
## Immer noch nichts?
Manche Router trennen Geräte voneinander. Such im Router nach *AP-Isolation* oder *Client-Isolation* und schalte sie aus.

=== update-fails | fix | update,installieren,signatur,play protect,blockiert,schädlich,unbekannte quellen,nicht installiert
# Update installieren, oder wenn es nicht klappt
Playlists und Favoriten bleiben, wenn du über die alte Version installierst.
## Update machen
1. Öffne [[Einstellungen > Updates]].
2. Wähle [[Jetzt nach Update suchen]], dann [[Herunterladen und installieren]].
## Wenn es nicht klappt
? Was sagt der Fernseher?
= Nicht erlaubt / unbekannte Apps
Erlaube **IPVIO Stream** in den Einstellungen des Fernsehers, unbekannte Apps zu installieren. [Hier findest du das](install).
= Die Signatur stimmt nicht überein
Deine Version kommt aus einer anderen Quelle. Mach zuerst [eine Sicherung](backup-transfer), dann deinstalliere sie und installiere die [offizielle Version](install).
= Play Protect blockiert die App
Prüfe, ob du die offizielle Datei geladen hast. Wenn du ihr vertraust, wähle unter *Weitere Details* [[Trotzdem installieren]]. Manche Boxen bieten das nicht an. Dafür haben wir noch keine Lösung.
= Download unvollständig oder Prüfsumme falsch
Prüfe den freien Speicher und versuch es noch einmal. Klappt es wieder nicht, nimm den Downloader-Code **4200542**.
! Deinstalliere die App nicht ohne Sicherung. Dabei gehen Playlists, Favoriten und Aufnahmen verloren.

=== report-problem | fix | fehler melden,kontakt,hilfe,support,reddit,github,bericht,diagnose,log
# Ein Problem melden
Nichts hat geholfen? Dann müssen wir wissen, was dein Fernseher sieht.
## Bericht holen
1. Öffne [[Einstellungen > Diagnose]].
2. Wähle [[Am Handy öffnen]] und scanne den QR-Code.
3. Kopiere den Text am Handy.
Der Bericht enthält keine Adressen, Benutzernamen oder Passwörter.
## Abschicken
{report}
Schreib dazu, was du gemacht hast, was passiert ist und welches Gerät du hast. **Poste nie deine Playlist-Adresse oder deinen Login.**

=== privacy | about | datenschutz,daten,tracking,cookies,sicherheit,verschlüsselung,trakt,speicher,passwort,vpn,kill-switch,inkognito,iptv-org,epgshare01,jellyfin,webdav,live sync
# Datenschutz und Sicherheit
Was die App und diese Website mit deinen Daten machen.
## Die App
IPVIO Stream ist kostenlos und Open Source (GPL-3.0). Die App hat keine eigenen Konten und keinen eigenen Server. Der Entwickler erhält deine Daten nicht, und die App enthält weder Analyse noch Werbung.
## Was auf deinem Gerät bleibt
- Playlists samt Login-Daten, Favoriten, Verlauf, Einstellungen und API-Keys werden nur auf deinem Gerät gespeichert.
- Playlist-Adressen mit ihren Login-Daten werden mit dem Android-Keystore verschlüsselt, wenn das Gerät einen hat. Ohne Keystore werden sie unverschlüsselt gespeichert.
- Eine Sicherungsdatei entsteht nur, wenn du sie anforderst. Du wählst, wohin sie geht: in eine Datei, auf dein Handy oder in dein eigenes Google Drive, wenn du das einschaltest. Playlists in einer Sicherung sind mit deinem Passwort verschlüsselt. Sicherungen aus Versionen vor 1.7 sind nicht verschlüsselt.
- „Weiterschauen“ wird ohne Stream-Adressen gesichert und abgeglichen. Sicherungen aus Version 1.5.8 oder älter enthalten sie noch, und damit deinen Login. Lösche solche Dateien.
- **Inkognito-Modus:** Solange er an ist, speichert die App keinen Verlauf, keine Fortsetzen-Positionen, keine Gesehen-Markierungen und keine Suchbegriffe. Dein Anbieter sieht trotzdem, was du abspielst.
## Womit sich die App verbindet
- **Dein Playlist-Anbieter** erhält die Anfragen, die zum Abspielen und Auflisten nötig sind.
- **GitHub**: Dort sucht die App nach Updates.
- **TMDB, OMDb und Untertiteldienste** werden nur mit Keys genutzt, die du selbst einträgst. Sie erhalten die Titel, die du nachschlägst. TheIntroDB braucht keinen Key.
- **MDBList** (freiwillig): Mit einem Key schickt die App Titel-IDs und Listenadressen an api.mdblist.com, um Bewertungen und Listeneinträge zu holen. Ohne Key wird nichts gesendet. Der Key ist auf dem Gerät verschlüsselt und nicht Teil der Sicherung.
- **Xtream-Backup-Server** bekommen den Login ihrer Playlist. Trag nur Adressen ein, denen du vertraust.
- **TMDB, smarte Kategorien und Kids** (freiwillig): Nach deiner Zustimmung fragt die App bei TMDB allgemeine Titellisten ab. Für den Kids-Bereich und das Kinderprofil fragt sie auch nach der Altersfreigabe von Kinder- und Familientiteln, anhand ihrer TMDB-Nummer.
- **iptv-org** (freiwillig, am Anfang aus): Senderlogos und freie Senderdaten. Dieser Server und die Server der Logos sehen deine IP-Adresse.
- **epgshare01.online** (freiwillig, am Anfang aus): öffentliche TV-Guides für die Länder, die du wählst. Dieser Server sieht deine IP-Adresse.
- **Eigene Server** (freiwillig): Jellyfin bekommt einmal deinen Namen und dein Passwort, dazu das Gerätemodell und die App-Version. Ein Netzwerkordner bekommt deine Aufnahmen und den Login, den du eingibst. Passwörter und Zugangsschlüssel sind in keiner Sicherung.
- **Google Drive** (freiwillig): Sicherungen und Live sync liegen in einem Ordner der App in deinem eigenen Drive. Playlists, Logins und API-Schlüssel kommen nur mit deinem Sync-Passwort verschlüsselt dorthin. Namen von ausgeblendeten Kategorien, Listen und Profilen sowie Einstellungen sind dort nicht verschlüsselt.
- **Hilfe-QR-Codes:** Der Fernseher sendet nichts. Der Link enthält das Thema, den Fehlercode, die Sprache, die App-Version und das Gerätemodell.
## Trakt (freiwillig)
IPVIO Stream nutzt Trakt, wird aber nicht von Trakt unterstützt oder zertifiziert. Trakt ist aus, bis du es unter [[Einstellungen > Import & Trakt]] verbindest.
- Die App liest deine gesehenen Filme und Folgen und deine Merkliste. Sie **liest nur** und ändert nie etwas in deinem Trakt-Konto. Jedes Profil hat seine eigene Verbindung.
- Die Titel werden auf dem Gerät mit deiner Playlist abgeglichen. Außer an Trakt wird nichts gesendet.
- Du meldest dich am Handy bei trakt.tv an. Trakt schickt das Handy dann auf eine [Seite dieser Website](https://emrodev.github.io/IPVIO-Stream/trakt-callback/), die nur einen Einmal-Code zeigt und nichts speichert oder sendet.
- Zugriffs- und Erneuerungs-Token werden mit dem Android-Keystore verschlüsselt. Ohne Keystore wird nichts gespeichert und die Anmeldung abgelehnt. Die Token sind nicht Teil der Sicherungsdatei.
- [[Trakt trennen]] auf derselben Seite widerruft den Token bei Trakt und löscht ihn vom Gerät.
## Das solltest du wissen
- Die Seiten der **Handy-Fernbedienung** laufen mit einfachem HTTP in deinem Heimnetz und sind nur durch einen 6-stelligen Code geschützt. Nutze sie nur im eigenen WLAN, dem du vertraust. Wer den Code hat, kann zum Beispiel Playlist-Adressen sehen und ändern, und die können Passwörter enthalten. Was du am Handy tippst, können andere im selben Netz mitlesen.
- **Unverschlüsselte Verbindungen** sind in der App erlaubt, weil viele IPTV-Anbieter ihre Streams über HTTP liefern.
- **Zertifikatsprobleme:** Passt ein Zertifikat nicht zum Servernamen, kann die App ohne Warnung von HTTPS auf HTTP wechseln. Das wird beim Stalker-Login genutzt, Login-Daten können also unverschlüsselt übertragen werden.
- **VPN:** Der Kill-Switch ist am Anfang aus. Ohne ihn läuft der Verkehr ohne VPN weiter, wenn der Tunnel abbricht. Er gilt nur für diese App, nicht für externe Player oder andere Apps. [Mehr zum VPN](vpn)
- **Eigener DNS-Server:** Normales DNS überträgt die Namen der besuchten Server unverschlüsselt. Nimm eine https-Adresse für verschlüsselte Abfragen. Die Einstellung gilt nicht für den Videostream.
Alle bekannten Punkte stehen in den [Sicherheitshinweisen](https://github.com/Emrodev/IPVIO-Stream/blob/main/docs/SECURITY.md) (englisch). Diese Seite fasst sie und den [Datenschutztext](https://github.com/Emrodev/IPVIO-Stream/blob/main/docs/PRIVACY.md) (englisch) zusammen.
## Diese Website
- Keine Cookies, keine Analyse, keine Werbung. Seiten, Schriften und Bilder kommen alle von dieser Website.
- Der **lokale Speicher** deines Browsers merkt sich eines: die Sprache, wenn du auf den Sprachwechsel klickst.
- Der **Sitzungsspeicher** hält App-Version, Gerät und Fehlercode aus einem QR-Code der App, um eine Problemmeldung vorauszufüllen. Der Browser löscht ihn, wenn du den Tab schließt.
- Die **Suche** läuft in deinem Browser.
- Die **Problemmeldung** sendet von selbst nichts. Wählst du Reddit oder GitHub, steckt dein Text in dem Link, der dort geöffnet wird.
- Die Website liegt bei **GitHub Pages**. GitHub erhält, was jeder Webserver erhält, etwa deine IP-Adresse und die Adresse der Seite, samt dem, was ein QR-Code der App daran anhängt. Siehe die [Datenschutzerklärung von GitHub](https://docs.github.com/en/site-policy/privacy-policies/github-general-privacy-statement).
## Fragen
Frag auf [GitHub](https://github.com/Emrodev/IPVIO-Stream/issues). Poste nie deine Playlist-Adresse oder deinen Login.

=== verify-apk | about | apk prüfen,signatur,zertifikat,sha-256,prüfsumme,attestation,echt,offiziell
# APK prüfen
So prüfst du, ob deine IPVIO-Stream.apk vom Projekt signiert ist.
Du brauchst einen Computer und die heruntergeladene Datei. Die offizielle Datei liegt auf der [Download-Seite](https://github.com/Emrodev/IPVIO-Stream/releases/latest).
## Zertifikat prüfen
Jede Release-APK ist mit dem Zertifikat des Projekts signiert. Der SHA-256-Fingerabdruck dieses Zertifikats ist:
```
e447a64b67fa17ad8caf0372e93e8b52fc9809b9e4c17c75e8477538ebe8b560
```
So prüfst du eine heruntergeladene Datei:
```
apksigner verify --print-certs IPVIO-Stream.apk
```
Die Zeile *certificate SHA-256 digest* muss den Fingerabdruck von oben zeigen. *apksigner* gehört zu den Build-Tools des Android SDK.
! Zeigt die Zeile etwas anderes, installiere die Datei nicht.
## Herkunft prüfen (freiwillig)
Releases, die mit GitHub Actions gebaut wurden, tragen zusätzlich einen Herkunftsnachweis (build provenance attestation). Er zeigt, dass die Datei aus diesem Repository durch dessen Release-Workflow gebaut wurde. Prüfe ihn mit der [GitHub CLI](https://cli.github.com/):
```
gh attestation verify IPVIO-Stream.apk --repo Emrodev/IPVIO-Stream
```
Releases von vor der Einführung dieses Schritts haben keinen Nachweis.
Nächster Schritt: [App installieren](install).

=== quick-start-tv | start | tv,fernseher,erster start,fernbedienung,anfänger,einrichten,testliste,fire tv,google tv,android tv
# Schnellstart am Fernseher
Von der Installation bis zum ersten Sender, Schritt für Schritt. Du brauchst nur deinen Fernseher und die Fernbedienung.
! IPVIO Stream liefert keinen Inhalt. Ohne IPTV-Anbieter gibt es keine Sender, Filme oder Serien. Die App ist nur ein Abspielprogramm.
Schneller geht es mit dem Handy: Scanne den QR-Code am Fernseher mit dem Handy und gib die Adresse dort ein. Die übrigen Schritte bleiben gleich.
## 1. Playlist-Adresse besorgen
Dein Anbieter gibt dir eine Internetadresse (M3U) oder Server, Benutzername und Passwort (Xtream). Ohne eins davon zeigt die App keine Sender.
Nur ausprobieren? Nimm die öffentliche Testliste: https://iptv-org.github.io/iptv/index.m3u
Das ist eine freie öffentliche Liste aus einem Community-Projekt. Sie enthält rund 11.000 Sender aus dem Internet, nicht nur Beispiele. Wir betreiben sie nicht, und viele Sender funktionieren nicht mehr oder ändern sich. Nutze sie nur, um die App zu testen.
## 2. App auf dem Fernseher installieren
IPVIO Stream läuft auf Fire TV, Google TV und Android TV. So installierst du die App: [App installieren](install).
## 3. Add playlist öffnen
Öffne IPVIO Stream auf dem Fernseher und wähle [[Playlist hinzufügen]].
{img:quick-add-playlist|Add playlist, choosing Enter it here}
## 4. Playlist eingeben
Wähle [[Hier eintragen]], dann [[M3U-Link]] (oder [[Xtream-Login]]). Gib die Adresse oder die Zugangsdaten mit der Fernbedienung ein. Wähle [[Hinzufügen]]. Dann zeigt der Fernseher einen Dialog "Choose on the phone" mit QR-Code. Es geht auch ohne Handy: Wähle [[Auf dem Fernseher wählen]], um den Dialog zu schließen und weiterzumachen.
{img:quick-m3u-form|M3U link form on the TV}
{img:quick-url-typed|Address typed into the field, then Add}
{img:quick-choose-on-phone|Choose on the phone dialog, closed with Choose on the TV}
## 5. Länder wählen und Sender laden
Der Fernseher zeigt die Seite „Aus welchen Ländern möchtest du etwas sehen?“. Am Anfang ist alles ausgewählt. Lass die Länder weg, die du nicht brauchst, und wähle dann [[Laden]]. Mit [[Einzelne Kategorien wählen]] wählst du genauer aus, mit [[Auf dem Handy wählen]] machst du es am Handy, und [[Alles laden]] überspringt die Frage. Weniger Länder laden schneller. Warte dann, bis die Senderliste erscheint.
{img:quick-countries|The country screen}
## 6. Wenn nichts passiert
- **"Not found (404) or server not found"**: Die Adresse ist falsch, oder der Fernseher erreicht den Server nicht. Prüfe die Adresse Buchstabe für Buchstabe. Details: [Die Playlist lädt nicht](playlist-not-loading).
