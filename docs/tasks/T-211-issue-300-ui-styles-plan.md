# T-211 – Selectable UI styles (issue #300): plan and design proposal

Status: **plan, awaiting approval.** No app code changed.

## Goal
Answer issue #300 ("Modern UI themes and customizable app styles": minimalist, modern dark, premium large-screen; layout, colour scheme, menu style, home screen) with the smallest change that keeps today's look for existing users.

## Result of this step
- Plan and design proposal: `docs/design/issue-300-themes-plan.md` (what exists, impeccable critique with 11 findings, four style proposals with token tables, three options compared, recommendation, steps, risks, decisions, manual test steps).
- Visual sketch: `docs/design/issue-300-styles-sketch.jpg` (source `issue-300-styles-sketch.html`), four home screens side by side.

## Summary of the recommendation
Styles as **named presets over settings that already exist** (background, menu position and text, home "Big preview"/"Classic", banner, trailer, card picture, preview on highlight) plus two small style treatments (neutral quick tiles, kicker without bar). The colour theme is never changed by a style. One new key `look_style` in `ipvio_settings` (per profile); a missing key means today's look, so there is no migration. First version: IPVIO (default), Minimal, Modern dark; Cinema optional.

## Affected files (implementation, after approval; not changed now)
`StyleLogic.kt` (new, pure), `Look.kt`, `Store.kt`, `SettingsResetLogic.kt`, `SettingsHub.kt`, `ThemeCard.kt`, `DesignPreview.kt`, `Ui.kt`, `HomeParts.kt`, `Billboard.kt`, one new dictionary file; test `StyleLogicTest.kt`; docs `DESIGN.md`, `SETTINGS.md`, `FEATURES.md`, `BEHAVIOUR-REGISTER.md` (B-208, B-209), `TESTING.md`, `CHANGELOG.md`.

Not affected: player and IPTV core, `Backup.kt` `NAMES`, manifest, phone routes, existing preference keys and their meaning, existing dictionary keys.

## Subtasks
T-211a model and storage, T-211b style tab, T-211c treatments, T-211d docs (details in the plan, section 5). Each needs a device test before the next one.

## Dependencies
- Branch decision D6: `ui/redesign` no longer exists on the remote (merged into `dev` by PR #235).
- IDs: T-210 and B-204 to B-207 are claimed by open pull requests #299 and #301; this task takes T-211 and reserves B-208, B-209.

## Acceptance criteria (for the implementation)
- An updated install looks exactly as before; no key is written until the user picks a style.
- Picking a style changes only the settings listed in the plan's table; the colour theme never changes.
- The change list is visible before OK; nothing is written on highlight.
- `ui-check.sh` shows no new hard-coded colour or radius; focus stays white, 1.04, 160 ms.
- `StyleLogicTest` green in CI; device steps 1 to 10 of the plan pass on a TV and a Fire TV.

## Risks
See the plan, section 6 (overwriting hand-tuned settings, device-wide keys across profiles, menu on top, neutral tiles, translations).

## Decisions needed
D1 to D8 in the plan, section 7.

## Documentation needed
Done for this step: plan, sketch, this file, CHANGELOG line, WORK_STATE entry. For the implementation: see "Affected files".

## Test results
None. This step is documentation only. Not run: Gradle, JUnit, device (no Android SDK or device here). Checks run on the docs change: see WORK_STATE entry of 10 Dec 2026.
