# T-161 – Movie and series titles: remove language prefixes, show duplicates once

- **Source:** maintainer request of 8 Dec 2026 (no GitHub issue).
  (a) Movies and series show several cards with the same title (for example the same movie three times).
  (b) Remove language prefixes such as "DE |", "NL |", "BE |" from the shown titles. The request says "NE"; most likely
  "NL" is meant (to be confirmed, question Q1).
- **Branch:** `claude/titles-duplicates-prefixes` (from `origin/dev`).
- **Status:** T-161a and T-161b implemented (maintainer: "decide yourself and implement it right away", 8 Dec 2026).
  T-161c not done (see section 9). Not compiled with Gradle, not device tested.
- **Why a plan first:** visible change for every existing user; touches the playlist parser (protected, CLAUDE.md section 5)
  and the database cache format (section 6).
- **ID check:** `dev`, every `claude/*` and `test/*` branch and the open pull requests were searched. T-149 to T-158 are
  taken, T-159 is PR #256, T-160 is PR #262. T-161 was only named as "next free" on `claude/issue-245-phone-remote-tabs`.
  Next free behaviour ID: B-154 (B-151 to B-153 are used on the PR #262 branch).

## 1. Analysis (read on `dev`, 8 Dec 2026)

### 1.1 Where titles come from

Every source ends in the same parser: Xtream (`XtreamLogic`) and Stalker (`StalkerApi.write`) write M3U lines, and
`M3uParser.parseLines` (`Models.kt`) reads them. So there is one place for movie and series titles.

| Step | Code | What it does today |
|---|---|---|
| Clean | `M3uParser.clean` (`Models.kt`) | `PREFIX` removes any 2–3 letters plus `\|` or `:` at the start ("DE \| ", "BE: ", "NF \| "); `LangTagLogic.stripDashTag` removes "XX - " only for known codes that are not in `WORDLIKE`; `BRACKETS` removes any bracket text ("(DE)", "[GER]", "(2010)"); `TAGS` removes 4K, UHD, FHD, HD, HEVC, H265, 1080p, 720p, MULTI, GERMAN, DUAL |
| Display title | `TitleText.title` (`PlaylistLogic.kt`) | HTML characters, then `LEAD` removes "\|XX\|", "XX\|", "[XX]" at the start |
| Movie | `Models.kt` line ~743 | `title = TitleText.title(clean(name))`, `year` from "(2010)" in the name, `id = url.hashCode()` |
| Series | `Models.kt` lines ~705–790 | key = `clean(name).lowercase()` (plus T-067 suffix), `id = "s_" + key`, `title = TitleText.title(cleaned)` |
| Live | `Models.kt` line ~750 | `TitleText.decode(name)` only: **no prefix is removed from channel names** |
| Cache read | `PlaylistCacheIO.readItem` | applies `TitleText.title` again to stored movie and series titles |
| Database mode | `CatalogWriter` | stores `title` and `merge_key = CatalogLogic.mergeKey(title, year)`; `SCHEMA_VERSION = 4` rebuilds older files |
| Merge key | `Item.mk` (`Models.kt`) | `kind + "|" + title.lowercase() + "|" + year` |

### 1.2 Existing duplicate handling (all display only, every entry keeps its id)

| Rule | Code | Scope |
|---|---|---|
| Same movie, same language, several entries (HD/FHD/4K, several categories): one card | `PlaylistLogic.firstPerKey(movies) { mk + "|" + lang }` in `HomeScreen.buildHome`, `SearchScreen`, `HomeDbLogic`, database `dup` flag (`BrowseDbLogic.MergePass`) | **movies only** |
| Same movie, same language: other entries are "Source" choices | `MovieSourcesLogic`, `MovieSourceIndex` (T-069c) | movies |
| Same title in several languages: one card, other languages on the detail page | `LangMergeLogic.merge`, `LangVersions` (T-099, B-038) | movies and series; entries of the shown language are all kept |
| Same film with different names (same TMDB id) | `TopRatedLogic.collapse` (T-076, B-012) | category grids and Top rated, movies |
| Same series name in two categories (Xtream/Stalker placeholders) = two series | `SeriesKeyLogic.differs` / `altKey` (T-067) | series; the first keeps its id, the next get a key with `~g<hash>` |
| Seasons listed as separate series | `SeasonMergeLogic` (T-065, option "Combine seasons") | Xtream series |

T-064 (`M3uGroupLogic`) only reads the category name; it has nothing to do with titles.

### 1.3 Causes of the duplicates (verified in code, not on a device)

1. **Prefix forms that are not removed.** Every merge above compares `Item.mk`, that is the cleaned title. When one
   language version keeps its prefix and another loses it, the titles differ and nothing merges. A probe that runs a copy
   of today's `clean` + `TitleText.title` gave:

   | Name in the playlist | Shown title today |
   |---|---|
   | `DE \| Inception`, `DE: Inception`, `\|DE\| Inception`, `[DE] Inception`, `BE \| Inception`, `NL \| Inception` | `Inception` |
   | `NL - Inception` | `Inception` |
   | `DE - Inception` | `DE - Inception` ("DE" is in `WORDLIKE`, so the dash form is kept) |
   | `BE - Inception` | `BE - Inception` ("BE" is not a known code, left out on purpose: "beIN") |
   | `DE ┃ Inception`, `DE │ Inception`, `DE ｜ Inception`, `DE ¦ Inception`, `DE • Inception`, `DE » Inception`, `DE ➤ Inception`, `DE ★ Inception`, `DE / Inception`, `DE ~ Inception` | unchanged (prefix stays) |
   | `EXYU \| Inception`, `KURD \| Inception` | unchanged (4-letter codes) |
   | `Inception \| DE`, `Inception - DE` | unchanged (tag at the end) |

   So "DE - Inception" and "NL - Inception" become two cards ("DE - Inception" and "Inception") although T-099 should
   show one. The same happens with the Unicode bars many providers use instead of "|".
2. **Series in one language in several categories.** T-067 keeps same-name provider series in different categories as
   separate series (on purpose: they can be different shows). T-099 then keeps every entry of the shown language, and
   there is no `firstPerKey` for series. A series listed in "DE | Netflix" and "DE | New" therefore appears twice in rows,
   "All series", search and the Top lists.
3. **Year in one entry, not in the other.** "Inception (2010)" has `year = 2010`, "Inception" has `year = null`: two keys,
   two cards. Xtream adds the year from the `year` field only when it is sent.
4. **Several playlists at once** (`src`): not a cause on its own; `firstPerKey` and `LangMergeLogic` ignore `src`.
   Not checked on a device.

Real different versions are already kept apart and must stay so: other language (T-099: one card, "Language"/"Source"
choice), other quality (T-069: "Source" choice), different shows with the same name and a year or country (T-067).

### 1.4 Prefixes found in the code

- Language codes (`LangTagLogic.CODES`): DE GER DEU AT CH · EN ENG UK GB US USA · TR TUR · AR ARA ARB · FR FRA FRE ·
  ES ESP SPA LAT MX · IT ITA · NL NED DUT · PL POL · PT POR BR · RU RUS · HIN · JP JPN JAP · KR KOR · CN CHN ZH · ALB ·
  EXYU YU HR RS SRB BA BIH SI MK · GR GRE · RO ROM · HU HUN · CZ SK · SWE DK DAN NOR FI FIN · IR PER AFG · KURD ·
  IL HEB · UA UKR · BG BUL · PK URD · VN TH PH.
- Deliberately not codes (ambiguous): IN, AL, NO, CA, SE, **BE**, MY.
- `WORDLIKE` (dash form not removed): IT, US, AT, UK, DE, ES.
- **NE is not in the code list.** It is no language code (it would be Niger or Nepali "ne"). A "NE | " prefix is already
  removed today by the generic `PREFIX` rule. Assumption: "NE" means "NL".
- Generic: any 2–3 letters before `|` or `:` at the start (`PREFIX`, `LEAD`).
- Quality words (`TAGS`) and bracket text are removed anywhere.
- Series distinguishers kept in the key (`SeriesKeyLogic`): (US), (UK), (AU), (NZ), (CA), (year).

## 2. Protected areas and stored data

| Area | Effect of the plan |
|---|---|
| Playlist parser (`Models.kt`, M3U/Xtream/Stalker) – protected | Only the display title call changes (`TitleText.title` gets the language). `clean()` stays as it is, so **series keys and ids stay the same**. Movie ids are the address hash and do not depend on the title. |
| Favorites, "My list", history, resume, episode progress (`ipvio_lib`, `ipvio_hist`, `ipvio_watch`, `ipvio_eprog`), quality and track choices (`ipvio_quality`, `ipvio_tracks`, `ipvio_variants`), downloads | Keyed by `Item.id`: unchanged. Continue watching stores a title (`"t"`) only as a fallback; old entries may show the old title until the item is found in the list. |
| Metadata cache (`meta3`, key `Item.mk`) | Titles whose prefix is now removed get a new key: TMDB data for them is fetched again once (network and time, no user data). |
| Playlist cache (`PlaylistCacheIO`) | No format change: the cleaning runs again when the cache is read. |
| Database mode (`pl_<key>.db`) | Stores the title and the merge key. `SCHEMA_VERSION` 4 → 5, so every database is rebuilt once after the update (a cache; it costs one load time on large lists). |
| Category names | Not changed (they are keys for favorites, hidden and private categories, order and the folders of T-139). |
| UI strings | None new in parts A and B. Part B reuses the existing "Source" label. |
| Trakt sync | Matches by title and year: cleaner titles can only help. To be checked on a device. |

**Risk noted as requested:** if a later change ever moved the prefix removal into `clean()` instead of the display title,
series ids would change ("s_de - dark" → "s_dark") and progress, "My list" and history of those series would no longer be
found. This plan avoids that on purpose and adds a JVM test that fixes the series id for prefixed names.

## 3. Plan (subtasks, each its own commit)

### T-161a – Remove language prefixes from movie and series titles (display only)

| File | Change | Reason |
|---|---|---|
| `TitlePrefixLogic.kt` (new, pure, no Android) | `strip(title, lang)`: removes one or two language prefixes at the start, from the confirmed code list (Q1), with the separators `\| : - – — ┃ │ ｜ ¦ • » › ➤ ▎ ★ ✪ / ~` and optional brackets. A code in `WORDLIKE` with a dash is removed only when written in capitals and when it is the item's own language (`IT - Welcome to Derry` in an English category stays). Never returns an empty title. Optional (Q3): the same tag at the end ("Inception \| DE"). | One tested place for the rule |
| `PlaylistLogic.kt` (`TitleText.title`) | gets the language and calls `TitlePrefixLogic.strip` after `LEAD` | Parse and cache read already call it |
| `Models.kt` (two lines: movie title, series title) | passes `kd.lang` / `acc.lang` | Language-aware rule; `clean()` and keys untouched |
| `PlaylistCacheIO.kt` (one line) | passes the stored language | Old caches get the new titles without a reparse |
| `CatalogLogic.kt` | `SCHEMA_VERSION = 5` | Database mode stores titles and merge keys; rebuild once |
| Tests: `TitlePrefixLogicTest.kt` (new), `TitlePrefixParseTest.kt` (new) | table of names → titles (every row of 1.3); parser test: "DE - Inception" and "NL - Inception" get the same `mk`; series ids of prefixed names equal the ids before the change; live names unchanged | Section 17 |

Result: language versions that differed only in the prefix form merge through the existing T-099/T-069 rules.

### T-161b – Series: one card per title and language (like movies)

| File | Change | Reason |
|---|---|---|
| `HomeScreen.kt` (`buildHome`) | `firstPerKey(series0) { mk + "|" + lang }` for rows, "All series", genres, Top lists, "Popular"; provider categories keep every entry (as before, T-067), so a series stays in every category it is listed in | Cause 2 |
| `SearchScreen.kt` | same for series hits | Cause 2 |
| `HomeDbLogic.kt`, `BrowseDbLogic.kt` (`MergePass`, `select`, `cardCounts`), `BrowseDb.kt`, `Catalog.kt`, `CatalogWriter.kt` | `dup` flag also for series (database mode); `select` and `cardCounts` take `dropDup`: movies always, series only in the whole-kind list; covered by the schema bump of T-161a | Same result in database mode |
| `LangVersions.kt` or `LangMergeLogic.kt` | index of same-language series with the same `mk` | So the hidden series stay reachable |
| `DetailScreen.kt` | series detail: when other series with the same title and language exist, the existing "Source" choice lists them with their category name; picking one opens that series | Nothing becomes unreachable |
| Tests: `LangMergeLogicTest` (extended), new series dedupe test | two series "Dark" (DE, two categories) → one card in "All", both in their categories; ids unchanged | Section 17 |

### T-161c – Optional: title without year joins the same title with year (needs Q4)

A movie or series without a year joins the entry with a year only when exactly **one** year exists for that title, kind
and language in the list. Two years ("Dune (1984)", "Dune (2021)") never merge, and the entry without a year then stays
on its own. Files: `LangMergeLogic.kt` / `HomeScreen.kt` (display key only, `Item.mk` and ids unchanged), tests.
Recommendation: do it only after T-161a and T-161b are tested on a device, and only if duplicates remain.

### Not in this task (unless the maintainer wants it, Q2)

- Live channel names ("DE: ZDF HD", "BE| VTM"): the name is used for EPG and Sports Hub matching and channel search,
  so it would need a separate display name. Own subtask if wanted.
- Category names ("DE | Action"): keys and folders (T-139); stripping them would make "DE | Action" and "NL | Action" look
  the same. Not planned.
- Same film under different names: covered only by TMDB ids (B-012).

## 4. Acceptance criteria

1. Movies and series titled "DE - X", "NL - X", "BE - X", "DE ┃ X", "|DE| X", "[DE] X", "EXYU | X" (codes from the
   confirmed list) show as "X" on cards, the detail page, search, Continue watching and the player title.
2. "DE - X" and "NL - X" are one card (T-099); the detail page still offers the other language.
3. A series listed in two categories of the same language is one card in rows, "All series", genres, Top lists and search,
   still appears in each of its categories, and the other one is reachable through "Source" on the detail page (T-161b).
4. Titles that only look like a prefix stay: "IT - Welcome to Derry" in an English category, "Us", "De Lift", "BE" alone.
5. Ids do not change: favorites, "My list", history, Continue watching, episode progress, downloads and saved source or
   track choices of existing users keep working (JVM test for series ids, device steps below).
6. Different streams and languages are never removed: each stays reachable as "Source" or "Language".
7. Live channel and category names are unchanged (unless Q2 says otherwise).
8. `behaviour-check.sh` passes; new entry B-154 in `docs/BEHAVIOUR-REGISTER.md`; B-038 and B-012 test steps still pass.

## 5. Risks

- **Real titles that start with a code and a separator** ("US: …", "IT – …"). Codes with `|` or `:` are already removed
  today; the new dash and Unicode forms use the known code list only, and the `WORDLIKE` codes need capitals and the same
  language as the item.
- **Different titles with the same name** in one language (remake without year, a different show with the same name):
  more of them now share one card. The other one stays reachable through "Source" (movies, and series with T-161b).
- **Metadata refetch** for titles whose key changes; posters and ratings of those titles may show late once.
- **Database rebuild** once after the update (large lists: one long load).
- **Sorting by title** changes: "DE - Dark" was sorted under D, now under "Dark".
- **Saved source choice:** a movie that gains sources from another language shows labels with the language name, so a
  source picked before may fall back to "Automatic" once (same as T-099).
- **Parser speed:** the strip runs once per movie and per series (not per episode line); it needs a cheap first check
  (first character is a letter, separator within the first 7 characters) so large lists do not slow down. To be measured
  with `ParseSpeedLogicTest`.

## 6. Documentation updated with the implementation

`CHANGELOG.md` (Unreleased), `docs/BEHAVIOUR-REGISTER.md` (B-154, notes in B-038), `docs/FEATURES.md` (titles),
`docs/TESTING.md` (new tests), `docs/tasks/WORK_STATE.md`, this file.

## 7. Device test steps (maintainer)

1. Before updating: note one favorite series, one "My list" movie, one series with progress in Continue watching.
2. Install the build. A playlist with movies named "DE - …", "NL - …" (or the provider's own prefix form).
   Movies: the titles show without the prefix; a movie that exists in DE and NL is one card in the app language.
3. Open that movie: "Source" lists the other language; both play.
4. Series listed in two categories of the same language (e.g. "DE | Netflix" and "DE | New"): one card in "All series",
   the rows and search; both categories still list it; the playback options button of the detail page offers the other one under
   "Source" (named by its category); picking it opens that series.
5. Step 1 items: the favorite, the "My list" movie and the series progress are still there and resume at the same place.
6. Search "inception": one hit.
7. Live TV: channel names look as before (unless Q2).
8. Database mode (large list): the first start after the update rebuilds the database once; after that steps 2–6 behave
   the same.
9. A title like "IT - Welcome to Derry" in an English category keeps its full title.

## 8. Test results (8 Dec 2026, in this environment)

- JVM tests, run with the Kotlin compiler bundled in Gradle 8.14.3 and JUnit 4.13.2 on the pure-Kotlin files they need:
  147 tests passed, 0 failed. New: `TitlePrefixLogicTest` (7). Extended: `LangMergeLogicTest` (+2). Adapted to the new
  signatures and the series rule: `BrowseDbLogicTest`, `HomeDbLogicTest`. Unchanged and passing: `PlaylistLogicTest`,
  `SeriesSplitTest`, `SeasonMergeParseTest`, `LangTagLogicTest`, `ParseFastLogicTest`, `CatalogLogicTest`,
  `CatalogReviewFixesTest`, `CatalogScreensLogicTest`, `CatalogReadLogicTest`, `IndianLangTagTest`, `LangScriptTest`,
  `MovieSourcesLogicTest`, `PlaylistCacheTest`, `PlaylistCacheAddedTest`, `CatalogAllLangsTest`.
- **Not run here:** `HomeDbLogicTest.traktPlanWithHitsEqualsPlanOnTheList` (needs `org.json`, which is only on the Android
  classpath; the rest of `HomeDbLogicTest` ran from a copy without that test), `HebrewLanguageTest` (dictionaries, not
  touched) and every other test of the project. CI runs the full suite.
- Speed: `TitleText.title` with the new step on 300,000 titles took 72 to 162 ms on this machine's JVM (about 0.25 µs per
  title). Not measured on a TV device.
- Syntax check of the changed Android files (`HomeScreen`, `SearchScreen`, `DetailScreen`, `LangVersions`, `HomeDb`,
  `BrowseDb`, `Catalog`, `CatalogWriter`): no syntax errors. No type check (no Android SDK).
- `behaviour-check.sh`: 320 markers, 0 missing. `protected-check.sh origin/dev`: no change in protected identifiers.
  `english-check.sh origin/dev`: no German word. `ui-check.sh`: no entry over the baseline (same result as on `dev`).
- Not compiled with Gradle, not device tested.

## 9. Decisions (taken by the assistant on the maintainer's instruction, 8 Dec 2026)

| Question | Decision | Reason |
|---|---|---|
| Q1 prefix list | Every code of `LangTagLogic.CODES` plus BE; "NE" read as NL (NE is no language code; "NE \| " was already removed by the generic rule) | Language detection unchanged; BE only as a title prefix |
| Q2 scope | Movie and series titles only. Live channel and category names unchanged | Channel names feed EPG, Sports Hub matching and search; category names are keys and folders (T-139) |
| Q3 tag at the end | " \| XX" removed for every known code; " - XX" only in the item's own language; US, USA, UK, GB never at the end | They tell shows apart ("The Office - UK") |
| Q4 year | T-161c not done | Two different titles (remake without year) would share a card; first see whether duplicates remain after a and b |
| Q5 sample | None available; the rules cover all forms found in the code | |
| Q6 series | One card in the whole lists, "Source" choice on the detail page (category names, existing "Quelle" label, no new text); categories keep every entry | T-067 made each series appear in its category; that stays |

Changes against the plan: series categories are not de-duplicated at all (the plan said "inside each category only"),
so the memory and the database mode give the same lists and T-067 stays as it was. `BrowseDbLogic.select` and
`cardCounts` take `dropDup` instead of `movies`; `HomeDbLogic.rows` lost its `movies` parameter.

Known limit: when the first entry of a series or movie is in a private category, its other entries are dropped by the
"one per title and language" step before the private filter, so the title is missing from "All" (the same as for movies
before this task).

## 10. Questions for the maintainer (answered in section 9)

- **Q1 – Prefix list.** Which codes should be removed? Proposal: every code in `LangTagLogic.CODES` (list in 1.4) plus
  **BE** (only as a title prefix, not for language detection). "NE" is no language code: is "NL" meant? Any other
  prefixes you see, for example "VL", "FL", "4K-DE", "D+", "NF"?
- **Q2 – Scope.** Only movie and series titles (proposal), or also Live TV channel names? Category names stay as they are.
- **Q3 – Tag at the end.** Also remove "Inception | DE" and "Inception - DE"? (Bracket forms "(DE)" and "[GER]" are
  already removed.)
- **Q4 – Year.** Should "Inception" (no year) join "Inception (2010)" when there is only one year for that title (T-161c)?
- **Q5 – Sample.** Can you send one `#EXTINF` line (address and login removed) or the exact title text of a movie that
  shows three times? The separator character matters ("|" or "┃"), and it shows whether cause 1, 2 or 3 applies.
- **Q6 – Series choice.** For T-161b: is the "Source" choice on the series detail page the right place for the other
  same-language series, or should they stay as separate cards?
