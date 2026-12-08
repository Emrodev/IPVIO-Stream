# T-153 – Archive popup: D-pad cannot reach the Day column (issue #231)

Status: implemented on `claude/issue-231-archive-dpad-focus`, **not built, not device tested**.

## Goal
In the player's Archive popup, Right from the channel column must move focus to the Day column, and Left/Right must move between the three columns on Fire TV.

## Cause (verified in `PlayerArchive.kt`)
1. The key handlers ran `runCatching { daySel.requestFocus() }; true`. A failed request was swallowed and the key was still consumed, so focus stayed in place.
2. The Day column only exists after the programmes of the channel are loaded (`progs == null` shows a "loading" text with no focus target). Moving to a channel and pressing Right quickly, as on a slow Fire TV Stick, hit that gap.
3. The focus target (`daySel`) sits on the selected row of a `LazyColumn`. If that row is not composed, the request fails. The shows list also kept the scroll position of the previous day (its state was not keyed by day), so its focus target could be missing after a day change.

## Change
- `ArchiveFocusLogic.kt` (new, no Android imports): selected day index, first visible index with context, wait-while-loading decision.
- `PlayerArchive.kt`: `focusDays()` and `focusRow()` replace the silent requests. They wait for the days when still loading, scroll the target row into view, and retry the focus for a few frames. The shows list state is keyed by channel and day.
- No SharedPreferences, stored file, route or UI text changed. No player core file changed (`PlayerScreen.kt` untouched).

## Affected files
`app/src/main/java/com/ipvio/stream/PlayerArchive.kt`, `ArchiveFocusLogic.kt`, `app/src/test/java/com/ipvio/stream/ArchiveFocusLogicTest.kt`, `docs/BEHAVIOUR-REGISTER.md` (B-146), `CHANGELOG.md`.

## Risks
Focus timing (about 32 ms per retry, 4 tries) is device dependent. The archive row focus colours and the existing "jump to the running show" on opening are untouched.

## Test results
- `.claude/scripts/behaviour-check.sh`: run, no marker missing.
- Unit tests: written, **not run** (no Gradle here).
- Device: not tested.

## Test steps (Fire TV, D-pad)
1. Open a catch-up channel, player controls, Archive. Press Right in the channel column: focus moves to the selected day.
2. Press Up/Down in the Day column: the day changes and the shows list changes.
3. Right goes to the shows, Left goes back to the days, Left again to the channels, Left in the channel column closes.
4. Move Down to another channel and press Right at once: focus lands in the Day column when the days appear.
5. In a channel with 7 days, scroll to the last day, go to shows, press Left: focus returns to that day.
6. Pick an older day, press Right: the shows list starts at the newest show of that day.
