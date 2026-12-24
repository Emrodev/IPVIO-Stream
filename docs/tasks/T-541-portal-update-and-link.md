# T-541 A failed request during a portal update no longer shortens the stored list

Finding S4-04 (`docs/audit/stage-4-sources.md`).

## Goal
A request that fails during an update of a Stalker portal (no connection, time-out, HTTP 408, 429 after the wait, 5xx, session refused) never
replaces a complete stored list with a shorter one. A portal that always refuses a part loads as before.

## Cause (from the code)
`StalkerApi` treated "failed" like "empty". A failed `get_categories` gave a list without movies or without series, a failed page ended
the channel list there, and a category that failed twice was left out. The result counted as complete and was stored over the old list.
A failed `get_genres` moved every channel into the group "Other".

## Change
- `StalkerApi.write` knows for every request whether it failed or the portal answered. HTTP 401, 403, 404, an answer without a list and an
  empty list are answers, as before.
- What failed is taken over from the stored whole list (`pl_<key>.m3u.gz`), read line by line and only when something failed: all channels
  not yet written, all movies, all series, or single categories. Entries the update has already written are not added again. The note which
  categories have further pages is taken over in the same way.
- Channels whose groups failed keep the group they have in the stored list.
- When the stored list cannot be read although it has that part, the load ends with the existing message "The playlist arrived incomplete.
  Please try again later." and the stored list stays.
- One line in the diagnostics log: which parts had no answer and how many stored entries were kept.

Why take over instead of stopping with an error (the proposal of the finding): a portal with hundreds of categories in which one fails at
every update, or whose series area broke for good, would never be updated again. Now everything that was answered is new, and only the rest is old.

Not changed: file names and formats, requests, their order and pauses, the first load of a playlist, the texts.

## Affected files
`StalkerKeepLogic.kt` (new), `StalkerApi.kt`, `PlaylistStore.kt` (`downloadStalker`, new `stalkerStored`), `StalkerKeepTest.kt` (new).

## Acceptance criteria
Steps of B-821 pass.

## Risks
- A part that worked once and then fails for good with 5xx or a time-out keeps its old titles until the portal answers or refuses it.
  "Reload" does not remove them; deleting the playlist and adding it again does.
- An update with a failed part counts as done: the next try is the next planned update or a reload by hand. The screen does not say so.
- A portal that sends no total number of channels: a 5xx after the first page still counts as the end of the list, as before.
- HTTP 200 with a page of text instead of data (a maintenance page) counts as an answer, as before.
- A portal that gives a channel another command at every load: after a failed page such channels can appear twice until the next complete
  update (**unverified** whether such portals exist).

## Test results
- `StalkerKeepTest` runs `StalkerApi.write` against a small local portal: 10 tests. With the take-over switched off, 5 of them fail.
- Gradle in the cloud session: `testDebugUnitTest assembleDebug`: 3,850 tests (10 new), 0 failed, 2 skipped; debug build ok.
- behaviour-check (1,829 markers, 0 missing), protected-check, ui-check, focus-check, untranslated-check, english-check clean.
- Not run: a device, a real portal. No test covers `downloadStalker` itself (it needs Android).

## Status
Done in code, not device tested.

## Texts for the shared files

### CHANGELOG.md, under Unreleased
- Stalker portals: when a request fails during an update (time-out, "too many requests", server error), the channels, movies, series or categories it belongs to stay as they were in the stored list. Before, they disappeared until the next complete update (T-541, B-821). Not tested with a real portal.

### docs/BEHAVIOUR-REGISTER.md
### B-821 A failed request during a portal update does not shorten the list (T-541)

- Expected: when a Stalker portal does not answer a request during an update (no connection, time-out, 429, 5xx, session refused), the part it belongs to (channels, movies, series, a single category, the channel groups) stays as in the stored list, and everything else is new. When the stored list cannot be read, the load ends with "The playlist arrived incomplete. Please try again later." and the stored list stays. A part the portal refuses (401, 403, 404) or answers with nothing is left out. The first load of a portal takes what it gets.
- Marker: `if (o == null) { lost = r.lost && (page == 1 || sized || r.code < 500); break }` in `app/src/main/java/com/ipvio/stream/StalkerApi.kt`
- Marker: `if (r.lost) lostCats.add(c) else lostCats.remove(c)` in `app/src/main/java/com/ipvio/stream/StalkerApi.kt`
- Marker: `fun failed(code: Int): Boolean = code == 408 || code == 429 || code in 500..599` in `app/src/main/java/com/ipvio/stream/StalkerKeepLogic.kt`
- Marker: `stalkerStored(c, u)) { more = it }` in `app/src/main/java/com/ipvio/stream/PlaylistStore.kt`
- Test steps (**not device tested**): 1. Portal playlist with movies and series: reload it and switch the network off for some seconds while "Loading categories" is shown, then on again: movies, series and all categories are still there. 2. Settings > Diagnostics > Log has the line "Stalker: no answer for …". 3. Open a category that was kept and scroll: further titles load. 4. Reload without a disturbance: the list is complete and new. 5. Add a portal without a series area: it loads as before.

### docs/TESTING.md
| T421 | Portal update with a failed request (T-541): `StalkerKeepTest` against a small local portal (each part fails with 503, 520, 429, a closed connection and a refused session: same entries and same further categories as before; channels page by page; channel groups; a part that is always refused; titles that are gone; a stored list that cannot be read; entries of another login) | exists; run with Gradle in the cloud session; no real portal |

### docs/WEBSITE.md
No page affected.

### docs/tasks/WORK_STATE.md
- T-541 (B-821, TESTING T421): parts of a Stalker portal that fail during an update are taken over from the stored list. Open: device test with a real portal.
