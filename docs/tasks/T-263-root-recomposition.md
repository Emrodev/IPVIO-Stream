# T-263: Calm root composition (R2)

- **Status:** planned
- **Depends on:** T-262 (to measure).

## Goal
`App()` in `MainActivity.kt` reads `PlaylistStore.channels` directly (around lines 344 and 407), so every list change recomposes the whole tree. Read it where it is needed, or use a signature / `derivedStateOf` that changes only on real changes (reference: `liveViewSignature`). Check the same pattern for `PlaylistStore.loading`, `phase` and `merged` at the root and in `HomeScreen`. Behaviour unchanged.

## Acceptance criteria
- No root-level read of the full channel list where a narrower read suffices.
- Signature logic (if any) in a `*Logic.kt` with a JVM test.

## Risks
Missed recomposition: a screen not updating after a playlist refresh.

## Constraints (whole series)

- Maintainer approval 2026-12-13 covers T-262 to T-270, including the player core (`PlayerScreen.kt`, `PlayerLive.kt`, `Mem.kt`, `PlayerTuningLogic.kt`, `Playback.kt`).
- Not approved: visible design changes, new or upgraded dependencies, storage format / SharedPreferences / cache / backup changes, workflow, signing and version changes.
- One commit per task on branch `claude/vesper-refactor`. Green `testDebugUnitTest assembleDebug` before the next task. After 3 failed attempts or unclear risk to user data or playback: revert, write the reason here, continue with the next task.
- Reference: VesperTV (GPL-3.0-only, same licence family as IPVIO, GPL-3.0). A file ported close to verbatim keeps a KDoc line with its origin and licence (GPL requirement).

## Test results
-
