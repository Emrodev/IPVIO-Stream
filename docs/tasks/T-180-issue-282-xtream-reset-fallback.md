# T-180 – Xtream: fall back to the API when get.php is reset (issue #282)

Status: **IMPLEMENTED, not compiled, not tested.** Approved by the maintainer (IPTV core, CLAUDE.md section 6), no helper wanted.

## Goal
An Xtream account whose `get.php` resets the connection but whose `player_api.php` works must load through the API.

## Cause (read in code)
`downloadList` calls `cl.execute()` without catching `IOException`. The Xtream branch of `download` caught only `PlaylistError` and
`IncompleteDownload`, so a reset escaped, never reached `apiInstead`, and `downloadWithRetry` repeated get.php three times.

## Change
- `PlaylistStore.kt`: Xtream branch also catches `IOException` and calls `apiInstead`. `apiInstead` takes `first: Exception`
  so the original `IOException` is rethrown (same retry and message path as before) if the API fails too.
- Cancel: `apiInstead` checks `cancelled()` first and throws `CancellationException`; `CancellationException` is not an `IOException`.
- Marker `xt_api_<key>`: set only after the API succeeds, so the next start uses the API directly; if the API fails, nothing is stored.

## Affected files
`PlaylistStore.kt`, `docs/BEHAVIOUR-REGISTER.md` (B-180), `CHANGELOG.md`, this file, `docs/tasks/WORK_STATE.md`.

## Tests
No pure-logic helper (the decision is the order of the catch clauses); device steps in B-180. Not run: Gradle, JUnit, device.

## Risks / open
- A short network blip where get.php resets and the API succeeds pins the login to the API (as already happens after a `PlaylistError`).
- `apiOrList` has the same uncaught `IOException` on its get.php fallback; out of scope.
- IDs T-180/B-180 chosen to avoid clashes with unmerged branches (T-178, B-179 exist elsewhere).
