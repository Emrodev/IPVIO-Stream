# Status: IPVIO Redesign

Diese Datei zuerst lesen und hier weitermachen. Auftrag und Regeln stehen in `BRIEF.md`.

- **Branch:** `redesign`, abgezweigt von `dev` (`d7834887`, 21.12.2026). Push nach jedem Paket ist freigegeben, Merge nicht.
- **Phase:** 2a (fünf Richtungen) fertig, **wartet an STOP 2** auf die Wahl der Richtung
- **Nächstes Paket:** nach der Wahl Schritt 2b, erste Komponentengruppe in `gallery.html`, danach STOP 3
- **Galerie als privater Link (nur für den Nutzer):** https://claude.ai/artifact/BYwv4oHU2LZ7QYmta2rvKb – Quelle bleibt `gallery.html`, nach Änderungen dort neu hochladen

## Erledigt

- [x] Branch angelegt, Agenten in `.claude/agents/` angelegt
- [x] Inventar: `INVENTORY.md` mit vier Teilen (Sonnet, medium)
- [x] Zehn UX-Probleme und Bugliste in `INVENTORY.md`, Vorschläge in `FUNCTIONAL_PROPOSALS.md` (Opus, high)
- [x] Build, Tests und Screenshots der App hier ausprobiert
- [x] Impeccable geprüft: vorhanden, Launcher läuft
- [x] 2a: `gallery.html` mit A Abendlinie, B Vorhang, C Klartext, D Zehn Tasten, E Mattscheibe; Konzepte in `shape/`

## Offene Fragen an STOP 2

1. Welche Richtung oder Mischung? Empfehlung: A als Basis; Glas aus E für Schnellmenü (Telefon) und Bedienung über dem Bild; Filme und Serien auf der Startseite als normale Bildkarten ohne Zeitachse.
2. Folgt die App am Telefon der Drehung auch bei bestehenden Nutzern, oder bleibt Quer voreingestellt?
3. Nur falls D gewünscht ist: Zifferntasten auf der Startseite wären neues Verhalten und brauchen eine Freigabe.

Bekannte Schwächen der Galerie: In A am TV sitzt die Reihenüberschrift eng unter der Zeitleiste und zwischen Kacheln bleiben leere Flächen; aus der Tiefe der Kanalliste braucht das Schnellmenü zwei Tasten (Links, Hoch); lange Namen enden teils mit Auslassungspunkten; im Schnellmenü wirken nur „Sortierung" und „Vorschau". Geprüft nur in Chromium, Leistung auf einem Fire TV nicht gemessen.

## Entscheidungen von STOP 1 (21.12.2026, „Empfehlung OK")

1. Ausgangsstand ist `dev`.
2. Texte bleiben im Wörterbuch (`I18nCore`, `Dict*.kt`). Kein Umzug in String-Ressourcen, nur Ausreißer einsammeln. Damit ist Punkt 5 des Auftrags bewusst geändert.
3. Eine feste Identität mit wenigen abgestimmten Akzenten statt freier Farbwahl. Gespeicherte Schlüssel bleiben erhalten.
4. Alle Empfehlungen in `FUNCTIONAL_PROPOSALS.md` sind freigegeben, auch: „Klassisch" entfällt, Boomer-Optionen gekürzt, Eingriff in IPTV-Kern und Boomer-Zweig des Players.
5. Boomer-Ausschluss vorab beheben: erledigt als T-384 auf lokalem Branch `fix/boomer-restore-lockout` (von `dev`). Tests grün, nicht am Gerät geprüft, gepusht.
6. Die deutschen Redesign-Dokumente dürfen auf GitHub.
7. **Neu:** Das Schnellmenü des Sports Hub wird Muster für alle passenden Bildschirme (`FUNCTIONAL_PROPOSALS.md`, Abschnitt 5).

Gewählte Vorgaben ohne Rückfrage: keine ViewModels einführen; neue Texte in alle vorhandenen 16 Sprachen eintragen, keine neue Sprache; `PRODUCT.md` und Agenten bleiben englisch; Roborazzi als Screenshot-Bibliothek (neue Test-Abhängigkeit, Einbau in Phase 4).

8. **Hinweis des Nutzers:** Das Telefon gab es bisher praktisch nur im Querformat. Hochformat ist also neu, Quer ist das Gewohnte und muss mindestens so gut werden. Vorgabe für den Bau: Die App folgt der Drehung des Geräts; die vorhandene Einstellung „Auf dem Handy im Querformat" (`ipvio_mobile`/`landscape`) bleibt. Ob sie für bestehende Nutzer an bleibt, an STOP 2 fragen. Die Galerie zeigt Telefon hochkant und quer.

9. **Wunsch des Nutzers:** fünfte Richtung E auf Grundlage des iOS-Glas-Designs. Bedingung: am TV kein Live-Blur, sondern eine vorab weichgezeichnete Kopie des Hintergrunds auf wenigen festen Flächen; eigene Schrift und Symbole.

## Push-Freigabe (21.12.2026)

- `redesign` darf nach jedem Arbeitspaket nach GitHub gepusht werden. `fix/boomer-restore-lockout` ist gepusht. Kein Pull Request und kein Merge ohne Freigabe.

## Impeccable-Checkliste

| Phase | Befehl | Stand |
|---|---|---|
| 1 | `init` (PRODUCT.md, Platform android, TV und Telefon gleichrangig) | erledigt 21.12.: alte Look-Vorgaben entfernt, TV und Telefon gleichrangig. Rückfragen zum Produkt laufen über STOP 1 |
| 1 | `document` | bewusst nicht (würde den alten Look festschreiben) |
| 2a | `shape` Startseite; `shape` Kanal-/Programmliste | erledigt 21.12., Ergebnis in `shape/` |
| 2a | `bolder` / `quieter` / `typeset` / `layout` / `colorize` (wo Varianten zu ähnlich sind) | `typeset`, `layout` angewendet; `quieter` nur teilweise gelesen; `bolder`, `colorize` nicht nötig, Richtungen sind klar verschieden |
| 2b | `shape` vor jedem größeren Bildschirmkonzept | offen |
| 2b | `live` (anbieten, wenn unentschieden) | offen |
| 3 | `critique` auf drei zusammengesetzte Bildschirme | offen |
| 4 | `document` nach Freigabe des Piloten (DESIGN.md) | offen |
| 5 | je Bildschirm: `audit`, Korrekturen, `polish`; dazu `adapt`, `harden`, `onboard`, `clarify`, `animate` wo passend | Tabelle folgt mit dem Inventar |
| 6 | `audit`, `optimize` (ganze App), `critique` | offen |
| alle | `overdrive` | verboten |

## Prüfumgebung (am 21.12.2026 ausprobiert)

- **Build und Tests laufen hier:** `testDebugUnitTest assembleDebug` erfolgreich, 3119 Tests, 0 Fehler, 2 übersprungen, knapp 5 Minuten. Die Aussage in `CLAUDE.md` Abschnitt 3 („cannot run Gradle") gilt für diese Umgebung nicht mehr.
- Pro neuem Container nötig: Android-SDK nach `/opt/android-sdk` (`cmdline-tools` von `dl.google.com`, dann `platform-tools`, `platforms;android-37.0`, `build-tools;37.0.0`, `ANDROID_HOME` setzen) und JDK 25 (`apt-get install openjdk-25-jdk-headless`, foojay ist gesperrt).
- Kein `/dev/kvm`, also kein brauchbarer Emulator. Leistung, Fernbedienung, Wiedergabe und Touch testet der Maintainer.
- **Screenshots der echten App funktionieren:** Roborazzi 1.82.0 mit Robolectric 4.19-beta-1 (sdk 36) rendert `MainActivity` im Demo-Modus für TV und Telefon in rund 35 s. Nur in einer Wegwerfkopie probiert, nicht im Projekt. Vorlage: `evidence/SpikeShotTest.kt.txt`. Dort waren zusätzlich zwei Testschalter in `MainActivity` eingebaut (Startbildschirm überspringen, Reiter wählen).
- Dafür nötig: `isIncludeAndroidResources = true`; Maven-Central-Spiegel `https://maven-central.storage-download.googleapis.com/maven2` in `settings.gradle.kts` und als `robolectric.dependency.repo.url` (nur in dieser Umgebung, weil `gcp.mirrors.maven.org` gesperrt ist).
- Bilder vom heutigen Stand: `evidence/vorher-telefon-quer.jpg` (normaler Betrieb) und `evidence/vorher-tv-telefon.jpg` (TV, dazu Telefon hochkant erzwungen).
