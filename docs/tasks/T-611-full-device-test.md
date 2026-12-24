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

## Status
In progress.
