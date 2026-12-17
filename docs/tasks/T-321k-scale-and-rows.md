# T-321k Sports Hub scale and game rows

Status: done in code, **not built, not device tested**. Branch `claude/t-321k-rows` (from `claude/t-321j-final-r2`).

## Goal
The maintainer's real screenshots of Live and Schedule (17 Dec 2026, after T-321a to j) looked cramped and unclear: scores wrapped or were cut, status texts cut ("Cent...", "East"), and everything smaller than the draft.

## Findings
1. **Scale:** the T-321 sessions wrote draft sizes as literal `dp` / `sp` (draft px / 1.33, for a 960 dp wide screen). The app scales layouts with `Design.k` (screen width in dp / 1658). On the real screen (about 1440 dp, row 54 px high instead of 84 px at 1920 px) everything came out about 1/1.5 too small. Before T-321 the hub used `dpx()` / `spx()`.
2. **Rows:** seven columns in one line (competition, home, score, away, badge, channels) cannot hold cricket scores.

## Changes
- `DesignK.kt`: `hd()` and `hs()` (draft dp / sp to the real width), `HubScaleLogic.kt` (pure factor) + `HubScaleLogicTest`.
- All literal `dp` / `sp` values added by T-321 in `SportUi.kt`, `SportHub.kt`, `SportBar.kt`, `SportLeague.kt`, `SportChannels.kt`, `SportArchive.kt`, `SportQuick.kt`, `SportTeam.kt` now go through `hd()` / `hs()` (374 lines, script-converted, only lines added since `79191b78`). `DS.RadiusHub` is `hd(4.5)`.
- `SportUi.kt`: `LiveRow`, `ScheduleRow`, `HubArchiveRow` rebuilt on shared `GameTeams`, `GameMeta`, `GameChannels`, `GameBadge` (two team lines with own score, 60 dp rows). `LiveTeam` removed.

## Checks
JVM `HubScaleLogicTest` 3/3; syntax check of the changed Kotlin files (no syntax error); behaviour-check 1133 markers 0 missing (one marker updated); ui-check 0 over baseline; focus-check 0; protected-check no change. Not run: Gradle, Compose compile, lint, device.

## Risks (unverified)
- Fixed widths (76 dp first column, 210 dp right column) on a phone or a narrow window; check B-375 step 8.
- Other Sport* code that still uses `dpx()` mixes with `hd()` sizes; if some parts still look off, they use the old scale.
- Parts outside the files above that T-321 touched with literal dp (`Ui.kt` Field defaults, `Dropdown.kt`) were not converted.
