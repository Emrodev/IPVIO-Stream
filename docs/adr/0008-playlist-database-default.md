# ADR 0008: Playlist database as the default for every playlist

## Status

Proposed (2026-12-13, task T-271, plan only). Not decided: needs the maintainer's approval for the storage change (CLAUDE.md section 6). Extends ADR 0007.

## Context

- ADR 0007 added the playlist database (`pl_<key>.db`, framework SQLite, no new dependency). It is on (`CatalogSwitch.DB_MODE = true`) but release builds use it only when the shown titles do not fit the memory budget; the debug build forces it.
- Every other playlist uses the memory mode: all titles as one `List<Item>` in `pl_<key>.bin`, with the stored list `pl_<key>.m3u.gz`. Every screen therefore has a memory path and a database path.
- Issues #217 (the whole playlist is read again on every start) and #367 (list and auto genres lost after the TV is powered off) point at the start source and at the cache, which the memory mode depends on.
- Xtream loads through an intermediate get.php-format text list and a parser pass before the database writer runs. The account's connection limit is not read; live, movies and series are requested in parallel.
- Reference: the open-source app VesperTV keeps its catalog in SQLite for every playlist, writes per category in batches, loads Xtream lists in one request, and limits parallel category requests to the account's connection limit (read only; no code copied by this ADR).

## Decision (proposed)

1. The database is the storage of every playlist's titles, in every build and for every size. Memory keeps the window of ADR 0007.
2. Start uses the stored window and a verified database; the database opens lazily. The list is not rebuilt in memory at start.
3. Existing users migrate without deleting or renaming any file: the database is built once from the stored whole list (no download) or at the next load.
4. The runtime fallback to the memory path and the switch `CatalogSwitch.DB_MODE` stay for the first release as the rollback.
5. Xtream movies and series go into the database without the intermediate text list (later step, IPTV core, own approval). Category requests use as many connections as the account allows, at most 3, 3 when unknown.
6. Old files are cleaned up only one release later (`CLEANUP_OLD_FILES`).
7. No new dependency. Room or any other database library is not part of this decision and would need its own approval.

## Consequences

- One path to test and maintain; no memory budget question for titles.
- A first start after the update builds a database: time and disk use, visible to existing users.
- Small lists pay the write cost they did not pay before; this must be measured against the baseline (rule 0 of T-108).
- Rollback stays possible because the old files stay.
- Open: exact keys for the marker (the existing `pl_db_<key>` is expected to be enough), profile sharing of a database file, the `max_connections` field of our providers (unverified).
- Details, packages, risks and measurement points: `docs/tasks/T-271-playlist-database-plan.md`.
