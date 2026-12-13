# T-241 Recently updated series move to the top of the series rows

- **Issue:** #333 "Feature requests: Recently updated TV series and grouping movie versions", request 1 (split from request 2, which is T-242).
- **Status:** PLANNED. No code change yet. Waiting for the maintainer's approval (CLAUDE.md section 6: visible effect on existing users, and a possible storage question).
- **Branch:** `claude/plan-333-features` (from `dev`). Planning only. No pull request.
- **Depends on:** none that blocks it. Related: B-149 / T-159 ("Last modified" sort), new-episode notice (`NewEpisodes.kt`, see problem 2 below, a separate task).
- **IDs:** T-241 is the next free task ID after `docs/tasks/` ends at T-240. Register and test IDs are not reserved yet: next free are B-259 and TESTING T82 (`docs/tasks/WORK_STATE.md`). They are taken when implementation starts.

## 0. What the maintainer already said on the issue

On 2026-12-11 the maintainer replied on #333: favourite series get a notice under the bell icon when a new episode appears, and TV shows > Sort > "Last modified" puts series with new episodes first. The maintainer asked for the playlist type and series name if no notice comes. A second commenter then reported:

1. The "Last modified" sort works, but the list takes a long time to load and the old order stays on screen without any loading indicator.
2. No notice arrived for four favourite Xtream series (Dexter: Resurrection, Only Murders in the Building, Tulsa King, Scrubs).

Request 1 of the original issue asks for something the user does not find in the app today: the series that got a new episode should move to the top of the **recently added** order, or there should be a **Recently Updated Series** section. The sort exists, but it is a separate sort choice and not the default order of the series rows.

## 1. Goal

Series that the provider has updated (new episodes, Xtream `last_modified`) appear first in the series rows that show "recently added": the Home row "Neue Serien" and the default order "Neu hinzugefügt" of TV shows. Movies, M3U lists and series without a provider date keep their current order.

This plan covers the order only. The notice bug and the sort speed are separate problems (section 6).

## 2. Current state (read from the code)

| Item | Where | Fact |
|---|---|---|
| Date of a series | `XtreamApi.writeSeries` (`XtreamApi.kt` ~line 305) | Series get `last_modified` from `get_series`. It is stored in a side file per playlist (`SeriesMod.kt`, `smod_*.tsv`), **not** in `Item.added`. |
| `Item.added` for series | `XtreamLogic.seriesOf` (`XtreamLogic.kt` ~line 136) | Not set for series (default 0). Only movies (`added` attribute, line 119) and episodes carry the provider's `added` date. |
| Home row "Neue Serien" | `HomeScreen.kt` line ~391: `RecentSortLogic.newestN(rowSeries, 40) { it.added }` | Series have `added = 0`, so the row falls back to the playlist order (last entry first). This is why a series with a new episode does not move up. |
| Boomer layout row "news" | `Boomer.kt` line ~228: `d.series.takeLast(20).reversed()` | Same result: playlist order. |
| Browse "Neu hinzugefügt" for series | sort index 0 (`BrowseScreen.kt`, `SORTS`), `RecentSortLogic.newestFirst` | Uses `added`, so also playlist order for series. |
| Browse "Zuletzt geändert" | sort index 9 (`SeriesModLogic.SORT_INDEX`), `BrowseScreen.kt` lines ~411 and ~433, behaviour B-149 | The only place that sorts series by `last_modified`. It is an extra choice the user must select. |
| Date lookup | `SeriesMod.of(item)` (`SeriesMod.kt` line 45) | For each call: parses the lazy URL (`XtreamLogic.parseLazy`) and reads the map. |
| Database mode | `BrowseDbLogic.kt`, `BrowseDb.kt`; `rank_new` column written at import (`CatalogLogic.kt` `UPDATE_RANKS`) | **Unverified:** whether the Home rows in database mode use the same `added` order. If `rank_new` is built from `added`, series have no rank. Changing that is a stored-data change (see risks). |

## 3. Options

**Option A (recommended): order by the provider date in the existing rows.**
- Define one pure function: date of a series = provider `last_modified` (from `SeriesMod`), else 0. Use it in the Home row "Neue Serien", in the Boomer "news" row and in the default series order (index 0) for TV shows. Dated series first, newest first; undated series keep the current order behind them, as B-149 already does.
- No stored data changes. The side file and the sort indexes stay as they are.
- The user does not need to find a new sort: the rows already show the answer.
- Visible change for every Xtream user with series: the order of two rows changes. Needs approval.

**Option B: write `last_modified` into `Item.added` for series when the list is built.**
- Would make all `added`-based code work at once.
- Changes the cache/database content of existing playlists (`added` column, `rank_new`). Needs a storage approval and a migration plan (CLAUDE.md section 6). Not recommended for this request.

**Option C: a new "Recently updated series" row on Home.**
- New `HomeLayout` block ID. The block list is stored in the user's layout preference (`ipvio_*layout`), so a new ID changes stored data and the layout of existing users. Needs approval and a design check (`docs/DESIGN.md`, `/ui-system`). Possible later, not now.

## 4. Affected files (Option A)

| File | Reason |
|---|---|
| `app/src/main/java/com/ipvio/stream/SeriesModLogic.kt` | Pure function "series date for ordering" and a per-list date map, so each date is read once (also the likely speed fix, see section 6). |
| `app/src/main/java/com/ipvio/stream/RecentSortLogic.kt` | Accept the series date as the key in `newestN` / `newestFirst` (no change for movies; keep the no-date fallback exactly as now). |
| `app/src/main/java/com/ipvio/stream/HomeScreen.kt` (~lines 390–391) | Home row "Neue Serien" uses the series date key. |
| `app/src/main/java/com/ipvio/stream/Boomer.kt` (~line 228) | Boomer layout row "news" uses the same key, so both layouts agree. |
| `app/src/main/java/com/ipvio/stream/BrowseScreen.kt` (sort branch for index 0, series only) | Default order of TV shows uses the same key. Movies untouched. |
| `app/src/main/java/com/ipvio/stream/BrowseDbLogic.kt` / `BrowseDb.kt` | **Only if** database mode shows a different order (unverified). Decision needed (section 7). |
| `app/src/test/java/com/ipvio/stream/RecentSortLogicTest.kt`, `SeriesModLogicTest.kt` | JVM tests for the new key, fallback and order (CLAUDE.md section 17). |
| `docs/BEHAVIOUR-REGISTER.md` | New entry (next free B-259) for the Home and Browse order. B-149 text updated if the default order changes. |
| `docs/FEATURES.md` | Row for the series order. |
| `docs/TESTING.md` | Test entry T82. |
| `CHANGELOG.md` | Entry under `## Unreleased`. |
| `docs/tasks/WORK_STATE.md` | Handoff (CLAUDE.md section 8). |

No file that holds a protected name changes: the `smod_` file prefix, `SORT_INDEX = 9`, the `browse_sort` stored values, the Backup key list and the layout block IDs stay as they are.

## 5. Acceptance criteria (Option A)

1. Xtream API playlist, Home: "Neue Serien" lists the series with the newest provider `last_modified` first. A series that got a new episode is at the top after the playlist is reloaded.
2. Xtream API playlist, TV shows > Sort "Neu hinzugefügt" (index 0): the same order for series.
3. Series without a provider date keep the current order, behind the dated ones.
4. Movies: home row and sort unchanged (JVM test and device check).
5. M3U list (no dates) and get.php lists without a matched date: order identical to before. JVM test with an all-zero input gives the old order.
6. Boomer layout "news" row shows the same order as the Home row.
7. No change to stored files, sort indexes, layout block IDs or the `smod_` file format (`protected-check.sh` clean).
8. Database mode: same result as memory mode, or the difference is documented as a known limit (open question 2).
9. New behaviour is in `BEHAVIOUR-REGISTER.md` with device test steps; marked **not device tested** until run on a device.

## 6. Problems found, not part of this task

These are separate problems. CLAUDE.md section 2, principle 6, asks for one problem per task. The maintainer should decide whether to split them (recommended).

- **P1 Notices for favourite series do not arrive (suspected cause found).** `NewEpisodes.check` (`NewEpisodes.kt` ~line 45) skips series that still have a placeholder (`XtreamLogic.isLazy`). For Xtream playlists, series are placeholders until they are opened, so a favourite that was never opened is never compared. This fits the four series in the second comment. **Unverified** on a device. Suggested task: to be given an ID when split.
- **P2 "Last modified" sort loads slowly (hypothesis).** `SeriesModLogic.sortNewestFirst` calls `sortedByDescending(modOf)` with `SeriesMod.of`, which parses the lazy URL on every call. Sorting calls the key function many times per item. **Unverified**: not measured. Option A's per-list date map would fix it as a side effect. If P2 needs its own loading indicator, that is another task.

## 7. Risks

- **Visible change for existing users.** Two rows change order for everyone with Xtream series. Approval needed (CLAUDE.md section 6).
- **Provider meaning of `last_modified` is unverified.** It may also change on metadata edits, not only on new episodes. Then unrelated series move up. Check with the user's playlist (the four series from the second comment) before merging.
- **Missing dates.** Some providers send no `last_modified`; those keep the old order, so the feature has no effect there. Known limit, to be stated in the register.
- **Database mode.** If `rank_new` is built from `added`, a true fix changes the database content of existing users (a stored-data change). Option A must not write new ranks without approval.
- **Memory and speed on Fire TV Stick.** The date map must be built once per list, not per row or per comparison.
- **Get.php lists** match series by name (`SeriesMod.BY_NAME`). Wrong name matches could move the wrong series up. Keep the existing name key; add a test.

## 8. Documentation needed

- `docs/BEHAVIOUR-REGISTER.md`: new entry B-259 (Home "Neue Serien" and TV shows "Neu hinzugefügt" order); update B-149 if the default order changes.
- `docs/FEATURES.md`: series order row.
- `docs/TESTING.md`: T82 with the JVM tests.
- `CHANGELOG.md` under `## Unreleased`. User-facing wording in English only, no German labels (CLAUDE.md section 4). The English label of the sort is "Last modified" and of the row "Recently added" (check against `Dict*.kt` before writing).
- `docs/tasks/WORK_STATE.md`: handoff.
- Release notes: only at release time (CLAUDE.md section 18).

## 9. Test plan

**Checks that can run here (CLAUDE.md section 3):**
- JVM tests for the pure functions (pure Kotlin, no Android imports) with kotlinc and JUnit, as done for T-240. Report them as run only when they were run.
- `.claude/scripts/behaviour-check.sh`, `english-check.sh`, `protected-check.sh`.

**Device steps for the maintainer (not device tested yet):**
1. Xtream API playlist, reload. Home: "Neue Serien" starts with the series whose provider date is newest.
2. TV shows > Sort "Neu hinzugefügt": the same first series as in step 1.
3. Pick a series that has a new episode on the provider. After a reload it is at the top of both places.
4. Movies > Sort and Home "Neue Filme": unchanged.
5. M3U playlist: Home rows and sorts are unchanged from the previous release.
6. Switch on database mode and repeat steps 1 and 2.
7. Settings > Backup: export and import a backup, check that the order and the playlists are still there.

## 10. Open questions for the maintainer

1. **Option A (order in the existing rows) or Option C (new Home row)?** Recommendation: A. It needs no new layout entry.
2. **Database mode:** should the same order apply there (a stored-data change for `rank_new`, needs approval), or is memory mode enough for now?
3. **Split P1 (notices) and P2 (slow sort) into their own tasks?** Recommendation: yes.
4. **Provider data:** can the user send the `last_modified` values of the four series for a before and after reload, so we can check that the date really changes only on new episodes?
5. **Should the default order of TV shows change for everyone**, or only the Home row? Recommendation: both, so the two places agree.

## 11. Decisions taken in this plan (assumptions, change if wrong)

- Option A is the plan. Options B and C are described, not chosen.
- P1 and P2 are listed as separate problems and are not part of T-241.
- No new GitHub comment, no pull request (the issue is answered by the maintainer already).

## 12. Status

- Analysis: done from the code (not run on a device). Items marked **unverified** are not checked.
- Implementation: not started (approval pending).
- Test results: none. No Gradle, no device, no run.
