# T-335 Backup: its own tab under Memory and a clearer flow

- **Status:** Planned. Not started. Needs approval before implementation (storage and backup format, CLAUDE.md sections 5 and 6).
- **Dependencies:** T-205 and T-275h (Drive backup, history). Check `docs/GOOGLE_DRIVE.md` and `DriveSync.kt` first. Google Drive state is **unverified**; the maintainer is not sure it works.

## Goal
1. Put Backup as its own tab under Memory, so it is easy to find.
2. Group the screen into **Create** and **Restore**.
3. On Create, ask what to include (for example Playlists, Favourites, Watch list, History, Settings). Default: all selected.
4. Add buttons "Save Backup to Google Drive" and "Import Backup from Google Drive" (only when Drive is connected).
5. On devices without a file picker (Fire TV), show a clear message and use the built-in path instead of "this device has no file picker, use create backup".

## Current behaviour (user report, Fire TV Stick)
- "Save Backup As" shows: "this device has no file picker, use create backup". The user can only create a backup, with no clear place to save it.
- Backup is hard to find and the screen is hard to understand.

## Affected files (to check)
- `Backup.kt` (`NAMES` list, backup JSON keys: **protected**, section 5)
- `DriveSync.kt`, `docs/GOOGLE_DRIVE.md` (keep BuildConfig fields and docs in line, section 1)
- The Memory screen and Settings Backup page (find via `SettingsHub.kt`)

## Acceptance criteria
- Backup tab is reachable from Memory in one step.
- Create and Restore are clearly separate sections.
- Create asks what to include. The backup file is the same format for the same items (backup JSON keys unchanged).
- Restore from file and from Google Drive stays working. Existing backups can still be restored.
- New UI text in English. No German terms in the CHANGELOG or docs.

## Risks
- Storage format and backup contents: any change with risk to user data needs approval (section 6). The option to choose parts must not change file names or keys (section 5).
- Drive behaviour is **unverified**. First a short check of the current Drive backup and restore (maintainer test), then the plan.

## Plan (to do before implementation)
1. Read `Backup.kt`, `DriveSync.kt` and `docs/GOOGLE_DRIVE.md`. Write a short plan with the file list.
2. Approval from the maintainer.
3. Implement in small steps: (a) tab and grouping, (b) the include selection, (c) Drive buttons.

## Test steps (maintainer, before implementation)
1. Create a backup on the phone and on the Fire TV. Note the message shown.
2. Connect Google Drive. Save a backup to Drive. Restore it. Report every step and any error.

## Documentation needed
`docs/GOOGLE_DRIVE.md`, `docs/BACKUP` (if it exists, else `docs/FEATURES.md`), `docs/BEHAVIOUR-REGISTER.md`, CHANGELOG.

## Test results
- Not run.
