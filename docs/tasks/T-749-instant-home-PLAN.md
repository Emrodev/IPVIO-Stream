# T-749 – Home at once at every start (plan)

Maintainer request, 2026-12-30: the loading skeleton shows for about 4 to 5 s after opening the app; it was faster before.
IDs: step a = T-749a / B-1161, b = T-749b / B-1162, c = T-749c / B-1163, d = T-749d / B-1164; TESTING T749a to T749d. Next free after
it: T-750, B-1165. (The plan was written as T-741; that number, B-1153 and TESTING T741 were taken on `dev` meanwhile by
"filter keeps loading", and T-742 to T-748, B-1154 to B-1160 by the Sports Hub plans.)

## Goal

1. Home shows its rows about 1 s after opening the app, in every normal setup, not only with one profile and one playlist.
2. No loading skeleton when the app was used before on this device.
3. The remote reacts without stutter while the whole list is still being read.

## Facts from the code and the logs (checked 2026-12-30, commit `54108577`)

**The fast start exists.** Home reads a small stored copy of its last rows (home snapshot, T-285c, B-289). Fire TV stick AFTKM,
61,632 titles, bench build, 17 Dec 2026: Home rows 1,094 to 1,322 ms after the app start (4 starts).

**It is skipped in these cases:**

| # | Case | Where | Effect |
|---|---|---|---|
| 1 | "Who's watching?" is shown at the start (two or more profiles, a Kids profile counts, on by default; or the PIN question at start) | `MainActivity.kt:88-92`: the read-ahead thread starts only when `!pick` | nothing is read until the choice, no snapshot after it |
| 2 | Several playlists shown at the same time | `HomeSnapshotLogic.writeAllowed`, `readHomeSnapshot` (`extraUrls`), `enterEarlyDb` | no snapshot, no early database; further playlists are read one after another |
| 3 | The start page is Live TV, Movies or Series | `HomeSnapshotLogic.use` needs `tab == 0` | skeleton until the whole list is there |
| 4 | A sublist is active, another language or content choice, no snapshot written yet | `readHomeSnapshot`, `writeHomeSnapshot` | as intended; not part of this plan |

**B-300 (Live TV early from the database) can never show**, from the code: on the Live TV tab `use()` is false, so the page works on
the empty list; `partial` is then false, `liveEarlyWanted` is false, and `showSkeleton` is true while the list is empty.
Its register entry was never device tested.

**After an update the app is slower until the system has compiled it.** Same stick: first frame 1,775 ms for the first start after
the install, 991 ms once compiled (`docs/quality/fire-tv-t318-2026-12-16.md`). When the system compiles is up to the device.
1.7 was released on 2026-12-30.

**The "app start to first titles" line is not the time the full Home appears.** It is written after the whole step (list, archive
details, guide start). In the run above it says 4,764 ms, while the line "Home (database)", which needs the full rows, comes about
1.8 to 3.1 s after the start (log times are whole seconds). So a start without the snapshot is expected at about 2 to 3 s on that
stick, not measured. **A skeleton of 4 to 5 s is therefore not fully explained yet;** step a below settles it.

## Steps

Each step is its own commit and can be released on its own. Order: a, b, c, d, e. Step a may change the order of the others.

### T-749a – Say in the log why the start was slow (small)

- `HomeSnapshotLogic.kt`: pure function that names the reason: used / profile question / several playlists / sublist / other
  language or content choice / no snapshot yet / not readable / other start page.
- `PlaylistStore.kt`, `MainActivity.kt`: one line per start in Settings > Diagnostics > Log, without names or addresses.
- One more line when the first full Home rows are on screen, so the time without the snapshot is measured (the U1 line is written
  only for the first rows).

**Check on the device before anything else (no new build needed):**

1. Log lines after a cold start: "home snapshot read" present or not; "Speed U1: home rows shown ... (snapshot)" or without "(snapshot)".
2. More than one profile, several playlists shown, start page not Home?
3. Compile the installed app once and start it twice:
   `adb shell cmd package compile -m speed-profile -f com.ipvio.stream`. Clearly faster afterwards: the update was the cause.

**Implemented (T-749a, B-1161).**

- One line per app process: `Start: home snapshot used`, or `Start: home snapshot not used: <reason>`. Reasons: profile question,
  simple mode, several playlists, sublist, other language or content choice, no snapshot yet, not readable, no usable stored list,
  other start page, not read, read but not shown (the whole list, a loading screen, a question or an error came first). The read
  reports its own reason; with several of them the first in this order is named: playlists, sublist, missing file, content of
  the file. "other start page" is only named when the snapshot itself was fine.
- The line is written when the whole list is there, or when the start load ended without it.
- `Speed U5: home rows of the whole list shown (since app start) … ms`: the first Home rows built from the whole list, once per
  app process. It is written only while the Home tab is shown, so it counts too long when the start page was another one.
- No line in the Kids profile and without a saved playlist.

Device test (Fire TV stick, a build with this step):

1. One profile, one playlist, start page Home, start the app, wait for the list, close it and remove it from memory, start again.
   Settings > Diagnostics > Log: "Start: home snapshot used", "Speed U1 … (snapshot)" and "Speed U5 …" with a larger time.
2. Show two playlists, start twice: "… not used: several playlists", and "Speed U1" without "(snapshot)".
3. Start page Movies: "… not used: other start page".
4. Two profiles with "Who's watching?": "… not used: profile question".
5. No line holds a name or an address.

### T-749b – Read ahead while "Who's watching?" is on screen (small, largest effect for case 1)

- `MainActivity.kt`: start the read-ahead thread also with the profile question, for the profile used last. When that profile is
  chosen, its snapshot and list are already in memory. Another profile restarts the app as today; nothing read is shown or kept.
- `Store.kt`: the read-ahead needs the stored value of "combine seasons" before `AppSettings.init` (which is skipped with the
  question). A small function reads only this value; the look of the question does not change.
- `MainActivity.kt`, choice of the same profile: wait for the playlist list (`PlaylistStore.savedUrl`) in the click, before the app
  content is composed. Otherwise a very fast choice could open "Add playlist" (the T-285a bug).
- `PlaylistStore.kt`: a memory warning while the question is open drops what was read ahead.
- Kids profile: the same read-ahead shortens its list load; its screen has no snapshot and stays as it is.
- PIN: a profile that asks for its PIN is read into memory before the PIN, but not shown. Nothing of it is visible or logged.

### T-749c – Fast start with several playlists (medium)

- The snapshot is also written and read with several playlists shown. It is valid only for exactly this combination, each with its
  language and content choice: a mark in the existing "hidden" field of the file header (a pseudo code with `~`, as for the content
  mode). No new file name, no new format version; old files stay valid for one playlist, an older app version ignores the new ones.
- Hand-over: today the first playlist is shown alone, then all together. Home would jump twice. At the start Home keeps the snapshot
  until the further playlists are read from their stored copies, at most 10 s; when one has no stored copy, not at all.
- Deleting a playlist deletes the snapshots of every playlist: they can hold titles and addresses of the deleted one.
- Known limit: OK on a card waits until the whole list is there (no database with several playlists), as in B-289.

### T-749d – Fast start on Live TV, Movies and Series (medium)

- d1 Live TV: `HomeSnapshotLogic.use` also for the Live TV tab, so the existing early read from the database (B-300) is reached.
  Until its channels are there: skeleton as today. Only for one playlist with a database.
- d2 Movies and Series: show the rows the snapshot holds (big picture, "Continue watching", trending, new, top); the category rows
  follow below when the list is there. Also when the viewer opens these pages right after the start. Visible change: rows appear
  below the ones on screen instead of a skeleton.

### T-749e – No stutter while the whole list arrives (measure first)

- Measure with the bench build and the existing scripts `t339-start-perf` and `t340-main-thread-stalls` (keys pressed from 2 s on).
- Known from 17 Dec 2026: the graphics chip is the limit at the top of Home, not the main thread (GPU 95th percentile about 70 ms).
- Only then decide what to change; this step has no promised result. Written as an own plan with the numbers.

## Not changed

- Player, download and parsing of playlists, guide, preference names and keys, stored file names, backup keys, manifest, UI strings.
- The question "Who's watching?" itself, its default and its PIN rules.
- No new dependency, no Gradle or workflow change.

## Approval needed (CLAUDE.md sections 5 and 6)

- b: start order in `MainActivity.kt` and the read-ahead in `PlaylistStore.kt`.
- c: the mark in the snapshot header (a cache file; no user data).
- d2: visible change on Movies and Series right after the start.

## Acceptance criteria

Fire TV stick, release or bench build, compiled, the maintainer's playlist, median of 5 cold starts:

1. One profile, one playlist: Home rows at most 1.5 s after the start (as today).
2. b: with the profile question, choosing the profile used last after 2 s: Home rows at most 0.5 s after OK, no skeleton.
3. b: choosing another profile: its own rows, never a row of the profile before.
4. c: two playlists: Home rows at most 1.5 s after the start; rows do not jump twice; a playlist that is no longer shown leaves no
   title on Home.
5. d1: start page Live TV: groups and channels before "Start: stored list" appears in the log.
6. d2: start page Movies: first rows at most 1.5 s after the start; the marked card stays where it is when the category rows arrive.
7. All: parental control, private categories and the content choice hide the same titles as today.

"Everything within 1 second" is not promised: the first picture alone takes 0.6 to 0.9 s on that stick. The whole list follows in
the background.

## Risks

| Step | Risk | Answer |
|---|---|---|
| b | Compose state created on the read-ahead thread while the first frame is drawn (crash seen in T-285c) | same thread, same objects as the start without the question; 25 cold starts on a device |
| b | More memory while the question is open | same amount as after the choice; dropped on a memory warning |
| c | Wrong titles after switching a playlist off | mark of the combination in the file; JVM tests for every change |
| c | Longer wait until the full Home | limit of 10 s, only for stored copies |
| d | Focus jumps when rows are added | rows are added only below; device test |

## Tests and documentation

- JVM tests: `HomeSnapshotLogicTest` (reason, mark of the combination, use per tab, hand-over rule), `StartupLogicTest`.
- Per step: CHANGELOG, `docs/BEHAVIOUR-REGISTER.md` (B-1161 to B-1164; B-289 and B-300 updated), `docs/TESTING.md` T749a to T749d,
  `docs/WEBSITE.md` (checked: no page expected), WORK_STATE. d2: `/ui-system`, `ui-check.sh`, `focus-check.py`.
- Device steps are listed in this file with each step when it is implemented.

## Test results

The facts above come from reading the code and the stored logs. Results per step:

- a: `testDebugUnitTest` 5,313 tests, 0 failed, 3 skipped; `assembleDebug`; behaviour-check, ui-check, focus-check,
  untranslated-check, protected-check and english-check clean. Android Lint not run. **Not device tested.**

## Status

**Approved 2026-12-31** (maintainer). One session per step, in parallel.

- a: implemented (branch `claude/t742a-start-reason-log`), not device tested.
- b, c, d: own branches.
- e: not started (measure first, own plan).
