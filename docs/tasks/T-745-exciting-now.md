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

## Step 1: short plan (2027-01-01)

Made by the session that built step 1, **not approved by the maintainer**.

| File | Why |
|---|---|
| `SportTensionLogic.kt` (new, pure) | rules, list of recorded competitions, order |
| `SportHubLogic.kt`, `SportOverviewLogic.kt`, `SportRowLogic.kt` | the new part, its place, which games stand twice, the count of different games |
| `SportToday.kt` | finds the close games from what the hub has anyway, draws the part, cursor |
| `SportGamePageLogic.kt`, `SportOnlyMine.kt` | the cursor follows its game into "On now" |
| `SportCustomize.kt`, `DictT745.kt`, `Lang.kt` | name, explanation and preview |

Behaviour: heading "Exciting now" and the same rows as every other part, in both views. No new request, setting or stored key: order and visibility use
the keys that exist (`sections`, `sectionsOff`), which backup and reset cover already.

Cursor: a game that leaves the part while the cursor is on it, and that goes on in "On now" right below, keeps the cursor there. When it ended, the next game takes
it, at last the tab. When the part appears above, the cursor stays on its game.

## Step 1: which competitions take part

`SportTensionLogic.RECORDED` is the only list. The rules of all sports of the table are written and tested; a competition takes part only when it is in this list.

| On | Off, and why |
|---|---|
| NBA, NHL, college football: final phase and breaks are recorded | NFL, men's college basketball: not recorded yet |
| | WNBA: not recorded; its own path, so NBA does not switch it on |
| | Soccer: final phase, stoppage time, extra time and penalties not recorded |
| | MLB: out of season |
| | All competitions of the extra sources (TheSportsDB, CFL): no clock |

- **Overtime is off for every sport** (`OVERTIME_RECORDED` is empty): none is recorded. A period after the last regular one means "not exciting", so a game that
  goes into overtime leaves the part when the overtime begins.
- At the end of the regular time (recorded: `End of 4th` with `0.1`, `End of 3rd` with `0:00`) a game stays only when it is level; otherwise it is decided.
- Clocks that are read: `4:46` and, below one minute, the form of the recorded `0.1`. Everything else means "not exciting".
- To switch one on: one entry in `RECORDED` (the path, or `soccer` for all soccer), one test with its recorded texts.

## Step 1: games in sight

Counted by `SportOverviewLogic.inSight` (960x540, "Compact", only games shown in full, a game that stands twice counts once):

- At most four games, but only two (one line) when four would push the number of different games below 14.
- With three games of the user today and at least two more running games: 14 to 16.
- **Fewer than 14** when the user has few or no games today, or only one more game runs: 10 to 13. The exciting games stand twice, which costs one heading and one line.
  Without the part the limit of 14 holds as before.

## Step 1: decisions for the maintainer to confirm

1. The limits of the table above, taken as they are.
2. The place: below the featured game, above "On now".
3. "Hide results" on: the part is not shown, because being in it says that the game is close.
4. The games also stay in "On now". A game on the featured card, or shown in "Today for you", is not repeated in "Exciting now" (view "New"). So when the only close game is the
   featured one, the part is not there.
5. Two instead of four games when the page would get too short, and fewer than 14 different games on the days named above.
6. "Classic" shows the part too, in its own rows, and there it can repeat the featured game, as its other parts do. Otherwise "Classic" looks as before, with one
   addition: when the game under the cursor goes, a neighbour takes the cursor (before, this was so only with "On my channels" on).
7. The explanation in "Customize Sports Hub" says "not for every sport yet"; the sports are named in FUNCTIONS.md only.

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

## Test results

not run

## Status

planned
