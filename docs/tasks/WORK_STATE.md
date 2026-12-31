
## UPDATE 2026-12-31 - T-749a the log says why a start was slow (branch claude/t742a-start-reason-log)

- Plan `T-749-instant-home-PLAN.md`, approved 2026-12-31, one session per step (a to d in parallel). Step a implemented: B-1161, TESTING T749a.
- Run here: `testDebugUnitTest` 5,313 tests, 0 failed, 3 skipped; `assembleDebug`; check scripts clean. Android Lint not run. **Not device tested.** No website row (diagnostics lines only).
- Numbers: the plan was renumbered to T-749 (a to d = B-1161 to B-1164, TESTING T749a to T749d), because T-742 to T-748 and B-1154 to B-1160 belong to the Sports Hub plans. The branch name keeps t742a. Next free: T-750, B-1165.
- With T-749c: `readHomeSnapshot` then reads with several playlists too, so the reason "several playlists" goes away there.
- Next: device steps of step a in the plan file; then the log decides the order of the other steps.
