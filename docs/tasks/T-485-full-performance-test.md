# T-485 – Full performance test without manual steps

## Goal
One start on the PC shows whether the app stutters on the maintainer's Fire TV stick and whether it survives on a weak device, as the baseline for the last performance update after the redesign.

## Changes
- `tools/device-test/t485-full-perf.ps1`: the test, parts `stick` and `emulator`.
- `tools/device-test/t485-stick.cmd`, `t485-emulator.cmd`: starters, each in its own window.
- `docs/quality/full-perf-howto.md`: guide and limits.

## Not changed
No app code, no CI, no existing script. `weak1-autotest.ps1` is called to add the playlist.

## Acceptance criteria
1. Both parts run from start to result without a key press, also at the same time.
2. Every measured point is PASS, FAIL, NOT MEASURED or INFO; a missing value is never a PASS.
3. The playlist address appears in no output of the script.
4. "Device performance" is "Automatic" again after the stick part.

## Findings to check with the result (from the code of `dev` and `redesign`, 22 Dec 2026)
1. Full-window gradients drawn live on Home for live channels and titles without a picture (`BillboardBackdropBaked.kt`, `BillboardBake.kt`). Stick sweep of 17 Dec, part rows: GPU median 18 ms without, 41 ms with one, 73 ms with two.
2. Stalls of up to about 2 s right after the start; cause unknown.
3. Channel list of the player is grouped and filtered on the main thread (`PlayerLive.kt`, `PlayerScreen.kt`). Protected area: needs an approved plan.

Order (the redesign is merged): run this test, fix what fails without visible changes, run it again.

## Risks
- The side menu is operated with arrow keys. A changed menu can make pages NOT MEASURED.
- The app's diagnostics log is read through an unknown `autotest` phase; when that path changes, the playback results become NOT MEASURED.

## Documentation
`docs/quality/full-perf-howto.md`, `docs/TESTING.md` (T282), `CHANGELOG.md`.

## Test results
- Run on Linux with PowerShell 7.5.5 against a simulated adb, gh and emulator (22 Dec 2026): good, slow, no channel, interrupted playback, crash, device offline, failed CI, emulator already running. Each gave the expected verdict.
- Not run: Windows PowerShell 5.1, a real stick, a real emulator, creating the AVD.

## Status
In review: waits for the first run on the maintainer's PC.
