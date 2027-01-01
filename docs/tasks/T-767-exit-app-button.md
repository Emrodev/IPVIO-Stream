# T-767 "Exit app" button (#698)

## Problem
The app can only be closed with two presses of Back on the home screen. There is no button for it.

## Cause
Not a fault: the button did not exist. The quit itself was a local function in `HomeScreen.kt`.

## Change
- `ExitApp.kt`: `closeApp(ctx)` (`finishAffinity()`), moved out of `HomeScreen.kt`, which now calls it.
- `SettingsHub.kt`: button "Exit app" at the end of Settings > General, on the tab with "Confirm exit"; an entry in the settings search.
- `DictT767.kt`, `Lang.kt`: the text in all app languages.

## Decisions
- In the settings, not in the menu or on the home screen: nothing changes for those who do not look for it.
- No question before closing: the button names what it does, and closing loses no stored data. "Confirm exit" keeps guarding Back only.
- Full-width row, so the remote cannot jump over it (T-762).
- No new setting, so nothing for backup or reset.

## Acceptance
B-1184.

## Risks
Closes exactly like the double Back. Android may keep the process in memory; this is not a "Force stop".

## Test results
See below. Closing the activity is Android only, so no JVM test for it; `DictT767Test` covers the text and the search entry.

## Device steps
1. Settings > General, tab with "Confirm exit": with the remote go down to the last row. "Exit app" takes the cursor.
2. OK: the app closes at once and the TV home screen shows. Start the app again: it starts normally.
3. Down and Up across the button: no row is skipped.
4. Phone: the same tab, tap "Exit app": the app closes.
5. Settings search "exit": the entry "Exit app" opens this tab.
6. Home, Back twice: closes as before.

## Status
Done: code. Next: checks. Open: device test.
