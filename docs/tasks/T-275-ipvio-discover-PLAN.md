# T-275: IPVIO Discover – MoodPicker and personal recommendations (PLAN, not approved)

- **Status:** analysis and plan only. Nothing implemented. Decisions D1, D3, D5, D6 answered on 14 Dec 2026 (section 11); D3 reading to be confirmed. Waits for the maintainer's go to implement (CLAUDE.md sections 6 and 7: new feature, visible change, possibly a new dependency, new stored data).
- **Source:** maintainer feature wish "IPVIO Discover – MoodPicker & Smart Discovery" (14 Dec 2026), priority high.
- **IDs reserved for this plan:** T-275 (umbrella) and the subtasks T-275a to T-275h below. Register entries from B-286, TESTING from T106 (checked against all origin branches on 14 Dec 2026; check again before the first commit of code).
- **Process:** Impeccable `shape` (mode **Operate**: the visitor completes a task) plus the `ui-system` skill. Visual authority is `docs/DESIGN.md`, product record is `PRODUCT.md`, path per `docs/UI-WORKFLOW.md` section 4.

## 1. Goal

A user with a TMDB key picks a mood, the time they have and movies, series or both, and gets five titles **from their own playlist**. They can play one, save it, reject it, ask for more like it or see the next one. The app learns from these actions only if the user allows it. The whole feature can be switched off; switched off, it costs nothing (no requests, no background work) and keeps its data.

## 2. Facts from the code (origin/dev, 14 Dec 2026)

| Topic | Fact | Where |
|---|---|---|
| TMDB key | `Config.TMDB_KEY`; the user's own key (`ipvio_keys` / `tmdb`) or the build key from `secrets.properties` (`BuildConfig.TMDB_KEY`). `Config.tmdbOwn` tells which. `MetaRepo.enabled()` = key not blank and not demo mode. A key check exists (`Config.kt` line ~94, `/3/configuration`) | `Config.kt`, `Meta.kt:183` |
| Metadata per title | `Meta`: `tmdbId`, `isTv`, `genreIds`, `genres`, `runtime`, `rating`, `votes`, `year`, `lang`, `countries`, `age`. Kept in memory (LRU) and in `files/meta3/_slim.idx` (one line per title key `Item.mk`) | `Meta.kt` |
| Which fields are cheap | `genreIds`, `rating`, `votes`, `year` come from the TMDB **search** (`metaOf`), which the genre detection already runs for every title. `runtime` and `genres` (names) come only from the **detail** call (`extended`), i.e. only for titles someone opened | `Meta.kt:392`, `Meta.kt:461` |
| Genre detection ("Smart Categories") | `Classifier` (`Store.kt:865`) walks all movies and series once in the background (`BgWork.io`, low priority, pauses at 70 % heap, cancellable, limit 60,000 titles). Its results feed the genre categories. The name "Smart Categories" is **unverified** as the code name of this feature | `Store.kt`, `ClassifierLogic.kt` |
| Similar titles | `CreditsRepo.credits(m).similar` (TMDB `recommendations` + `similar`, cached per title) matched to the own playlist by `DbMatch.matches` (database mode) or `LibMatch.matches`. Result: playlist `Item`s, i.e. stream IDs | `Credits.kt`, `CreditsLogic.kt`, `HomeDb.kt` |
| Existing recommendation | Home row "Because you watched X" (T-053) already does "similar to the last 3 watched, only from the playlist" | `HomeScreen.kt:425`, `BecauseLogic.kt` |
| User signals that exist | Favourites and "My list" (`Library.favs`, `Library.watch`, `ipvio_lib`), history (`History`, `ipvio_hist`), progress (`WatchStore`, `ipvio_watch`), manual watched mark, Trakt import/sync (scope **unverified**) | `Store.kt` |
| Profiles | Every user file is per profile through `Profiles.sp(c, name)` (suffix `_p<ID>`, profile 0 without suffix) | `Profiles.kt` |
| Backup and Drive sync | Only the SharedPreferences listed in `Backup.NAMES` travel. The list is protected (CLAUDE.md section 5); adding a name is a storage decision | `Backup.kt:23` |
| Database | **No Room.** Plain `SQLiteOpenHelper` code exists for the catalogue (`CatalogDb.kt`, `Catalog.kt`, `CatalogWriter.kt`, `EpisodeSpillDb.kt`). Room would be a new dependency plus the KSP Gradle plugin | `app/build.gradle.kts` |
| Background work | `BgWork.io` dispatcher with guard; WorkManager 2.10 present | `BgWork.kt` |
| Menu | `MenuLogic`: 13 areas (IDs 0–12), `DEFAULT_HIDDEN = "4,6,12"`; `parseOrder` inserts a new ID before Settings for stored orders, so a new area does not break saved menus | `MenuLogic.kt` |
| Playback | Every play path ends in `start(item, title, item.url, pos)` in `MainActivity.kt`; the stream is the playlist `Item`. TMDB IDs never reach the player today | `MainActivity.kt:690` |
| Setup | First start: add playlist (`AddPlaylistScreen.kt`) then content choice (`ContentChoiceScreen.kt`, T-109). No general onboarding screen | |

### 2a. Check against `claude/vesper-refactor` (14 Dec 2026, head a0ef9fa2, not yet merged into `dev`)

- Vesper does not touch `Meta.kt`, `Store.kt` (`Classifier`, `Library`, `History`), `Credits*.kt`, `HomeDb.kt`, `MenuLogic.kt`, `Sidebar.kt`, `SettingsHub.kt`, `Backup.kt`, `Profiles.kt`, `Lang.kt`, the setup screens or `docs/DESIGN.md`. Sections 4, 5 (score), 6 and 7 stay valid.
- **Changed premise:** T-272 (ADR 0008) makes the database the default for every playlist (`CatalogModeLogic.useDatabase(everyPlaylist = true)`). A list that fits the memory budget keeps every title in the in-memory window (`holdsAll`); a larger list keeps only a window (newest titles plus everything the user refers to).
- **Consequence 1 (pool):** the Discover pool must not read `PlaylistStore.channels`. It starts from the TMDB slim index (`MetaRepo`, keyed by `Item.mk`) and resolves each entry to a playlist item through `DbMatch.lookup()` (database) or `LibMatch` (memory), the way "Because you watched" does. Entries without a playlist item are dropped, so the "only titles in the playlist" rule holds in both modes.
- **Consequence 2 (coverage):** `Classifier.restart` gets the in-memory list (`MainActivity.kt` `LaunchedOnList`). On a list larger than the memory budget the genre detection therefore covers only the window titles plus titles whose detail page was opened. Discover shows this coverage honestly. Running the genre detection over the whole database is **out of scope** (own task, touches the IPTV core, needs approval).
- Touch points that Vesper changes and that T-275e/f use: `MainActivity.kt` (route, `start`), `HomeScreen.kt` (only read as the model). Re-read both on `dev` right before T-275e.
- Vesper must be in `dev` before T-275c starts; T-275a and T-275b do not depend on it.

## 3. Conflicts with the wish, and what I recommend

1. **"Use SQLite/Room."** Room is a new dependency and a new Gradle plugin (CLAUDE.md section 6, approval; `build.yml`/`release.yml` untouched but the build changes). The data is small: a few hundred signals and one cached result per profile. **Recommendation:** no Room. Keep the profile in a small per-profile SharedPreferences file (`ipvio_discover`, same pattern as every other user file, works with profiles and, if approved, with backup) and the cached candidate pool as a file under `filesDir`. If a real database is wanted later, use plain `SQLiteOpenHelper` like `CatalogDb.kt` (no new dependency). See decision D1.
2. **"Only with a valid TMDB key."** Release builds may carry a build key (`BuildConfig.TMDB_KEY`). Then every user "has" a key. **Recommendation:** Discover needs `MetaRepo.enabled()` (any working key, own or build), and the key check of `Config` runs once when Discover is switched on. See decision D2.
3. **Runtime filter.** The runtime is only known for titles whose detail page was loaded. Filtering "under 30 min" on that would show almost nothing. **Recommendation:** unknown runtime counts as neutral in the score; for the top 30 candidates of a request the detail call runs (cached, cancellable, at most 30 calls per request, none when the cache has them). Series use the episode runtime.
4. **"Before extensive playlist analysis, ask."** The analysis already exists: the genre detection. Discover runs **no second scan**. It reads the slim index. If too few titles have metadata, Discover shows the coverage and offers to start (or wait for) the genre detection, with an explicit confirmation.
5. **"Learning" from watched titles.** History and progress are read, never written by Discover. Discover's own signals (liked, not interested, picked moods) live in its own file. Turning learning off stops writing; turning personalisation off stops reading.

## 4. Design brief (Impeccable shape, mode Operate)

**Job and audience.** Living room, remote, 3 m, often a Fire TV stick. The person does not know what to watch and has limited time. Success: a title playing within about 4 OK presses after opening Discover.

**Selected direction.** Inside the existing world of `docs/DESIGN.md`: calm cinema remote, content first, white focus, pills for anything pressed, glass for overlays, no new tokens planned. Structural thesis: **one screen, three short rows of choices, then one result in focus at a time.** The posters carry the colour; the picker itself is plain.

**Sequence.**
1. *Picker* (one screen, no page changes): the "Steps" component of DESIGN 4.3 at the top (1 — 2 — 3). Each step is one row of pills (`PillButton`/`SmallPill`): Mood (10), Time (6), Type (3). OK on a pill marks it and moves focus to the next row; Up goes back a row; Back leaves. The last choices are preselected, so a returning user presses OK three times. No emoji, no mood icons (DESIGN 1: no emoji icons).
2. *Results*: a billboard-style focus area (backdrop, title, meta line "2019 | 1 h 44 min | 16+", the explanation as a "Notice" with an accent stripe, DESIGN 4.3) above a row of the five `PosterCard`s. Moving along the row changes the billboard. Action pills under the billboard: Play (main action, focus on open), More like this, Not interested, My list, Next. "Next" replaces the focused card with the next candidate; "Not interested" does the same and records the signal.
3. *First run*: a full-screen intro with three short lines (what it does, what it learns from, that it is optional) and three pills: "Turn on Discover", "Customize", "Skip for now". No dialog stack.

**States.**
- No key: plain text and one pill "Add a TMDB key" that opens Settings > API keys.
- Metadata coverage low (e.g. under 20 % of movies and series): coverage line and "Start genre detection" with confirmation; until then results come from the covered titles.
- Calculating: spinner in accent (DESIGN 4.5), the picker stays usable.
- Fewer than five hits: show what exists and one pill to widen the time or type ("Show 60–90 min too").
- Discover off: menu entry hidden, or shown dimmed with "Off" (user choice, decision D4); opening a dimmed entry offers "Turn on".
- Parental control and hidden/private categories: candidates follow the same filters as Home (`homeSafe`, hidden and private categories, profile age limit).

**Interaction rules.** Every action works with D-pad and OK. Back: Results → Picker → leave. Touch: tap pills, 48 dp targets (DESIGN 4.8). Focus: white, 1.04, 160 ms, no shadow. Screen change: hard cut.

**Anti-goals.** No autoplay of trailers on the result screen (Fire TV performance; can be a later option). No carousel animation. No new colour or radius token. No badges for "match %" (a number suggests a precision the score does not have).

## 5. Recommendation engine (pure logic, JVM-testable)

`DiscoverLogic.kt` (no Android imports):
- **Mood to genres:** fixed table of TMDB genre IDs for movies and TV (TV IDs differ, e.g. Action & Adventure 10759). "Surprise me" = no genre weight, a random seed per request, higher weight on rating and on genres the user has not seen lately.
- **Score** (weights as named constants, adjustable): genre match 25, mood match 25, personal preference 20, similarity to liked 15, runtime match 10, TMDB rating 5 (rating weighted by vote count so 3 votes of 10/10 do not win).
- **Filters before scoring:** type, already watched (unless the user wants rewatch, out of scope), "not interested", parental rules, language filter of the app.
- **Diversity:** at most two titles from the same main genre among the five; one card per title across languages (`LangVersions.merge`, as Home does).
- **Explanation:** built from the strongest score part ("Because you liked similar action movies", "Fits your 90 minutes", "Highly rated thriller"). All texts through the dictionaries.
- **Output:** `Item` IDs only. TMDB IDs are inputs for matching, never for playback.

Data flow (all off the main thread, cancellable): slim index entries (`MetaRepo`) resolved to playlist items via `DbMatch.lookup()` / `LibMatch` (section 2a) → candidate pool per profile and playlist (built once, stored as a file, rebuilt only when the playlist signature or the metadata version changes) → scoring per request (in memory, `Dispatchers.Default`) → top 30 get the detail call if runtime is missing → five results. "More like this" uses `CreditsRepo.credits(...).similar` + `DbMatch`/`LibMatch`, the same path as "Because you watched".

## 6. Settings (one source, three places)

Stored per profile in `ipvio_discover` (proposal, decision D1):

| Key (proposal) | Meaning | Default |
|---|---|---|
| `on` | Discover main switch | off for existing users; asked in setup for new users (D3) |
| `menuOff` | when off: hide the menu entry (true) or show it dimmed | true (hide) |
| `picker` | MoodPicker on | true |
| `personal` | use the profile for the score | true |
| `learn` | record likes, not interested, moods | true |
| `explain` | show explanations | true |
| `autoUpdate` | rebuild the candidate pool in the background after a playlist update | false |
| `useHistory` | read history and progress | true |
| profile data | liked, disliked, saved via Discover, mood counts, last picks, result history (last 50) | empty |

Places: (1) setup, a step after the content choice for new users only; (2) Settings, a new group "Discover" with these toggles plus "Reset recommendation profile" and "Clear recommendation history" (dangerous-action style, DESIGN 4.1); (3) inside Discover, a "Settings" pill in the header that opens the same group. Switching off stops the running job (`Job.cancel`) and blocks every Discover request; the data stays until a reset.

## 7. Subtasks (each its own branch and pull request into `dev`)

| ID | Content | Depends on | Visible |
|---|---|---|---|
| T-275a | `DiscoverLogic.kt` (mood table, filters, score, diversity, explanation) + JVM tests | – | no |
| T-275b | `DiscoverStore.kt` settings and profile (per profile), reset and clear, + `DiscoverPrefsLogic` tests | D1 | no |
| T-275c | Candidate pool: read slim index, resolve to playlist items (database and memory mode, section 2a), build and cache per playlist, runtime top-up, cancel; gate on the main switch | a, b, Vesper in `dev` | no |
| T-275d | Settings group "Discover" (toggles, reset, clear) + dictionary rows (15 languages) | b | yes |
| T-275e | Menu area 13 "Discover" (`MenuLogic.COUNT` 14, hidden by default), screen shell, no-key and off states | d | yes |
| T-275f | Picker and results screen, actions (Play, More like this, Not interested, My list, Next) | a, c, e | yes |
| T-275g | First-run intro + setup step for new users | e, f | yes |
| T-275h | Backup/Drive of `ipvio_discover` (only if D5 = yes), docs: FEATURES, ARCHITECTURE, ADR "Discover storage", register entries, release notes | all | – |

Order: a → b → c → d → e → f → g → h. Every visible step gets: Impeccable `critique`/`audit` on the code, `polish`, `ui-check.sh`, `behaviour-check.sh`, `protected-check.sh`, `english-check.sh`, register entry (**not device tested** until the maintainer tests), CHANGELOG line.

## 8. Affected files (planned)

- New: `DiscoverLogic.kt`, `DiscoverStore.kt`, `DiscoverPool.kt`, `DiscoverScreen.kt`, `DiscoverIntro.kt`, `DictT275.kt`; tests `DiscoverLogicTest.kt`, `DiscoverPrefsLogicTest.kt`.
- Changed: `MenuLogic.kt` (new ID, hidden by default), `Sidebar.kt` (`MENU_LABELS`), `MainActivity.kt` (route to the screen, play through the existing `start`), `SettingsHub.kt` (group), `Lang.kt` (register `DictT275`), `AddPlaylistScreen.kt` or `ContentChoiceScreen.kt` (setup step, T-275g), `Backup.kt` (only with D5), docs.
- Not touched: `PlayerScreen.kt`, playlist sources, EPG, `Meta.kt` storage format, existing SharedPreferences keys.

## 9. Acceptance criteria (from the wish, made testable)

1. Without a working TMDB key the Discover entry shows the "Add a TMDB key" state; no TMDB request goes out from Discover.
2. Picker has three steps; with remembered choices, three OK presses reach the results.
3. Five results, all `Item`s of the current playlist and profile; playing one uses its playlist URL.
4. With "learn" on, "Not interested" removes the title from later results; with "learn" off, nothing is written.
5. Main switch off: no Discover job runs (log line "Discover off, skipped"), no request, menu entry hidden or dimmed per setting; switching on again shows the old profile.
6. MoodPicker, personalisation, learning, explanations, auto update and history use can each be turned off alone.
7. Controls in setup (new users), Settings and inside Discover change the same values.
8. Home, Live TV, search and playback work and load as before (manual timing on the Fire TV stick with the maintainer's large list).

## 10. Risks

- **Performance on large lists:** the pool build reads up to 60,000 slim entries. Mitigation: build once per playlist signature on `BgWork.io`, store it, only score in memory; skip when the main switch is off.
- **Thin metadata:** with the genre detection unfinished, above its 60,000 limit, or (database default, section 2a) limited to the window of a large list, Discover has few candidates. Shown honestly as coverage, not hidden.
- **TMDB rate:** runtime top-up adds up to 30 detail calls per request, cached; "More like this" one call per title, cached.
- **Menu ID 13:** a new area in `MenuLogic` touches stored menu orders (`parseOrder` handles it; covered by a test).
- **Strings:** about 60 new UI texts in 15 languages; translations not checked by native speakers.
- **Behaviour register:** Home "Because you watched" (B-entry of T-053) must stay unchanged; the plan reuses its matching code but does not change it.

## 11. Open decisions for the maintainer

- **D1 Storage:** SharedPreferences + cache file (recommended) / plain SQLite like `CatalogDb` / Room (new dependency).
- **D2 Key:** any working key incl. the build key (recommended) / only the user's own key.
- **D3 Default:** off for existing users and asked in setup for new users (recommended) / on for everyone with a key.
- **D4 When off:** hide the menu entry (recommended default) with an option to show it dimmed / always dimmed.
- **D5 Backup and Drive sync** of the Discover profile: yes, add `ipvio_discover` to `Backup.NAMES` (protected list) / no, local only.
- **D6 Start scope:** all subtasks a–h, or first a–f (feature behind the menu, no setup step) and then decide on g–h after a device test.

### Answers (14 Dec 2026)

- **D1:** SharedPreferences `ipvio_discover` per profile plus a cache file. No Room, no new dependency.
- **D2:** not asked; recommendation stands (any working key, including the build key).
- **D3:** maintainer answer "both". Reading taken (**to be confirmed**): existing users who have a working TMDB key get Discover switched on after the update (menu entry visible); new users are asked in the setup step. Existing users without a key see nothing.
- **D4:** not asked; recommendation stands (hide when off, option to show dimmed).
- **D5:** yes. `ipvio_discover` is added to `Backup.NAMES` (protected list, approved by this answer) in T-275h.
- **D6:** all subtasks a to h, one pull request per subtask into `dev`.

Consequence of D3 for existing users: a visible change after the update (new menu entry). The release notes must say so, and the setting is in Settings > Discover.

## 12. Test results

None. Plan only. No Gradle, no device, no JVM test run.
