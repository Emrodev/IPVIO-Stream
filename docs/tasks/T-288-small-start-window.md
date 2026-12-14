# T-288 – Small start window in the database mode

Part of [T-284](T-284-plan-database-first-start.md), ADR 0009 decision 2.

## Goal

A database-mode playlist no longer keeps every title in memory at the start. The stored window `pl_<key>.bin` holds live channels, the newest movies and series and every title the user refers to, as the window of a list that does not fit memory does today. Device log today: "stored list 220394 items read in 16451 ms"; target: the read time falls roughly with the number of titles (**estimate**: about 4–5 s for about 60,000 titles; the live channels alone are about 56,600).

## Affected files (expected; verify)

`CatalogModeLogic.kt` (`holdsAll`, `windowBudgetFor`, `WHOLE_FACTOR`, `Window`), `PlaylistStore.kt` (`windowBudgetFor`, `fromLocal`, `windowFromDb`, the load around line 1909, `writeCache`, `migrateLater`), `Catalog.kt` (`window`), every screen that reads movies or series from the in-memory list in the database mode.

## Step 1: analysis, then stop for the maintainer's decision

Write into this file, before any code change:

1. Every screen or feature that gives a different result when movies and series come from the database instead of memory: Home rows, "Newly added", Top lists, categories, Browse, search hits, detail versions and languages, "More like this", "Because you watched", genres, Trakt and MDBList lists, phone remote pages, backup. In particular the title merge rule (memory: name + year, `TitleYearLogic`, T-243; database: `merge_key`).
2. For each: same result, different result (how), or not available until the list is read.
3. How existing users get the small window: the stored `pl_<key>.bin` holds the whole window today. Options: (a) write the small window from the database once in the background after the start (`windowFromDb` / `Catalog.window`, same file format, fewer titles) so the next start is fast; (b) wait for the next refresh. Recommend one.
4. Memory and the T-272 rule "nothing of a list that fits memory is left out of the window": which register entries (B-282 and others) change.

Push this analysis, report to the orchestrating session and **stop**. The maintainer decides; then a second session (or this one, on the maintainer's go) implements.

## Step 1 analysis (14 Dec 2026, read in the code at `0022571d`)

The database paths already exist for every list that did not fit memory (T-108, ADR 0007); T-288 makes lists that fit memory use them too. What changes is only **which titles are in memory**: with the small window, a movie or series that is not among the newest titles and not a user reference is only in the database.

### 1 and 2: screens, same or different

| Screen or feature | Result with the small window | How (read in the code) |
|---|---|---|
| Home rows ("Newly added", rows per category) | **Different (small)**: built from the window, so a row shows the newest titles of the window | `HomeScreen.buildHome` over the window; unchanged code path of big lists |
| Top lists, trending row | **Same or better**: read from the database | `HomeDb.lists` when `dbKey != null` |
| Categories page | **Different**: category names and counts come from the database, the cards of a category not in the window are one placeholder card until the category is opened | `dbProvider`, `CatPlaceholder`, `CatCounts` |
| Browse ("All movies", a category, sort, filters) | **Different (merge rule)**: ids come from the database, one card per merge group (`mkid`/`dup` from `merge_key`); memory merges by name and year (T-243, `TitleYearLogic`) | `BrowseDb.open`, `BrowseDbLogic.MERGE_PASS_SQL`; the T-243 rule is implemented in both paths per category, "All movies" keeps the whole-playlist rule in both. Remaining differences: **unverified** (not compared title by title) |
| "Show all" on a Home row | **Different**: database list when the row has one (`BrowseReq.db`), else the rows of the window | T-287 |
| Search hits, movies and series | **Same set, other path**: the database searches every title; the in-memory index holds only live channels | `SearchCache.targetOf`, `SearchDb` |
| Search, live channels and programme hits | **Same** (live channels are always in the window) | |
| Detail page, versions and languages | **Same or better**: `LangVersions` reads the database by `merge_key`; episodes of a series from the database (`LazySeries.fromDb`) | |
| "More like this", "Because you watched", person pages | **Same**: matched over the whole database (`DbMatch.matches`, `finder`), not the window | `HomeDb.kt` |
| Genres (Home genre rows) | **Different (small)**: built from the window; the categories page reads the database | **unverified** for the genre row with a title only in the database |
| Favorites, My list, history, resume points, imported lists | **Same**: every reference is pinned in the window (`userRefs`, `Window.pinned`); a reference added later is adopted from the database (`syncRefs`, `adopt`) | |
| Trakt and MDBList lists, list import | **Same**: matched over the whole database (`DbMatch.hits`; `MdbListLists`, `ListImportApply` check `dbKey`) | **unverified** on the device |
| Phone remote pages | **Same set**: `RemoteBrowse`, `RemoteMore` answer from the database when `dbKey != null` | |
| Backup | **Same**: references and profile files, not the window | `Backup.kt` untouched |
| Live TV, guide, Sports Hub, zapping | **Same**: every live channel stays | |
| Settings counts | **Same**: `dbVodTotal` and `typeCounts` give the real totals | |

No part is "not available until the list is read": the small window is the whole in-memory list, nothing waits for a second read.

### 3: how existing users get the small window

Recommendation **(a)**: write the small window once from the database in the background after the start. Without it, an existing user would keep the 16 s read until the next full reload (provider refresh), which can be days. The stored list is the same file and format; only fewer titles. Rules:

- Only after a start from a valid database-mode stored list (`dbEarly`), when the stored list is larger than the small window can be (`CatalogModeLogic.shrinkStored`: stored titles > live + user references + the small window's movie and series limit). A list that is already small is never rewritten; after the rewrite the rule is false, so it happens once.
- The list shown in this session is **not** replaced (as the migration, T-272 P3): the screens keep what they have, the next start reads the small file.
- Waits like `migrateLater` (delay, `Calm`, not while the player is open), takes the load lock with `tryLock` (a running load writes its own window), stops when the list changed meanwhile.

### 4: memory and the T-272 rule

- T-272 P2 ("nothing of a list that fits memory is left out of the window") is **replaced**: `holdsAll`, `RAW_TO_HEAP` and `WHOLE_FACTOR` are removed; the window budget is the window budget of today (`windowBudget`, small heaps keep room for the guide) capped at `START_WINDOW_BUDGET`.
- Register: **B-282** (database default, migration) changes its sentence about the window; the **B-281/B-282 window rows** in `docs/ARCHITECTURE.md` (start path) change the same way; the entry that holds the marker `windowBudgetFor(langBytes, shownHidden)` (line 554 of the register) gets the new marker. Entries about favorites, history, resume and category memory are not changed but their steps are part of the device test (B-296).
- Memory falls: the window of a 220,000-title list drops from every title (about 130 MB estimate) to live channels plus about 5,000 movies and series.

## Step 2: implementation (the maintainer gave the go on 14 Dec 2026, merge-rule visibility accepted)

- Window budget for the start in the database mode without `WHOLE_FACTOR`; the user's references always stay (favorites, My list, history, resume points, imported lists).
- Same file format, same file names; only fewer titles in the file.
- Diagnostics line with the window size and the read time (numbers only).

## Acceptance criteria

1. JVM tests in `CatalogModeLogicTest` for the new window budget and the user references.
2. Favorites, history, Continue watching, category memory and search hits unchanged (register entries named in step 1, device steps).
3. CI green; S1 measured by the maintainer at gate G1.

## Risks

Visible differences of the database paths for every large playlist (decision of the maintainer). Users without a valid database keep the full read (fallback).

## Documentation needed

Task file, ADR 0009 (status), ARCHITECTURE (start path), CHANGELOG, register, TESTING, WORK_STATE.

## Changes (14 Dec 2026)

- `CatalogModeLogic.kt`: `START_WINDOW_BUDGET` (6,000,000 B: newest 3,000 movies, 2,000 series), `windowBudgetFor(budget, maxHeap)` = `windowBudget` capped at it, `startVodLimit`, `shrinkStored`, `shrinkLine`. Removed `WHOLE_FACTOR`, `RAW_TO_HEAP`, `holdsAll` and the old `windowBudgetFor(holdsAll, ...)` (T-272 P2; no other user).
- `PlaylistStore.kt`: `windowBudget()` and the build's window use the capped budget; `windowFromDb` and `topUpLater` get it through `windowBudget`; new `shrinkStoredLater` (after the stored list of a database-mode playlist was shown: rewrite `pl_<key>.bin` once from the database, after 45 s, not while a load runs or the player is open, shown list not replaced).
- Window size and read time are in Diagnostics: the existing "Start: stored list N items read in X ms" and the new "start window made smaller" line.
- Not changed: file names, formats, keys, manifest, dependencies, workflows, Gradle, `PlayerScreen`, the memory mode (marker 0 playlists; they build their database in the background and then use the small window from the next start).
- Users with a quarter window: unchanged (`mayStoreWindow`).

## Test results

- JVM: `DatabaseDefaultLogicTest` 9/9 with kotlinc 2.0.21 and JUnit 4.13.2 (`Item`, `Kind`, `LangTagLogic`, `CatalogLogic` stubbed locally; real `CatalogModeLogic.kt` and `LoadLogic.kt`), not Gradle. `CatalogModeLogicTest` was not run locally (needs more stubs); it uses no removed symbol, CI runs it.
- Not device tested.

## Status

Implemented on the maintainer's go (14 Dec 2026), not device tested. CI result below once known.

## Handoff (paste into a new session: Sonnet, effort medium)

```text
Task T-288 on branch claude/vesper-refactor. Read docs/tasks/T-288-small-start-window.md and do what it says.

Rules for this session (from the orchestrating session, plan T-284 / ADR 0009):
- Repository Emrodev/IPVIO-Stream, branch `claude/vesper-refactor` only. Read `CLAUDE.md`, `docs/tasks/WORK_STATE.md`, `docs/adr/0009-database-first-start.md`, `docs/tasks/T-284-plan-database-first-start.md` and your task file first. Conversation with the maintainer in German; everything in the repository in English.
- Work only on your task. Read the code you change and its callers; mark anything not verified as unverified. No storage format change, no renamed file or preference key, no new dependency, no workflow or Gradle change. If the task needs one of these, or a visible change your task file does not name: stop, write the finding into the task file, push it, and report.
- Before every push: `git fetch origin claude/vesper-refactor && git merge --no-edit FETCH_HEAD` (no rebase, no force push; others push to this branch).
- Tests: logic in `*Logic.kt` without Android imports, JVM tests under `app/src/test/java/com/ipvio/stream/`. Run the changed tests locally with kotlinc + JUnit if possible. Then start CI: `gh api -X POST repos/Emrodev/IPVIO-Stream/actions/workflows/build.yml/dispatches -f ref=claude/vesper-refactor`, wait for the run of your head SHA (unit tests + assembleDebug) and fix until green; after 3 failed attempts revert and write why.
- Before reporting: `.claude/scripts/behaviour-check.sh`, `.claude/scripts/protected-check.sh`, `.claude/scripts/english-check.sh`, `.claude/scripts/ui-check.sh` for UI changes. Go through the register entries your change touches.
- Document: your task file (changes, test results, status), CHANGELOG `## Unreleased`, BEHAVIOUR-REGISTER, TESTING, one `## UPDATE` block at the top of `docs/tasks/WORK_STATE.md`. Numbers: see "Numbering" in T-284; take the next free one at the time you write.
- Report (German): commit SHA, CI run, which checks ran, what is not device tested, the device test steps and the measurement the maintainer's local Fire TV session should take. No pull request, no push to dev or main.
```
