# Mobile audit, December 2026 (T-224 phase 1)

Read-only audit of every screen for phones and tablets in landscape (task `docs/tasks/T-224-phone-usability-audit.md`).
Nothing in the app was changed for this file. Found by reading the code only: **not compiled, not device tested**.

**Scope:** phone and tablet (`SizeClass.PHONE`, `SizeClass.TABLET`), landscape. Portrait is out of scope (D1).
**Rule for every fix:** it applies only when `currentSizeClass()` is not `SizeClass.TV` (D2). TV and Fire TV keep today's code path.
**Device check:** once, after the main-flow subtasks (D3).

Severity: **blocker** = a feature cannot be used on a phone; **major** = an element is hidden, clipped or hard to hit, or an action needs a key; **minor** = cosmetic or a detour exists.
Checklist points (task file 1b): 1 touch path, 2 visible without focus, 3 fits, 4 touch scroll, 5 target size, 6 system areas, 7 keyboard, 8 Back, 9 player, 10 orientation, 11 TV-style pickers.

Sources of the findings: the global part, Add playlist, Home and the app shell were read by the main agent. The other screen groups were swept by read-only search agents with one brief; every finding taken over below was checked against the code by the main agent (file and line opened). Findings that could not be confirmed were dropped.

## 0. How a phone draws this app (facts behind the findings)

- `App()` (`MainActivity.kt:194-196`) multiplies the density by `ThemeMath.uiFactor` (`ThemeMath.kt:177-185`). A phone in landscape (for example 800 x 360 dp) gets `min(800/960, 360/540, 1)` clamped to **0.72**. The app lays out on about 1110 x 500 "app dp", and every size and text is drawn at 0.72 of its value.
- Home, Movies, Series, sidebar, header and the sports hub use a second scale, `dpx(n) = n * Design.k` with `Design.k = width / 1658` (`DesignK.kt`, set at `MainActivity.kt:629`). On a phone 1 design px is about 0.67 app dp = **0.48 real dp**. A tap target needs 100 design px to reach 48 real dp.
- Height of a phone screen in design px: about 746 at 20:9 or 19.5:9 (TV: 932). Everything built for the TV height is about 20 % too tall for a phone.
- On touch nothing is focused: Compose `clickable` does not move the focus on a tap. Anything that follows focus does not follow a tap.
- `targetSdk = 37` (`app/build.gradle.kts:37`). From Android 15 the app is drawn edge to edge. The code has no `WindowInsets`, `systemBarsPadding`, `safeDrawing` or immersive mode (searched: no match).
- Text fields use `Field` (`Ui.kt:318`): a tap starts editing (`Ui.kt:366`), so typing works by touch. No `imePadding` anywhere.

## 1. Global findings (every screen)

| ID | Where | Point | Severity | Finding | Proposed fix (touch only) |
|---|---|---|---|---|---|
| G1 | `ThemeMath.kt:183-184`, `Ui.kt:188` `DS.TouchMin`, `Components.kt:122` (B-131), `HomeParts.kt:209` | 5 | major | The 48 dp minimum is in app dp. On a phone it is drawn at 0.72, so about **35 real dp**. `PillButton` (12 dp padding + 17 sp, `Components.kt:107-108`) is about 32 real dp, `FocusButton(compact)` about 24, every `dpx(48)` to `dpx(56)` button (header, sidebar) 23 to 27 real dp, `FilterPill` (`Dropdown.kt:55`, `dpx(42)`) about 20 real dp. | One helper `touchMin()` = 48 real dp expressed in app dp (`48 / uiFactor`, pure function in `SizeClassLogic` with a JVM test), 0 on TV. Apply it in the shared components (`PillButton`, `SmallPill`, `FocusButton`, `ListButton`, `HeroButton`, `FilterPill`, header buttons, `SideItem`, `TopTab`) with `defaultMinSize`/`heightIn`. Also provide `LocalViewConfiguration` with `minimumTouchTargetSize = touchMin()` on touch, so Compose's own near-miss hit test helps small targets (**unverified**, device check). |
| G2 | `MainActivity.kt` (no insets), `AndroidManifest.xml:38` theme `Theme.Material.NoActionBar` | 6 | major | Edge to edge without insets: the status bar covers the header (clock, profile, bell); in landscape the navigation bar (3-button mode) and the camera cut-out cover the sidebar or the right edge. Player controls at the bottom can sit under the gesture area. | On touch: immersive mode (hide status and navigation bars, they come back with a swipe), set in `MobilePrefs.apply` or `MainActivity.onCreate`, and `LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES` with a safe padding for the cut-out. Alternative: `safeDrawingPadding()` on the root box. Recommendation: immersive (media app, landscape); needs approval because it changes what phone users see. |
| G3 | `Keys.kt:64-72` (`favKeys`, `menuKeys`) | 1 | major | Long OK and the Menu key are the only way to: toggle a favourite on any card (`HomeParts.kt:477, 958`, `LiveTab.kt:685`), remove from "Continue watching" (`HomeScreen.kt:1173`), open the reorder menu of favourites (`HomeParts.kt:551, 590, 958`), open the channel menu in Live TV (`LiveTab.kt:744`). No `combinedClickable` with `onLongClick` on these elements. | Shared touch variant: `Modifier.tapOrHold(onClick, onLong)` next to `favKeys`/`menuKeys` that uses `combinedClickable(onLongClick = onLong)` when touch and plain `clickable` on TV. The sports hub already does this (`SportTab.kt:414`, `SportUi.kt:233`). |
| G4 | everywhere `onFocusChanged` drives content | 2 | minor | Home backdrop and info follow the focused card only (`Billboard.kt:77-83`); on touch they stay on the first title. | Accept on touch (a tap opens the title). No fix proposed. |
| G5 | `HomeScreen.kt:673-701` and the other root `BackHandler`s | 8 | minor | Back on the main screens moves the focus (to the top tabs, then the sidebar) before it changes the area or quits. On touch this shows a focus ring and needs two or three Back gestures to leave. Nothing leaves the app by surprise (confirm exit). | Touch: Back on Home with nothing open goes straight to the "press Back again to quit" step; Movies/Series Back goes to Home. |
| G6 | `MobilePrefs.kt` | 10 | minor | Landscape is the default; portrait (switch off) is not audited (D1). Nothing found that would crash in portrait. | none |
| G7 | `Field` (`Ui.kt:318-398`), no `imePadding` | 7 | minor | In landscape most keyboards open full screen (extract mode), so fields are not hidden; with a keyboard that does not, a field low on the screen can be covered. **Unverified**, device check. | If the device check shows it: `imePadding()` on the scrolling column of the affected screen, touch only. |

## 2. First start: Add playlist (`AddPlaylistScreen.kt`)

Reached: first start without a playlist, Settings > Playlists > add, Home "add" (`MainActivity.kt` `adding`). Touch already has its own branch (`tv == false`, line 68).

| ID | Where | Point | Severity | Finding | Proposed fix (touch only) |
|---|---|---|---|---|---|
| A1 | `AddPlaylistScreen.kt:184-189` | 3, 5 | major | On touch the screen is drawn a second time smaller: density x0.92 (`compact`, width < 900 dp) or x0.85. With the app factor a phone draws at about 0.66: 16 sp text is about 10.6 real sp, `Field` (62 dp) about 41 real dp. | Touch: no extra density (keep `d0`, as TV already does since T-140). Check after the change that the column still scrolls (it does: line 334). |
| A2 | `AddPlaylistScreen.kt:356-358, 374, 379, 391, 395, 401-413` | 5 | major | Every button is `FocusButton(compact = true)` (`Ui.kt:275`: 9 dp padding + 16 sp), about 23 real dp high on a phone. | `FocusButton` gets `touchMin()` (G1); with A1 this reaches 48 real dp. |
| A3 | `AddPlaylistScreen.kt:400-413` | 3 | minor | The action row ("Add", "Cancel", "Continue without playlist", backup) is a `horizontalScroll` row; on a narrow phone the last buttons start off screen with no hint. | Touch: wrap into two rows (`FlowRow` is in foundation) or put "Add" first in its own full-width row. |
| A4 | `AddPlaylistScreen.kt:420` | 1 | minor | The phone card (QR code, send from the phone) is not shown on compact screens. On a phone that is right (the user types on the phone itself); on a tablet in landscape it is shown. | none |
| A5 | `AddPlaylistScreen.kt:139` | 8 | ok | `BackHandler` cancels when a playlist exists; on the first start Back is not handled here (the activity closes, expected). | none |

Text fields: `Field` (tap starts editing). Paste, file picker and backup picker are buttons (system pickers work by touch). Loading screen and "Choose content": see section 7.

## 3. Home, Movies, Series (`HomeScreen.kt`, `HomeParts.kt`, `Header.kt`, `Sidebar.kt`, `Billboard.kt`)

| ID | Where | Point | Severity | Finding | Proposed fix (touch only) |
|---|---|---|---|---|---|
| H1 | `HomeScreen.kt:766-776, 1069-1105`, `BillboardLogic.kt:107` | 1, 2 | **blocker** | The trailer is on by default (`General.kt:36`). After 3 s without a key press (`CALM_IDLE_MS`) the list, the sidebar and the info fade to alpha 0 and only "Watch now" / "Stop trailer" stay. Only a key press brings everything back (`Billboard.keyTick`, line 796); the two buttons have no tap handler (comment line 1069 "not focusable"). The faded cards still take taps, so a tap opens an invisible title. | Touch: no calm mode at all (`calmWanted` false when touch), or any pointer event (`pointerInput` on the outer box, initial pass) counts like a key and the two buttons get `clickable`. Recommendation: no calm mode on touch (simplest, nothing hidden). |
| H2 | `Sidebar.kt:300-319`, `MenuLogic.kt:25, 32` | 3, 4 | major | The sidebar column has no scroll. Default 10 entries: 22 + 48 + 34 + 10 x 66 + 56 + 22 = about 832 design px, a phone has about 746. "Settings" (last entry) is cut at the bottom, the phone remote entry is off screen; with more entries shown (Settings > Menu) Settings disappears. | Touch: `verticalScroll` on the entry column and no phone-search entry (`PhoneSearchItem`, lines 318 and 326) on touch. |
| H3 | `Sidebar.kt:293, 348-355` | 2, 5 | major | Labels appear only while the sidebar has focus (`focusIn`); on touch the user sees icons only. Entries are `dpx(56)` high, about 27 real dp. | Touch: entries at `touchMin()`; labels: keep icons (labels need the width), or show labels when `SidebarPrefs.labels` is on (it exists). No new behaviour proposed beyond the size. |
| H4 | `Header.kt:143, 176, 196, 214, 285` | 5 | major | Search pill `dpx(50)`, tabs `dpx(44)`, round buttons (bell, reload, profile) `dpx(48)`, text buttons `dpx(48)`, view chips `dpx(42)`: 20 to 25 real dp. | Header elements at `touchMin()` on touch (G1). The header row has room for the taller buttons (52 design px row grows). |
| H5 | `HomeParts.kt:477, 551, 590, 958`, `HomeScreen.kt:1173` | 1 | major | Favourite toggle, favourites reorder menu and "remove from Continue watching" are key-only (G3). Detail page has its own favourite and watchlist buttons (see section 5), so favourites have a detour; "remove from Continue watching" has none. | G3 helper on these cards. |
| H6 | `HomeParts.kt:209` | 5 | ok | `HeroButton` already gets `DS.TouchMin` on touch (T-147); with G1 it reaches real 48 dp. | covered by G1 |
| H7 | `HomeScreen.kt:673-701` | 8 | minor | See G5. | G5 |
| H8 | `BillboardLogic.kt:91-92`, `HomeScreen.kt:824-827` | 3 | minor | The big picture keeps at least 540 design px of the 746 on a phone; the Live TV row starts at the bottom edge. Usable (the list scrolls by swipe). | none |

Rows (`LazyRow`/`LazyColumn`) scroll by swipe; cards (`PosterCard`, `LiveCard`, `RowPosterCard`, `LandscapeCard`, `ChannelNowCard`) are `clickable` and large enough (poster about 90 real dp wide).

## 4. Live TV (`LiveTab.kt`, `LiveNow.kt`, `LivePreview.kt`, `EpgPicker.kt`, `SectionPlaylistUi.kt`, `FavReorder.kt`)

Picking a category (tap on a row, `LiveTab.kt:476`) and starting a channel (tap, `LiveTab.kt:745` -> 598-605) work by touch. Lists scroll by swipe.

| ID | Where | Point | Severity | Finding | Proposed fix (touch only) |
|---|---|---|---|---|---|
| L1 | `LiveTab.kt:744`, menu `LiveTab.kt:808-836` | 1 | major | The channel menu opens only with the Menu key or a long OK (G3). Key-only on touch: "Add to favorites" / "Remove from favorites", move up/down in favourites and own lists, add to / remove from other lists, "New channel list", quality, start channel, choose TV guide. The empty-state texts tell the user to hold OK (`LiveTab.kt:564-565`). Adding to an own list also works by tap ("Add channels", line 540), favourites do not. | G3 helper (long press opens the same menu) on `ChannelLine`; empty-state text on touch: "press and hold" wording (new texts through a `Dict*` file). |
| L2 | `LiveTab.kt:685`, menus 480-513 | 1 | major | Category menu (favourite category, hide, private, move, sort) only by long OK / Menu. Moving a floating category is Up/Down only (`LiveTab.kt:460-470`). Un-hiding works by tap (line 408). | G3 helper on `CatRow`; on touch the move uses the "Up" / "Down" pills the menu already offers (lines 493-513: up, down, top, bottom), no floating mode. |
| L3 | `LiveTab.kt:316-321, 594, 613, 634` | 2 | major | The big now/next panel and the backdrop follow the focused channel. On touch they show the first channel of the list, so the programme of any other channel is visible only in its row (`LiveTab.kt:780-788`). | Touch: a tap on a channel row first selects it (panel shows it) and a second tap, or a "Watch" button in the panel, starts it. **Needs a decision** (it changes the one-tap start). Alternative: keep one-tap start and accept. Recommendation: keep one-tap start (main action), no change. |
| L4 | `LiveTab.kt:533-549` | 3 | major | Own-list header: icon, name and three `PillButton`s ("Add channels", "Rename", "Delete list") in a row without scroll, inside the channel column (about 350 app dp). The last button is cut off. | Touch: `horizontalScroll` on that row, or icon-only pills. |
| L5 | `LiveTab.kt:610-634`, `LiveNow.kt:116-119` | 3 | minor | The right panel (2-line 68 sp title, description, timeline, next cards) has no scroll and can be cut at the bottom on a 500 dp high screen. Information only. | Touch: compact panel (`compact` exists in `LiveNow`). |
| L6 | `LiveTab.kt:611-633` | 3, 11 | major | The Live TV search column shows a TV on-screen keyboard (5 rows, about 264 dp) plus a field; the result panel gets about 70 dp. A tap on the field also opens the system keyboard. | Touch: no on-screen TV keyboard (the system keyboard is used), results get the space. |
| L7 | `LiveTab.kt:650`, `EpgPicker.kt:65-67` | 3, 8 | minor | Name dialog and guide picker draw a dark scrim that does not take taps: a tap next to the card reaches the list below. The guide picker has no close button (Back only) and is 720 dp wide. | Touch: scrim consumes taps and closes (`clickable` without indication), a close pill. |
| L8 | `LiveTab.kt:281` | 8 | minor | After a tap on a category `inChannels` is true, so the first Back only moves the focus to the category column (no visible change on touch); the second Back leaves. | Touch: Back on Live TV with no dialog goes to Home directly (as G5). |
| L9 | `LiveTab.kt:894`, `Components.kt:274` | 1 | major | Live home "recent channels" cards: remove from recent / favourite only by long OK. | G3 helper. |
| L10 | `SectionPlaylistUi.kt:85` | 3 | minor | Playlist switch popup `heightIn(max = 400.dp)` below its anchor; can run past the bottom on a 500 dp screen. | Touch: max height from the space below the anchor. |
| L11 | `FavReorder.kt:56-78` | 1 | major | Favourites reorder menu is reached only through `menuKeys` (Home cards, Live channel menu). | G3 helper. |

## 5. Start, loading and content choice (`LoadingOverlay.kt`, `ContentChoiceScreen.kt`)

| ID | Where | Point | Severity | Finding | Proposed fix (touch only) |
|---|---|---|---|---|---|
| S1 | `LoadingOverlay.kt:85-88, 218-221, 264` | 8, 1 | major | Cancelling a load or the language step works only with Back pressed twice; no visible "Cancel" button. On a phone with gesture navigation this is not discoverable. | Touch: a "Cancel" pill (existing text) that does what the double Back does. |
| S2 | `LoadingOverlay.kt:109-163` | 3 | major | The centred column (emblem, texts, progress, slow-load hint with language buttons, footer) has no scroll, about 570 app dp on a 500 dp screen: the hint buttons can be pushed off screen. | Touch: `verticalScroll` on the column. |
| S3 | `ContentChoiceScreen.kt:64-68, 168` | 8 | major | "Choose content" has no visible back/cancel button on either step and no "close folder" button; only Back. | Touch: "Back" pill in the header (existing text). |
| S4 | `ContentChoiceScreen.kt:202-241` | 3 | major | A header that does not scroll (title, three-line help, notice, buttons, field, filter row, about 300 app dp) leaves the grid about 200 dp. | Touch: header scrolls with the grid (one `LazyVerticalGrid` with full-span header items), or a shorter help text. |
| S5 | `ContentChoiceScreen.kt:255, 214` | 1 | minor | Long OK selects a whole folder; tap path exists (open folder, "Select all"). Help text names the key. | Touch wording only. |
| S6 | `ContentChoiceScreen.kt:222-238` | 5 | major | `FocusButton(compact)` and a 40 dp field: below 48 real dp (G1). | G1 |

## 6. Settings (`SettingsHub.kt`, `SettingsTabs.kt`, `SettingsExtra.kt`, `ViewSettings.kt`, `ViewLive.kt`, `LiveSettingsUi.kt`, `NetSettings.kt`, `VpnSettings.kt`, `DriveUi.kt`, `TransferUi.kt`, `ListImportUi.kt`, `PlaylistEditDialog.kt`, `PhoneEdit.kt`, `Profiles.kt`, `RemoteUi.kt`, `ThemeCard.kt`, `DesignPreview.kt`, `Donate.kt`, `UpdateCard.kt`, `UpdatePrompt.kt`, `WhatsNew.kt`, `TlsConsentDialog.kt`, `PlayerButtonPrefs.kt`, `SportSettings.kt`, `MenuEditor.kt`, `HomeLayout.kt`, `DownloadUi.kt`)

What works by touch: the settings page scrolls (one item of the home list, `HomeScreen.kt:1057`); overview cards, tabs (`SettingsTabs.kt:65-88`, 48 dp, tab bar scrolls), `ToggleRow` (tap toggles), `SelectRow` (tap opens `OptionPopup`, which scrolls and closes on a tap outside), chips, swatches, theme cards, step buttons, the PIN pad (tappable 3 x 4 grid, `SettingsHub.kt:508-555`; used for parental PIN, profile lock and Boomer), Back on sub pages (`SettingsHub.kt:201`, plus a back arrow). There is no slider.

| ID | Where | Point | Severity | Finding | Proposed fix (touch only) |
|---|---|---|---|---|---|
| P1 | `SettingsHub.kt:1141-1143`, `FitCalibration.kt:45-56` | 1, 11 | major | "Adjust screen" (edge calibration) changes the margin only with the arrow keys and saves with OK; no button on screen. It is a TV overscan tool. | Touch: hide the entry (a phone has no overscan). Alternative: four +/- buttons and "Done". Recommendation: hide. |
| P2 | `RemoteUi.kt:61-87` | 3 | major | Phone search / phone remote card: about 620 app dp high with a 280 dp QR, no scroll; "Close" can be below the screen. The card asks to scan with the phone camera, which the same phone cannot do. Opened from the sidebar (`Sidebar.kt:334`, see H2). | Touch: hide the sidebar entry (H2); the card itself gets `verticalScroll` for tablets. |
| P3 | `SettingsHub.kt:673, 1646, 1667, 1670, 2209`, `SettingsExtra.kt:116-119` | 1 | major | Hints send the user to long OK / Menu (start channel, channel menu, choose TV guide, favourites, private category, channel lists). These actions are key-only today (G3, L1, L2). | Fixed by G3/L1/L2; touch wording of the hints (new texts in a `Dict*` file). |
| P4 | `SettingsHub.kt:787-791, 846-859, 1747-1751`, `SettingsExtra.kt:76-79, 136-139`, `DownloadUi.kt:347-368`, `UpdateCard.kt:82-92` | 3 | major | Rows of two to four long pills without scroll or wrap (backup "Save backup with playlists …", "Save backup as …", "Load backup from file …"; reset pills; playlist actions; download row with a fixed 420 dp title). The last pill is cut off in the settings column. | Touch: `FlowRow` (wraps) for these rows; download title `weight(1f)` instead of 420 dp. |
| P5 | `SettingsHub.kt:1009-1028, 1038-1128, 1336-1340`, `ViewSettings.kt:94-96`, `ThemeCard.kt:45-48`, `DesignPreview.kt:161` | 2 | minor | Design, view and subtitle choices show their preview or "what changes" on focus; on touch a tap applies at once (undo by another tap). The preview text says "OK applies". | Accept (a tap applies and the preview shows the result); touch wording only. |
| P6 | `ViewLive.kt:68, 101, 118, 134` | 5 | major | Live view panel chips, segments, "Done" and +/- are 32 dp (about 23 real dp). | G1 on touch. |
| P7 | `Dropdown.kt:206-226` (StepButton 38 dp), `Dropdown.kt:184` (OptionRow about 44 dp) | 5 | major | Below 48 real dp after the 0.72 scale. | G1. |
| P8 | `SettingsHub.kt:1087, 1651, 1870, 1951-2029, 2200`, `NetSettings.kt:33`, `DriveUi.kt:85`, `PlaylistEditDialog.kt:103-120` | 7 | minor | Text fields in the middle or at the end of long pages (API keys, XMLTV address, DNS, update address, colour hex, playlist edit). **Unverified** whether the keyboard covers them (see G7). | G7 after the device check. |
| P9 | `UpdatePrompt.kt:42-67` | 3 | minor | Release notes have no length limit and no scroll; long notes push the buttons down. The highlights are limited to 300 characters (CLAUDE.md 18), so in practice short. | Touch: `verticalScroll` on the notes. |
| P10 | `WhatsNew.kt:211-219` | 1 | minor | Up/Down scroll the notes; touch drag works (`verticalScroll` line 204). Hint names the keys. | Touch wording only. |
| P11 | `Donate.kt:29-33` | 1 | minor | PayPal and Ko-fi links are plain text with a QR; on a phone the link cannot be opened by tap. | **Decision needed:** tap opens the link in the browser on touch (SECURITY: an existing, fixed link, no new link). |
| P12 | `PhoneEdit.kt:83-98`, `VpnSettings.kt:114-134`, `TransferUi.kt` | 1 | minor | Pages built for "send from your phone" (QR plus address) also show on a phone; they work as a target for another device, the address is not tappable. | none (still useful as a target). |
| P13 | `SettingsHub.kt:708-726` | 1 | minor | Colour key settings mean nothing without a remote. | Touch: hide the section. |
| P14 | `MenuEditor.kt:46-63`, `HomeLayout.kt:157-222` | 3 | minor | Menu editor and Home layout: list next to a fixed 300-320 dp preview; each row has three pills (about 360 dp) next to the title, the title can collapse. Moving works by tap ("Up" / "Down" pills are already there on mobile, `HomeLayout.kt:217-220`). | Touch: hide the preview on phones. |
| P15 | `SettingsHub.kt:1275` | 3 | minor | Diagnostics log box 380 dp high (scrolls inside). | Touch: `heightIn(max = 300.dp)`. |
| P16 | `PlaylistEditDialog.kt:93-95`, `TlsConsentDialog.kt:32`, `EpgPicker.kt:67`, `DownloadUi.kt:188` | 3 | minor | Dialogs 720-760 dp wide; the app width on a phone is about 1110 app dp, so they fit in landscape. | none |
| P17 | `Profiles.kt:203` | 8 | ok | Profile picker at start has no Back handling of its own (the app closes, expected); in Home the caller handles Back. | none |

## 7. Sports (`SportHub.kt`, `SportTab.kt`, `SportLeague.kt`, `SportMatch.kt`, `SportTable.kt`, `SportUi.kt`, `SportWatch.kt`, `SportAlerts.kt`, `Visuals.kt`, `Billboard.kt`, `AppToast.kt`, `MetaBadge.kt`, `Brand.kt`)

What works by touch: hub tabs (`TopTab`, tap), every hub page (full-screen dialog with Back and a "Back" pill, `SportUi.kt:142-153`), long press to fix a game's channel (`combinedClickable`, `SportTab.kt:414`, `SportUi.kt:233`), all lists scroll.

| ID | Where | Point | Severity | Finding | Proposed fix (touch only) |
|---|---|---|---|---|---|
| T1 | `SportAlerts.kt:212-225`, `MainActivity.kt:96-100` | 1 | major | A goal or kick-off alert jumps to the game only with OK; the card has no tap handler and says "OK: to the game". Gone after 9 s. | Touch: the card is `clickable` and calls `SportAlerts.jump()`; touch label "Tap: to the game" (new text). |
| T2 | `Dropdown.kt:55` (`FilterPill`, `dpx(42)`), used for "Back" (`SportUi.kt:153`), page tabs, date steppers, section pills | 5 | major | About 20 real dp high: the only visible way back from a hub page is hard to hit. | G1 (`FilterPill` at `touchMin()`). |
| T3 | `SportMatch.kt:279-313` | 3 | major | Match page action row with up to nine buttons ("Watch live", channel, both teams, league, score overlay, alerts on/off, two team mutes) without scroll; the last ones are cut off. | Touch: `horizontalScroll` (or `FlowRow`). |
| T4 | `SportLeague.kt:845-854` | 3 | major | News dialog: image, headline and body without scroll; a long text pushes "Close" off the screen (Back still works). | `verticalScroll` on the text column. |
| T5 | `SportUi.kt:234`, `SportTab.kt:385, 545`, `SportWatch.kt:200`, `SportTable.kt:137` | 5 | major | Rows (`FRow`) about 30 app dp, table close button about 25 app dp: below 48 real dp. | G1 in `FRow` and the close button. |
| T6 | `SportMatch.kt:277-278, 366-374` | 3 | minor | Match header, actions and tabs do not scroll and leave little room for the list on a phone; per-period score columns (baseball) can be squeezed. | Touch: header inside the list (scrolls away). |
| T7 | `SportLeague.kt:786-797` | 3 | minor | Player page left column has no scroll (about 250 app dp, fits). | none |
| T8 | `SportTab.kt:308`, `SportLeague.kt:697-807`, `SportMatch.kt:364-467`, `SportUi.kt:221` | 3 | minor | Info rows and calendar cards look tappable but do nothing (also on TV). | none |
| T9 | `SportHub.kt` (no `BackHandler`) | 8 | minor | Back on the hub falls to the Home handler (focus to the sidebar, see G5). | G5. |

## 8. Simple mode (Boomer) and downloads (`Boomer.kt`, `DownloadUi.kt`)

| ID | Where | Point | Severity | Finding | Proposed fix (touch only) |
|---|---|---|---|---|---|
| B1 | `Boomer.kt:296-312` | 1 | ok | Leaving simple mode: holding Back for 10 s (key) or a long press on the title (`detectTapGestures`, line 312), then the tappable PIN pad. | none |
| B2 | `Boomer.kt:354` | 3 | minor | The PIN overlay box has a background but takes no taps; a tap next to the pad reaches the tiles below and can start a channel. | Touch: the overlay consumes taps. |
| B3 | `Boomer.kt:480-488, 514-529` | 3 | minor | Settings rows of simple mode: label plus pills without scroll; a fixed 560 design px preview next to the chips. | Touch: `FlowRow`, preview hidden on phones. |
| B4 | `DownloadUi.kt:306-332` | 8 | minor | Opened series inside Downloads: Back leaves the tab instead of closing the series; a visible "Back" pill exists. | `BackHandler` for the open series (also correct on TV; needs the TV check). |
| B5 | `DownloadUi.kt:347-368` | 3 | major | See P4. | P4 |

<!-- SECTIONS FOLLOW -->
