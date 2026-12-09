# T-155 – Issue #194: language filter on a very large playlist ends in "too large for memory"

Status: **analysed, no code change; waiting for the reporter's test of 1.5.6**

## Goal
Choosing a few languages (for example EN or DE) from a very large multi-language list on a Fire TV Stick (AFTSSS, 1 GB RAM, armeabi-v7a, Android 9) must not end with "The selected content is too large for this device's memory. Please choose fewer languages."

## Analysis
- The message is `PlaylistStore.MSG_TOO_BIG`. It is thrown when the memory-mode parse does not fit the heap budget (`LoadLogic.budget`) and no fallback is allowed (`PlaylistStore.build`, `AskAgain` without a question, `ParseStop`, `OutOfMemoryError`).
- The reporter used 1.5.2. The database mode (T-108, release build switch `CatalogSwitch.dbMode`) came later: when the shown languages do not fit, the titles are written to an on-device database and only a window stays in memory (`CatalogModeLogic`), instead of failing with MSG_TOO_BIG. `PlaylistStore.build` also falls back to the database after a `ParseStop` or `OutOfMemoryError` of a memory-mode parse.
- The reporter tested a test build of 1.5.5 from the maintainer: "Filtering by category [EN, DE] works now". So the reported error is covered by T-108 and needs no further change. Release 1.5.6 contains it (release notes: "Very large playlists ... are kept in an on-device database").
- Still open in the last comment: (1) filtering is slow on this list (very long, at least 20 languages, device with 1 GB RAM); the maintainer noted that the test build is slower than the release; (2) the app is sometimes closed by the system when memory is low, not during filtering. No log, timing or heap numbers exist for either.

## Decision
No change in `app/src/main`. Reason: the error from the issue is already handled by the database mode; the two remaining points have no measurement, and the load path is the protected IPTV core (CLAUDE.md sections 5 and 6). A change without numbers would be a guess (section 14).

## Needed from the reporter (1.5.6 release build, same list)
1. Does choosing EN or DE finish without the error message?
2. How long does it take (rough minutes)? Settings > Diagnostics: the playlist load report with the memory line and the line "titles in memory ... only in the database".
3. If the app closes: when exactly (during load, in Browse, in the player), and the Diagnostics text.

## Next step if (1) or (2) is still a problem
New task with measured numbers: parse time per MB on armeabi-v7a, window size on a 1 GB device (`CatalogModeLogic.windowBudget`, `freeGuideOnReload`), and the share of time spent by language. Needs the maintainer's approval before any change to the load path.

## Tests and checks
- No code change, so no new test (CLAUDE.md section 17).
- `.claude/scripts/behaviour-check.sh`: 313 markers, 0 missing.
- Not run: Gradle build, unit tests, device test (no Android SDK here).

## Documentation
CHANGELOG: no entry (no user-visible change). Behaviour register: no entry touched.
