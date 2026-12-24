# T-550 Cursor after a change of category, T-551 sort and filter once per title

Findings S10-01 (T-550) and S10-03, S10-11, S10-14 (T-551) in `docs/audit/stage-10-movies-series.md`.

## T-550 Goal
After another category is picked in the "Category" filter of a title list, Down reaches the first title of the new category.

## T-550 Cause
- The pick replaces `state.req`, but the signature that starts a list at its first title again (T-079) held only sort and filters. The
  cursor kept its old index.
- The focus request sits on the card with exactly that index. A new category with fewer titles has no such card, and Down on the
  filters is consumed in every case, so no title could be reached with Down.
- The same happened when the open list became shorter than the cursor position.
- Cinema view, found by the key test: each restart of the list makes a new cursor object, but a card that stayed composed kept
  following the old one. No card was "current", so none took the focus.

## T-550 Change
- `BrowseCursorLogic.signature`: the category name is part of the signature. Not the request: the portal's "load more" replaces that too.
- `BrowseCursorLogic.inList`: when a list is ready or its length changes, a cursor position behind the end moves to the last title.
- Cinema view: the card's "is current" state is made again with each restart of the list (`jumpTick`).
- Focus order, category memory of Movies and Series and the order of the lists are not touched.

## Affected files
`BrowseScreen.kt`, new `BrowseCursorLogic.kt`, `BrowseCursorLogicTest.kt`.

## T-550 Acceptance
- After a pick the counter shows 1, Down goes to the first title. The same for a larger category, a smaller one, cinema view and grid.
- More titles loaded by a portal do not move the cursor. Another sort or filter works as before.

## Risks
- Low. A category with the same name as the open one counts as no change; the cursor then only stays inside the list.
- Not changed: when somebody presses Down before the titles of the new choice are there and moves right in the old list, the card with
  the focus can still disappear. The same is true for sort and filter today.

## T-550 Test results
- Remote keys on the real `BrowseScreen` (Robolectric, scratch copy made by `docs/redesign/tools/shots.sh`, invented titles, memory
  mode; not in the repository). Cursor on title 13 (cinema) or 19 (grid) of 60, pick a category, Down, Right:

  | Case | Before | After |
  |---|---|---|
  | Cinema, smaller category (5 titles) | position stays 13, Down and Right reach nothing | position 1, then the second title |
  | Cinema, larger category (40 titles) | position stays 13, then 14 | position 1, then the second title |
  | Grid, smaller category (5 titles) | position stays 19, Down and Right reach nothing | position 1, then the second title |
  | Open list shortened to 5 titles, cinema and grid | position stays 13 / 17, no title reached | last title, Left the one before |
  | More titles of the same category | cursor stays | cursor stays |

- Pictures before and after: cinema view, grid and filter chips (18 pictures with keys) are identical.
- Gradle `testDebugUnitTest assembleDebug` in the cloud session: 3,846 tests (6 new), 0 failed, 2 skipped; debug build ok.
- behaviour-check, protected-check, ui-check, focus-check, untranslated-check, english-check clean.
- Not run: a device, the database mode with a real category, a portal.

## Texts for the shared files

### CHANGELOG.md, under Unreleased
- Movies and Series: after you pick another category in the "Category" filter of a title list, Down goes to the first title again. Before, no title could be reached with Down when the new category had fewer titles than the position you were at, and in a larger one the cursor was somewhere in the middle (T-550, B-830). Not device tested.

### docs/BEHAVIOUR-REGISTER.md
### B-830 Another category starts at its first title; the cursor never points behind the list (T-550)

- Expected: in a title list opened from a category (cinema view and grid), another choice in the "Category" filter starts the list at its first title: the counter shows 1, Down from the filters goes to that title. The focus stays on the filter until then. More titles loaded by a portal for the same category do not move the cursor. When the open list becomes shorter than the cursor position, the cursor is on the last title.
- Marker: `BrowseCursorLogic.signature(req.category, state.sort` in `app/src/main/java/com/ipvio/stream/BrowseScreen.kt`
- Marker: `val isCur by remember(idx, jumpTick)` in `app/src/main/java/com/ipvio/stream/BrowseScreen.kt`
- Marker: `if (at != state.focused) { state.focused = at; jumpTick++ }` in `app/src/main/java/com/ipvio/stream/BrowseScreen.kt`
- Test steps (**not device tested**, Fire TV and Android TV): 1. Movies > Categories, open a category with more than 50 titles, move to about title 40, press Back (focus on the filters). 2. "Category" filter: pick a category with fewer than 40 titles: counter 1, Down reaches the first title, Right the second. 3. The same with a larger category. 4. Repeat 1 to 3 in the grid view (quick settings button beside the filters). 5. Series: the same. 6. Change sort or rating: the list starts at its first title as before. 7. Open a title and go back: the cursor is on that title. 8. Leave the list with Back: the category page has the cursor on the category it was opened from. 9. Stalker playlist: in a large category move right until more titles are loaded: the cursor stays on its title.

### docs/TESTING.md
| T430 | Cursor of a title list (T-550): `BrowseCursorLogicTest` (another category or filter starts again, the same choice does not, the position stays inside a shorter list, an empty list keeps it). Focus and keys: device steps in B-830 | exists; run with Gradle in the cloud session; not device tested |

### docs/WEBSITE.md
No page affected.

### docs/tasks/WORK_STATE.md
- T-550 (B-830, TESTING T430): another category in the "Category" filter starts at its first title. Open: device test.

## Status
T-550 done in code, not device tested.
