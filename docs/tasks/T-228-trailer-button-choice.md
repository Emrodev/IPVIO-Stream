# T-228: Trailer button asks in-app or YouTube (plan, not approved)

**Status:** plan only. Not implemented. Needs the maintainer's approval first (CLAUDE.md section 6: a visible change to existing behaviour). **Not device tested**, nothing built with Gradle.

## Problem (from the maintainer, 11 Dec 2026)

On the detail page (also reached from the cinema view), the "Trailer" button opens YouTube straight away. The maintainer expected to choose between "in the app" and "YouTube".

## Cause (verified in code)

- `DetailScreen.kt:591-593`: the Trailer button calls `openTrailer(...)` (YouTube) directly when `DetailTouchLogic.trailerButtonAsks(General.trailerPreview, touchDevice)` is false. The choice popup (`OptionPopup` "In der App abspielen" / "Mit YouTube öffnen", T-080) only appears when that is true.
- `DetailTouchLogic.trailerButtonAsks(autoSetting, touch) = !autoSetting || touch`. So on TV with the default setting, the button never asks.
- `General.trailerPreview` (default `true`, `General.kt:34`) is the switch "Trailer automatisch abspielen" (`SettingsHub.kt:706`). It also controls the header preview on the detail page (`trailerOk`, `DetailScreen.kt:460`). **One switch controls two things:** the header autoplay and the button's behaviour.
- T-032 made this on purpose: with autoplay on, the button opens YouTube at once. This plan reverses that part, so the maintainer must confirm it.
- The in-app player exists (`TrailerDialog.kt`, `TrailerLogic.kt`) and has an "Im YouTube öffnen" fallback.

## Proposed solution

1. **The Trailer button always asks** on TV too: popup with "In der App abspielen" and "Mit YouTube öffnen". Touch already works this way.
2. **The header autoplay keeps its own switch** ("Trailer automatisch abspielen"). It no longer changes the button.
3. **In-app is the first (highlighted) entry**, because the maintainer asked for in-app playback in the detail page.
4. **Optional, not in the first step:** remember the last choice ("Always play in the app") as a setting. Only if the maintainer wants it.
5. **Cinema view:** the same button and popup (it opens the same detail page). Check that the popup works there and that Back returns to the cinema view.
6. Keep the English labels from the dictionaries (`Dict*.kt`). No new German text on GitHub (CLAUDE.md section 4).

### Options for the maintainer

- **A (recommended):** button always asks; the autoplay switch only controls the header preview. Smallest change to the decision logic.
- **B:** keep the button as is and add a second button "Trailer in app" next to "Trailer". Shows both options at once, but adds a button to a row that is already full (see T-224g, D6 and the row layout notes in `docs/BEHAVIOUR-REGISTER.md`).
- **C:** the choice is remembered after the first use. Less work to press, but hides the choice later.

## Affected files (expected)

- `app/src/main/java/com/ipvio/stream/DetailScreen.kt`: the Trailer button branch (around lines 591-596), `trailerOk` unchanged.
- `app/src/main/java/com/ipvio/stream/DetailTouchLogic.kt`: `trailerButtonAsks` (new rule, pure, testable).
- `app/src/test/java/com/ipvio/stream/DetailTouchLogicTest.kt`: test cases for the new rule on TV and touch, with the autoplay switch on and off.
- `docs/BEHAVIOUR-REGISTER.md`: entry for the Trailer button (T-032 / T-080) updated; the change must be listed in CHANGELOG.
- No change to `TrailerDialog.kt`, `TrailerLogic.kt`, `PlayerScreen.kt`, or the playlist/IPTV core.

## Risks

- Reverses the T-032 decision (YouTube at once). Users who want that direct path now need one extra click. Option C would avoid that.
- The "Trailer" row on TV is already full; a longer popup must still fit on a Fire TV screen (device test).
- The popup needs focus on the first entry on TV (remote), or Back closes it without a choice.

## Acceptance criteria

- TV, default settings: Trailer button shows the popup; "In der App abspielen" plays in the app; "Mit YouTube öffnen" opens YouTube.
- TV, autoplay switch off: same popup (no change).
- Touch: same popup as today.
- Header autoplay (2 s) still follows its own switch, unchanged.
- Cinema view: the same popup from the detail page; Back returns to the cinema view.
- JVM test for the new `trailerButtonAsks` rule passes.

## Test steps for the maintainer (after the change)

1. Settings: "Trailer automatisch abspielen" on (default). Open a movie with a trailer from the home screen. Press "Trailer": the popup appears. Choose "In der App abspielen": the trailer plays in the app. Back returns to the detail page.
2. Same movie: "Trailer" > "Mit YouTube öffnen": YouTube opens; Back returns to the detail page.
3. Settings: "Trailer automatisch abspielen" off: "Trailer" shows the same popup.
4. Cinema view: open a title, press "Trailer": the popup appears; both choices work.
5. Phone or tablet (touch): "Trailer" shows the popup as before.

## Dependencies

- Depends on the open question in ISSUE-DRAFTS-2026-12-11.md (item 2, trailer in the cinema view). If that is approved, the cinema view uses the same rule.
- Does not depend on T-227 (focus issues).
