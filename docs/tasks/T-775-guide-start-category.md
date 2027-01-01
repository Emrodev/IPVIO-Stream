# T-775 TV guide and player list follow the playing category

Reported by a tester (2027-01-01, after #694).

## Problem
The guide opened on "Current list"; the next category was far down. After choosing a channel of category B in the guide, Left in
the player still showed category A.

## Change
`GuideStartLogic.kt` (new), `PlayerGuide.kt` (start category, reports the category of a pick), `PlayerScreen.kt`.

## Decisions (maintainer may change)
- Back to Live TV still returns to the category the playback started from (B-1180).
- A channel started from a genre row or from events opens the guide on the channel's own category.

## Device steps
1. Live TV, category A, play a channel, Right: the guide shows A marked in its column; Left, Down: the next category.
2. Choose a channel of category B in the guide. Left in the player: B.
3. Same with a channel started from favorites and from an own list.

## Status
Done in code. Not device tested.
