# T-232 – Issue #216 (TV guide category order): re-check on `dev`, no code change

Status: **verified by reading the code; not compiled, not device tested.** Branch `claude/issue-216-epg-order` (from `dev`, docs only).

## Goal
Issue #216: categories reordered in Live TV show the old order in the TV guide. Check whether a pure sort (no storage change) solves it, and whether `dev` already does.

## Finding
`dev` already contains the fix (T-165, register entry B-204, CHANGELOG line "TV guide categories (issue #216)"). No new code is needed.

- Cause (original): `guideCategories` listed the provider groups in first-appearance (playlist) order. The Live TV order lives in `CatOrder` (area `live`, SharedPreferences `ipvio_catorder`) and was never applied in the guide.
- Fix, read in the code: `guideCategories(list, all, order)` takes the order as a function. `PlayerGuide.kt` passes `CatOrder.sorted(CatOrder.LIVE, it)` and keys its `remember` on `CatOrder.version`, so the guide follows a change. `GuideGroupLogic.groups` (pure Kotlin) does the sort.
- A pure sort is enough: the guide only reads the existing order. No stored key, file name, backup key or EPG data path changes. Nothing is written.
- Group names: Live TV sorts keys `genreKeys + favCats + groups`; the guide shows only provider groups (`Item.group`). `CatOrderLogic.apply` keeps the relative order of the names it is given, so the guide shows the same relative order. Names the user has not placed yet keep provider order behind the placed ones, as in Live TV.
- Not applied by design: hidden Live TV categories are still listed in the guide (as before, B-204).

## Checks
- Ran: `.claude/scripts/behaviour-check.sh` (705 markers, 0 missing).
- Not run: Gradle, `GuideGroupLogicTest` (5 tests), device test.

## Open
- Device test of B-204 (steps are in the register). The issue stays open until the maintainer confirms.
- Question: should hidden Live TV categories also be hidden in the guide? Not changed (visible behaviour, needs a decision).

## Evidence (checked 13 Dec 2026, paths under `app/src/main/java/com/ipvio/stream/`)

| Claim | Place |
|---|---|
| The guide builds its categories with the Live TV order | `PlayerGuide.kt:154` `guideCategories(list, all) { CatOrder.sorted(CatOrder.LIVE, it) }` |
| The guide recomputes after an order change in Live TV | `PlayerGuide.kt:153` `remember(..., CatOrder.version)` |
| Provider groups are sorted by that order | `PlayerGuide.kt:490` calls `GuideGroupLogic.groups(all, order)`; `GuideGroupLogic.kt:11` |
| Same source as Live TV (mode and own order of area `live`) | `CatOrder.kt:39` `sorted`; Live TV uses the same call at `LiveTab.kt:179` |
| `guideCategories` has only one caller, so no guide path skips the order | `PlayerGuide.kt:154` (grep over `app/src`) |

Conclusion: the symptom (guide shows the old order after a reorder in Live TV) is covered for the provider groups. Remaining differences are not the reported symptom: hidden categories stay visible in the guide, and the guide has no genre/favourite-category rows that Live TV sorts in with the groups. Not device tested.
