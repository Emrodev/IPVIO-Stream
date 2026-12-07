# T-143 – Further-playlist memory check decides on the live heap

## Goal

Skip a further playlist with "Not enough memory for another playlist on this device." only when the **live** heap is above
60 %, not when the heap is full of uncollected garbage.

On `dev` (2026-12-07), `PlaylistStore.loadExtras` checks before each further playlist:

```kotlin
if (Mem.heapTight(0.6)) { extraError = …; break }
```

`Mem.heapTight` reads `totalMemory - freeMemory`, which includes garbage the runtime has not collected yet. On Android
`System.gc()` normally does not collect; `Runtime.getRuntime().gc()` does (T-108 F24/F26, `GcGateLogic.kt`). Right after the
main playlist was parsed, the heap is typically full of garbage from the parse, so this check can skip further playlists
although they would fit.

Background: T-108 (F26) fixed the playlist load guard `guard()` with `GcGate`. This check was left over. It was first planned
in the closed pull request #207 (branch `claude/happy-galileo-45cmou`, decision D2 there); #207 was closed because T-108 covered
the rest.

## Changes

- `app/src/main/java/com/ipvio/stream/GcGateLogic.kt` – a small pure function, e.g.
  `fun tightAfterCollect(limit: Double, usedShare: () -> Double, collect: () -> Unit): Boolean`: false when not tight;
  otherwise one real collection, then the check again. Pure, so a JVM test can cover it with fakes (`Mem.kt` has Android
  imports and cannot be tested on the JVM).
- `app/src/main/java/com/ipvio/stream/PlaylistStore.kt` – `loadExtras` (line 2358 on `dev`): use it with
  `Runtime.getRuntime().gc()`. At most one collection per further playlist. Message text unchanged.
- `app/src/test/java/com/ipvio/stream/GcGateLogicTest.kt` – tests for the new function.
- `docs/BEHAVIOUR-REGISTER.md` – new entry (next free B number at implementation time).
- `CHANGELOG.md`, `docs/TESTING.md`, `docs/TECH-DEBT.md` (if item "heap checks count garbage" exists there) – see Documentation.

## Not changed

- The message "Not enough memory for another playlist on this device." (its German source text is a translation key,
  CLAUDE.md section 5) and its translations.
- The 60 % limit.
- `guard()`, `dbGuard`, `GcGate` and the database mode (T-108).
- The other `heapTight` places (`SearchScreen.kt`, `Catalog.kt`, `Epg.kt`, `Store.kt`, home keep): separate topics.
- Cache files, SharedPreferences, backup keys.

## Acceptance criteria

1. `loadExtras` skips a further playlist only after a `Runtime.getRuntime().gc()` in the same check found the heap still above 60 %.
2. At most one forced collection per further playlist; none when the heap is below 60 %.
3. The JVM test covers: below the limit → false and no collection; above → one collection, then false if the collection
   brought it below, true if not. CI green.
4. Every caller of `loadExtras` runs off the main thread (re-check on `dev` at implementation time; in 1.5.4 all ran on
   `Dispatchers.IO` or `BgWork.io`).
5. `.claude/scripts/behaviour-check.sh` passes with the new marker.
6. CHANGELOG entry in English; the message is quoted with its English label "Not enough memory for another playlist on this device."

## Risks

- One blocking full collection per further playlist when the heap is above 60 %: about 0.2–1 s on a weak device (T-108 F26
  measured about a second for a 200 MB heap). Not measured for this place.
- More further playlists load on weak devices, so more memory is in use afterwards. The database mode and the other guards
  stay in place; device test below.
- Low otherwise: one call site, message and limit unchanged.

## Documentation

- `CHANGELOG.md`, `## Unreleased`: "Fixed: on devices with little memory a further playlist could be skipped with "Not enough
  memory for another playlist on this device." although the memory was only filled with data no longer in use (T-143, B-…)."
- `docs/BEHAVIOUR-REGISTER.md`: new entry with the marker of the new call in `loadExtras`.
- `docs/TESTING.md`: the new test.

## Device test steps (maintainer)

Weak device (1 GB RAM, the one used for T-108), main playlist plus one further playlist:

1. Load the main playlist, then add a further playlist. Expected: it loads; no "Not enough memory for another playlist on this
   device." in Settings > Playlists while the memory shown in Diagnostics is clearly below 60 % after the load.
2. Restart the app (force stop). Expected: both playlists are there.
3. Very large main list (the 1.8 million entry Xtream list) plus a further playlist. Expected: either it loads or the message
   appears; the app stays open.
4. Strong device (Fire TV): main plus further playlist load as before, no noticeable delay.

## Test results

- Unit tests: not run (not written yet).
- CI: not run.
- `behaviour-check.sh`: not run.
- Device tests: not run.

## Status

Needs maintainer approval before implementation (CLAUDE.md section 6: user-visible behaviour, IPTV core load path).

planned
