# Final review B: screens and player

Reviewed: `git diff origin/dev...origin/audit/night-2026-12-24 -- app/src/main`, head `63a19da`, screens and player half.

## Result

**No confirmed defect.** No code, test or register entry was changed.

Looked for: duplicate lazy keys, index errors, use after release, players or connections left open or opened twice,
endless loading, lost or jumping cursor, wrong remembered keys, heavy work while composing, unintended visible changes,
and two tasks changing the same function.

## Files read (diffs, with more of the file where needed)

- Player: PlayerScreen, PlayerLive, PlayerGuide, PlayerControls, PlayerArchive, the player and live `*Logic` files,
  PlayerStream, PlayerUaHttp, LiveSync, LiveMerge/LiveSync logic, LiveTap, LiveTimeshift.
- Screens: MainActivity, HomeScreen, HomeParts and Home logic, SearchScreen and search logic, BrowseScreen and browse
  logic, CategoriesScreen, Dropdown, Header, Sidebar, Ui, SettingsHub, SettingsReset.
- Live TV: LiveTab, Live, LiveBundle, LiveGenre, LiveNow, LivePreview, LiveSettingsUi, list logic, MultiView, DualView.
- Detail: DetailScreen, CastUi, PreviewRow, TrailerPreview and their logic. Discover and smart categories.
- Sports screens, watching, alerts and their logic.
- Billboard*, Look, KeyLook, KeyPad, Visuals, Components, EpgPicker, ChannelSearch, GuideSearch.
- DownloadUi, DriveUi, BackupUi, ListImportUi, VpnSettings, AddPlaylistScreen, AddPlaylistRestoreUi.

## Notes (no change made)

| Severity | Note |
|---|---|
| Low | A league page with a running game now reloads scores while open, also while the app is in the background (`SportLeague.kt`). The schedule page and hub feed loops have no lifecycle pause either; the game page does. Small score requests only, no provider stream. |
| Low | If building the sports word index fails for lack of memory, the on-screen channel lookup may show no name matches (`SportWatch.kt`). Theoretical, not reproduced. |

## Differences a user can notice against `dev`

All read as intended repairs.

- Live: a channel that never gets ready offers "Try again", "Previous channel" and "Back" from the third round while it
  keeps retrying (B-823); Simple Mode then shows its "channel not available" screen. After many ended streams the buttons
  appear with "The provider has stopped sending data." Portal channels get a new address on reconnect.
- Player: the video quality panel scrolls on TV; "Open externally" uses the resolved address; record is ignored until the
  portal has answered after a channel change; returning to the app goes live, or stays put when rewound.
- Second picture and multi view pause in the background and reopen ended streams; multi view keeps the screen on.
- Home and history: private titles are hidden from history, continue watching, startup and colour keys.
- Favorite channel cards are one list entry per row; the running programme on cards, banner and panels updates every minute.
- Search: Up from the number row with nothing above stays; Down from category tiles goes to results; the cursor stays on a
  result row when hits are added.
- Movies and Series: another category starts at its first title; language choices are recounted when the index arrives.
- Settings: category counts come from the whole database; category rows appear in steps; the cursor leaves a button that
  disappears; "Reset" of the design also resets the background; the recordings section appears after the folder is read;
  the app language shows the chosen value at once.
- Sports: channel buttons stay on game cells while the guide changes; channel names can appear a moment later; open league
  and game pages update running games; the cursor stays on a game when the list shifts.
- Downloads and backup: a move or restore finishes and restarts the app even after the page is left; a batch of episodes
  that was fully refused shows the reason instead of a count.
- Add playlist: a saved address keeps its backup servers and identifier unless they are changed.
- Detail and person pages: cursor handling while loading; ratings are asked once.
- Trailers: no crash without WebView; automatic trailers pause for 10 minutes after a failure.

## Not judged without a device

Focus and cursor behaviour, reconnect and buffer timing, provider connection limits, TV performance and memory,
background behaviour of the second picture and multi view.

## Checks run

behaviour-check (2154 markers, 0 missing), ui-check (0 over baseline), focus-check (0 findings),
untranslated-check (0 findings). Unit tests and `assembleDebug` were **not run**, because no code changed.
