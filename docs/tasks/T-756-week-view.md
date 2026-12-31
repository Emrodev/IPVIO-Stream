# T-756 – Sports Hub: week view of the schedule

IDs: B-1173, TESTING T756. Session 10 of the Sports Hub plan. Builds on T-749 step 2 (pull request 686).

## Goal

See the games of seven days in one list.

- The schedule gets the choice "Day" or "Week" as a tool of the tab. "Week" is a compact list with a heading per day, not a grid.
- Seven days from the chosen day, inside the range of today (7 days back, 14 ahead). A day key jumps to its heading.
- All filters apply. Additional choice: one favorite team.
- Days load one after the other; stored days are reused. No refresh of days outside the screen. Stop when the page is left.
- The week shows favorite teams and favorite leagues by default; "Show all" loads every switched-on competition.
- Without favorites it says so and offers "Show all".

## Acceptance criteria

1. The cursor does not jump while days arrive.
2. "Hide results" works. Back goes to the chosen tab.
3. Changing between Day and Week keeps the day.
4. The day view keeps at least 16 games at 960x540 (B-482).

## Brief (2026-12-31)

Written from the task and the code; no person confirmed it. Visual authority `docs/DESIGN.md`, native Android, mode Operate.

- **Job:** from the sofa, answer "when do my teams play in the next days, and on which channel?" in one look, then open the game.
- **Direction:** the scoreboard rows and panels of the day view, seven times below each other, with one strong heading per day ("Tomorrow – Fri 1 Jan", number of games). Nothing new to learn.
- **Ranges:** no game to about 100 games a day; one to about 40 leagues; favorites without a league (old installs).
- **States:** loading per day, no game on a day, no game in the whole week, no favorites, service does not answer (one day, all days), filter without a result.
- **Not touched:** day view, archive, rows and panels, data sources, stored settings, the player.
- **Risks looked at before building:** two strong levels of headings (day above competition), empty days that push games off the screen, room in line 1.

## Short plan

| File | Change |
|---|---|
| `SportWeekLogic.kt` (new, pure) | the days, limits of a day by the calendar, games to days, leagues to ask, place of a heading, age of stored days |
| `SportWeek.kt` (new) | loads the days, the list, the two keys "Day / Week" and "Favorites / All competitions / team" |
| `SportSchedule.kt` | the tools stand once for both views; the day view moves into a function, unchanged |
| `SportFrameLogic.kt` | when the tools of the week need two lines (phone held upright) |
| `DictT756.kt`, `Lang.kt` | new texts |

**Behaviour.** "Day" and "Week" are one key with a list at the start of the tools, so the day keys lose little room. In the week the day keys are its days; a
day key scrolls to the heading and keeps the cursor, the calendar starts the week at a day outside it. One more key at the end: "Favorites" (default),
"All competitions" or one team. The choices last until the app is closed; nothing is stored.

**Loading.** Day by day in the order of the calendar, all leagues of a day at the same time as in the day view. A day appears when it is complete (the first
one league by league), so nothing is inserted above the cursor. When no league answers a day, the rest is not asked.

**Focus.** Up from the list: tab, then the chosen day. Back: tab. Keys that go away ("Show all", "Reset filter", "Try again") send the cursor to the tab.
The rows keep the rules of T-594 and T-743 (`hubCells`, `rememberCellHeir`).

**Requests** (service: the results service the day view uses, same addresses, nothing new). One request per league and day; tennis, racing, fights, golf
and cricket need one for all days. Today is there already, because the hub loads it.

| Choice | Leagues | Requests for 7 days | New when the week starts today |
|---|---|---|---|
| one favorite league | 1 | 7 | 6 |
| a Bundesliga team | own league and the switched-on cups of its country and of Europe: 3 | 21 | 18 |
| "All competitions", leagues as installed | 21, of them 6 without days | 15 x 7 + 6 = 111 | 90 |
| a favorite team saved without its league (old installs) | all switched-on team leagues, 15 | 105 | 90 |

Stored days are used again for 30 minutes (yesterday 5 minutes, today 40 seconds, as in the day view). Running games of another day than today are loaded again
every 30 to 60 seconds, only while that day is on the screen; today comes from the hub.

**TheSportsDB is left out of the week.** Its free key allows 6 requests at once, then one every 4 seconds (`SportsDbLogic.Bucket`), and a day costs one or two
requests per league plus one per round. One league would take about half a minute for a week and block the day view. A line below the list names what
is missing. The CFL has a feed of its own with the whole season in two requests, so it stays in.

**Tests.** JVM: day list at the limits, midnight and time zone, games of several days, both changes of the clock, leagues to ask, place of the headings. Key runs and
pictures in both views.

## Open questions, answered by the session

See "Decisions for the maintainer to confirm".
