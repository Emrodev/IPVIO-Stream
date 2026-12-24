# T-594 Sports Hub screens: crash in "Assign channel", lost cursor, archive search, league and team page

Findings S18-01, 02, 03, 04, 08, 09, 10, 11 (`docs/audit/stage-18-sports-screens.md`). S18-05, 06, 07 belong to another session.

**Work in progress, handed over to a contributor. Testing was stopped on order before the last version was checked.** See "Verified" and
"Not verified".

## Cause and change
| Finding | Holds? | Change |
|---|---|---|
| S18-01 old search texts with a new channel list | yes, from the code; the crash was **not** reproduced | `SportPickTexts` keeps the texts together with their list; a new list gets new texts |
| S18-02 archive search done without a guide | yes, from the code | the day counts as searched only when at least one guide had a past show; otherwise the search runs again when a guide is loaded |
| S18-03 cursor lost when games move | yes, reproduced | the row with the cursor keeps its key (`SportListLogic.holdRow`), the cell belongs to its game; the row is scrolled into sight when it moves |
| S18-04 cursor lost when the archive show is found | yes, reproduced | one call of `GameCell`, with `archive` |
| S18-08 game menu changes under the cursor | yes, reproduced | rows are keyed by their action; "Watch" stays once it is there |
| S18-09 league page keeps an old score | yes, reproduced | newest scores of the feed, days with a running game are loaded again |
| S18-10 same game on two days | from the code; **not** reproduced. Only sports without days: team leagues are made distinct already | the day is part of the key; both rows stay (as decided for T-565) |
| S18-11 "Try again" on the team page | yes, reproduced | the cursor goes to the tabs, the page shows that it loads |

No text, key, stored name or format changed.

## Affected files
`SportChannelPicker.kt`, `SportSchedule.kt`, `SportUi.kt`, `SportListLogic.kt`, `SportToday.kt`, `SportLeague.kt`, `SportHub.kt`,
`SportScreenLogic.kt` (new); tests `SportScreenLogicTest.kt`, `SportHeldRowTest.kt` (new); `docs/redesign/tools/SportFocusTest.kt.txt` (new:
remote keys on the real pages, prints where the cursor is).

## Verified
- `SportScreenLogicTest`, `SportHeldRowTest`, `SportListLogicTest` passed. The code after that changed only in `SportUi.kt` (scrolling into sight).
- The last version compiles (`compileDebugKotlin`).
- `SportFocusTest` on the old code and on the **first** version of the fix: with the old code the cursor went to the sidebar for S18-03 and S18-04
  and to another place for S18-08 and S18-11; with the fix it stayed on its game or action, or on the tabs (S18-11). The league page showed the new score.
- Pictures before and after the first version: Live and Archive equal. Overview, Schedule, Favorites and league page differ; the reason was
  **not looked at** (the test data uses the current time, so clock times may explain it).
- behaviour-check (2,063 markers, 0 missing), ui-check, focus-check, untranslated-check clean.

## Not verified
- The **last version** was not run in `SportFocusTest`: one remembered cursor per page, scrolling into sight, "Watch" that stays, reloading of
  yesterday's running games, day in the key.
- S18-01: the test did not type a letter, so neither the crash nor the fix was seen on the page. The test now presses OK first; not run.
- S18-10: the first test used a team league. It now uses a tennis league; not run.
- S18-02: with the first version the game did not appear after the guide was loaded. The test used invented names ("Home 1"), which may not match;
  it now uses other names. Not run, so **it is open whether the fix works**.
- The whole test suite, `assembleDebug`, english-check and protected-check (`origin/dev` was not fetched) were not run. Not device tested.

## Risks
- A provider with an archive but without past shows in its guide: the search of a day runs again each time the tab is opened (guides are cached for
  10 minutes).
- A league page with a running game sends one request per interval of the feed (30 to 60 s), answered from the cache when the feed was faster.

## Found on the way, not fixed
- When the focused game itself leaves the list (it ends on "Live"), the cursor is still lost.
- A league that is switched off: a game that starts while its page is open is not noticed until the page is opened again.
- `docs/redesign/tools/AppShotTest.kt.txt` and `SportShotTest.kt.txt` no longer run: `MetaRepo.provMem` is an `LruCache` now, and `Xmltv.publish`
  takes `(null, EpgCacheLogic.Data, null)`.

## Next step
1. Copy the two tools with these corrections to `$SHOT_DIR/extra`, then `docs/redesign/tools/shots.sh out.png '*SportFocus*Test'`.
2. Look at S18-02 first, then at the four pictures that differ.
3. All tests with `assembleDebug`, then all check scripts.

## Texts for the shared files
Valid only after the open points above are checked.

### CHANGELOG.md
- Sports Hub: "Assign channel" no longer ends the app when the playlist is refreshed during a search. The cursor stays on its game when games start, end or are found in the archive, and on its action in the menu of a game (T-594, B-874). Not device tested.
- Sports Hub: the archive is searched again when the TV guide was not loaded yet, the league page follows running scores, and "Try again" on a team page shows that it loads (T-594, B-874). Not device tested.

### docs/BEHAVIOUR-REGISTER.md
### B-874 Sports Hub: the cursor stays on its game, the channel window survives a refresh (T-594)

- Expected (cursor): on Live, Overview, Schedule and Archive the cursor stays on its game when games are added or leave above it, and stays in sight. In the menu of a game it stays on its action when a channel is found.
- Expected (channel window): a playlist refresh during a search shows the hits of the new list.
- Expected (archive): a search without any guide is repeated when a guide is loaded. The league page follows running scores. "Try again" on a team page moves the cursor to the tabs and shows the loading line.
- Marker: `value?.of(p.ordered) == null` in `app/src/main/java/com/ipvio/stream/SportChannelPicker.kt`
- Marker: `SportListLogic.holdRow(it, rows, HubCellFocus.held, key)` in `app/src/main/java/com/ipvio/stream/SportUi.kt`
- Marker: `if (read) SportArchiveMemory.finish(day)` in `app/src/main/java/com/ipvio/stream/SportSchedule.kt`
- Marker: `GameCell(g, hub, mod, archive = archive)` in `app/src/main/java/com/ipvio/stream/SportSchedule.kt`
- Marker: `val games = loaded?.let { current(it) }` in `app/src/main/java/com/ipvio/stream/SportLeague.kt`
- Test steps (**not device tested**): 1. Archive tab: move into the list while it is still searching; the cursor stays on its game. 2. Live with running games: wait for a start or an end; the cursor stays. 3. Schedule, yesterday: the cursor stays when the archive mark appears. 4. Hold OK on a game right after the start of the app: the cursor stays on its row when "Watch live" appears. 5. "Assign channel": search, refresh the playlist from the phone, search again. 6. League page with a running game: the score changes. 7. Team page without internet: "Try again".
- Status: JVM tests for the rules; **not device tested**.

### docs/TESTING.md
| T474 | Sports Hub screens (T-594): `SportScreenLogicTest` (search texts only with their own channel list, guide with past shows), `SportHeldRowTest` (row with the cursor keeps its key, keys unique in 3,000 generated changes). `docs/redesign/tools/SportFocusTest.kt.txt` presses remote keys on the real pages. Device steps: B-874 | JVM tests in `testDebugUnitTest`; not device tested |

### docs/WEBSITE.md
No page affected.

### docs/tasks/WORK_STATE.md
- T-594 (B-874, TESTING T474): work in progress, last version not tested; open points in `docs/tasks/T-594-sports-screens.md`.

## Status
In progress, handed over.
