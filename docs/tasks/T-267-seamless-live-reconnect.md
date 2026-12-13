# T-267: Seamless live reconnect with a queued copy (P1)

- **Status:** planned
- **Depends on:** none (player series start).

## Goal
After the reference `queueLiveCopy` / `LiveReconnectDataSource`: once a live channel plays, queue a second copy of the same channel as the next media item. When the server ends the connection, ExoPlayer moves to the next item without dropping the buffer; then remove the old item and queue a new copy. Never for movies, episodes, catch-up or active timeshift (`LiveTimeshift.active`). The existing path (`STATE_ENDED` -> 800 ms -> `LiveTimeshift.reconnect`/`prepare`, `LiveRecoverLogic`, `switchSource`, T-222 same-URL check) stays as fallback. At most one extra connection per channel switch, so one-connection accounts keep working: the copy must open only when the old one ends (verify in the reference).

## Acceptance criteria
- Decision logic (when to queue, when to drop) in a `*Logic.kt` with JVM tests. Register entry (not device tested).

## Risks
Second connection rejected by one-connection accounts; playlist index confusion in channel up/down.

## Constraints (whole series)

- Maintainer approval 2026-12-13 covers T-262 to T-270, including the player core (`PlayerScreen.kt`, `PlayerLive.kt`, `Mem.kt`, `PlayerTuningLogic.kt`, `Playback.kt`).
- Not approved: visible design changes, new or upgraded dependencies, storage format / SharedPreferences / cache / backup changes, workflow, signing and version changes.
- One commit per task on branch `claude/vesper-refactor`. Green `testDebugUnitTest assembleDebug` before the next task. After 3 failed attempts or unclear risk to user data or playback: revert, write the reason here, continue with the next task.
- Reference: VesperTV (GPL-3.0-only, same licence family as IPVIO, GPL-3.0). A file ported close to verbatim keeps a KDoc line with its origin and licence (GPL requirement).

## Test results
-
