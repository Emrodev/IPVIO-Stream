# T-258 – End time on the picture: option to show the time only

## Goal

On the picture, the end time can be shown without its text. Default: text on (as before). Off: only the time, e.g. `21:45`.

## Affected files

- `Store.kt`: new key `endov_label` (default true), field `endOverlayLabel`, setter `setEndOverlayLabel`. No existing key changed.
- `ClockLayoutLogic.kt`: `endTimeText(withLabel, time)` (pure, no Android imports).
- `PlayerControls.kt`: `EndTimeText` uses `endTimeText`. Only the picture overlay (`POverlays`), not the control-bar line `PEndsAt`.
- `SettingsHub.kt`: row "End time: text" under "Endzeit im Bild" (shown only when that switch is on).
- `SettingsResetLogic.kt`: `endov_label` added to the player reset keys.
- Test: `ClockLayoutLogicTest.endTimeText_withLabelOrTimeOnly`.
- `docs/BEHAVIOUR-REGISTER.md` (B-201: expected text, two markers), `CHANGELOG.md`.

## Not changed

- `PlayerScreen.kt` (protected), the control-bar line "Endzeit anzeigen" (`PEndsAt`, `show_end`), backup keys, existing keys.

## Acceptance criteria

1. Default (existing users): the picture shows "Endet um hh:mm" as before.
2. "End time: text" off: the picture shows only `hh:mm`; the control bar line is unchanged.
3. The row appears only when "Endzeit im Bild" is on; it is reset with the player settings.

## Risks

- Not compiled here (no Gradle, no Android SDK). Text width of the shorter string: device check.
- Open: the control-bar line still shows the label. Follow-up if the maintainer wants it there too.
- Open: translations of the new row title and description (literal German strings, same as T-208; see `docs/tasks/TRANSLATION-QUEUE.md`).

## Test steps (maintainer)

1. Settings > Playback > "Endzeit im Bild" on. New row "End time: text" is on by default.
2. Play a movie, hide the controls: the end time appears with its text ("Endet um hh:mm", the text is not translated yet).
3. Switch "End time: text" off: only the time (e.g. 21:45) shows, same corner and size.
4. Switch it on again: the text returns.
5. Turn "Endzeit im Bild" off: the row disappears.
6. Reset the player settings: the row goes back to on.
7. Show the controls: the bottom bar line still shows the label (unchanged).

## Checks run

- Brace and syntax read of the changed Kotlin files (no compiler in this session).
- `behaviour-check.sh`: see below.
- Not run: Gradle, `ClockLayoutLogicTest`, device.

## Status

Implemented on `claude/blissful-mendel-lvcvzq`. Not compiled, not device tested.
