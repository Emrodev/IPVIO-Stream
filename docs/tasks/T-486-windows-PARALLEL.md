# T-486 Windows app: work packages side by side

Read first: `CLAUDE.md`, the plan `T-486-windows-app-PLAN.md`, ADR 0013. The plan is approved, including D1 to D5.

## Packages

| Package | Branch | Owns (only this package edits it) |
|---|---|---|
| **W0** player proof, native libraries, `MediampEngine` | `claude/t-486-w0-player` | `tools/windows-player-proof/`, `tools/windows-native/`, `desktop/src/main/kotlin/com/ipvio/stream/desktop/player/engine/`, `.github/workflows/windows-player-proof.yml` |
| **W1** module, compatibility layer, app start | `claude/t-486-w1-module` | `settings.gradle.kts`, `gradle/`, `desktop/build.gradle.kts`, `desktop/src/main/kotlin/android/`, `.../androidx/`, `.../coil/`, `desktop/src/main/kotlin/com/ipvio/stream/desktop/Main.kt`, `.../desktop/platform/`, `.github/workflows/windows-desktop.yml` |
| **W2** playback | `claude/t-486-w2-playback` | `desktop/src/main/kotlin/com/ipvio/stream/desktop/player/` except `engine/` |
| **W3 + W4** window, keyboard, mouse, installer | `claude/t-486-w3-window` | `desktop/src/main/kotlin/com/ipvio/stream/desktop/window/`, `desktop/packaging/`, `.github/workflows/windows-installer.yml` |
| **W5a** phone remote, downloads, recording, sports alerts and reminders | `claude/t-486-w5a-extras` | `desktop/src/main/kotlin/com/ipvio/stream/desktop/remote/`, `.../desktop/download/`, `.../desktop/record/`, `.../desktop/alerts/`, and from W1 (finished) the entries of its files in `app-exclude.txt`, `app-extract.txt`, `platform/shared/`, `MenuEntries` |
| **W5b** timeshift, catch-up, multi view, dual view, subtitle search | `claude/t-486-w5b-player` | `desktop/src/main/kotlin/com/ipvio/stream/desktop/player/live/` (timeshift, catch-up), `.../player/multi/` (multi view, dual view), `.../player/subsearch/`. In W2's files only short calls into these folders, agreed with W2 |

All packages are finished (23 December 2026); the PC test of the maintainer is open.

Tests lie under the same package path in `desktop/src/test/kotlin/`. W5 (plan, section 7) starts when W1 and W2 are merged; the maintainer decided on 23 December 2026 that it does not wait for the PC test of W0,
which follows on 24 December. It is split into W5a (needs no player screen) and W5b.

## Meeting point

`claude/t-486-windows` is the shared branch, made from `dev`.

1. Work on your own branch, made from `claude/t-486-windows`. Push often.
2. When a step is finished and its checks are green, merge the shared branch into yours, check again, then push yours into the shared branch (fast-forward, no force). If the push is refused, fetch, merge and check again.
3. **W1 pushes a module skeleton that compiles first**, before the compatibility layer. W2 and W3 start with pure Kotlin and tests, and move onto the skeleton when it is there.
4. No pull request and no push into `dev` or `main`. The maintainer decides that after W0.

## Contract

- Player code talks to mpv only through `MpvEngine` (`desktop/src/main/kotlin/com/ipvio/stream/desktop/player/MpvEngine.kt`). W0 implements it, W2 uses it and tests with a fake. A change of the interface: small, in its own commit, pushed to the shared branch at once.
- Rules go into pure Kotlin objects without Compose, mpv or `android.*` imports, so JVM tests cover them.
- Versions: Kotlin 2.5.0, Compose Multiplatform 1.13.0, MediaMP 0.6.0, JDK 21.

## Rules for everybody

- **`app/` stays as it is.** The redesign goes on in other branches at the same time. If shared code cannot work on the desktop, first try the compatibility layer or a desktop version of the file. If a change in `app/` cannot be avoided: smallest possible, no behaviour change, own commit, listed in your report. Never `PlayerScreen.kt`.
- `CHANGELOG.md`, `WORK_STATE.md`, the plan and this file are not edited by the packages. Each package writes `docs/tasks/T-486-W<n>.md`: done, checks with results, open, next step.
- `THIRD_PARTY_NOTICES.md`: each package adds only its own section.
- A port from VesperTV names the project, its copyright, licence and source file in the header. No VesperTV name, logo, icon or server.
- Workflows run on pushes to `claude/t-486-*` branches with a path filter and on `workflow_dispatch`, read-only token, actions pinned to commit SHAs. No release, no publishing, no secrets.
- Everything in the repository is in English. No playlist addresses, logins or keys in code, tests, logs or reports. Tests use public sample streams or generated files.
- Say what ran and what did not. A green build on a Windows runner is not a test on a real PC.

## Only the maintainer can do

- W0 go or no go on a real PC: smooth picture, controls above it, 1080i deinterlaced, DVB subtitles, memory over 50 channel changes, no process left behind.
- Try the app with a real playlist.
- Merge into `dev`, release.
