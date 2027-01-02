# T-755 – Sports Hub: one search

IDs: B-1170, TESTING T755. Session 7 of the Sports Hub plan. Builds on step 1 of `T-749-sports-hub-own-app.md` (branch `feature/t-749-1-frame`).

## Goal

Type a team, a competition or a game once and get schedule, live state and channel.

## Facts, checked in the code

- The Channels tab searches the entries of the TV guide and the names of the sports channels (`SportChannels.kt`), nothing else.
- The Teams tab searches the table of one league at a time (`HubTeams` in `SportMine.kt`).
- Team lists come from `SportStandings.fetch`: kept for five minutes per league, then asked again.
- Stored days: `SportData.peek` per league and day. Newest version of a game: `SportFeed.latest`.
- 15 team leagues are switched on in a new profile. ESPN has 39 of them in all (`KIND_TEAM`, `espn`).

## Brief (`/impeccable shape`)

Visual authority is `docs/DESIGN.md`, native Android, mode Operate. No person answered the questions of the command; the assumptions are marked.

- **Job:** someone on the sofa knows a name ("Dortmund") and wants to know when they play, how it stands and on which channel. Typing with a remote
  is slow, so two or three letters must do, and the first hit must be one key press below the field.
- **Result:** four groups in a fixed order: teams, competitions, games, sports on TV. A group without hits is not shown.
- **Layout:** a page of the hub like "All sports channels", one line on top (back, field, clear), below it one list. Cells and rows the hub has.
- **States:** nothing typed, one letter, hits, hits while more teams load, no hits, results switched off, TV guide not there yet.
- **Ranges:** 1 to about 130 teams per table, up to some thousand stored games, guides with tens of thousands of shows.
- **Not wanted:** suggestions, history, voice, players, a new cell for games. Assumption: the sport filter does not apply, because a search that
  hides hits looks broken.

## Short plan

**Way in.** "New": a key with a magnifier in line 1, between sport filter and "Customize Sports Hub", on every tab. "Classic": no new key. In both views the search of the Channels tab
(heading of its hits, and "No results") and the empty search of the Teams tab offer "Search Sports Hub" and take the typed text along.
At rest "Classic" looks as before.

**Behaviour**

1. Searched at once, from two letters: favorite teams, all competitions, the stored days of the schedule (7 back, 14 ahead), stored tables, the
   sports shows of the TV guide (48 h). Other spellings through `SportShowGroupLogic.haystack` and `matcher`, for teams also the other names of `SportMatchLogic`.
2. Order. Teams and competitions: favorites, then names in which a word starts with the text, then by name. Games: favorites, live, next start, then finished ones,
   newest first. Shows: favorites, running, next start.
3. No doubles: a team stands once, under its national league; a game once; a show whose game is listed is left out.
4. OK: team page, page of the competition, page of the game ("Watch live" there), channel of the show (with several channels the known choice). Menu or long OK
   as elsewhere in the hub.
5. "Hide results" applies, because the game cell of the hub is used and the search text holds no result.
6. "Live results" off: only the TV guide is searched, with a notice and the way to switch them on. No request.

**Focus.** The page opens on the field. Down: first hit. Up from the first line: field. Back: the text is emptied and the cursor goes to the field; Back again: leaves,
the cursor is on the key that opened the page. Back from a result: on that result, the text stays, also after watching a channel.
Late hits never move the cursor.

**Requests.** None for steps 1 to 6. More teams: the tables of the switched-on ESPN team leagues that are not stored yet, from three letters and after 0.7 s
without typing, at most three at a time. At most one request per league and session: **15 in a new profile, 39 with every ESPN team league on**, 0 for the next search.
A league that did not answer is asked again after five minutes at the earliest. Closing the page or typing on stops what has not started. Left out: TheSportsDB (small limit) and
the CFL (needs up to three requests for nine teams). Their teams are found through stored games.

**Files.** New: `SportSearch.kt`, `SportSearchLogic.kt`, `DictT755.kt`. Changed: `SportHub.kt` (page, memory of the text), `SportFrame.kt` and `SportFrameLogic.kt` (key and its
room), `SportUi.kt` (page type), `SportLeague.kt` (stored table without a request), `SportChannels.kt` (rows shared, link), `SportChannelShows.kt` (key of the game),
`SportMine.kt` (link), `Lang.kt`.

**Tests.** JVM: grouping, order, spellings, no doubles, empty and short text, which leagues are loaded, the room in line 1, texts. Pictures and key runs in both views.

## Decisions for the maintainer to confirm

The maintainer has **not** approved this plan or the points below; they follow the recommendations of the plan or were decided while building.

1. "Classic" has no key of its own; the way in is the search of the Channels and Teams tabs.
2. The sport filter, "Favorites only" and "On my channels" do not apply to the search.
3. The number of requests above.
4. Running games of other teams stand below coming games of favorites (order of the plan: favorites, live, next start).

## Built

New: `SportSearch.kt` (page, pool of teams, competitions and games, loading of tables), `SportSearchLogic.kt` (rules), `DictT755.kt`.
Changed: `SportHub.kt` (page, memory of the text), `SportFrame.kt` and `SportFrameLogic.kt` (key, room for three keys; on a very narrow line the title goes last),
`SportUi.kt` (page type), `SportData.kt` (`peekAll`) and `SportLeague.kt` (`SportStandings.peek`), both without a request, `SportChannels.kt` (opening and choosing a channel as shared code,
link to the search), `SportChannelShows.kt` (an entry knows its game), `SportMine.kt` (link), `Lang.kt`.

Where the plan and the code differ:

- The search of the Channels tab also finds the names of channels, so a sports show is found by the name of its channel too. Kept the same in this search.
- `SportData.kt` was not in the list of files; reading all stored days of a competition fits there.
- Nothing new is stored, so backup, `BackupCheckLogic.kt` and "Reset all settings" need no change. The text is forgotten when the app is closed.

## Device steps

**Not device tested.** Fire TV:

1. Sports, view "New": Up to line 1, to the magnifier, OK. The cursor is on the field. OK opens the keyboard; type "dor". After a moment teams, games and shows stand below.
2. Down: the first team. Down to a game, OK: its page. Back: the cursor is on that game, the text is still there.
3. "Watch live" on a running game, Back from the player: the hub comes back to where you were.
4. In the search Back: the text is empty, the cursor is on the field. Back again: the hub, the cursor is on the magnifier.
5. Type the name of a team from a switched-on league you never opened: "Loading teams" may show, then the team appears. The cursor does not move by itself.
6. Type "xyzxyz": "No results" with an explanation, only after the loading has ended.
7. Settings > Sports Hub > "Hide results" on: finished games in the search show "– : –".
8. "Live results" off: a notice with "Turn on" and only the TV guide; after "Turn on" teams and games appear.
9. Tab Channels: search a team, first heading of the results > "Search Sports Hub": the page has the text. Tab Teams: search a name that is not there, the same key.
10. View "Classic": the hub looks as before; step 9 again.
11. Weak stick with a large playlist: typing stays smooth.

Phone (upright and sideways) and tablet: the key stands in line 1, the keyboard opens with the page, scrolling closes nothing, all keys can be hit with a finger, Back gesture as in step 4.
On a tablet held sideways a game from the search opens as a full page.

## Design checks

`/impeccable audit` (native, visual authority `docs/DESIGN.md`, mode Operate), from the code and the pictures, by the session that built the page, so not independent:
**15 of 20** (accessibility 3, performance 3, appearance 3, platform 3, adaptivity 3).

Fixed after the audit (`polish`): Down from the field went to the hit below the middle of the field, now to the first one; Up from the left column went to "Back", now to the field; the field had no name for a screen reader;
tables that arrive together made the list be built again for each one.

Left open: the number in a heading stops at the limit of the group (40 games, 40 shows, 24 teams, 12 competitions) without saying so; headings are not marked as headings for a
screen reader and the box of the shared `Field` has no name of its own anywhere else (both shared components, not part of this task); only the dark style "White" was looked at for the page itself.

Seen in pictures (invented data): start, hits, many hits, no hits, results off, 130 % text, Arabic, weak device, phone upright and sideways, tablet. Only read in the code: TV guide still loading,
"Loading teams", the choice between several channels, the on-screen keyboard, the looks "Accent colour" and "Outline only", light styles.

## Test results

- `testDebugUnitTest assembleDebug`: successful, 5441 tests, 0 failed, 3 skipped. One run before failed in `DeadRetryProbeTest.noServerIsNoAnswer` (404 instead of no answer); the next run passed.
  Probable cause: another test running at the same time took over the port that had just been closed. Not touched by this task, not fixed.
- `behaviour-check.sh`, `ui-check.sh` (baseline unchanged), `focus-check.py`, `untranslated-check.py`, `protected-check.sh`, `english-check.sh` (only translation keys): clean.
- Key runs with Robolectric in both views (`SportFocusSearch*Test`, `SportFocusFrame*Test`): magnifier opens the page and gets the cursor back; Down first hit; result and Back on the same hit with the text kept;
  Up to the field; Back empties, Back leaves; the guide arriving late leaves the cursor; the link from Channels takes the text along.
- "Classic" before and after: Overview, Channels, Teams, Schedule and both phone positions differ only in clock times.
- **Not run:** a device, Android Lint, a measurement of speed, real answers of the results service, a real playlist, TalkBack. The link from the Teams tab was only read in the code. The texts were not checked by native speakers.

## Status

Built, draft pull request into `dev`. Not device tested, not merged. The four decisions above wait for the maintainer.
