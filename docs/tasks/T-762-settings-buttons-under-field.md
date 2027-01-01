# T-762 "Save & load" under the XMLTV field cannot be reached with the remote

Issue #675.

## Problem
Settings > Live TV & guide > tab "TV guide": from the XMLTV address field, Down goes straight to the switch "Correct the TV
guide's time zone automatically". "Save & load" and "Reload" are skipped, also by Up from that switch, so an own address
cannot be saved on a TV. While typing, Down lands on "Reload", and the white ring stays on the field.

## Cause
Compose picks the target of Up and Down by `13 * gap² + offset from the centre²`. The field and the switch rows are as wide
as the page; the two buttons are short and at the left. Their offset from the centre counts for far more than the larger gap
to the switch row, so the switch wins. The buttons are focusable; the field and its keys are not at fault. "Choose country"
on the same tab was skipped for the same reason.

On a phone a tap on the text line of a field did not open it, only a tap above or below did (seen while working on this,
measured on Robolectric): the disabled text field lies over the clickable box and took the tap.

The ring: `Field` set its ring flag when the text got the cursor and did not clear it when the text lost it.

## Change
- `FocusPark.kt`: `ButtonLine`, `Modifier.buttonLine` (full width, focus group) and `Modifier.afterFirst` (not focusable
  while the cursor is outside the line).
- `SettingsHub.kt` (`LivePage`): "Save & load" and "Reload" use it.
- `LiveSettingsUi.kt` (`PublicGuideSection`): "Choose country" and "Turn off" use it.
- `Ui.kt` (`Field`): the ring is the focus of the box or of the text, no separate flag for the text.
- `Ui.kt` (`Field`): on touch the clickable box lies above the text until the field is edited; the control at the right end
  stays on top. On TV nothing changes.

## Decisions
- No enter rule (`enterRemembered`): cancelling an enter during a running focus search drops the whole line from the search,
  and the cursor went to the switch again.
- From outside the cursor lands on the first button, also by Up and while typing.
- "Choose country" is included: same tab, same cause.

## Other fields checked
Key runs: API keys (Down reaches "Save and check"), own DNS address (reaches "Save DNS"), playlist edit window (reaches
"+ Backup server" and "Delete", Up too). Read in the code, no short button line between wide elements found below the field:
profile name, MDBList lists, update address, Drive sync password, WebDAV and Jellyfin sign-in, backup password windows,
rename and saved filter windows, add playlist, the search fields. Not run.

## Acceptance criteria
B-1179.

## Risks
A later button added to one of the two lines needs `afterFirst`, otherwise the cursor can land on it instead of the first.
The ring and tap changes touch every `Field`.

## Test results
Pure Compose focus behaviour with no logic outside Compose, so no JVM test (CLAUDE.md section 17).
Key runs of the app on Robolectric (TV 960x540 dp), before and after: Down, Up, typing with Down and with Up, Right and Left
in the line, screenshots of the ring. Taps on a phone layout (392x850 dp), before: nothing on the text line; after: the field opens in the
middle, at the left, above and below, empty and filled, and a control at the right end still gets its tap. `testDebugUnitTest` for the dictionary, focus, settings, guide and phone keyboard tests: 658
tests, none failed. `behaviour-check`, `protected-check`, `ui-check`, `focus-check`, `untranslated-check` pass; `english-check`
reports only the existing translation key on a changed line. No website page affected. Android Lint not run. Not tried on a device or an emulator; tablet not run.

## Device steps
1. Settings > Live TV & guide > "TV guide". Put the cursor on the XMLTV address field and press Down: "Save & load".
2. Right: "Reload". Left: "Save & load". Down: the time zone switch.
3. Up from the switch: "Save & load". Up again: the address field.
4. Down from the switch: "Choose country".
5. OK on the field, type an address, press Down with the keyboard open: "Save & load", no white ring on the field. OK saves.
6. OK on the field again, press Up: the cursor leaves to "Preview in the TV guide", no white ring on the field.
7. Phone: tap the field in its middle, on the text line: the keyboard opens. Type, tap "Save & load" and "Reload".
8. Phone: a password field: the eye at its right end still shows and hides the password. While typing, a tap in the text
   moves the cursor there.

## Status
Done in code and pushed. Next: device steps. Open: nothing in code.
