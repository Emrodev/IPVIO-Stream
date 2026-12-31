# T-749b – Read ahead while "Who's watching?" is on screen

Step b of the plan "Home at once at every start" (`T-749-instant-home-PLAN.md`, which comes with step a). B-1162, TESTING T749b.
The step was first numbered T-742b / B-1155; `dev` gave those numbers to the Sports Hub plans, so the branch name and the first
commits still say T-742b.

The maintainer approved the plan, including the start-order change in `MainActivity.kt` and the read-ahead in `PlaylistStore.kt`, on 2026-12-31.

## Goal

With the profile question at the start (two or more profiles, a Kids profile counts, or the PIN question) nothing was read before
the choice, so Home showed the loading skeleton after it. Now the stored playlist and the home snapshot of the profile used last
are read while the question is on screen.

## Changes

- `MainActivity.kt`: the read-ahead thread starts with and without the question. The choice of the same profile waits for the
  playlist list (`PlaylistStore.savedUrl`) before the app content is composed, so "Add playlist" cannot open (the T-285a bug).
- `Store.kt`: `AppSettings.storedMergeSeasons` reads only "Combine seasons"; `AppSettings.init` stays skipped with the question.
  `PlaylistMode.withMode` takes the value as a parameter.
- `PlaylistStore.kt`, `Mem.kt`: a memory warning while the question is open drops what was read ahead, also a read that is still
  running.
- `StartupLogic.kt`: the rules as pure logic (`readAhead`, `mergeSeasons`, `ReadAheadGate`).

## Differences from the plan

- A process that lived on after Back still has its list in memory. It reads nothing ahead, so the question does not take more
  memory than the choice.
- `PlaylistStore` and `AppSettings` are now first touched on the main thread before the thread starts, so their screen state is
  not created on the other thread while the question is drawn (the crash seen in T-285c).

## Not changed

The question, its default and its PIN rules; another profile restarts the app; preference names and keys; stored files; UI strings.
The start without the question reads as before.

## Acceptance criteria

1. With the question, choosing the profile used last after 2 s: Home rows at most 0.5 s after OK, no skeleton.
2. Choosing another profile: its own rows, never a row of the profile before.
3. A very fast choice never opens "Add playlist" when a playlist is saved.
4. Parental control, private categories and the content choice hide the same titles as before.

## Risks

- Compose state created on the read-ahead thread while the question is drawn: test with 25 cold starts.
- More memory while the question is open: the same amount as after the choice; dropped on a memory warning.

## Device test steps (not done)

Two profiles with different history, one playlist, start page Home. Open Home once per profile and wait 15 s first.

1. Force-stop, start, wait 2 s on "Who's watching?", choose the profile used last: its Home rows at once, no skeleton.
2. Force-stop, start, press OK on the profile used last as fast as possible (10 times): never "Add playlist", no crash.
3. Force-stop, start, choose the other profile: the app restarts, only its own rows.
4. PIN at start on: the PIN pad shows no title; after the PIN the Home rows at once. Back from the PIN pad: still nothing shown.
5. Kids profile used last: start and choose it: its screen as before, no crash.
6. Leave the app with the Home key while the question is open, return, choose the profile: the app loads normally;
   Settings > Diagnostics > Log has "Start: memory warning at the profile question, read-ahead dropped".
7. 25 cold starts with the question, choosing at different times: no crash.
8. One profile (no question): the start behaves as before.

## Test results

Run on 2026-12-31: `testDebugUnitTest` 5,313 tests, 0 failed, 3 skipped (`StartupLogicTest` 38 of them); behaviour-check, ui-check, focus-check, untranslated-check, protected-check and english-check clean. No APK built, Android Lint not run.

## Status

Implemented; **not device tested**.
