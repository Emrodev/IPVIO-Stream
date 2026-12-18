# T-342b Steps b1 and b2: timing of a channel open, player construction in one function

- **Status:** done in code, **not built (Gradle), not device tested**. Part of `docs/tasks/T-342-speed-programme.md` (plan "T-342b"). The maintainer approved exactly b1 and b2; b3 to b5 are not started and each needs its own approval.
- Branch `claude/t342b-player-timing`, based on `claude/zen-cerf-oymdgm` (pull request #413, T-342a). Register B-392, B-393; TESTING T210.

## Goal
- **b1:** measure where the time of a channel open goes (OK pressed, player built, address resolved, first load, first media, first picture) in test builds, so that b3 is decided by numbers.
- **b2:** move the construction of the main player out of `PlayerScreen` into `PlayerBuild.kt` (`buildMainPlayer`), unchanged, so that a later step can build the same player for another screen.

## Files
| File | Change |
|---|---|
| `ChannelOpenPerfLogic.kt` (new) | Pure rules: stage order, `Trace` (marks, summary line), source name from the tab number, numbers read back. No Android imports |
| `ChannelOpenPerf.kt` (new) | Android side, test builds only (`TestBuildLogic.allowed(BuildConfig.DEBUG, BuildConfig.BUILD_TYPE)`, the gate of `StartPerf`): `begin`, `mark`, `watch(player)` with an `AnalyticsListener.onLoadCompleted` and a `Player.Listener.onRenderedFirstFrame` |
| `MainActivity.kt` | one line in `start()`: `ChannelOpenPerf.begin(NavState.tab)` for live items, before the Home preview is stopped |
| `PlayerScreen.kt` (protected) | b1: `ChannelOpenPerf.watch/mark(BUILT)` in the `remember` that builds the player, `mark(RESOLVED)` after `resolvedUrl = playUrl`. b2: the old player block replaced by `val built = remember { buildMainPlayer(ctx)... }` and three `val`s. Nothing else |
| `PlayerBuild.kt` (new) | `BuiltPlayer(player, loadControl, tsSplice)` and `buildMainPlayer(ctx)`: the old code, same calls, same order, same comments |
| `ChannelOpenPerfLogicTest.kt` (new) | 7 JVM tests |
| `tools/device-test/t342b-channel-open.ps1/.cmd` (new) | about 10 opens from Home and 10 from Live TV by key events, `SUMMARY.txt` with medians per step |
| docs | three older register markers (HTTP wrapper, `NonIdrHlsMediaSourceFactory(`, `TsSpliceExtractor.Factory(...)`) now point to `PlayerBuild.kt`, the code is the same; register B-392, B-393; `TESTING.md` T210; `CHANGELOG.md`; `WORK_STATE.md` (67); status line in `T-342-speed-programme.md` |

## Decisions
- **One line per open, written at the first picture.** An open that never shows a picture writes nothing (a line with `total=-` would need a timer; not worth it for a measurement). The script counts those as "no line".
- **Stages:** `ok` (`MainActivity.start`, live items only), `built` (after `buildMainPlayer`), `resolved` (after the Stalker resolve or, for a direct address, at once), `load` (first `onLoadCompleted` of any kind: for HLS the playlist, so the provider's first answer), `media` (first completed media load: first segment), `frame` (`onRenderedFirstFrame`). Each value in the line is the time since the last stage seen, so the sum is `total`.
- **Only opens that start in `MainActivity.start` are timed.** A zap inside the player screen has no OK mark and writes no line (marks without an open are dropped).
- **Source:** `NavState.tab` at the OK press: `home` (0), `live` (3), else `tab<N>`. Opens from the Home preview or from a Home row both count as `home`.
- **Where the time shows up:** `ok` to `built` includes the stop of the Home preview and the compose of the player screen; `built` to `resolved` is the effect start (and the portal call for Stalker); `resolved` to `load` is the provider's first answer plus the player's own start; `load` to `media` the segment fetch; `media` to `frame` buffer and decoder start.
- **Gate:** same gate as `StartPerf`. In the release build `begin`, `mark` and `watch` return first thing; no listener is added, nothing is logged.
- **b2 is a pure move.** In the old code `loadControl` and `tsSplice` were two `remember`s before the player's `remember`; now one `remember` builds all three in the same order. The `OptIn(UnstableApi)` on `buildMainPlayer` is only the compile hint (`FrameRateProbe` does the same); the app's lint already disables `UnsafeOptInUsageError`.
- Imports in `PlayerScreen.kt` that the moved block used (`DefaultHttpDataSource`, `DefaultDataSource`, `DefaultMediaSourceFactory`) stay: they may still be used further down; removing unused imports is not part of this task.

## Risks
- `PlayerScreen.kt` is protected. The move is mechanical, but it was **not compiled with Gradle**; CI is the check. Look at the diff of `PlayerScreen.kt` first (one block out, five lines in).
- `AnalyticsListener` and `LoadEventInfo`/`MediaLoadData` are Media3 `@UnstableApi`; `watch` has the opt-in. If the Media3 version in use has other parameter types for `onLoadCompleted` the compile fails in `ChannelOpenPerf.kt` only (unverified: the project uses Media3 1.x, signature `(EventTime, LoadEventInfo, MediaLoadData)`).
- The timing listener is added to every main player in test builds; it only reads events.
- The script's key paths are guesses (see the header of the script); the first run may need `-HomeKeys` / `-LiveTvKeys` changed. Not run by the author.

## Test results
- JVM (kotlinc 2.0.21 + JUnit 4.13.2): `ChannelOpenPerfLogicTest` 7/7.
- `behaviour-check.sh`, `ui-check.sh`, `english-check.sh origin/dev`, `protected-check.sh origin/dev`, `focus-check.py`: see `WORK_STATE.md` (67).
- **Not run:** Gradle (compile of `ChannelOpenPerf.kt`, `PlayerBuild.kt`, `PlayerScreen.kt`, `MainActivity.kt`), CI, device, the PowerShell script.

## Test steps (maintainer)
**Part A (b1, B-392):**
1. Install the **bench** APK of the CI run of this pull request (artifact `ipvio-stream-bench`) over the debug test app of the same run (playlist stays). Optional: Settings, Home live preview on, write it down.
2. Run `tools\device-test\t342b-channel-open.cmd` (optional `-StickIp <ip>`, `-Opens 10`, `-Note "preview off"`). Do not touch the remote. About 5 to 8 minutes.
3. Send `t342b-channel-open-<date>-<time>\SUMMARY.txt` (plus `phase-home.png` and `phase-live.png` if many opens say "no line").
4. By hand instead: `adb shell setprop log.tag.StartPerf D`, `adb logcat -c`, open a live channel, `adb logcat -d -s StartPerf:D` shows one `channel-open` line.
5. Release build (store APK or the CI release APK): `adb logcat -d -s StartPerf:D` shows nothing after a channel open.

**Part B (b2, B-393), device, by hand (any build):**
1. Open a live channel from Home and from Live TV: picture and sound as before; Back; open another.
2. Open a movie and an episode; resume position works; subtitles and audio language as before.
3. Live channel with live buffer on (rewind works), start a recording and watch it.
4. Settings > Player "automatic frame rate" on: a 50 fps channel switches the TV mode (as before); off: no switch.
5. A Stalker portal channel opens.
