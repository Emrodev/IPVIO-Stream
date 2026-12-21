# Status: IPVIO Redesign

Diese Datei zuerst lesen und hier weitermachen. Auftrag und Regeln stehen in `BRIEF.md`.

- **Branch:** `redesign`, abgezweigt von `dev` (`d7834887`, 21.12.2026). Nicht pushen, nicht mergen ohne Freigabe.
- **Phase:** 1 (App verstehen), läuft
- **Nächstes Paket:** Inventar (Sonnet, medium), dann UX-Probleme und Vorschläge (Opus, high), dann `init`, dann STOP 1

## Erledigt

- [x] Branch angelegt, Agenten in `.claude/agents/` angelegt
- [x] Impeccable geprüft: vorhanden, Launcher läuft

## Offene Entscheidungen

- Welcher Stand ist aktuell: `dev` (Annahme) oder `main` (1.5.8)? Frage an STOP 1.
- `CLAUDE.md` Abschnitt 4 verlangt Englisch für alles auf GitHub, der Auftrag verlangt deutsche Dokumente. Vor einem Push klären.

## Impeccable-Checkliste

| Phase | Befehl | Stand |
|---|---|---|
| 1 | `init` (PRODUCT.md, Platform android, TV und Telefon gleichrangig) | offen |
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

## Prüfumgebung

- Android-SDK unter `/opt/android-sdk` (flüchtig, pro Container neu): `cmdline-tools` von `dl.google.com`, dann `platform-tools`, `platforms;android-37.0`, `build-tools;37.0.0`; `ANDROID_HOME` setzen.
- Kein `/dev/kvm`, also kein brauchbarer Emulator. TV und Telefon testet der Maintainer.
