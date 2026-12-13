# T-265: Shared held-key helper (R4)

- **Status:** planned
- **Depends on:** T-264.

## Goal
One shared helper for D-pad repeats after the reference `held_key_swallow.dart`: repeats are throttled, and a repeat that arrives as a new press (down within 90 ms of the previous up) counts as the same key. Used in the Live list, categories and card rows. `LiveHold`, `LongOkLogic`, `ColourKeyLogic` keep their behaviour. Check the register entries for Left/Right/Back closely (CLAUDE.md 7a regression note).

## Acceptance criteria
- Decision logic in a `*Logic.kt` with JVM tests. New register entry (not device tested).

## Risks
Swallowed single presses; broken category memory on Left.

## Constraints (whole series)

- Maintainer approval 2026-12-13 covers T-262 to T-270, including the player core (`PlayerScreen.kt`, `PlayerLive.kt`, `Mem.kt`, `PlayerTuningLogic.kt`, `Playback.kt`).
- Not approved: visible design changes, new or upgraded dependencies, storage format / SharedPreferences / cache / backup changes, workflow, signing and version changes.
- One commit per task on branch `claude/vesper-refactor`. Green `testDebugUnitTest assembleDebug` before the next task. After 3 failed attempts or unclear risk to user data or playback: revert, write the reason here, continue with the next task.
- Reference: VesperTV (GPL-3.0-only, same licence family as IPVIO, GPL-3.0). A file ported close to verbatim keeps a KDoc line with its origin and licence (GPL requirement).

## Test results
-
