# T-322 – Sports Hub: the Overview appears faster (PLAN, awaiting approval)

Status: **step 0 done in code (not device tested); steps 1 to 5 not started.** Base: `claude/t-321b-bars` (T-321b). Not measured on a device: every
cause below is read from the code; how much each one costs on the stick is **unverified** (step 0 measures it).

## Goal

Opening the Sports Hub shows the Overview (featured game, "Your games today", live, coming up, results) within about
one second when data is available, instead of a long "Loading games" wait. Same games, same channel hits, same order
once everything has loaded. No change to stored user data, matching rules or the player.

## Analysis: what happens between "open hub" and "Overview visible"

Read path: `SportHub` (`SportHub.kt` ~l.151) → `SportFeed.State` → `HubOverview` (`produceState` →
`buildOverview` on `Dispatchers.Default`) → `HubOverviewBody`. Until `buildOverview` returns, the screen shows
"Loading games" (`m == null`, `SportHub.kt` ~l.327).

| # | Cause | Where | Effect |
|---|---|---|---|
| C1 | **The Overview waits for channel matching.** `buildOverview` calls `hub.chans(g)` (synchronous `SportWatch.resolve`) for every live game, the first 30 upcoming games and the featured candidates. Off the UI thread `resolve` calls `sportOffMain`, which **waits for the full sports channel filter** (`isSportChannel`, two regexes per channel, 56,590 live channels on the maintainer's list) and then `SportData.channelsFor` per game (scan of all sports channels). Nothing is shown before all of this is done. | `SportHub.kt` `buildOverview`, `SportWatch.kt` `resolve`/`sportOffMain`, `SportData.kt` `channelsFor` | Most likely the main delay on big playlists. |
| C2 | **The sports channel filter starts late.** The only warm-up (`SportWatch.prewarm`) runs 2.5 s after Home and only after `LiveGenre.split` and `LiveBundleLogic.bundle` of all channels in the same job. Opening the hub before that means the overview starts the filter itself. | `HomeScreen.kt` ~l.545 | Adds the full filter time to the first opening. |
| C3 | **One overview rebuild per league answer, not cancellable.** The feed sets a new `value` for each league (about 22 default leagues, more if switched on). Each new `feed.games` restarts `produceState`; the old `withContext(Default)` block is CPU-only without cancellation points, so it runs to the end anyway. Up to ~22 builds compete for 4 slow cores during the first seconds. | `SportHub.kt` feed `produceState`, `HubOverview` | CPU contention; the first visible model comes later. |
| C4 | **No data after a cold app start.** `SportData.peek` reads an in-memory cache only. After the app restarts the hub always waits for the network (8 s connect / 12 s read timeout per league). | `SportData.kt` `load`/`peek` | Every first opening of the day/session waits for ESPN. |
| C5 | **The filter repeats the regex per channel although groups repeat.** `isSportChannel` runs `CHANNEL` on `i.group` for every item; a playlist has a few hundred to a few thousand distinct groups. | `SportLogic.kt` l.26 | Part of the filter time in C1/C2 (regex per group could run once). |
| C6 | The TV-guide sports slot scan (`SportLogic.collect` over all live channels) starts at the same time on `Default`. | `SportHub.kt` ~l.178 | Competes for CPU with C1/C3; not on the overview's path itself. |

Not a cause: OkHttp (one shared client, synchronous calls on IO, all leagues in parallel), JSON parsing (small answers).

## Plan (steps in order of benefit and risk; each step is its own commit, one PR into `dev`)

### Step 0 – measure (no behaviour change)
- Debug-only timing log lines (`Log.d`, tag `SportPerf`, only in debug/test builds): hub opened, first peek result,
  first league answer, all leagues answered, sports channel filter start/end and count, each `buildOverview` duration
  and the number of `resolve` calls, first model shown.
- The maintainer opens the hub on the stick (cold app start, and second opening) and sends the log lines.
- Purpose: confirm C1/C2 as the main cost before touching behaviour. Files: `SportHub.kt`, `SportWatch.kt`.

### Step 1 – Overview first, channel hints second (fixes C1, largest gain)
- Split `buildOverview` into two passes:
  1. **Fast model** without any channel match: games, live, coming up, results, counts, "Your games today",
     leagues, featured game chosen by the existing order *without* the channel condition. Shown at once.
  2. **Channel pass** in the background: `withCh`, `liveMine` and the channel-preferring featured choice, only when
     `SportWatch.readySportChannels(live)` is ready (no waiting on the lock); re-run when `SportWatch.sportReady`
     or `SportWatch.hitsReady` changes.
- Rows already show their play icon through `chansShown` (T-279), so they fill in the same way as on other tabs.
- **Visible change (needs approval, section 6):** for a moment the featured game may be one without a channel and the
  "Live on your channels" part may fill in a moment later. Option 1b to avoid a jump: keep the fast featured game for
  the session unless it ends, and only use the channel pass for the next build. Recommendation: **1b** (calmer screen).
- Logic into a new pure `SportOverviewLogic.kt` (featured order, sections) with a JVM test; `SportHub.kt` calls it.

### Step 2 – start the sports channel filter early and on its own (fixes C2)
- Run `SportWatch.prewarm(live)` in its own background job right after the live list is ready (no 2.5 s wait, not
  behind genre split and bundling), at low priority (`BgWork.io`-style dispatcher) so Home stays smooth.
- Also start it when the hub opens if it has not run (already happens through `sportChannels` on the UI thread).
- Risk: CPU on Home start on weak sticks. Mitigation: low priority; measure with step 0 logs and the T-320 sweep.

### Step 3 – fewer, cancellable overview builds (fixes C3)
- Feed: publish the first wave once when the cached/peeked games are in and then at most every ~400 ms
  (conflate league answers), instead of once per league.
- `buildOverview`: `ensureActive()` between sections so a stale build stops when a newer one starts.
- Test: pure throttle helper in `SportOverviewLogic.kt` with a JVM test.

### Step 4 – faster sports channel filter (fixes C5)
- In `SportLogic.isSportChannel`, remember the group result per distinct group string for one pass
  (`HashMap<String, Boolean>` local to the filter, so no global state). Title check unchanged. Same result, same order.
- JVM test: same output as the old filter on a mixed list (extends `SportBackgroundTest`).

### Step 5 – last games on disk (fixes C4) – **needs approval: new cache file**
- Store the last successful ESPN answer per league and day as a file under `cacheDir/sport_feed/` (cache dir, not in
  the backup, not a SharedPreferences key, no existing format changes). `peek` falls back to it after a cold start, so
  the overview shows today's last known games at once and the network refresh replaces them as today.
- Only today's key is read; files older than 2 days are deleted. If the file is damaged it is ignored.
- Visible change: after a cold start scores can be a few seconds old until the refresh arrives (same as today's warm
  reopen). Optional small "updating" hint — recommendation: no new text (would need translations).
- Alternative if a new file is not wanted: skip step 5; steps 1 to 4 still help every opening after the first league answer.

### Not planned (unless step 0 shows it matters)
- An index for `channelsFor` (team key → channels) instead of scanning all sports channels per game.
- Fewer ESPN requests (one request for several leagues is not offered by the scoreboard API; **unverified**).
- Moving the guide slot scan (C6) later.

## Affected files

`SportHub.kt` (feed, `buildOverview`, `HubOverview`), new `SportOverviewLogic.kt`, `SportWatch.kt` (prewarm entry,
debug timings), `HomeScreen.kt` (prewarm job), `SportLogic.kt` (group cache), `SportData.kt` (step 5 only),
tests `SportOverviewLogicTest.kt`, `SportBackgroundTest.kt`. Docs: `BEHAVIOUR-REGISTER.md` (new entry; check B-017,
B-040, B-252, B-286, B-366, B-367), `TESTING.md`, `CHANGELOG.md`, `ARCHITECTURE.md` (step 5: new cache file), `WORK_STATE.md`.

Protected areas: no SharedPreferences key, backup key, manifest component or player code changes. `PlayerScreen.kt`
untouched. Channel matching rules (`SportMatchLogic`, `matchesAt`, `channelsFor`) unchanged.

## Acceptance criteria

1. With cached games (second opening, or step 5 after a cold start) the Overview is visible in < 1 s (step 0 log).
2. The Overview never waits for the sports channel filter (no `sportOffMain` call on its first build).
3. After everything has loaded: same games, same channel hits, same featured choice rules as before.
4. No ANR or stutter on Home with the 220k playlist (B-252, B-286 steps).
5. JVM tests for `SportOverviewLogic` and the filter equality pass.

## Risks

- Featured game or "Live on your channels" changes a moment after opening (step 1; reduced by option 1b).
- Earlier prewarm costs CPU during Home start (step 2).
- Old scores for a few seconds after a cold start (step 5).
- None of this can be measured here: device timings come from the maintainer (step 0 and after each step).

## Decisions needed from the maintainer

- D1: Approve steps 0 to 4? (recommended)
- D2: Step 1 variant: 1b (featured game stays) or 1a (featured game may switch to one with a channel).
- D3: Step 5 (new cache file under `cacheDir`): yes / no.
- D4: One PR with step commits, or one PR per step (recommended: step 0 alone first, then 1 to 4, then 5).

## Decisions recorded (maintainer, 17 Dec 2026)

- Step 0 approved and built first. The maintainer works on the hub UI (T-321 chain) at the same time, on another branch.
- Order agreed in chat: steps 2 and 4 can run in parallel with the UI work (no Overview code); steps 1 and 3 change
  `buildOverview`/`HubOverview` and wait until T-321d (Overview redo) is in `dev`.
- D2, D3 and D4 still open.

## Step 0 – result in code

- New `SportPerfLogic.kt` (pure: line format, time since start, slowest league) and `SportPerf.kt` (test builds only,
  `TestBuildLogic.allowed`; logcat tag `SportPerf` and Settings > Diagnostics through `Diag.note`).
- Hooks: `SportHub.kt` (feed start, each league's first answer, guide slot scan, each Overview build with the channel
  match time and count, first model shown; `HubOverviewModel` got two measurement fields `checked`, `chMs` with defaults),
  `SportWatch.kt` (`filterSport` duration and counts). No behaviour change in any build.
- Lines per opening: `feed`, `first-league`, `all-leagues`, `build#1..30`, `shown`, `sport-filter` (once per live list),
  `guide-slots` (once per 30 minutes). Example: `SportPerf build#3 +2140ms ms=1810 games=48 checked=31 chMs=1760 sportCh=false`
  would mean that build 3 spent almost all its time on channel matching while the sports channels were not ready (C1).
- How to read them: `shown` minus `first-league` is the time lost after data was there (C1, C3); `sport-filter ms` is C2/C5;
  `first-league` itself is the network (C4).
- Checks: `SportPerfLogicTest` 5/5 (kotlinc 2.0.21, JUnit 4.13.2); behaviour-check 1091/0 missing; ui-check 0 over
  baseline; focus-check 0; untranslated-check 0; english-check and protected-check (base HEAD) clean. Not run: Gradle, device.
- Register B-368, TESTING T187, CHANGELOG line.
- Maintainer test: B-368 steps 1 to 4, then send the `SportPerf` lines of both openings (cold and warm).
- Device script (added the same day): `tools/device-test/t322-sport-perf.cmd` (`.ps1`): starts `build.yml` on the branch
  (workflow_dispatch) and waits, installs the debug APK with `adb install -r` (playlist kept; when the test app is missing
  or signed differently it calls `weak1-autotest.ps1 -Quick` to add the playlist), cold start + `-HomeSeconds` wait, opens
  the hub with the new test-build extra `autotest_sport` (`AutoTest.keyTestExtras` -> `AppNav.testSportSignal` -> App
  effect in `MainActivity.kt`, same as choosing the menu entry), reads `SportPerf` from logcat until `shown`, then two warm
  openings; writes `t322-sport-perf-<date>-<HHmm>/SUMMARY-sport.txt`; `-Push` copies it to `docs/quality/` and pushes.
  Checks: PowerShell 7.4 parse 0 errors, dry run with stand-in adb and gh (summary rows correct, padded logcat tag handled);
  `AutoLogLogicTest` 20/20. Not run on Windows or the stick.
