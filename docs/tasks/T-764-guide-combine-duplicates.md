# T-764 The TV guide combines duplicate channels like Live TV

Issue #695.

## Problem
With "Combine duplicate channels" on (the default), Live TV shows the qualities of a channel as one row. The TV guide showed every
one of them.

## Cause
`PlayerGuide.kt` takes its channel lists from the channels as they are and never read `General.bundleLive`.

## Change
- `PlayerGuide.kt`: the rows of the shown category are grouped with `LiveBundleLogic`, as in `LiveTab.kt`. A list of up to 300
  channels at once, a bigger one in the background; until then every channel shows. When the rows are combined after they showed,
  the cursor goes back to its channel. The rows of "All channels" of a big list are prepared together with the guide categories.
- `GuideBundleLogic.kt` (new): what the guide needs on top of the grouping.

## Decisions
- As in Live TV, favorites and own lists keep every channel. The "current list" does too when it holds only channels of the
  favorites or of one own list, or comes from the events list.
- The playing quality takes the place of its row, so the guide marks and focuses the channel that plays.
- A row whose best quality has no archive shows programme and past shows of the quality with the longest archive, and plays
  those from it. OK on the channel still starts the row's quality. Without this, past shows that the guide offered before would be
  out of reach (the guide has no channel menu to pick another quality).
- Category counts stay the number of channels, as in Live TV.
- The search of the guide is unchanged and lists every channel.

## Acceptance criteria
B-1181.

## Risks and limits
- As in Live TV, programme and logo of a row are those of its best quality. A provider that has programme data for another
  quality only shows "No program available" in that row.
- Catch-up: where only a lower quality has an archive, its past shows appear under the row of the best one.
- A reminder stored for a quality that is now combined still fires, but its bell is not shown on the row.
- Holding OK on a show records or remembers for the row's quality, not for the archive quality.

## Test results
`GuideBundleLogicTest` and the guide and bundle tests pass (`./gradlew testDebugUnitTest`). Key run on Robolectric (TV 960x540 dp,
the guide without the rest of the app): 5 channels in three qualities give 5 rows with the playing SD quality in its row; setting
off gives 15; 200 channels in three qualities give 200 rows; rows combined after the cursor moved keep it on its channel. Not
tried: archive, touch, a real playlist, a device.

## Device steps
1. Live TV with a channel that exists in several qualities: one row. Play it, Right: the TV guide shows it as one row too.
2. Pick a lower quality in the channel menu, play it, open the guide: the row carries that quality's name and is marked.
3. "All channels" and a provider category in the guide: one row per channel. Favorites and an own list: every entry stays.
4. A channel with an archive: go left to a past show and play it.
5. Large playlist: open the guide right after the start, scroll at once; the cursor stays on its channel.
6. Settings > Live TV & guide > "Combine duplicate channels" off: the guide shows every quality again.

## Status
Done in code and pushed. Next: device steps.
