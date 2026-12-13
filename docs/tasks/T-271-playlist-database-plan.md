# T-271: Playlist database as the default (D1, plan only)

- **Status:** planned (plan only, no implementation; storage format change needs its own approval)
- **Depends on:** none. Issues #217, #367.

## Goal
Write a plan (this file, plus an ADR draft if useful) after the reference model: database always, Xtream `player_api` straight into the database, categories fetched in parallel up to the account's connection limit, start from the database without rebuilding the list in memory. Covers migration of existing users, fallback and rollback, risks and measurement points.

## Constraints (whole series)

- Maintainer approval 2026-12-13 covers T-262 to T-270, including the player core (`PlayerScreen.kt`, `PlayerLive.kt`, `Mem.kt`, `PlayerTuningLogic.kt`, `Playback.kt`).
- Not approved: visible design changes, new or upgraded dependencies, storage format / SharedPreferences / cache / backup changes, workflow, signing and version changes.
- One commit per task on branch `claude/vesper-refactor`. Green `testDebugUnitTest assembleDebug` before the next task. After 3 failed attempts or unclear risk to user data or playback: revert, write the reason here, continue with the next task.
- Reference: VesperTV (GPL-3.0-only, same licence family as IPVIO, GPL-3.0). A file ported close to verbatim keeps a KDoc line with its origin and licence (GPL requirement).
