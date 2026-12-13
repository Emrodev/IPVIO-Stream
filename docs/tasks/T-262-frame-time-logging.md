# T-262: Frame time logging while navigating (R1)

- **Status:** planned
- **Depends on:** none. Baseline for T-263 to T-266.

## Goal
Log frame times like the reference "Frames:" line: per 10-second window the number of frames over 16 ms and over 50 ms and the longest frame, written to the existing `Diag` log, only when the window had janky frames. No new dependency (`Window.addOnFrameMetricsAvailableListener`, API 24+, or `Choreographer`).

## Affected files
`MainActivity.kt` (attach), new `FrameStatsLogic.kt` (window counting, JVM-tested), `Diag` call site.

## Acceptance criteria
- Diag gets one "Frames:" line per janky 10 s window, nothing when smooth.
- JVM test for the window logic. Register entry (not device tested).

## Risks
Listener overhead (keep it allocation-free on the frame path).

## Constraints (whole series)

- Maintainer approval 2026-12-13 covers T-262 to T-270, including the player core (`PlayerScreen.kt`, `PlayerLive.kt`, `Mem.kt`, `PlayerTuningLogic.kt`, `Playback.kt`).
- Not approved: visible design changes, new or upgraded dependencies, storage format / SharedPreferences / cache / backup changes, workflow, signing and version changes.
- One commit per task on branch `claude/vesper-refactor`. Green `testDebugUnitTest assembleDebug` before the next task. After 3 failed attempts or unclear risk to user data or playback: revert, write the reason here, continue with the next task.
- Reference: VesperTV (GPL-3.0-only, same licence family as IPVIO, GPL-3.0). A file ported close to verbatim keeps a KDoc line with its origin and licence (GPL requirement).

## Test results
-
