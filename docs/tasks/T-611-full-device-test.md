# T-611 – Full device test of two builds on a Fire TV stick, unattended

## Goal
The maintainer unpacks one zip on the Windows PC, starts one script, gives the stick's IP and confirms once. The script
installs the builds of `main` and of the audit branch, tests both against the mock provider, tests the upgrade, measures
speed and opens one report.

## Changes
- `tools/device-test/full/`: `run.ps1` + `START.cmd` (Windows PowerShell 5.1; fetches adb and Python into its own folder),
  `full_test.py` (runner), `scenarios.py`, `upgrade.py`, `speed.py`, `report.py`, `pack.sh`, `README.md` (use and zip layout).
- `tools/device-test/tv_e2e.py`: works on Windows (no links), reconnects when adb drops, time limits, navigation by the
  remote's keys, closes system dialogs.
- `docs/testing/mock/`: live channels without ffmpeg (`tsloop.py`), `--media`, `--make-media`, faults `epg_cut`,
  `list_cut`, `net_down`, `max_streams`, `stalker_expire`.
- No app code changed. No `run.sh` (the maintainer asked for the PowerShell script only).

## Scenarios
From `tv_e2e`: P1 to P5, S1, F1 to F3, L1 to L3 (`portal` ones need a portal snapshot and are left out without one).
New: D1/D2 dropout of 20 s (channel, movie), H1 Home while live and paused, Z1 ten channel changes, R1 rewind right after a
change, K1 app ended while a large list is saved, K2 playlist answer cut off, M1 Memory "Clear", T1 expired portal
session, O1 download and offline play.

Not automated: recording, multi view, Sports Hub, reminders, private category, detail and person page walk, phone page
with four playlists, rename/switch/delete. They are listed in the report or here as "by hand".

## Acceptance criteria
1. After the confirmation nothing needs a person.
2. The normal app `com.ipvio.stream` is only force-stopped; data is changed in `com.ipvio.stream.test` only.
3. Settings and volume are put back, also after an error or Ctrl+C.

## Risks
The scripts read English texts and screen positions. Fire OS differs from the emulator image; the first run on the stick can
show scenarios that fail in both builds because of the test itself. Look at the screenshot before judging the app.

## Test results
See "Proven" below.

## Proven
On the Fire TV stick (AFTKM, Android 11; report on branch `audit/devicetest-speed-2026-12-24`): the speed phase with three
rounds per bench build and the short test of the audit bench build (4 of 4 passed).

| Measure (median) | main | audit | Reading |
|---|---|---|---|
| Cold start (ms) | 1094 | 1331 | +22 %; all 9 starts of each build lie apart, so not noise |
| Janky frames (%) | 23.3 | 26.3 | the rounds overlap: no clear difference |
| 90th percentile frame time (ms) | 20 | 21 | same |
| Memory after scrolling (MB) | 160 | 166 | the rounds overlap: no clear difference |

`main` to audit also contains everything on `dev` since 1.5.8, so the cold start difference cannot be put down to the
audit before `dev` itself is measured.

Scenarios and upgrade test were **not** run on the stick.

On an emulator (Android 9 TV, software emulation, no sound): upgrade from main to audit kept all settings files, stored
entries and other files without a crash. Its three screen checks failed because of a time limit of the test that was fixed
afterwards and not run again. Rename and backup preparation were not run again after their fixes. Of the scenarios only P3
and D1 were started, on main (P3 failed on the old build's text, D1 on a hung screenshot).

Not proven: the other scenarios, resume with skipping, reconnect, `run.ps1` on Windows PowerShell 5.1 (parsed and
dry-run with PowerShell 7).

## Crash seen on `main` (fixed after it)
`main` (1.5.8) crashed once on the emulator: `IllegalStateException: Reading a state that was created after the snapshot
was taken` at `Xmltv.getLogoVersion` (`Epg.kt`), read from `HomeScreen.kt`. `dev` and the audit branch have the fix
(T-361: `MainActivity.onCreate` creates the guide object before the first composition).

## Status
Script ready; full run on the stick open.
