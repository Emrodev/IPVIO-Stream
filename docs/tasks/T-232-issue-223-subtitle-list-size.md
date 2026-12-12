# T-232 – Subtitle list: smaller names, download counts (issue #223)

Status: **analysis and plan done, waiting for maintainer answers (Q1 to Q4). No app code changed.**
Branch `claude/issue-223-subtitle-list` from `dev`. No pull request.

Issue #223 (open, no comments, no labels): "Feature request: smaller subtitle names and download counts in the subtitle list",
so that popular subtitles can be found quickly. Related: #208 (SubDL Brazilian Portuguese, done in T-182 and T-197).

## 1. Analysis

### 1.1 What is already in `dev`

The download count part of #223 is done (commit `f672a5e`, CHANGELOG 1.5.6, line "Player > Subtitles search: each result shows its
number of downloads"):

- `SubSearchLogic.Hit.downloads` is read from OpenSubtitles (`download_count`, `SubSearchLogic.kt:111`).
- `SubSearchLogic.downloadsShort(n)` formats it: "950", "1.2k", "34k", "1.5M"; empty for 0 (`SubSearchLogic.kt:314`).
- `SubSearchUi.kt:68` puts it in front of the provider in the row tag: `CC · ↓1.2k · OpenSubtitles`.
- Tests: `SubDownloadsShortTest` (formats), `SubSearchLogicTest` (download_count parsing, ranking by downloads).

The CHANGELOG entry itself says: "the smaller text asked for there is not done".

### 1.2 What is still open

| Part of #223 | State | Where |
|---|---|---|
| Smaller subtitle names | **not done** | `SubSearchUi.kt:70` calls `PPanelRow(...)`; the name is drawn at 17 sp in `PPanelRow` (`PlayerControls.kt:424`) |
| Download count for every result | **partly**: OpenSubtitles only | SubDL hits are built with `downloads = 0` (`SubSearchLogic.kt:134`); the SubDL answer is not read for a count (not verified, see Q4) |

### 1.3 Facts that limit the change

- `PPanelRow` is shared by 32 call sites in five files (`PlayerScreen.kt`, `PlayerPanels.kt`, `PlayerControls.kt`, `SubSearchUi.kt`,
  `PlayerSettingsPanels.kt`). A change inside `PPanelRow` would change every player panel, not only the subtitle list.
- The player is a protected area (CLAUDE.md section 5). A visible change to existing users needs approval (section 6).
- Size tokens exist: `DS.TextSmall` = 14 sp, `DS.TextHint` = 15 sp (`Ui.kt:159` to `164`). DESIGN.md 2.2 names "15 sp semibold" for
  small text. Hard-coded `sp` values are not blocked by `ui-check.sh` (only colours and radii).
- Focus, the order of the list and the download call are not part of the change.

## 2. Plan (after approval)

Smallest change (CLAUDE.md principle 5), in three steps:

1. `PlayerControls.kt`: `PPanelRow` gets an optional name size with the current default (17 sp), so the 31 other call sites are
   unchanged. No new colour, no new radius.
2. `SubSearchUi.kt`: the hit rows pass the chosen size (a `DS` token, see Q1). Download count and provider keep their size (see Q3).
3. Docs: register entry B-252 (markers: the new parameter and its use in `SubSearchUi.kt`), TESTING T76, CHANGELOG line under
   Unreleased, this file, WORK_STATE. Behaviour check and UI check run before the report.

Tests: the change is a size parameter in Compose drawing, so no JVM test covers it (CLAUDE.md section 17: the PR says so and lists the
device steps). `SubSearchLogicTest` and `SubDownloadsShortTest` stay green (not run here, see section 4).

### Files (planned)

| File | Change | Reason |
|---|---|---|
| `app/src/main/java/com/ipvio/stream/PlayerControls.kt` | optional name size in `PPanelRow` (default unchanged) | smaller names only in the subtitle list |
| `app/src/main/java/com/ipvio/stream/SubSearchUi.kt` | hit rows pass the size token | the change itself |
| `docs/BEHAVIOUR-REGISTER.md` | entry B-252, status not device tested | rule 7a: every changed behaviour gets an entry |
| `docs/TESTING.md` | T76, device steps only | test list |
| `CHANGELOG.md` | one line under Unreleased | rule section 7 |
| `docs/tasks/WORK_STATE.md` | update block | section 8 |

## 3. Questions for the maintainer (open, the issue leaves them open)

- **Q1 Size of the names.** Current 17 sp. Option A: 15 sp (`DS.TextHint`, the DESIGN small-text size). Option B: 14 sp (`DS.TextSmall`).
  **Recommendation: A.** 15 sp is the design's small-text size and only 2 sp smaller than now; 14 sp is the smallest option and
  harder to read from a distance on TV.
- **Q2 Scope.** Option A: only the subtitle search list (the issue's scope). Option B: all player panel rows (32 call sites).
  **Recommendation: A.** B changes panels nobody asked about and needs its own approval (CLAUDE.md section 6).
- **Q3 What shrinks.** Option A: only the release name; the "↓1.2k · OpenSubtitles" tag stays at 17 sp so the count is still easy to read.
  Option B: name and tag both smaller. **Recommendation: A**, because the count is the point of the request.
- **Q4 Download counts for SubDL.** SubDL hits show no count today; the code does not read one, and I could not check whether the SubDL
  answer has a download field (no SubDL key here, **unverified**). Should I check the SubDL API response with a real key first (the
  maintainer provides it), or accept that only OpenSubtitles results show counts?
- **Q5 Closing #223.** The count part is already in 1.5.6. Should #223 stay open until the smaller names are done, or be closed after
  Q1 to Q3 are built?

## 4. Checks

- Done (docs only): read `CLAUDE.md`, `docs/tasks/WORK_STATE.md`, `docs/DESIGN.md` 2.2 and 6, `docs/BEHAVIOUR-REGISTER.md` format,
  the subtitle code and tests listed above.
- Not run: Gradle, Android build, JVM tests, `behaviour-check.sh` (no code marker added or moved yet), `ui-check.sh`, device.

## 5. Device test steps (for the planned change; not device tested)

1. Phone or TV: start a film with a provider key for OpenSubtitles, open Player > Subtitles > search online.
2. Each result: the release name is smaller than before (Q1 size), the "↓count" and the provider are at the old size.
3. A result with no count (SubDL, or count 0) shows no "↓" part, as before.
4. Order of the list: the same as before (most downloads first within a language).
5. Other player panels (Audio, Subtitles list, Quality, Channel list): text size unchanged (Q2 option A).
6. Focus: Up and Down move through every row; OK on a row downloads it and attaches it.

## 6. Risks

- Smaller text on TV may be harder to read from a distance (Q1 recommendation A keeps 15 sp).
- A shared row component: a wrong default would change 31 other panels. The plan keeps the default and changes only the subtitle call.
- SubDL counts: if the SubDL answer has no count field, the feature stays OpenSubtitles-only (Q4).

## 7. Status

- 2026-12-12: analysis and plan, questions Q1 to Q5 sent to the maintainer. Waiting for answers before any code change.
- IDs reserved by this task: T-232, and B-252 / TESTING T76 for the implementation. Next free after them: T-233, B-253, TESTING T77.
