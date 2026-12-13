# T-273: Xtream categories in parallel up to the account limit (T-271 package P5)

- **Status:** planned
- **Depends on:** T-272.

## Goal
Read `max_connections` from the `user_info` already fetched in `XtreamApi.verify`. Workers = max_connections clamped to 1..3, 3 if unknown (reference `_categoryConcurrency`, `_warmCategories`). Apply it to the per-category path and to the three parallel kind requests (an account with 1 connection must not get 3 parallel requests). Failed category: retry at most twice. Logic in a `*Logic.kt` with JVM tests. Diag counters: number of workers, max_connections (number only), refused requests. No login data in logs.

## Approval and decisions (maintainer, 2026-12-13)

- The maintainer approved the database rebuild after T-271 and delegated the decisions: "decide everything important", copying VesperTV code is allowed where needed (keep a KDoc origin line for verbatim ports, GPL-3.0-only).
- Decisions taken from the T-271 open questions: (1) the baseline is measured by the maintainer on device with the existing Diag start/load lines, before and after this update; (2) a one-time background database build on first start is acceptable for existing users; (3) the Xtream direct write (T-274) is done in this series, last, and only if T-272 and T-273 are green; otherwise it is left open.
- Still not allowed: deleting or renaming any existing user file (`pl_<key>.bin`, `pl_<key>.m3u.gz` stay; cleanup P7 stays off for at least one release), new or upgraded dependencies (framework SQLiteOpenHelper only), backup JSON changes, renaming SharedPreferences names or keys. A new preference key only if unavoidable, documented in the task file and in docs/ (protected area).
- The runtime fallback to the memory path (`DbFailed`) and the rollback switch `CatalogSwitch.DB_MODE` stay.
- Plan and facts: docs/tasks/T-271-playlist-database-plan.md, ADR docs/adr/0008-playlist-database-default.md (set to Accepted by T-272).

## Test results
-
