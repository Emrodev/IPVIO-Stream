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
| NBA, NHL, college football (pull request #690) | WNBA: not recorded; its own path, so NBA does not switch it on |
| NFL with overtime, men's college basketball (branch `feature/t-745-1-more-sports`) | MLB: out of season |
| Soccer, all competitions: minute 75 and stoppage time (same branch) | Soccer: extra time and penalties not recorded |
| | All competitions of the extra sources (TheSportsDB, CFL): no clock |

- **Soccer is switched on as a whole, but recorded is only the Championship.** That the other competitions write the minute the same way is **unverified**. If one writes it
  differently, its games do not appear ("not readable = not exciting").
- **Overtime counts for the NFL only** (`OVERTIME_RECORDED`). Elsewhere a period after the last regular one means "not exciting", so the game leaves the part when the
  overtime begins. In soccer that goes for extra time and penalties; which `period` they get is not recorded, a number above 2 is assumed.
- The name of the status is not used: a running second half came as `STATUS_SECOND_HALF` and as `STATUS_IN_PROGRESS`.
- At the end of the regular time (recorded: `End of 4th` with `0.1` or `0:00`, `End of 3rd` with `0:00`) a game stays only when it is level; otherwise it is decided.
- Clocks that are read: `4:46`, below one minute the form of the recorded `0.1`, and in soccer `77'` and `90'+1'` (counts up). Everything else means "not exciting".
- To switch one on: one entry in `RECORDED` (the path, or `soccer` for all soccer), one test with its recorded texts.

## Step 1: games in sight

Counted by `SportOverviewLogic.inSight` (960x540, "Compact", only games shown in full, a game that stands twice counts once):

- At most four games, but only two (one line) when four would push the number of different games below 14.
- With three games of the user today and at least two more running games: 14 to 16.
- **Fewer than 14** when the user has few or no games today, or only one more game runs: 10 to 13. The exciting games stand twice, which costs one heading and one line.
  Without the part the limit of 14 holds as before.

In the standard pictures (invented games): "New" 15 without the part, 17 with it; "Classic" 14 with it. So the standard pictures stay at 14 or more.

With soccer the part is there much more often. Picture of a full soccer afternoon (invented: twelve running games, eight of them close from minute 75 on, one of a favorite;
`SportExcSoccerTest`): four games in the part, **16 different games in "New"**, the last line at the lower edge; **13 in "Classic"**. There the featured game stands in
"Today for you", "Exciting now" and "On now" as well, and the limit of 14 is only worked out for "New". The standard pictures did not change (15, 17 and 14).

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

## Step 1: key runs, audit, polish

Key runs with Robolectric in both views (`SportFocusExcitingTest`): the cursor stays on its game when another one joins or leaves the part, follows a decided game into
"On now", stays on its game when the part goes or appears above it, and when "Hide results" is switched on (run in "New" only). The run itself is never without a cursor.

Audit by the session that built it: **16 of 20**. Accessibility 3, performance 3 (not measured on a device), theming 4, platform 3, adaptivity 3. No P0 or P1 open.

| Level | What | State |
|---|---|---|
| P2 | four games pushed the number of different games below 14 | fixed: two games then |
| P2 | when a game left the part but went on, another game would have taken the cursor | fixed: the cursor follows the game |
| P3 | the gap above "On now" was larger than that of later parts | fixed |
| P3 | phone held upright: the clock beside a long channel name is cut ("4:46…"), on every list of games | open, not new |
| P3 | the time of a US game stands in small grey text, the badge says "LIVE" only | open, not new; worth a look, because the time matters most here |
| P3 | fewer than 14 different games on days with few games of the user | open, see the decisions |

Polish, checklist of DESIGN.md section 8: no new component, colour, radius, motion or setting. Seen in pictures: TV in both views with and without the part, with the cursor on a game, with
"Hide results", the row in "Customize Sports Hub", phone upright, tablet. **Only read in the code, not seen:** the other two focus looks, the other styles, a weak device, large text,
mirrored languages, phone sideways (all through the shared row and heading). The texts in the 14 languages besides German and English are not checked by native speakers.

## Step 1: device steps (**not device tested**)

On a day with soccer, NBA, NHL, NFL or college games, competitions switched on under Settings > Sports Hub:

1. Fire TV, Overview: a game with 5 minutes or less in the last period (soccer: from minute 75) and a close score appears in "Exciting now" within about 30 seconds after the hub shows that time, and also stays in "On now".
2. It leaves the part when the gap gets too large, when it ends and when overtime begins (the NFL stays in overtime). Rest the cursor on it meanwhile: the cursor goes to the same game in "On now", or to a neighbour, never to the menu.
3. Half-time (soccer also in the stoppage time of the first half) and quarter breaks: the game does not appear.
4. Quick settings > "Hide results" on: the part goes at once; off: it is back.
5. "Customize Sports Hub": move "Exciting now" below "On now", hide it, show it, "Reset". An order arranged before the update is unchanged.
6. OK opens the game, Menu or long OK its menu, as in the other parts.
7. "Classic": the part stands in the old rows; everything else looks as before.
8. Phone upright and sideways, tablet: the part, the play key, the explanation in "Customize Sports Hub".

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

## Recorded answers (preparation)

Every row was read from a live answer. No value is made up. Only the first example of each situation and status name is listed.
**The terms of use of the service are not checked.**

- Address: `https://site.api.espn.com/apis/site/v2/sports/<path>/scoreboard?dates=YYYYMMDD`. The app asks the same path on
  `site.web.api.espn.com` (`EspnLogic.kt`), which the recording environment does not allow. That both hosts answer alike during a
  running game is **unverified**.
- At most one request per minute and competition; every 3 minutes while no game is in a period of interest.
- Kept fields: event id and date, `status.period`, `status.displayClock`, `status.type` (`state`, `name`, `shortDetail`), and per
  competitor `homeAway`, `score`, `winner`, `shootoutScore`, `linescores`, team id. No names.
- "Final phase" here: last period with 5:00 or less; soccer from minute 75. "Last period early" is the same period before that.
- Test files: `app/src/test/resources/espn/live/`, read by `SportLiveAnswersTest`. One file is in the repository; the others are
  kept outside it until the maintainer has decided.

| Sport | Situation | `statusName` | `clock` | `period` | `detail` | Seen (UTC) |
|---|---|---|---|---|---|---|
| Championship | break-halftime | `STATUS_HALFTIME` | `45'+2'` | 1 | `HT` | 2027-01-01 13:17 |
| Championship | from-minute-75 | `STATUS_IN_PROGRESS` | `76'` | 2 | `76'` | 2027-01-01 14:04 |
| Championship | from-minute-75 | `STATUS_SECOND_HALF` | `77'` | 2 | `77'` | 2027-01-01 14:05 |
| Championship | stoppage-time | `STATUS_SECOND_HALF` | `90'+1'` | 2 | `90'+1'` | 2027-01-01 14:19 |
| College basketball (men) | break-halftime | `STATUS_HALFTIME` | `0:00` | 1 | `Halftime` | 2027-01-01 00:58 |
| College basketball (men) | final-phase | `STATUS_IN_PROGRESS` | `4:16` | 2 | `4:16 - 2nd` | 2027-01-01 02:04 |
| College basketball (men) | last-period-early | `STATUS_IN_PROGRESS` | `18:30` | 2 | `18:30 - 2nd` | 2027-01-01 01:17 |
| College football | break-end-of-period-1 | `STATUS_END_PERIOD` | `0:00` | 1 | `End of 1st` | 2026-12-31 19:47 |
| College football | break-end-of-period-1 | `STATUS_IN_PROGRESS` | `0:00` | 1 | `End of 1st` | 2027-01-01 01:10 |
| College football | break-end-of-period-3 | `STATUS_END_PERIOD` | `0:00` | 3 | `End of 3rd` | 2026-12-31 19:30 |
| College football | break-end-of-period-3 | `STATUS_IN_PROGRESS` | `0:00` | 3 | `End of 3rd` | 2026-12-31 19:26 |
| College football | break-halftime | `STATUS_HALFTIME` | `0:00` | 2 | `Halftime` | 2026-12-31 18:45 |
| College football | final-phase | `STATUS_IN_PROGRESS` | `4:36` | 4 | `4:36 - 4th` | 2026-12-31 19:59 |
| College football | last-period-early | `STATUS_IN_PROGRESS` | `15:00` | 4 | `15:00 - 4th` | 2026-12-31 19:32 |
| NBA | break-end-of-period-1 | `STATUS_END_PERIOD` | `0.0` | 1 | `End of 1st` | 2026-12-31 20:37 |
| NBA | break-end-of-period-3 | `STATUS_END_PERIOD` | `0.0` | 3 | `End of 3rd` | 2026-12-31 19:55 |
| NBA | break-end-of-period-4 | `STATUS_END_PERIOD` | `0.1` | 4 | `End of 4th` | 2026-12-31 22:22 |
| NBA | break-halftime | `STATUS_HALFTIME` | `12:00` | 2 | `Halftime` | 2026-12-31 19:12 |
| NBA | final-phase | `STATUS_IN_PROGRESS` | `4:46` | 4 | `4:46 - 4th` | 2026-12-31 20:17 |
| NBA | last-period-early | `STATUS_IN_PROGRESS` | `11:02` | 4 | `11:02 - 4th` | 2026-12-31 19:58 |
| NFL | break-end-of-period-4 | `STATUS_END_PERIOD` | `0:00` | 4 | `End of 4th` | 2027-01-01 04:22 |
| NFL | break-halftime | `STATUS_HALFTIME` | `0:00` | 2 | `Halftime` | 2027-01-01 02:43 |
| NFL | final-after-overtime | `STATUS_FINAL` | `0:00` | 5 | `Final/OT` | 2027-01-01 04:40 |
| NFL | final-phase | `STATUS_IN_PROGRESS` | `4:41` | 4 | `4:41 - 4th` | 2027-01-01 04:01 |
| NFL | last-period-early | `STATUS_IN_PROGRESS` | `15:00` | 4 | `15:00 - 4th` | 2027-01-01 03:34 |
| NFL | overtime | `STATUS_IN_PROGRESS` | `9:52` | 5 | `9:52 - OT` | 2027-01-01 04:25 |
| NHL | break-end-of-period-1 | `STATUS_END_PERIOD` | `0:00` | 1 | `End of 1st` | 2026-12-31 19:45 |
| NHL | break-end-of-period-2 | `STATUS_END_PERIOD` | `0:00` | 2 | `End of 2nd` | 2026-12-31 20:41 |
| NHL | break-end-of-period-2 | `STATUS_IN_PROGRESS` | `0:00` | 2 | `End of 2nd` | 2026-12-31 21:45 |
| NHL | break-end-of-period-3 | `STATUS_END_PERIOD` | `0:00` | 3 | `End of 3rd` | 2026-12-31 21:36 |
| NHL | final-phase | `STATUS_IN_PROGRESS` | `4:50` | 3 | `4:50 - 3rd` | 2026-12-31 21:24 |
| NHL | last-period-early | `STATUS_IN_PROGRESS` | `20:00` | 3 | `20:00 - 3rd` | 2026-12-31 20:57 |

### Seen so far, for the rules

- The status name of a break differs: `STATUS_HALFTIME`, `STATUS_END_PERIOD`, and in college football first
  `STATUS_IN_PROGRESS` with `End of 3rd`. The rules must not depend on the status name alone.
- During a break `period` is the period that just ended.
- `End of 4th` (NBA) and `End of 3rd` (NHL) also appear: the end of regular time, before an overtime or the final status.
- Overtime in the NFL: `period` 5, `detail` `9:52 - OT`; the final status reads `Final/OT`.
- A final NBA game can show `period` 4 with `clock` `12:00`: the clock of a finished game says nothing.
- Men's college basketball has two halves: half-time has `period` 1, the last period is 2.
- The clock of a break differs: `0:00`, `0.0` (NBA end of a period) and `12:00` (NBA half-time).
- Soccer: the clock counts up and `detail` repeats it; stoppage time reads `90'+1'`; half-time reads `HT` with a clock such as
  `45'+2'` and `period` 1.
- Soccer: a running half is `STATUS_FIRST_HALF` / `STATUS_SECOND_HALF` in some answers and `STATUS_IN_PROGRESS` in others.

### Not recorded yet

- Overtime: recorded for the NFL only; NBA, NHL, college football and men's college basketball are missing.
- Soccer: extra time and penalties (league games have none). Recorded on 1 January so far: Championship only.
- Baseball: out of season, cannot be recorded before spring 2027.

## Test results

Preparation only (31 December 2026): `testDebugUnitTest` 5,397 tests, 0 failed, 3 skipped; `assembleDebug`; check scripts clean.
Android Lint not run. The rules of this task are not implemented.
Step 1, 2027-01-01: `testDebugUnitTest` 5,464 tests, 0 failed, 3 skipped; `assembleDebug`; the check scripts clean. Android Lint not run locally. **Not device tested.**
Step 1, more sports, 2027-01-01: `testDebugUnitTest` 5,608 tests, 0 failed, 3 skipped; `assembleDebug`; the check scripts clean; key runs and pictures in both views. Android Lint not
run locally. **Not device tested.**

## Status

Step 1: merged into `dev` (pull request #692, 1 January 2027), **not device tested**; the decisions above wait for the maintainer.
Step 1, more sports (soccer, NFL with overtime, men's college basketball): branch `feature/t-745-1-more-sports`, draft pull request into `dev`, **not device tested**. Step 2 (the alert): not started, after the device test of step 1.
