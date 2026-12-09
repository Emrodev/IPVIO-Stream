# T-166: Whole playlist is re-read on every app start (issue #217)

**Status:** analysed, plan only. Not implemented: the cause is not confirmed; the code that decides the start load is in the protected storage and cache area (CLAUDE.md sections 5 and 6). Needs the maintainer's diagnostics and a decision.
**Issue:** #217, "Bug: whole playlist is re-read on every app start". Expected: the stored playlist is used at start and refreshed only when asked or at the configured refresh.
**Behaviour entries:** none for the start load yet; a new entry is needed with the fix.

## Goal

At an app start with a stored playlist the app shows the stored list and downloads the playlist only when the refresh plan says it is due.

## Checked on origin/dev (a791ba3)

- Start path: `MainActivity.kt` (`LaunchedEffect(Unit)`, about line 338). It computes `skip = !SettingsLogic.refreshDue(plan, lastRefresh, now, zone)` and calls `PlaylistStore.load(ctx, u, false, skip, startup = true)`.
- Plan: `SettingsLogic.refreshDue` (mode 2 = daily at a set hour, mode 1 = every N hours, mode 0 = every start, mode 4 = by hand). The default is daily (`General.DEFAULT_REFRESH_MODE = 2`). With daily, a refresh done today after the set hour means no download at the next start. This logic looks right when read alone.
- Last refresh: `PlaylistRefresh.lastFor` and `markFor` are consistent (the general value for lists without their own plan). `markFor` runs only after a load with `skip == false`.
- Cache use: `PlaylistStore.loadInner` (about line 2581) takes the stored list through `fromLocal`. With `skip` set, the network is not used when `fromLocal` returns `Local.OK`. But `fromLocal` returns `Local.NONE` in several cases, and then the playlist is downloaded even with `skip` set:
  1. the stored list (`.bin`) is missing, unreadable, or has no language counts, or it is "too big" (`legacyTooBig`);
  2. the language choice differs from the stored one (`head.hidden != hidden`);
  3. database mode: `CatalogModeLogic.start` returns `DOWNLOAD` when no stored list exists, or `setDbMarker(0)` is written in that branch;
  4. `skipNetworkWhenCached` is true but the stored `.bin` is not used and no `.gz` exists (`if (!useGz || !gz.exists()) return Local.NONE`).
- Mode 0 ("every start") is a real user setting. A user who picked it gets a download at every start by design. The migration in `General.kt` (line 153) only moves users who never chose a mode.

## Candidate causes (not confirmed)

- A: the user has mode 0 ("every start") set. This is by design; the issue would then be a question of the UI wording.
- B: one of the `fromLocal` cases above is true at every start (for example the stored list is always "too big" or its language counts never match), so the cache is never used.
- C: database mode (T-108g): the start always takes the `DOWNLOAD` branch.

## What to check first (no code change)

1. Settings > Playlist > refresh: which mode is shown for the reporter's playlist (mode 0 "every start" is the expected reading).
2. Settings > Diagnostics: the start log. A line `cache` with the playlist summary means the stored list was used; a `parsed` line without a `cache` line before it means the cache was not used (case B or C).
3. `Diag.note` line "Start: stored list ... read in ... ms" appears only when the cache is used.

## Options

**A: no code change if the mode is 0.** Answer the reporter with the setting. Smallest, no risk.

**B: fix the cache case that fails (after the check above).** Likely in `PlaylistStore.fromLocal` or `loadInner`. The storage format and the cache files are protected; the fix must keep the file names and formats (CLAUDE.md section 5). A small change in the decision of `loadInner` is possible, but it needs the log first.

**C: a new start rule ("use the stored list at start, never download unless due or by hand").** Already the design; no new rule needed.

## Affected files (for B)

- `app/src/main/java/com/ipvio/stream/PlaylistStore.kt` (`loadInner`, `fromLocal`).
- `app/src/main/java/com/ipvio/stream/CatalogModeLogic.kt` (`start`), if database mode is the case.
- `app/src/main/java/com/ipvio/stream/MainActivity.kt` (start call, about line 338).
- Test: `app/src/test/java/com/ipvio/stream/` for the decision if it is moved into a pure function.

## Risks

- Storage and cache formats are protected; a change of the start decision must not rewrite the stored list.
- A wrong "skip" could show an old list for days: the refresh plan has to stay the rule.

## Open questions for the maintainer

1. Which refresh mode does the reporter use (see check 1)?
2. Can the reporter send the Diagnostics start log (the lines "cache" and "parsed", with the playlist type and the database mode on or off)?
3. Is the database mode on for the reporter?

## Test steps for the maintainer

1. Add a playlist, let it load once, set the refresh to "daily" (mode 2) with a set hour before now.
2. Close the app and reopen it: the stored list shows, the Diagnostics start log has a `cache` line and no `parsed` line.
3. Repeat with mode 0: a download at each start is expected.

## Documentation needed after a decision

- `docs/BEHAVIOUR-REGISTER.md` (start load), `CHANGELOG.md`, `docs/PLAYLIST` notes if the start rule changes.

## Test results

- Checks run: code read on `origin/dev` (a791ba3). No build, no JVM test, no device test (no Android SDK or device here).
