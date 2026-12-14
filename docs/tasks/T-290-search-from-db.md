# T-290 – Search usable at once: no wait for an in-memory index

Part of [T-284](T-284-plan-database-first-start.md), ADR 0009 decision 1. **Re-plan at gate G1** with the S6 trace.

## Goal

Search opens within 2 s of the tab key and shows hits for "news" within 1 s of typing (U4), on a cold start and later. Today: 10.5 s / 10.6 s to the first open; a frame of about 5 s was seen on the first open before T-281 (**unverified** after T-281).

## Affected files (expected; verify)

`SearchScreen.kt` (`SearchCache`, `produceState` of the index, word suggestions, `progHits`), `SearchLogic.kt` (`SearchIndex`), `SearchKeysLogic.kt` and `Catalog.search` (database search keys `pl_<key>.keys`), `MainActivity.kt` (index prewarm, `DevicePerf.searchDelayMs`, `Calm.await`), `PrivateCats.kt` (`visible`, filter of the whole list in composition when private categories exist).

## Step 1: analysis with evidence, then stop

1. From the maintainer's S6 trace after T-281: the longest main-thread slices on the first open and the code behind them (`mapping.txt`). Without a trace: ask the orchestrating session for one; do not guess.
2. Check `PrivateCats.visible(PlaylistStore.channels)` in `SearchScreen` composition: on a cache miss it filters the whole list on the main thread.
3. In the database mode movies and series are found in the database; live channels only through the in-memory index of `SearchCache`. Check whether `Catalog.search` (keys file) can find live channels with the same rules (`SearchLogic` matching, private categories, parental control) and how fast.
4. Plan the smallest change.

Push the analysis and stop for the maintainer's go.

## Acceptance criteria (step 2)

1. Same hits, same order as today for a fixed list (JVM test, `SearchLogicTest` or a new one).
2. No main-thread work that grows with the list size on the first open (comment the evidence in the task file).
3. CI green; U4 measured.

## Risks

Different hits are a visible change. Programme hits (guide) may come later than name hits; that has to be named in the register.

## Documentation needed

Task file, CHANGELOG, register, TESTING, WORK_STATE.

## Test results

Not started.

## Status

Planned. Depends on gate G1 and the S6 trace.

## Handoff (paste into a new session: Sonnet, effort medium)

```text
Task T-290 on branch claude/vesper-refactor. Read docs/tasks/T-290-search-from-db.md and do what it says.

Rules for this session (from the orchestrating session, plan T-284 / ADR 0009):
- Repository Emrodev/IPVIO-Stream, branch `claude/vesper-refactor` only. Read `CLAUDE.md`, `docs/tasks/WORK_STATE.md`, `docs/adr/0009-database-first-start.md`, `docs/tasks/T-284-plan-database-first-start.md` and your task file first. Conversation with the maintainer in German; everything in the repository in English.
- Work only on your task. Read the code you change and its callers; mark anything not verified as unverified. No storage format change, no renamed file or preference key, no new dependency, no workflow or Gradle change. If the task needs one of these, or a visible change your task file does not name: stop, write the finding into the task file, push it, and report.
- Before every push: `git fetch origin claude/vesper-refactor && git merge --no-edit FETCH_HEAD` (no rebase, no force push; others push to this branch).
- Tests: logic in `*Logic.kt` without Android imports, JVM tests under `app/src/test/java/com/ipvio/stream/`. Run the changed tests locally with kotlinc + JUnit if possible. Then start CI: `gh api -X POST repos/Emrodev/IPVIO-Stream/actions/workflows/build.yml/dispatches -f ref=claude/vesper-refactor`, wait for the run of your head SHA (unit tests + assembleDebug) and fix until green; after 3 failed attempts revert and write why.
- Before reporting: `.claude/scripts/behaviour-check.sh`, `.claude/scripts/protected-check.sh`, `.claude/scripts/english-check.sh`, `.claude/scripts/ui-check.sh` for UI changes. Go through the register entries your change touches.
- Document: your task file (changes, test results, status), CHANGELOG `## Unreleased`, BEHAVIOUR-REGISTER, TESTING, one `## UPDATE` block at the top of `docs/tasks/WORK_STATE.md`. Numbers: see "Numbering" in T-284; take the next free one at the time you write.
- Report (German): commit SHA, CI run, which checks ran, what is not device tested, the device test steps and the measurement the maintainer's local Fire TV session should take. No pull request, no push to dev or main.
```
