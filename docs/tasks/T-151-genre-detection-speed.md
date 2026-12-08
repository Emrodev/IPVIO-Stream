# T-151 – genre-detection-speed

## Goal

Make the background genre detection (`Classifier`, TMDB matching of movies and series) finish faster on large playlists without slowing the screens or changing what the user sees. Open question for the first step: measure the current duration per phase on a real device before choosing an optimisation.

Known cost drivers from code analysis (not yet measured on a device):

- Movies need two TMDB requests each: `search/movie` in phase "Metadaten" and a detail request in phase "Länder" (`MetaRepo.metaOf` sets no countries for movies).
- Fixed pauses between batches (`CalmLogic.genrePauseMs`, 150 ms, 400 ms on weak devices) plus the key-quiet wait `Calm.await`.
- One JSON file per title in `meta3/` for save and load, and a full rewrite of `_slim.idx` every 2,400 titles (phase 1) and every 1,200 titles (phase 2).
- `Classifier.version` steps every 96 titles and makes screens recompose.

## Changes

TBD. Candidate files, to be confirmed in the plan step:

- `app/src/main/java/com/ipvio/stream/Store.kt` (`object Classifier`, lines 762–852): loop, batching, pauses, phase order.
- `app/src/main/java/com/ipvio/stream/Meta.kt` (`MetaRepo`): country fetching, index write strategy, per-title file I/O.
- `app/src/main/java/com/ipvio/stream/CalmLogic.kt`: batch size and pause values (only with approval, see Risks).
- `app/src/test/java/com/ipvio/stream/CalmLogicTest.kt` and a new pure-Kotlin logic test for any logic moved out of Android-dependent code.
- `docs/ARCHITECTURE.md`, `docs/TESTING.md`, `docs/BEHAVIOUR-REGISTER.md` (if a behaviour changes), `CHANGELOG.md`.

## Not changed

- Stored file names and formats: `_slim.idx`, `meta3/<hash>`, `_slim.tmp`, and the JSON keys written by `MetaRepo` (`CLAUDE.md` §5). Any change here needs the maintainer's approval.
- Player and IPTV core: `PlayerScreen.kt`, playlist sources (Xtream, Stalker, M3U), EPG (`CLAUDE.md` §5).
- UI strings, including the German status texts in `MetaBadge.kt` and `CategoriesScreen.kt` (`CLAUDE.md` §5).
- TMDB matching rules in `MatchLogic.kt` (result selection must stay the same).
- Phone-remote routes and manifest components.

## Acceptance criteria

1. Before any change: the duration of phase "Metadaten" and phase "Länder" is measured on a real device with a large playlist and recorded in this file under Test results.
2. After the change: the same measurement is repeated on the same playlist, and the new durations are recorded.
3. The number of TMDB requests per title is recorded before and after.
4. Titles, genres and countries shown in Movies, Series and Home are identical before and after for the same playlist.
5. The stored index is still read by the app after an update from the previous version without data loss (no change to `_slim.idx` format unless approved).
6. Playback does not stutter while the detection runs (no new work during playback; the existing `AppNav.playing` pause still applies).
7. Scrolling and key presses stay responsive while the detection runs (no regression in `BEHAVIOUR-REGISTER` entries for the genre detection).
8. Pure logic added by the change has JVM unit tests in `app/src/test/java/com/ipvio/stream/`; CI shows them green.
9. `.claude/scripts/behaviour-check.sh` passes, and the register entries touched by the change are listed with their device test status.

## Risks

- **Protected storage:** changing the index or per-title cache format risks user data. Needs approval before implementation (`CLAUDE.md` §5, §6).
- **Visible effect:** shorter pauses or larger batches change how the app feels on weak devices (T-096 introduced these pauses to keep the UI calm). Needs approval (`CLAUDE.md` §6).
- **TMDB rate limits:** more parallel requests may trigger throttling; not verified.
- **Memory:** larger batches or a bigger in-memory index on low-memory devices (`Mem.heapTight`).
- **Cannot be tested here:** no Gradle, no Android SDK, no device in this environment (`CLAUDE.md` §3). All speed claims need the maintainer's measurement.
- **Early start during download** (starting TMDB matches before the playlist load finishes) was rejected in T-093 because it duplicated work. Reopening this is out of scope for the first step.

## Documentation

- `docs/ARCHITECTURE.md` (background work, lines around 113 and 128) if the job order or threading changes.
- `docs/TESTING.md` for new tests.
- `docs/BEHAVIOUR-REGISTER.md` entries for the genre detection, if behaviour changes.
- `CHANGELOG.md` under `## Unreleased`, only for user-visible changes.

## Done so far (8 Dec 2026)

- Countries are fetched only after Movies or Series was opened (`Classifier.requestCountries`, called from `BrowseScreen.kt`), and `MetaRepo.fillCountry` works on the slim index only (no stored file read or rewritten per title).
- `MetaRepo.memPut` keeps countries found that way when a stored file is loaded later.
- Screens refresh about every 288 titles instead of every 96 (`CalmLogic.TITLES_PER_STEP`).
- Commit `600d99b`. No stored format changed.

## Still open (future work, no decision yet)

- Store the TMDB data in an own SQLite file (`meta.db`, key = `Item.mk`) instead of `meta3/` files plus `_slim.idx` in memory. Not inside `pl_<key>.db` (it is rebuilt at every playlist reload). Needs a plan, a migration and approval (protected storage, CLAUDE.md sections 5 and 6).
- Raise or replace the 60,000 titles limit (`Classifier.MAX_TITLES`), for example by device profile. Needs approval (visible effect, memory on weak devices).
- Optional question after saving a TMDB key on a large playlist: detect now, later or manually.
- ID clash: another branch uses T-151 for the phone remote D-pad plan. One of them must be renumbered before both are merged.

## Test results

- Maintainer, own device (about 100,000 titles): the first genre run made the app stutter while it ran; afterwards everything was smooth. Accepted for a one-time background job. Countries after opening a list: not checked yet.
- Behaviour check: 311 markers, 0 missing. JVM tests (`CalmLogicTest` adapted): not run. Not built here.

## Status

partly done; the rest stays open as a future task. No register entry yet for the on-demand countries (to add).
