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

## Decisions for the maintainer to confirm

Built on the request of the contributor who runs these sessions. The maintainer has **not** approved the plan or these answers.

1. "Day / Week" is one key with a list at the start of the tools, and "Favorites / All competitions / one team" a second one. Both choices last until the app
   is closed; nothing is stored.
2. In the week the day keys are the days of that week. A day key jumps and the cursor stays on the key; the calendar starts a new week at a day outside it.
   Near the end of the range (14 days ahead) the week has fewer than seven days.
3. "Favorites" means favorite teams and favorite leagues whose competitions are switched on. Favorite *sports* are not included. For a soccer team the switched-on
   cups of its country and the international ones are loaded too.
4. TheSportsDB is left out of the week; a line below the list names the missing competitions. In the day view they stay.
5. A game stands under the day it is played in the chosen time zone; the day view shows the day of the service. Night games of the first day that the service
   counts to the day before are therefore missing in the week.
6. No archive search in the week. Archive marks found earlier in the session are shown.
7. "Classic" gets the two keys at the end of its day row, a small visible addition. On an upright phone they stand in a line of their own in the week.

## Result

Files: `SportWeekLogic.kt`, `SportWeek.kt`, `DictT756.kt` (new), `SportSchedule.kt`, `SportFrameLogic.kt`, `Lang.kt`, and one line in `SportBar.kt` (`DayKeys`):
after a far day was chosen, the row scrolled back to the day before it, and the cursor stood on a key outside the screen. The fault was there before, the week
only made it easy to reach.

**Games on the screen** (960x540, "Compact", invented games, only games shown in full): day view 20, as before.

**Key runs** (Robolectric, both views, `SportFocusWeek*Test`): the cursor stays on its game while days arrive below it; changing Day and Week keeps the cursor on the key
and the chosen day; a day that still loads is brought to the top when it arrives; the last day stays visible in the day row; Back goes to the tab; "Show all" without
favorites loads the games and the cursor goes to the tab.

**Jump while days load** (`SportFocusWeekTiming*Test`, `SportFocusWeekLeaveTest`; the answers are held back by hand): a day pressed at 15 moments before, between and with
the answers, in both views.

- With games on every day the heading ended at the top each time.
- **Found and fixed:** when the days after the chosen one are empty, the list grows by lines of text and not by rows, and the jump was not repeated. The heading ended
  28 to 84 px too low, depending on the timing. It now follows every answer and ends at one place.
- One earlier run in "Classic" read the list before the jump was visible. A press while nothing but the first day is loaded gives the same lines: the list cannot scroll
  yet, and Down then goes to the first day. That run did not record whether days were still loading, so this is the likely cause, not a proven one.
- Intended: when the cursor goes into the list (or a finger moves it) while the chosen day still loads, the list stays where the cursor is and does not jump later.

**Pictures** (both views): TV with the week, favorites, no favorites, empty days, empty week, service down, "Hide results", the open list, text at 130 %, Arabic, outline focus on
a weak device; phone upright and sideways; tablet with and without an open game.

## Audit and polish (2027-01-01)

Judged by the session that built it, from the pictures and the code; no second person looked at it.

**Audit: 16 of 20.** Accessibility 3, performance 3 (not measured on a device), theming 4, platform 3, adaptivity 3.

| Level | What | State |
|---|---|---|
| P1 | choosing the last day moved the day key with the cursor out of the screen | fixed |
| P2 | after a jump the last game of the day before stuck out at the top and took the cursor | fixed; near the end of the list, where the day cannot reach the top, Down can still land on a game of the day before |
| P2 | "Classic" on an upright phone: the two keys left room for one and a half days | fixed (line of their own) |
| P2 | no sign of loading while the first day was incomplete | fixed |
| P2 | the place of a jump depended on the timing when the following days are empty | fixed |
| P2 | phone held sideways and TV at 130 % text: only about two of the seven day keys fit, the rest scrolls | open |
| P3 | the day key does not follow when the list is scrolled by hand | open, intended |
| P3 | days without games stay as a heading with one line of text | open, intended |

Polish, checklist of DESIGN.md section 8: no new component, colour or motion. Only read in the code: accent focus on the new keys, the seven styles (the keys are the shared
`HubDropdown`), TalkBack (a day heading is a heading).

**Found outside the task, not changed:**

- Day keys and calendar (`SportBar.kt`) and `SportData.dayRange` count days as 86,400 seconds: around a change of the clocks the name of a day can be off by one near midnight.
- The notice about old results in the day view can lose the cursor on "Try again".
- "Classic": Up from the day row can lead to the main menu on a narrow screen; the same without this task.

## Test results

- `testDebugUnitTest` (5,458 tests, 0 failed, 3 skipped) and `assembleDebug`: passed. New: `SportWeekLogicTest`, `DictT756Test`, one case for `SportFrameLogic.weekInTwoLines`.
- `behaviour-check`, `ui-check`, `focus-check`, `untranslated-check`, `protected-check`: clean.
- **Not run:** Android Lint, a real device, real answers of the results service (its address is blocked in the session), speed on a weak device, TalkBack.
- Translations were written by the assistant and not checked by native speakers.

## Device steps (**not device tested**)

Fire TV:

1. Sports Hub > Schedule: Up to the tools, Left to "Day", OK, "Week". The list starts with the chosen day; the cursor stays on "Week".
2. Go down at once while later days load. The cursor must stay on its game.
3. Choose "Tomorrow", then the last day of the row: its heading comes to the top (or as far up as the list allows); the key stays visible.
4. Choose a day outside the week in the calendar: the week starts there.
5. Back from the list: the tab "Schedule". Change to "Day": the same day is shown.
6. Second key: "All competitions", then one favorite team. Sport filter, "Favorites only" and "On my channels" apply. Turn on "Hide results": no score of a finished game.
7. Without favorites: the text and "Show all". Cut the network: the message and "Try again".
8. A running game started yesterday: start the week at "Yesterday" and check that its score goes on.
9. Repeat 1 to 5 in "Classic". Check the speed with "All competitions" on a weak stick.

Phone: upright and sideways; the keys of the week can be hit, the day keys scroll, a finger on the list stops the jump.

Tablet: the same, also with an open game beside the list.

## Status

Built, draft pull request into `dev` on top of pull request 686. **Not device tested**, not merged.
