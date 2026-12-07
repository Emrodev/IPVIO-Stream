# T-153 – Colour keys as configurable shortcuts

Parent: T-151. Depends on: T-152 (the four colour keys exist on the phone page). The TV-remote part is independent.

## Goal

The red, green, yellow and blue keys can be assigned a shortcut in Settings, for example red = last played channel. Same assignment for the on-screen keys on the phone page and, where the remote has them, the real colour keys of the TV remote. Each phone key shows the name of its shortcut.

## Verified

- No code in the app handles the colour keys today (search for `ProgramRed`, `ProgramGreen`, `ProgramYellow`, `ProgramBlue` and the `KEYCODE_PROG_*` codes found nothing). No existing behaviour is replaced.

## Unverified

- Which target remotes have colour keys. Most Fire TV remotes have none; some Android TV remotes do.
- Whether a screen that handles keys itself (player) consumes the colour key codes before the shortcut sees them. The player is protected and is not changed.

## Proposed shortcut list

Last channel, Favorites, TV guide, Search, Movies, Series, Live TV, Recently watched, None. Defaults: red = last channel, green = favorites, yellow = TV guide, blue = search (to confirm).

## Changes (planned)

- New logic file without Android imports (`ColourKeyLogic.kt`): shortcut ids, defaults, key-to-shortcut lookup, invalid stored value falls back to the default.
- New SharedPreferences key for the four assignments. **New key only**, no existing key renamed. Added to `Backup.kt` `NAMES` only after approval (backup JSON keys are protected).
- Settings: a small select page with four rows. Exact file TBD (`SettingsHub.kt` is the settings hub; confirm before editing).
- Phone page: key labels come from the stored assignment through an api read; pressing sends the colour name, the TV resolves it (the TV owns the decision).
- Global key handler on the TV for the real colour keys: file TBD after reading how `MainActivity` dispatches keys.
- Tests: `ColourKeyLogicTest` (defaults, unknown id, all four keys, round trip of the stored string).
- `docs/BEHAVIOUR-REGISTER.md`, `CHANGELOG.md`, `docs/FEATURES.md`, translations for the new labels.

## Not changed

Existing preference keys and backup keys, player, routes `/r` and `/b/CODE`.

## Acceptance criteria

1. Settings lets me choose a shortcut for each colour; the choice survives a restart.
2. Pressing a colour key on the phone runs the assigned shortcut on the TV; the label on the phone shows the same name.
3. A real colour key on the TV remote does the same where the remote has one.
4. "None" does nothing and shows no error.
5. A missing or damaged stored value falls back to the default.

## Risks

- New stored setting (storage format change with low risk: new key only). Needs approval.
- Backup: a backup made before this change has no entry; restore must keep the defaults.
- Visible change for existing users: low, because the keys did nothing before.

## Documentation

`docs/BEHAVIOUR-REGISTER.md`, `CHANGELOG.md`, `docs/FEATURES.md`.

## Test results

Not run (plan only).

## Status

Plan, needs maintainer approval before implementation.
