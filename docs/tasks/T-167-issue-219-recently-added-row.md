# T-167: "Recently added" row keeps one provider category at the front (issue #219)

**Status:** analysed, plan only. Not implemented: the cause is a data case, and the fix changes what the row shows for every user with that data (CLAUDE.md section 6). The maintainer chooses the behaviour.
**Issue:** #219, "Bug: 'Recently added' row keeps one provider category at the front". Refers to #125 (closed), which asked for the row to match the "Recently added" page.
**Behaviour entries:** the row is described by #125 and #22; no B entry yet covers the row order for undated lists. Add one with the decision.

## Goal

The home row "Neu hinzugefügt" (Recently added) shows the newest titles, and it changes when new titles arrive, so that one provider category does not stay at the front.

## Checked on origin/dev (a791ba3)

- The row (`HomeScreen.kt:390-391`) takes `RecentSortLogic.newestN(rowMovies, 40) { it.added }`. The "Neu hinzugefügt" page uses the same list and the same order (#125). So row and page agree.
- `RecentSortLogic.newestN` (`RecentSortLogic.kt`):
  - with dates: the 40 newest by `added`, newest first;
  - **without any date** (no `added` on any title, typical for M3U lists and older caches): `items.takeLast(n).asReversed()`, i.e. the last 40 entries of the playlist, last first.
- Database mode (`CatalogModeLogic.Window`): the kept titles are newest first by date across all categories, not per category. Undated titles keep the end of the playlist, as above.

## Most likely reading (unverified)

The playlist has no `added` dates (M3U, or a provider that does not send `added`). The row then shows the last 40 entries of the file. Those belong to the last category in the file, so the row stays the same until the playlist changes, and that category stays at the front. This matches "does not change" and "one provider category at the front" in the issue.

Second possibility: the provider sends `added` in batches per category (the whole category has the same date). Then the newest date is one category. This matches the page as well, so it is data, not a code error.

## Options

**A: keep as it is, answer the reporter.** The row follows the dates when the playlist has them. For playlists without dates, the playlist order is the only information.

**B: for undated lists, spread the row across categories (round robin over the playlist's categories, newest entries first in each).** Changes what undated users see; the row changes order over categories, not only at the end of the file. Needs its own pure logic and JVM tests (`RecentSortLogic` tests exist).

**C: for undated lists, hide the row.** Simple, but removes a visible row for those users. Needs approval (CLAUDE.md section 6: removing a visible feature).

**Recommendation:** B, if the maintainer confirms the reporter's playlist has no `added` dates. Check first whether it has them (see questions).

## Affected files (for B)

- `app/src/main/java/com/ipvio/stream/RecentSortLogic.kt` (`newestN` undated branch).
- `app/src/main/java/com/ipvio/stream/HomeScreen.kt` (row source, unchanged in shape).
- The "Neu hinzugefügt" page uses `newestFirst` (`BrowseScreen.kt`): it must keep the same order (#125), so the same change applies there or the two drift apart.
- Test: `app/src/test/java/com/ipvio/stream/` (existing `RecentSortLogic` tests, extended).

## Risks

- Row and page must change together (#125 rule), or the two disagree again.
- Database mode has its own undated rule (`CatalogModeLogic.Window`). It must stay the same as the in-memory rule.
- Visible change for every undated playlist.

## Open questions for the maintainer

1. Does the reporter's playlist have `added` dates? (Diagnostics or the row's title dates; an M3U playlist has none.)
2. Which option: A, B or C? Recommendation B for undated lists.

## Test steps for the maintainer

1. Playlist with dates: the row shows the newest titles; after a playlist refresh with new titles, they appear first.
2. Undated M3U playlist: note the first category in the row. After option B: the row shows titles of several categories.
3. The "Neu hinzugefügt" page shows the same first titles as the row.

## Documentation needed after a decision

- `docs/BEHAVIOUR-REGISTER.md` (row order, undated case), `CHANGELOG.md`.

## Test results

- Checks run: code read on `origin/dev` (a791ba3). No build, no JVM test, no device test (no Android SDK or device here).
