# T-108 – Playlist titles in an on-device database instead of working memory

## Goal

Large playlists (500,000+ titles) load fully on TV sticks with little working memory, without the language question and without
the message "The chosen content is too big for this device's memory. Please choose fewer languages.".
Like the well-known IPTV apps, the titles are stored in an SQLite database on the device, and screens read only the titles they
show. The memory the app needs for the playlist then no longer grows with the size of the list.

Maintainer decision (2026-12-01): option C of the analysis below, the full solution, on branch `feature/T-108-playlist-database`.

## Analysis (2026-12-01, facts from the code on `dev` c5707f3)

- The message users report is about the Java heap (RAM), not about storage. It is `PlaylistStore.MSG_TOO_BIG`
  (`PlaylistStore.kt:293`), raised by `buildOnce` when `LoadLogic.estimate` > `budget()` and by `guard()` when the heap is
  85 % full (`ParseStop`). In German the same word means memory and storage, so users read the text as "disk full".
- Budget: `LoadLogic.budget(maxHeap) = maxHeap * 0.40 / 0.65`. Heap 256 MB → about 157 MB of list; 512 MB → about 315 MB.
  `android:largeHeap="true"` is already set.
- Every shown title is one `Item` (`Models.kt:125`) in `PlaylistStore.rawChannels` (one `List<Item>`), with full `String`s for
  id, title, url (contains server, user, password), logo, group, plus the cached `mk`. Rough estimate 400–500 bytes per title
  (**unverified**, to be measured in T-108a). Episodes are already compact (`EpisodeTable`).
- Disk: the whole list is already stored gzip-compressed (`pl_<key>.m3u.gz`, about 10 %) plus the shown titles in
  `pl_<key>.bin` (`PlaylistCacheIO`, version 7). There is no database in the app (ADR 0003).
- Xtream logins are fetched via `player_api.php` and written as a get.php-format list (`XtreamApi.kt`); Stalker and M3U also end
  in the same parser (`M3uParser.parseStream`). So there is one parse path to feed a database.
- `List<Item>` is used in 54 source files. Most used: `HomeScreen.kt` (28), `PlaylistStore.kt` (20), `CategoriesScreen.kt` (17),
  `BrowseScreen.kt` (13), `SearchScreen.kt` (10), `LiveTab.kt` (10), `Boomer.kt` (10), `HomeParts.kt` (9), `LiveBundle.kt` (8).
  `PlaylistStore.channels` is read in 14 files.
- Item ids are `url.hashCode().toString()` (movies, live) and `"s_" + key` (series). Favorites, history, resume positions,
  "My list", Trakt and backups store these ids. **They must stay identical.**
- `minSdk = 24`, `targetSdk = 37`.

How other apps do it (closed source, so **unverified** in their code; commonly known behaviour): titles in SQLite, screens page
through the rows they show; Xtream apps often load one category at a time through the API. RAM use stays flat with list size.

## Design (proposal, to be confirmed in T-108a)

- **Database:** Android's built-in SQLite through `SQLiteOpenHelper` (framework API, no new dependency). Room would be a new
  dependency with an annotation processor (CLAUDE.md section 6) and is not needed.
- **One database file per playlist:** new file `pl_<key>.db` in `filesDir` (same `key(url)` as the existing files). No existing
  file, SharedPreferences name or key is renamed. The database is a cache of the provider's list: it is rebuilt from the provider
  and is **not** part of the backup (`Backup.kt` `NAMES` unchanged).
- **Tables (draft):**
  - `item(rowid, id TEXT, kind INT, title TEXT, title_norm TEXT, year INT, url_pre INT, url_suf TEXT, logo_pre INT, logo_suf TEXT,
    grp INT, quality TEXT, tvg_id TEXT, lang TEXT, src INT, added INT, tmdb INT, ord INT)`
  - `prefix(id INT, text TEXT)` – shared beginnings of stream and logo addresses (server/user/password once per playlist, like
    `EpisodeTable`), so the file stays small.
  - `grp(id INT, name TEXT, kind INT, lang TEXT, ord INT)` – categories with provider order.
  - `episode(series_rowid, season, num, title, url_pre, url_suf, quality, ...)` or the existing compact episode block as a BLOB
    (decide in T-108a by measurement).
  - `meta(key, value)` – language counts and bytes, EPG addresses, catchup info, parse report, format version.
  - Indexes: `id` (unique), `(kind, grp, ord)`, `(kind, lang)`, `tmdb`, `title_norm`. Search: FTS4 table or `title_norm LIKE`
    (FTS5 is **unverified** on Android 7 platform SQLite; FTS4 is available).
- **Write:** the parser hands entries in batches (e.g. 5,000 per transaction) to a `CatalogWriter` instead of collecting a list.
  Built into a temporary file and renamed when complete, so a crash or power loss never leaves a half list in use.
  All languages are written (with `lang`), so changing the language choice is a query, not a new parse.
- **Read:** a `Catalog` object with queries the screens need: categories per kind, a page of a category in the provider's or a
  sorted order, counts, title by id, titles by a set of ids (favorites, history, My list), search, rows for Home (newest, by TMDB
  id, by genre ids), language versions of a title (T-099). Filters (hidden languages, parental control, broken titles, ignored
  categories) become `WHERE` conditions where possible.
- **Live channels stay in memory** (proposal): they are usually a small part of the list and are read by EPG matching, zapping,
  the player guide, Sports Hub, live stills and Live TV genres on every frame or tick. They are loaded from the database into
  the existing `List<Item>` at start. Only movies and series (the bulk) move to paging.
- **Pure logic stays testable:** row encoding, prefix split and join, query building and paging maths go into `*Logic.kt` files
  without Android imports (CLAUDE.md section 17).
- **Switch during the work:** an internal switch (default off) chooses the old path (`List<Item>`) or the database. Every stage
  can be merged into `dev` and released without changing what users see, until T-108f turns it on.

## Stages (subtasks; one new chat each)

| ID | Stage | Main files | Depends on |
|---|---|---|---|
| T-108a | Measure and decide: heap per `Item` and per 100,000 titles today (JVM measurement with a generated list), database size on disk per 100,000 titles with the draft schema, start time to first screen today. Answer the open questions below. ADR 0007 to "Accepted". No app change. | new JVM test/measurement under `app/src/test`, `docs/adr/0007-*.md`, this file | – |
| T-108b | Storage layer: `CatalogDb` (SQLiteOpenHelper, schema, version), `CatalogWriter` fed by `M3uParser.parseStream`, `CatalogLogic` (pure). Written next to the old cache, switch off, nothing reads it yet. | `Models.kt` (parser hook only), `PlaylistStore.kt` (write call), new `CatalogDb.kt`, `CatalogWriter.kt`, `CatalogLogic.kt` | a |
| T-108c | Read API `Catalog` with all queries listed above, plus JVM tests of `CatalogLogic`. Diagnostics line: database size and row count. | new `Catalog.kt`, `CatalogLogic.kt`, `Diag*` | b |
| T-108d | Live TV from the database into memory at start; all live features unchanged. | `PlaylistStore.kt`, `LiveTab.kt`, `ViewLive.kt` (read only of the list source) | c |
| T-108e | Movies and Series screens page from the database, one screen per pull request: Browse, Categories, Home rows (`HomeScreen`, `HomeParts`, `Billboard`), Search, Detail sources and language versions (`MovieSourcesLogic`, `LangVersions`), then the remaining readers (`Boomer`, `PrivateCats`, `TraktSync`, `ListImportApply`, `RemoteHub`, `RemoteMore`, `DoneListLogic`, `CreditsLogic`, `MultiLogic`, `SportWatch`). | listed files | c (d for mixed screens) |
| T-108f | Load flow on the database: no memory budget, no forced language question (language choice stays as a setting), stop writing `pl_*.bin`, free-disk check with the measured database size, switch on by default. | `PlaylistStore.kt`, `LoadLogic.kt`, `AddPlaylistScreen.kt`, `LoadingOverlay.kt` | e |
| T-108g | Update path and clean-up: first start after the update builds the database from the stored `pl_*.m3u.gz` (no new download); old files deleted only after the database is verified; fallback to the old path on any failure; remove `rawChannels` full list and dead budget code; texts about memory reviewed (UI strings, maintainer decision); docs. | `PlaylistStore.kt`, `PlaylistCacheIO.kt`, `Dict*.kt` (only if the maintainer approves text changes), docs | f |

Each stage: own pull request into `dev`, CI green, device test steps in the stage section of this file, behaviour check.

## Open questions (maintainer, answer in T-108a)

1. Framework SQLite without Room (recommended, no new dependency) – yes?
2. Live channels stay in memory, only movies and series page from the database (recommended) – yes?
3. After the switch: drop `pl_*.m3u.gz`, since the database holds all languages (saves disk; a new language choice needs no new
   download either way)? Recommended: yes, in T-108g, after the database path has been released once.
4. The language question at the first load: keep it as an optional step ("Which languages do you want to see?") or remove it?
   Recommended: optional, never forced by memory.
5. Search: FTS4 full-text index (faster, larger file) or a normalised title column with `LIKE` (smaller, slower on 500,000 rows)?
   Decide by measurement in T-108a.
6. Testing before release: a hidden switch in Diagnostics so the maintainer and testers can turn the database on before T-108f?
   This would need one new UI text (all 14 languages).

## Changes

TBD per stage (see the table). This planning step changes only documentation:
- `docs/tasks/T-108-playlist-database.md` (this file), `docs/adr/0007-playlist-titles-in-sqlite.md`, `docs/adr/README.md`,
  `docs/tasks/WORK_STATE.md`, `CHANGELOG.md` (one internal line).

## Not changed

- SharedPreferences names and keys, stored file names `pl_<key>.bin`, `.m3u.gz`, `.m3u`, `.part`, `.info` (old files are read for
  the update path and only deleted in T-108g after approval), backup JSON keys and `Backup.kt` `NAMES`.
- Item ids (`url.hashCode().toString()`, `"s_" + key`) – favorites, history, resume positions, My list, Trakt depend on them.
- `PlayerScreen.kt`, EPG parsing, Xtream/Stalker/M3U download and API code (they keep producing the same list text).
- Phone-remote routes, manifest components, UI strings (unless approved in T-108g).

## Acceptance criteria

1. A playlist with 500,000 titles (and one with 800,000) loads completely on a device with a 256 MB heap limit, without the
   language question and without "too big for this device's memory".
2. Heap used by movies and series after the load does not grow with the list size (measured on 100,000 and 500,000 titles;
   target values set in T-108a).
3. Favorites, history, resume positions, My list, Trakt and backups work unchanged after the update (same ids).
4. Updating from 1.5.x keeps all data and does not download the playlist again (database built from `pl_*.m3u.gz`).
5. Time from app start to the first screen with titles is not slower than today (measured before in T-108a and after in T-108f).
6. Search, category order, sort orders, language filter, parental control, broken-title filter, ignored categories, one card per
   title across languages (T-099) and multi-playlist view give the same results as the old path on the same list.
7. Before a load, the free disk space is checked against the expected database size; a full disk gives the existing "Not enough
   free storage" message, never a crash or a half list.
8. A crash or power loss during the load leaves the previous database in use.
9. Every touched entry of `docs/BEHAVIOUR-REGISTER.md` passes (at least B-001, B-002, B-003, B-005, B-006, B-012, B-013, B-015,
   B-026, B-033, B-034, B-037, B-038, B-039, B-040, B-041 to B-045); new entries for the new behaviour.

## Risks

- **Size of the change:** 54 files read `List<Item>`. Mitigation: stages, switch off until T-108f, one screen per pull request.
- **Disk use:** the database is larger than the gzip copy. On sticks with little free storage this could cause a real "not enough
  storage" error. Mitigation: prefix tables, measure in T-108a, free-space check (criterion 7), drop `.m3u.gz` (question 3).
- **Speed:** queries on the main thread would stutter on weak devices. All queries run off the main thread; pages are small; the
  focus-restoring behaviour (B-001, B-002, B-003) needs the page that contains the remembered title.
- **Writing speed:** inserting 500,000 rows on a slow stick can take longer than building the list in memory. Batched
  transactions, indexes created after the insert, measured in T-108b.
- **Data loss on update:** old cache files are kept until the database is verified (T-108g).
- **Profiles and several playlists shown at once (`src`):** to be checked in T-108c; **unverified** how profiles map to playlist
  files today.
- **ADR 0003** ("no database") is superseded for playlist titles only; user data stays in SharedPreferences.

## Documentation

`docs/adr/0007-playlist-titles-in-sqlite.md` (new), `docs/ARCHITECTURE.md` (storage chapter), `docs/IPTV.md` (load flow),
`docs/TESTING.md` (new tests), `docs/TECH-DEBT.md`, `docs/BEHAVIOUR-REGISTER.md`, `CHANGELOG.md` per stage.

## Test results

- Planning step: no app code changed. Behaviour check: not needed for documentation only (no marker touched); not run.
- Stages T-108a to T-108g: not run.

## Status

Needs maintainer approval before implementation of each stage (storage format, IPTV core, CLAUDE.md sections 5 and 6).
Option C approved in principle by the maintainer on 2026-12-01. Planned. Next: T-108a.
