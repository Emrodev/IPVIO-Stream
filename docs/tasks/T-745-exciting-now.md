# T-745 – Sports Hub: "Exciting now" for close games

Part 4 of the Sports Hub plans T-742 to T-748. IDs reserved for this task: B-1157, TESTING T745.

## Goal

The overview shows close games in their final phase at the top. An optional alert says so while something else is on, and OK switches over.

## Facts from the code (checked 2026-12-31)

- `SportData.Game` has `state`, `period`, `clock`, `detail` and both scores; the feed of the hub refreshes a running game every 30 s.
- `SportHubLogic.Section` lists the parts of the overview. Its `order()` puts a new part behind the one that stands before it by default,
  so stored orders and older backups keep working.
- The alerts (`SportAlerts.run`) ask only for favorite teams and picked games; T-513 made these requests rarer on purpose.
- `SportAlerts.Alert` with a game already opens its channel on OK.
- TheSportsDB gives no live minute, so its competitions cannot take part.
- No game was running during the check: the clock texts of running games are **unverified** and must be recorded first.

## Rules (pure, `SportTensionLogic.kt`)

| Sport | Final phase | Close |
|---|---|---|
| Soccer | from minute 75, extra time, penalties | at most 1 goal |
| Basketball | last period, 5 minutes or less, overtime | at most 6 points |
| American football | 4th quarter, 5 minutes or less, overtime | at most 8 points |
| Ice hockey | 3rd period, 5 minutes or less, overtime | at most 1 goal |
| Baseball | from the 8th inning | at most 1 run |

Men's college basketball has two halves, so its last period is 2. Other sports do not take part. A clock that cannot be read means "not exciting", never a guess.
Order: favorites, then games with a channel, then popularity, then the smallest gap.

## Changes

### Step 1: the part of the overview

- `SportTensionLogic.kt` with the rules, `SportHubLogic.Section.EXCITING` (id `exciting`) before "On now", `SportToday.kt`, `SportCustomize.kt` (name and preview).
- At most four games; the part is not there when none qualifies. The games also stay in "On now", so nothing jumps.

### Step 2: the alert, after step 1 is device tested

- `SportAlerts.kt`: one alert per game, "Close game", with the existing delay, mute and OK. Off by default.
- Only for favorite teams, picked games and **favorite competitions**. Only the last group causes new requests, and only while the switch is on.
- `SportAlertPlanLogic.kt`: favorite competitions join the plan only while they have a running game.
- Switch under Settings > Sports Hub > Alerts, new key `close` in `ipvio_sportalerts`, with the types of the backup and the reset.

## Not changed

Existing alerts and their intervals with the new switch off, `ipvio_sporthub`, the score overlay.

## Decisions for the maintainer

1. The limits in the table.
2. Place of the part: recommendation, below the featured game and above "On now".

## Acceptance criteria

1. A game that meets the rule appears within one refresh and leaves when it ends or is decided.
2. The cursor on a game of the part stays on a visible game when that game leaves it.
3. The part can be moved and hidden in "Customize Sports Hub"; stored orders stay.
4. Step 2: at most one alert per game; none for a muted game or team; OK opens the channel.
5. Step 2 with the switch off: the same requests as before.

## Risks

- Wrong clock texts: guarded by "not readable = not exciting" and by tests with recorded answers.
- An alert ahead of the stream gives away the tension. The existing delay applies.
- Quick settings are full (7 rows, DESIGN.md), so the switch is only on the settings page.

## Test steps

First record scoreboard answers of running games per sport and use them as test data. JVM: each row of the table at its limits, half-time,
overtime, unreadable clock. Device: criteria 1 to 5 on a match day.

## Documentation

CHANGELOG, B-1157, TESTING T745, FUNCTIONS.md, SETTINGS.md, WEBSITE.md.

## Recorded test data

Shortened scoreboard answers of running games, recorded on 2026-12-31 and 2027-01-01: `app/src/test/resources/espn/running-*.json` (soccer first half,
half-time and final phase; NBA, NHL, NFL and college football, also in the fourth quarter). Still missing: soccer stoppage time, extra time and penalties, the last minutes and
overtime of basketball and ice hockey, every overtime, baseball. No code of the task is written yet; it waits for step 1 of T-749.

## Test results

not run

## Status

planned
