# T-111 – Start crash: Compose snapshot state created on the "list-preread" thread

## Goal

The app must not crash at start with
`IllegalStateException: Reading a state that was created after the snapshot was taken or in a snapshot that has not yet been applied`
in `PlaylistStore.getActive` (called from `PlaylistStore.savedUrl` and `MainActivity.AppContent`). Seen on the Android 7.1 TV
emulator with 1 core, T-110 loop round 1, 13:14:53 (`docs/tasks/T-110-device-autotest.md` on `feature/T-108-playlist-database`).
The same code is on `dev`. The read-ahead of the stored list at start (T-047) must stay as fast as before.

### Cause (from the code)

- `MainActivity.onCreate` starts the thread "list-preread" (`PlaylistStore.preread`). Nothing on the main thread touches
  `PlaylistStore` before that, so the Kotlin `object PlaylistStore` is initialised on that thread. Its initialiser creates
  the snapshot state (`active` = `mutableIntStateOf`, `lists` = `mutableStateListOf`, and about 30 more).
- A state object created outside any snapshot gets a single record with the id of the open global snapshot. A snapshot that
  was taken before that (the composition snapshot of the first frame) has no record it may read, and the read throws.
- Race: `AppContent` (first composition, inside its snapshot) calls `PlaylistStore.savedUrl`. If the preread thread is
  running the object's initialiser at that moment, the main thread waits for the class initialisation and then reads
  `active`, whose record is newer than the composition snapshot. A single core makes this order likely.
- The same thread is also the first to touch `HostFailover` (`healthVersion`, via `initHealth`), `PlaylistMode`
  (`version`, via `withMode`), `Mem` (`trimTick`, via the read guard) and possibly `Diag` (only when the saved list cannot
  be decrypted). They have the same race. `LangFilter`, `TlsFallback` and `General` are initialised on the main thread
  earlier in `onCreate`.

## Changes

- `app/src/main/java/com/ipvio/stream/PlaylistStore.kt`: new `initStatesOnMain()` that reads one state of `PlaylistStore`,
  `HostFailover`, `PlaylistMode`, `Mem` and `Diag`, so their initialisers (and their snapshot state) run on the calling
  thread. The store's HTTP client becomes `by lazy`, so the initialiser no longer builds an OkHttp client (and `Net.base`)
  on the main thread; the client is the same, built at its first use.
- `app/src/main/java/com/ipvio/stream/MainActivity.kt`: call `PlaylistStore.initStatesOnMain()` in `onCreate` right before
  the "list-preread" thread starts.
- No `*Logic.kt` change: nothing moves into pure logic, so no JVM test; device steps instead (below).

## Not changed

- SharedPreferences names and keys (`ipvio_playlists` keys `lists_enc`, `lists`, `active`, `multi`, `pending_enc`, health key).
- Stored file names and cache formats (`pl_<key>.bin`), backup JSON keys.
- Manifest components, phone-remote routes, UI strings.
- Playlist loading, parsing and the preread logic itself (`preread`, `takePreread`, `ensure`).

## Acceptance criteria

1. `PlaylistStore`, `HostFailover`, `PlaylistMode`, `Mem` and `Diag` are initialised on the main thread before the
   "list-preread" thread starts (code check).
2. The preread thread still starts in `onCreate` at the same place; `ensure` (decrypting the saved list) still runs on it.
3. The store's HTTP client is not built on the main thread at start.
4. 20 cold starts on the Android 7.1 TV emulator with 1 core and a stored playlist: no crash, list shown.
5. Behaviour check: 0 markers missing.

## Risks

- Low. The objects are initialised a few milliseconds earlier on the main thread (state objects, maps, a regex, two
  coroutine scopes; no I/O). Their initialisers do not depend on anything set later in `onCreate`.
- `client` by lazy: first use pays the build cost (as any other first use); `lazy` is thread safe.
- Other objects with snapshot state that a future change lets the preread thread touch first would bring the race back.
  The KDoc of `initStatesOnMain` says so.

## Documentation

- `CHANGELOG.md` (Unreleased, Fixed).
- This task file; `docs/tasks/WORK_STATE.md`.

## Test results

- Behaviour check (`.claude/scripts/behaviour-check.sh`): run, 92 markers, 0 missing. No register entry covers the start
  read-ahead; no entry's device steps were touched, so none were run. No new entry: this is a crash fix, no new behaviour.
- Syntax check of `PlaylistStore.kt` and `MainActivity.kt` (Kotlin 2.0.21 compiler of the Gradle installation, without
  Android, Compose and OkHttp jars): no syntax error. Type errors reported on the changed lines come only from the missing
  jars (state delegates and `okhttp3` unresolved); not a type check.
- JVM tests: none (no logic moved)
- Gradle build / CI: not run
- Device test: not run

## Device test steps (maintainer)

1. Build the test APK, install on the Android 7.1 TV emulator with 1 core; add a playlist, wait until it is loaded.
2. Force-stop the app and start it again, 20 times (`adb shell am force-stop com.ipvio.stream.test` then launch). Expected:
   no crash; the list is shown as fast as before (log line of the stored-list read).
3. Repeat step 2 on a Fire TV or Android TV device.
4. With the profile picker on (several profiles): start, pick a profile. Expected: no crash, list loads.
5. Settings > Diagnostics: server health of the playlist still shown.

## Status

implemented on `feature/T-111-start-snapshot-crash` (from `dev` c5707f3); not built, not device tested; no merge without the maintainer.
