# Handoff: Sports Hub rebuild T-262, maintainer is not satisfied with the look

Written 2026-12-17. Read `CLAUDE.md`, then this file, then `docs/design/sports-hub/README.md`.

## Where things stand

- The rebuild was done in eight chained sessions (T-262a to T-262h) plus a compile review (T-263). All of it is **on branch `claude/t-262h-quick-settings`** (each step on its own branch, stacked: a `claude/relaxed-fermi-dslro4`, b `claude/t-262b-overview`, c `claude/t-262c-live`, d `claude/t-262d-schedule`, e `claude/t-262e-leagues-teams`, f `claude/t-262f-favorites-channels`, g `claude/t-262g-archive`, h `claude/t-262h-quick-settings`). No pull request, nothing in `dev` or `main`. Start the new work from the h branch.
- The summary of the chain with register and TESTING numbers is the top entry of `docs/tasks/WORK_STATE.md` on the h branch. Task files `docs/tasks/T-262a-*.md` to `T-262h-*.md` and `T-263-sports-hub-compile-review.md` list files, gaps and test steps.
- **Never built with Gradle, never run on a device.** No Android SDK and no Compose libraries here. Only the pure `*Logic.kt` files and the `Dict*` tests ran (138 tests green). Compose code was only reviewed by reading.
- The reference is the approved draft: `docs/design/sports-hub/` (PNG and HTML per screen, scale 1280 x 720 px = 960 x 540 dp x 1.33, so divide pixels by 1.33). The plan is `docs/tasks/T-262-sports-hub-layout-PLAN.md`; if plan and draft disagree, the plan wins.

## Problem

The maintainer says the result **does not look like the pictures** of the draft and is very unhappy with it. This is the main task of the new chat. Likely causes (not verified):

1. The sessions could not see the running app and mostly worked from the plan text, not from the PNGs. Several drew the layout from memory.
2. Known gaps to the draft, recorded by the sessions: the draft's 6 px corners and "no pills" are not applied (D1, shared `FilterPill`/`HeroButton` keep their shape); day chips one line instead of two; no channel count in green and no "Today – Saturday" heading on Schedule; key hint line only partly built (Live, Schedule, Archive); OK on a Schedule row keeps `hub.select`; "Hide results" is a pill, not a toggle; badges without capitals; reminder is a switch with a fixed ten minutes instead of the draft's selection; no "NEW" badges and no description lines under the select rows in the quick settings panel; the panel is 380 dp with a lighter dim; Stalker has no archive.
3. Nothing was compared against a real screenshot of the app.

## What to do first

1. Ask the maintainer for **screenshots of the real app** per tab (Overview, Live, Schedule, Archive, Leagues, Teams, Favorites, Channels, quick settings) from the Fire TV or the Android Studio emulator, and say which screen differs most. Without them, do not guess.
2. Go **one screen per task** (one session each): open `docs/design/sports-hub/<screen>.png` with the Read tool, open the HTML for exact spacing, sizes, order and labels, compare with the Compose code of that screen, and close the gaps. Convert pixels to dp (divide by 1.33). Use `DS` tokens (`docs/DESIGN.md`), keep protected keys and strings (CLAUDE.md section 5).
3. Ask the maintainer once whether the 6 px corner rule (D1) should now be applied to the shared components app-wide; it is a large part of why the hub looks different. This needs a `docs/DESIGN.md` change and a task of its own.
4. First Gradle build is the maintainer's: ask for the error list if the build fails. Most likely files: `SportArchive.kt`, `SportQuick.kt`, `SportLeague.kt`, `SportChannels.kt`, `SportHub.kt`, `SportUi.kt`.

## Files to know

`SportHub.kt` (tabs, feed, Overview, Live, Schedule), `SportBar.kt`, `SportFilterLogic.kt`, `SportHubLogic.kt` (stored tab numbers: 0 to 6 as before, Archive 7, display order `ORDER`), `SportLeague.kt` (Leagues, Teams, Favorites, Team Center), `SportChannels.kt`, `SportArchive.kt`, `SportQuick.kt`, `SportUi.kt` (shared hub parts), `SportAlerts.kt` (reminders), `DictT262*.kt` (new texts, 16 languages, not natively reviewed).

## Rules that still apply

CLAUDE.md in full: protected SharedPreferences keys, files and German UI keys unchanged (new storage only additive); tests for every change; register entry, CHANGELOG, TESTING, task file, WORK_STATE; behaviour-check, ui-check, protected-check, english-check; English only on GitHub; pull requests only into `dev` and only on the maintainer's request; no pushes to `main` or `dev`.

## Open device tests

B-273 to B-282 in `docs/BEHAVIOUR-REGISTER.md` (none device tested). Most important: focus path tab bar > sport bar > content, grid widths on Fire TV Stick and phone, the Archive with a real catch-up playlist, reminder and "Hide results", quick settings panel focus and Back.

## Lesson for the next chain

Cross-session messages are not accepted as maintainer approval; approvals must be in the first prompt of a session. Every UI session must view its PNG, and the finished screen needs a screenshot check by the maintainer before the next screen starts.
