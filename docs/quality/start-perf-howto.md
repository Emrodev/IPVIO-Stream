# Start timing with the bench build (T-339)

Test builds only (debug and bench, `TestBuildLogic.allowed`). The build for users writes nothing.

## Why bench
The debug APK is debuggable, not R8-optimized and does not use the baseline profile. Its start time (cold start 6.5 s, Home rows 9.6 s on the Fire TV stick AFTKM) is not the time users see. The `bench` build type is optimized like the release (signed with the debug key, test app ID `com.ipvio.stream.test`); CI uploads it as the artifact `ipvio-stream-bench`.

## Steps
1. Install the debug APK of a CI run once and add the playlist (as before). Then `adb install -r` the **bench** APK of the **same run**; the playlist stays (same signing key).
2. Run `tools\device-test\t339-start-perf.cmd` (optional `-StickIp <ip>`, `-Runs 3`). It force-stops the app, clears logcat, starts it cold with `am start -W`, waits 45 s and reads logcat with tag `StartPerf`.
3. Send `t339-start-perf-<date>-<time>\SUMMARY.txt` (it ends with the median of the runs).
4. Without the script: `adb logcat -c`, start the app, then `adb logcat -d -s StartPerf:D`.

## Lines (tag `StartPerf`; `at=` is milliseconds after process start)
| Line | Meaning |
|---|---|
| `onCreate-begin` / `onCreate-end` | start and end of `MainActivity.onCreate` |
| `onCreate steps: sum=N slow: a=N b=N` | main-thread time per init step (steps of 3 ms or more are listed, the sum includes all) |
| `step <name> N ms` | one line per slow step. `PlaylistStore.savedUrl (wait)` is the time the main thread waits for the playlist list that the `list-preread` thread reads |
| `first-composition-start` / `first-composition-applied` | first composition of the app, and when its changes were applied |
| `appcontent-inits-begin` / `-end` | the `remember` block of `AppContent` (settings, history, library, ...) in the first composition |
| `first-frame-drawn` | first draw of the window (same moment as the existing `Start:` line in Diagnostics) |
| `stored-list-read` | the stored list read at start has ended (`StartGate.listRead`) |
| `home-rows-shown` | Home showed its first rows (`StartGate.homeShown`, milestone U1) |

Not measured here: the large picture time and the full list time. Use the existing `Start:` and `Speed` lines of Diagnostics (see `docs/quality/fire-tv-t318-compare-2026-12-17.md`).

## Reading
- Gap between `onCreate-end` and `first-frame-drawn` = composition, layout and first draw.
- `first-frame-drawn` to `home-rows-shown` = the time the screen waits for the snapshot or the list.
- The process start to `onCreate-begin` gap is the system and class loading before the app code (not under app control).
