# Status: IPVIO Redesign

Diese Datei zuerst lesen und hier weitermachen. Auftrag und Regeln stehen in `BRIEF.md`.

- **Branch:** `redesign`, abgezweigt von `dev` (`d7834887`, 21.12.2026). Nicht pushen, nicht mergen ohne Freigabe.
- **Phase:** 1 abgeschlossen, **STOP 1: wartet auf Antworten des Nutzers**
- **Nächstes Paket:** nach den Antworten Phase 2a, vier Richtungen in `gallery.html` (`redesign-designer`, Opus, high). Vorher `shape` für Startseite und Kanalliste.

## Erledigt

- [x] Branch angelegt, Agenten in `.claude/agents/` angelegt
- [x] Inventar: `INVENTORY.md` mit vier Teilen (Sonnet, medium)
- [x] Zehn UX-Probleme und Bugliste in `INVENTORY.md`, Vorschläge in `FUNCTIONAL_PROPOSALS.md` (Opus, high)
- [x] Build, Tests und Screenshots der App hier ausprobiert
- [x] Impeccable geprüft: vorhanden, Launcher läuft

## Offene Entscheidungen (STOP 1)

1. Ausgangsstand `dev` richtig? (Annahme: ja. `main` hat nur 1.5.8, der Refactor steckt in `dev`.)
2. Texte: beim vorhandenen Wörterbuch bleiben (Empfehlung) oder 2793 Texte in String-Ressourcen umziehen?
3. Farbwahl durch Nutzer behalten oder eine feste neue Identität?
4. Die zwölf Entscheidungen in `FUNCTIONAL_PROPOSALS.md` (je drei pro Vorschlag, alle mit Empfehlung)
5. Bug Nr. 1 (Ausschluss im Boomer-Modus nach Wiederherstellung) vorab in `dev` beheben?
6. Vor einem Push: `CLAUDE.md` Abschnitt 4 verlangt Englisch auf GitHub, die Redesign-Dokumente sind deutsch.

Gewählte Vorgaben ohne Rückfrage: keine ViewModels einführen; neue Texte in alle vorhandenen 16 Sprachen eintragen, keine neue Sprache; `PRODUCT.md` und Agenten bleiben englisch; Roborazzi als Screenshot-Bibliothek vorgesehen (neue Test-Abhängigkeit, Einbau in Phase 4).

## Impeccable-Checkliste

| Phase | Befehl | Stand |
|---|---|---|
| 1 | `init` (PRODUCT.md, Platform android, TV und Telefon gleichrangig) | erledigt 21.12.: alte Look-Vorgaben entfernt, TV und Telefon gleichrangig. Rückfragen zum Produkt laufen über STOP 1 |
| 1 | `document` | bewusst nicht (würde den alten Look festschreiben) |
| 2a | `shape` Startseite; `shape` Kanal-/Programmliste | offen |
| 2a | `bolder` / `quieter` / `typeset` / `layout` / `colorize` (wo Varianten zu ähnlich sind) | offen |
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
- Bild vom heutigen Stand: `evidence/vorher-tv-telefon.jpg`. Telefon hochkant ist dort erzwungen; Standard der App ist Querformat.
