# T-216 – "Detecting genres" card covers the header buttons on the home screen (finding F11 of the T-211 plan)

## Goal
While genres are being detected, the progress card ("Detecting genres", count and percent) sits at the top right and, in the 4 Dec screenshot, covers the bell and profile buttons of the home header. Confirm on a device and, if it still happens, keep the header buttons visible and reachable. Source: `docs/design/issue-300-themes-plan.md`, section 2, F11.

## Changes
- First, verify on a device (unverified on the current build).
- `app/src/main/java/com/ipvio/stream/MainActivity.kt` (line 786): the card is drawn with `Alignment.TopEnd` over every screen. `BrowseScreen.kt:610` already keeps room for it (`Spacer(MetaBadgeWidth)` while `Classifier.running`); the home header in `Header.kt` does not.
- Fix option A: in `Header.kt`, keep the same room while `Classifier.running`, like `BrowseScreen.kt`. Option B: move the card below the header row in `MainActivity.kt`. Recommend A (same pattern as Browse, no new position).
- `app/src/main/java/com/ipvio/stream/MetaBadge.kt`: no change expected.

## Not changed
SharedPreferences names and keys, stored files, backup keys, manifest components (the `MainActivity` class and its declaration stay), phone routes, UI strings and dictionary keys, player and IPTV core. Genre detection (`Classifier`) is untouched.

## Acceptance criteria
1. While genres are detected, the bell and profile buttons on the home header are fully visible and reachable with the remote.
2. The card still shows progress and disappears when detection ends; the header returns to its normal layout.
3. Browse screens behave as today.
4. `ui-check.sh` shows no new entry.

## Risks
- Low. The header search field may get narrower while detection runs (option A).
- The overlap may not exist on the current build; then the task closes without code.

## Documentation
`CHANGELOG.md` line under Unreleased (only if code changes), `docs/design/issue-300-themes-plan.md` (F11 resolved or not reproducible).

## Test results
- Device check of the overlap: not run.
- Gradle build / CI: not run.
- ui-check: not run.
- Device test (TV, Fire TV): not run.

## Status
Needs maintainer approval before implementation.
planned
