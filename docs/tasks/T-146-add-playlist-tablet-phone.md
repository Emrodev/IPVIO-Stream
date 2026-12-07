# T-146 – Add playlist on tablet and phone (T-140 step 4)

## Goal

One composition per size class for the Add playlist screen on tablet and phone: touch targets of at least 48 dp, no text below 15 sp for small text, nothing clipped at font scale 1.3, both orientations. The TV composition (T-140 step 3) stays. Depends on T-145.

## Changes

- `app/src/main/java/com/ipvio/stream/AddPlaylistScreen.kt`: tablet in two columns, phone in one column with Paste, File and Backup first (**unverified**: exact layout to be planned with `shape`).
- `SizeClassLogic.kt` and its test: only if the class decision needs a change.
- `docs/BEHAVIOUR-REGISTER.md`, `CHANGELOG.md`, test steps for tablet and phone.

## Not changed

`PlaylistStore`, `PhoneImport`, phone-remote routes, stored names, German UI keys.

## Acceptance criteria

1. Every touch target is at least 48 dp on tablet and phone.
2. No clipped text at font scale 1.3, portrait and landscape.
3. All ways to add a playlist still work (M3U, Xtream, Stalker, clipboard, file, backup, phone send, resume).
4. `ui-check.sh` at baseline, `behaviour-check.sh` 0 missing.

## Risks

- Visible change: plan approval needed.
- Not compiled and not device tested by Claude; device test on a tablet and a phone is the maintainer's.
- Tablet landscape width of 900 dp or more was drawn as TV before (T-140 facts).

## Documentation

`docs/BEHAVIOUR-REGISTER.md`, `CHANGELOG.md`, `docs/TESTING.md`.

## Test results

- Everything: not run (plan only, no code written for this task yet unless stated in Goal).

## Status

Needs maintainer approval before implementation.

planned
