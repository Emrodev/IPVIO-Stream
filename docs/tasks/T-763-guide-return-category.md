# T-763 Back from the TV guide returns to a different category

Issue #694.

## Problem
Reported: a channel of category A plays, the TV guide is opened from the player, another category is chosen there (or "Now"),
Back leaves the guide, and Live TV comes back on a different category.

## Analysis
Live TV returns to the category stored in `ipvio_live` / `sel` (`LiveMemory`). The guide keeps its own category and never writes it.

Key run of exactly the reported steps on Robolectric (TV 960x540 dp, two groups): Live TV comes back on category A, on the same
channel. **The reported steps could not be reproduced.**

Found on the way: the "TV guide" row of the category column starts a channel too, but stored nothing, unlike OK on a channel.
Back from the player then showed an older category.

## Change
- `LiveTab.kt`: the "TV guide" row stores the shown category before it opens the guide.
- `LiveLogic.kt` (`liveRemembersForGuide`): not for the start page and the search. With a remote the cursor passes both on the
  way up to the row, so they are not a category the user chose.

## Decisions
Nothing changed, for the maintainer to decide:
- A channel started from a card on the Live TV start page stores no category either; Back shows the category stored before.
- A channel of a private category is not stored, by design, so Back shows the category stored before.

## Acceptance criteria
B-1180.

## Risks
Small: one value that OK on a channel writes as well.

## Test results
`LiveGuideReturnTest` (JVM). Key run on Robolectric: the reported steps (TV); the "TV guide" row by taps (phone layout): the stored
category was the old one before the tap and the shown one after it. Not tried on a device or an emulator.

## Device steps
1. Live TV, category A, OK on a channel. Right: TV guide. Back to the categories, choose another one, Back, Back: category A.
2. Phone: Live TV, play a channel of category A, Back. Tap category B, tap "TV guide". Leave the guide and the player: category B.
3. If step 1 fails on the device, note how the channel was started and which category came back, and add it to issue #694.

## Status
Done in code and pushed. Next: device steps. Open: the reported TV path is not reproduced.