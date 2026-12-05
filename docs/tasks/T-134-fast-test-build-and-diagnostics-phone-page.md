# T-134 – Fast test build, load timing lines, Diagnostics phone page

Status: **implemented on `claude/t108-database-performance-input-jsicf2`** (from `feature/T-108-playlist-database`), not built
locally, not device tested. Approved by the maintainer on 2026-12-05 ("do step 1", Gradle and CI change, CLAUDE.md section 6).
Depends on: T-108 (pull request #215). Replaces way 1 of T-133 for measuring (no signing secrets needed).

## Goal

1. Measure the real first-load time of a very large playlist on the Fire TV: the debug test build is not optimized (12.6 min
   on the Fire TV Stick 4K, T-108 task file). Target of the maintainer: at most 5 minutes.
2. Split the load time into its steps.
3. Fix the Diagnostics report page on the phone ("Input incomplete or invalid.", also in 1.5.5).

## Changes

| File | Change | Reason |
|---|---|---|
| `app/build.gradle.kts` | build type `fasttest`: `initWith(release)`, R8 on, debug key, `.test` app ID | optimized build without the release key; `BuildConfig.DEBUG` is false, so it behaves like the app for users |
| `.github/workflows/build.yml` | `assembleFasttest` and artifact `ipvio-stream-fasttest` | the maintainer downloads it like the debug APK |
| `PlaylistStore.kt` | timing lines "list downloaded" and "list checked (languages counted)" | the 12.6 min had no download or check time |
| `PhoneImport.kt`, `SettingsHub.kt` | `PhoneImportLogic.DIAG_PATH = "/crash"`; the Diagnostics address uses it | the address pointed to `/transfer`, which needs the backup callback; the Diagnostics server sets only `crash`, so `/transfer` answered 404 "bad" |
| `PhoneImportTest.kt` | `diagnosticsAddressOpensTheReportPage` | the address of a server with only the report set opens the report |

Not changed: the hint text below the QR code still names "Show the last crash report" (a link of the phone start page). The
phone now lands on the report page directly; the text is a little off. Changing it needs new translations in every language.

## Notes for the fast test build

- Same app ID as the debug test build (`com.ipvio.stream.test`). CI creates a new debug key per run, so an APK of another run
  may not install over the installed test app: uninstall the test app first (its data is lost; the normal app is not touched).
- No automatic device test (T-110) and no forced database mode: the database mode starts only when the list is too big for memory.
- Whether `initWith` copies the `optimization` block is **unverified**; it is set again explicitly.

## Test steps (maintainer)

1. CI run of this branch: artifact `ipvio-stream-fasttest`; install it (uninstall the old test app first if Android refuses).
2. Add the large playlist. Afterwards Settings > Diagnostics > Log: send every line starting with "Speed", "Database" and
   "Database mode" (or the report via "Open on phone").
3. Settings > Diagnostics > "Open on phone": scan the QR code, type the code, press "Show": the whole report is shown.

## Checks

- Behaviour check: 162 markers, 0 missing. Protected check: no change. English check: no finding.
- New JVM test not run here (no Gradle); runs in CI (`testDebugUnitTest`).
