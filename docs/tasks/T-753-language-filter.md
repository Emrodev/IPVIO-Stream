# T-753 – Sports Hub: filter "In my languages"

Session 6 of the Sports Hub plan (12 sessions). IDs: B-1169, TESTING T753. Builds on T-749 step 1 (pull request 681) and T-757
(channels by language, pull request 679); both must be merged first.

## Goal

Show only games that run on a channel in the user's languages, for example only German channels.

## Facts from the code (checked 2026-12-31)

- Every page asks `filter.mine` and hands its games to `SportOnlyMine` (T-743). A filter that counts as "mine" needs no change in a page.
- The languages of the user are `LangVersions.pref()`: audio language, second audio language, app language. So the app language always
  counts, and with German menus and English audio the filter shows German **and** English channels.
- `SportChannelLangLogic.preferred` (T-757) turns hr/sr/bs into the channel tag "yu". The filter uses the same function.
- The language of a channel (`Item.lang`) comes from the provider's tags; "?" = no tag.

## Short plan (not approved by the maintainer)

| File | Change |
|---|---|
| `SportOnlyMineLogic.kt` | `languageKnown`: match, no match, not known yet |
| `SportOnlyMine.kt` | a decision also keeps the languages of the channels found; `shows` asks for them; text of the empty page |
| `SportChannelLangLogic.kt` | `matches`, `names` |
| `SportBar.kt`, `SportFilterLogic.kt` | row below "On my channels", name of the button, "Reset filters", check marks for a screen reader |
| `Dropdown.kt` | `OptionRow`: optional second line `note` |
| `SportHubPrefs.kt`, `SportHub.kt` | key `mineLang` in `ipvio_sportset`, off by default |
| `BackupCheckLogic.kt`, `SettingsReset.kt` | type, "Reset all settings" |
| `DictT753.kt`, `Lang.kt` | two texts in all languages |

Focus: the row is one more row of the list; the list stays open and the cursor stays on the row. A game that is filtered out hands its cursor on
as with T-743. No new request, no second search, nothing new on the main thread but a comparison of a few language codes per game.

## Behaviour

- The row "In my languages" names the languages in a second line. Switched on, it also ticks "On my channels", which it includes.
- Switching "On my channels" off switches both off. Switching only "In my languages" off goes back to what was chosen before.
- Shown: a channel in one of the languages, or a channel chosen by hand; a game still searched; a game more than 48 hours ahead.
- Hidden after the search: only channels in other languages, or without a known language.
- Finished game: as with T-743 by its archive show, which must be on a channel in one of the languages; assigned by hand always counts.
- Overview, Live, Schedule and the next games on Favorites follow it, in the new view and in "Classic". Leagues, Teams, Channels and Archive do not, as with T-743.
- A game that is shown because one channel matches still names all its channels; the matching ones come first (T-757).

## Decisions for the maintainer to confirm

1. A channel without a known language does not count. Otherwise "only German" shows many foreign channels. With a playlist without language
   tags the filter therefore hides nearly everything; the empty page says why.
2. The languages are those of T-757, so the app language always counts. There is no language choice of its own in the filter.
3. The row is called "In my languages" (planned: "channels in my languages"): the long name wrapped to two lines in German.
4. "On my channels" is ticked together with it, and switching that off switches both off.
5. `OptionRow` has an optional second line (`note`). Lists that do not use it look as before.
6. The choice is kept after a restart, like "On my channels".

## Design workflow

Visual authority `docs/DESIGN.md`, native Android, mode Operate. The detector does not apply on this platform. Judged from pictures of the real code.

**Critique of the filter list before the change: 27 of 40**

| Heuristic | Score | | Heuristic | Score |
|---|---|---|---|---|
| Visibility of status | 3 | | Recognition | 3 |
| Match with the real world | 3 | | Flexibility | 2 |
| Control and freedom | 2 | | Minimalist design | 3 |
| Consistency | 3 | | Error recovery | 3 |
| Error prevention | 3 | | Help | 2 |

| | Finding | Code | Result |
|---|---|---|---|
| F1 (P1) | a row has one line and is cut without a sign: it cannot name the languages | `OptionRow`, `Dropdown.kt` | fixed: `note` |
| F2 (P2) | the check mark is only drawn; a screen reader does not hear it | `SportPopup`, `SportBar.kt` | fixed for this list; other lists with `OptionRow` open |
| F3 (P2) | no "Reset filters" in the list; "All sports" clears only the sports and stays ticked beside other filters | `SportPopup` | open, not this task |
| F4 (P2) | on Leagues, Teams, Channels and Archive the button names a channel filter that does nothing there | `HubFrame`, `SportFrame.kt` | open, existed with T-743 |
| F5 (P3) | sports and switches stand in one list without a division | `SportPopup` | open |
| F6 (P3) | the list moves sideways when the name on the button changes its width | `HubFilterButton` | open |

**Audit after the change (native): 16 of 20**

| Dimension | Score | Remaining |
|---|---|---|
| Accessibility | 3 | language names in another script are read with the voice of the app; second line 13 sp |
| Performance | 3 | the search with a very large playlist is not measured (T-743) |
| Appearance and tokens | 4 | - |
| Platform | 3 | F3, F4 |
| Adaptivity | 3 | long language lists end with an ellipsis after two lines |

Polish: title shortened to one line (decision 3), and the same name used on the button, so one text less.

## Acceptance criteria

1. On: no game whose channels are all foreign or without a language, on Overview, Live and Schedule (today and tomorrow).
2. No game disappears and comes back while channels are searched.
3. A game with a channel assigned by hand stays.
4. An empty page names the reason and offers "Reset filters".
5. Off: everything as before; an old backup restores without it.

## Risks

- Tags of a provider can be wrong or missing; then a game is hidden although a channel shows it. The way out is assigning a channel by hand.
- Speed with a very large playlist: the same search as T-743, not measured there either.

## Test steps (device, not done)

1. Fire TV, new view: audio language German. Sports > filter button > "In my languages". Expected: the row names the languages, both rows get
   a check mark, the list stays open, the button reads "In my languages", the numbers per sport go down.
2. Overview, Live, Schedule today and tomorrow: every listed game has a channel tagged with one of the languages (hold OK on a game > channels), or is still
   searched. Schedule in three days: all games stay, with the line that explains it.
3. Right after a cold start with the filter on: the lists are not empty while channels are searched, and no game comes back after it went.
4. Assign a foreign channel by hand to a hidden game (switch the filter off first), switch it on again: the game is listed.
5. Set the audio language to one without channels and the app language to another: the page says why it is empty; "Reset filters" switches both rows off, the cursor is on the tab.
6. Change the audio language with the filter on, go back to the hub: the list follows, without a restart.
7. Cursor on a game that is filtered out while searching: it goes to the neighbour.
8. Restart: the choice is kept. "Reset all settings": off. Backup and restore: kept.
9. "Classic": steps 1, 2 and 5; the hub looks as before apart from the new row.
10. Phone upright and in landscape, tablet: the row is easy to hit, the second line is readable; TalkBack says whether a row is checked.

## Test results

- `testDebugUnitTest assembleDebug` in the cloud session: numbers in the pull request. New: `SportMineLangTest`, `DictT753Test`.
- All six check scripts: result in the pull request.
- Pictures of the real code (temporary test, not committed): list and empty page in both views; new view also at text size 1.3 with three languages, on a phone
  upright, on a tablet, in Arabic (phone), with the focus looks "Accent colour" and "Outline only". The pictures use invented games and channels.
- **Not run:** Android Lint, a device test, a speed measurement, TalkBack, the other styles, phone in landscape.

## Status

Implemented, not device tested.
