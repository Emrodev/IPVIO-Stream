# T-784 Profile pictures in the live sync

## Problem
With "Profiles" switched on, the live sync carries the profile names but not the pictures of T-721, so a profile looks
different on every device.

## Change
- `ExtSyncLogic.kt`: area `profilepics` next to `profiles` (`ProfilePics`). The values of `profiles` stay plain names, so a
  version without the new area keeps reading them.
- `Profiles.kt` (`setPicture`): choosing the letter stores `"0"`, so that choice travels too. A deleted profile loses its keys.
- A profile whose picture was never chosen has no entry, so a device joining without a picture does not remove one.

## Acceptance criteria
B-1198.

## Risks
Changes the expected behaviour of B-1127 ("not synced between devices"). Needs the maintainer's approval (CLAUDE.md 6).

## Documentation
CHANGELOG, `docs/BEHAVIOUR-REGISTER.md`, `docs/TESTING.md`, `docs/GOOGLE_DRIVE.md`, `docs/WEBSITE.md`, `WORK_STATE.md`.

## Test results
See T-785.
