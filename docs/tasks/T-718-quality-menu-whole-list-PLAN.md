# T-718 – Quality variants from the whole channel list in the channel menu (issue #612, plan)

## Goal

Holding OK on a channel lists all quality variants of that channel, not only those of the open category.

## Finding

- The player already does it: "Quality" uses `LiveBundleLogic.qualities(me, liveAll)` (`PlayerScreen.kt`).
- The channel list does not: `variantsOf` in `LiveTab.kt` comes from `LiveBundleLogic.bundle(rawList)`, the open category, and is passed to `ChannelMenu` and `ChannelLine`.

## Decisions (approved by the maintainer's order to implement)

1. Same rule as the player: all channels the user can see, over all playlists. Hidden categories, private channels, adult marks and the Kids profile must not leak into the menu; use the list that already has these filters.
2. The list itself does not change: one row per channel of the open category, the same count badge, the same best variant.
3. Work happens only when the menu opens, off the main thread; the menu opens at once with the variants of the category and adds the others. No pass over the whole list while a category opens or scrolls.
4. Only with "combine qualities" (`General.bundleLive`) on, and only where the list is bundled today (not in favorites, own lists, recordings).
5. The logo and TV guide windows, which also receive `variants`, keep their present input unless the code shows that more is right.

## Changes

`LiveTab.kt` (menu input), if useful a small function in `LiveBundle.kt`; tests in `app/src/test`: variants of another category are found, another country or language is not, a channel without variants stays alone, order best first, running channel first in the list does not change.

## Acceptance criteria

The test steps of issue #612. Opening a category is not slower: no new work at that point.

## Documentation

CHANGELOG, register entry **B-1130**, TESTING row T718, WEBSITE row, this file.

## Status

Planned; implementation in a session of its own.
