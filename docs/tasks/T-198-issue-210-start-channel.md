# T-198 – Fixed start channel for Live TV (issue #210)

## Goal
Issue #210: besides "start on the last channel", the user can choose one channel that always plays at start, however the app was closed. The maintainer answered on 3 Dec 2026 "Will implement this".

## Design (smallest change)
- No new switch: the chosen channel is used when "Play last channel at start" (`General.resumeLive`) is on. Without a choice nothing changes.
- Choose and clear: channel menu (menu key or hold OK): "Als Startsender festlegen" / "Startsender entfernen". Settings > General shows the chosen channel and a button to remove it.
- A chosen channel that is gone from the list is ignored; the last channel logic runs as before.

## Changes
- `StartChannelLogic.kt` (new, pure): `target`, `toggle`.
- `General.kt`: `startChannel` and `setStartChannel`; new key `start_channel` in the existing general settings file (additive; no key renamed; the file is part of the backup as before).
- `MainActivity.kt`: the start block uses the chosen channel first (only with `resumeLive` on and nothing playing).
- `LiveTab.kt` (`ChannelMenu`): the menu entry. `SettingsHub.kt`: the line with the chosen channel and its button.
- Test `StartChannelLogicTest`; register B-190; CHANGELOG.

## Not changed
`resumeVod` and the last-channel logic, the sidebar start page, protected preference names. The chosen channel is stored by item id; a provider that changes ids loses the choice (the last channel is then used).

## Texts not translated yet
New German keys: "Als Startsender festlegen", "Startsender entfernen", "Startsender: {0}", "Er läuft beim Start immer, auch wenn du zuletzt etwas anderes gesehen hast.", "Einen festen Startsender wählst du mit der Menütaste (oder OK halten) auf einem Sender: „Als Startsender festlegen“.". They show in German in the other languages until `.claude/scripts/pre-release-check.py` section 2 is worked through (translation queue); they must be translated before a release (CLAUDE.md section 16).

## Risks
- Autostart on a fixed channel is a visible change only for users who choose one.
- A start channel whose stream is dead shows the usual error at start.
- Not compiled; the Compose parts (menu, settings) are device-only.

## Tests
JVM: `StartChannelLogicTest` (3 tests), not run (no Gradle). Device steps in B-190.

## Status
implemented, not compiled, not device tested.
