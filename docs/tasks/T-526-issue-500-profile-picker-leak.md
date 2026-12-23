# T-526 Profiles share Continue watching and My list (issue #500)

## Goal
A profile never shows or saves another profile's watch data.

## Cause (from the code, not reproduced on a device)
The files are separate per profile, but the stores (`Library`, `History`, `WatchStore` and others) are process-wide and only
read their file when empty. The start picker changed the profile without a restart. If memory already held the previous
profile's data (process kept after Back, or `WatchNext.publish` in `onStop` while the picker was open), the chosen profile
showed it and wrote it into its own files. `General.init` also ran for the previous profile before the picker on every start.

## Change
The start picker uses `Profiles.switchTo` (restart) for a profile other than the last one, like Settings and Home do.
`Profiles.select` had no other caller and is removed.

## Affected files
`MainActivity.kt`, `Profiles.kt`, `CHANGELOG.md`, `docs/BEHAVIOUR-REGISTER.md`, `docs/TESTING.md`.

## Acceptance criteria
Steps of B-801 pass.

## Risks
- Picking a profile other than the last one takes a few seconds longer (restart).
- A reminder or home screen card that started the app is dropped if another profile is then picked.
- Data already mixed is not separated; with live sync it may also be on other devices.
- Not checked: whether a switch from Settings or Home (which already restarted) can leak.

## Test results
No JVM test: the behaviour is Activity and process restart. Device steps: B-801. Not compiled, not device tested.

## Status
Done in code, waiting for device test.
