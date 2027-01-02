# T-741 – A filter in a portal category finds titles that are not loaded yet

## Goal

A filter (year, rating, genre, language ...) in a Stalker category never says "There are no titles here with these filters." while the portal still has pages that were not searched.

## Cause (reproduced on the emulator)

A Stalker category is loaded in portions while the user scrolls (`StalkerMore`). The filter works on the titles loaded so far. `ReadAhead` in `BrowseScreen.kt` asked for the next portion only

- when the filtered list was **not empty**, so a filter without a hit among the loaded titles ended the loading for good, and
- when the cursor or the number of **hits** changed, so a portion that brought no new hit ended it as well.

Mock portal, category with 600 titles, the last 150 of 2003, filter "2000s": "0 titles", "There are no titles here with these filters.", no further request.

## Changes

- `BrowseMoreLogic.kt` (new, no Android): when a view needs further titles, and when it pauses.
- `StalkerMore.kt`: `loading` (a portion is on its way), `left()` (what the portal still has), `askAgain()`. How a portion is requested is unchanged.
- `BrowseScreen.kt`: `ReadAhead` uses the logic; the header shows "126 of 600 titles searched"; the empty page says "Searching more titles …" or "No results so far" with the button "Keep searching".
- `DictT741.kt`, `Lang.kt`: five texts in 16 languages (one for portals that give no total).
- Mock provider: `{"vod_deep": 600}` adds the test category.

## Limit

At most 10 portions (40 requests of the kind scrolling makes, one after the other) per filter choice and cursor position. Then it pauses and the user decides. Leaving the list stops it.

## Not changed

Requests, page size and pauses between pages; storage; lists without a filter; Xtream and M3U lists (they are loaded completely). Sorting still covers the loaded titles only.

## Acceptance criteria

1. A filter whose hits are behind the loaded pages shows them without a key press.
2. "There are no titles here with these filters." appears only when the whole category was searched.
3. A filter without hits in a very large category stops after 10 portions and offers "Keep searching".
4. A portal that does not answer is not asked again by itself for 2 minutes; "Keep searching" asks at once.

## Risks

- More requests than before while a filter with few hits is on. They are limited, one at a time, and end when the list is left.
- Visible change and change next to the IPTV core: needs the maintainer's approval (CLAUDE.md sections 5 and 6).

## Documentation

CHANGELOG, B-1153, TESTING T741, WEBSITE.md.

## Test results

- `testDebugUnitTest`: 5,299 tests, 3 skipped. `BrowseMoreLogicTest` (7) and `DictT741Test` (3) pass. `LiveMergeLogicTest.theRaceLosesChangesWithoutTheComparison` fails on this computer, also on `dev` without this change. `DamagedDbLogicTest.aFailedOrStoppedBuildLeavesTheStoredListAndNoDatabase` failed in one of three runs and passes alone.
- `assembleDebug` succeeded. Android Lint: 18 errors, none in a changed line.
- behaviour-check, ui-check, focus-check, untranslated-check, protected-check: clean.
- Android TV emulator with the mock portal, remote keys, before (`dev` e581ff53) and after:
  - 600 titles, "2000s": before 0 titles and no request; after 68 titles, loading ends after 518 of 600.
  - 2,000 titles, "before 1990" (no hit): pause after 40 requests, "Keep searching" reachable with Down and goes on.
  - One hit: "Keep searching" in the header, reachable with Up, goes on.
  - Portal answers 503: pause, no request by itself; "Keep searching" after it is back goes on.
  - "Reset": the whole list again, no further request.
- **Not tested on a device**, not with a real portal, not on touch.

## Device steps

1. Stalker playlist > Movies > Categories, open a large category.
2. "Year" > "2000s". The header counts up ("... of ... titles searched") and older titles appear.
3. Choose a filter without hits (for example "before 1990" and rating "9+"): after a while "No results so far" and "Keep searching". Press it: the count goes on.
4. "Reset filters": the normal list again. Scroll to the end: it loads as before.

## Status

Implemented. Needs maintainer approval (visible change).

## Review of pull request #664

- `StalkerMore.left` runs on the main thread on every cursor step and walked all titles of the list, also for Xtream and M3U
  lists. It now returns first when no portal category has titles left, and works out category and kinds once per list.
- Checks after this change: behaviour register, protected identifiers, design, focus and translation scripts pass. Not
  compiled, no unit tests and no device test run after it.
