# T-268: Continuous MPEG-TS timestamps (P2)

- **Status:** planned
- **Depends on:** T-267.

## Goal
After the reference `TsSplice` / `TsResend`, only for progressive live MPEG-TS (no HLS, no files): when timestamps jump back (encoder restart, provider source switch), offset so video and audio continue seamlessly. After our own reconnect, drop the seconds the server resends. Extractor or DataSource wrapper around Media3 `TsExtractor`, no new dependency. Timestamp maths in a `*Logic.kt` with JVM tests (jump back, jump forward, 33-bit wrap, several PIDs). PID/codec change following is optional.

## Risks
Corrupting healthy streams; A/V desync.

## Constraints (whole series)

- Maintainer approval 2026-12-13 covers T-262 to T-270, including the player core (`PlayerScreen.kt`, `PlayerLive.kt`, `Mem.kt`, `PlayerTuningLogic.kt`, `Playback.kt`).
- Not approved: visible design changes, new or upgraded dependencies, storage format / SharedPreferences / cache / backup changes, workflow, signing and version changes.
- One commit per task on branch `claude/vesper-refactor`. Green `testDebugUnitTest assembleDebug` before the next task. After 3 failed attempts or unclear risk to user data or playback: revert, write the reason here, continue with the next task.
- Reference: VesperTV (GPL-3.0-only, same licence family as IPVIO, GPL-3.0). A file ported close to verbatim keeps a KDoc line with its origin and licence (GPL requirement).

## Test results
-
