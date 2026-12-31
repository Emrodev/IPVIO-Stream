# T-743 – Sports Hub: filter "On my channels"

Part 2 of the Sports Hub plans T-742 to T-748. IDs reserved for this task: B-1155, TESTING T743.

## Goal

One switch in the filter of the hub that leaves only games the user can watch: games with a channel in the playlist.

## Facts from the code (checked 2026-12-31)

- `HubFilter` (`SportBar.kt`) knows `sports` (stored, key `sports`) and `favOnly` (only for the session). `SportPopup` lists the sports
  and "Favorites only". All tabs filter through `SportFilterLogic.filter`.
- The channels of a game come from `SportWatch`: `hitsShown` while composing (null = still computed in the background), `resolve` for
  background work. Results are stored per game (at most 800).
- `buildOverview` asks for the channels only for running games and the first 30 upcoming ones.
- The TV guide of the hub reaches 48 hours ahead (`SportStateLogic.knowsChannel`). For a later game "no channel" would be a guess.
- After a cold start the channel match is not ready at once (up to about 13 s in an earlier measurement, T-336).

## Changes

- `SportFilterLogic.kt` (pure): the decision for one game: shown when a channel is known, when it is still searched, or when nothing can be known yet
  (more than 48 hours ahead); hidden when the search has ended without a channel. A finished game counts by its archive show.
- `SportHubPrefs.kt`: new key `mine` in `ipvio_sportset`, off by default, with `BackupCheckLogic.kt` (type) and `SettingsReset.kt`.
- `SportBar.kt`: a row "On my channels" below "Favorites only"; the label of the button names it; "Reset filters" switches it off too.
- `SportHub.kt`, `SportToday.kt`, `SportSchedule.kt`, `SportMine.kt`: Overview, Live, Schedule and the next games on Favorites use it. The channels of the
  list are resolved in the background, off the main thread, stopped when the list changes. The number per sport follows the filter.
- Empty result: `HubEmpty` with the reason and "Reset filters".
- `DictT743.kt`.

## Not changed

Matching rules, `ipvio_sportfix`, the tabs Leagues, Teams, Channels and Archive (Channels and Archive only list what can be watched anyway).

## Decisions for the maintainer

1. Keep the choice after a restart? Recommendation: yes, like the chosen sports.
2. Games more than 48 hours ahead stay visible while the filter is on. Recommendation: yes, with a short line under the list that says why.

## Acceptance criteria

1. Filter on: no game with "No matching channel found" on Overview, Live and Schedule (today and tomorrow).
2. While channels are searched no game disappears and comes back, and the page is not empty.
3. A game under the cursor that is filtered out hands the cursor to its neighbour (`SportGamePageLogic.heir`).
4. A game with a channel assigned by hand stays.
5. Filter off: everything as before; an old backup restores without it.
6. No new work on the main thread; opening the hub with the filter off costs nothing more.

## Risks

- Speed with a very large playlist: up to several hundred games of a day are matched instead of about 30. Measure with `SportPerf` on the
  test build before the pull request leaves draft; not measured yet.
- A game the matching misses is hidden. The way out is assigning a channel by hand, so the empty state must name the filter.

## Test steps

JVM: decision table (known, searching, none, later than 48 hours, finished with and without archive), label, reset. Device: criteria 1 to 6, right after a cold start.

## Documentation

CHANGELOG, B-1155, TESTING T743, FUNCTIONS.md, SETTINGS.md, WEBSITE.md.

## Test results

not run

## Status

planned
