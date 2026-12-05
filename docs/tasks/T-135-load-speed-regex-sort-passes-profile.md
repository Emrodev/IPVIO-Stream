# T-135 – Load speed of very large playlists: parser without per-entry regular expressions, sort passes once, load profile

Status: **implemented on `claude/t108-database-performance-input-jsicf2`**, not built locally (no Android SDK here), not device
tested. Depends on: T-134 (fast test build, timing lines), T-108 (database mode, pull request #215). Next after the handoff of
2026-12-05 ("load speed of very large playlists").

## Goal

First load of a list with up to 500,000 titles in at most 5 minutes on a Fire TV Stick 4K (maintainer). No parallel parsing
(maintainer decision 2026-12-05).

Starting point (commit 7529b0b, 563 MB Xtream list, 297,656 titles, 1,428,867 episodes): app start to first titles 558 s;
download 68 s, gap before the parse 39 s, parse 252 s, insert 52 s, ranks 61 s (sort passes 53.6 s), indexes 12 s, stored
list 19 s.

## Analysis

1. **The parse is slow per entry, not because of memory.** The counting pass of d025bce ("list checked", 122 s) read the same
   file with an almost empty heap and did little more than read, split lines and classify each entry; the plain category scan
   before the parse reads the file in under 39 s. So classifying 1.83 million entries cost about 85 s without memory
   pressure, about 45 µs per entry. On a PC the whole parse of a similar list takes about 5 s.
2. **Regular expressions per entry.** Every episode line ran at least two regular expressions (`SE_REST` for season and
   episode, `LANG` for the language code at the start of the name); entries in a category without a language tag ran four more
   (`ParentalLogic` twice on an empty text, `TAG_START`, `TAG_END`); entries in a category with a quality word ("HD", "4K", …)
   ran up to three more on "name category". On Android every call goes through ICU: a native matcher per call, the text copied
   into it, the matcher released later by the runtime. The PC benchmarks of earlier rounds ran Java's own regular expressions,
   which are cheap on the JIT, so they could not show this. **Not measured on the device yet**: the load profile below shows the
   real share.
3. **Sort passes.** "title all 20.9 s" against "title first row 2.3 s" (and 32.3 s against 2.1 s for the merge pass): one whole
   sorted run costs about 2 s, the rest is Android running the sorted query again for every further 2 MB cursor window.
4. **Search keys while writing.** Every movie and series title went through `java.text.Normalizer` and a regular expression
   (`SearchIndex.norm`), both native calls on Android, although almost all titles are plain ASCII.

## Changes

| File | Change | Reason |
|---|---|---|
| `ParseFastLogic.kt` (new, pure) | hand-written forms of `SE_REST`, `LANG`, `TAG_START`, `TAG_END` and the three quality patterns; they decide only on plain ASCII and answer UNSURE at the first other character, then the caller runs the regular expression as before | analysis 2; Android's `\s`, `\d`, `\w`, `\b` and case folding differ from Java's only outside ASCII, so the result is always the one of the regular expression on the device |
| `Models.kt` (`M3uParser`) | `seMatch` and the episode language code (`langPrefix`) use the fast forms; the quality of an entry is the higher of the level of its name and the level of its category, the category level kept per category | none of the quality patterns can match across the space of "name category", so this equals the old result |
| `LangTagLogic.kt` | `detectTagged` uses the fast forms; `of` skips the adult check for an empty category (it can never match one) | analysis 2 |
| `SearchLogic.kt` (`SearchIndex.norm`) | plain ASCII: the lower-case text, without the decomposition and the regular expression | analysis 4; same result |
| `BrowseDbLogic.kt`, `CatalogWriter.kt` | the title and merge passes are sorted once into a temporary table (`temp.rank_pass`, row number in sort order) and read back in blocks of 10,000 rows by row number | analysis 3; each block fits one cursor window |
| `LoadLogic.kt` (`scanGroups`) | the category of an `#EXTINF` line is read once (it was read before and after `trim`) and a run of equal names is made lower case once | the scan before the parse reads the whole file; same result |
| `LoadProfileLogic.kt` (new, pure), `LoadProfile.kt` (new), `LinePump.kt`, `PlaylistStore.kt` | test builds only (debug and `fasttest`): a load profile for the steps "category scan", "parse", "database" and "stored list": stack samples of the loading thread and the reader thread every 50 ms, processor time of the app and the thread, the runtime's garbage collection (count, time, blocking), allocated memory, heap, reader and parser waiting times; lines "Load stats …" and "Profile …" in Settings > Diagnostics > Log | the next measurement shows where the remaining time goes on the device, instead of guessing from PC numbers |
| `PlaylistStore.kt` | timing lines "list categories scanned" and "provider categories asked" | the 39 s between download and parse are split |

The build for users never starts the profile (`LoadProfile.on`); its other changes are the same results with less work.
Reading the lines: "Load stats parse" covers the whole parse step **including** the database insert, which runs on the same
thread (the "Speed S7: list read and parsed" line leaves the insert out); "Load stats database" covers ranks, indexes and the
meta data; "app CPU" counts every thread of the app (reader, garbage collection, user interface).

## Expected (not measured)

- Sort passes: 53.6 s → about 5–6 s (one sort per pass plus reading).
- Parse and insert: less, by an unknown amount (ICU calls per entry removed; measured on the PC: 19 % faster with Java's
  regular expressions, which are far cheaper than ICU's).
- The profile costs a little time itself: the line "taking the samples took" gives it.

## Checks

- Host: the new parser gives a byte-identical result on a generated list of 200,000 entries (episodes, tags, quality words,
  umlauts, Greek letters) against the parser of 84eba72 (`kotlinc` 2.0.21, pure files). `temp.rank_pass` keeps the order of
  both sorted passes (Python `sqlite3` 3.53, 300,000 rows, the same statements); Android 7 has SQLite 3.9.2, where
  `INSERT … SELECT … ORDER BY` inserts in the same order (**not checked on 3.9.2 itself**).
- JVM tests (`kotlinc` 2.0.21 with the pure files, not Gradle): 806 tests green, among them the new `ParseFastLogicTest`
  (every fast form against its regular expression on fixed, random and token-built texts with and without non-ASCII; the
  parser's episode match, quality, `detectTagged`, category scan and search key against the old code) and
  `LoadProfileLogicTest`. 33 test files need Android classes and run in CI only.
- Behaviour check: 163 markers, 0 missing. Protected check: no change. English check: no finding.
- Android files (`CatalogWriter`, `LoadProfile`, `PlaylistStore`) compile only in CI.

## Risks

- The fast forms are exact only if the reasoning about ASCII holds for ICU; any other character goes to the regular expression.
- `temp.rank_pass` uses about the memory of one sorted pass in SQLite's temporary storage (as the sort did before).
- Test builds: the profile pauses the loading thread for a moment every 50 ms.

## Test steps (maintainer)

1. CI run of this branch: artifact `ipvio-stream-fasttest`; uninstall the old test app if Android refuses the install.
2. Add the same large playlist (first add). Afterwards Settings > Diagnostics > "Open on phone": send the whole log of the
   load with the times of the lines (about 150 lines: "Speed", "Database", "Load stats", "Profile" and the lines between them;
   the times show the about 55 s of the last measurement that no step line covers).
3. Open a series with many episodes, Movies sorted A–Z and "Newly added": same as before (titles, order, episodes).

## Measurement

(to be filled in with the maintainer's report)
