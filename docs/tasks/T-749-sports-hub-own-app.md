# T-749 – Sports Hub: one frame for all tabs, cleaner lists, more to customize

IDs reserved for this task: B-1161, TESTING T749. Related: T-403 (tabs, density), T-404 (customize), T-743, T-745, T-746 (see "Order").

## Goal

The Sports Hub feels like an app of its own: the same frame on every tab, calm lists that can be scanned, and more ways to arrange it.

The clickable draft is a private page of the maintainer. It also shows a side navigation, which was dropped; the measures under "Step 1" count.

## Review of today's hub

Method: design review only, on pictures drawn from the app (960x540 dp, phone upright and landscape). Not looked at on a device.

1. **No constant frame.** Below the tabs every tab starts differently (featured strip, heading with a menu, day chips, search field, sport keys), and the
   content begins at another height each time.
2. **No identity.** Eight equal text tabs without a title or an icon; the number of running games is not visible.
3. **The sport filter moves.** A button at the top right on six tabs, a row of keys on Channels and Archive.
4. **Tabs too close to the edge.** The row starts about 8 dp from the top; DESIGN.md asks for `DS.PageY` = 28 dp.
5. **No scan line in the game cell.** Teams centred, league left, channel right, a box around every cell, the league repeated in each cell, and
   "No channel" repeated up to twelve times on one screen.
6. **The same game up to three times** on the first screen: featured, "Today for you", "On now". The featured strip still has the glow of DESIGN.md section 9.
7. **Bug:** the day chips of Schedule and Archive show the weekday twice ("Sa. Sa. 2 Jan."). Fixed in step 1.
8. **Empty screens.** Live, Teams and Leagues leave half of the screen or more unused.
9. **Customize is one long rail** of more than 20 rows without groups.

## Decisions of the maintainer (2026-12-31)

They replace the earlier recommendation of a navigation at the side.

- Navigation on top only. No side navigation, also not as a choice; the planned key `navPos` is dropped.
- The new view is the default for everyone, also after an update. "Classic" brings the complete earlier hub back. Stored order, hidden tabs, start tab
  and size stay in both views.
- The sport keys on Channels and Archive (B-485) go in the new view, where the one sport filter stands on all eight tabs. "Classic" keeps them.
- New default order, only without a stored one: Overview, Live, Schedule, Favorites, Leagues, Teams, Channels, Archive. "Classic" keeps the old one.
- Look and layout change only the new view, also in later steps. Functions and fixes apply to both views.

## Changes

### Step 1: the frame and "Classic"

Setting "View of the Sports Hub" with "New" (default) and "Classic": Settings > Sports Hub, "Customize Sports Hub", settings search. One new key
`look` in `ipvio_sportset` (0 = new, 1 = classic; missing or invalid = new), per profile.

Measures (TV, 960x540 dp, size "Compact"): line 1 starts 28 dp from the top and is 32 dp high (title "Sports", numbers of the day, tools of the tab,
sport filter, "Customize Sports Hub", quick settings); 8 dp gap; line 2 with the tabs is 32 dp high with a thin line below; 12 dp gap; content.

Where the two views part, all from the one stored value:

1. `SportHub.kt`: the earlier header (moved into a function, unchanged) or `HubFrame`.
2. `HubTabTools(classic, tools)`: every tab hands over its earlier top row and its tools. Inside the frame the tools go to line 1, otherwise the
   earlier row is drawn. A tab never reads the setting.
3. `SportHubLogic`: default order of the tabs.

- `SportFrame.kt` (new): `HubFrame`, tab with icon, slot for the tools. `SportFrameLogic.kt` (new, pure): tools in line 1 or below, numbers, day label,
  targets of Up, Down and Back.
- The slot follows the pattern of `HubFilter.counts`: the open tab writes its tools, the frame draws them. T-745 and the later sessions add their keys
  there.

### Step 2: the game row

- `SportUi.kt`: `HubGameRow` as a scoreboard line: time or minute, both teams one below the other, scores in one column, channel at the end.
  Rows of one group stand in one panel with thin lines; the competition is the heading. The touch key (play, bell), long OK and "Hide results" stay.
- `SportToday.kt`, `SportSchedule.kt`, `SportMine.kt`, `SportLeague.kt`: use it. The glow of the featured strip goes.
- A game without a channel leaves the column empty; its page still says "No matching channel found".

### Step 3: the content of the tabs

- Overview: every game once. Featured, then "Today for you", "On now", "Up next", results; a later part leaves out games already shown.
- Live: running games by competition, below them the games that start soon.
- Leagues: list on the left, table and games of the chosen league on the right, loaded after a short rest of the cursor.
- Favorites: teams, today, next games and the table of the first team's league. Channels: programme now with progress, and what follows.

### Step 4: customize

- `SportCustomize.kt`: four pages instead of one rail: "Arrangements", "Layout", "Overview", "Games"; the live preview stays.
- New: icon and text, text, icon; columns one or two; number of games per part (3, 5, 8); group by competition, time or sport;
  scoreboard or one line; new parts of the overview (table, on sports channels now, to watch again).
- Arrangements set these values in one go: "Everything", "Live first", "My teams", "TV guide". They store nothing of their own.
- `SportHubPrefs.kt`: only new keys in `ipvio_sportset`: `navLabel`, `cols`, `group`, `rowStyle`, `sectionCount`. Existing keys keep name and
  meaning. `BackupCheckLogic.kt` and `SettingsReset.kt` learn the new ones.
- `DictT749.kt`: new texts in all app languages.

One pull request per step, each usable on its own.

## Order with the other plans of the hub

- T-743 and T-746 were merged before step 1. Their elements move into the frame: "On my channels" stays in the list of the sport filter,
  "Conference" is a tool of the Live tab.
- "Only games with a channel" in the draft **is** T-743 (key `mine`).
- `Section.EXCITING` (T-745) becomes one more part of the overview; its rule that a game also stays in "On now" is an exception to "every game once".
- The hub gets no ninth tab.

## Not changed

Tab indices 0 to 7, `HubMemory`, the pages of a game, league, team and player, data sources and intervals, alerts, quick settings, the main menu, Simple mode.

## Open for the later steps

1. Live grouped by competition again. T-262 decision D4 chose a flat list. Recommendation: grouped, with "group by time" as a choice.
2. "No channel" no longer in the lists. Recommendation: yes.

## Acceptance criteria

1. On all eight tabs title, filter and tools stand in the same place and the content starts at the same height.
2. Up from the content leads to the chosen tab, Up again to the tool of the tab, otherwise to the sport filter. Down: chosen tab, then content.
3. Back: content, chosen tab, main menu (B-378).
4. At least 14 games visible on the overview and 16 on the schedule on 960x540 (B-482). Step 3: no game twice.
5. After the update: order, hidden tabs, start tab, parts, size and line content are as before. An old backup restores.
6. Every value of the customize page shows in the preview at once and after a restart.
7. Longest translations: the tabs scroll sideways with the chosen one in view; the tools take a line of their own when line 1 is too narrow.
8. Touch: every key at least 48 dp; no focus look.

## Risks

- **Focus** is the main risk: two lines above the content. Rules in `SportFrameLogic` with JVM tests, then a device test.
- Speed on weak devices: panels must stay lazy per row, not one item per competition. Check with `SportPerf`.
- Leagues loads tables while browsing: only after a rest of the cursor, results kept for the session.
- Large change: do not start another hub task in parallel to steps 1 and 2.

## Test steps

JVM: default and stored order, tools in line 1 or below, Up/Down/Back targets, day label, numbers with the filter, the setting, overview without doubles, column split, arrangements, backup types.
Device (Fire TV stick, phone, tablet): criteria 1 to 8, first the update over the last release with a changed order and a hidden tab.

`docs/redesign/tools/AppShotTest.kt.txt` still names `MainActivity`; since T-740 the class is `AppActivity`. Fixed with step 1 in a commit of its own.

## Step 1: critique before the plan (2026-12-31)

Method: design review only (native platform, no detector), visual authority `docs/DESIGN.md`, mode Operate. Pictures of `dev` drawn by `shots.sh`
(all eight tabs on TV, focus, open filter, phone upright and landscape, tablet with an open game). Focus and scrolling were read in the code, not seen
on a device.

**Score: 27 of 40 ("Acceptable").** Status 3, real world 3, control 3, consistency 2, error prevention 3, recognition 2, efficiency 3,
minimalist 2, error recovery 3, help 3.

| ID | Level | Where | What | Step 1 |
|---|---|---|---|---|
| F1 | P1 | all tabs | content starts between 38 dp (Overview) and about 107 dp (Archive) | one height |
| F2 | P1 | `SportHub.kt` (`HubFilterButton`), `SportBar.kt` (`HubSportChips`) | the filter has two forms and places; on Channels and Archive its place in the header is empty | one filter |
| F3 | P2 | `SportHub.kt` (`padding(top = 8.dp)`) | tabs about 8 dp from the edge, DESIGN.md 2.4 asks for 28 dp | `DS.PageY` |
| F4 | P2 | `SportBar.kt` (`HubTab`) | eight equal text tabs: no title, no icon, running games not visible | title, icons, badge |
| F5 | P2 | `SportBar.kt` (`HubDayBar`), `SportSchedule.kt` (`HubArchive`) | the weekday stands twice | both views |
| F6 | P2 | `SportBar.kt` (`HubDayBar`) | a far day chosen in the calendar can stand outside the visible part of the row | both views |
| F7 | P2 | `SportToday.kt` (`HubLive`), `ConferencePicker.kt` | "Competition" and "Conference" can go away under the cursor, which then has no place | both views |
| F8 | P2 | `SportToday.kt`, `SportMine.kt` | headings that repeat the tab ("On now", "All leagues") cost a line | new view |
| F9 | P3 | phone upright | the line of the filter is half empty, the tabs are cut without a hint | icons in line 1 |

Listed, not part of step 1: glow of the featured strip; the same game up to three times; "No channel" repeated; half-empty tabs Live, Leagues and Teams;
team names cut on an upright phone; featured strip 200 dp high on a phone in landscape.

Working well: one key base (`HubKey`) with one focus look, every empty state says why and offers a next step, dense rows.

## Step 1: brief and checks for the plan

- **Job:** find a running or coming game from the sofa and start its channel. The frame must tell where you are and give the space to the games.
- **Same on every tab:** title, numbers, filter, pencil, quick settings, tabs, start of the content.
- **Row count, calculated from the pictures** (not drawn yet): content at 113 to 117 dp leaves 17 games on the overview (today 19, counting the
  featured one and "Today for you") and 20 on the schedule (today 24). B-482 holds in "Compact".
- **Width on TV:** 838 dp. Title, numbers, filter and the two icon keys take 380 to 440 dp, so about 400 dp are left for tools. The seven days of the
  schedule need about 590 dp: four to five are visible and the row scrolls.
- **Stored order:** `SportHubPrefs.apply` writes the order with every change in "Customize Sports Hub", also when only the size changed. Those
  installs have a stored order, so the new default order does not reach them. From step 1 on an order is only written when the user arranged one.
- **Requests:** none new. The numbers come from the games of today that the hub already loads for every tab.

## Step 1: decisions for the maintainer to confirm

Step 1 was built on the request of the contributor who runs these sessions. The maintainer has **not** approved the short plan or these four answers yet.

1. A stored order stays, also when only the size was changed at the time; "Reset" gives the new order.
2. Schedule on TV: the days in line 1, scrolling sideways, the calendar key fixed at the end.
3. Tools below the tabs: Up from the content reaches the tools first, then the tab. Intended deviation from acceptance criterion 2.
4. Phone upright: the sport filter as an icon with an accent edge and the number of choices.

## Step 1: built (2026-12-31)

| File | What |
|---|---|
| `SportFrame.kt` (new) | `HubFrame` (the two lines), `HubTabTools` (a tab hands over its tools), `handsOverToTab`, numbers of the day |
| `SportFrameLogic.kt` (new, pure) | what fits into line 1, targets of Up and Down, numbers, day label, chosen day in view |
| `DictT749.kt` (new) | three texts in all app languages |
| `SportHub.kt` | the only place that asks for the view; the earlier header is unchanged in the other branch |
| `SportHubLogic.kt`, `SportHubPrefs.kt` | `Look`, `NEW_TABS`, key `look`; the order is only stored when the user arranged one |
| `SportToday.kt`, `SportSchedule.kt`, `SportMine.kt`, `SportChannels.kt`, `ConferencePicker.kt`, `SportBar.kt` | tools through `HubTabTools`, day keys, filter as an icon |
| `SportCustomize.kt`, `SportSettings.kt`, `SettingsHub.kt`, `Lang.kt`, `BackupCheckLogic.kt` | the choice, preview, settings search, texts, backup type |

**For the sessions that build on this:** put a new tool of a tab into the last block of its `HubTabTools`, and the earlier look into `classic`. Local
parts used in both are `@Composable fun`, not a stored lambda: the frame is composed before the tab, and Compose lost updates of a stored lambda there
(the archive kept the days it knew first). A key that can disappear goes into `Modifier.handsOverToTab`. A tab without tools needs nothing.

**Counted in pictures** (960x540, "Compact", invented games, only fully visible rows): overview 17 games (featured 1, "Today for you" 3, "On now" 5,
"Up next" 8), before 19; schedule 22, before 24. The calculation in the brief said 17 and 20. B-482 holds. All seven day keys fit into line 1 in
German and Arabic, in Ukrainian all but the edge of the last one; with a font size of 130 % five do and the row scrolls.

**"Classic" against `dev`:** 24 pictures compared point by point. Only the day keys, the clock times of the invented games and the new row in
"Customize Sports Hub" differ. The key runs of `SportFocusTest` give the same elements at TV width.

**Different from the plan:** "Large" on a TV keeps the tools in line 1; they stand below the tabs only on a phone held upright, on a tablet beside
an open game and similar narrow widths. Up and Down into a line are answered in `onEnter` without cancelling the move: after a cancelled one Compose
goes on to the next element above.

## Step 1: audit (2026-12-31)

Technical audit for native Android on the code and the pictures, visual authority `docs/DESIGN.md`, not on a device. **16 of 20 ("Good").**

| Part | Score | Reason |
|---|---|---|
| Accessibility | 3 | every key has a spoken name, the chosen tab and day are marked as selected; TalkBack was not run, and the red number is read as a plain number |
| Performance | 3 | numbers counted off the main thread from games that are there anyway, lists stay lazy; not measured on a weak device |
| Theming | 4 | only tokens; the three focus looks and the weak device seen in pictures |
| Platform | 3 | own components of the design system, tab gaps of 3 dp on touch as before |
| Adaptivity | 3 | phone in both directions, tablet, open game, mirrored and 130 % text seen in pictures; folding devices not looked at |

Found and fixed: the plan of line 1 did not know the text size of the device; line 1 had a fixed height that cut large text; tools 2 dp lower than the
filter beside them; the archive kept old days (see above). Polish pass once, checklist of DESIGN.md section 8 done; of the seven styles only the
standard and the weak device were drawn.

Listed, not fixed: the glow of the featured strip and the double games (later steps); on the overview the first heading keeps its gap when the
featured strip is off; "New" uses an existing text of the app that reads "Added" in Chinese and has another gender than "Classic" in Spanish and Italian.

## Step 1: device steps (**not device tested**)

Fire TV:

1. Update over the last release, with a changed tab order and a hidden tab: both are kept, the new view shows. A profile without an order: Overview,
   Live, Schedule, Favorites, Leagues, Teams, Channels, Archive.
2. Menu > "Sports": the cursor is on the chosen tab. Up: sport filter (Overview, Favorites), competition or "Conference" (Live, when shown), the chosen
   day (Schedule, Archive), table (Leagues), search (Teams, Channels). Down: tab, then content. Left at the start of a line: menu.
3. Scroll down in the schedule, Up to the top and once more: the chosen tab. Back from the content: tab, then menu; from line 1: menu.
4. Schedule: choose another day, the cursor stays on it; choose a day two weeks ahead in the calendar, its key is visible. Archive: the same, "Hide results".
5. Sport filter: choose a sport on Channels and Archive, look at the other tabs; the numbers in line 1 and the red number follow. Settings: "Live results" off: no numbers.
6. "Conference" with two running games: stand on the key and wait until one game ends (or remove its channel): the cursor is on the tab.
7. Settings > Sports Hub > "Sports Hub view" > "Classic": the earlier hub with sport keys on Channels and Archive. Walk through all tabs. The same choice in
   "Customize Sports Hub" (Left and Right change the preview, "Undo", "Reset") and in the settings search ("view").
8. Size "Normal" and "Large", one long language (German), Arabic.
9. Backup, "Reset all settings", restore: the view comes back. A second profile has its own view.
10. Speed on a weak stick: change tabs quickly, open the hub from the menu, compare with "Classic".

Phone: upright and sideways, turn it with a day chosen; filter icon with its number; tabs scroll sideways; every key easy to hit; a text size of 130 %.
Tablet: open a game beside the schedule: the days move below the tabs, close it: they go back.

## Step 2: critique before the plan (2026-12-31)

Method: design review only (native platform, no detector), visual authority `docs/DESIGN.md`, mode Operate. Pictures of step 1 drawn by `shots.sh` with
invented games: overview, Live, Schedule, Favorites, league page, focus on a game, "All sports channels" on TV, phone upright and sideways, tablet with an
open game, mirrored. The Archive was only read in the code (the invented archive shows did not reach the picture). Nothing was seen on a device.

**Score: 26 of 40 ("Acceptable")** for the lists of games. Status 3, real world 2, control 3, consistency 2, error prevention 3, recognition 3,
efficiency 3, minimalist 2, error recovery 3, help 2.

| ID | Level | Where | What | Step 2 |
|---|---|---|---|---|
| G1 | P1 | `SportUi.kt` (`HubGameCell`) | no scan line: names are aligned to the middle, "88 : 104" moves them, each competition and channel starts elsewhere | time, teams, scores and channel in columns |
| G2 | P1 | `SportUi.kt` (`HubChannelLine`) | "No channel" up to twelve times on one screen, as strong as real information | the column stays empty |
| G3 | P1 | `SportUi.kt` (`hubCells`) | a box around every game and the competition in each of them; the eye cannot jump from competition to competition | one panel per competition, its name as the heading |
| G4 | P2 | phone upright, `HubGameCell` | names cut to "Grau…", "Lindw…" because two names, two crests and the score share one line | one line per team |
| G5 | P2 | `SportUi.kt` (`HubHero`) | colour glow behind the featured game (DESIGN.md section 9) | gone in the new view |
| G6 | P2 | `SportFilterLogic.longScore` | a cricket score leaves its place and moves to the grey second line | stands in the score column |
| G7 | P2 | `SportToday.kt` (`YourGamesPanel`) | three boxes of their own beside the featured game | one panel |
| G8 | P3 | `HubGameCell` | a dash between the teams of every game that has not started | gone |

Listed, not part of step 2: the same game up to three times on the overview; half-empty Live tab; featured strip about 200 dp high on a phone in
landscape; the abbreviation inside a small crest is unreadable until the logo is there; the results on the page of a team and the fights of a card keep
their one-line row (`HubGameRow`).

Working well: 17 to 22 games at a glance, the live mark is found at once, the focus is clear, one cell on all tabs.

## Step 2: short plan

**Brief.** Job: run down one column (minute, score or channel) and stop at the right game. Direction: a scoreboard line inside one panel per competition;
only existing tokens and texts. Not touched: data, filters, actions, the page of a game, "Classic". The brief was not confirmed by a person; assumptions are
listed under "decisions".

| File | Change |
|---|---|
| `SportRowLogic.kt` (new, pure) | groups a list by competition and lays the groups into one or two columns |
| `SportRows.kt` (new) | `HubBoardRow` (the scoreboard line), `BoardLine` (panel, heading, thin lines), `HubLayout` |
| `SportUi.kt` | `HubGameCell` and a second `hubCells` lead to the new row in the new view; the glow only in "Classic" |
| `SportToday.kt`, `SportSchedule.kt`, `SportMine.kt`, `SportLeague.kt`, `SportCustomize.kt` | hand over `hubLayout()`; the cursor rules use the order on the screen |
| `SportHub.kt` | the one choice of the view also reaches the pages above the tabs (league page) |

**Row.** Time, live mark or status (day below) | crest and name, both teams one below the other, the scores right-aligned in one column | star and bell | channel
or archive channel, below it a long status. Names, times and scores keep 14 and 15 sp. On touch a slot for the play or bell key at the end; on a phone and
beside an open page the channel stands below the teams.

**Panel.** Competitions in the order in which their first game stands in the list today; inside a competition the order stays. Two small competitions
stand side by side, a larger one takes both columns; the neighbour is the one of the next three with the nearest number of games. Every line of games is one lazy item; the heading belongs to the first line of its competition.
"League" off in "Customize Sports Hub": one panel in the earlier order, without headings.

**Cursor.** As in T-594 and T-603: the line with the cursor keeps its key, the cell belongs to its game, a game that goes hands the cursor to the next one
on the screen. Left from the right column without a neighbour goes to a game of the left column, not to the menu.

**Tests.** JVM `SportRowLogicTest` (order, packing, nothing lost or doubled, headings, smallest number of games); key runs of `SportFocusTest`; pictures in both
views.

## Step 2: decisions for the maintainer to confirm

Step 2 is built on the request of the contributor who runs these sessions. The maintainer has **not** approved the plan or these answers.

1. Games without a channel no longer say so in the lists ("searching" stays while the match runs; the page of the game still says it).
2. The lists are grouped by competition, also Live (T-262 decision D4 chose a flat list) and the Schedule (before: by kick-off time only). The first
   game of the list decides which competition comes first. So that no gaps cost games, a competition can stand up to two places earlier beside one with
   as many games.
3. "League" off brings the list by time back, without headings.
4. The number of games on the screen now depends on the competitions of the day. The limits of 14 (overview) and 16 (schedule) hold in the pictures (15 and
   20); on days with very many tiny competitions the schedule can fall to 14 or 15 (4 of 500 random days in the test), and the overview to about 13 when
   every competition on it has a single game (calculated, not seen in a picture). No text was made smaller.

## Step 2: built (2026-12-31)

| File | What |
|---|---|
| `SportRowLogic.kt` (new, pure) | `groups`, `arrange` (order on the screen), `sideBySide`, `lines`; heights 39, 16 and 4 dp |
| `SportRows.kt` (new) | `hubBoard`, `HubLayout` and `hubLayout()`, the second `hubCells`, `HubCellColumn` (outside a lazy list), `HubCellPanel` ("Today for you"), `BoardLine`, `HubBoardRow` |
| `SportUi.kt` | `HubGameCell` draws `HubBoardRow` in the new view; the glow of `HubHero` only in "Classic" |
| `SportToday.kt`, `SportSchedule.kt`, `SportMine.kt`, `SportLeague.kt`, `SportCustomize.kt` | `hubLayout()` instead of the number of columns; the cursor rules get `lay.order(...)` |
| `SportHub.kt` | the pages above the tabs know the view (`LocalHubFrame`) |
| `SportTouchLogic.kt` | `channelBelow`: on a phone the channel stands below the teams, also held sideways |

- The plan names `HubGameRow`. That function is the one-line row on the page of a team and on a fight card, so the new row is `HubBoardRow`, drawn by the shared
  cell `HubGameCell`. `HubGameRow` and the pairs of "Knockout" are unchanged.
- The calendar of "All sports channels" gets the new row through the same cell; it has no headings, so the row names the competition there.
- **For the later steps:** a list gets `hubCells(list, hubLayout(), key, pad) { ... }` with the plain list. `hubCells` arranges it itself; `lay.order(list)` is only for
  the cursor rules. Never hand over an arranged list: arranging twice can give another order.

**Counted at 960x540** ("Compact", invented games, only games shown in full): overview 15 (before 17), schedule 20 (before 22), a schedule with twelve competitions
of one game and uneven neighbours 17. "Classic": pictures as before, except for the times of the invented games.

**Found by the key runs and fixed:** the first version lost the cursor to the menu when a game began above it (the `key` of a cell stood inside an `if`, so Compose
did not find the cell again in the other column). The key runs drew the tabs without the frame, that is always in "Classic"; now they follow `SHOT_LOOK`, and
`SportFocusBoardTest` moves panels under the cursor.

## Step 2: critique after, audit and polish (2026-12-31)

Judged by the session that built it, from the pictures and the code; no second person looked at it.

**Critique after: 29 of 40** (before 26). Status 3, real world 3, control 3, consistency 3, error prevention 3, recognition 3, efficiency 3, minimalist 3, error
recovery 3, help 2. G1 to G8 are fixed in the lists.

**Audit: 16 of 20.** Accessibility 3, performance 3 (not measured on a device), theming 4, platform 3, adaptivity 3. No P0 or P1.

| Level | What | State |
|---|---|---|
| P1 | cursor lost when a game begins above it | fixed |
| P2 | unequal neighbours left gaps, the schedule could fall to 13 games | fixed as far as possible (`arrange`), see decision 4 |
| P2 | the channel name was cut on a phone held sideways, and on an upright one beside the game clock | fixed (`channelBelow`; the channel gets its room first) |
| P3 | the heading touched the focused row below it | moved up by 1 dp |
| P3 | mirrored languages: scores of different length line up at their outer edge, not digit under digit | open |
| P3 | a competition name is no heading for TalkBack (nowhere in the app yet) | open, listed |
| P3 | an odd number of games leaves half a line empty inside a panel | open, intended |

Polish, checklist of DESIGN.md section 8: seen in pictures were the three focus looks on a game, all seven styles, a weak device, phone upright and sideways, tablet
with and without an open page, text at 130 %, Arabic, long names and scores, an event without teams, "Hide results" with crests, channel and league off. No new text,
no new setting, no motion added. Existing data in the pictures of the hub such as the double games on the overview stay listed for step 3.

## Step 2: device steps (**not device tested**)

Fire TV:

1. Overview, Live, Schedule, Favorites, Archive and a league page in the view "New": from the sofa run down the minutes, the names, the scores and the channels.
2. Schedule with many games: Down through the whole list, Right and Left between the columns, also where one side is empty. Up at the top: tab, then the day.
3. Live: stay on a game while others start and end, and until it ends itself: the cursor stays on its game, then goes to a neighbour, never to the menu.
4. The same with "On my channels" and "Favorites only" switched on and off, and with the choice of the competition.
5. OK opens the page of the game, Menu and long OK its menu. A game without a channel: no text in the list, "No matching channel found" on its page.
6. "Hide results" on: a dash at both teams of finished games. "Customize Sports Hub": crests, channel and league off and on ("League" off: one list by time).
7. The featured game has no coloured glow. "Classic": glow, boxes and "No channel" as before.
8. The sizes "Normal" and "Large", large text, Arabic. A weak stick: scroll quickly through the schedule and compare with "Classic".

Phone: upright and sideways; the play and bell key is easy to hit and stands at the same place in all rows; a long press opens the menu; long channel names.
Tablet: open a game beside the schedule: one column, its row stays marked; close it again.

## Step 3: critique before the plan (2026-12-31)

Method: design review only (native platform, no detector), visual authority `docs/DESIGN.md`, mode Operate. Pictures of step 2 drawn by `shots.sh` with
invented games: overview, Live, Leagues, Favorites, Channels, the empty overview on TV; overview on a phone sideways and upright; schedule on a tablet. Judged by the session
that builds the step, no second person. Nothing was seen on a device.

**Score: 26 of 40 ("Acceptable")** for the content of the five tabs. Status 3, real world 3, control 3, consistency 2, error prevention 3, recognition 3,
efficiency 2, minimalist 2, error recovery 3, help 2.

| ID | Level | Where | What | Step 3 |
|---|---|---|---|---|
| C1 | P1 | `SportToday.kt` (`buildOverview`, `todayGames`) | the same game up to three times (featured, "Today for you", "On now"); of the 15 games in the picture only 12 are different ones | every game once |
| C2 | P1 | `SportToday.kt` (`HubLive`) | with five running games more than half of the tab is empty, and it does not say what comes next | the next games below |
| C3 | P1 | `SportMine.kt` (`HubLeagues`) | tiles fill a fifth of the left half; the table beside them belongs to a choice in line 1, not to the tile with the cursor | list and pane that belong together |
| C4 | P2 | `SportMine.kt` (`HubMine`) | a game of today that has not started stands among the games of the next days; the table shows the first popular league, not the one of the team | "Today" as a part of its own, table of the first team |
| C5 | P2 | `SportRows.kt` | on a day with many competitions of one game each a heading per game costs up to five games (B-482) | no headings when they would push the overview below 14 games |
| C6 | P2 | `SportChannels.kt` | the coming shows are eight lines over the whole width with an empty middle | two columns |
| C7 | P2 | `SportToday.kt`, `SportMine.kt`, `SportChannels.kt` | the cursor is only kept with the filter "On my channels"; a part that ends takes it along | kept always |
| C8 | P3 | `SportToday.kt` | "On now 5" above a list that does not hold five games once doubles are gone; the number stands twice above it anyway | no number |

Listed, not part of step 3: the featured strip is about 200 dp high on a phone held sideways, because the rows beside it are touch keys; the Teams tab starts with one
league of tiles.

## Step 3: short plan

**Brief.** Job: see what is on, what follows and where, without reading a game twice. Direction: only the components and tokens of steps 1 and 2; no new look, no new
setting. Not touched: data model, filters, actions, pages of games and leagues, the order, visibility and sizes the user chose, "Classic". The brief was not confirmed by a person.

| File | Change |
|---|---|
| `SportOverviewLogic.kt` (pure) | `once`: lays the parts out in the order of the user without doubles; `soon`: which games stand below the running ones |
| `SportRowLogic.kt` (pure) | `visible`: how many games stand in full in a given height |
| `SportRows.kt` | `HubLayout.fitting()`: without headings each row names its competition |
| `SportToday.kt` | overview from the parts, cursor rules for games and links; Live with "Up next" |
| `SportLeaguePane.kt` (new), `SportMine.kt`, one line in `SportHub.kt` | list of leagues and pane; "Classic" and narrow screens keep tiles and chips |
| `SportMine.kt` | Favorites: teams, today, next games, leagues with the table of the first team's league |
| `SportChannels.kt` | coming shows in two columns, cursor rules |
| `SportCustomize.kt` | the preview follows the parts; two more invented games, so no part of it is empty |

`SportSchedule.kt` is not touched.

**Overview.** Each part takes its limit (3, 6, 8, 8) from the games no earlier part shows, and fills up. The featured game is kept for its card, also when the user moved the card
further down. A hidden part keeps no games back. When all of the user's games stand elsewhere already, "Today for you" is left out and the featured game takes the width.

**Live.** Running games by competition; below "Up next" the games of today that start within three hours, at least eight and at most twenty, under the same
filter and competition. From the games the hub has anyway.

**Leagues.** Left a list: crest, name, running games, star. Right the league of the row: name with a link to its page, up to four games of today, the table. A row is loaded when the
cursor rests on it for 0.4 s, or when Right is pressed. OK opens the page of the league, as before; on touch the first tap chooses, a tap on the chosen one opens.

**Requests.** Per league the cursor rested on: the table (as today for the chosen league, 5 minutes cache) and, only when the league is not in the hub's own list of games and comes
from ESPN, its games of today (one request, 5 minutes). Moving through the list sends nothing. Leagues of the other sources: only games that are loaded already. What was loaded stays for the session and
shows at once. No polling. Overview, Live, Favorites and Channels: no new request.

**Focus.** Overview, Live, Favorites, Channels: when a game or a link with the cursor goes, the cursor goes to its neighbour, and when nothing is left to the tab.
Leagues: every way into the list leads to the chosen row; Right leads to the table or the games beside it, or to the link of the pane while that is still loading; Left leads back to the chosen row. The link of the pane is
always there, so the cursor has a place while the content changes.

**Tests.** JVM: `once` (no doubles, order of the user, hidden parts, refilling), `soon`, `headingsFit`, at least 14 games on 960x540 over random days. Key runs for the overview, Live and
Leagues; pictures in both views.

## Step 3: decisions for the maintainer to confirm

Step 3 is built on the request of the contributor who runs these sessions. The maintainer has **not** approved the plan or these answers.

1. Live stays grouped by competition (T-262 decision D4 chose a flat list). "By time" comes as a choice with step 4.
2. The featured game is kept for its card even if the card stands below other parts.
3. When the names of the competitions as headings would leave fewer than 14 games in sight on the overview, the headings go and the rows name their competition. This is
   the case on many days with several competitions, so the overview then looks different from Live and Schedule, which keep their headings.
4. "Up next" on Live: three hours, at least eight games, at most twenty.
5. Leagues: the list with a pane replaces the tiles and the choice "Table" in line 1; the first tap on touch only chooses.
6. Channels: "what follows" are the coming shows by time, as before. What follows on each single channel is not shown, because a game stands there once with all its channels.

## Step 3: built (2027-01-01)

| File | What |
|---|---|
| `SportOverviewLogic.kt` (pure) | `once` and `Parts` (every game once), `inSight` and `headingsFit` (14 games), `soon` |
| `SportRowLogic.kt` (pure) | `visible` |
| `SportRows.kt` | `HubLayout.fitting`, rows that name their competition |
| `SportToday.kt` | overview from the parts, links with an id for the cursor; Live with "Up next" and the shared cursor rule |
| `SportLeagueLogic.kt`, `SportLeaguePane.kt` (new) | rest time, which games are asked for; list and pane |
| `SportMine.kt`, `SportFilterLogic.kt` | Leagues opens the pane; Favorites with "Today" (`todayFirst`) and the table of the first team's league |
| `SportChannels.kt`, `SportUi.kt` | coming shows in two columns; `HubBroadcastRow` with half the width; rows of a table can have an id |
| `SportOnlyMine.kt` | `rememberCellHeir`: the tab takes the cursor when the neighbour is out of reach |
| `SportFrame.kt`, `SportHub.kt`, `SportCustomize.kt` | `HubLiveBadge` as a shared component; the feed for Leagues; the preview follows the parts |

No new text, setting, stored key or dependency. `SportSchedule.kt` is unchanged.

**Counted at 960x540** ("Compact", invented games, only games shown in full): overview 16 different games (before 15 with doubles, 12 different ones).
The first rule (no headings when most competitions have one game) still left about 13 of 100 invented days below 14, so the rule now counts: headings only while 14
games stay in sight. With it all 2,000 invented days of the JVM test reach 14; the heights in that test were measured in the pictures. Not covered: a stale-data notice
above the list, large text and the sizes "Normal" and "Large" show fewer, as before.

**Found by the key runs and fixed:** in the pane the cursor slipped to another team when a game above the table came or went (the rows of the table had no id).

**For the later steps:** "Exciting now" takes its games from `SportOverviewLogic.once`, so they do not stand twice: a new part of the overview needs a place in `once`,
in `Parts.lists` (the count of 14) and its ids in `OverviewGames.cells` (cursor). "By time" on Live is `hubLayout(comp = false)` plus the sort order; `HubLive` has one place for
the running games and one for "Up next". The page "Customize Sports Hub" uses the same `parts` for its preview.

## Step 3: critique after, audit and polish (2027-01-01)

Judged by the session that built it, from the pictures and the code; no second person looked at it.

**Critique after: 29 of 40** (before 26). Status 3, real world 3, control 3, consistency 3, error prevention 3, recognition 3, efficiency 3, minimalist 3, error
recovery 3, help 2. C1 to C8 are fixed.

**Audit: 16 of 20.** Accessibility 3, performance 3 (not measured on a device), theming 4, platform 3, adaptivity 3. No P0 or P1 open.

| Level | What | State |
|---|---|---|
| P1 | the cursor slipped to another team when a game above the table came or went | fixed |
| P2 | the key of the empty Live page took the cursor along when a game came | fixed |
| P3 | the head of the table stood close to the games above it | fixed |
| P3 | the red number of a league is read by TalkBack as a number only (the same on the tab "Live") | open, listed |
| P3 | Arabic: the names of two columns of the table touch; also on the league page, not new | open, listed |
| P3 | running games of a league the hub does not load are not refreshed while its row stays chosen | open, intended (no polling) |
| P3 | Channels: when the shows that run now change, the cursor can stay on the same tile with another show | open, as before |
| P3 | after a channel was played from the Leagues tab, the list starts at the first league again | open |

Polish, checklist of DESIGN.md section 8: seen in pictures were the overview, Live, Leagues (cursor in the list, in the pane, elsewhere), Favorites and Channels on TV; the
overview and Leagues on a phone sideways and upright; Leagues on a tablet, in Arabic and with text at 130 %; the overview with long names and many small competitions; the
preview of "Customize Sports Hub". **Only read in the code, not seen:** the other two focus looks and a weak device on the new list (it uses the shared row `FRow`), Favorites and Channels on
phone and tablet, the error state of the pane. No new text, no motion.

## Step 3: device steps (**not device tested**)

Fire TV, view "New":

1. Overview with running games: no game stands twice; favorites stand beside the featured game and not below again. Count the games in sight in the size "Compact".
2. "Customize Sports Hub": move and hide parts, switch "Today for you" off: still no game twice, and the games of a hidden part that fit elsewhere appear there.
3. Live: running games by competition, below "Up next". Stay on a game until it ends, and on a coming game until it begins: the cursor goes to a neighbour or the tab, never to the menu.
4. Live when nothing runs: the text and below it the coming games; the heading opens the schedule.
5. Leagues: hold Down through the list: only the row moves, the right side stays. Stop: after about half a second games and table appear. Go back to an earlier league: at once.
6. Leagues: Right directly after Down; Left from the table; Up to the tab and Down again: the cursor comes back to the chosen league. OK opens the page, Back returns to the row.
7. Leagues without internet: the message with "Try again"; OK on it, the cursor stays in the pane.
8. Favorites with two or more teams: "Today" has running, coming and finished games, "next games" does not repeat them, the table is that of the first team's league.
9. Channels: programme now with progress, coming shows in two columns, Menu sets the bell, "Show all" and "Less".
10. "Classic": all five tabs as before.
11. A weak stick: speed of the overview and of the list of leagues against "Classic".

Phone: sideways the list with the pane (first tap chooses, second opens), upright the tiles. Tablet: list with pane, a game opened from it.

## Step 4: critique before the plan (2027-01-01)

Method: design review only (native platform, no detector), visual authority `docs/DESIGN.md`, mode Operate. Pictures of the branch of step 3 drawn by
`shots.sh`: the rail on a TV at rest, with a picked-up tab, at its last rows, in Ukrainian, on a phone held sideways and with a hidden overview. Focus and
scrolling were read in the code, not seen on a device.

**Score: 29 of 40.** Status 3, real world 3, control 4, consistency 3, error prevention 3, recognition 2, efficiency 2, minimalist 3, error recovery 3,
help 3.

| ID | Level | What | Step 4 |
|---|---|---|---|
| C1 | P1 | one rail of about 23 rows: view, 8 tabs, 6 parts, density, start tab, 3 switches; the size is about 18 presses away | `distill`: four pages of 3 to 12 rows |
| C2 | P1 | the preview has too few games and only one competition: "League", groups and a number per part would hardly show | larger sample for the new view |
| C3 | P2 | nothing ready-made: whoever wants "live games first" moves and hides six rows one by one | arrangements |
| C4 | P2 | the list of tabs stands before the rows that change more (size, parts) | the order inside each page |
| C5 | P2 | "Reset" does not say that it covers everything, also the view | `clarify`: title and line |
| C6 | P3 | phone held sideways: the rail shows three of its 23 rows at a time | `adapt`: short pages |

Working well: every change shows at once, undo per step, the picked-up row keeps the cursor, the last tab cannot be hidden.

## Step 4: brief and short plan

- **Job:** make the hub fit one's habits from the sofa and see the effect before leaving. First an arrangement, then single values.
- **Rail:** "Arrangements", "Layout", "Overview", "Games" as rows with an arrow (`StudioLink`), each opens its page; Back returns to the row it came from.
  The row "Arrangements" names what is set: an arrangement, "Default" or "Your own choice".
- **Classic:** the rail has three rows, without "Arrangements". Its pages offer what worked there before: view, size, start tab and tabs; "Today for you"
  and its six parts; the three switches of the line. The stored values of the new view are kept and ignored.

**Files**

| File | Change |
|---|---|
| `SportHubLogic.kt` | the new values with their defaults, optional parts, `offWith`, `moveSection`, `Arrangement`, `arrange`, `arrangementOf` |
| `SportHubPrefs.kt` | reads, previews and writes five new keys; unknown numbers are the default |
| `BackupCheckLogic.kt` | type of the five keys; `SettingsReset.kt` needs no change: it applies the default layout, which now includes them |
| `SportCustomize.kt`, `AppearanceStudio.kt`, `StudioPages.kt`, `StudioRows.kt` | the four pages, the larger sample |
| `SportOverviewLogic.kt`, `SportRowLogic.kt` | number of games, "Watch again", columns, order by time |
| `SportUi.kt`, `SportRows.kt`, `SportFrame.kt`, `QuickPanel.kt` | columns, groups, one line, labels of the tabs; `HangingName` becomes a shared component |
| `SportToday.kt`, `SportMine.kt`, `SportChannels.kt`, `SportSchedule.kt` | the optional parts from elements the hub has already |
| `DictT749.kt` | new texts in all app languages |

**Stored:** new keys `navLabel`, `cols`, `group`, `rowStyle`, `sectionCount` (numbers, 0 = as before) in `ipvio_sportset`. An optional part has no key of its
own: it is on only when `sections` names it and `sectionsOff` does not. Earlier versions never wrote its name, so it is off with every stored order, every
hidden list and every old backup.

**Requests, only while the part is on**

| Part | Source |
|---|---|
| "Sports channels now" | the TV guide data the hub reads anyway: no request |
| "Table" | one request for the standings of one league, the same as on "Favorites", kept for five minutes |
| "Watch again" | the search of the "Archive" tab over the finished games of today: guide reads from the user's own provider, at most 120 channels, four at a time, kept for ten minutes |

**Focus:** the optional parts are rows of the page like the others: Up and Down step through them, each has one way in and one way out. A tile, a row of the
table and a game keep the cursor while the data is refreshed; when a game leaves the results for "Watch again", the cursor follows it. With icons the name of the
marked tab hangs below the line and moves nothing. In the rail Left and Right change a value, Back leaves the page.

## Step 4: decisions for the maintainer to confirm

Step 4 was built on the request of the contributor who runs these sessions. The maintainer has **not** approved the short plan or these answers yet.

1. **Arrangements** set the parts, their order, "Today for you", columns, groups, game row and games per section. They leave the tabs, the start tab, the size, the
   labels of the tabs and the content of the line alone. They are not offered in "Classic". The way back to the default is "Undo" or "Reset".
2. **Columns "Automatic" with "One line" means one column:** in two columns two names and a score do not fit next to each other on a TV.
   On a narrow screen (phone held upright, tablet with a page beside the list) the scoreboard stays: one line cut the names to a letter there.
3. **"Watch again" searches the archive** of the user's provider when the overview opens, only while the part is on (see the table above). "Everything" and "TV guide"
   switch it on, "Live first" and "My teams" do not.
4. **The table** shows the league of the first favorite team, then favorite competitions, without favorites the popular ones. Another league is chosen in the head of
   the table; that choice is not stored.
5. **Group** counts for the tabs and parts that group by competition today. Its row shows the "Schedule" tab in the preview.
6. **Icons only:** the chosen tab keeps its name next to the icon, so the page still says where you are.
7. **Reset** covers all four pages, also the view.

## Step 4: built (2027-01-01)

As planned, with these differences and additions:

- **The plan said "first the customize page, the rest later if too large": not split.** All of step 4 is in one pull request.
- `SettingsReset.kt` is unchanged: it applies the default layout, and the new values are part of it.
- "Watch again", "Sports channels now" and the table arrive later than the games. When such a part is the first one, a page that stands at its top stays at its top
  (found in the pictures of "TV guide": the channels were above the visible part).
- A finished game that is found in an archive moves from the results to "Watch again"; the cursor on it goes along.
- The league chosen in the head of the table stays chosen when the table is scrolled out of sight (also on "Favorites"; before, it was forgotten there).
- On a narrow screen "One line" falls back to the scoreboard, and the studio says so there.
- "Games per section" also counts the channels and the places of the table. With a number chosen "Exciting now" shows at most four games and the rule of 14 games does not apply.

**Compared with the pictures before the change** (default values, fixed clock): see "Test results".

## Step 4: critique after, audit and polish (2027-01-01)

Judged by the session that built it, from the pictures and the code; no second person looked at it.

**Critique after: 31 of 40** (before 29). Status 3, real world 3, control 4, consistency 3, error prevention 3, recognition 3, efficiency 3, minimalist 3, error
recovery 3, help 3. C1 to C6 are fixed.

**Audit: 16 of 20.** Accessibility 3, performance 3 (not measured on a device), theming 4, platform 3, adaptivity 3. No P0 or P1 open.

| Level | What | State |
|---|---|---|
| P1 | "TV guide": the channels, first on the page, were above the visible part when they arrived | fixed |
| P1 | phone upright: "One line" cut the team names to a letter | fixed, the scoreboard stays there |
| P2 | the preview of "Group games by" showed no headings, so "Competition" and "Time" looked the same | fixed |
| P2 | the league chosen in the table was forgotten when the table left the screen | fixed |
| P3 | "Everything" looks like the default in the preview, because its new parts stand further down | open, its text names them |
| P3 | two columns with "One line", both chosen by hand, cut long team names on a TV | open, the automatic value is one column |
| P3 | on a narrow screen "Columns" and "Game row" can be changed without an effect there | open, their texts say so |
| P3 | upright phone: "Undo" and "Reset" in the head of the studio break inside the word (all studios, not part of this step) | open, listed |
| P3 | with the tab Overview hidden, the preview of most rows still shows the overview under another tab | open, as before |

Polish, checklist of DESIGN.md section 8: seen in pictures on TV were the rail, all four pages, every new value, the three optional parts, the four arrangements in the preview
and in the hub, a picked-up and a hidden tab; the texts in German, French and Ukrainian; the hub with an arrangement on an upright phone and a tablet; the studio on a phone in
both directions and on a tablet. **Only read in the code, not seen:** the other two focus looks on a tab with an icon only, the new values on a weak device, with larger text or right-to-left.

## Step 4: device steps (**not device tested**)

Fire TV:

1. Update over the last release with a changed order, a hidden tab and a hidden part: the hub looks as before, nothing new is on.
2. "Customize Sports Hub": OK on each of the four rows, Back returns to the same row, Back again leaves the studio.
3. "Arrangements": move over all four, the preview follows; OK sets one; "Undo" once brings the earlier hub back. Close, restart the app: still set.
4. "Layout": "Tab labels" > "Icons only", close, walk over the tabs: the name hangs below the marked one, the chosen one keeps its name.
5. "Layout": one and two columns. "Games": time, sport, one line; look at Overview, Live, Schedule and Favorites each time.
6. "Overview": 3, 5 and 8 games. Switch on "Watch again" with a provider that has an archive: finished games of today appear there, OK plays from the start, none of them stands in the results too.
7. "Sports channels now" and "Table" on: OK on a tile plays the channel; choose another league in the head of the table, scroll away and back.
8. "TV guide", then leave and open the hub several times: it begins with the channels. Stay on a game further down while the parts arrive: the cursor stays on it.
9. "Classic": three pages, the hub as before; back to "New": the values are still there.
10. Create a backup, "Reset", restore it. Restore a backup of the last release: nothing new is on. "Reset all settings".
11. A weak stick: time until the overview stands with "Everything" against the default.

Phone upright and sideways, tablet: steps 2, 3 and 6 with taps; upright one column and the scoreboard with every value.

## Documentation

Step 4: CHANGELOG, B-1174 (and B-490; markers of B-358, B-480, B-1171 and B-1157), TESTING T749d, DESIGN.md (customize, name of an icon, one line), FUNCTIONS.md, SETTINGS.md, WEBSITE.md.

Step 3: CHANGELOG, B-1171 (and B-351, B-352, B-354, B-355, B-367, B-369, B-371, B-372, B-482, B-1161, B-1168), TESTING T749c, DESIGN.md (content of the tabs), FUNCTIONS.md,
WEBSITE.md.

Steps 1 and 2: CHANGELOG, B-1161 (and B-133, B-249, B-350, B-378, B-480, B-482, B-484, B-485, B-490 to B-493), TESTING T749, DESIGN.md (frame, game row, section 9), FUNCTIONS.md,
SETTINGS.md, WEBSITE.md.

## Test results

Step 4, 2027-01-01: `testDebugUnitTest` 5,481 tests, 0 failed, 3 skipped; `assembleDebug`; the check scripts clean.
Pictures with a fixed clock, before and after: without a new value chosen the hub is **pixel-identical** in all 24 pictures of the view "New" and all 25 of "Classic" (every tab, phone
in both directions, tablet, Ukrainian, long names, a weak device, an own order, an empty overview; right-to-left is not among them). Counted in them, 960x540, "Compact": 15 games
on the overview (limit 14), 22 on the schedule (limit 16). Only the pages of "Customize Sports Hub" differ, in
"Classic" only the rail and its text, not the preview. Key runs: `SportFocusAgainTest` (new), `SportFocusExcitingTest`, `SportFocusOnceTest`.
**Not run:** Android Lint, a real device, a real archive, real standings, speed on a weak device, TalkBack.

Step 3, 2027-01-01: `testDebugUnitTest` 5,443 tests, 0 failed, 3 skipped; `assembleDebug`; the check scripts clean.
Pictures and key runs: `shots.sh` in both views. "Classic" against the code before the change: Live and Leagues pixel-identical, the other tabs differ only in the dates and
times of the invented games; `SportFocusLiveTest`, `SportFocusEndedTest` and `SportFocusFrameTest` with the same paths.
**Not run:** Android Lint, a real device, real answers of the results services, speed on a weak device, TalkBack.

Step 2, 2026-12-31: `testDebugUnitTest` 5,432 tests, 0 failed, 3 skipped; `assembleDebug`; the check scripts clean.
Pictures and key runs: `shots.sh` in both views; the key runs of "Classic" also on the code before the change, with the same paths.
**Not run:** Android Lint, a real device, speed on a weak device, TalkBack.

Step 1, 2026-12-31: `testDebugUnitTest` 5,421 tests, 0 failed, 3 skipped; `assembleDebug`; the check scripts clean. In one of the earlier full runs
`DeadRetryProbeTest.noServerIsNoAnswer` failed (it closes its server and then asks the same port, where something else answered); it does not touch the
hub and passed in the runs before and after. Pictures and key runs: `shots.sh` in both views, the key runs also on the code of `dev`.
**Not run:** Android Lint, a real device, speed on a weak device, TalkBack.

## Status

Step 1: built on branch `feature/t-749-1-frame`, draft pull request into `dev`, **not device tested**; four decisions wait for the maintainer's confirmation.
Step 2: built on branch `feature/t-749-2-game-row` (on top of step 1), draft pull request into `dev`, **not device tested**; four decisions wait for the maintainer's
confirmation.
Step 3: built on branch `feature/t-749-3-tab-content` (on top of step 2), draft pull request into `dev`, **not device tested**; six decisions wait for the maintainer's
confirmation.
Step 4: built on branch `feature/t-749-4-customize` (on top of T-745 step 1), draft pull request into `dev`, **not device tested**; seven decisions wait for the maintainer's
confirmation.
