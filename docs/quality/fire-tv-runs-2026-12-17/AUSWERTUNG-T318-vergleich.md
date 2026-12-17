# T-318 Vergleich auf dem Fire TV Stick (17.12.2026)

Basis: CI-Lauf 49888224342 (Commit 253060f). Neu: CI-Lauf 49930126124 (Stand Kette 3). Geräte: Fire TV Stick AFTKM, Android 11.
Die Läufe stammen aus `tools/device-test/t318-compare.ps1` (fünf Schritte). Ergebnisdateien: `t318-*` in diesem Ordner.

## Ergebnisse

| Messung | Basis 49888224342 | Neu 49930126124 |
|---|---|---|
| Playlist hinzufügen, Phase a / b | PASS / PASS | PASS / PASS |
| Bench-Start, Phase b | TIMEOUT (zweimal, nach 25 min) | PASS (einmal, 9,4 min) |
| Kaltstart bis erstes Bild (Bench) | 634 bis 637 ms | 615 bis 889 ms |
| Pfeiltasten „early“, p95 (Ziel <= 33 ms) | 65 ms (early-1), 20 bis 23 % ruckelnd | 81 bis 89 ms, 61 bis 67 % ruckelnd |
| Pfeiltasten „settled“, p95 | 23 ms, 25 bis 30 % ruckelnd | 77 ms, 34 % ruckelnd |
| Aktualisierung fällig (Schritt 5) | – | Kaltstart 589 ms, Phase b PASS |

## Einordnung

- Der neue Build ist bei den Pfeiltasten nicht besser, teilweise schlechter. Das Ziel (p95 <= 33 ms) wird auf beiden Builds verfehlt.
- Beim Kaltstart gibt es keinen klaren Unterschied.
- Der Bench-Start des neuen Builds ist einmal durchgelaufen, der Basis-Build hing zweimal. Das reicht nicht für einen Beweis. Es braucht Wiederholungen.

## Einschränkungen

- Die Basis-Läufe kamen nie bis Phase b. Der Tastenvergleich stützt sich nur auf die Phase vor dem Timeout.
- Der neue Build hat drei „early“-Tastenphasen, die Basis nur eine. Die Protokolle sind nicht gleich.
- Bei der Basis fehlen Teile der Ergebnisdateien (`result files read from: nothing`). Ein Teil der Werte stammt aus dem Logcat.
- Auf dem Stick ist der Heap-Check nicht aussagekräftig (402 MB statt höchstens 256 MB, das AVD-Profil wirkt nicht).

## Offen

- Hänger beim Neustart (Phase b) auf der Basis: Ursache nicht geklärt. Hang-Dump des Stick-Laufs 2334 liegt unter `weak1-report-20261216-2334\hang-phaseb` (nicht im Repo).
- Pfeiltasten-Ruckeln bleibt die Hauptlücke gegen das Ziel.
- Wiederholung des Bench-Starts des neuen Builds, um die Stabilität zu prüfen.
