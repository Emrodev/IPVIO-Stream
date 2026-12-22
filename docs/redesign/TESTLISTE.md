# Testliste zum Redesign

Stand 22.12.2026, Branch `redesign`. Bisher hat **niemand** den neuen Look auf einem echten Gerät gesehen. Geprüft sind nur Build, automatische Tests und gezeichnete Bilder der App.

So geht es: Punkt abhaken, wenn es wie beschrieben passiert. Sonst Gerät, Seite und letzte Taste notieren.

**Vor dem Update:** Sicherung machen (Einstellungen > Sicherung). Die neue Version über die alte installieren, nicht vorher deinstallieren.

**Welche Datei:** Der Testbau (`assembleDebug`) landet als eigene App neben der normalen und fängt leer an. Damit geht alles außer „Daten noch da“. Dafür braucht es einen mit deinem Schlüssel signierten Bau aus Android Studio.

## 1. Schnelltest am Fire TV (15 Minuten)

Diese Punkte zuerst. Hier wäre ein Fehler am schlimmsten.

- [ ] **Daten noch da.** App nach dem Update öffnen. → Playlists, Favoriten, Meine Liste, Verlauf, Profile, Farben und Einstellungen sind wie vorher.
- [ ] **Anmeldung vom Handy.** Einstellungen > Playlists > Weitere Playlist hinzufügen > Mit dem Handy eintragen. QR-Code scannen, Daten am Handy senden. → Der große QR-Code schließt sich, die Playlist lädt, danach steht dort eine Seite mit den Zahlen.
- [ ] **Einfacher Modus direkt nach App-Start.** Einfachen Modus einschalten, eine Serie kurz ansehen, App ganz beenden und neu öffnen, dann „Weiterschauen“. → Die Serie läuft weiter, keine Fehlermeldung.
- [ ] **Einfachen Modus verlassen.** Ganz unten „Einfachen Modus beenden“, mit Ja bestätigen. → Die normale Startseite kommt.
- [ ] **Reiter der Einstellungen.** Einstellungen > Player: mit Rechts durch alle Reiter, mit Links zurück. Dasselbe bei Speicher, Genres & Kategorien, Sports Hub, Sicherung. → Jeder Reiter ist erreichbar und ganz zu sehen.
- [ ] **Sports Hub, Archiv und zurück.** Ein vergangenes Spiel mit „Im Archiv ansehen“ starten, Zurück, dann „Spielplan“ öffnen. → Die kommenden Spiele sind zu sehen, nicht nur Archivspiele.
- [ ] **Player.** Sender starten, OK drücken. → Die Leiste kommt sofort, der Cursor ist sichtbar, der Name steht unter der Taste.
- [ ] **Umschalten.** Zehnmal hoch und runter schalten. → So schnell wie vorher, Bild und Ton kommen.
- [ ] **Ton und Untertitel.** Film starten > Einstellungen > Audio & Untertitel, beides wechseln. → Wirkt sofort und bleibt nach dem Schließen.
- [ ] **TV-Guide.** Öffnen, Runter gedrückt halten, dann Rechts gedrückt halten. → Läuft flüssig, der Cursor geht nicht verloren.
- [ ] **Kategorien.** Filme > Kategorien. → Die erste Kategorie ist sofort markiert. Einen Titel öffnen und Zurück: derselbe Titel ist wieder markiert.

## 2. Ausführlich am Fernseher

### Startseite, Filme, Serien
- [ ] Mit allen Pfeiltasten durch Kopfzeile, Banner und Reihen. → Man sieht immer, wo der Cursor steht. Schrift im Fokus bleibt hell.
- [ ] Zu einem Symbol ohne Text gehen. → Der Name erscheint darunter, nichts verrutscht.
- [ ] „Alle anzeigen“ in einer Reihe. → Die richtige Liste öffnet sich, Zurück landet in derselben Reihe.
- [ ] Knopf ganz rechts oben (Schnelleinstellungen): Kartengröße ändern. → Die Seite dahinter ändert sich sofort, Zurück schließt, der Cursor steht wieder auf dem Knopf.
- [ ] Links in die Seitenleiste, Rechts zurück. → Der Cursor steht wieder dort, wo er war.

### Film- und Serienseite
- [ ] Film öffnen. → Der Cursor steht auf „Abspielen“ oder „Fortsetzen“. Alle Funktionen von früher sind als Symbole da.
- [ ] Serie: Staffel wechseln, Folge starten, zurück. → Staffel und Folge sind gemerkt.
- [ ] Ein Titel mit sehr hellem Bild. → Titel und Beschreibung sind gut lesbar.

### Live TV und TV-Guide
- [ ] Kategorie wählen, Sender starten, Zurück. → Kategorie und Sender sind wieder markiert.
- [ ] Senderzeilen auf Klein, Normal und Groß. → Logo, Name und Fortschritt passen, nichts ist abgeschnitten.
- [ ] OK halten auf einem Sender. → Menü mit Favorit, Liste und Aufnahme wie vorher.
- [ ] TV-Guide: vergangene Sendung mit Archiv starten. → Läuft von Anfang an.
- [ ] TV-Guide > Schnelleinstellungen: Zoom und Zeilenhöhe. → Es öffnet sich eine Liste, die Änderung ist sofort sichtbar.

### Player
- [ ] Film: spulen, Pause, nächste Folge, Intro überspringen. → Wie vorher.
- [ ] Menü „Einstellungen“ im Player. → Höchstens sieben Zeilen. Der Rest steht unter „Weitere Einstellungen“, nichts fehlt.
- [ ] Zusatzbild einschalten, tauschen, ausschalten. → Geht über ein eigenes Menü.
- [ ] Senderliste mit Links, Mehrfachansicht, Aufnahme, Zeitversatz. → Funktionieren wie vorher.
- [ ] Sender, der nicht läuft. → Klare Meldung, Zurück geht immer.

### Einstellungen
- [ ] Aussehen > Design und Farbe: über die Farben gehen. → Die App daneben zeigt jede Farbe, erst OK übernimmt.
- [ ] Startseite anpassen: Reihe mit OK greifen, verschieben, ausblenden, „Rückgängig“. → Die Vorschau folgt, Rückgängig stellt alles wieder her.
- [ ] Suche in den Einstellungen, zum Beispiel „Schrift“. → Springt direkt zur Zeile.
- [ ] Bildschirmrand einstellen, falls am Rand etwas fehlt. → Nichts wichtiges liegt außerhalb.

### Sports Hub
- [ ] Heute, Spielplan, Meine Teams & Ligen, Sender. → Alte Favoriten und Erinnerungen sind da.
- [ ] OK auf ein laufendes Spiel, dann noch einmal OK. → Erst die Spielseite, dann der Sender.
- [ ] Menütaste auf einem Spiel. → „Live ansehen“ und „Erinnern“ direkt.
- [ ] „Ergebnisse verbergen“ einschalten. → Nirgends steht ein Ergebnis, auch nicht auf der Spielseite.

### Einfacher Modus
- [ ] Aus drei Metern anschauen. → Alles lesbar, der Cursor ist eindeutig.
- [ ] Sender wechseln mit Hoch und Runter, Lautstärke, Zurück. → Man kommt nie in ein Menü.
- [ ] Mit PIN schützen und verlassen; danach „PIN vergessen“ (Taste zehn Sekunden halten). → Beides führt hinaus.

### Suche, Downloads, Fenster
- [ ] Suche mit der Tastatur auf dem Bildschirm und mit Sprache. → Treffer erscheinen, der Cursor springt nicht.
- [ ] Etwas löschen oder zurücksetzen. → Der Cursor steht zuerst auf „Abbrechen“.
- [ ] PIN falsch eingeben. → Fehlertext, die Tasten bleiben stehen.
- [ ] Download starten, im Bereich Downloads abspielen. → Fortschritt sichtbar, läuft ohne Internet.

### Ersteinrichtung (am besten an einem Zweitgerät)
- [ ] App frisch installieren. → Der erste Bildschirm sagt, was man braucht.
- [ ] Absichtlich ein falsches Passwort eingeben. → Klare Meldung mit Knopf, die Eingaben sind noch da.
- [ ] „Inhalte vor dem Laden wählen“: ein Land abwählen. → Seine Kategorien fehlen danach.
- [ ] Filme und Serien abwählen, laden, App neu starten. → Sie bleiben aus.

## 3. Handy (quer)

- [ ] Alle Bereiche einmal öffnen. → Knöpfe haben Text, gleiche Formen wie am TV, nichts zu klein zum Treffen.
- [ ] Etwas antippen und halten. → Es leuchtet in der Akzentfarbe, langes Drücken öffnet das Menü.
- [ ] Live TV > Sender suchen und Playlist eintragen. → Das Eingabefeld bleibt über der Tastatur sichtbar.
- [ ] Filmseite öffnen und mit der Zurück-Geste schließen. → Geht; einen sichtbaren Zurück-Knopf gibt es dort nicht.
- [ ] Player: Tippen zeigt die Leiste, Doppeltipp links und rechts spult, in der Mitte Pause. → Wie vorher.
- [ ] Gerät mit Kameraausschnitt. → Nichts liegt darunter.
- [ ] Einstellungen > Allgemein > Querformat ausschalten und hochkant halten. → Seiten bleiben lesbar und bedienbar.

## 4. Tablet

- [ ] Startseite, Live TV und Einstellungen quer. → Nichts wirkt aufgeblasen oder verloren.
- [ ] Sports Hub: Spiel antippen. → Die Spielseite steht rechts neben der Liste. Zurück schließt nur sie.
- [ ] Hochkant drehen und zurück. → Seite und Position bleiben.
- [ ] Player hochkant und quer. → Leiste vollständig.

## 5. Schwaches Gerät (Fire TV Stick)

Die schlichte Fassung geht bei wenig Arbeitsspeicher (bis etwa 1,5 GB) von selbst an, solange „Geräteleistung“ auf Automatisch steht. Von Hand: Einstellungen > Allgemein > Geräteleistung. „Starkes Gerät“ schaltet alles wieder ein.

- [ ] „Geräteleistung“ steht auf Automatisch. → Ein Stick mit wenig Speicher ist schlicht: keine Bewegung, kein großes wechselndes Bild hinter den Reihen. Ein Gerät mit mehr Speicher zeigt alles.
- [ ] Start messen: App ganz beenden, öffnen, Sekunden bis zur bedienbaren Startseite. → Nicht langsamer als die alte Version.
- [ ] In einer langen Reihe Rechts gedrückt halten. → Kein Stocken.
- [ ] Player-Leiste zehnmal öffnen und schließen. → Sofort da, das Video ruckelt nicht.
- [ ] Zwischen Startseite, Filmseite, Live TV und Player 15 Minuten hin und her. → Kein Absturz, wird nicht langsamer.
- [ ] Danach Einstellungen > Diagnose > Speicher ansehen und mit der alten Version vergleichen.
- [ ] Bilder, Verläufe und Bewegung. → Hinter Kategorien, Suche und Serienseite liegt kein Bild, nichts blendet oder wächst.

## 6. Sprache und Farben

- [ ] App auf Arabisch oder Hebräisch. → Alles gespiegelt, Pfeile zeigen in Leserichtung, Text auf Bildern ist lesbar.
- [ ] Eigene Farbe sehr hell und sehr dunkel. → Hauptknopf und Cursor bleiben gut sichtbar.

## Das ist jetzt anders

- **Fokus:** Markiertes ist mit der Akzentfarbe gefüllt, die Schrift bleibt hell. Vorher wurde es weiß.
- **Symbole statt Text:** Am TV trägt nur der Hauptknopf Text. Bei den anderen steht der Name darunter, sobald der Cursor darauf ist.
- **Schnelleinstellungen** gibt es auf fast jeder Seite, immer ganz rechts oben.
- **Aussehen einstellen:** schmale Leiste, daneben die echte App. Neu ist „Rückgängig“.
- **Einfacher Modus:** nur noch drei Bereiche und ein sichtbarer Ausgang. Rahmenfarbe, Rahmendicke, Innenlinie, Animation und getrennte Größen sind weg.
- **Sports Hub:** vier Bereiche statt acht Reiter. OK auf ein laufendes Spiel öffnet erst die Spielseite, das zweite OK startet.
- **Archiv im Sports Hub** steckt im Spielplan.
- **Player-Menü:** kurz, mit „Weitere Einstellungen“. Das Zusatzbild hat ein eigenes Menü, Ausschalten braucht ein OK mehr.
- **TV-Guide:** Zoom und Zeilenhöhe öffnen eine Liste. „Alle Live-TV-Einstellungen“ beendet den laufenden Sender.
- **Neue Playlist:** Eintragen mit dem Handy steht zuerst. Gefragt wird nach Ländern statt nach Sprachen. Am Ende kommt eine Seite mit den Zahlen.
- **Löschen:** Der Cursor steht zuerst auf „Abbrechen“. „Liste löschen“ fragt nach.
- **Geräte mit wenig Speicher** zeigen von selbst die schlichte Fassung ohne Bewegung und große Bilder. Bisher musste man das von Hand einstellen.
- **Handy:** Die Seitenleiste zeigt Namen und ist breiter, Texte sind größer.

## Offen oder ungeprüft

**Nur am Gerät prüfbar:** alles, was mit Tempo, Speicher, Fernbedienung, Wiedergabe, Ton, Bildschirmtastatur und Gesten zu tun hat. Ebenso echte Playlists, Google Drive und Trakt.

**Nie gezeichnet:** Update-Fenster, laufende Downloads, Ergebnisse von Discover, Audio- und Untertitelliste mit echten Spuren, Aufstellungen im Sports Hub, Player auf dem Tablet und hochkant.

**Bekannt:**
- Die neuen Texte in 16 Sprachen hat noch kein Muttersprachler gelesen.
- Einstellungen: Von unten nach oben landet der Cursor auf dem nächsten Reiter, nicht auf dem offenen.
- Auf einem schwachen Gerät liegen auf der Filmseite weiter zwei Verläufe über einem kleinen Bild, sonst wäre der Text schlecht lesbar.
- Sehr lange Namen können in schmalen Listen weiter mit „…“ enden.

## Das musst du noch entscheiden

1. **„Spalten“ und „Zeilen“ entfernen?** Beide ändern nur die grauen Platzhalter beim Laden. Empfehlung: entfernen.
2. **Playlist-Import weiterbauen?** Offen sind:
   - abgewählte Arten gar nicht erst herunterladen (Empfehlung: zuerst)
   - eine fehlende Art später einzeln nachladen
   - Länder als feste Regel; heute kommt eine neue Kategorie eines abgewählten Landes beim Aktualisieren herein
   - die Auswahl in Sicherung und Übertragung mitnehmen
   - Länder auch auf der Handy-Seite wählen

   Das greift in Quellen und Speicherung ein und braucht eine echte Playlist zum Testen.
3. **Name auf Englisch:** „Boomer Mode“ lassen oder „Simple Mode“ nehmen?
4. **Zurück-Knopf** auf Filmseiten am Handy ergänzen? Heute geht nur die Geste.
5. **Reiter der Einstellungen:** Soll Hoch immer auf dem offenen Reiter landen? Der frühere Versuch machte Reiter am Fire TV unerreichbar, das geht nur zusammen mit einem Gerätetest.
6. **Schlichte Fassung von selbst:** Gefällt sie dir auf dem Stick? Sonst bleibt sie nur mit „Schwaches Gerät“ an, das ist eine Zeile.
7. **Merge:** Wenn Teil 1 sauber durchläuft, kann `redesign` nach `dev`.
