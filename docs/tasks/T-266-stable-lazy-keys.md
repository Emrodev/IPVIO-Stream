# T-266: Stable keys and contentType in lazy lists (R5)

- **Status:** planned
- **Depends on:** T-265.

## Goal
Lazy lists in Live TV, home rows, browse and categories get stable `key`s and `contentType` where missing. Focus restore and category memory stay intact.

## Acceptance criteria
- Keys unique per list (duplicate ids handled). Register entries for focus restore checked.

## Risks
Duplicate keys crash LazyColumn; focus restore by index changes.

## Constraints (whole series)

- Maintainer approval 2026-12-13 covers T-262 to T-270, including the player core (`PlayerScreen.kt`, `PlayerLive.kt`, `Mem.kt`, `PlayerTuningLogic.kt`, `Playback.kt`).
- Not approved: visible design changes, new or upgraded dependencies, storage format / SharedPreferences / cache / backup changes, workflow, signing and version changes.
- One commit per task on branch `claude/vesper-refactor`. Green `testDebugUnitTest assembleDebug` before the next task. After 3 failed attempts or unclear risk to user data or playback: revert, write the reason here, continue with the next task.
- Reference: VesperTV (GPL-3.0-only, same licence family as IPVIO, GPL-3.0). A file ported close to verbatim keeps a KDoc line with its origin and licence (GPL requirement).

## Test results
-
