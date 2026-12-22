# T-381 – Help on the phone by QR code

## Goal
New users do not know what to do when something fails. The TV shows a QR code at the error, and the phone opens the matching page of the help website with the right answer open.

## Changes
- `HelpLinkLogic.kt` (new, pure): link format, error text to page and code, player error to code.
- `HelpUi.kt` (new): QR code beside an error, "Help" button with a large QR code, Settings > Help.
- `DictT381.kt` (new), `Lang.kt`: texts in 16 languages.
- `HomeScreen.kt`: QR code or button at the playlist error.
- `AddPlaylistScreen.kt`, `AddPlaylistRestoreUi.kt`: "Help" button at an error.
- `PlayerScreen.kt` (protected, approved by the maintainer for this task): error box only. One state for the final error, the QR code or button in the box. Playback, retries and keys are unchanged.
- `SettingsHub.kt`: page 24 "Help", first tile of the footer. `Donate.kt`: the link opener is shared.
- Website: branch `gh-pages` (own README there).

## Not changed
Playback, playlist loading, stored data and keys, manifest, phone-remote routes, dependencies.

## Before the release
1. GitHub Pages must be on: Settings > Pages > Deploy from a branch > `gh-pages` / root. Without it the QR codes lead nowhere.
2. The same address serves `trakt-callback/`, the page the Trakt sign-in needs (`TraktLogic.REDIRECT_URI`). An earlier `gh-pages` branch with it (commit `1bb5aa8`, 25 Nov 2026) was gone; the page was restored unchanged on the new branch.
3. The website address, page names and codes stay the same for good.

## Acceptance criteria
1. Every error text of the playlist screens leads to the fitting page; HTTP numbers are passed on.
2. The link never contains an address, a login or a channel name (test).
3. The player shows the code only for a final error, and no remote key behaves differently.
4. The code can be scanned from normal viewing distance (device test).

## Risks
- Not seen on a device. The size on Home (190 dp) and in the player (180 dp) may be too small for a large room.
- The footer of the settings overview is now full: Donate is still at the bottom right, but no longer has an empty column beside it.
- Later step, not part of this task: help buttons at the empty TV guide and at a search without results.

## Documentation
`BEHAVIOUR-REGISTER.md` B-440 (B-425 and the T-161 entry updated), `TESTING.md` T250, `PRIVACY.md`, `SETTINGS.md`, `CHANGELOG.md`.

## Test results
Gradle: `:app:testDebugUnitTest` 3134 tests, 0 failed, 2 skipped; `:app:assembleDebug` built. Device: not run.

## Status
Implemented, waiting for the device test.
