# T-108 – Playlist titles in an on-device database instead of working memory

## Goal

Large playlists (500,000+ titles) load fully on TV sticks with little working memory, without the language question and without
the message "The chosen content is too big for this device's memory. Please choose fewer languages.".
Like the well-known IPTV apps, the titles are stored in an SQLite database on the device, and screens read only the titles they
show. The memory the app needs for the playlist then no longer grows with the size of the list.

**Speed is the top priority (maintainer, 2026-12-01).** The rebuild must not make the app slower anywhere, with any list size, and
should make it noticeably faster with large lists. See the section "Speed (mandatory)". It applies to every stage.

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

## Speed (mandatory)

Maintainer requirement: speed is very important. Rules for every stage:

**Rule 0 – no stage may be slower.** Each stage's pull request contains the speed table below for the points it touches, old
path versus new path, measured on the same device with the same playlist. A point that is slower than the baseline blocks the
merge until it is fixed. "Not measured" is allowed only for points the stage does not touch.

### Speed targets

Baseline values are measured in T-108a on the old path and written into this table. Targets apply to a 500,000-title list and to
a small list (about 20,000 titles), on the weakest test device the maintainer has.

| # | What | Target | Baseline (T-108a): no device baseline, see question 7 and "T-108a results" |
|---|---|---|---|
| S1 | App start to the first screen with titles | not slower; with 500,000 titles at least 30 % faster | TBD |
| S2 | Open Movies or Series, open a category: first covers visible | at most 150 ms after the key press, no placeholder on the first screen | TBD |
| S3 | Hold the key down in a grid or row | no placeholder visible at normal key repeat; no frame drop caused by the database | TBD |
| S4 | Search: first results after a typing pause | at most 300 ms with 500,000 titles | TBD |
| S5 | Home: all rows filled | not slower | TBD |
| S6 | Back to the remembered category and title (B-001, B-002) | instant (page kept in memory) | TBD |
| S7 | First load: parse and write (download time excluded) | at most 1.2 × today; reloads not slower | TBD |
| S8 | Change the language choice | at most 2 s, no new parse | TBD |
| S9 | Zapping and player start | unchanged (live channels stay in memory) | TBD |
| S10 | Detail page with sources and language versions (T-099) | not slower | TBD |

### How the speed is reached (design rules)

1. **Never on the main thread:** no database call from the main thread or from composition. Debug builds turn on StrictMode for
   disk reads on the main thread, so a slip shows up at once (debug only, no effect on users).
2. **Keyset paging, no OFFSET:** pages are read with `WHERE (grp, ord) > (?, ?) ORDER BY grp, ord LIMIT n` (same for the other
   sort orders, each with its own index). `OFFSET` on 500,000 rows gets slower the further one scrolls.
3. **Read ahead:** the next and the previous page (at least two screens) are loaded before the focus reaches them. The visible
   pages and their neighbours stay in a small in-memory page cache, so going back and forth never waits.
4. **Precompute at load time, not at display time:** counts per category and language (`meta`), the Home rows (newest, popular,
   by genre, Top lists) as small id lists, the "one card per title across languages" key (T-099) as an indexed column, sort keys
   (normalised title, year, date added). Screens then read finished results.
5. **Bulk write fast:** one transaction per batch, prepared statements reused, indexes created after the insert, WAL journal,
   `synchronous=NORMAL` while loading. The old database stays in use until the new one is complete.
6. **Read only what is shown:** list queries read only the columns a card needs (no episodes, no long texts); episodes and
   language versions are read on the detail page.
7. **Same `Item` objects and stable keys** for cards, so Compose can skip unchanged cards as today (T-096 work stays effective).
8. **Fast start:** the database opens on a background thread; the first screen comes from small precomputed data (live channels,
   Home id lists), never from a scan of the whole table.
9. **One connection, warm statements:** a single shared database connection; the queries of the visible screen are compiled once.
10. **Weak devices first:** measured and tuned on the "Weak device" profile (`DevicePerf`) and the weakest real stick.

### How the speed is measured

- **Timing lines in Diagnostics** (`Diag.note`, numbers only, no addresses): start to first titles, category open, search,
  load parse and write time, and per screen the slowest database query. Added in T-108a to the **old** path first, so the
  baseline exists before anything changes; the new path writes the same lines.
- **Timing lines added (T-108b, first commit, old path):** Settings > Diagnostics > Log, each line starts with "Speed".
  Numbers only; never an address, a title or a search text.

  | Line | Point | Where it is measured |
  |---|---|---|
  | `Speed S1: app start to first titles N ms, M titles` | S1 | process start (`Process.getStartElapsedRealtime`) to the first frame after the first titles were handed to the screens; once per app start. If Android started the process earlier for background work, the wait is included. |
  | `Speed S2: category list filtered and sorted N ms, M titles` | S2 | Movies or Series category: filtering and sorting of the list (the part the database replaces); the screen time is the existing line `Opened Browse: N ms` |
  | `Speed S4: search index built N ms, M titles` | S4 | first search after a load (index built once) |
  | `Speed S4: search N ms, M hits` | S4 | one search after the typing pause (the 250 ms pause is not included) |
  | `Speed S7: list read and parsed N ms, M titles` | S7 | reading the downloaded or stored list and parsing it; download time not included |
  | `Speed S7: stored list written N ms, M titles` | S7 | writing `pl_<key>.bin` |
  | `Speed S8: language choice applied N ms, M titles` | S8 | changing the language choice in Settings, until the new list is shown |

  S5 (Home), S6 (back to the remembered title), S9 (zapping) and S10 (detail page) use the existing lines `Opened Tab 0`,
  `Opened Browse`, `Opened Player` and `Opened Detail` (`ScreenTimer`); S3 (holding a key) needs `dumpsys gfxinfo`.
- **A/B with the switch:** the internal switch (old path / database) makes old and new comparable on the same device and list.
- **Maintainer runs:** same device, same playlist, three runs each, median written into the stage's table in this file.
  Frame drops: `adb shell dumpsys gfxinfo com.ipvio.stream` after scrolling (optional).
- **JVM benchmarks** for the pure logic (row encoding, prefix split, paging maths) in `app/src/test`.

## Stages (subtasks; one new chat each)

| ID | Stage | Main files | Depends on |
|---|---|---|---|
| T-108a | Measure and decide: heap per `Item` and per 100,000 titles today (JVM measurement with a generated list), database size on disk per 100,000 titles with the draft schema. Add the Diagnostics timing lines to the old path and get the baseline S1–S10 from the maintainer. Answer the open questions below. ADR 0007 to "Accepted". Only app change: timing lines. | new JVM test/measurement under `app/src/test`, `docs/adr/0007-*.md`, this file | – |
| T-108b | Storage layer: `CatalogDb` (SQLiteOpenHelper, schema, version), `CatalogWriter` fed by `M3uParser.parseStream`, `CatalogLogic` (pure). Written next to the old cache, switch off, nothing reads it yet. | `Models.kt` (parser hook only), `PlaylistStore.kt` (write call), new `CatalogDb.kt`, `CatalogWriter.kt`, `CatalogLogic.kt` | a |
| T-108c | Read API `Catalog` with all queries listed above, plus JVM tests of `CatalogLogic`. Diagnostics line: database size and row count. | new `Catalog.kt`, `CatalogLogic.kt`, `Diag*` | b |
| T-108d | Live TV from the database into memory at start; all live features unchanged. | `PlaylistStore.kt`, `LiveTab.kt`, `ViewLive.kt` (read only of the list source) | c |
| T-108e | Movies and Series screens page from the database, one screen per pull request: Browse, Categories, Home rows (`HomeScreen`, `HomeParts`, `Billboard`), Search, Detail sources and language versions (`MovieSourcesLogic`, `LangVersions`), then the remaining readers (`Boomer`, `PrivateCats`, `TraktSync`, `ListImportApply`, `RemoteHub`, `RemoteMore`, `DoneListLogic`, `CreditsLogic`, `MultiLogic`, `SportWatch`). | listed files | c (d for mixed screens) |
| T-108f | Load flow on the database: no memory budget, no forced language question (language choice stays as a setting), stop writing `pl_*.bin`, free-disk check with the measured database size, switch on by default. | `PlaylistStore.kt`, `LoadLogic.kt`, `AddPlaylistScreen.kt`, `LoadingOverlay.kt` | e |
| T-108g | Update path and clean-up: first start after the update builds the database from the stored `pl_*.m3u.gz` (no new download); old files deleted only after the database is verified; fallback to the old path on any failure; remove `rawChannels` full list and dead budget code; texts about memory reviewed (UI strings, maintainer decision); docs. | `PlaylistStore.kt`, `PlaylistCacheIO.kt`, `Dict*.kt` (only if the maintainer approves text changes), docs | f |

Each stage: own pull request into `dev`, CI green, device test steps in the stage section of this file, behaviour check, and
the speed table for the points it touches (Rule 0).

## Open questions (maintainer; all answered 2026-12-01)

1. Framework SQLite without Room: **yes** (no new dependency).
2. Live channels stay in memory, only movies and series page from the database: **yes**.
3. Drop `pl_*.m3u.gz` after the switch: **yes**, in T-108g, after the database path has been released once.
4. Language question at the first load: **optional, never forced by memory**.
5. Search (FTS4 or normalised column with `LIKE`): **decided in T-108a by measurement**. Result: neither on its own; recommended
   are packed search keys (see "T-108a results", R5). Needs the maintainer's confirmation.
6. Hidden switch in Diagnostics to turn the database on before T-108f: **yes**. It needs one new UI text in all 14 languages.
7. Which device is the slowest one available for the speed measurements (model, RAM)? **Answered 2026-12-01:** no real old device is available to the maintainer. Only an Android Studio virtual device is available, and its timings are not reliable (fast when started without Android Studio, laggy with it). Consequences:
   - The app **must work on old devices as well as possible**. This is a requirement (maintainer, 2026-12-01).
   - Speed targets are checked against a **low-end profile** (256 MB heap limit, minSdk 24) and by JVM measurements in T-108a. Emulator numbers are only an indication and are not used as proof.
   - Device speed checks stay open until the maintainer or a tester has a real old device. Each stage lists its device steps as usual.

## T-108a results (2026-12-01)

Maintainer instruction for this stage: **no app change**. The Diagnostics timing lines planned for T-108a were therefore not
added (see "Not done in T-108a"). Everything below was measured on the JVM and with Python's `sqlite3` in the cloud workspace,
not on a TV device. Host timings are an indication only; a TV stick is many times slower (factor **unknown**, no device).
Ratios between variants carry over better than absolute numbers.

### How it was measured

- `app/src/test/java/com/ipvio/stream/PlaylistMeasureTest.kt`: generated list (fixed seed), 6 % live, 14 % series, 80 % movies,
  Xtream-shaped addresses (`http://server:8080/movie/user/pass/<id>.mkv`), TMDB poster addresses, pooled categories, quality and
  language, 1–4 word titles with some non-ASCII words. Measures the heap of the `List<Item>` on the JVM and computes the size on
  Android's runtime with a memory model (header 8 bytes, references 4 bytes, alignment 8; strings with only ASCII characters
  1 byte per character on Android 8+, always 2 bytes on Android 7). Series episodes are **not** in this heap measurement.
  Run: `IPVIO_MEASURE=1 IPVIO_MEASURE_DUMP=<file>` (the small tests always run, the large one only with the variable).
- `.claude/scripts/t108a-db-measure.py`: builds the draft database from the written list with SQL that Android 7 understands,
  adds 1–4 seasons with 6–24 episodes per series (37 per series on average, 2.6 million episodes at 500,000 titles), and
  measures size and queries. Page size 4096, WAL, 2 MB page cache, indexes after the insert.
- Kotlin 2.0.21 compiler and JUnit 4.13.2 from the Gradle installation; `Item` taken from `Models.kt` into a stub (Models.kt
  needs other app classes). JDK 21; heap after `System.gc()`.

### R1 – Memory per title today (shown movies, series, live; without episodes)

| | Android 8 and later (model) | Android 7, minSdk 24 (model) | JVM measured (compact strings) | JVM measured (UTF-16, like Android 7) |
|---|---|---|---|---|
| `Item` in the list | 344 B | 501 B | 441 B | 605 B |
| plus cached `mk` (filled by sorting) | 399 B | 569 B | 512 B | 696 B |
| plus search key (`SearchIndex`) | about 44 B | about 60 B | 63 B | 73 B |

Same per-title values at 100,000 and 500,000 titles (the list grows linearly). Cross-check with the app's own measurement in
`LoadLogic.FACTOR` (283,000 titles, 230 MB list × 0.61 = about 496 B per title, with episodes): fits the model.

**Low-end profile (256 MB heap, minSdk 24), today:** the playlist may use 0.40 × 256 MB = 102 MB. At about 630 B per title
(Android 7, with `mk` and search key) that is **about 160,000 titles**; at about 440 B (Android 8+) about 230,000. A 500,000
title list needs about 315 MB (Android 7) or 220 MB (Android 8+) of heap: more than the whole heap. This confirms the analysis.

**Low-end profile, database path (proposal):** what stays in memory at 500,000 titles: live channels 30,000 × 569 B = 17 MB
(Android 7), packed search keys 9 MB (R5; 0 MB on the Java heap if memory-mapped), page cache (about 10 pages of 60 cards)
under 1 MB, Home id lists under 1 MB. **About 27 MB instead of about 315 MB.** At 800,000 titles about 43 MB.
Limit: live channels still grow with their number. A list with 200,000 live channels would need about 115 MB on Android 7,
so T-108d keeps a memory check for the live part.

### R2 – Database size on disk (500,000 titles; 100,000 gives the same per-title values)

| Variant | Size | Per title | Insert | Indexes |
|---|---|---|---|---|
| A: draft (address prefixes split, episodes as table rows) | 211 MB | 423 B | 4.7 s | 2.5 s |
| **B: prefixes split, episodes as one block per series** | **143 MB** | **286 B** | 4.3 s | 1.4 s |
| C: full addresses, episodes as block | 198 MB | 396 B | 4.3 s | 1.4 s |
| D: B plus FTS4 table | 152 MB | 304 B | 5.4 s | 1.4 s |
| E: B without episodes (titles only) | 93 MB | 185 B | 2.4 s | 1.4 s |

- Splitting address prefixes saves 28 % (B against C). Episodes as one block per series (encoded like `EpisodeTable`) saves 32 %
  against one row per episode (B against A). **Decision proposal: variant B.**
- Disk need: about 290 B per title with episodes. During a reload the old database stays in use until the new one is complete,
  so a reload needs about twice that free (about 290 MB at 500,000 titles). The free-space check (criterion 7) must use 2×.
- Today's disk use for comparison: the gzip copy is about 10 % of the list (about 80 B per title with the app's own numbers);
  the database is about 3.5 times larger. Dropping `.m3u.gz` (question 3) gives part of this back.

### R3 – Paging and lookups (variant B, 500,000 titles, host)

| Query | Time |
|---|---|
| First page (60 cards) of a category, index `(kind, grp, ord)` | 0.06 ms |
| Newest movies, page 1 | 0.06 ms |
| Newest movies after 100,000 titles: keyset with `added < ? OR (added = ? AND rowid < ?)` | 4.5 ms |
| same with `OFFSET 100000` | 2.8 ms |
| same with a precomputed unique rank column, `rank_new > ?` | **0.07 ms** (any depth) |
| `OFFSET 400000` on the rank column | 11.5 ms |
| 300 titles by id (favorites, history) | 1.2 ms |
| Counts per category, computed | 26 ms |
| All 30,000 live channels read (into memory) | 110–124 ms |

Findings:
- **Row values do not exist on Android 7** (see R4), and the `OR` form of keyset paging is not faster than `OFFSET`. Every sort
  order that is paged needs a **precomputed unique rank column** with its own index (design rule 4). Then a page takes the same
  time at any depth.
- Counts per category are precomputed into `meta` at load time (planned already; 26 ms on the host is too slow on a stick).
- Reading all live channels takes 110–124 ms on the host (Python, with conversion cost). On a stick this can be well over a second
  and would hurt S1. **Risk for T-108d:** measure there; fallback is a small binary snapshot of the live channels only (the
  existing `PlaylistCacheIO` format), read at start as today.

### R4 – SQLite on Android 7 (minSdk 24)

According to Android's documentation (**not checked on a device**), API 24 and 25 (also Fire OS 6) ship SQLite 3.9.2, API 26
3.18, API 28 3.22. Device makers can ship other versions. Rules for all stages, so the database works on the oldest devices:
- Not allowed: row values `(a, b) > (?, ?)` (3.15), UPSERT `ON CONFLICT DO UPDATE` (3.24), window functions (3.25), `RETURNING`
  (3.35), FTS5, JSON functions. Allowed: partial indexes, `WITHOUT ROWID`, WAL, FTS4, `ANALYZE`.
- FTS4 only with the default "simple" tokenizer on the folded `title_norm` (the "unicode61" tokenizer is **unverified** on
  Android builds).
- Android's `SQLiteDatabase` has no public API to add custom SQL functions, so the fuzzy search of `SearchIndex` (edit distance)
  cannot run inside SQLite.
- The measurement script uses only these features.

### R5 – Search (question 5)

Today's search (`SearchIndex.find`) finds a typed text **anywhere** in the folded title (`contains`), and with fewer than 3 hits
it adds titles with 1–2 typos (edit distance over all titles).

Two runs each, so the values are ranges (run-to-run noise about ±30 %):

| 500,000 titles, all hits | "night" | "amelie" | "the last" | no hit ("xqzv") |
|---|---|---|---|---|
| Today: `SearchIndex` in memory (JVM) | 11–13 ms | 11–13 ms | 10 ms | 62–69 ms (with typo pass) |
| SQL `title_norm LIKE '%…%'` | 56–65 ms | 59–69 ms | 51–60 ms | 41–48 ms |
| FTS4 word-prefix match | 4.9–5.6 ms | 4.9–5.6 ms | 1.6–1.9 ms | 0.02–0.03 ms |
| Packed search keys in memory (JVM) | 6.5–9.2 ms | 10.4–13.0 ms | 8.5–8.7 ms | 2.5–2.7 ms (without typo pass) |

- `LIKE` is about 5 times slower than today's search; on a weak stick this misses S4 (300 ms) with high probability.
- FTS4 is fast but finds only word beginnings: "man" no longer finds "Batman", so results differ from today (criterion 6).
  It also cannot do the typo pass. Disk +6 %.
- **Recommendation: packed search keys.** The folded titles of movies and series as one UTF-8 byte block plus 4 bytes per title
  (19 B per title measured, 9 MB at 500,000 titles, the same on Android 7 and 8+, against about 60 B per title today). Same
  results as today, including the typo pass, and about as fast as today. Written at load time as a file next to the database
  (new name, e.g. `pl_<key>.keys`) and read or memory-mapped when the search opens; memory-mapping keeps it off the Java heap
  (speed of memory-mapped reads on Android **unverified**, to measure in T-108c). This is a third option beyond the two in
  question 5, so it needs the maintainer's confirmation.

### R6 – Write speed (S7)

Variant B: 4.3 s insert plus 1.4 s indexes for 500,000 titles and 2.6 million episodes on the host. Not comparable with today's
parse time without a device. Precomputing rank columns adds about 2.6 s on the host per sort order (measured with a separate
`UPDATE`; writing the rank in the insert pass is cheaper and is the plan for T-108b). S7 stays open until a device measurement.

### Proposed final schema (to confirm before T-108b)

- `item`: as in the draft, plus one unique rank column per paged sort order (at least `rank_title`, `rank_new`, `rank_year`),
  `ord` per category, `merge_key` for one card per title across languages (T-099). Indexes: `id` (unique), `(kind, grp, ord)`,
  `(kind, lang)`, `(kind, rank_*)` per order, `tmdb` (partial, not null), `merge_key`.
- `episodes(series INTEGER PRIMARY KEY, pre INT, data BLOB)`: one compact block per series instead of one row per episode.
- `prefix`, `grp`, `meta` as in the draft; counts per category and language in `meta`.
- No FTS4 table; search through packed keys (R5).
- SQL limited to SQLite 3.9.2 (R4).

### Decisions after T-108a (2026-12-01)

The maintainer left these choices to the assistant ("you decide"). Decided as recommended:
1. **Schema:** the proposed final schema above is used in T-108b (episodes as one block per series, address prefixes split,
   rank columns per paged sort order, counts in `meta`, SQL limited to SQLite 3.9.2).
2. **Search:** packed search keys (R5), no FTS4 table, no `LIKE` search. Memory-mapping is measured in T-108c; if it is slow,
   the keys are read into one byte array (9 MB at 500,000 titles).
3. **Timing lines:** added as the first commit of T-108b (Diagnostics, numbers only, no addresses), on the old path first.
4. **Heap sizes of users:** optional; T-108b does not wait for them.

ADR 0007 is "Accepted" with these decisions.

### Not done in T-108a

- **Diagnostics timing lines** (S1–S10 on the old path): not added, because the maintainer asked for no app change in this
  stage. Without them and without a real old device there is no device baseline. Proposal: add the timing lines as the first
  commit of T-108b (small, numbers only, no addresses), so that testers with real devices can send them.
- **Device numbers S1–S10:** none (question 7). Emulator numbers are not used as proof.
- **Heap sizes of affected users:** the maintainer is asked for one or two Diagnostics lines "Memory budget … MB, heap … MB"
  from users who see the message.
- **ADR 0007** stays "Proposed" until the maintainer confirms the schema and R5.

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
10. Speed: every point S1–S10 meets its target on the slowest test device, with the measured numbers in this file (Rule 0).

## Risks

- **Size of the change:** 54 files read `List<Item>`. Mitigation: stages, switch off until T-108f, one screen per pull request.
- **Disk use:** the database is larger than the gzip copy. On sticks with little free storage this could cause a real "not enough
  storage" error. Mitigation: prefix tables, measure in T-108a, free-space check (criterion 7), drop `.m3u.gz` (question 3).
- **Speed (highest risk for the maintainer):** paging can show placeholders while scrolling and queries can be slower than a list
  in memory, above all on weak sticks and for screens that today compute over all titles (Popular, Top lists, genres, T-099).
  Mitigation: section "Speed (mandatory)" – design rules 1–10, baseline first, Rule 0 per stage. The focus-restoring behaviour
  (B-001, B-002, B-003) needs the page that contains the remembered title (kept in the page cache).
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
- T-108a (2026-12-01): `PlaylistMeasureTest` 5/5 small tests passed; large measurement run with `IPVIO_MEASURE=1` (results in
  "T-108a results"); `t108a-db-measure.py` run at 100,000 and 500,000 titles. Run locally with the Kotlin 2.0.21 compiler from
  the Gradle installation and a stub of `Item`; not run through Gradle. No device test. Behaviour check: see WORK_STATE.
- Stages T-108b to T-108g: not run.

## Status

Needs maintainer approval before implementation of each stage (storage format, IPTV core, CLAUDE.md sections 5 and 6).
Option C approved in principle by the maintainer on 2026-12-01. T-108a done (measurements, no app change); decisions recorded in
"Decisions after T-108a". Next: T-108b (first commit: timing lines).
