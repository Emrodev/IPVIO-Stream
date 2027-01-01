# T-774 "Exit app" in the menu bar (#698)

## Problem
T-767 put "Exit app" into the settings. The maintainer meant a button in the menu bar that can be switched on or off,
at the very top (where the logo was) or at the very bottom below "Phone search".

## Change
- `Sidebar.kt`: the button (TV, phone, tablet, bar left, right or top); `SidebarFitLogic.kt`: its room.
- `SettingsHub.kt`: switch and position in place of the T-767 row; `SettingsReset.kt`: "Reset" of General switches it off.
- New keys `exit` and `exit_top` in `ipvio_side` (per profile); in `BackupCheckLogic.kt` and `ExtSyncLogic.kt`.
- `AppIcons.kt`: power sign. `DictT774.kt`: texts.

## Decisions
- Off by default, so nothing changes for existing users. Position default: bottom.
- No question before closing.

## Acceptance
B-1184.

## Risks
A wrong OK on the button closes the app. It is only there when switched on.

## Device steps
1. Settings > General, tab with "Confirm exit": switch "Exit button in the menu" on. The menu shows "Exit app" below "Phone search".
2. Remote: from the menu entries go Down past "Phone search" to it, OK: the app closes.
3. "Button position" > Top: it is at the very top; Up from the first entry reaches it.
4. Menu position "Top" and "Right": the button is there and reachable.
5. Switch it off: the menu is as before. "Reset this page" also switches it off.
6. Phone: below the entries or above them, with its name; tap closes the app.

## Status
Done in code. Device test open.
