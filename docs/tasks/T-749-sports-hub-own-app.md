# T-749 – Sports Hub: one frame for all tabs, cleaner lists, more to customize

IDs reserved for this task: B-1161, TESTING T749. Related: T-403 (tabs, density), T-404 (customize), T-743, T-745, T-746 (see "Order").

## Goal

The Sports Hub feels like an app of its own: the same frame on every tab, calm lists that can be scanned, and more ways to arrange it.

Clickable draft (private page of the maintainer, invented teams): https://claude.ai/artifact/XWpDhBovvu1wYT94kARZof
It shows both directions, the customize page and the pictures of today. It is a draft of the look, not of the code.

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

## Directions

| | A: navigation on the side | B: navigation on top |
|---|---|---|
| Tabs | column with icon and name, always visible | row with icon and name under the title |
| Change the tab from the middle of a list | one Left | all the way up |
| Cost | 162 dp of width | 42 dp of height, about two rows |
| Main menu | one Left more | as today |
| Visible games in the draft (overview / schedule) | 17 / 15 to 16 | 15 / 14 to 15 |

**Recommendation: A as the default on TV and tablet, B as a choice in "Customize Sports Hub".** A phone always uses B, there is no room for a second column.

## Changes

### Step 1: the frame

- `SportFrame.kt` (new): `HubFrame` with the title, the numbers of the day, the navigation (side or top), the sport filter, "Customize Sports Hub" and
  quick settings, one slot for the tools of a tab (day chips, search, sorting) and the content. TV-safe edges from `DS.PageX` and `DS.PageY`.
- `SportFrameLogic.kt` (new, pure): side or top by device and setting, targets of Left, Right and Back, day label.
- `SportHub.kt`: uses the frame; its tab row goes. `SportBar.kt`: the filter stands in the frame on all tabs, the key rows on Channels and Archive go.
- `SportHubLogic.kt`: new default order Overview, Live, Schedule, Favorites, Leagues, Teams, Channels, Archive. A stored order stays.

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
- New: navigation side or top; icon and text, text, icon; columns one or two; number of games per part (3, 5, 8); group by competition, time or sport;
  scoreboard or one line; new parts of the overview (table, on sports channels now, to watch again).
- Arrangements set these values in one go: "Everything", "Live first", "My teams", "TV guide". They store nothing of their own.
- `SportHubPrefs.kt`: only new keys in `ipvio_sportset`: `navPos`, `navLabel`, `cols`, `group`, `rowStyle`, `sectionCount`. Existing keys keep name and
  meaning. `BackupCheckLogic.kt` and `SettingsReset.kt` learn the new ones.
- `DictT749.kt`: new texts in all app languages.

One pull request per step, each usable on its own.

## Order with the other plans of the hub

- Step 1 before T-743, T-745 and T-746: their filter row, overview part and "Conference" key then go into the frame once instead of twice.
- "Only games with a channel" in the draft **is** T-743 (key `mine`). It is not built here.
- `Section.EXCITING` (T-745) becomes one more part of the overview; its rule that a game also stays in "On now" is an exception to "every game once".
- The hub gets no ninth tab.

## Not changed

Tab indices 0 to 7, `HubMemory`, the pages of a game, league, team and player, data sources and intervals, alerts, quick settings, the main menu, Simple mode.

## Decisions for the maintainer

1. Direction A, B, or A with B as a choice (recommended).
2. New look for everyone, or only for new installs? Recommendation: everyone; stored order, hidden tabs and sizes stay.
3. Live grouped by competition again. T-262 decision D4 chose a flat list. Recommendation: grouped, with "group by time" as a choice.
4. "No channel" no longer in the lists. Recommendation: yes.
5. The sport keys on Channels and Archive (B-485) are replaced by the one filter. Recommendation: yes.
6. Schedule on TV: side navigation shows 15 to 16 games in normal size, B-482 asks for at least 16. Recommendation: accept it; "Compact" shows more.

## Acceptance criteria

1. On all eight tabs title, filter and tools stand in the same place and the content starts at the same height.
2. Side navigation: Left from any row leads to the chosen tab, Left again to the main menu, Right back to the row the cursor came from.
3. Back: content, chosen tab, main menu (B-378).
4. Overview: no game twice, at least 14 games visible on 960x540 (B-482).
5. After the update: order, hidden tabs, start tab, parts, size and line content are as before. An old backup restores.
6. Every value of the customize page shows in the preview at once and after a restart.
7. Longest translations fit in the side navigation, or scroll there when the cursor is on them.
8. Touch: every key at least 48 dp; no focus look.

## Risks

- **Focus** is the main risk: a new column between the content and the main menu. Rules in `SportFrameLogic` with JVM tests, then a device test.
- Speed on weak devices: panels must stay lazy per row, not one item per competition. Check with `SportPerf`.
- Leagues loads tables while browsing: only after a rest of the cursor, results kept for the session.
- Large change: do not start another hub task in parallel to steps 1 and 2.

## Test steps

JVM: default and stored order, frame by device, Left/Right/Back targets, day label, overview without doubles, column split, arrangements, backup types.
Device (Fire TV stick, phone, tablet): criteria 1 to 8, first the update over the last release with a changed order and a hidden tab.

Before the pictures can be drawn: `docs/redesign/tools/AppShotTest.kt.txt` still names `MainActivity`; since T-740 the class is `AppActivity`, so
`shots.sh` does not compile. A one-word fix, not made yet.

## Documentation

CHANGELOG, B-1161 (and B-133, B-249, B-350, B-378, B-480, B-482, B-485, B-490 to B-493), TESTING T749, DESIGN.md (frame, game row, section 9), FUNCTIONS.md,
SETTINGS.md, WEBSITE.md.

## Test results

not run, no app code changed. The draft was looked at in a browser (TV and phone size, both directions, four customize pages).

## Status

Needs maintainer approval before implementation.
planned
