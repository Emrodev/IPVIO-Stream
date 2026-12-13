# T-269: Buffer target after seek for on-demand playback (P3)

- **Status:** planned
- **Depends on:** none.

## Goal
After the reference `OnDemandLoadControl`: for movies, episodes and catch-up, require 5 s buffered after a seek with an empty buffer and 10 s after a rebuffer (scaled by playback speed), capped by the byte budget. Live unchanged. Wrapper around the `DefaultLoadControl` from `Mem.loadControl`; decision in a `*Logic.kt` with tests.

## Risks
Longer start after seek; stalls if the cap is wrong.

## Constraints (whole series)

- Maintainer approval 2026-12-13 covers T-262 to T-270, including the player core (`PlayerScreen.kt`, `PlayerLive.kt`, `Mem.kt`, `PlayerTuningLogic.kt`, `Playback.kt`).
- Not approved: visible design changes, new or upgraded dependencies, storage format / SharedPreferences / cache / backup changes, workflow, signing and version changes.
- One commit per task on branch `claude/vesper-refactor`. Green `testDebugUnitTest assembleDebug` before the next task. After 3 failed attempts or unclear risk to user data or playback: revert, write the reason here, continue with the next task.
- Reference: VesperTV (GPL-3.0-only, same licence family as IPVIO, GPL-3.0). A file ported close to verbatim keeps a KDoc line with its origin and licence (GPL requirement).

## Test results
-
