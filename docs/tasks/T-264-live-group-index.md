# T-264: Channel-per-group index for Live TV (R3)

- **Status:** planned
- **Depends on:** T-263.

## Goal
No full-list passes per group change or recomposition in `LiveTab.kt` and `HomeScreen.kt`. Index "channels per group" and cached group counts, rebuilt only when list, hidden set or order change (reference: `_liveChannelsOfGroup`, `liveGroupCountShown`). Extend the existing `LiveListCache`, do not replace it. Sort order must stay identical.

## Acceptance criteria
- JVM test comparing old and new results (order and counts) on sample data.

## Risks
Stale index after hide/reorder; wrong order.

## Constraints (whole series)

- Maintainer approval 2026-12-13 covers T-262 to T-270, including the player core (`PlayerScreen.kt`, `PlayerLive.kt`, `Mem.kt`, `PlayerTuningLogic.kt`, `Playback.kt`).
- Not approved: visible design changes, new or upgraded dependencies, storage format / SharedPreferences / cache / backup changes, workflow, signing and version changes.
- One commit per task on branch `claude/vesper-refactor`. Green `testDebugUnitTest assembleDebug` before the next task. After 3 failed attempts or unclear risk to user data or playback: revert, write the reason here, continue with the next task.
- Reference: VesperTV (GPL-3.0-only, same licence family as IPVIO, GPL-3.0). A file ported close to verbatim keeps a KDoc line with its origin and licence (GPL requirement).

## Test results
-
