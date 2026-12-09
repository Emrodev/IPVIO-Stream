# T-164: Fixed start channel for Live TV (issue #210)

**Status:** analysed, plan only. Not implemented: a new feature with a new setting, a new picker and new texts in 15 languages (CLAUDE.md sections 6, 7 and 4). Needs approval of the plan.
**Issue:** #210, "Suggestion for standardizing the initial display in Live Channels". The maintainer replied in the issue: "Will implement this. Just be a little patient".
**Behaviour entries:** B-related entries for the start setting exist for "Letzten Sender beim Start abspielen" (search `resume_live` in `docs/BEHAVIOUR-REGISTER.md`). A new entry is needed when the feature is decided.

## Goal

Live TV can start on one chosen channel at every app start, instead of the last watched channel (`resume_live`).

## Checked on origin/dev (6ca454d)

- Start behaviour: `MainActivity.kt:586-596` (`LaunchedEffect(all.isNotEmpty())`, once per process via `General.startupHandled`). It plays `History.ids.firstOrNull()` when `General.resumeLive` is on.
- Setting: `General.kt` (`resumeLive`, key `resume_live` in `ipvio_general`, `setResumeLive`), toggle in `SettingsHub.kt:652`.
- Channel choice exists only on the phone: the colour-key bindings on the phone remote (`RemoteHub.kt`, `ColourKeyLogic.Action.CHANNEL`, T-160c). There is no channel picker in the TV settings. `SportWatch.kt:186` has a channel picker for sports, not reusable without changes.
- The reporter's wish: always start on a predetermined channel, whatever the last state was.

## Affected files (if approved)

- `General.kt`: new value (channel id, stored under a new key, e.g. `start_channel`; existing keys are not renamed).
- `MainActivity.kt`: startup branch: if a start channel is set and it exists as a Live item, play it; else the current `resume_live` rule.
- `SettingsHub.kt`: a row to choose the channel and to clear it.
- A picker for live channels in the TV settings (new composable, or the same list as the sports picker, to be decided).
- `Backup.kt`: the new key goes into the backup list only if the maintainer wants it there (protected: `NAMES`, CLAUDE.md section 5 — add, do not rename).
- Pure logic for the choice (`StartChannelLogic.kt`, no Android imports) and a JVM test (`StartChannelLogicTest.kt`).
- Texts: English and German keys, and translations in all 15 languages (`Dict*.kt`).
- `docs/BEHAVIOUR-REGISTER.md`, `CHANGELOG.md`.

## Risks

- A new stored key and a backup entry: storage-format change with risk for user data (CLAUDE.md section 6) if the key or list is changed later.
- Startup behaviour: a channel that no longer exists in the playlist must fall back to the current rule, otherwise the app starts on nothing.
- Conflict with `resume_live`: which setting wins must be defined (proposal: the fixed channel wins when set, `resume_live` is used otherwise).
- Texts in 15 languages (translation queue).

## Options

**A (recommended): picker in TV settings, one channel, clear button.** Setting "Start channel" under Settings > Start page, next to the existing toggle. Picker lists the Live channels of the playlist (search by name). Fallback to `resume_live` if the channel is gone. Smallest set of new code: one setting, one row, one picker.

**B: use the phone remote for the choice.** Reuses the T-160c channel binding page. No new TV picker, but the TV user needs a phone, and the feature is hidden in the phone page.

**C: use the first favourite channel.** No new setting: the first favourite starts. Simple, but the order of favourites is not defined (`Library.favs` is a set), so the result is not predictable. Not recommended unless favourites get an order.

**Recommendation:** A. Its key and the picker are the only new storage and UI.

## Open questions for the maintainer

1. Approve option A (TV picker) or B (phone) or C (favourites)?
2. Should the start channel be in the backup (`Backup.kt`)? Proposal: yes, as a new key.
3. Priority with "Play last channel": proposal: the fixed channel wins when set.
4. Should the fixed start channel also apply to the TV guide start (`MainActivity.kt:443`)? Proposal: no, only the app start.

## Test steps for the maintainer (once implemented)

1. Settings > Start page: pick a channel "Channel X". Close the app with Back twice, start it again: Live TV plays Channel X.
2. Watch another channel, close and start again: Channel X still plays (not the last one).
3. Remove Channel X from the playlist, start again: the app falls back to the last channel (or none), no error.
4. Clear the choice: the previous behaviour returns.

## Documentation needed after a decision

- `docs/BEHAVIOUR-REGISTER.md`, `CHANGELOG.md`, `docs/release-notes/` if released, `docs/FEATURES.md`, translations (`docs/tasks/TRANSLATION-QUEUE.md`).

## Test results

- Checks run: code read on `origin/dev` (6ca454d). No build, no JVM test, no device test (no Android SDK or device here).
