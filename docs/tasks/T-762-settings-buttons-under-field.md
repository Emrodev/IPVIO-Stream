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

The ring: `Field` set its ring flag when the text got the cursor and did not clear it when the text lost it.

## Change
- `FocusPark.kt`: `ButtonLine`, `Modifier.buttonLine` (full width, focus group) and `Modifier.afterFirst` (not focusable
  while the cursor is outside the line).
- `SettingsHub.kt` (`LivePage`): "Save & load" and "Reload" use it.
- `LiveSettingsUi.kt` (`PublicGuideSection`): "Choose country" and "Turn off" use it.
- `Ui.kt` (`Field`): the ring is the focus of the box or of the text, no separate flag for the text.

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
The ring change touches every `Field`.

## Test results
Pure Compose focus behaviour with no logic outside Compose, so no JVM test (CLAUDE.md section 17).
Key runs of the app on Robolectric (TV 960x540 dp), before and after: Down, Up, typing with Down and with Up, Right and Left
in the line, screenshots of the ring. `testDebugUnitTest` for the dictionary, focus, settings, guide and phone keyboard tests: 658
tests, none failed. `behaviour-check`, `protected-check`, `ui-check`, `focus-check`, `untranslated-check` pass; `english-check`
reports only the existing translation key on a changed line. No website page affected. Android Lint not run. Not tried on a device or an emulator; phone and tablet not run.

## Device steps
1. Settings > Live TV & guide > "TV guide". Put the cursor on the XMLTV address field and press Down: "Save & load".
2. Right: "Reload". Left: "Save & load". Down: the time zone switch.
3. Up from the switch: "Save & load". Up again: the address field.
4. Down from the switch: "Choose country".
5. OK on the field, type an address, press Down with the keyboard open: "Save & load", no white ring on the field. OK saves.
6. OK on the field again, press Up: the cursor leaves to "Preview in the TV guide", no white ring on the field.
7. Phone: tap the field, type, tap "Save & load" and "Reload".

## Status
Done in code. Device test open.
