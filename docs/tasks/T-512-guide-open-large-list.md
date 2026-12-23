# T-512 – TV guide: open without heavy work on the main thread

## Goal
The guide of the player opens faster with large playlists. Same content, same order, same start channel.

## Cause (performance audit, checked on `dev`)
`PlayerGuide.kt` sorted all row numbers by their distance to the current channel to take 80 of them (up to about 56,000 entries, on
the main thread), searched the running channel again on every recomposition, and built all categories while composing. The preload
asked for 80 channels, 8 at a time.

## Changes
- `GuideWindowLogic.nearestFirst`: the same order with two pointers, no sorting.
- The position of the running channel is remembered.
- The categories are built in the background; until then the first one or two (current list, all channels) stand. They are the same
  objects in the full list.
- Preload: the rows on screen plus 10, 3 at a time.

## Not changed
Look, keys, category content and order, program loading of the visible rows.

## Risks
- Rows far from the start position load their programme when they come on screen, not ahead of it.
- While the categories are rebuilt (a favorite or list changes with the guide open), the old ones stand for a moment.

## Documentation
`CHANGELOG.md`, B-794.

## Test results
- Gradle `testDebugUnitTest assembleDebug`: 3,745 tests, 0 failed, 2 skipped; debug build ok.
- behaviour, ui, focus, protected, english and untranslated checks clean.
- Not run: device; no time was measured.

## Status
Done in code, not device tested.
