# T-765 Films and Series: search inside an open category

Issue #696. Register B-1182.

## Problem
An open Movies or Series category has filters but no search; only the global search finds a title by name.

## Cause
`BrowseScreen`, the title list of Movies and Series, has no search input. Live TV has its own (`LiveListSearch`).

## Change
- `BrowseScreen.kt`: tile "Search titles" in the filter row, second after "Sort"; the text is one more filter (`BrowseState.query`, part of
  `BrowseKey`), with a chip, removed by every "Reset" and by a change of category.
- `BrowseSearch.kt`: the window. It reuses `FilterWindow` (the year window), `LiveSearchField` and `SearchKeyboard`. The list follows after 300 ms.
- `BrowseSearchLogic.kt`: every typed word must be in the title, normalised as in the global search (`SearchIndex.norm`).
- `BrowseDbLogic.kt`: a search takes the old path; in the database mode the pass over the cards of the list, as a rating filter does.
- `FilterWindows.kt`: `FilterWindow` is `internal`. `FilterIcons.kt`: magnifier `FIcon.Search`.
- `DictT765.kt`, `Lang.kt`: one new text; the English "Search titles" and "Search" exist already.

## Decisions
- Every Movies and Series title list has the search, also "All movies" and genre lists, not only provider categories.
- A window, not a panel beside the list as in Live TV: the title list has no second column.
- The tile is second, so "Sort" stays the place of Back, Menu and the first Up.
- Only titles are searched, not descriptions or actors. Matching differs from Live TV: no category names, no ranking, the sort stays.
- Nothing is stored, so backup, reset and settings search need no change.

## Acceptance
B-1182.

## Risks
- Database mode: each settled text reads the cards of the whole list, like a rating filter. On a very large "All movies" and a weak stick the list
  may follow with a delay. Not measured.
- Portal (Stalker): a search sees the loaded titles; with too few hits further portions are fetched, as for the other filters (B-1155 rules of T-741).
- Phone held upright: the filter row shows "Sort" and the quick settings button; the search tile is reached by swiping the row, like the other filters.

## Test results
- `testDebugUnitTest --tests '*BrowseSearchLogicTest' --tests '*DictT765Test' --tests '*Browse*Test' --tests '*Dict*Test' --tests '*Coverage*Test' --tests '*SearchLogicTest'`:
  501 tests, 0 failed, 0 skipped.
- `behaviour-check.sh`, `protected-check.sh`, `ui-check.sh` (baseline unchanged), `focus-check.py`, `untranslated-check.py`, `english-check.sh`.
- Key runs and pictures with Robolectric (TV, cinema view and grid, 24 invented titles, app keyboard): tile, window, typing "1", "12", "99",
  Back, chip, empty state, Down to the title.
- **Not run:** a device, the database mode and a portal with real data, the window on touch and with the device keyboard (read in the code only),
  a speed measurement. The new text was not checked by native speakers. The whole suite is run by the coordinating session.

## Device steps
1. Fire TV: Movies, open a category. Up, Right: "Search titles". OK: the window with the keyboard.
2. Type a few letters of a title: the number at the top and the list behind follow. "Done": the cursor is on the tile, which shows the text.
3. Down: the chip; Down: the first hit. OK, then Back: the same list, still searched.
4. Up to the filters, OK on the chip: all titles are back.
5. Type something that does not exist: "No results"; "Reset filters" brings the list back.
6. "Category" filter: choose another category: the search is gone.
7. Settings > "device keyboard in the search" on: step 2 with the device keyboard (OK on the field).
8. A very large list ("All movies"): typing stays smooth, note how long the list takes to follow.
9. Phone: swipe the filter row to "Search titles", tap it, tap the field, type, "Done"; the keyboard does not hide what you need.

## Status
Done in code and pushed. Not device tested. Next: device steps.
