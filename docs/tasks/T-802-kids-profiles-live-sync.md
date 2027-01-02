# T-802 Kids profiles in the live sync

Status: **needs the maintainer's approval** (CLAUDE.md 6 and 7). It reverses the decision of T-690 that a Kids profile takes
no part in the sync.

## Goal
With "Profiles" switched on, a Kids profile reaches the other devices together with its limits.

## Why T-690 left them out, and what this does about it
| Concern | Answer |
|---|---|
| A version without the Kids profile would show it without limits | It travels in an area of its own (`@kids/x.kids`). Older versions skip unknown areas. The `profiles` area still leaves Kids profiles out |
| A profile could arrive before its limits | One profile is one entry. The limits are stored first; profile list and Kids mark are written in one step |
| The PIN is never sent, so the lock could be missing | A new Kids profile is only taken where the main profile has a PIN. The Drive tab says so while one waits |
| Profile numbers of two devices say nothing about each other | The entry is keyed by a random uid (`uid_<id>` in `ipvio_profiles`). A new profile takes a free number |

## What travels
Name, picture, age, "unrated titles" switch, picked Live TV channel ids. **Not:** the PIN, the TMDB consent, the TMDB key (own
area, encrypted), age ratings, favorites and history of the profile (older live sync, unchanged).

## Rules
- Joining: two Kids profiles with the same name become one, unless one device has both. The smaller uid is kept with its age
  and channels, which is effectively random: set them the same on the devices first. Different names: both stay.
- A change made later on one device reaches the others at their next start, also a higher age.
- Removing is never synced. A Kids profile removed here stays removed here.
- Without consent for the age ratings on a device, the profile there stays empty until a parent allows them.

## Affected files
`ExtSyncLogic.kt`, `ExtSync.kt`, `Profiles.kt`, `Kids.kt`, `DriveUi.kt`, `DictT801.kt`, `Lang.kt`, `ProfileSyncAreasTest.kt`.

## Risks
- Parental control: a mistake here could show a Kids profile without its limits. Covered by JVM tests of the merge only.
- Pairing by name depends on both devices having the same name (the default name follows the language).
- Channel ids travel unencrypted, as those of own channel lists already do.
- **Not tested between two real devices with Google Drive.**

## Acceptance criteria
B-1222.

## Test results
- CI on the fork: unit tests (with `ProfileSyncAreasTest`), debug and bench build passed on `c6db1af4`.
- Project checks: behaviour-check, ui-check, focus-check, untranslated-check: no findings.
- TV emulator, a hand-made live file of a "second device", cold start: names and pictures applied; without a main PIN the Kids profile was not added; with a PIN it arrived with its age and channel ids and leaving it asked for the PIN; a later change of age updated the same profile.
- **Not tested:** two real devices with Google Drive, recording and uploading on a device, phone and tablet.
