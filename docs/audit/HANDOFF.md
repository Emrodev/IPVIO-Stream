# Handoff of the app audit

Written 2026-12-24, 08:10 (Berlin). For the person who continues the audit. You need no knowledge of the sessions that worked on it so far.

## Where it stands

- Branch: `audit/night-2026-12-24`, made from `dev`. Nothing of it is in `dev`, and there is no pull request.
- **34 fixes are merged on this branch** (T-540 to T-563 and T-565 to T-574). T-564 is a file with plans, not a fix.
- Last check of the merged code, commit `11ddf6c0`: 4,163 tests, 0 failed, 2 skipped; debug build ok; all check scripts clean. Later commits
  change documents only.
- **Nothing was tested on a device.** Where a task file says "not measured", a gain in speed is expected from the code, not proven.
- Stages 1 to 13 are read. Stages 14 to 22 are not.
- One fix (T-575) waits on its own branch, not checked. 15 tasks (T-576 to T-590) are open.

## Read first

1. `CLAUDE.md`: the rules. Most important: sections 5 and 6 (protected names, what needs approval), 7a (behaviour register), 17 (tests), 19 (design).
2. `docs/audit/AUDIT-STATE.md`: decisions, all tasks with their files, and the brief for a fix. Parts about sessions and tools of the
   coordinator can be skipped.
3. `docs/audit/stage-N-*.md`: the findings. A number such as S9-03 means stage 9, finding 3.
4. `docs/tasks/T-NNN-*.md`: what each finished fix changed, its risks and what was left out.
5. `docs/audit/NIGHT-REPORT-2026-12-24.md`: report of the first 17 fixes with their device tests.

## Rules of the maintainer for this work

- Aim: as fast, economical and stable as possible. Nothing may break, and the user interface stays as it is.
- A change that users would see, or a new key, text or order, is a proposal for the maintainer, not a fix.
- One problem at a time, small changes, a test for each. Check first that the finding is right; some were not.
- Do not change stored names, file and backup formats, database schema, manifest, dependencies, Gradle, CI or signing. Write a plan instead.
- No push to `dev` or `main`, no force push, no release. Ask the maintainer before you open a pull request.
- Leave #478 and #479 alone: pull request [506](https://github.com/Emrodev/IPVIO-Stream/pull/506) handles them.
- Do not carry out the 18 plans in `docs/tasks/T-564-plans-from-the-audit.md` before the maintainer has decided.

## Start

```bash
git fetch origin
```

```bash
git switch -c audit/<your-topic> origin/audit/night-2026-12-24
```

Before each push, all of these must be clean:

```bash
./gradlew testDebugUnitTest assembleDebug
```

```bash
.claude/scripts/behaviour-check.sh; .claude/scripts/protected-check.sh origin/dev; .claude/scripts/ui-check.sh; .claude/scripts/focus-check.py; .claude/scripts/untranslated-check.py; .claude/scripts/english-check.sh origin/dev
```

`english-check.sh` reports 13 MSG and 14 CODE entries on this branch. These are existing text keys and are fine; TEXT, COMMENT and UI must be 0.

## Next steps, in this order

### 1. T-575: finish the recordings

Branch `audit/night-2026-12-24-t575`, four commits, stopped shortly before the end. The code for S7-01, 02, 04, 05, 08, 14, 15, 16 and part of S7-09
is there, with `RecordLogicTest`. Missing:

- a full test run and debug build: no result was reported, so treat it as **not verified**
- a review of the changes in `Recorder.kt` and `LiveTap.kt`. Look at two things: normal playback from the live buffer must wait for data as
  before, and the wake lock and Wi-Fi lock must be released on every way out
- the task file `docs/tasks/T-575-recordings-end-and-storage.md`, register entry B-855, TESTING row T455 and the CHANGELOG lines

### 2. T-586: crash when a trailer starts

`TrailerPreview.kt:191` creates a `WebView` without a guard. On a device without a working WebView package the app would end, and trailers start by
themselves, also on Home. The missing guard is confirmed in the code; the crash was not reproduced.

### 3. The other tasks

The findings and files of each task are in the table "Fixing" in `AUDIT-STATE.md`. Suggested order:

| Task | About | Note |
|---|---|---|
| T-587 | Metadata is parsed on the main thread | High finding S11-02 |
| T-583 | Search: Down on the category tiles can be a dead key | High finding S12-01 |
| T-590 | Holding the Menu key removes one title after the other from "Continue watching" | High finding S13-01 |
| T-576 | Player: wrong recording after a channel change, jump after a short return | `PlayerScreen.kt` is protected: few lines, one commit each |
| T-580 | Playlist store: writing on the main thread, reload cancelled by leaving Home | Overlaps with pull request 506 |
| T-578 | Home: one build at a time, no work for hidden pages | Was begun, nothing of it was pushed: start fresh |
| T-588 | Detail page: endless loading, lost cursor | Overlaps with pull requests 506 and [508](https://github.com/Emrodev/IPVIO-Stream/pull/508): best after both are merged |
| T-581 | Damaged database is noticed, portal title index | |
| T-584 | Search passes can be ended | After T-583, same file |
| T-579 | Home cards and billboard | After T-578, same file; overlaps with 508 |
| T-577 | Archive panel, guide, multi view | After T-576 |
| T-585 | Discover and smart categories: work and memory | |
| T-589 | MDBList lists, memory of opened series | |
| T-582 | Small points | Last |

### 4. Read stages 14 to 18, then do 19 to 22

`python3 .claude/skills/app-audit/stage-files.py N` lists the files of a stage. What to look for and how to write findings: `.claude/skills/app-audit/SKILL.md`.
Stage 14 settings, 15 phone remote, updater and VPN, 16 adding playlists and downloads, 17 and 18 Sports Hub, 19 UX, 20 wording, 21 tests
and tech debt, 22 summary. Findings about UX and wording are proposals only.

### 5. Close the audit

- Merge the current `dev`. At the time of writing it had nothing new.
- Read the whole difference to `origin/dev` once as a reviewer and take back what does not hold.
- Write one report for the whole audit: fixes, decisions, plans, open points and a single list of device tests by importance.
- Update `docs/tasks/WORK_STATE.md`.

## Device tests

Steps are in `docs/BEHAVIOUR-REGISTER.md`; task T-NNN has entry B-(NNN + 280), for example T-568 is B-848. The list for the first 17 fixes is in the
night report. Of the later ones these matter most, because they touch data, playback or the start of the app:

1. T-560, T-559: restore a backup, also leaving the page meanwhile; live sync between two devices
2. T-549, T-555: start, Home key and return with a large playlist
3. T-546: live buffer with a portal and with an account for one connection
4. T-563: private titles stay out of history, Watch Next and the phone remote
5. T-568, T-553: cursor and lists in Live TV, Movies and Series
6. T-561, T-562, T-544: upload to Google Drive, Trakt sign-in, own DNS server

The debug build has its own app ID and starts empty. Whether an update keeps the data can only be tested with a build signed with the release key,
which only the maintainer has.

## Decisions that wait for the maintainer

- 18 plans in `docs/tasks/T-564-plans-from-the-audit.md`.
- Visible changes found later: the list below the table "Fixing" in `AUDIT-STATE.md`. Two to look at first: S7-03 (a recording on a FAT32 stick ends at
  4 GB without a message) and S12-02 (rows in Search swap under the cursor, so Down does not reach Live TV). Both are unverified on a device.
- When this branch goes into `dev`.

## Numbers

T-575 to T-590 are taken. A task T-NNN uses B-(NNN + 280) and TESTING row T(NNN - 120). For anything new start at T-591, B-871 and T471, and
check `dev` and the open pull requests first.
