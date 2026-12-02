# T-109 – Memory guard decides on the live heap, not on garbage

## Goal

Stop the playlist load with "The selected content is too large for this device's memory" (`MSG_TOO_BIG`) only when the
**live** Java heap is too full, not when the heap is full of uncollected garbage.

Today `PlaylistStore.guard()` (memory mode) does:

```kotlin
if (Mem.heapTight(0.85)) {
    System.gc()
    if (Mem.heapTight(0.85)) throw ParseStop(...)
}
```

- `Mem.heapTight` reads `totalMemory - freeMemory`. That number includes garbage the runtime has not collected yet.
- On Android, `java.lang.System.gc()` normally does **not** collect. AOSP libcore runs a collection from `System.gc()`
  only when `runFinalization` ran just before; otherwise it only sets a flag. `Runtime.getRuntime().gc()` always requests
  an explicit collection. (Source: AOSP libcore `System.java` / `Runtime.java`; read, not tested on a device here.)
- So the second check reads the same number as the first, and a load can stop because of garbage.

Evidence: T-108 decision F24 (`docs/tasks/T-108-playlist-database.md`, branch `feature/T-108-playlist-database`): an emulator
log showed 205 MB "used" of 268 MB with only the live channels and 400 titles in memory, and 213 MB one second into a new
parse. T-108 fixed this for the database-mode guard (`dbGuard`) only; the memory-mode guard was left unchanged on purpose.

### Callers of the guard (dev, 2026-12-02)

`guard()` is used in three places, all in `PlaylistStore.kt`, every 2,000 entries:

| Line | Call | Effect of a stop |
|---|---|---|
| 698 | `PlaylistCacheIO.read(..., guard(askable = false))` – stored list read at start | `ParseStop` → `null` → the list is downloaded and parsed again (slower start, no message by itself) |
| 1161 | `M3uParser.scanStream(r, guard())` – M3U pre-scan | `MSG_TOO_BIG` |
| 1178 | `M3uParser.parseStream(r, hidden, guard())` – M3U parse | `MSG_TOO_BIG` (main list, line 1756), or the extra playlist's error (line 1648), or "ask again" (line 1859) |

### Other `System.gc()` and `heapTight` places (grep on dev)

- `System.gc()` in `app/src/main`: **only** `PlaylistStore.kt:761` (the guard). There is no other `System.gc()` + `heapTight`
  pair on `dev`. (On the T-108 branch, `dbGuard` already uses `Runtime.gc()`; one more `System.gc()` sits in the shrink
  part there; that branch is not touched by this task.)
- `heapTight` without any collection (same garbage flaw, but no `System.gc()` call):

| Place | Limit | Effect of a false "tight" | In this task? |
|---|---|---|---|
| `PlaylistStore.kt:1639` `loadExtras` | 0.60 | Further playlists are skipped with "Not enough memory for another playlist on this device." (user-visible) | **Decision D2** (recommended: yes) |
| `Epg.kt:135`, `Epg.kt:284` | 0.70 | TV guide read/parse stops early (guide truncated) | no, separate task if wanted |
| `Store.kt:750` `lowMemory()` | 0.70 | Genre matching pauses | no |
| `PlaylistStore.kt:1914` | 0.45 | Old list released before the language re-apply (harmless) | no |
| `SearchScreen.kt:150`, `:161` | 0.6 / 0.7 | Caches trimmed / no suggestions | no |
| `MainActivity.kt:548` (`HomeKeepLogic.HEAP_LIMIT`) | 0.70 | Home rebuilt after Back instead of kept | no |

The "no" rows are checked on UI or background paths several times per second or per frame; a forced collection there would
cost more than it saves. They are listed here so a later task can pick them up.

## Plan

### P1 – Pure decision logic (new file, JVM-testable)

`app/src/main/java/com/ipvio/stream/HeapGuardLogic.kt` (no Android imports):

```kotlin
object HeapGuardLogic {
    /** Tight checks between two forced collections (same value as T-108 F24). */
    const val GC_EVERY = 5
    /** Above this share a collection is forced at every check (no 10,000-entry stretch without a decision). */
    const val HARD = 0.95

    enum class Step { OK, SKIP, COLLECT }

    fun tight(used: Long, max: Long, limit: Double): Boolean = max > 0 && used > max * limit

    /** [sinceGc] counts tight checks since the last forced collection; start value [GC_EVERY] (first tight check collects). */
    fun step(used: Long, max: Long, limit: Double, sinceGc: Int, every: Int = GC_EVERY, hard: Double = HARD): Step
}
```

Rules of `step`:
1. Not tight → `OK`.
2. Tight and (`sinceGc >= every` or `used > max * hard`) → `COLLECT`: the caller runs `Runtime.getRuntime().gc()`, reads the
   heap again and stops only if it is still tight.
3. Otherwise → `SKIP` (go on; the runtime collects on its own in between).

`HARD` is the one difference to T-108's `dbGuard` (**Decision D1**). Reason: with 0.85 and `largeHeap` on a small device
(Android 7 boxes often have 128–192 MB `maxMemory`), five skipped checks are 10,000 entries without a decision. Near the top
of the heap that can end in `OutOfMemoryError` instead of the clean message. The ceiling keeps the old safety at the top.

### P2 – Memory-mode guard

`PlaylistStore.guard()`: replace the `System.gc()` pair by `HeapGuardLogic.step` with a `sinceGc` counter per guard (the
lambda already has its own state per call of `guard()`), `Runtime.getRuntime().gc()` on `COLLECT`, and `ParseStop(...)`
only when the heap is still tight after the collection. The limit stays 0.85. Cancellation and "ask again" stay first and
unchanged. One `Diag.note` line with used / max MB when the guard stops (so a maintainer log shows whether it was live memory).

`ParseStop(...)` and `MSG_TOO_BIG` stay exactly as they are (UI strings are protected, section 5).

### P3 – Extra playlists (only with D2 = yes)

`PlaylistStore.loadExtras` (line 1639): before giving up on a further playlist, run one `Runtime.getRuntime().gc()` and check
`heapTight(0.6)` again. At most one collection per further playlist. Message text unchanged.

### P4 – Tests, register, docs

See the sections below.

## Decisions for the maintainer

| ID | Question | Options | Recommendation |
|---|---|---|---|
| D1 | Copy T-108's rule exactly, or add the hard ceiling (`HARD = 0.95`)? | A: exact copy · B: copy + ceiling | **B** – same fix, keeps a decision at every check near the top of the heap on small devices |
| D2 | Include the extra-playlist check (`loadExtras`, line 1639)? | yes / no | **yes** – same flaw on the same load path, user-visible, one collection per extra playlist |
| D3 | Order with T-108 (both edit `PlaylistStore.kt` next to `guard()`) | implement now on `dev` / after T-108 is merged | **after T-108 is merged into `dev`**, then let `dbGuard` use `HeapGuardLogic` too (removes the duplicated rule; small follow-up, not part of this task unless approved) |

## Changes

- `app/src/main/java/com/ipvio/stream/HeapGuardLogic.kt` (new) – pure decision rule, JVM-testable (P1).
- `app/src/main/java/com/ipvio/stream/PlaylistStore.kt` – `guard()` uses `HeapGuardLogic` and `Runtime.gc()` (P2);
  `loadExtras` one collection before the "not enough memory" message (P3, only with D2 = yes).
- `app/src/test/java/com/ipvio/stream/HeapGuardLogicTest.kt` (new) – unit tests for P1.
- `docs/BEHAVIOUR-REGISTER.md` – new entry B-058 (T-108 already uses B-046 to B-057 on its branch).
- `CHANGELOG.md` – entry under `## Unreleased`.
- `docs/TESTING.md` – the new test in the test list (row T34; T-108 uses T24 to T33).
- `docs/TECH-DEBT.md` – item 17: the `heapTight` places that still count garbage.
- `app/src/main/java/com/ipvio/stream/Mem.kt` – `heapTightAfterGc` for P3.

## Not changed

- `MSG_TOO_BIG`, the "Not enough memory for another playlist on this device." text and every other UI string (translation keys).
- `ParseStop`, its handling at lines 699, 1648, 1756, 1859, and the "ask again" flow.
- The threshold 0.85 of the memory-mode guard and 0.6 of `loadExtras`.
- The check interval (every 2,000 entries) in `M3uParser` and `PlaylistCacheIO`.
- Cache file names and formats, SharedPreferences, backup keys.
- `Mem.heapTight` itself and its other callers (table above).
- The database mode / `dbGuard` (branch `feature/T-108-playlist-database`).
- Xtream and Stalker loaders (they do not use `guard()`).

## Acceptance criteria

1. `grep -rn "System.gc()" app/src/main` finds nothing on the T-109 branch.
2. `HeapGuardLogicTest` covers: below the limit → `OK`; first tight check → `COLLECT`; the next `GC_EVERY - 1` tight checks
   → `SKIP`; then `COLLECT` again; above `HARD` → always `COLLECT`; `max <= 0` → never tight. CI runs it green.
3. `guard()` throws `ParseStop(...)` only after a `Runtime.getRuntime().gc()` in the same check found the heap still above 0.85.
4. Cancellation and "ask again" keep their order and behaviour (code review of the diff).
5. Weak-device test (below): a list that showed `MSG_TOO_BIG` before loads, **or** the Diagnostics line shows a live heap above
   85 % at the stop. A list that is really too big still shows `MSG_TOO_BIG` and the app does not close.
6. `.claude/scripts/behaviour-check.sh` passes with the new markers of B-058, and B-034 (no close after load) is re-tested.
7. CHANGELOG entry in English, no German UI text quoted.

## Risks

- **Load time**: `Runtime.gc()` is a blocking full collection, about 50–300 ms on weak boxes. At most one per 5 tight checks
  (10,000 entries), plus one per check above 95 %. A 200,000-entry list that stays tight the whole time: about 20 collections,
  roughly 1–6 s more. Lists that are not tight: no change. **Not measured.**
- **OutOfMemoryError instead of the message**: covered by `HARD` (D1 = B). With D1 = A the risk is up to 10,000 entries
  between decisions near the top of the heap.
- **More lists load on weak devices**: lists that stopped early now load fully and use more memory afterwards (player buffer,
  images). The rest of the app already has its own `heapTight` / `Mem.trim` guards; device test B-034 and playback after the load.
- **Assumption about Android `System.gc()`** is from the AOSP source and the T-108 log, **not verified on a device for the
  memory mode**. The Diagnostics line from P2 and `logcat` "Explicit" GC lines will show it.
- **Merge conflict** with T-108 in `PlaylistStore.kt` (D3).

## Documentation

- `CHANGELOG.md`, `## Unreleased`, draft:
  "Fixed: on devices with little memory a playlist could stop loading with "The selected content is too large for this
  device's memory" although enough memory was free; the app now frees unused memory before it decides (also before loading
  a further playlist). (T-109, B-058). Not built, not device tested yet"
- `docs/BEHAVIOUR-REGISTER.md`, draft entry:
  - `### B-058 A playlist stops as "too large" only when the memory in use is really too full (T-109)`
  - Expected: the load stops with the "too large" message only after a real collection found the heap above 85 %; one
    Diagnostics line with the numbers. A list that fits loads on weak devices.
  - Marker: `HeapGuardLogic.step(` in `app/src/main/java/com/ipvio/stream/PlaylistStore.kt`
  - Test steps: this file. Status: not device tested.
- `docs/TESTING.md`: `HeapGuardLogicTest` (T34).
- `docs/TECH-DEBT.md`: item 17.
- `docs/IPTV.md` does not exist (CLAUDE.md section 13 lists it); nothing written there.

## Device test steps (maintainer)

Weak device: Android 7 (API 24) emulator or box with a small heap. Emulator: AVD with API 24, RAM 1024 MB, "VM heap" 64 MB
(`vm.heapSize=64` in `config.ini`); with `largeHeap` the app then gets about 128–192 MB (`adb shell getprop dalvik.vm.heapgrowthlimit`
and `dalvik.vm.heapsize` show it).

1. **Baseline (1.5.4)**: add a large M3U (150,000+ entries) with all languages selected. Note whether `MSG_TOO_BIG` appears and at
   which progress. Note the load time.
2. **T-109 build**: same list, same languages. Expected: it loads, or it stops later. During the load run
   `adb logcat | grep -iE "Explicit|GC freed"` – "Explicit" collections should appear while the heap is high.
3. If it still stops: Settings > Diagnostics shows the new guard line; used MB after the collection should be above 85 % of max.
4. **Really too big**: a list far beyond the heap (e.g. 400,000+ entries, all languages). Expected: `MSG_TOO_BIG`, the app stays
   open, no "Out of memory" crash in Diagnostics.
5. **Start from the stored list**: after step 2, close the app (force stop) and start again. Expected: the stored list is used
   (no new download in the Diagnostics log).
6. **Further playlist (D2)**: main list loaded, add a second playlist. Expected: it loads, no "Not enough memory for another
   playlist" message while Diagnostics shows memory well below 60 % after the load.
7. **B-034**: after each load the app stays open; play a live channel and a movie.
8. **Strong device** (Fire TV Stick 4K or similar): load the usual playlist; load time about the same as 1.5.4.
9. **Cancel**: start a large load and press Back / cancel. Expected: stops at once as before.

## Decisions (maintainer, 2026-12-02: "approved", all recommendations)

- D1 = B: T-108's rule plus the 95 % ceiling (`HeapGuardLogic.HARD`).
- D2 = yes: `loadExtras` confirms with one collection (`Mem.heapTightAfterGc`).
- D3: implemented now on a branch from `dev`; merge **after** T-108. A trial merge of this branch with
  `feature/T-108-playlist-database` (commit `5fc31b2`) merged `PlaylistStore.kt` without conflict. The `dbGuard` follow-up
  (use `HeapGuardLogic` there too) is not part of this task.

## Test results

- `HeapGuardLogicTest`: 8 of 8 passed, run here outside Gradle (Kotlin compiler 2.0.21 shipped with Gradle 8.14.3, JUnit 4.13.2;
  the project uses Kotlin 2.2.10). CI run: not yet.
- `PlaylistStore.kt`, `Mem.kt`: not compiled here (Android imports). CI build: not run yet.
- `behaviour-check.sh`: 94 markers, 0 missing (with B-058).
- Behaviour register entries touched: B-058 (new), B-034 (app stays open after a load) – device steps listed below, not run.
- English labels in CHANGELOG and B-058 checked against the English column of `DictF.kt` and `DictJ.kt`.
- Device test 2026-12-02 (maintainer, T-109 build, version shown 1.5.4, device with 1,006 MB RAM, "low" memory class, app
  heap maximum 268 MB, Xtream list via `get.php` with movies and series, 447/449 movie and 381/394 series categories):
  - The load stopped with the new line "Playlist load stopped: 228 MB of 268 MB in use after a memory collection", then
    "load failed: ParseStop". 228 of 268 MB is 85.1 %, just above the 85 % limit (227.8 MB): after a real collection the live
    heap was still too full, so this stop is the guard working as planned, not a false stop. This list does not fit in memory
    mode on this device; that is what T-108 (database mode) is for.
  - The app stayed open after the stop (tabs opened, "Last crash: none") – B-034 holds for this case.
  - 20 min 28 s from the category line (13:19:26) to the stop (13:39:54). How much of that was download and how much parsing
    is not in the log, and no 1.5.4 baseline of the same list exists yet, so it is **unknown** whether T-109 made this load
    slower or let it run further.
  - Steps 1 (baseline), 5, 6, 8, 9: not run.
  - Cause: that APK was built from this branch, which starts from `dev` and has no database mode (T-108 is not merged yet).
- Device test 2026-12-02, second run (maintainer): debug build of `feature/T-108-playlist-database` with this branch merged
  locally at `603643f` (the APK was built from the working tree while the merge was not committed yet; the maintainer
  committed it afterwards as `3ac333e` on a local test branch, 5 commits ahead of T-108, not pushed). Same device, same list
  (1,826,042 entries).
  The database mode (forced in the debug build) loaded the whole list in about 7 min: episodes moved to storage once, the
  window made smaller once, no stop, no crash. The memory-mode guard of T-109 did not stop the load. This run does not
  exercise the T-109 code paths (debug builds go straight to the database mode); it shows only that the merge builds and does
  not get in the way of T-108.

## Status

implemented – waiting for CI, the device tests above, and the merge of T-108.
