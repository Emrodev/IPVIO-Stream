# T-133 No automatic update check and no update prompt

Status: implemented (5 Dec 2026), not built, not device tested.
Branch: `claude/awesome-ritchie-tnri2l` (from `origin/dev` bd42276), pull request into `dev`.

## Goal
Users reported that they feel forced to update. The maintainer decided: the app no longer tells the user about a new version by itself. No dialog, no bell entry, no first-start card, no automatic check.

## Analysis
- `update.json` of 1.5.4 has `"mandatory": false` and `"minSupportedCode": 0`, and `release.yml` always writes these values. So no release was ever really required.
- The pressure came from `UpdatePromptHost` (`UpdatePrompt.kt`): a full-screen dialog about 15 s after every start (`AppUpdate.startCheck`, at most every 10 min), above every screen including the player, with the focus on "Update now". "Later" only hid it until the next start.
- The bell showed "Update available" with a red dot, and the first start without a playlist showed a card that checked for updates (`UpdateCard.kt`, T-014/T-025).
- The code could also remove "Later" when `update.json` set `mandatory` or `minSupportedCode` (T-015).

## Changes
| File | Change |
|---|---|
| `MainActivity.kt` | `UpdatePromptHost()`, `UpdateCardHost()` and the start check removed; "What's new" no longer waits for the update dialog |
| `Header.kt` | Bell: no update entry and no red dot for updates; new episodes and reminders unchanged |
| `SettingsHub.kt` | Settings > About > App update: switch "Automatically check for updates" removed (there is no automatic check any more). "Check for updates now" and "Download and install" stay |
| `AppUpdate.kt` | `startCheck`, `autoCheck`, `restore`, `promptDismissed`, `auto/setAuto`, `firstCardSeen/markFirstCardSeen`, `isRequired` removed. `check`, download, verification and install unchanged |
| `UpdatePrompt.kt`, `UpdateCard.kt`, `UpdateCardLogic.kt`, `UpdateCardLogicTest.kt` | Deleted (no caller left) |

Not changed: the SharedPreferences file `ipvio_upd` and its keys (old keys `auto`, `first_card_seen`, `last_start` stay in the file, unread; `url`, `last`, `known` are still written by a manual check), backup and sync lists, `release.yml`, `update.json` format, `UpdateVerify`, `UpdateLogic` (its tests stay), dictionary rows (unused rows are harmless).

## Acceptance criteria
- No update dialog, no bell entry and no update card, at any start, on any screen.
- No network request to GitHub for updates unless "Check for updates now" is pressed.
- Settings > About > App update: "Check for updates now" finds a newer version; "Download and install" installs it as before (checks of T-015 unchanged).
- Playlists, favourites and settings are kept.

## Known limit
Installed versions up to 1.5.5 still contain the old dialog. They keep showing it until the user installs a version with this change. A server-side `update.json` cannot hide it: the old app falls back to the GitHub API when the file is missing.

## Risks
- Users no longer learn about fixes unless they look in Settings. Maintainer decision.
- `StartupLogic.UPDATE_CHECK_DELAY_MS` stays in `ORDER` (tested in `StartupLogicTest`); it no longer starts a job.

## Tests
- JVM: no new logic; the removed code was UI only. `UpdateCardLogicTest` deleted with its class. No JVM test can show that a dialog does not appear (device-only behaviour), hence B-047 with markers.
- Syntax check of the changed Kotlin files: see report.
- Behaviour check: see report.

## Device test steps
1. Install a build with this change while a newer version is on GitHub (or set a custom update address in Settings > About to an `update.json` with a higher `versionCode`).
2. Start the app and wait 1 min on the home screen, then start a channel and wait 1 min: no update dialog appears.
3. Open the bell: no "Update available" entry, no red dot unless there are new episodes.
4. Clear the app data and start without a playlist: no "Check for updates" card in the bottom-right corner.
5. Settings > About > App update: the switch "Automatically check for updates" is gone; press "Check for updates now": "New: version …" appears; "Download and install" opens the installer after the checks.
6. After the install, playlists, favourites and settings are still there.
