# T-272: Playlist database as the default (T-271 packages P1, P2, P3)

- **Status:** planned
- **Depends on:** T-271 (plan). Before T-273, T-274.

## Goal
- P1: `CatalogModeLogic.useDatabase` returns true for every playlist in release builds; the memory budget path stays as fallback.
- P2: start from the window file and open the database lazily; for small lists the window may equal the whole list; no rebuild of `List<Item>` from the database at start.
- P3: migration of existing users: a playlist in memory mode builds its database once in the background from `pl_<key>.m3u.gz` (`BUILD_FROM_STORED`), storage check `enoughStorage`, no file deleted, the `.bin` list shown meanwhile.

## Acceptance criteria
- JVM tests for the mode decision and the start decision (existing `CatalogModeLogic` tests extended).
- Ids unchanged (`url.hashCode()`, `"s_" + key`): favourites, history and resume points still match.
- Register entry (not device tested), ADR 0008 set to Accepted, PLAYLIST/ARCHITECTURE docs updated.

## Approval and decisions (maintainer, 2026-12-13)

- The maintainer approved the database rebuild after T-271 and delegated the decisions: "decide everything important", copying VesperTV code is allowed where needed (keep a KDoc origin line for verbatim ports, GPL-3.0-only).
- Decisions taken from the T-271 open questions: (1) the baseline is measured by the maintainer on device with the existing Diag start/load lines, before and after this update; (2) a one-time background database build on first start is acceptable for existing users; (3) the Xtream direct write (T-274) is done in this series, last, and only if T-272 and T-273 are green; otherwise it is left open.
- Still not allowed: deleting or renaming any existing user file (`pl_<key>.bin`, `pl_<key>.m3u.gz` stay; cleanup P7 stays off for at least one release), new or upgraded dependencies (framework SQLiteOpenHelper only), backup JSON changes, renaming SharedPreferences names or keys. A new preference key only if unavoidable, documented in the task file and in docs/ (protected area).
- The runtime fallback to the memory path (`DbFailed`) and the rollback switch `CatalogSwitch.DB_MODE` stay.
- Plan and facts: docs/tasks/T-271-playlist-database-plan.md, ADR docs/adr/0008-playlist-database-default.md (set to Accepted by T-272).

## Test results
-
