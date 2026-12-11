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

<!-- SECTIONS FOLLOW -->
