# Full performance test (T-485)

Two parts, started from the Windows PC. Nobody has to press a key. They can run at the same time.

| Part | Start | What it answers | Time (estimate, not measured) |
|---|---|---|---|
| Stick | `tools\device-test\t485-stick.cmd -StickIp <stick-ip>` | Does the app stutter on the Fire TV stick, with "Automatic" and with "Weak device"? | 75 to 90 min |
| Weak emulator | `tools\device-test\t485-emulator.cmd` | Does the app crash or run out of memory on a device with 1 GB RAM? | 35 to 50 min |

The stick address is needed only the first time (kept in `%USERPROFILE%\.ipvio-stick-ip`, not in the repository).

## Before the start
- TV and stick on, ADB debugging on, remote not used while the test runs. PC on mains power; the script keeps Windows awake.
- `gh` logged in, playlist address in `%USERPROFILE%\.ipvio-autotest-url` (one line, never printed).
- The CI run of the newest `dev` commit must be green. The script waits for a running build and stops when it failed.
- Emulator: Android Studio with the emulator installed and no emulator running. An existing AVD `weak1` (or one whose name starts with `weak`) is used and set to 1 GB RAM; without one the script creates it.
- Only the test app `com.ipvio.stream.test` is used. **Its data is cleared.** The normal app stays as it is.

## Only the pages
`t485-stick.cmd -PagesOnly` measures Home, the pages of the side menu and a detail page in the test app as it is on the stick, about 10 to 15 minutes (estimate). It installs and clears nothing and needs no `gh`. The test app must be the bench build with a playlist, as the whole test leaves it.

## Starting it from Claude Code
Each `.cmd` opens a window of its own and returns at once, so no command time limit ends the test. Read `%USERPROFILE%\ipvio-perf\latest-stick.txt` and `latest-emulator.txt`: `state: finished` means done, `summary:` is the result file.

## What runs
- **Stick, pass `normal`:** three cold starts with arrow keys right away, Home, every page of the side menu, a detail page, six channel starts, channel list and TV guide in the player, channel changes, 15 minutes of one channel (`-PlayMinutes`).
- **Stick, pass `weak-setting`:** the same with Settings > General > "Device performance" on "Weak device", two starts, without the 15 minutes. Afterwards the setting is "Automatic" again.
- **Emulator:** two starts, Home, the pages and a detail page. No playback, so it takes no provider connection from the stick.

## Reading the result
- `PASS` for a key test: 95 % of the frames within the target (50 ms right after the start, 33 ms later) and no frame of 200 ms or more. Start targets: first frame 2.0 s, Home rows 3.0 s (T-318).
- `Long playback` uses the app's own line (T-379d): `rebuffer` points to network, provider or buffer, `dropped` to a device that is too slow.
- `NOT MEASURED` is never a pass. Every step has a picture in the result folder; look there first.
- Page not reached: `run.log` has a line `menu: <page>, try <n>: <steps> down from <page> -> <page that opened>` for every try, and from the second try on a picture `*-menu-*.png` of the menu before OK.
- Emulator gone: the summary says whether the emulator program ended or only Android in it stopped answering.
- `INFO` has no target.

## Limits
- "Weak device" on the stick does not replace a device with 1 GB RAM. The emulator has 1 GB RAM but the PC's processor and graphics, so its frame times say nothing about stutter on a real weak device. Only a real 1 GB box answers that.
- The test app has no TMDB key, so pages show the provider's pictures only.
- Search, Downloads, Discover, movie playback and the feel of the motion are not covered.
- The result folder has pictures with channel names: do not commit it. For `docs/quality/` copy only `SUMMARY.txt`.
