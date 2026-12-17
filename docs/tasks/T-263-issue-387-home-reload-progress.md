# T-263 – Home screen progress bar for playlist update and reload (issue #387)

## Goal

Show on the home screen when a playlist is updating or reloading, so the user does not need to open Settings > Playlists to see it. Source: issue #387 (enhancement, label `area: home-ui`).

Dependencies: none known. Related earlier work: T-100 (reload live status), T-102 (Diagnostics reload removed), B-entries for "Reload" in `docs/BEHAVIOUR-REGISTER.md` that show the loading phase and progress in Settings > Playlists.

## Changes

TBD after the analysis step. Expected:

- The home screen composable that shows the top area: add a thin progress indicator that is visible only while a playlist load runs. Reason: the request asks for it on the home screen.
- The state that the Playlists page already uses for the reload phase and progress: read it, do not change it. Reason: the home indicator must show the same status. If the state is not reachable from the home screen, a small read-only accessor is needed (TBD).
- A pure-Kotlin helper in a `*Logic.kt` file (for example the phase-to-fraction mapping) with a JVM test in `app/src/test/java/com/ipvio/stream/` (CLAUDE.md section 17).

## Not changed

- Playlist loading, parsing and storage (playlist sources, Xtream, Stalker, M3U, EPG). CLAUDE.md section 5.
- SharedPreferences names and keys, stored file names, backup JSON keys (CLAUDE.md section 5).
- Phone-remote routes (CLAUDE.md section 5).
- Existing reload behaviour in Settings > Playlists and Diagnostics (B-entries in `docs/BEHAVIOUR-REGISTER.md`).
- UI strings: any new label is English in the dictionaries (CLAUDE.md section 4). No German text in code comments or on GitHub.

## Acceptance criteria

1. While a playlist reloads or updates, a progress indicator is visible on the home screen.
2. The indicator disappears when the load ends, and also after an error.
3. The indicator shows no progress when the load is not measurable; it shows an indeterminate state instead (TBD after analysis).
4. The indicator follows the same phase and progress as Settings > Playlists.
5. Nothing changes on the home screen when no playlist is loading.
6. Focus and D-pad navigation on the home screen work as before (checked on Fire TV or Android TV).
7. JVM tests cover the phase-to-progress mapping.

## Risks

- Home screen is a sensitive area for focus and recomposition. Mitigation: keep the change to one non-focusable element, and check focus on device.
- A progress indicator that updates too often can cost performance on weak devices. Mitigation: update only when the phase or the value changes.
- The reload state may not be visible to the home screen. Mitigation: read the existing state; add an accessor only if needed and mark it in the report.

## Documentation

- `docs/FEATURES.md`: mention the home screen indicator.
- `docs/BEHAVIOUR-REGISTER.md`: new entry for the home indicator with device test steps.
- `CHANGELOG.md`: user-facing entry under `## Unreleased`.
- `docs/DESIGN.md`: only if a new component is added (apply the `ui-system` skill).

## Test results

- not run (planning task; no code changed yet)
- Gradle, unit tests and device tests: not run. The assistant cannot run Gradle here (CLAUDE.md section 3).

## Status

`planned`
