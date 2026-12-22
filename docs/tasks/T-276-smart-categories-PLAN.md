# T-276 Smart categories: collections and hubs (PLAN, version 2)

GitHub issue: #466.

Status: **version 2 is a proposal, waiting for approval** (22 Dec 2026). Nothing is implemented.
Version 1 (approved 14 Dec 2026, decisions D1 to D10) is on branch `claude/serene-lamport-jxs5wk`. Section 2 lists what
version 2 changes; everything else from version 1 stays approved.

## 1. Goal

Two things built on one engine:

1. **Collections**: fine categories like on the large streaming services, for example "Mind-bending", "Slasher",
   "Time loops", "Zombies". They appear as rows and as categories, filled only with titles of the user's playlist.
2. **Hubs**: own areas for **Anime**, **Kids** and **Horror**, each with a large picture on top and its collections as rows.

Opt-in, needs the user's own TMDB key, never changes the playlist.

### Do separate hubs make sense?

| Hub | Verdict | Reason |
|---|---|---|
| Anime | Yes, first hub | Own audience, clear rule, best data (Animation genre + Japan; the TMDB keyword "anime" lists about 4,500 series) |
| Kids | Yes, with a strict rule | Parents want one safe place. A wrong title hurts here, so unsure titles stay out. It is **not** parental control (section 6) |
| Horror | Yes, third | Many clear sub-genres, so the rows fill well. Series need another rule: TMDB has no Horror genre for series |
| Animation | No own hub, a collection | Overlaps with Kids and Anime. Changes version 1 (D11) |
| Everything else (Sci-Fi, Crime, ...) | No own hub | Collections and the existing genres cover it. More menu entries make the menu worse |

## 2. What changes against version 1

| Topic | Version 1 | Version 2 | Why |
|---|---|---|---|
| Scope | Anime, Kids, Animation as grids | Hubs Anime, Kids, Horror plus collections | Maintainer wish, 22 Dec 2026 |
| Source of keywords | One details request per candidate title | **Reverse lookup** (section 3) | "Slasher" can be any title, so there is no small candidate set: up to one request per title |
| Anime rule | Score 0 to 100 with studios and a "To check" list | Simple rule (section 5.1) | The scaled score has a flaw: a Japanese live-action movie gets 50 of 70 known points = 71, so every one of them lands in "To check" |
| Menu ids | 13, 14, 15 | 14, 15, 16 | 13 is `MenuLogic.DISCOVER` now |
| ADR | 0009 | 0012 | 0009 to 0011 are taken on `dev` |
| Waiting for the database default | Yes | Done | ADR 0008 and 0009 are on `dev` |

Unchanged: plain SQLite without Room (D1), marks per profile (D2), marks in the backup (D3), what "regular lists" means
(D4), setup row only with a key (D5), the genre "Anime" stays as it is (D6), an anime is not "Animation" (D7).
No longer needed: D8 (section 3 has its own refresh), and most of D10 (same section).

## 3. Core idea: ask TMDB for the list, not for every title

TMDB can list all titles that carry a keyword (`/discover/movie` and `/discover/tv` with `with_keywords`; comma = and,
pipe = or). One answer holds 20 titles. The app loads the best-known titles of each collection once and compares the
TMDB ids with the playlist **on the device**.

| | One request per title (version 1 way) | Reverse lookup |
|---|---|---|
| Cost grows with | the playlist | the number of collections |
| 48,000 titles | up to 48,000 requests | at most 25 pages x 2 types x 16 collections = **800**, usually far fewer |
| New titles in the playlist | new requests | none, only a new comparison |
| Playlists above 60,000 titles | mostly not covered | covered where the provider sends TMDB ids |

How a playlist title gets its TMDB id, in this order:

1. `Item.tmdb` / column `item.tmdb` (T-076): sent by many Xtream providers, already indexed (`item_tmdb`).
2. `MetaRepo.cached(item).tmdbId`: found by the genre detection.

No additional title search is done. A title without either id is in no collection until the genre detection finds it.

Limits, stated honestly:

- Sorted by number of votes and cut at 25 pages (500 titles per type). Very unknown titles can be missing.
- TMDB keywords are entered by volunteers. "Found footage" also lists District 9. Rules therefore combine keyword,
  genre and a minimum number of votes, and a title can be removed by hand.
- Refresh: 30 days per collection, spread out, never all at one start.

## 4. Collections, first set

A collection is one data entry in `CollectionRules.kt`: key, label, keyword ids, required and excluded genres, minimum
votes, hubs, version. Adding one later is one entry plus its translation.

Checked = the keyword page with this id was found in a web search on 22 Dec 2026. The rest must be looked up with a real
key (`/search/keyword`) before T-276c. No id is used unchecked.

| Collection | Rule | Keyword ids | Hub |
|---|---|---|---|
| Mind-bending | see below | 10854, 563, 3874, 3307, 12565 checked | - |
| Time loops and time travel | keyword | 10854, 4379 checked | - |
| Psychological thrillers | keyword | 12565 checked (about 1,200 movies) | - |
| Heists | keyword | 191845 "bank heist" checked; "heist" to look up | - |
| Slasher | keyword + Horror | 12339 checked (about 1,570 movies) | Horror |
| Zombies | keyword | 12377 checked (about 1,590 movies) | Horror |
| Found footage | keyword + Horror | 163053 checked | Horror |
| Haunted houses and ghosts | keyword + Horror | to look up | Horror |
| Vampires | keyword | to look up | Horror |
| Body horror | keyword + Horror | to look up | Horror |
| Isekai | keyword + Anime | to look up | Anime |
| Shounen | keyword + Anime | to look up | Anime |
| Mecha | keyword + Anime | to look up | Anime |
| Anime movies | Anime rule, movies only | none needed | Anime |
| Animation | Animation genre, not Anime | none needed | Kids (only titles that pass the Kids rule) |
| Based on a true story | keyword | to look up | - |

**Mind-bending** has no usable keyword at TMDB, so it is put together from three parts:

1. a hand-picked list of about 60 TMDB ids in the code (Memento, Shutter Island, Primer, Mulholland Drive, Triangle ...),
2. "time loop", "deja vu", "twist" or "surreal" with at least 200 votes (a first guess, tuned in T-276j),
3. "psychological thriller" together with Science Fiction or Mystery, same minimum.

Keyword 9887 "surrealism" is left out: about 1,300 movies, too much art-house noise.

A collection is shown only with at least 8 titles in the playlist, so there are no nearly empty rows.

## 5. Hub rules (`SmartCatLogic.kt`, pure)

### 5.1 Anime
Animation genre (16) **and** (original language `ja` **or** country JP). Also: Animation genre and in the TMDB list for
keyword 210024 "anime" (checked). Live action is never Anime.

### 5.2 Kids
- Series: genre Kids (10762), or Family (10751) with Animation. Movies: Family with Animation (D9).
- Always out: Horror, Thriller, Crime, War; keyword 161919 "adult animation" (checked); titles that
  `ParentalLogic.isAdult` recognises; a cached age rating above 6 (threshold: D14).
- Unknown means out. Missing a title is better than showing a wrong one.

### 5.3 Horror
- Movies: genre Horror (27). Series: keyword "horror" (id to look up), because TMDB has no Horror genre for series.
- Never together with Kids.

Manual marks win over every rule: add to or remove from a hub or collection. They are kept through playlist refreshes.

## 6. What the user sees

- **Collections (first visible step):**
  - Movies and Series > Categories: own groups next to the automatic genres.
  - Home: one new block "Collections" with up to 5 rows that change daily.
- **Hub screen**, one shared screen for all three: large picture, then rows "Continue watching", "New", collections,
  "Best rated", "All movies", "All series". A row opens the existing Browse grid.
- **Menu:** Anime, Kids, Horror as own entries after Series. Each shows only when its hub is on.
- **Settings > Smart categories:** main switch, one switch per hub, one per collection, "hide from regular lists" per
  hub, progress, "Update now". Before the first load a dialog says how many requests are sent; nothing starts without a yes.
- **Title page:** "Categories..." to add or remove a title.
- **Kids is not a lock.** The hub collects suitable titles; the other areas stay open. The setting says so and links to
  the profile PIN (`Parental.profileLocked`). Hubs are switched per profile, so a child's profile has no Horror entry.

Without a TMDB key the page shows one line and the way to the key setting.

## 7. Technical design

### New files

| File | Content |
|---|---|
| `SmartCatLogic.kt` | Hub rules, marks, comparison, minimum counts. No Android imports |
| `CollectionRules.kt` | The collection entries and the TMDB query of each. No Android imports |
| `SmartCatStore.kt` | `smartcat.db` (`SQLiteOpenHelper`) |
| `SmartCatFetch.kt` | Loads collections through `MetaRepo` (same request gate); pauses during playback; stops at once when switched off |
| `SmartCatSettings.kt` | New preferences file `ipvio_smartcat`, per profile |
| `SmartHubScreen.kt`, `SmartCatPage.kt` | Hub screen, settings page |

### Tables in `smartcat.db`

- `coll_title(coll, is_tv, tmdb_id, rank)`: the lists from TMDB, shared by all profiles and playlists.
- `coll_state(coll, is_tv, rules_version, pages_done, fetched_at)`: continues after an abort, reloads when a rule changes.
- `title_id(kind, merge_key, tmdb_id, flags)`: ids and hub flags for titles whose provider sends no id.
- `manual(profile, kind, merge_key, target, state, changed_at)`: marks. Never deleted by a refresh.

The playlist database (`CatalogLogic.SCHEMA_VERSION` 4) and the TMDB cache format stay unchanged. In the database mode
the lists are SQL joins over the attached `smartcat.db` (exact SQL **unverified** until written).

### Changed files

| File | Change |
|---|---|
| `Meta.kt` | One function for `/discover` pages; must report failed requests as failed, not as empty |
| `Store.kt` (`Classifier`) | After a batch: write ids and flags to `title_id` (nothing when off) |
| `MenuLogic.kt`, `Sidebar.kt` | Ids 14, 15, 16, gated like Discover (`DiscoverMenuLogic.entry`) |
| `HomeLayout.kt`, `HomeScreen.kt`, `HomeDb.kt` | Block "Collections"; collection groups in `catReqOf` |
| `BrowseDb.kt`, `BrowseDbLogic.kt`, `SearchScreen.kt` | Hub and collection lists; "hide from regular lists" |
| `DetailScreen.kt`, `SettingsHub.kt`, `Backup.kt`, `Dict*.kt` | Marks, settings entry, backup key, texts in all languages |

No change to the player, playlist sources or EPG.

## 8. Subtasks

The fine categories come first: they are the main wish and need no new screen.

| ID | Content | Depends on | Visible |
|---|---|---|---|
| T-276a | `SmartCatLogic`, `CollectionRules`, JVM tests with real title examples | - | no |
| T-276b | `smartcat.db`, settings store, ADR 0012 | a | no |
| T-276c | Look up missing keyword ids with a real key; loading with consent, pause, continue | b, PR #468 | no |
| T-276d | **Collections** in Categories and as Home rows, settings page with main switch | c | **yes** |
| T-276e | **Hub screen and Anime hub**, menu ids | d | yes |
| T-276f | **Horror hub** | e | yes |
| T-276g | **Kids hub** | e | yes |
| T-276h | Marks on the title page, backup of the marks | d | yes |
| T-276i | "Hide from regular lists" for Movies, Series, search, Home | e | yes |
| T-276j | Measurement on a large playlist, tuning of votes and minimum counts, setup row | f, g, h, i | partly |

Each subtask: own branch from `dev`, own pull request, register and TESTING entries, CHANGELOG, device test steps.
After T-276d there is a usable release; every later step can wait.

**Wait for PR #468** before T-276c: it changes `Classifier.run` and how `Meta.kt` treats failed requests.

## 9. Decisions needed

| # | Question | Recommendation |
|---|---|---|
| D11 | Hubs Anime, Kids, Horror; Animation only as a collection? | Yes |
| D12 | Collections before hubs? | Yes, the fastest visible result |
| D13 | Replace the anime score, studio list and "To check" by the simple rule? | Yes; marks cover the exceptions |
| D14 | Highest age rating in the Kids hub when one is known | 6 |
| D15 | Name of the collection: "Mind-bending" or the stronger colloquial word? | "Mind-bending" in English; the maintainer chooses the text of the other languages |

## 10. Risks

- **Few TMDB ids:** M3U playlists without ids depend on the genre detection. The settings page shows how many titles have an id.
- **Wrong match, wrong category:** the detection can pick the wrong TMDB title. Marks correct it.
- **Kids:** no rule is perfect. Hence the strict rule and the clear text that it is not a lock.
- **Existing users:** `BlockLayout` shows a new Home block to everyone with a stored layout. "Collections" must be gated by
  the main switch, with a test. Same for an old stored menu order.
- **TMDB limits:** the request limit is **unverified**. Loading uses the existing gate and stops on repeated errors.
- **Translations:** about 16 collection names plus the settings texts in every UI language.

## 11. Acceptance criteria

- Main switch off: no request, no new entry, all lists as today.
- "Slasher" and "Mind-bending" show only titles of the playlist, each title once.
- Adding titles to the playlist sends no collection request.
- An interrupted load continues where it stopped; a failed request is not stored as "empty".
- No title with Horror, Thriller, Crime or War is in the Kids hub, unless marked by hand.
- Marks survive a playlist refresh, an app update and a restore.
- Hubs can be switched per profile; an old stored menu order keeps its order.

## 12. Documentation to update

`FEATURES.md`, `SETTINGS.md`, `ARCHITECTURE.md`, `adr/0012-...`, `BEHAVIOUR-REGISTER.md`, `TESTING.md`, `PRIVACY.md`
(extra TMDB requests with the user's key), `CHANGELOG.md`, `TRANSLATION-QUEUE.md`. Open pull requests already use register
numbers up to B-448, so take the next free number when a subtask starts.

## 13. Test results

None. Plan only, no code changed. Checked by reading `dev` at `d7834887`; keyword ids by web search, not with the TMDB API.
