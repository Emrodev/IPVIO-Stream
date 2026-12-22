# T-390 - "Last modified" of series does nothing in the database mode (issue #479)

## Goal
The sort "Last modified" orders series by the provider's change date again.

## Cause (from the code, not reproduced on a device)
1.5.8 loads Xtream logins through the API first (T-300). `SeriesMod` then stores the dates by series ID. The database mode sorts with cards
that have no episodes (`Catalog.cardsByRow`), so no address and no series ID; every date was 0 and the order stayed "Recently added"
(which in 1.5.8 had no series dates at all).

## Affected files
`SeriesModLogic.kt` (`sortDate`), `BrowseScreen.kt`. T-368 (already in `dev`) stores "last_modified" as the added date of API series.

## Acceptance criteria
Series with a newer change date come first, also in the database mode, after one reload of the playlist.

## Risks
Titles without a `SeriesMod` value but with an added date (for example Stalker series) now sort by that date among the dated ones.

## Documentation
CHANGELOG, B-454, T276.

## Test results
`SeriesModLogicTest` +1 (see the pull request for the run). Device: not tested.

## Status
Done in code.
