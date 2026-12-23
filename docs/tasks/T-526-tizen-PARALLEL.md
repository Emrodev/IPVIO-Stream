# T-526 Samsung TV app: work packages side by side

Read first: `CLAUDE.md`, the plan `T-526-tizen-app-PLAN.md`, ADR 0014.

## Packages

All paths under `tizen/`; Kotlin sources in `src/jsMain/kotlin/com/ipvio/stream/tizen/`, tests under the same package path in `src/jsTest/kotlin/`.

| Package | Branch | Owns (only this package edits it) |
|---|---|---|
| **Z0** AVPlay, service, package, test app, workflow | `claude/t-526-z0-platform` | `player/engine/`, `service/`, `package/`, `proof/`, `.github/workflows/tizen.yml` |
| **Z1** Gradle build, shared files, storage, network, app state, focus, components, shell | `claude/t-526-z1-base` | build files, shared list, `core/`, `ui/kit/`, `ui/shell/`, `Main.kt` |
| **Z2** playlists, guide, catalogue | `claude/t-526-z2-sources` | `source/` |
| **Z3** player screen | `claude/t-526-z3-player` | `player/` except `engine/` |
| **Z4** screens | `claude/t-526-z4-screens` | `ui/screens/` |
| **Z5** TMDB, Sports Hub, phone login | `claude/t-526-z5-extras` | set when it starts, after the first merged version |

## Meeting point

`claude/t-526-tizen` is the shared branch, made from `dev` (232e44e1).

1. Work on your own branch, made from the shared branch. Push often.
2. When a step is finished and its checks are green: merge the shared branch into yours, check again, push yours into the shared branch (fast-forward, no force). If refused: fetch, merge, check again.
3. **Z1 pushes a build that compiles first**, with the interfaces below as empty versions. Z2 to Z4 start with pure Kotlin and tests and move onto it.
4. No pull request, no push into `dev`, `main` or `claude/t-486-*`. The maintainer decides after a test on a TV.

## Contract (Z1 writes the files first; a change is small, in its own commit, pushed at once)

- `player/engine/TvPlayer`: open(url, headers, start position, live), play, pause, seek, stop, tracks, select track, picture area, events (ready, buffering, time, ended, error with HTTP status if known). Two versions: AVPlay (Z0) and browser video for tests. Z3 uses only the interface and a fake.
- `core/Http`: request with method, headers, body, timeout, cancel, text or stream of lines. Headers a page must not set (`User-Agent`, `Cookie`) go through the service of Z0.
- `core/Store`: settings under the names of the Android app; large lists in IndexedDB.
- `source/Catalog`: playlists, groups, channels, films, series, episodes, guide, archive; paged reads, never the whole list at once. Z4 and Z3 read only through it and get a fake with sample data first.
- `ui/kit`: focus by arrow keys, long lists that keep only visible rows, buttons, posters, rows, dialogs, on-screen keyboard; colours, sizes and corners of `docs/DESIGN.md`. Texts only through the dictionaries of the app.

## Rules for everybody

- **`app/` stays as it is.** Files are compiled from there or left out. If a file cannot be used: own version in `tizen/`, named in the report.
- Output must run in **Chromium 76** (Tizen 6.0). No library from the network at run time, no CDN; everything lies in the package. New libraries only if unavoidable, with licence, listed in the report.
- A TV has little memory and a slow processor: parse large files in pieces, no page with more than a few hundred elements.
- Text from playlists, guides and portals is untrusted: never put it into the page as HTML. No `eval`.
- Logins stay on the TV, never in logs, reports, tests or URLs of third parties.
- `CHANGELOG.md`, `WORK_STATE.md`, the plan and this file are not edited by the packages. Each writes `docs/tasks/T-526-Z<n>.md`: done, checks with results, open, next step.
- Workflows: only on `claude/t-526-*` branches with a path filter and on `workflow_dispatch`, read-only token, actions pinned to commit SHAs. No release, no secrets, no certificates or signing keys in the repository or in the workflow.
- Everything in the repository is in English. Test provider: `docs/testing/mock/` or generated files; no real playlists.
- Say what ran and what did not. Chromium with a stand-in for AVPlay is **not** a TV.

## Only the maintainer can do

- Install on a Samsung TV (developer mode, own Samsung account) and say whether live TV, films and sound work.
- Try a real playlist, the merge into `dev`, a release, the Samsung store.
