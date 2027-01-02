# T-777 Several channels per team

Request of a tester (2027-01-01), extends T-769 (#676).

## Change
`SportTeamLinkLogic.kt`, `SportTeamChannel.kt`, `SportLeague.kt`. The key `links` of `ipvio_sporthub` now holds several lines per
team; old data reads the same. An older app version keeps only the last line of a team.

## Device steps
1. Team page, "Assign channel", OK on two channels, "Done": both names below the buttons.
2. "Watch": a menu with both; each plays.
3. OK on an assigned channel in the window removes it; "Remove assignment" removes all.
4. An assignment made before the update is still there.

## Status
Done in code. Not device tested.
