# T-775 A profile cannot be renamed with the remote

## Problem
In 1.7 on a TV, Settings > Profiles > "Rename" shows the name field, but Down from "Rename" goes to "Save name" and skips
the field, and Up from "Save name" goes back to "Rename". Seen on the Android TV emulator.

## Cause
The same as T-762: the field is as wide as the page and stands under a short button, so the other short button below it wins
the focus search. The field was reached only from a button far enough to the right (seen from "Add PIN"). T-762 looked for a
short button line below a wide field; here the short button is above it. The field also stood below all profiles, and was
filled with the stored default name, which is not translated.

## Change
- `SettingsHub.kt` (`ProfilesPage`): "Rename" opens `NameDialog`.
- `LiveTab.kt` (`NameDialog`): `ownWindow`, a real window on phone and tablet too, because the settings page scrolls.
- `Profiles.kt`: `typedName` keeps the default name when the translated default is saved as shown.

## Acceptance criteria
B-1190.

## Test results
Debug build of this branch from the fork CI, demo mode, 2027-01-01. **Not device tested.**

- Android TV emulator, D-pad: Rename opens the window with "Save" focused; Up reaches the field; typing and the keyboard's
  done key save the name (Kids profile), focus returns to "Rename". "Save" with the shown default kept the stored default
  name (`shared_prefs`); Back closed the window without a change and focus returned to "Rename".
- Phone emulator, touch, landscape: window opens, typing and done save the name. With the keyboard open only the upper part
  of the field is visible and "Save" is behind the keyboard.
