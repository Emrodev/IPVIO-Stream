# T-286 – Start timing lines U1 to U4; category counts after Home; no foreground read behind a background read

Part of [T-284](T-284-plan-database-first-start.md), ADR 0009 decision 4.

## Goal

1. The maintainer's bench can read U1 to U4 (definitions in T-284) from the Diagnostics log instead of screenshots.
2. The Home database lists (`HomeDb.lists`) and other foreground database reads never wait for the category card counts (`CatCounts.prefetch`, 8.9 s on the device).

## Affected files (expected; verify)

`SpeedLog.kt` / `SpeedLogic.kt` (timing lines), `HomeScreen.kt` (U1 first frame with real rows), `DetailScreen.kt` (U2 detail shown), `LiveTab.kt` (U3 first channels shown), `SearchScreen.kt` (U4 first hits), `BrowseDb.kt` (`CatCounts.prefetch`), `HomeDb.kt` (`DbCats.shown` calls `CatCounts.prefetch(c, 0L)`), `PlaylistStore.kt` (about line 2189, `CatCounts.prefetch(c)`), `Catalog.kt` (`openFile`, read-only, one connection).

## Steps

1. Timing lines: once per process, counted from the process start the same way as `S1` (`SpeedLog`), format `SpeedLogic.line("U1", "home rows shown", ms, count)` and so on. Numbers only. Pure formatting stays in the logic file with a JVM test.
2. Category counts: start them only after the Home database lists finished or failed (or after a fixed upper wait), and while no foreground read is running. The categories page keeps showing entry counts until the card counts are there (as today, `DbCats.shown`). Do not change what is counted.
3. Queue: find out (code and Android docs) whether a read-only `SQLiteDatabase` without WAL serialises all queries on one connection, and write the answer with its source into this file. If yes, choose the smallest fix: (a) long background reads (`cardCounts`, `storedOrder`, the migration reads) in blocks with a yield between blocks, or (b) a second read-only connection for background work. Opening the file with WAL needs a write and is **not** allowed in this task.
4. Add a Diagnostics line when a foreground database read waited more than 200 ms for the connection (numbers only), so the gate measurement shows it.

## Acceptance criteria

1. Lines `U1` to `U4` appear once per process in Settings > Diagnostics > Log; JVM test for their text.
2. `Category counts (database)` starts after `Home (database): Top lists …` in the log of a cold start (device check by the maintainer).
3. No change in the numbers shown on the categories page once counted.
4. CI green, register entry for the order of the counts (new B number), TESTING row.

## Risks

A second connection costs memory (SQLite page cache) on 1 GB devices; measure the heap line in Diagnostics. The categories page shows entry counts a little longer.

## Documentation needed

Task file, CHANGELOG, register, TESTING, WORK_STATE. After this task the orchestrating session asks the maintainer for gate G0 (measurement).

## Test results

Not started.

## Status

Planned. Depends on T-285.

## Handoff (paste into a new session: Sonnet, effort medium)

```text
Task T-286 on branch claude/vesper-refactor. Read docs/tasks/T-286-start-timing-and-db-queue.md and do what it says.

Rules for this session (from the orchestrating session, plan T-284 / ADR 0009):
- Repository Emrodev/IPVIO-Stream, branch `claude/vesper-refactor` only. Read `CLAUDE.md`, `docs/tasks/WORK_STATE.md`, `docs/adr/0009-database-first-start.md`, `docs/tasks/T-284-plan-database-first-start.md` and your task file first. Conversation with the maintainer in German; everything in the repository in English.
- Work only on your task. Read the code you change and its callers; mark anything not verified as unverified. No storage format change, no renamed file or preference key, no new dependency, no workflow or Gradle change. If the task needs one of these, or a visible change your task file does not name: stop, write the finding into the task file, push it, and report.
- Before every push: `git fetch origin claude/vesper-refactor && git merge --no-edit FETCH_HEAD` (no rebase, no force push; others push to this branch).
- Tests: logic in `*Logic.kt` without Android imports, JVM tests under `app/src/test/java/com/ipvio/stream/`. Run the changed tests locally with kotlinc + JUnit if possible. Then start CI: `gh api -X POST repos/Emrodev/IPVIO-Stream/actions/workflows/build.yml/dispatches -f ref=claude/vesper-refactor`, wait for the run of your head SHA (unit tests + assembleDebug) and fix until green; after 3 failed attempts revert and write why.
- Before reporting: `.claude/scripts/behaviour-check.sh`, `.claude/scripts/protected-check.sh`, `.claude/scripts/english-check.sh`, `.claude/scripts/ui-check.sh` for UI changes. Go through the register entries your change touches.
- Document: your task file (changes, test results, status), CHANGELOG `## Unreleased`, BEHAVIOUR-REGISTER, TESTING, one `## UPDATE` block at the top of `docs/tasks/WORK_STATE.md`. Numbers: see "Numbering" in T-284; take the next free one at the time you write.
- Report (German): commit SHA, CI run, which checks ran, what is not device tested, the device test steps and the measurement the maintainer's local Fire TV session should take. No pull request, no push to dev or main.
```
