# T-748 – Sports Hub: knockout rounds of a competition

Part 7 of the Sports Hub plans T-742 to T-748. Independent of the others. IDs reserved for this task: B-1160, TESTING T748.

## Goal

The page of a cup or tournament gets a tab "Knockout" with the rounds, the pairs, both legs and who went through.

## Facts, checked against the service on 2026-12-31

- The scoreboard answer has `leagues[0].calendar[0].entries`: the rounds with name, start and end. Present for all 14 soccer cups asked:
  Champions, Europa and Conference League, DFB-Pokal, FA Cup, EFL Cup, Copa del Rey, Coppa Italia, Coupe de France, Scottish Cup, World Cup, European
  Championship, Nations League, Copa Libertadores. The app does not read this part today.
- Each game names its round in `season.slug` (`round-of-16`, `quarterfinals`, `semifinals`, `final`, `third-round` ...).
- Games with two legs carry `leg` and `series`; after the second leg `series.competitors` has `aggregateScore` and `winner`. Single games carry
  `advance` in some rounds only (seen: DFB-Pokal quarterfinals; missing in its final), so `winner` is the fallback.
- A month can be asked with `dates=YYYYMM&limit=200`. A range of days (`YYYYMMDD-YYYYMMDD`) was refused with 400. Without `limit` at most
  100 games come back.
- Sizes: Champions League February 185 KB, DFB-Pokal February 47 KB, World Cup June 884 KB (group stage included).
- Rounds that are not drawn have no games. The service gives no position in the tree.
- NBA and NHL playoffs have `series` with the wins (seen for May 2026), but no name per round in `season.slug` (`post-season`).

## Changes

### Step 1: soccer cups as rounds

- `SportBracketLogic.kt` (new, pure): rounds from the calendar, games to rounds by `season.slug` and, if it is unknown, by date; pairs from
  both legs by the two team ids; aggregate, winner, penalties; which months to load.
- `SportBracket.kt` (new): loading and the tab. Loaded only when the tab is opened, only the months of the shown round; a finished month is
  kept for the session, a round with a running game follows the interval of the feed.
- `SportLeague.kt`: tab "Knockout" when the calendar has a round from the round of 32 on that has started or has games.
- Look: the rounds as chips in one row (`HubChip`), below them the pairs in two columns with the existing parts of the hub. The current round is
  chosen at first. OK on a pair opens the game, with two legs the latest one.
- `SportData.kt`: the parser is shared, not copied; `Game` gets optional fields for round, leg and aggregate.
- `DictT748.kt`: names of the rounds.

### Step 2: a drawn tree

Only for World Cup, European Championship and the UEFA cups, from the round of 16, derived backwards from the winners. National cups draw
every round anew, a tree would be wrong before the draw. Decide after step 1 has been seen on a TV.

### Step 3: playoffs of NBA and NHL

Own task, because the round has to be read from the text of a note.

## Not changed

League tables, the feed of the hub, the other tabs, competitions of TheSportsDB and the CFL.

## Decisions for the maintainer

1. Rounds first, tree later. Recommendation: yes; a tree with 16 pairs is hard to read and to walk through with a remote.
2. "Hide results": scores and winners are hidden, but the pairs of the next round still tell who won. Recommendation: with the switch on
   the tab opens on the earliest unfinished round and a line says so.

## Acceptance criteria

1. Champions League season 2025/26 data (test files): both legs are one pair with the right aggregate and winner.
2. World Cup 2026: round of 32 to final with 16, 8, 4, 2 and 1 pairs, and the third-place match apart from the final.
3. A round without a draw says so instead of being empty.
4. A competition without knockout rounds has no tab.
5. A league page that is opened without the tab makes no new request.
6. Focus: from the chips into the pairs and back to the chosen chip.

## Risks

- Unofficial source: fields can change. A missing field leaves the pair without an aggregate, never a wrong one.
- 884 KB for one month on a weak device: parse off the main thread, one month at a time.

## Test steps

Store shortened answers as test data. JVM: criteria 1 to 4, penalties, a game without `advance`. Device: criteria 1 to 6 on TV and phone.

## Documentation

CHANGELOG, B-1160, TESTING T748, FUNCTIONS.md, WEBSITE.md.

## Test results

not run. The facts above come from requests to the service, not from the app.

## Status

planned
