# T-749d – Fast start on Live TV, Movies and Series

Step d of the plan "Home at once at every start" (`T-749-instant-home-PLAN.md`, added by the session of step a). Behaviour B-1164, TESTING T749d. The branch is named `claude/t742d-snapshot-start-pages`: the plan had the number T-742 when the work started.

## Goal

With the start page Live TV, Movies or Series (or when one of them is opened right after the start) the page does not stay on the loading skeleton until the whole list is read.

## Changes

- `HomeSnapshotLogic.use`: the home snapshot is used on the tabs Home, Movies, Series and Live TV. Live TV not while the stored list is parsed again, Movies and Series not while a playlist is chosen for them.
- **d1 Live TV:** the early read from the playlist database (T-289, B-300) is now reached.
  - `PlaylistStore.earlyLive` filters like the shown list (content mode, parental control, hidden broken channels, ignored categories) and uses the category order of the stored list. Before, it did neither; it had no effect while the path could not run.
  - When the full list holds the same channels, Live TV keeps the ones on screen while the tab is open, so genre rows, bundled qualities and the cursor do not change. Cost: the live channels are in memory twice until the tab is left.
- **d2 Movies and Series:** the rows the snapshot holds show at once; category rows and smart collections follow below with the full list. The snapshot also stores the newest titles of each page, so the big picture keeps its titles.
  - "Straight to the categories" still waits for the full list.
  - The buttons of imported lists appear with the full list.

No new UI element, no new text, no preference, file name or format change.

## Limits

- "Top rated" and "Because you watched" behave as on Home over the snapshot: a list that is not paged from the database opens only with the full list ("The playlist is still loading.").
- The cards of a row can change once when the full list arrives (rows built from a part of the playlist, most likely "Newly added" of a list without dates). The rows themselves stay.
- The first start after the update uses a snapshot written by the old version: the big picture of Movies and Series can change once.
- Live TV needs one playlist with a database.

## Merge notes (steps a and c)

- With T-749c: while Home holds the snapshot for further playlists, Live TV must not count the list as empty (`allRaw.isEmpty() || (holding && tab != HomeSnapshotLogic.LIVE_TAB)`), else it shows a skeleton for up to 10 s instead of the channels of the first playlist.
- With T-749a: `startReason` names "other start page" for every tab but Home; it should do so only outside the tabs 0 to 3.

## Device steps

Fire TV stick, one playlist with many titles, release or bench build. Use the app once before each start, then force-stop it.

1. Start page **Live TV**: groups and channels appear; Settings > Diagnostics > Log has "U3a live channels read from the database" before "Start: stored list".
2. Same start: within the first seconds go into a group and to a channel. When the list arrives nothing jumps, no row disappears, the cursor stays.
3. OK on a channel right after the start: it plays; CH+ / CH- zap inside the group; Back returns to the same channel.
4. Start page **Movies**, then **Series**: big picture and rows at once, no skeleton. Go to a card in "Popular Movies" / "Popular Series" or "Continue watching" at once. When the category rows arrive below, the marked card stays where it is and the big picture does not switch.
5. Start page Home, open **Movies** from the side menu within 2 s: its rows are there.
6. Over the snapshot: OK on a movie card opens its page; "Show all" of "Newly added" opens; "Categories" opens.
7. Setting "straight to the categories": choosing Movies right after the start opens the categories once the list is there.
8. **Parental control** with hidden adult content, a **private category**, an **ignored category**, a **hidden broken channel** and the content choice **"Live TV only"** / **"Movies & series only"**: no hidden title or channel shows right after the start on any of these pages.
9. Own category order on Live TV: the groups are in this order right after the start.
10. A second playlist shown, or an own sublist: Live TV waits for the list as before; no title of a switched-off playlist on any page.
11. Profile switch with another language choice: Live TV shows the loading screen as before.

## Test results

- `testDebugUnitTest` (Gradle, debug): 5,313 tests, 0 failed, 3 skipped (final state; d1 alone: 5,309, 0 failed)
- behaviour-check, ui-check, focus-check, untranslated-check, protected-check, english-check: clean.
- Not run: `assembleDebug`, Android Lint. **Not device tested.**
