# T-785 – Genre detection with several large playlists (#709)

## Goal

Issue #709: three playlists shown together, about 101,000 movies and series. The genre detection never starts and the Kids
profile stays almost empty.

## Cause

Confirmed in the code. With further playlists shown there is no database total (`dbVodTotal` is null). The bounded target of
T-291b needed that total, so every title was passed on, and `Classifier.run` returned because of `supported(items.size)`,
without a log line.

## Changes

- `ClassifierLogic.kt`: `listTotal`: without a database total the titles in memory are the whole list. `target` takes titles
  that come first.
- `Store.kt` (`Classifier.restart`): uses both. In a Kids profile titles of kids categories come first.
- `KidsLogic.kt`: `isKidsGroup`, by the name of the provider category. It only orders the work; what the profile shows still
  follows the age rating.
- Tests: `ClassifierLogicTest.kt`, `KidsLogicTest.kt`.

## Not changed

- The limits (60,000 and 6,000), lists up to 60,000 titles, the age rules of the Kids profile.
- The genre rows of Home and "Auto genres": off for a combined list above the limit, as before. They would need the genres of
  the whole combined list in memory.

## Risks

- Home and the Kids profile are built again while genres arrive. With 100,000 titles in memory this was not measured on a
  Fire TV Stick. The detection already pauses while keys are pressed, while something plays and when memory is short.
- Category names are matched by words; a provider with other names gets the newest titles only.

## Device steps

1. Show several playlists together with more than 60,000 movies and series, TMDB key set. Leave Home idle.
2. The badge "Detecting genres" appears. Settings > Diagnostics > Log has "Genre detection target: about 6000 of N titles".
3. Open the Kids profile and wait: more movies and series appear bit by bit.
4. Move through Home and Live TV during the detection: no stutter, no crash.
5. One playlist with fewer than 60,000 titles: no "target" line, as before.

## Test results

- `testDebugUnitTest` in the cloud session: 5,799 tests, 0 failed, 3 skipped.
- `behaviour-check.sh`, `ui-check.sh`, `focus-check.py`, `untranslated-check.py`, `protected-check.sh`, `english-check.sh`: no findings.
  The marker of B-297 follows the renamed value (`listTotal`).
- Not run: Android Lint, release build, device test.

## Status

Implemented, **not device tested**.
