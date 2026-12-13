# T-270: Faster frame rate detection (P4)

- **Status:** planned
- **Depends on:** none.

## Goal
After the reference `FrameRateProbe`: derive the frame rate from the timestamps of the first frames so the refresh-rate switch in `Playback.kt` acts after about 0.3 s instead of seconds. Only when the format reports no frame rate. Maths in a `*Logic.kt` with tests.

## Risks
Wrong rate from irregular timestamps -> wrong display mode switch.

## Constraints (whole series)

- Maintainer approval 2026-12-13 covers T-262 to T-270, including the player core (`PlayerScreen.kt`, `PlayerLive.kt`, `Mem.kt`, `PlayerTuningLogic.kt`, `Playback.kt`).
- Not approved: visible design changes, new or upgraded dependencies, storage format / SharedPreferences / cache / backup changes, workflow, signing and version changes.
- One commit per task on branch `claude/vesper-refactor`. Green `testDebugUnitTest assembleDebug` before the next task. After 3 failed attempts or unclear risk to user data or playback: revert, write the reason here, continue with the next task.
- Reference: VesperTV (GPL-3.0-only, same licence family as IPVIO, GPL-3.0). A file ported close to verbatim keeps a KDoc line with its origin and licence (GPL requirement).

## Test results
-
