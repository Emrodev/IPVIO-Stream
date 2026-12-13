# T-241 – Issue #204 (update does not complete on a Mi Box): re-check, no code change

Status: **DONE as documentation (13 Dec 2026). Cause still unconfirmed. No code changed.**

## Goal
Re-check the in-app update path (`AppUpdate.kt`, `update.json`, GitHub API fallback) against issue #204 and decide whether a safe fix is possible.

## What was checked (read from code, nothing run on a device)
- Issue #204 still has one comment (the maintainer's request for data, 10 Dec). The reporter has not answered: no app version, no Mi Box model or Android version, no installer screen description, no `IPVIO-UPD` log lines.
- The diagnostics from T-180 (B-185) are in release 1.5.7 (CHANGELOG), so the reporter can now see a specific message and produce the log lines.
- `update.json` and the GitHub API fallback (`check`, `fetch`, `fromFile`, `fromGithub`) only decide whether an update is offered and from where. The reporter says the download completes and Android's screen opens, so this part works for them.
- The failing step is after the download: `install()` opens either the unknown-sources settings page (when `canRequestPackageInstalls()` is false) or the system installer with `ACTION_VIEW`. Back on either page is a normal Android cancel; the app gets no result.

## Why no fix
Every candidate needs data we do not have, and each changes the install path that works on other devices (CLAUDE.md sections 2, 6):
1. `canRequestPackageInstalls()` false on this firmware although the switch looks on (most likely, unverified).
2. The installer fails after "Install" (firmware, storage, signature).
3. The TV installer handles `ACTION_VIEW` on a `content://` URI badly (`ACTION_INSTALL_PACKAGE` would be the alternative).
4. Possible, unverified: the app process is restarted when the permission is toggled, so the update must be started again by hand. A "continue after returning from settings" step could help, but without evidence it would be a guess.

## Data needed (unchanged, see T-180)
App version and where the APK came from; Mi Box model and Android version; what the screen shows (settings list with a switch, or "Install" / "Cancel"); whether the switch is on for IPVIO Stream itself; the `IPVIO-UPD` log lines; whether a manual install of the same APK works.

## Next step when data arrives
- Log says `canRequestPackageInstalls=false` with the switch on: firmware issue; consider ACTION_INSTALL_PACKAGE (plan B in T-180, needs approval).
- Log says `canRequestPackageInstalls=true`, installer opens and fails: signature or storage on the box; check the signer digest against docs/RELEASE.md.
- Ask the reporter to try 1.5.7 or later first.

## Behaviour register
No entry changed. B-185 stays as is.

## Test results
No code, so no tests. Gradle and device not run.
