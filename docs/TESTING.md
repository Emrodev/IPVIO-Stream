# Testing

Source: refactoring audit of 2026-11-11, section 7, the T-002 note and [quality/baseline-2026-11-11.md](quality/baseline-2026-11-11.md). Unit tests are in `app/src/test/java/com/ipvio/stream/`.

## Commands

Run in Android Studio, terminal in the project folder (Windows):

| Command | Purpose |
|---|---|
| `gradlew.bat testDebugUnitTest` | all unit tests |
| `gradlew.bat lintDebug` | Android Lint; report `app/build/reports/lint-results-debug.html` |

CI: `build.yml` runs unit tests and a debug build (`assembleDebug`) on push to `main` and `dev` and on pull requests. `release.yml` runs the tests again before it publishes a release from `main`, checks the release notes file (`.claude/scripts/check-release-notes.sh`) and checks the signing certificate. `pr-checks.yml` runs the behaviour register check and the protected-identifier check (both block), the German-word check (report only), a warning when app code changes without test changes (CLAUDE.md section 17), and mobsfscan (report only, T-252). The fast test APK was removed (T-257). Status of the runs: PENDING (check the Actions tab on GitHub).

## Test list

Status on branch `dev`, 15 Nov 2026. "Open" means not built yet. The checks marked automatic run in CI.

Automatic checks:

| # | Check | Status |
|---|---|---|
| T1 | All unit tests pass (`testDebugUnitTest`). 358 `@Test` in 46 files | exists; runs in `build.yml` and `release.yml` |
| T2 | Lint without new errors against a baseline (2026-11-11: 9 errors, 203 warnings) | lint report runs in `release.yml`, not blocking; baseline file open |
| T3 | Signed release build and signature check (`apksigner verify`) | in `release.yml` |
| T4 | `versionName` gives the release tag; an existing tag stops the release | tag check in place; check that `versionCode` increases: open |
| T5 | Dictionary consistency (`DictConsistencyTest`) | exists; extend when languages are added (pt-BR and zh are in open PRs) |
| T6 | Snapshot of SharedPreferences store names and keys against a committed list (protects user data, CLAUDE.md section 5) | open |
| T7 | Every store name written by a `prefs()` helper is listed in `Backup.NAMES` (ADR 0003) | open |
| T8 | Playlist parsers for M3U, Xtream and Stalker, including cut-off downloads | partly (`ProviderLogicTest`, `StalkerLinkTest`); cut-off case open |
| T9 | Phone remote: 4-digit access code and failed-attempt counter | partly (`RemoteLogicTest`); counter test open |
| T10 | Backup JSON round trip (export, then import) | open |
| T11 | Favorite order, playlist mode switch and settings reset logic | exists (`FavOrderLogicTest`, `AddFlowLogicTest`, `SettingsResetLogicTest`) |
| T12 | Same-name series split (year, country, placeholders in different categories), parse report (T-067) | exists (`SeriesSplitTest`) |
| T13 | Guide matching by normalized tvg-id and channel name (T-067) | exists (`EpgMatchLogicTest`) |
| T14 | Partial `get.php` movie/series categories, playlist switch memory rule (T-067, T-068) | exists (`LoadLogicTest`, `SwitchLogicTest`) |
| T15 | Screen caches found again by list identity, id lookup in one pass, start delays, home screen kept under a page, movie source index equal to the full pass, fade-in and scroll times, automatic buffer stepping down (T-069) | exists (`ScreenCacheLogicTest`, `StartupLogicTest`, `HomeKeepLogicTest`, `MovieSourcesLogicTest`, `MotionTimingTest`, `BufferRelaxTest`) |
| T17 | Texts added after 1.5.2 are translated in all 13 other languages, no row repeats the English text (1.5.3) | exists (`DictRel153Test`); the check script for new German texts without a row is described in `docs/tasks/T-090-trakt-sign-in-robustness.md` |
| T18 | Stored TV guide (file format, damaged file, memory stop, when to download), live recovery timing and server-end counter, background wait limit, screen fade start (T-093) | exists (`EpgCacheLogicTest`, `LiveRecoverLogicTest`, `BgWorkLogicTest`, `MotionTimingTest`; `Media3ContractTest` checks the behind-live-window code) |
| T29 | T-108d live channels of the playlist database: EPG addresses and catch-up details through `meta` (order kept, several rows, separators), live range in `meta`, live query (rowid range only when the live rows are close, numbers cast, SQLite 3.9.2), memory check against the low-end profile (256 MB heap), stored live channels give the same list, first difference, Diagnostics line | exists (`CatalogLiveLogicTest`) |
| T32 | T-108e rest: database-mode screens: stable key sort of the Browse pass equals `sortedBy`/`sortedByDescending`, language filter on database numbers, database-mode reasons and pass rule, detail sources from database rows equal `Sources.withLanguages` on generated lists, list import in parts equals the whole-list match | exists (`CatalogScreensLogicTest`) |
| T31 | T-108f/g database mode: mode choice (budget, switch, test build), in-memory window (live, user references, newest per kind, parse order, the newest row equals the whole list's, dated and undated lists), free-storage estimate, start rules of the update path, clean-up only when switched on and verified | exists (`CatalogModeLogicTest`) |
| T33 | T-108 (F10/E19/E20/E16): every language in the database: for every language choice the database serves, the titles of the shown languages equal a real parse (placeholder and episode lists); choice rule, crossing sets, window from rows equals window from items; Home steps on complete title groups equal the whole list (Top lists, trending), genres rule, title-key lookup equals `LibMatch.Index`, Trakt plan with a matcher equals the plan on the list; hidden languages left out of the Browse selection, card counts per category equal the old category lists | exists (`CatalogAllLangsTest`, `HomeDbLogicTest`, `BrowseDbLogicTest`) |
| T34 | T-108 review fixes F44–F56: a reduced list is always replaced after a reload, the language question in the database mode, the direct database path for a playlist that stays too big, "not enough free storage" instead of "too big", the guide restart after a stopped guide load, the whole window after a quarter read, Browse reopening the database, one preview card per TMDB title across pages, the early mode marker (F45), the read test waiting for the load (F57); F56: the one-scan typo pass gives the hits of the search index in every script | exists (`CatalogReviewFixesTest`, `SearchKeysLogicTest`) |
| T35 | T-108 (F58) parser speed: the season/episode match equals the old pattern on fixed and random names, the video file check equals the old loop, the cross-language record ignores only repeated pairs | exists (`ParseSpeedLogicTest`) |
| T36 | T-135 parser without per-entry regular expressions: every hand-written form (season and episode, language code, start and end tag, quality words) equals its regular expression on fixed, random and token-built texts and answers UNSURE only outside ASCII; the parser's episode match, quality, `detectTagged`, the category scan and the search key equal the old code | exists (`ParseFastLogicTest`) |
| T37 | T-135 load profile (test builds): frame counts (self, app line, total once per sample), Diagnostics lines within 160 characters, differences of the process counters with unknown values | exists (`LoadProfileLogicTest`) |
| T30 | T-108e Browse from the playlist database: the selection from database numbers (`dup`, one card per title across languages, sorts "Newly added", "A–Z", "Z–A", "Playlist") equals the old path (`firstPerKey`, `LangMergeLogic.merge`, Browse sorts) for a whole kind and every category on generated lists; list without dates; ties in Z–A; covering id query with cast numbers; pages to read ahead and to drop; old-path reasons; language numbers; Diagnostics lines | exists (`BrowseDbLogicTest`) |
| T38 | T-140 size class: touch device below 600 dp smallest width is a phone, from 600 dp a tablet, never a TV class change by width alone; touch minimum 48 dp only on tablet and phone | exists (`SizeClassLogicTest`) |
| T39 | T-140 Add Playlist steps on TV: an interrupted entry opens the manual step; Back in the manual step returns to step 1, in step 1 it cancels only with an existing playlist; tablet and phone keep the old rule | exists (`AddPlaylistStepLogicTest`) |
| T28 | T-108c packed search keys: the same movie and series hits as `SearchIndex.find` (arrays and memory-mapped, typo pass, non-Latin titles), stale or damaged key files not used, memory per title. Measurement arrays against memory-mapped with `IPVIO_MEASURE=1` | exists (`SearchKeysLogicTest`, `SearchKeysMeasureTest`) |
| T27 | T-108c read API of the playlist database: stored row gives the same `Item` and `Item.mk`, damaged rows skipped, episodes back into `EpisodeTable`, keyset page statements (index choice, numbers cast because Android binds text, no `OFFSET`), position maths of dense keys, page window, id lookups in request order, language versions, counts from meta, Diagnostics line | exists (`CatalogReadLogicTest`, extended `CatalogLogicTest`) |
| T26 | T-108b playlist database: SQL limited to SQLite 3.9.2, item id index not unique, merge key equals `Item.mk`, address prefixes and their cap, episode blocks round trip (titles, qualities, sources, languages), counts in meta, free-storage rule | exists (`CatalogLogicTest`) |
| T25 | T-108b timing lines: text of the "Speed" lines in Settings > Diagnostics (numbers only, fits the log) | exists (`SpeedLogicTest`) |
| T24 | T-108a measurement: generated playlist, memory model of Android 7 and 8+, packed search keys. The large measurement (100,000 and 500,000 titles) runs only with `IPVIO_MEASURE=1`; the database part runs with `.claude/scripts/t108a-db-measure.py` on the written list (T-108a) | exists (`PlaylistMeasureTest`, 5 small tests always run) |
| T23 | Live still pictures: file name, black pictures dropped, oldest deleted above the limit, size (T-105) | exists (`LiveStillLogicTest`) |
| T22 | Home preview: title sizes, description lines, rows with and without the preview, live row, show progress, live preview limits, classic home rules and their translations (T-103, T-104, T-106) | exists (`BillboardLogicTest`, `DictT106Test`) |
| T21 | Sports Hub matching: folded team names, core names, other names, one team at the same start time; all sports shows collected, ended ones dropped, display capped (T-101) | exists (`SportMatchLogicTest`, `SportSlotsTest`) |
| T20 | One version per title across languages, versions index, switch to the grid only for "Weak device" by hand, reload status progress and "Done" (T-097, T-099, T-100) | exists (`LangMergeLogicTest`, `DevicePerfLogicTest`, `ReloadStatusLogicTest`) |
| T19 | Calm moment after the last key, longest waits, genre detection batch size and pause on weak devices, version step every 96 titles, fixed order of the start jobs (T-096) | exists (`CalmLogicTest`, `StartupLogicTest`) |
| T24 | No new hard-coded colours or corner radii per file against a committed baseline (`.claude/scripts/ui-check.sh`, `docs/DESIGN.md` section 6, T-112) | exists as a script, run by hand and by the `/ui-system` skill; not in CI (CI change needs approval) |
| T16 | What "Device performance" switches, card image sizes, translations of its texts (T-070) | exists (`DevicePerfLogicTest`, `DictT070Test`) |
| T40 | MDBList ratings (T-211 phase A): request and URL building, key cleaning, HTTP outcomes, parser, OMDb overlap filter, line text, cache file format and expiry (7 days, 1 hour after a failure) | exists (`MdbListLogicTest`); 25/25 run with kotlinc 2.0.21, not yet with Gradle |
| T41 | MDBList lists (T-211 phase B): list address parser, info and items URLs (cursor encoding), list name, items to rows (movies and shows, year), paging cursor and end, matching against a playlist in list order, stored references, add limits, category title, daily refresh rule | exists (`MdbListListsLogicTest`); 14/14 run with kotlinc 2.0.21 (with a scratch `Item` stub), not yet with Gradle |
| T42 | Selectable styles (T-212a, issue #300): missing or unknown `look_style` falls back to IPVIO, values per style, change list in display order, device-wide flags, accent never part of a style, style key in the Design reset | exists (`StyleLogicTest`); 13/13 run with kotlinc 2.0.21, not yet with Gradle |
| T43 | Style tab texts (T-212b): every new text in all 16 languages, same placeholders, English column without German letters, keys equal to the texts in `SettingsHub` | exists (`DictT212Test`); 7/7 run with kotlinc 2.0.21, not yet with Gradle |
| T44 | Accent marks (T-215): mark colour rule (colour 1 from 3:1, else the brighter one), every preset on every background at least 3:1, IPVIO green unchanged, new "Slate" values | exists (`AccentMarkTest` 7/7 run with kotlinc 2.0.21; the preset loop in `CoreLogicTest` needs `Look`, runs in CI) |
| T45 | Series options row (T-216): no row without a choice, row with any dropdown choice | exists (`DetailOptionsLogicTest`); 3/3 run with kotlinc 2.0.21, not yet with Gradle |
| T46 | Header room for the genre card (T-217): reserved width, gap between buttons and card for several header paddings, never negative | exists (`HeaderRoomLogicTest`); 3/3 run with kotlinc 2.0.21, not yet with Gradle |
| T47 | API keys from the phone remote (T-219): stored keys kept unless sent, blank and unknown fields ignored, code prefilled on the keys page, Setup row on the remote page | exists (`PhoneImportTest`, CI only; `RemoteLogicTest` 20/20 run with kotlinc 2.0.21) |
| T48 | Banner reading shade (T-220): darkest at the left, never darker to the right, gone before the right edge, covers the text zone | exists (`BillboardLogicTest`); 21/21 run with kotlinc 2.0.21, not yet with Gradle |
| T52 | System bars (T-224b): immersive and cut-out mode only on touch classes, never on TV, cut-out mode from Android 9 | exists (`SystemBarsLogicTest`); 3/3 run with kotlinc 2.0.21, not yet with Gradle |
| T49 | Player optimisation (T-222): progress tick skips unchanged saves; preview and second-picture buffers per RAM tier (tiers 1 and 2 unchanged); retry limits per level (normal = before); source switch rule for live channels | exists (`PlayerTuningLogicTest` 9/9, `PlaybackTuningLogicTest` 6/6); run with kotlinc 2.0.21, not yet with Gradle |
| T50 | Playback tuning texts (T-222): every new text in all 15 languages of `DictT208`'s pattern, same placeholders, English column without German letters, keys equal to the texts in the code | exists (`DictT222Test`); 7/7 run with kotlinc 2.0.21, not yet with Gradle |
| T51 | Touch minimum in app dp (T-224a): 0 on TV, at least 48 real dp for every UI factor, guard for a bad factor | exists (`SizeClassLogicTest`); 9/9 run with kotlinc 2.0.21, not yet with Gradle |
| T55 | Live TV on touch (T-224e): category menu without the key-only move on touch and unchanged on TV, Back from the channel list leaves on touch only, device keyboard always on touch; the three touch hint texts in all 16 languages | exists (`LiveTouchLogicTest`, `DictT224eTest`); 12/12 run with kotlinc 2.0.21, not yet with Gradle |
| T56 | Movies / Series lists on touch (T-224f): the pages and Stalker "load more" follow the visible range on touch and the focused card on TV (same as the old test), every card of a long scroll is read, old `pagesFor` calls unchanged, Back leaves on touch only, year grid shows both rows, cinema hint opens the detail only on touch; the two touch hint texts in all 16 languages | exists (`BrowseTouchLogicTest`, `DictT224fTest`); 16/16 run with kotlinc 2.0.21 (paging functions compiled from a scratch copy of `BrowseDbLogic`), not yet with Gradle |
| T57 | Detail page on touch (T-224g): the header trailer starts by itself on TV only (D6), the "Trailer" button asks first on touch, the episode menu has the two key actions with labels following the watched state, the touch hint only on the first episode, rows wrap and the person column scrolls on touch only; the episode hint in all 16 languages | exists (`DetailTouchLogicTest`, `DictT224gTest`); 10/10 run with kotlinc 2.0.21, not yet with Gradle |
| T58 | Player on touch (T-224h): a tap closes a panel or the channel list on touch only and never in the guide, TV keeps "toggle the bar only while nothing is open"; the double-tap detector key follows the item and step on touch and is constant on TV; the hide timer ping is throttled; panel height is in app dp on touch and unchanged on TV; the guide window drag moves, clamps and ignores a zero scale | exists (`PlayerTouchLogicTest`); 9/9 run with kotlinc 2.0.21, not yet with Gradle |
| T59 | Search on touch (T-224i): `SearchTouchLogicTest` (4): the device keyboard is always used on touch and follows the setting on TV, Back leaves at once only on touch, the scrolling panel and the full-screen guide dialog are touch only. Run with kotlinc 2.0.21 (Gradle not run). Device steps: B-235 |
| T60 | Settings on touch (T-224j): `SettingsTouchLogicTest` (6): edge calibration and colour keys are TV only, pill rows wrap and the downloads title fills the row on touch only, every TV hint stays unchanged, touch hints name no key and have a touch twin. `DictT224jTest` (4): five touch hints in 16 languages, keys equal the code texts. Run with kotlinc 2.0.21 (Gradle not run). Device steps: B-236 |
| T61 | Sports hub on touch (T-224k): `SportTouchLogicTest` (3): the alert tap jumps only on touch with a channel, the hint keeps the TV text and says "Tap" on touch, action row and news dialog scroll on touch only. `DictT224kTest` (4): the touch hint in 16 languages, key equals the code text. Run with kotlinc 2.0.21 (Gradle not run). Device steps: B-237 |
| T62 | Rest on touch (T-224l): `RestTouchLogicTest` (7): archive tap and long press, simple mode overlay and preview, layout preview, downloads Back, update notes, log box height (TV 380 unchanged), donation link only on touch and https, TV texts unchanged. `DictT224lTest` (4): four new texts in 16 languages, keys equal the code texts. Run with kotlinc 2.0.21 (Gradle not run). Device steps: B-238 |
| T65 | Series TMDB id from Xtream (T-227d): `XtreamLogicTest` (5 new): `tmdb`, `tmdb_id`, trimmed, non-digit / negative / 0 / empty / too large give 0, missing gives 0 and keeps the other fields, the placeholder line carries `tmdb` only when known; `SeriesTmdbParseTest` (5): the parser puts the id into the series item, series id unchanged, first non-zero value of the entries wins, non-digit gives 0, joined seasons take the first id. Run with kotlinc 2.0.21 together with `SeasonMergeParseTest` and `SeriesModLogicTest` (33/33; Gradle not run). Device steps: B-241 |
| T64 | Merge by TMDB identity (T-227a): `TitleKeyLogicTest` (6): provider key format equals the Top rated key, no id gives no key, cached id not trusted yet (`trustedCachedId` = 0), provider id wins, identity falls back to the title key. `LangMergeLogicTest` (12 new; `normKey` returns the same instance for a plain key): dash variants are one title, other name variants stay apart without id, same series twice with and without id, same provider id under two names is one card in the app language, same id and same language is one card, same name and language without id stay two, different ids with one name stay two, no ids as before, an id-less language version joins its siblings, a list without merges is the same object, versions are found by the identity key | exists; 26/26 run with kotlinc 2.0.21, not yet with Gradle. Device steps: B-240 |
| T63 | Player guide header and channel list long press on touch (T-224m): `PlayerTouchLogicTest` (4 new, 13 in all): the guide header stays 238 dp on TV, on a phone it leaves room for five channel rows, never drops below the title row or above the TV value, uses real dp with a bad factor; the show details appear only with enough room on touch and always on TV. Long press itself is device only (`tapOrHold`). Run with kotlinc 2.0.21 (Gradle not run). Device steps: B-239 |
| T67 | Cursor return (T-225): `FocusReturnLogicTest` (4): Up and Down into the settings tab bar go to the open tab, Left and Right keep the normal search; the detail memory keys keep the old "c:" / "s:" format and add "d:" for director chips; unknown or empty keys are ignored; each row restores only its own key. Run with kotlinc 2.0.21 (Gradle not run). Device steps: B-180, B-243 |
| T68 | Dead focus rules (T-225): no `focusProperties` with an enter or exit rule without `focusGroup()` / `focusTarget()` as the first focus target after it (Compose ignores such a rule; the settings tab bar had it from T-167 to T-225) | exists as a script (`.claude/scripts/focus-check.py`, read only), run by hand before UI changes; not in CI (CI change needs approval). 0 findings on 11 Dec 2026 (1 before the T-225 fix) |
| T69 | Focus quick fixes (T-226): `FocusReturnLogicTest` adds 1 test: in the Downloads tab Back closes only an episode list that is shown. Run with kotlinc 2.0.21 (5/5 with T67; Gradle not run). Device steps: B-244 |
| T70 | Focus before remove (T-227): `FocusRemoveLogicTest` (6 tests): next row, else previous, else fallback for lists with keys; lists without keys keep the slot except for the last card; unknown rows change nothing. Run with kotlinc 2.0.21 (6/6; Gradle not run). Device steps: B-245 |
| T71 | Sidebar return (T-228): `SidebarReturnLogicTest` (7): the outermost level left by the same key press that entered the sidebar is kept, a level left by an earlier press, a menu pick or a disposed level is forgotten, a level that stored nothing does not replace one that did; the ways back (level, `trackFocus` memory, content target) run in order and stop at the first that works or as soon as the cursor has left the sidebar. Run with kotlinc 2.0.21 (7/7; Gradle not run). Device steps: B-246 | exists (`SidebarReturnLogicTest.kt`) |
| T72 | Zoom inside the focus node (T-229): `FocusZoomLogicTest` (5 tests, the zoomed bring-into-view rectangle, centre and left pivot) and the second check of `.claude/scripts/focus-check.py` ("ZOOM BEFORE FOCUS NODE": `graphicsLayer` with `scaleX` / `scaleY` before `clickable`, `focusable`, `tapOrHold`, ... in the same chain; 37 findings before, 0 after, 2 known open in the player). Run with kotlinc 2.0.21 (Gradle not run); the script runs by hand, not in CI. Device steps: B-247 |
| T73 | Focus during content swaps (T-230): `FocusSwapLogicTest` (8): a swap parks only when the content changes; the anchor can take the focus only while parked; a refused park request and a focus that leaves the anchor end the park; rows remember only for Up and Down (not Left, Right or a direct request); lazy keys are the ids, stay with a moved item and stay unique for repeated ids; the focus wait is never shorter than the old fixed delay. Run with kotlinc 2.0.21 (Gradle not run). Device steps: B-248, B-249, B-250 |
| T74 | Focus swaps and row memory on the device (T-230): no sidebar flash when settings pages, category folders, content choice folders, Add playlist steps and Downloads episodes are swapped; rows (cast, similar titles, person tabs, Sports Hub tabs, filter pills, header tabs) return to the chosen element on Up/Down; own channel lists keep the cursor on a moved channel; dialogs take the focus at once | manual only (needs a device; instrumented D-pad tests need new test dependencies and an emulator in CI: approval needed). Steps: B-248, B-249, B-250. Not run yet |
| T75 | Player zoom inside the focus node (T-231): `.claude/scripts/focus-check.py` reports 0 findings and 0 known open zooms, so `PRoundButton` and `PSkipPill` no longer zoom before their focus node. No JVM test (Compose drawing and focus search). Device steps: B-251. | script, run in session; device not tested |
| T76 | Sports channels off the UI thread (T-232): `SportWatchLogicTest` 7/7: one background job per live list, a result only for its own list, a new list replaces the old one, a failed job can run again, the UI never waits while another thread filters. Run with kotlinc 2.0.21 (Gradle not run). Device steps: B-252. | exists; device not tested |
| T77 | Genre detection (T-233): which titles a pass works on (new, without country), "not found" is not searched again, an unchanged list has nothing to do, the counts line | exists (`ClassifierLogicTest`); run with Gradle |

| T83 | Home "Recently added" row (T-246, #219): `RecentSortLogicTest` 11/11 (new: `homeRowN` with dates equals `newestN`; without dates one title per category in turn; `roundRobin` order and limits). Database lists `HomeDb.newest` and the row wiring: not run here (Android), device steps in B-252 |

| T88 | Texts without an English row (T-247, issue #284): `DictT247Test` (7): nine columns per row, column blocks match the keys, unique keys, no German letters in the English column, placeholders equal in every language, no English copies of long texts, lookup in English, Dutch and German. Check script `.claude/scripts/untranslated-check.py` (0 findings; allow-list `untranslated-allow.txt`): reads the registered dictionary blocks and reports German-looking literals of the app code that have no English result. Not in CI yet (needs approval). Device steps: B-265. | JVM test and script run in session; CI and device not run |
| T86 | Sidebar width in Arabic and Hebrew (T-245): `SidebarWidthLogicTest` 7/7 (3 new: RTL codes, translated labels measured for RTL only, other languages keep the keys). Device steps: B-263. | JVM test run in session; device not tested |
| T66 | Bare end code in the TMDB search (T-227e): `MatchLogicTest` (4 new, 12 in all): "The Godfather DE", "Der Pate DE", "Dark EN", "Money Heist ES", "Mission: Impossible IT" lose the code; "Among Us", "AMONG US", "Kill Bill Vol 2", year endings, a single "DE", lower case, unknown codes and "[DE]" stay; `sameTitle` and `pick` find the exact hit. Run with kotlinc 2.0.21 (Gradle not run). Device steps: B-242 |
| T54 | Home shell on touch (T-224d): Back steps (Movies/Series to Home, Home warns once then quits within 2.5 s, quits at once without confirm exit, at most two gestures), calm trailer never on touch and unchanged on TV | exists (`HomeTouchLogicTest`, `BillboardLogicTest`); 27/27 run with kotlinc 2.0.21, not yet with Gradle |
| T78 | Decorated channel names (T-237): superscript letters folded, trailing country tag dropped only for known tags, English words after a dash kept, "Eurosport 2" stays apart, two guide countries still need a language, trademark sign stays out | exists (`EpgMatchLogicTest`, 6 new cases); 11/11 in that class run with kotlinc 2.0.21 (with stubs for `Kind` and `ParentalLogic`), not yet with Gradle |
| T53 | First start on touch (T-224c): no extra density on any class, "Cancel" / "Back" buttons and scrolling loading column and choice header on touch only (TV unchanged) | exists (`FirstStartTouchLogicTest`); 4/4 run with kotlinc 2.0.21, not yet with Gradle |
| T79 | Subtitle languages (T-238): language list and names, extra languages stored without duplicates, search languages with and without "only my subtitle languages" | exists (`SubLangLogicTest`); run with kotlinc, not yet with Gradle |
| T81 | MDBList chips (T-240): chips in shown order with English labels, empty for OMDb-only sources and without ratings; the row shows IMDb, Rotten Tomatoes and MDBList ratings together | exists (`MdbListLogicTest`, 3 new cases; 28/28 run with kotlinc 2.0.21 and JUnit 4, not Gradle) |
| T80 | Measured frame rate (T-239): rendered frames over a span give 25/50/59.94 snapped to common rates; too short, no frames or backwards counter give nothing; declared rate wins over measured | exists (`Round17Test`, 2 new cases); not run (no Gradle here) |
| T85 | Trailer button choice (T-244, #339): the "Trailer" button always asks in the app or on YouTube, whatever the automatic trailer setting | exists (`DetailTouchLogicTest.trailerButtonAlwaysAsksInTheAppOrOnYoutube`); not yet run with Gradle |

| T82 | Start log text (T-241, #217): sorted and cut tag sets, the settings line names every setting, hidden-set mismatch shows both sides, the miss line | exists (`CacheStartLogicTest`); not run (no Kotlin compiler allowed here), run with Gradle |



| T84 | Titles per provider category (T-243, issue #220): the same title in two categories is kept in both, duplicates are dropped inside one category only, playlist order and empty lists kept; database rows: lowest row number per category, title and language, one category or several | exists (`CategoryTitlesLogicTest`, 10 cases); 10/10 run with kotlinc 2.0.21 and JUnit 4.13.2 (`PlaylistLogic` with a compile-only `StalkerLogic` stub), not yet with Gradle; `BrowseDbLogicTest` not run here |

| T87 | Movie title key (T-243 follow-up): normalized name and year are one title; a year-less entry joins the only known year; several known years keep the year-less entry apart; remakes with two years stay two; merge keeps one version per title in the preferred language | exists (`TitleYearLogicTest`, 14 cases); 14/14 run with kotlinc 2.0.21 and JUnit 4.13.2, not yet with Gradle |
| T89 | Stalker stream cookie (T-259, #309): `StalkerStreamLogicTest` (5: same host gets the MAC cookie, host match ignores case, other host or non-Stalker login gets none, unparseable address gets none). Device steps: B-267. | **not run** in this session (Gradle and Android SDK not available) |
| T90 | Long OK preview popup (T-260): `TitlePreviewLogicTest` (5: first episode of regular seasons, specials after regular seasons, specials as fallback, empty list, trailer delay 2 s). Device steps: B-268. | JVM test run 5/5 with bundled Kotlin 2.0.21; Compose layout not run |
| T91 | Sports Hub sport bar and tab order (T-262a): stored tab numbers keep their meaning, Archive index 7 reserved and hidden, screen order, sport and favourites filter, chip counts, chips for sports with games | exists (`SportHubLogicTest`, `SportFilterLogicTest`); 23/23 run with kotlinc 2.0.21, not yet with Gradle. Device steps: B-273 |
| T92 | Sports Hub Overview (T-262b): "Today for you" order (live, next kick-offs, results) and limit, only own games, live and total games per league, favourite leagues else popular, rows of four cards, Overview uses the sport bar | exists (`SportFilterLogicTest`, 14 tests); run with kotlinc 2.0.21 with `SportHubLogicTest` (30/30), not yet with Gradle |
| T93 | Sports Hub Live (T-262c): flat list order (your games, popularity, competition, start), competition list unique and most popular first | exists (`SportFilterLogicTest`, 17 tests); run with kotlinc 2.0.21 with `SportHubLogicTest` (33/33), not yet with Gradle |
| T94 | Sports Hub Schedule (T-262d): day chips (-1..5 plus the chosen day, clamped to -7..14), chip kinds, order by kick-off time, popularity, name | exists (`SportFilterLogicTest`, 8 more tests); not run yet (neither kotlinc nor Gradle in the writing session) |
| T95 | Sports Hub Leagues and Teams (T-262e): top leagues by popularity (else the first eight), nothing lost between grid and chips, league choice falls back when the sport changes, team search by name and abbreviation, favourites first, bar on tabs 3 and 4 | exists (`SportFilterLogicTest`, 15 more tests); run with kotlinc 2.0.21: `SportFilterLogicTest` 42/42 (with the T-262d tests), not yet with Gradle |
| T96 | Sports Hub Favorites and Channels (T-262f): form of a team (latest five finished games, oldest first, skipped without score), outcome, same-team rule (id, else name), unknown sport stays visible, guide category to sport key, favourite shows by team name, progress, bar on tabs 5 and 6; texts in 16 languages | exists (`SportFilterLogicTest` 62/62, `DictT262fTest` 6/6); run with kotlinc 2.0.21, not yet with Gradle |
| T97 | Sports Hub reminders and "Hide results" (T-262f, D5): reminder text format round trip and damaged lines, toggle and cap of 40, due ten minutes before the start, stale after 30 minutes, broadcast key; only finished games hide the score | exists (`SportReminderLogicTest` 14, `SportFilterLogicTest` 3 more); 79/79 run with kotlinc 2.0.21, not yet with Gradle |
| T98 | Sports Hub Archive tab (T-262g): day range from the archive (today back, at most 7 days, today only without an archive), chips newest first, only finished games are candidates, show start within 3 hours of the kick-off, best show (nearest start, ended, playable, named by the game), hits ranked one per channel, channel read order and cap, list order, tab visible and old stored settings keep their meaning | exists (`SportArchiveLogicTest` 19, `SportHubLogicTest`, `SportFilterLogicTest` updated, `DictT262gTest` 7); 111/111 run with kotlinc 2.0.21, not yet with Gradle |

Manual checks on a device or Fire TV, for each release:

| # | Check | Status |
|---|---|---|
| M1 | Playback of HLS, DASH and provider streams | per release |
| M2 | Software audio on headphones and Bluetooth | per release |
| M3 | Phone import and phone search over Wi-Fi | per release |
| M4 | Remote focus and navigation | per release |
| M5 | Update over the previous release: same signature, data kept | per release |
| M6 | Playlist mode switch, favorite order, demo mode, settings reset (open in `docs/tasks/WORK_STATE.md`) | open |

Not planned now: instrumented tests on an emulator in CI.

## Known state

- The audit counted 231 `@Test` functions in 31 test files.
- `PhoneImportTest`: 10 of 10 passed in the maintainer's run on 2026-11-11 (T-001 done).
- `Round25Test.parsesTraktJsonTolerantly` (`Round25Test.kt:70`) was red (expected `[Heat, Lost]`, was `[]`) because `org.json` is only a stub in local unit tests. T-001b added `testImplementation("org.json:json:20250517")` (commit `75e1892`). After that the maintainer reported a successful test run on 2026-11-11.
  - `org.json:json` is used for unit tests only; it is not part of the APK. Its "JSON License" is not OSI-approved (see [SECURITY.md](SECURITY.md), item 14).
- Exact Gradle totals ("X tests completed, Y failed") after T-001b: PENDING.
- Lint: 9 errors, 203 warnings, 10 hints (baseline 2026-11-11). Details in the baseline file.

## Tests that cannot run as plain JVM tests

`PlayerLogic.kt` imports Media3. Therefore `PlayerLogicTest`, `PlayerBufferTest` and `CoreLogicTest` depend on Media3 classes. The audit could not run them outside Gradle. Detaching `PlayerLogic` from Media3 is a prerequisite for splitting `PlayerScreen.kt` (P5). All other `*Logic.kt` files have no Android imports.

## Automatic device test (T-110, test build)

`tools/device-test/t108-autotest.sh` runs the T-108 device sequence on an emulator or device with one command (add a large playlist,
guide, favorite from the database, reload, cancelled reload, restart) and writes `autotest-report-<date>.txt`. Address in
`~/.ipvio-autotest-url`. Unattended: `tools/device-test/t108-watch.sh` tests every new commit and pushes the reports to the branch `device-reports`. Details: `docs/tasks/T-110-device-autotest.md`. Checks: `AutoTestLogic.kt` (`AutoTestLogicTest`).

## Only meaningful on a device

Unit tests cannot cover these. Each needs a test step for the maintainer after a change:

| Area | Why | Source |
|---|---|---|
| Phone import, transfer and phone search over real Wi-Fi | HTTP server on the TV, access code, QR code. The emulator test used `adb forward` and a PC browser (T-002) | `PhoneImport.kt`, `RemoteHub.kt` |
| Software audio (headphones, Bluetooth) | FFmpeg decoder is loaded by reflection; Media3 1.11.1 with decoder 1.9.0+1 is untested | `SoftAudio.kt:24`, `app/build.gradle.kts:96-102` |
| R8 release build (T-024) | earlier R8 builds did not start; start, software audio and scrolling need a device | [ADR 0005](adr/0005-r8-whole-app.md), `docs/tasks/T-024-r8-whole-app.md` |
| Playback of HLS, DASH and provider streams | needs real providers | `PlayerScreen.kt` |
| Stream check on the detail page (T-033) | real providers, one-connection accounts, MKV/MP4 with index at the end | `MediaProbe.kt`, `docs/tasks/T-033-media-probe.md` |
| Live rewind, recording, second stream, multi view | player and storage behaviour | `LiveTimeshift.kt`, `Recorder.kt`, `DualView.kt`, `MultiView.kt` |
| Remote-control focus and navigation | TV focus handling | `Nav.kt` |
| Alarms and reminders after reboot | `BootReceiver`, `ReminderReceiver` | `AndroidManifest.xml:39-71` |
| App update install | signature check and installer | `AppUpdate.kt` |
| Devices without Android Keystore | plaintext fallback in `Secrets` | `Secrets.kt:14-15` |
| TLS fallback with real providers | hostname mismatch case | `TlsFallback.kt:47-65` |
| Low-memory devices (1 GB) | memory use, `largeHeap` | `Mem.kt` |

## Rules

- Never report a test as passed unless it was run (CLAUDE.md section 3).
- Test names and some test classes are still German or named `Round17Test` to `Round25Test`; renaming is planned in P4.
