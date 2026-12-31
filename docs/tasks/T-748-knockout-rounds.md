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

## Implementation of step 1 (31 December 2026)

Files: `SportBracketLogic.kt`, `SportBracket.kt`, `DictT748.kt` (new); `SportData.kt` (round, leg and pair facts on `Game`; the parser
remembers the calendar), `SportLeague.kt` (tab), `EspnLogic.kt` (month address), `Lang.kt`. Test data: `app/src/test/resources/espn/`.

Checked in real answers: penalties are `competitors[].shootoutScore`; a month answer carries the calendar of its season; a plain
scoreboard answer of the current season too.

Choices made where the plan left them open or did not fit:

- "From the round of 32 on" for national cups that number their rounds: the two calendar entries before the quarterfinals count too
  (DFB-Pokal "Second Round", FA Cup "Fourth Round" and "Fifth Round").
- The tab is decided from answers that are loaded anyway, so no request is made for it. A round that is drawn but starts later gets the
  tab only when a loaded game names it, otherwise from the first day of its calendar window.
- "Hide results" with all rounds finished: the first knockout round is opened.
- A running game shows its score also with "Hide results" on, as everywhere in the hub; finished scores, aggregate, shootout and winner do not.
- The months come from the calendar window of the round, which begins when the round before ends; this can ask for one month without a
  game of the round (DFB-Pokal quarterfinals: December to February).

## Test steps on a device

Switch the competitions on under Settings > Sports Hub.

1. World Cup > "Knockout": keys "Round of 32" to "Final"; 16, 8, 4, 2, 1 and 1 pairs; penalties in the line of Germany against Paraguay.
2. DFB-Pokal and Champions League: the current round; a round that is not drawn says "Not drawn yet". (In the season 2026/27 the Champions
   League gets the tab in February 2027; before that there must be no tab.)
3. Bundesliga: no tab "Knockout".
4. Open a cup page, stay on "Overview", "Schedule": no loading of months (only when the tab is opened).
5. Remote: Down from the keys into the pairs, move right and down, Up: the cursor is on the chosen key again. OK on a pair opens the game
   (two legs: the second one), Back returns to the pair.
6. "Hide results" on: earliest unfinished round, the line about hidden results, no finished scores or check marks.
7. Network off, open the tab: a notice with "Try again"; network on, OK loads the round.
8. Phone upright and landscape: one column, keys scroll sideways; large text: nothing cut off.

## Test results

31 December 2026, not device tested:

- `testDebugUnitTest assembleDebug`: 5320 tests, 0 failed, 3 skipped; build passed.
- behaviour-check, ui-check (no new entry), focus-check, untranslated-check, protected-check: clean.
- Criteria 1 and 2: JVM. Criterion 3: JVM for the empty list, the text on screen only on a device. Criterion 4: JVM for the logic.
  Criteria 5 and 6: by code only, device test open.
- Android Lint not run.

## Status

step 1 implemented, not device tested; steps 2 and 3 not started
