# T-276 Smart categories: Anime, Kids, Animation (PLAN)

GitHub issue: #466.

Status: **plan approved** (maintainer, 14 Dec 2026: decisions D1 to D10 as recommended). Nothing is implemented yet.
Next: T-276a. T-276e and T-276f start only after `claude/vesper-refactor` is merged into `dev`.

Source: feature wish "Smart Content Classification – Anime, Kids & Animation" (priority high; focus performance,
customization, user control).

## 1. Goal

Movies and series of the playlist are sorted into three independent extra categories, **Anime**, **Kids** and
**Animation**, from TMDB data. A title can be in several of them (Pokémon = Anime + Kids, Toy Story = Animation + Kids);
Anime never means Kids by itself. The categories are opt-in, need the user's own TMDB key, can be switched per category,
can be kept out of the regular Movies, Series and search lists, and can be corrected by hand. The playlist itself is
never changed.

## 2. Analysis: what exists (checked in the code, 14 Dec 2026)

Re-checked on 14 Dec 2026 against `claude/vesper-refactor` at `a0ef9fa2` (not merged into `dev` yet): that branch does not
change `Meta.kt`, `Classifier` (`Store.kt`), `ClassifierLogic.kt`, `BrowseDb*`, `MenuLogic.kt`, `Sidebar.kt`, search,
`DetailScreen.kt`, `SettingsHub.kt` or `Backup.kt`. It changes `CatalogDb.kt` (`CatalogSwitch.everyPlaylist`),
`CatalogModeLogic.kt`, `PlaylistStore.kt` and `HomeScreen.kt` (home index, T-264). Task, register, test and ADR numbers
checked over all remote branches: T-276, B-286, T106 and ADR 0009 are still free.

| Topic | Finding | Consequence |
|---|---|---|
| TMDB integration | One client: `MetaRepo` in `Meta.kt` (search, `fillCountry` details call, `extended` for the detail page), gate `Semaphore(6)`, request counter. Key: `Config.TMDB_KEY`; release builds ship no key (`release.yml` has none), so "TMDB on" = the user's own key (`MetaRepo.enabled()`). | Reuse `MetaRepo`, no second service. Gate on `MetaRepo.enabled()`. |
| Data already cached per title | `Meta.genreIds`, `Meta.lang` (original_language), `Meta.countries` (origin_country / production_countries), `Meta.tmdbId`, age ratings only on the detail page (`ageByCountry`). Stored in `filesDir/meta3/` and the slim index `_slim.idx`. | Genre 16 (Animation), 10762 (Kids, TV), 10751 (Family), language and country are on the device for every matched title **without a single new request**. |
| Missing signals | Keywords and production companies are not requested and not stored. | Need `append_to_response=keywords` on the details call (no extra request for new titles) and a one-time catch-up for titles already done (see 5.3). |
| Pass and the database window | `Classifier.restart(ctx, all)` is fed the in-memory list (`MainActivity` `LaunchedOnList`). With the database default (ADR 0008) a list that fits memory is held whole (`WHOLE_FACTOR`), but a large list keeps only the window, and genres already use only the window there (ADR 0007, documented limit). | Smart categories would inherit this limit: titles outside the window would never be classified. Decision D10. |
| Background pass | `Classifier` in `Store.kt` ("genre detection", T-093, T-233): batches, pause while playing (`AppNav.playing`), `Calm.await`, `CalmLogic` pauses, heap guard (`Mem.heapTight`), limit 60,000 titles, restart on list change, state in `ClassifierLogic` (NEW / NOT_FOUND / NO_COUNTRY / DONE), only new titles are queried. | Smart categories ride on this pass: no own scan at start, no own scheduler. WorkManager is **not** needed (the Classifier does not use it either). |
| Existing "Anime" genre | `Genres.categoriesOf`: Animation genre + Japanese language = genre chip "Anime", else "Animation". Used in Browse genre filter, Home rows, phone remote (`RemoteBrowse.kt`). | Keep unchanged in phase 1 (protected behaviour). Aligning it with the new score is a separate decision (D6). |
| Database | No Room. Plain `SQLiteOpenHelper` (`CatalogDb.kt`, `Catalog.kt`, `BrowseDb`, ADR 0007 "playlist titles in SQLite"). | Store classification in its own SQLite file with `SQLiteOpenHelper`. Room would be a new dependency plus a KSP Gradle plugin (section 6); recommended: no Room (D1). |
| Title identity | `Item.mk` = `kind|title lower case|year`; stream ids come from `IdAlias` (T-170). | Classification and overrides are keyed by `mk` (survives a new playlist login and stream id changes) and store the TMDB id in its own column. Stream ids and TMDB ids stay separate. |
| Sidebar | `MenuLogic` (ids 0..12, `COUNT = 13`, `DEFAULT_ORDER`, `DEFAULT_HIDDEN`), `Sidebar.kt` `MENU_LABELS`, Settings > Menu. `parseOrder` inserts new ids before Settings. | Three new ids (13, 14, 15). Their visibility is also gated by the smart-category switches, so existing users see nothing new until they opt in. |
| Search | `SearchLogic.find`, `SearchScreen.kt`; database mode has its own path (`BrowseDb`, `Catalog`). | Filter is applied after the match, from an in-memory flag map. |
| Database mode | On `dev`: large playlists keep titles in `pl_<key>.db` and page from it (`BrowseDbLogic`). On `claude/vesper-refactor` (T-272, ADR 0008, CI green, not merged into `dev` on 14 Dec): the database is the storage of **every** playlist. Table `item` has `kind` and `merge_key`; `kind` + `merge_key` is the same group as `Item.mk`. | The database path is the **main path**, not a late extra. Category lists and the "hide" filter are SQL conditions: `smartcat.db` is attached read-only (`ATTACH`) and joined on `kind` + `merge_key` (exact SQL **unverified** until written). The memory path gets the same predicate as long as the rollback switch exists. |
| Detail page menus | `DetailScreen.kt` uses `OptionPopup` (e.g. trailer choice), touch menus via `DetailTouchLogic`. | Manual override as one more detail action that opens a small check-list popup. |
| First start | `AddPlaylistScreen.kt`, `ContentChoiceScreen.kt` (T-109), `FirstStartTouchLogic.kt`. No TMDB key exists at first start for most users. | Setup step only offers the switch when a key is present; otherwise one line "available with a TMDB key" (D5). |

## 3. Classification rules (pure logic, `SmartCatLogic.kt`)

All three are computed independently from one `Signals` record per title.

### 3.1 Anime (score 0–100, as requested)

| Signal | Points | Source |
|---|---|---|
| Japan in production / origin countries | +30 | cached |
| Original language `ja` | +20 | cached |
| Genre Animation (16) | +20 | cached |
| Anime keyword (TMDB keyword "anime", id **unverified**, list kept in code) | +15 | new: keywords |
| Known anime studio (list of TMDB company ids, e.g. Toei, Sunrise, MAPPA, ufotable, Kyoto Animation, Madhouse, Bones, Production I.G, Studio Ghibli; ids **unverified**) | +15 | new: companies |

Missing data is not negative evidence: the score is computed over the signals that are **known** and scaled to 100
(`points / maxPointsOfKnownSignals * 100`). Example: before the keyword and studio are known, JP + ja + Animation =
70/70 = 100. A title with only country and language known can never reach 80 without the Animation genre (50/50 would
otherwise be 100, so a guard requires genre 16 or the anime keyword for "auto").

- 80–100: Anime.
- 50–79: "Check" (shown in Smart categories > "To check", not in the Anime list unless the user confirms).
- below 50: not Anime.

### 3.2 Animation

Genre 16 and **not** Anime (auto or manual). Western animation (Toy Story, Shrek, Finding Nemo).
Open: should an anime also count as Animation? The wish table says Demon Slayer = Anime only, so **no** (D7).

### 3.3 Kids

TV: genre 10762 (Kids). Movies: genre 10751 (Family) together with genre 16, or Family with a low age rating when one is
cached. Anime is Kids only when it meets the same rule (Pokémon: Family/Kids genres; Attack on Titan: neither).
Exact rule set is a proposal and gets a test table with the examples from the wish.

### 3.4 Manual overrides win

Per title: `anime`, `kids`, `animation` each `unset / yes / no`, plus `excludeAuto` (all automatic results ignored).
Effective = override when set, else automatic. Overrides are never touched by a playlist refresh or a TMDB update.

## 4. Settings and where they live

New SharedPreferences file **`ipvio_smartcat`** (new name, nothing existing renamed). Defaults: everything off.

| Setting | Default | Notes |
|---|---|---|
| Smart categories on/off | off | master switch, in three places (see 6) |
| Detect Anime / Kids / Animation | on (once the master is on) | per category |
| Show Anime / Kids / Animation in the sidebar | on (once the master is on) | per category |
| Hide Anime / Kids / Animation from regular lists and search | on | per category; "regular" = Movies, Series, search, Home rows (D4) |
| Automatic classification | on | off = only manual marks count |
| Automatic background updates | on | off = new titles are classified only on "Analyse now" |

Master off: the pass stops at once (job cancelled), no new requests, stored results and overrides stay, sidebar entries
and filters disappear, lists look exactly as today.

## 5. Architecture

### 5.1 New files (all new, nothing renamed)

| File | Purpose |
|---|---|
| `SmartCatLogic.kt` | Pure: signals, scores, Kids/Animation rules, override merge, filter predicate, "needs work" decision. No Android imports. |
| `SmartCatStore.kt` | SQLite (`smartcat.db`, `SQLiteOpenHelper`): tables `auto(mk PK, kind, tmdb_id, flags, anime_score, rules_version, checked_at)` and `manual(mk PK, anime, kids, animation, exclude_auto, changed_at)`. In-memory: one `HashMap<String, Byte>` of effective flags (about 1 MB at 60,000 titles), loaded once on IO, written in batches. |
| `SmartCatSettings.kt` | `ipvio_smartcat` prefs as Compose state. |
| `SmartCatPass.kt` | The catch-up and incremental pass (job, pause/resume/cancel, progress). |
| `SmartCatScreen.kt` | Settings section, intro, consent, "To check" list. |
| `test/.../SmartCatLogicTest.kt` | JVM tests (the wish table, thresholds, missing data, overrides, filters). |

### 5.2 Changed files (smallest change each)

| File | Change | Why |
|---|---|---|
| `Meta.kt` | `fillCountry` details URL gets `&append_to_response=keywords` **only when smart categories are on**; keywords and company ids are handed to `SmartCatStore`, **not** added to `Meta` or `_slim.idx`. | No change of the protected cache format; no extra request for new titles. |
| `Store.kt` (`Classifier.run`) | After each batch, call `SmartCatPass.onBatch(items)` (no-op when off). | Reuses batching, pauses and memory guard. |
| `MenuLogic.kt`, `Sidebar.kt` | ids 13–15, labels, visibility gated by `SmartCatSettings`. | Sidebar entries. |
| `BrowseDbLogic.kt` / `BrowseDb.kt` / `Catalog.kt` | One extra SQL condition (category list, or "not in hidden categories") over the attached `smartcat.db`. | Filtering and category paging in the database path (main path after ADR 0008). |
| `BrowseScreen.kt` / `HomeScreen.kt` / `SearchLogic` call site | Same predicate for the memory path (rollback path). | Filtering. Category screens reuse `BrowseScreen` with a fixed predicate instead of a new browser. |
| `DetailScreen.kt` | One action "Categories…" (English label from the dictionary) opening a check list. | Manual override. |
| `SettingsHub.kt` | Entry "Smart categories" and the master switch in the general settings. | Settings in two of three places. |
| `Dict*.kt` | New strings in every UI language. | Translation rule. |
| `Backup.kt` | Only after decision D3. | Protected area. |

### 5.3 Performance plan (the main requirement)

- **No scan at start.** Nothing runs before the existing start-up wait of the Classifier; the smart pass only looks at
  titles the Classifier has just handled plus a one-time catch-up.
- **Free classification first.** Genre, language and country are already cached: the first result for every matched
  title needs **zero** TMDB requests and runs as a cheap loop over the cache in batches on `BgWork.io`.
- **Requests only for candidates.** The catch-up for keywords and studios is sent only for titles that could change
  their result: genre 16, or country JP, or language ja (typically a few percent of a playlist). One details request per
  candidate through the existing gate (6 at a time), `CalmLogic` pauses, paused while playing.
- **Incremental.** `rules_version` + `checked_at` per title: only new titles, titles whose TMDB id changed, or a raised
  rules version are processed. Stale after 90 days for the keyword part (D8).
- **Database path.** Lists are filtered in SQL (attached `smartcat.db`), so no list of all titles is built in memory to filter it.
- **Memory.** No metadata or images are loaded for classification; flags are bytes keyed by `mk`. Category screens use
  the existing lazy grids and Coil.
- **Control.** Pause, resume, cancel in the Smart categories section; master off cancels the job immediately.
- **Playback untouched.** Nothing in `PlayerScreen.kt`, the player or the IPTV loaders changes.

## 6. UX plan (impeccable: shape and onboard; apply with `/ui-system`)

Mode: **Operate** inside the existing world (`docs/DESIGN.md`: calm cinema remote look, dark, white focus). No new visual
language, no new components where existing ones exist (settings rows, switches, `OptionPopup`, Browse grid). Remote at
3 m first, touch second.

1. **Sidebar:** "Anime", "Kids", "Animation" appear after "Series" only when the master switch and the per-category
   sidebar switch are on. Each opens the Browse grid with a Movies / Series switch at the top, same focus and Back
   behaviour as Movies. Empty state before the first analysis: one sentence and the button "Analyse now".
2. **Smart categories section** (Settings): intro card on first open (what it does, that it uses the user's TMDB key,
   that the playlist is not changed) with three actions: "Turn on", "Choose categories", "Not now". Below: master
   switch, then one group per category (Detect / Show in sidebar / Hide from regular lists), then "Automatic
   classification", "Automatic updates", progress line ("1,240 of 1,300 titles checked"), "Pause" / "Resume",
   "To check (12)", "Analyse now".
3. **Consent before the first full analysis:** a dialog with real numbers from the playlist ("About 9,800 titles, of
   which about 420 need one extra TMDB request. Runs in the background, pauses during playback.") and "Start" /
   "Later". Without "Start" no catch-up request is sent.
4. **General settings:** one switch "Smart categories" (same state as the master switch) with a link to the section.
5. **First start:** one optional row in the setup only when a TMDB key exists (D5).
6. **Detail page:** action "Categories…" opens a check list: Anime, Kids, Animation (each showing "automatic" or
   "set by you"), "Do not classify automatically", "Reset to automatic".

Texts: German strings are the translation keys (section 5); English labels are used in docs and GitHub. All copy goes
through `clarify` before implementation. Without a TMDB key the whole section shows one line and a link to
Settings > API keys.

## 7. Subtasks and order

| ID | Content | Depends on | Visible |
|---|---|---|---|
| T-276a | `SmartCatLogic` + JVM tests (wish table, thresholds, missing data, overrides, filter) | – | no |
| T-276b | `SmartCatStore` (SQLite) + `SmartCatSettings`, ADR 0009 | a | no |
| T-276c | Signals: keywords on the details call, catch-up pass with consent, pause/resume/cancel | a, b | no |
| T-276d | Settings section, intro, consent, general switch (impeccable `shape` → `onboard` → `clarify`, `/ui-system`) | b, c | yes |
| T-276e | Sidebar entries and category screens (database path first, memory path with the same predicate) | d | yes |
| T-276f | Hide from regular lists, Home rows and search (both paths) | e | yes |
| T-276g | Manual override on the detail page | b, d | yes |
| T-276h | Measurement on a large playlist: query time of the attached join, memory, request count of the catch-up | e, f | no |
| T-276i | First-start row; backup of manual overrides (after D3, D5) | d, g | yes |

Order with other work: T-276a to T-276c do not touch the playlist database and can start on `dev` now. T-276e and
T-276f start only after `claude/vesper-refactor` (T-262 to T-274, database default) is merged into `dev`, so they are
built on the database path that will ship and do not conflict with T-272.

Each subtask: own branch from `dev`, own PR, behaviour register entry, TESTING entry, CHANGELOG line, device test steps.

## 8. Decisions needed from the maintainer

| # | Question | Recommendation (approved 14 Dec 2026) |
|---|---|---|
| D1 | Room (as the wish says) or plain SQLite like `CatalogDb`? | **Plain SQLite.** Room = new dependency + KSP plugin + Gradle change; the project already uses `SQLiteOpenHelper` (ADR 0007). Same safety, no build risk. |
| D2 | Overrides per profile or device-wide? | Per profile (same `_p<ID>` rule as other profile data), because Kids marks are a family decision. |
| D3 | Manual overrides in the backup and Drive sync? | Yes, as a new key (no existing key changed). Needs the approval for `Backup.kt` `NAMES`. Automatic results: no (rebuilt from cache). |
| D4 | "Regular lists" = Movies, Series and search only, or also Home rows and provider categories? | Movies, Series, search and Home rows; provider categories of the playlist stay as they are (the playlist is the user's own order). |
| D5 | First-start step: shown only with a TMDB key? | Yes; without a key a single hint line, no dead switch. |
| D6 | Keep the existing genre chip "Anime" (Japanese + Animation) as it is? | Keep in phase 1; align later in its own task. |
| D7 | Is an anime also "Animation"? | No (as in the wish table). |
| D8 | Refresh age for keywords/studios | 90 days, only for candidates. |
| D10 | Large playlists (window only in memory): classify only the window (as genres today), or let the smart pass read the movie and series keys (`kind`, `merge_key`) from the playlist database in pages? | **Read from the database in pages** for the cache-only step (no requests, cheap); TMDB matching of titles that have no TMDB data yet stays limited to the window, as today. Otherwise large lists get incomplete categories. |
| D9 | Kids rule for movies (Family + Animation, or age rating) | Family + Animation; age rating only when already cached (no extra request). |

## 9. Acceptance criteria (from the wish, mapped)

| Criterion | Where |
|---|---|
| Independent classification, several per title | 3, T-276a tests |
| Separate sidebar entries, each switchable | 6.1, T-276e |
| Fully switchable, settings in general and in the section | 4, 6.2, 6.4, T-276d |
| Regular search filtering customisable | 4, T-276f |
| Manual overrides preserved | 3.4, 5.1, T-276g |
| No full scan at every start | 5.3 |
| No background analysis without consent | 6.3, T-276c |
| Off stops processing | 4 |
| Playlist unchanged | read-only use of `Item`; no playlist file written |
| Playback unaffected | 5.3; no change in player files |

## 10. Risks

- Large playlists: without D10 the categories only contain titles of the memory window.
- TMDB keyword and company ids are **unverified** here (no network to TMDB from this session); lists must be checked
  once with a real key before T-276c.
- Wrong matches of the existing Classifier (wrong TMDB title) also give wrong categories; the override and "Exclude"
  cover this.
- Three new sidebar ids touch the protected menu order string; `parseOrder` already handles new ids, but a test for an
  old saved order is required.
- The database path depends on `claude/vesper-refactor` (ADR 0008). If that branch changes the `item` table or `merge_key`, the join of T-276e/f must follow.
- New strings in every UI language (translation queue).

## 11. Documentation to update with each subtask

`docs/FEATURES.md`, `docs/SETTINGS.md`, `docs/ARCHITECTURE.md` (building blocks, runtime), `docs/adr/0009-…`,
`docs/BEHAVIOUR-REGISTER.md` (new entries from B-286), `docs/TESTING.md` (from T106), `docs/PRIVACY.md` (extra TMDB
requests with the user's key), `CHANGELOG.md`, `docs/tasks/TRANSLATION-QUEUE.md`.

## 12. Test results

None. This is a plan; no code was changed. Checks that ran: none needed (documentation only).
