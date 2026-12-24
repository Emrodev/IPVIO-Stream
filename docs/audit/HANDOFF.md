# Handoff of the app audit (2026-12-24, after stage 22)

Branch `audit/night-2026-12-24`. Nothing is in `dev`, no pull request, nothing tested on a device.

## Verified state
After the merge of T-595, T-593, T-592 and stage 20 with T-596 (the later commits are documents only): `testDebugUnitTest` 4,395 tests,
0 failed, 2 skipped; debug build ok; behaviour-check (2,098 markers), protected-check (against `origin/dev`), ui-check, focus-check and
untranslated-check clean. english-check: TEXT, COMMENT and UI 0; MSG 13, CODE 27, KEY 1 (German source strings in code and tests).

## Not merged
| Branch | Task | State |
|---|---|---|
| `audit/night-2026-12-24-t594` | Sports Hub screens (S18, holds the crash S18-01) | **work in progress**: finish and test before merging; see its task file |

To merge a branch: `git merge --no-ff origin/<branch>`, copy the texts under "## Texts for the shared files" of its task file into
`CHANGELOG.md`, `docs/BEHAVIOUR-REGISTER.md`, `docs/TESTING.md` and `docs/tasks/WORK_STATE.md` (replace a changed marker of an older
register entry), then run the tests and all check scripts.

## Open
- `dev` has moved on (pull request 514, T-528 to T-532, `d04ab02f`). It is **not merged here**; a trial merge conflicts in `PlaylistStore.kt` and
  `CHANGELOG.md`. Merge it before T-597 is started.
- `docs/audit/stage-22-summary.md`: every open finding, tasks T-597 to T-609 (waiting, rows in `AUDIT-STATE.md`), the list for the maintainer.
  Not started.
- Final review of the whole diff against `origin/dev`: **not done**. Each fix was only checked when it was merged.
- Final report with one list of device tests: not written. The test steps are in `docs/BEHAVIOUR-REGISTER.md` (B-855 and later for the
  last run). Test first: B-871 (phone deletes playlists), B-855 and B-856 (live, recording, Home and back), B-872 (moving downloads),
  B-868 (detail page).
- No pictures were compared for T-592 and T-593.

## For the maintainer to decide
The table in `stage-22-summary.md`, the plans in `docs/tasks/T-564-plans-from-the-audit.md`, the visible changes listed in
`AUDIT-STATE.md`, and when the branch goes into `dev`.
