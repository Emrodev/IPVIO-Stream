# T-274: Xtream movies and series straight into the database (T-271 package P4)

- **Status:** not implemented, abort rule applied before any code change (2026-12-14); old text path stays the only path
- **Depends on:** T-272, T-273 (both green).

## Goal
`XtreamApi` rows for movies and series go to `CatalogWriter` without the intermediate get.php text list and second parse. A row builder shared with the parser keeps ids (`url.hashCode()`, `"s_" + key`) and `Item.mk` identical: JVM round-trip test comparing old path and new path on sample player_api JSON (movies, series, odd fields, missing fields). Live channels stay as today. Fallback to the old text path on any error. IPTV core: if the risk to playlist loading is unclear, apply the abort rule and leave the old path.

## Approval and decisions (maintainer, 2026-12-13)

- The maintainer approved the database rebuild after T-271 and delegated the decisions: "decide everything important", copying VesperTV code is allowed where needed (keep a KDoc origin line for verbatim ports, GPL-3.0-only).
- Decisions taken from the T-271 open questions: (1) the baseline is measured by the maintainer on device with the existing Diag start/load lines, before and after this update; (2) a one-time background database build on first start is acceptable for existing users; (3) the Xtream direct write (T-274) is done in this series, last, and only if T-272 and T-273 are green; otherwise it is left open.
- Still not allowed: deleting or renaming any existing user file (`pl_<key>.bin`, `pl_<key>.m3u.gz` stay; cleanup P7 stays off for at least one release), new or upgraded dependencies (framework SQLiteOpenHelper only), backup JSON changes, renaming SharedPreferences names or keys. A new preference key only if unavoidable, documented in the task file and in docs/ (protected area).
- The runtime fallback to the memory path (`DbFailed`) and the rollback switch `CatalogSwitch.DB_MODE` stay.
- Plan and facts: docs/tasks/T-271-playlist-database-plan.md, ADR docs/adr/0008-playlist-database-default.md (set to Accepted by T-272).

## Decision (2026-12-14, worker session): abort rule, no code change

No code was written and nothing was committed besides this note, so there is nothing to revert. The old path (`XtreamApi.write` text list, `M3uParser`, `CatalogWriter`) is unchanged and stays the default. Reasons, all verified in the code on `claude/vesper-refactor` (dec6fb8):

1. **The text file is the interface of the whole load, not an internal detail.** `downloadApi` returns `(File, Charset)`; six call sites pass that file on (`downloadWithRetry`, `downloadAsking` with its parallel language and content question, the get.php-aside fallback around `PlaylistStore.kt:1340`, `rechoose`, `load`, refresh of other lists). `buildOnce` uses `src.length()` for `skipCheck`, `enoughStorage`, `holdsAll` (T-272) and the whole-list window; it runs `scanStream` (language question) and `askContent` (`scanCategories`) as separate passes over `src`. A direct write has to replace or bypass every one of these, or fall back to the text path in each of those cases. The set of cases that still need text is large (any list that asks a question, any low-storage or `DbFailed` retry, any reuse of a finished raw file within `RAW_MAX_AGE`).
2. **The stored list `pl_<key>.m3u.gz` is still required.** It is written by the parse (`readFile(..., teeTo)`) and read by language change (`LangFilter.setAndApply`), `rechoose`, `BUILD_FROM_STORED` and the T-272 migration, and it is the rollback file (ADR 0008, P7 off). A direct path that skips the text would leave a stale `.m3u.gz` next to a new database, a user-visible regression, or it has to write the same text anyway, which removes most of the saving.
3. **Byte sizes come from the text.** `Stats` counts `info.length + url.length + 2` per entry; `langBytes`, the memory estimate (`LoadLogic.estimate`), the `.bin` header and the window budget (`holdsAll`, `RAW_TO_HEAP`) are derived from it. Identical sizes need identical text lengths, so a row builder must still produce the get.php-format text per row.
4. **The gain is unmeasured and probably small.** What a direct path would save is the raw-file write, its read and the line split. The dominant parse cost stays: kind and language detection, `clean()`, quality, series grouping (`SeriesKeyLogic`, season merge, split-off keys). Ids (`IdAlias.idOf(url)`, `"s_" + key`) and `Item.mk` come from that code; re-implementing it per row for a second source would be the real risk, and sharing it means feeding the same `Entry` (info, name, group, url) into the same body, which is what the text path already does. No baseline number (T-271 section 8, "request time per kind", "parse") exists yet on a device to show a gain.
5. **Not verifiable here.** No Gradle, no Android classpath: `XtreamApi` (android `JsonReader`) and `PlaylistStore.buildOnce` cannot be compiled or run here, and device behaviour of the language question, resume of a finished raw file and the fallback cannot be tested. A JVM round trip of the parser level could be written, but it would prove only the part that is identical by construction.

Result: the risk to playlist loading is not clear and the benefit is not measured, so the abort rule applies (T-271 plan, section 9: P4 is the largest IPTV core change).

## If this is picked up later (not before a device baseline)

- Measure first (T-271 P8 baseline plus the T-273 Diagnostics line): how long does the raw-file write, read and line split take on a large list compared with the parse itself? Only a clear share justifies P4.
- Smallest safe design: keep the text lines (get.php format) as the single format, but stream them from `XtreamApi` through a pipe into `readFile`'s `Reader`, so the raw file and its re-read are skipped while `M3uParser`, the `.m3u.gz` tee, byte sizes and ids stay untouched. The question passes (`scanStream`, `askContent`) and the reuse of a finished raw file keep the file path. This needs a design review of `downloadAsking` and `downloadWithRetry` first.
- Required test: the JVM round trip of this task (same player_api JSON with unicode names, duplicate ids, missing fields and hidden categories through the old and the new path, all `Item` fields, order and counts equal). Not written now because no new path exists.

## Test results

- No code changed, so no test was needed or run. `behaviour-check.sh` 802 markers, 0 missing; `english-check.sh` no German word; `protected-check.sh` no change; `ui-check.sh` 0 over baseline (all run, docs-only change).
- CI: docs-only commit; the last code commit 6c80940 (T-273) is green.
