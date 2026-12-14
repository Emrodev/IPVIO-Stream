# T-287 – Home usable during the snapshot: clicks, "Show all" and categories read the database

Part of [T-284](T-284-plan-database-first-start.md), ADR 0009 decision 1 and 3.

## Goal

While Home shows the snapshot (`HomeData.partial`, from T-285) and the playlist has a valid database, an OK on a card opens the title at once, and "Show all" and the category tiles open their pages. Nothing waits for the whole in-memory list.

## Affected files (expected; verify)

`HomeScreen.kt` (held click `HomeSnapshotLogic.Pending`, `snapOpen`, `snapPlay`, `snapResume`; "Show all" and categories disabled while partial), `HomeSnapshotLogic.kt`, `PlaylistStore.kt` (`catalog(c)`, `catalogNow()`, `dbKey` at start), `Catalog.kt` (`byId`, `byIdsShown`), `DetailScreen.kt` and what it reads at open (`LangVersions`, episodes), `BrowseDb.kt` / `CategoriesScreen.kt` (database pages).

## Steps

1. Find out whether `PlaylistStore.dbKey` and `catalog()` are usable before the stored list is shown (the start opens the database in `fromLocal` for `dbValid`). Write the answer into this file.
2. A click while partial: resolve the id with `Catalog.byId` (with episodes for a series) in the background, apply parental control and private categories, then open as today. Fall back to the held click of T-285 when the database is not there or the id is not found.
3. Detail page opened before the list is there: list what it reads from the in-memory list (versions, other languages, "More like this", episodes, favorites state) and make each part either read the database or appear when the list arrives. No part may block the first frame.
4. "Show all" and category tiles: open the database pages (`BrowseDb`) when a database is there; keep them disabled otherwise.
5. Resume and play from "Continue watching": the stored resume point must be used exactly as today (same entry, same episode).

## Acceptance criteria

1. JVM tests for the decision "resolve from the database / hold the click / open at once" (`HomeSnapshotLogic` or a new `*Logic.kt`).
2. Register: B-288 (PR's B-282, held click) updated or a new entry; steps: cold start, OK on the first card within 2 s, the detail page opens with the same title, resume opens the same episode.
3. CI green. U2 measured by the maintainer (gate after T-288).

## Risks

A title resolved from the database can differ from the one the list would give (database merge rules, T-243): the same id must give the same title; versions and languages may differ until the list is there. Parental control must never show an adult title from the database.

## Documentation needed

Task file, CHANGELOG, register, TESTING, WORK_STATE.

## Test results

Not started.

## Status

Planned. Depends on T-286 and gate G0. Needs the maintainer's go (behaviour during the first seconds changes).

## Handoff (paste into a new session: Sonnet, effort medium)

```text
Task T-287 on branch claude/vesper-refactor. Read docs/tasks/T-287-home-clicks-from-db.md and do what it says.

Rules for this session (from the orchestrating session, plan T-284 / ADR 0009):
- Repository Emrodev/IPVIO-Stream, branch `claude/vesper-refactor` only. Read `CLAUDE.md`, `docs/tasks/WORK_STATE.md`, `docs/adr/0009-database-first-start.md`, `docs/tasks/T-284-plan-database-first-start.md` and your task file first. Conversation with the maintainer in German; everything in the repository in English.
- Work only on your task. Read the code you change and its callers; mark anything not verified as unverified. No storage format change, no renamed file or preference key, no new dependency, no workflow or Gradle change. If the task needs one of these, or a visible change your task file does not name: stop, write the finding into the task file, push it, and report.
- Before every push: `git fetch origin claude/vesper-refactor && git merge --no-edit FETCH_HEAD` (no rebase, no force push; others push to this branch).
- Tests: logic in `*Logic.kt` without Android imports, JVM tests under `app/src/test/java/com/ipvio/stream/`. Run the changed tests locally with kotlinc + JUnit if possible. Then start CI: `gh api -X POST repos/Emrodev/IPVIO-Stream/actions/workflows/build.yml/dispatches -f ref=claude/vesper-refactor`, wait for the run of your head SHA (unit tests + assembleDebug) and fix until green; after 3 failed attempts revert and write why.
- Before reporting: `.claude/scripts/behaviour-check.sh`, `.claude/scripts/protected-check.sh`, `.claude/scripts/english-check.sh`, `.claude/scripts/ui-check.sh` for UI changes. Go through the register entries your change touches.
- Document: your task file (changes, test results, status), CHANGELOG `## Unreleased`, BEHAVIOUR-REGISTER, TESTING, one `## UPDATE` block at the top of `docs/tasks/WORK_STATE.md`. Numbers: see "Numbering" in T-284; take the next free one at the time you write.
- Report (German): commit SHA, CI run, which checks ran, what is not device tested, the device test steps and the measurement the maintainer's local Fire TV session should take. No pull request, no push to dev or main.
```
