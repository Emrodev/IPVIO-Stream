# T-110 – Automatic device test of T-108 (test build)

Status: **implemented, not device tested** (2026-12-03). Branch `feature/T-108-playlist-database` (maintainer order: no new
branch for this, part of the T-108 test work). Depends on T-108.

## Goal

The maintainer ran the T-108 device tests by hand: clear data, add the 562 MB playlist, wait, wait for the guide, reload, copy
the Diagnostics page, repeat per test APK. Maintainer decision 2026-12-03 ("one command on the PC"): one script on the PC runs
the whole sequence on the emulator and writes one report file.

## Design

- `tools/device-test/t108-autotest.sh` (PC, bash: Linux, macOS, Git Bash): downloads the test APK of a CI run (GitHub CLI) or
  takes an APK file, installs it, clears its data, copies the playlist address from `~/.ipvio-autotest-url` into the app's
  private folder (`run-as`, debuggable test build only), starts phase 1, restarts the app, starts phase 2, collects the report
  `autotest-report-<date>.txt`.
- `AutoTest.kt` (app, `BuildConfig.DEBUG` only, started by `MainActivity` with the extra `autotest`): phase 1 adds the playlist
  (`PlaylistStore.load(save = true)`, as the add screen), waits for the TV guide, adds an old movie from the database to the
  favorites, reads an old series' episodes, reloads (`PlaylistStore.load(save = false)`, as the Home screen's reload), checks the
  guide, starts a second reload and cancels it while reading, checks list and guide. Phase 2 after the restart: no new download,
  favorite kept and in memory, guide there.
- `AutoTestLogic.kt` (pure, `AutoTestLogicTest`): the checks on the Diagnostics lines and the report text.

Covers the device steps of B-057, B-059, B-061 (favorite part), B-062 and the guide part of B-031. Not covered (still by hand):
screens and focus, playback, search on screen, language change, phone remote, Trakt, release build speed.

## Security

- Release build: `maybeStart` returns at once (`BuildConfig.DEBUG`).
- The address is never on a command line or in a log: the script pipes the file into `run-as … cat > files/autotest.url`; the
  app reads and deletes it before loading. Only the debuggable test app's own `run-as` can write there.
- Another app can start the test build's `MainActivity` with the extra; without the address file phase 1 only writes a failed
  check, phase 2 only reads state. The test build is not given to users.
- The report holds the Diagnostics lines (numbers and the provider's host name, as the Diagnostics page), never the address.

## Acceptance criteria

1. One command produces one report with a PASS/FAIL line per check and the Diagnostics log of each phase.
2. Release build unchanged.
3. JVM test `AutoTestLogicTest` green (it uses the real log lines of the runs of 2026-12-03: run 817 fails, a good reload passes).

## Test results

- `AutoTestLogicTest` 5 tests green locally (Kotlin 2.0.21, JVM). Script: `bash -n` only.
- Android files (`AutoTest.kt`, `MainActivity.kt`, `Epg.kt`): compiled in CI only.
- **Not run on a device yet.**

## Risks

- `run-as` and `adb exec-in` behave differently on some devices (Android 7.1 emulator expected to work: test APK is debuggable).
- The test keeps the emulator busy for 20–30 minutes; a key press does not stop it.
