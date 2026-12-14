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

## Step 1 result: analysis (14 Dec 2026, code at `0022571d`; nothing was run, nothing changed in the app)

### What exists already

- A database-mode playlist that does **not** fit memory already starts with a small window (`CatalogModeLogic.windowBudget`: live channels, newest movies and series up to `WINDOW_SHARE`, every user reference). T-108 (E13 to E29, `docs/tasks/T-108-playlist-database.md`) moved the screens for exactly that case to the database. So the small window is not a new mode: it is the existing database mode for large lists, now also used for lists that fit memory (T-272 P2 gave those `WHOLE_FACTOR = 5`, which keeps every title).
- The one-line change is `PlaylistStore.windowBudgetFor` (line ~527) and the parse path (line ~1989): `holdsAll` is no longer used for the start. Everything else (file format, `writeCache`, `windowFromDb`, `Catalog.window`) stays.

### Per screen or feature (read in the code or in T-108; "device" = not measured here)

| Feature | With the small window | Basis |
|---|---|---|
| Home rows "Newly added", Continue watching, My list, favorites, history | same (window keeps the newest per kind and every user reference) | T-108 F4, E26; `datedWindowGivesTheWholeListsNewest` |
| Home Top lists, trending row | same (database, `HomeDb.lists`) | E22, E23 |
| Home provider rows (first three categories), big picture candidates | window only: the rows show the newest titles of those categories, not all | E26 (**different** from today for lists that fit memory) |
| Automatic genres and genre rows | allowed only up to 60,000 movies and series (`dbVodTotal`); above that already off in the database mode. For a list of at most 60,000 that fits memory today: genres computed from the **window** would be partial, so they would have to switch to the database rule (**different**; needs a decision) | E25 |
| Categories page (names, counts, previews) | same (database, counts via `CatCounts`) | E16, E29 |
| Browse "All", categories, "Newly added", sorts and filters | same (database pages) | E13, E14, E15 |
| Merge rule: memory = one card per title and language over the whole list; per category without the cross-category drop (`CategoryTitlesLogic`, T-243); database = `dup` flag per merge group, per category at query time | counts and lists equal by design (T-243 option B, `BrowseDbLogic`), **device test of T-243 is still pending**; a difference would now show on every large list | T-243 |
| Search (movies and series hits) | same (database keys); live channels from memory | E18 |
| Detail: versions, other languages, sources | same (database, `sameTitle`, `versions`) | E17 |
| "More like this", "Because you watched", person pages | same (database, `byLib`) | E24 |
| Trakt sync, MDBList, list import | same (database in parts) | E20, E27 |
| Phone remote pages and search | same (database); Play of a title not in memory adds it to the window first | E28 |
| Backup | unchanged (reads user files and preferences, not the list) | **unverified**: not read again for this task |
| Live TV, EPG matching, Sports Hub, zapping | unchanged: every live channel stays in the window | window rule |
| Movies and Series tabs' own rows (genre rows, "Popular", groups from `movies`/`series` of `HomeData`) | built from the window: partial for lists that fit memory today (**different**: rows hold fewer titles); the "Show all" of each opens the database list | `HomeScreen.kt` `buildHome`, `groups`, `popular` rows (**unverified in detail**) |
| `PlaylistStore.channels` readers outside these (19 files, 57 reads: `AutoTest`, `Boomer`, `ListViewSettings`, `SettingsHub`, ...) | see the E20 notes; each reads a window-sized list in the database mode already | T-108 E20 |

### Where the result differs for a list that fits memory today

1. Automatic genre rows and genre groups (up to 60,000 titles) and the first provider rows of the Movies and Series tabs would show window content only, or be switched off.
2. The duplicate rule: the database's per-category rule has had no device test yet (T-243).
3. After the update, the first start still reads the old full file once (below).

### Existing users: how they get the small window

- (a) **Recommended:** at the first start after the update the stored `pl_<key>.bin` still holds the whole window, so that start reads it as today. In the background (after the list is shown, calm, not while playing; the same place as `migrateLater` / `topUpLater`) the small window is chosen from the database (`Catalog.window` with the small budget, same file format) and written with `writeCache`; the next start is fast. No new file, no key. The shown list of that session is left as it is (replacing it would re-run `show`), so there is no visible change in the first session.
- (b) Wait for the next playlist refresh: users who do not refresh keep the slow start for weeks. Not recommended.
- Fallback stays: a missing or invalid database keeps the full read (`dbValid`, `Start.BUILD_FROM_STORED`).

### What changes in the register

- B-282 (the T-272 P2 whole-list window): its sentence "nothing of a list that fits memory is left out of the window" is removed and replaced by the small-window rule; markers for `WHOLE_FACTOR` / `holdsAll` go or change.
- B-261 / B-262 (T-243 rule): device test becomes mandatory first (the database rule is then the one every user sees).
- New entry for the small window and the Diagnostics line (window size, read time).
- Not changed: B-289 to B-295 (snapshot and T-287 read the database already).

### Decisions needed from the maintainer

1. **Go for the small window for lists that fit memory** (visible: the three differences above). Without it the start of a 220,000-title list stays at the full read.
2. **Genres for lists up to 60,000 titles:** (i) keep them from the window (rows partial), (ii) read them from the database (more work, separate task), or (iii) switch them off in the database mode as above 60,000 today. Recommended: (iii) now, (ii) later.
3. **Threshold:** small window for every database-mode list (recommended: one rule, one code path) or only above a size (two code paths, the same screens behave differently by size).
4. **Existing users:** option (a) above.
5. **Device test of T-243 (database rule) and T-272 before this step**, or accept the risk.

**Stopped here as the task says.** Step 2 starts only on the maintainer's answers to 1 to 5.

## Maintainer's decisions (14 Dec 2026)

1. GO for the small start window for database-mode lists with more than 60,000 movies and series (the limit of `dbVodTotal` / `Classifier.MAX_TITLES`). Lists up to 60,000 keep the whole window (T-272 P2, `holdsAll`).
2. Genres: no change here; follow-up task T-291 (plan first).
3. The 60,000 limit is the threshold; both paths exist, only the condition is new. May be lowered after a Fire TV measurement.
4. Existing users: option (a), the small window is written in the background after the first start; the shown list is not replaced.
5. Device tests not before step 2, but mandatory before anything goes to `dev`: T-243 (B-261, B-262), T-272 (B-282) and B-296, together with gate G0 and G1.

## Changes (step 2)

- `CatalogModeLogic.kt`: `SMALL_START_LIMIT`, `wholeWindow`, `smallWindowWorthWriting`, `smallWindowLine`, `startWindowLine` (pure).
- `PlaylistStore.kt`: `windowBudgetFor(bytes, hidden, vodTotal)` and the parse path use `wholeWindow` with the playlist's stored real counts (`vodTotalOf`, key `cnt_<key>`, existing); unknown counts keep the old rule. `windowFromDb` passes the counts. `shrinkStoredLater` (after `Start.STORED` with a valid database): 45 s delay, calm, not playing, no load running, one try per run per playlist; `Catalog.window` with the small budget, `writeCache` only when at least 10 % fewer titles; the shown list is not replaced. Diagnostics "Start: window of N titles read in X ms".
- Not changed: file format, file names, preference keys, dependencies, `Catalog.kt`, screens, genres.
- First load of a new playlist (counts unknown): whole window as before; the next start shrinks it.

## Test results

- Pure rules (limit, unknown total, budgets, write rule, lines): 5 tests ran with kotlinc 2.0.21 and JUnit 4.13.2 against a stub extracted from `CatalogModeLogic.kt` (the real file needs Android-dependent `Models.kt` here). The `Window` test (`smallWindowKeepsLiveChannelsAndEveryUserReference`) and the wiring are compiled and run by CI only.
- behaviour-check, protected-check, english-check: see below. CI: see below.
- Not run: device tests.

## Risks left

- A title outside the small window (old movie) is read from the database when a screen needs it: Browse, search, detail, favourites sync (`syncRefs`) do it already for lists that do not fit memory (T-108); on a list that fitted memory before this is new for those screens. Device steps in B-296.
- The background write runs once per start until the stored window is small; a failed write leaves the old file (`writeCache` writes a temporary file first, same as every other write).
- `vodTotalOf` uses the counts of the last load; after a language change the counts are of the shown languages (as `dbVodTotal`).

## Step 2: implementation (after the decision)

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

## Test results

Step 1 is analysis only; no code, no test, no CI run.

## Status

Step 2 implemented (CI result below), not device tested.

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
