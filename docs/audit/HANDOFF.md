# Handoff of the app audit to a contributor (2026-12-24, 11:05 UTC)

Branch `audit/night-2026-12-24`. Nothing is in `dev`, no pull request, nothing tested on a device.

## Verified state
Head of this branch after T-577: `testDebugUnitTest` 4,361 tests, 0 failed, 2 skipped; debug build ok; behaviour-check, protected-check
(against `origin/dev`), ui-check, focus-check, untranslated-check and english-check clean.

## Branches not merged (stopped by order of the maintainer, check before merging)
| Branch | Task | State at handoff |
|---|---|---|
| `audit/night-2026-12-24-t592` | S16-01 and other download findings | **done** (4f05e0e4): the session reports 4,342 tests, 0 failed; english-check not run; one test (DownloadCleanupTest) seems unstable; not merged |
| `audit/night-2026-12-24-t593` | Sports Hub data (S17) | **pushed** (0b1629d9); task file says what is verified and open; not merged |
| `audit/night-2026-12-24-t594` | Sports Hub screens (S18) | **work in progress** (deff3f32): finish and test before merging |
| `audit/night-2026-12-24-t595` | list import, private titles, phone sports | **done** (f5aa3af): the session reports 4,359 tests, 0 failed; only the merge is missing. S17-02 fixed in part |

To merge one: `git merge --no-ff origin/<branch>`, then copy the texts under "## Texts for the shared files" of its task file into
`CHANGELOG.md`, `docs/BEHAVIOUR-REGISTER.md`, `docs/TESTING.md` and `docs/tasks/WORK_STATE.md`. Check the register for notes about a
changed marker of an older entry: replace the old marker, do not paste the note. Then run the tests and `.claude/scripts/behaviour-check.sh`.
If a branch is empty or missing, the findings are still open.

## Open
- T-582 (rest of stages 1 to 10) and the follow-ups noted in `AUDIT-STATE.md` (includes three picture tools under `docs/redesign/tools/`).
- Stage 14 findings; S16-13 to 15, 18 to 20; S15-05; S18-05 to 07.
- Stages 19 to 21: read and pushed (branches `-s19`, `-s20`, `-s21`), not merged. Then stage 22.
- Final review of the whole diff against `origin/dev`: **not done**. Each fix was only checked when it was merged.
- Final report with one list of device tests: not written. The test steps are in `docs/BEHAVIOUR-REGISTER.md` (B-855 and later for the
  last run). Test first: B-871 (phone deletes playlists), B-855 and B-856 (live, recording, Home and back), B-868 (detail page).

## For the maintainer to decide
The plans in `docs/tasks/T-564-plans-from-the-audit.md`, the visible changes listed in `AUDIT-STATE.md`, S16-02 and S16-09 (download
queue), S15-08 (access code attempts), S17-09 and 10, and when the branch goes into `dev`.
