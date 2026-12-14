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

Not started.

## Status

Planned. Depends on T-287. Step 2 needs the maintainer's decision.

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
