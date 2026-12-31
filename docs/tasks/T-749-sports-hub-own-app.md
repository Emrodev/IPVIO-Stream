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

## Documentation

CHANGELOG, B-1161 (and B-133, B-249, B-350, B-378, B-480, B-482, B-484, B-485, B-490 to B-493), TESTING T749, DESIGN.md (frame, game row, section 9), FUNCTIONS.md,
SETTINGS.md, WEBSITE.md.

## Test results

No app code changed. Run 2026-12-31: 14 pictures of today's hub for the critique (with the one-word fix of the picture test in a temporary folder).

## Status

Steps 1 to 4: the decisions above are made. Step 1 is planned and waits for the maintainer's OK; branch `feature/t-749-1-frame`.
