# IPVIO Stream design rules

Status: **decided; stage A implemented** (T-112 rules, T-113 stage A, December 2026). The maintainer picked every rule below element by element from visual drafts. The "Today in code" columns describe the code before T-113; section 8 lists what T-113 already moved. The rest follows in later tasks, step by step. Each step has a visible effect on users, so each needs its own approved plan (CLAUDE.md section 6).

This file is the single source for how the UI looks. The skill `/ui-system` (`.claude/skills/ui-system/SKILL.md`) applies it, and `.claude/scripts/ui-check.sh` stops new hard-coded values from slipping in.

## 1. Character

IPVIO looks like a calm cinema remote, not a generic app template:

- Content first. Posters and pictures carry the colour; the chrome stays dark and quiet.
- Focus is **white with dark text** unless the user picks another look (accent colour, outline only); pictures get a white frame (section 3).
- Fast and plain motion: small scale-up, no bounce, no glow, no shadows on focus.
- Few shapes: small radius (6 dp) for pictures, full pills for anything you press, outlines for marks.
- Lines rather than filled boxes for secondary things (icons, marks, input fields, the guide).

What we avoid (the "generic AI app look"): coloured glows, big soft shadows, gradients on buttons, a gradient on every surface, many different corner radii, emoji icons, bouncy motion.

## 2. Tokens

The tokens live in `object DS` in `Ui.kt` and in `Look.kt`. New UI code uses the tokens, never raw numbers or `Color(0x…)`. Where a token is missing, add it to `DS` first.

### 2.1 Colours

| Token | Decided | Today in code |
|---|---|---|
| Background (default theme for new installs) | Deep blue `#070B14` | IPVIO Navy `#0B0F19` |
| Accent | Brand green `#4ADE80`, highlight `#86EFAC` (unchanged, user-selectable themes stay) | same |
| Brand gradient (logo only) | `#4ADE80` → `#2DD4BF` | green → blue in the 3D logo |
| Focus fill | White `#FFFFFF`, ink `#0B0F19` | `DS.FocusFill`, `DS.FocusInk` (same) |
| Error | `#FF4D4F` | `DS.Danger` `#FF6B6B` |
| Warning | `#FFB020` | `DS.Gold` `#FFD166` |
| Success | `#22C55E` | accent green |
| Surfaces | White overlays `DS.Overlay1`–`Overlay4`, `DS.Hairline` | same |

- Status colours are the same in every colour theme.
- Accent marks (T-215): icons, progress lines, stripes, dots and selected borders in the accent, and their faint tints, use `AccentMark`: colour 1 where it reaches 3:1 against the page background, otherwise colour 2 (`ThemeMath.markRgb`). Fills behind text (buttons, checked boxes) stay colour 1 with `OnAccent` text. The IPVIO green always reaches 3:1, so the default look does not change.
- Existing users keep the background they picked. Only the default for new installs changes (stored choice is user data, CLAUDE.md section 5).

### 2.2 Type

| Use | Decided | Today in code |
|---|---|---|
| Font pair | **Manrope** for titles and headings, **Inter** for everything else | Outfit + Inter |
| Page title (detail pages) | Manrope 44 bold | Inter 40 bold |
| Section header (above rows) | Manrope 26 bold, no mark on the left, item count on the right | Inter 22 bold, accent bar on the left |
| Body text (descriptions) | Inter 18 light, white | Inter 16 |
| Small text (meta, hints, times) | 15 sp semibold | mostly 13 sp grey |
| Technical values (player info) | monospace digits (tabular figures), compact | – |

- Manrope is not in `res/font` yet. Adding the font files is part of the font implementation task (a new asset, no new dependency).
- Every place where a draft said "Outfit" now means Manrope.

### 2.3 Corner radius

| Token | Value | Used for |
|---|---|---|
| `RadiusCard` | 6 dp | posters, live tiles, episode pictures, popups, settings tiles, notices |
| `RadiusField` | 12 dp | input fields, sidebar items |
| `RadiusPill` | full (50 %) | buttons, tabs, filter pills, toasts, small pills |
| `RadiusBadge` | 6 dp | badges (LIVE, 4K, NEW, ARCHIVE, DEMO) |

Today `DS` has 8, 12, 16, 20 and 24 dp, and the code also uses 2, 4, 5, 6, 10 and 14 dp directly. The new scale replaces them.

### 2.4 Spacing and density

- Density: **compact**. Gap between cards in a row: 12 dp.
- Page margins stay as today: `DS.PageX` 48 dp, `DS.PageY` 28 dp (TV-safe area).
- Sizes are given in design units and scaled with `dpx()` / `spx()` (`DesignK.kt`), as today.

### 2.5 Lines

- Border at rest: 1 dp hairline (`DS.Hairline`).
- Focus border on pictures: 4 dp white.
- Icons: line icons, 2 dp stroke, round ends.

### 2.6 Styles

Decided with issue #300 (T-212), extended with T-430 (feedback after the first device test: more styles that look clearly different). A style is a named set of **existing settings** plus treatments only the style carries: corner shape, header search as a magnifier, flat (no motion, no key edge) and the quick tile tone. Focus, type, components, status colours and the player layout are the same in every style; the corners of `DS.Radius*` follow the style, so 6 dp / 9 dp elsewhere in this file mean the IPVIO style.

| Style | Background | Menu | Start page | Banner changes | Trailer | Card picture | When highlighted | Card size | Corners card / key (dp) | Header search |
|---|---|---|---|---|---|---|---|---|---|---|
| IPVIO (default) | Deep blue | left, icons | Big preview | 9 s | on | Cover | Info on the poster | Normal | 6 / 9 | field |
| Minimal | Graphite | left, icons | Classic | never | off | Cover | Info on the poster | Normal | 2 / 3 | magnifier |
| Modern dark | OLED black | top | Big preview | 9 s | on | Still image | Wide scene image | Normal | 12 / 14 | field |
| Cinema | Embers | left, icons | Big preview | 15 s | on | Still image | Wide scene image | Large | 4 / 24 | magnifier |
| Compact | Ice box | top | Classic | 6 s | off | Cover | Info on the poster | Small | 3 / 5 | magnifier |
| Soft | Vampire | left, with text | Big preview | 9 s | on | Cover | Info on the poster | Normal | 18 / 24 | field |
| Weak device (flat, motion off) | OLED black | left, icons | Classic | never | off | Cover | Info on the poster | Large | 0 / 0 | field |

Quick tiles use their own hues in IPVIO, Compact and Soft; the others are neutral.

Rules:

- A style never changes the colour theme (accent). The accent stays the user's choice in every style.
- Picked on Settings > "Design and color" > "Style" (the first tab). Marking a style shows it in the preview without storing it and lists what will change; OK applies it, Back drops it. Every setting can still be changed by hand afterwards.
- Stored as `look_style` in `ipvio_settings` (per profile). A missing value means IPVIO, so an install that never picks a style keeps its look. Start page, banner, trailer and card settings (also card size) live in `ipvio_general` and apply to all profiles; the style tab says so when there is more than one profile.
- New styles are appended at the end of `StyleLogic.STYLES` (the stored value is the position). A new style or a new treatment needs an approved plan.
- Treatments use existing tokens only: `DS.TileNeutral` is `Tok.Card` to `Look.bg` with the icon in `Look.accent2`. The kicker has no bar in any style (4.3, T-213).
- In code: `StyleLogic.kt` (the table above), `AppSettings.applyStyle` / `styleValues` (`Store.kt`), `Look.style`, `DS.tileTone` (`Ui.kt`).

## 3. Focus and motion

**Key look (redesign, T-385 to T-395).** Every page, window and menu on TV, phone and tablet has it; there is no switch and no second look any more. It is the maintainer's newer choice and replaces the white focus of the older sections below: the focused element takes the focus look the user chose (T-397, below; default white with dark text; with "Accent colour" or "Outline only" the main action keeps the accent and gets a white ring); keys have 9 dp corners (`DS.RadiusKey`) and a darker lower edge; the focused element may have a shadow (`Modifier.keyClip`, off with "Motion: Off" and "Weak device"). Pictures keep the white frame. Secondary buttons show only the icon, the label appears below on focus.

Parts of the key look (all in `KeyLook.kt` unless named). A new page gets it by using these parts.

| Part | Rule | Code |
|---|---|---|
| Buttons, chips, filters | solid `Surf2` with the darker edge (title buttons black, see "Button colours" below); chosen = accent line and accent text; main action = accent | `keyButtonColors`, `FilterPill`, `FilterTile`, `PillButton`, `SmallPill`, `FocusButton` |
| Tiles and rows that are a surface | solid `Surf`, no line, focus fills the whole surface | `keySurface`, `Modifier.keyClip`, `Modifier.focusOutline` |
| No glass (T-398) | every surface is opaque; no translucent capsule or pill anywhere | |
| Header icons | one solid container (`Surf2`, 9 dp, lower edge) with reload, notifications, profile and, last, quick settings | `HeaderBar`, `QuickSettings(grouped = true)` |
| Title lists (T-474) | the quick settings button is the last element of the filter row. Detail pages: "Play", then the black title buttons together, then the blue ones | `BrowseScreen.kt`, `DetailButtonLogic` |
| Tabs in the header, "Show all" | each a solid key of its own; "Show all" small and calm | `Modifier.solidKey` |
| Clock | plain text without a container, with a shade behind the letters (`DS.TextShade`) | `ClockPill` |
| Menu (sidebar) | no logo; on TV only as wide as the icon and its focus fill | `TouchLayoutLogic.RAIL_TV`, `SidebarWidthLogic` |
| Menu entries | the group sits in the middle of the screen (top bar: centred), phone search at the bottom | `SidebarFitLogic.topSpace` |
| Reload of a list | a 3 dp line at the top of every page; a share only when the size is known | `ReloadLine` |
| Categories | plain text; chosen = accent and bold | `keyCategoryInk` |
| Progress of a running show | 5 dp bar with a track; on the focus dark (white look) or white (accent look) | `KeyProgress` |
| Marks on pictures | light label with dark ink, LIVE red, warning amber; without a surface the mark stays an outline | `Badge`, `KeySign` (`Components.kt`) |
| Channel rows (T-399) | fixed height, logo to the left edge. Line 1 = the channel name alone; line 2 = running show and time; normal and large add the next show; marks and icons at the end of the last line; progress = 3 dp line along the bottom edge. Small is the default | `ChannelRowLogic`, `ChannelRowLines` (`LiveTab.kt`), `Modifier.edgeProgress` (`KeyLook.kt`) |
| Menus | almost black with a hairline | `OptionPopup` |
| Quick settings (T-387) | one button (`QuickSettings`), always last in the header, name below on focus; one solid panel at the right edge (`QuickPanel`), 35 percent dim, no motion; only existing settings of the page behind, at most 7 rows, the last row opens the settings page. A page passes a list of `QuickEntry` (`Switch`, `Choice`, `Menu`); which rows show is decided in `QuickPanelLogic` with a test | `QuickPanel.kt`, `QuickPages.kt`, `QuickPanelLogic.kt` |
| Filter windows (T-400; only the year since T-474, rating is a `DropdownTile` list) | a window with the number of matching titles at the top, keys for the usual choices (chosen = accent line), a value changed with Left and Right where a range is needed, "Reset" for this filter and "Done". Every choice acts at once | `FilterWindows.kt`, `FilterRangeLogic.kt` |
| Search button that opens a field (T-400) | button and field have one size, icon and text in the same place; nothing moves when it opens | `CategoriesScreen.kt` |
| Card sizes (T-400) | three clearly different numbers per row for every card type, from one table | `CardSizeLogic.kt` |
| Settings pages (T-388) | solid `Surf` rows without a line, value in the accent colour, focus fills the row; chosen chip and tab = accent line or underline and accent text; groups on a solid surface | `ToggleRow`, `SelectRow`, `ChoiceChip`, `SettingsTabBar`, `ListButton`, `Modifier.settingsPanel` |
| Customize Sports Hub (T-404) | the same studio: rail with the tabs and overview parts as pick-up rows with an eye, preview = the real hub with invented games and no requests; the marked row's tab or part has the ring of the start page editor | `SportCustomize.kt` |
| Settings density (T-440) | only the settings sub pages are dense: their shared rows, chips, tabs, buttons and fields read `LocalDenseSettings` and take the measures from `SettingsDensityLogic`; a new settings part uses the shared components and gets them by itself. Touch targets stay at 48 dp, no text below 15 sp. Overview tiles: icon and name on one line, the description below over the full width, never cut off; all tiles have one height (T-475) | `SettingsDensity.kt`, `SettingsDensityLogic.kt`, `SettingsHub.kt` |
| Settings boxes (T-475) | a text always belongs to a surface: a switch or selection carries it inside its own row (`desc`, `more`, `help`), chips, buttons, fields and lists share a `SettingBox` with their text; a text for a whole group stands directly under the heading. Never a `Hint` loose below a control. Actions that are not settings pages of a group (Reset all, Donate, About) are small buttons, not tiles | `SettingBox.kt`, `SettingsHub.kt` |
| Appearance studio (T-388) | settings that change the look sit in a rail of 380 app dp at the end; the real app is drawn smaller next to it and never covered; the explanation of the marked row stands below it. Row = title above, value below; Left and Right step the value, OK opens the list; colours are a list one level deeper with a trial while highlighted; every change goes through `StudioState.change`, so Undo knows it. A new look setting gets a row with a `Spot` (where it is seen), never its own preview picture | `AppearanceStudio.kt`, `StudioRows.kt`, `StudioPages.kt`, `StudioLogic.kt` |
| Simple mode (T-389) | own scale for three metres: text 22 to 40 sp, two or three tiles per row, buttons at least 68 dp; **every button shows icon and text**; focus = the chosen focus look plus a 5 dp white frame, no motion on any device; sizes from `BoomerLogic.grid` only; one question per screen, the safe answer has the focus | `BoomerButton`, `BoomerTile` (`Boomer.kt`), `BoomerExit.kt`, `BoomerLogic.kt` |
| Sports Hub (T-390, sizes T-403) | every element is a `HubKey` (surface, focus, press, menu, on TV and touch); texts inside read their ink from `hubHi`, `hubLow`, `hubMark`. Dense: eight tabs in one row (`HubTab`, 14.5 sp), lists of games and channels in two columns (`hubCells`, `hubColumns`), one compact game cell `HubGameCell` (names 14 sp, second line 12 sp), keys 30 dp on TV (`touchHeight` on touch), section headings 16 sp. Nothing in the hub goes below 11.5 sp. One sport filter for all tabs, several sports at once (`HubFilterButton`; `HubSportChips` where every sport is a key). Every number that changes or stands in a column is a `HubNum`. A game names its channel, not a count; only where one line stands for several channels (Channels tab, calendar; T-473) it names their number and OK offers them (`ChannelChoiceDialog`). Every state is a `HubEmpty` (what, why, next step) or a `HubNotice` above usable content | `SportBar.kt`, `SportUi.kt`, `SportStateLogic.kt` |
| Windows and menus (T-391) | every window goes through `AppDialog`, every menu through `AppPopup` (display size, text size, mirrored, key look); almost black with a hairline, 14 dp corners (menu 9 dp), no shadow, no blur; content in `WindowCard` with `WindowTitle`, `WindowText`, `WindowButtons`; the cursor starts on `rememberStartFocus`. A question that removes something is an `AskDialog`: harmless answer first and with the cursor, the other one red, both with text | `AppWindow.kt`, `PopupLogic.kt` |
| Number pad and keyboard (T-391) | solid keys like a remote; special keys (delete, cancel, layer) darker with a hairline; never mirrored for numbers | `InputKey`, `NumberKeys`, `PinPad` (`KeyPad.kt`) |
| Loading (T-391, T-397) | only while a playlist is added: `KeyLoader`, four keys. Everywhere else `LoadingCircle` / `LoadingLine` (a small turning circle, shown after 350 ms, player 500 ms); both stand still with motion off and on a weak device; a bar only when the size is known. In the player on a solid plate (`PlayerLoading`), with one word where the keys stand still | `LoadKeys.kt`, `LoadKeysLogic.kt` |
| TV guide (T-391) | solid fields without a line; running = tinted, past = darker, focus = accent fill with a line; colours from one `GuideInk` per guide | `PlayerGuide.kt` |
| Icon key in a header (T-391) | `HeaderKey`: icon, name below on focus, next to the icon on touch | `QuickPanel.kt` |
| Setup pages (T-392) | same layout and look on TV and touch: `Modifier.setupPage` (plain colour on a weak device), `aboveKeyboard` on touch. A way to go on is a `WayRow`: icon, name, one line that says who needs it; exactly one is the main action. An error is a `ProblemBox` above the form: message, next step, buttons that do it (cursor on the first). A choice of many things uses `CheckTile`: check box (all, some, none), chosen = accent line, no animation | `AddPlaylistParts.kt`, `LoadingOverlay.kt`, `ImportFlowLogic.kt` |
| Player (T-393, T-420) | All player keys are round, black with a fine edge, icon only, the name below on focus (`PDiscButton`), on touch a short name below. Live TV: at the left, channel and programme at the top left. Films and series (T-450, T-471): smaller keys (34 dp, Play / Pause 42 dp, `compact`), transport keys centred, the rest at the right of the same line (`PFilmKeys`), one menu level. Play / Pause = the one accent key; on = icon in the accent colour. Text on the picture only on the dimming that belongs to it (`playerHead`, `playerFoot`), everything else on `playerSurface` (solid, hairline). Menu row `PPanelRow`: setting = solid row with the value in the accent colour or a switch, entry of a list = no surface. No blur, no glow | `PlayerControls.kt`, `PlayerOverlays.kt`, `PlayerTheme.kt`, `PlayerMenuLogic.kt` |
| Input field | sunken (`KeyWell`) on a page, `Surf` in a window; a fine line at rest (`DS.FieldEdge`, T-460: on "OLED black" the fill alone is invisible), also on a button that opens a field; white ring on focus | `Field` (`Ui.kt`), `FieldLogic.kt` |
| Short message | light label with dark ink at the bottom | `AppToast.kt` |
| Phone and tablet (T-394) | the same parts; the only question left is text or icon: `DetailTouchLogic.iconOnly` (a name on focus needs a cursor, so touch keeps the text). Pressed look = `KeyPress`, given to every `clickable` by `App()` | `KeyPress.kt`, `DetailTouchLogic.kt` |
| Right-to-left (T-396) | a horizontal shade behind text is a `sideGradient`, never `Brush.horizontalGradient`; `AppIcon` mirrors arrows by itself; a zero-size label is placed with `layoutDirection`, because `placeRelative` does not mirror there | `KeyLook.kt`, `AppIcons.kt` |
| Empty page (T-396) | a page of the menu without content shows `EmptyState` (dashed posters, title, reason, next step) in the middle; an empty part of a page that goes on below shows `HubEmpty` at the start | `Visuals.kt`, `SportUi.kt` |
| Very dark own colour (T-396) | `Accent1` is lifted until it stands out from the page (`ThemeMath.visibleFillRgb`); built-in themes never change | `Look.kt` |
| Weak device | plain strip under captions, no dimmed neighbours, no page pictures | `captionShade`, `dimsRow` |
| Buttons of a series (T-402) | one line that never wraps and scrolls sideways when it does not fit; no "more" button; one "Download" with a small menu | `KeyRow`, `KeyRowLogic`, `SeriesDownloadButton` |
| Growing row (T-402, T-474) | only the focused episode is big, at once and without animation or zoom; small while Up or Down is held. The list stands still around the cursor (second place) | `EpisodeNavLogic` |
| Key hint (T-402) | one short line of small text in the top right corner of the series page, TV only, not a button | `KeyHint` |

**Button colours (T-401, the maintainer's rule).** A button's colour says what it acts on. Every screen uses these roles (`KeyRole`, `keyRest` in `KeyLook.kt`); no screen picks a button colour of its own.

| Role | Colour at rest | Which buttons | Code |
|---|---|---|---|
| Main | accent | the one main action: Play, Resume, Watch now | `KeyRole.MAIN` (`HeroButton(primary = true)`) |
| Title | black (`DS.KeyBlack`) with a fine light edge (`DS.KeyBlackLine`), so it reads as a button on dark and bright pictures | everything about the title itself: My list, Favorite, Trailer, Stop / Resume trailer, Watched | `KeyRole.TITLE` (`HeroButton(title = true)`) |
| Action | the theme's key colour `Surf2` (blue in the standard design) | every other button, also the entries of the Trailer menu (`OptionPopup(rest = Surf2)`) | `KeyRole.ACTION` |

A switched-on button (in My list, favorite, watched, reminder set) keeps its colour and gets an accent icon and edge. Focus is the chosen focus look for all roles.

**Trailer view (T-401).** While a trailer is on the screen only two buttons are left, at the bottom start: "Play" (main) and "Stop trailer" (title): `TrailerControls` (`TrailerView.kt`), keys in `TrailerViewLogic`. Trailers are played by `TrailerPreview` under the page only; a WebView inside Compose or in a window stays black on TV devices.

**The three focus looks (T-397, `look_focus`, `FocusLogic`).** White is the default; "Accent colour" is the deep accent fill with light text; "Outline only" keeps the surface and draws a 3 dp white ring. A new focusable element needs three things:

1. fill: `focusFill(focused, rest)` (never a colour of its own), then `focusOutline(focused, shape)`;
2. content inside `FocusInkScope(focused)`: on white, `Text`, `AppIcon`, `PlayerIcon`, `MenuIcon`, `FilterIcon` and `KeyProgress` turn their colour into a readable dark one by themselves. Do not choose dark colours per screen;
3. surfaces with their own fill inside it (a label, a chip) get `FocusInkScope(false)`, faint surfaces `focusTint`, channel logos `LogoPlate`. Windows and menus start without the scope.

These rules apply to every focusable element.

| Rule | Decided | Today in code |
|---|---|---|
| Focus colour | The user's choice "Focus" (below) for everything that is a surface; white frame or ring for pictures and input fields | the same |
| Focus on buttons, rows, tabs | `focusFill` + `focusOutline` + `FocusInkScope`, or the ready colours of `focusColors` and `keyButtonColors` | the same |
| Focus on pictures (poster, live tile, episode) | 4 dp white border | 3 dp highlight border + shadow |
| Focus on input fields | White ring with a small gap around the field | highlight border |
| Scale | 1.04 | 1.07 |
| Zoom and the focus node | The zoom of a focusable element is drawn inside its focus node: the D-pad search and touch use the real size, the zoom is only drawn | T-229: `Modifier.focusZoom { s }` (`FocusZoom.kt`) in place of `graphicsLayer { scaleX = s; scaleY = s }`; `.claude/scripts/focus-check.py` reports a `graphicsLayer` zoom before `clickable` / `focusable`; open: player buttons |
| Duration | 160 ms, ease out, **no overshoot** | 200 ms |
| Shadow / glow | none | dark shadow (glow removed in round 14) |
| Screen change | hard cut, no animation | short settle (T-093) |

## 4. Components

"Accent" means the user's accent colour from `Look.kt`.

### 4.1 Buttons and controls

| Component | Rest | Focus |
|---|---|---|
| Main action (e.g. "Play") | solid key in the accent colour, 9 dp, icon and text | keeps the accent, white ring |
| Other buttons (Trailer, My list, small buttons) | solid key `Surf2`, icon only on TV, icon and text on touch | the focus look, name below |
| Tabs in the header | text and icon, each a solid key | the focus look |
| Header icons | icon in the solid container, no surface of its own | the focus look |
| Setting rows (switch, selection) | solid `Surf`, 9 dp, value in the accent colour | the focus look |
| Input field | sunken (`KeyWell`) on a page, `Surf` in a window; a fine line at rest (`DS.FieldEdge`, T-460: on "OLED black" the fill alone is invisible), also on a button that opens a field; white ring on focus | `Field` (`Ui.kt`), `FieldLogic.kt` |
| Dangerous action (delete, reset) | red text | the focus look |
| Multiple choice | eye icon or check box | the focus look |
| Colour choice (swatches) | round swatch, the app shows the colour | white ring |
| PIN entry | dots plus a number pad of keys | deep accent fill on the key |
| Filter | keys that open a menu ("Genre: Thriller"); active = accent line and text | the focus look |

### 4.2 Cards and rows

| Component | Decided |
|---|---|
| Poster card | 6 dp, 2:3, **no title under the poster** (the title shows in the banner above the row) |
| Continue watching | poster 2:3 like every other row (as today) |
| Live tile | 9 dp, solid; focus fills the tile; progress of the current show |
| Progress | 3 dp hairline at the bottom edge of a picture; 5 dp bar with a track on a surface (`KeyProgress`) |
| Marks on posters | icons only, in a small dark circle |
| New episodes | outline badge "NEW" in accent |
| Locked content | blurred picture with a lock |
| Now playing | pulsing dot plus "Live" |
| Episodes | row with picture, text and progress |
| Seasons | round numbers only |
| Cast | a tile with the round photo at the start, name and role next to it; all tiles equally high (T-402) |
| Rating | inside the meta text, with a divider (no badge); IMDb as text "IMDb 7.4" (T-214) |
| Badges | light label with dark ink on pictures (`KeySign`), outline without a surface |
| Edge of a row with more content | small arrow at the edge |

### 4.3 Text blocks

| Component | Decided |
|---|---|
| Kicker (small label above banner and detail titles: kind, New, quality) | text only, in colour 2 (`Accent2`), no bar in front (T-213) |
| Meta line under a title | text with dividers ("2019 \| 2 h 4 min \| 16+"), the year in accent |
| Rating row on the detail page | IMDb, Rotten Tomatoes and the optional MDBList ratings in one row, all as text with their English brand labels (T-240); no brand logos |
| Section header | see 2.2 |
| Settings groups | heading plus one line of explanation |
| Key hints | grey text at the bottom with dividers |
| Notice | accent stripe on the left, no surface |
| Steps | numbers joined by a line (1 — 2 — 3) |

### 4.4 Overlays

| Component | Decided |
|---|---|
| Dialog | opaque, 22 dp, centred |
| Popup (dropdown) | 6 dp, no border |
| Toast | opaque pill at the bottom |
| Update prompt | dialog (opaque, centred, with the news) |
| Sports alert | opaque pill at the bottom, like a toast |
| Sports match | opaque pill, one line |

### 4.5 States

| State | Decided |
|---|---|
| Loading | spinner only, in accent |
| Loading screen at start | logo with counters (channels, movies, series counting up) |
| Empty | ghost posters (dashed outlines) |
| Error | large text on the left, error code in grey |
| Downloads | ring that fills |

### 4.6 Screens

| Screen | Decided |
|---|---|
| Page background | vignette (edges slightly darker) on the theme colour |
| Home banner (billboard) | fade from the bottom, plus a reading shade from the left in the theme background behind title, meta line and description (T-220, maintainer 10 Dec 2026: text was hard to read on bright pictures); the right part of the picture stays free |
| Sidebar | as today (12 dp, white focus) |
| Settings overview | tile grid, 6 dp tiles with icon |
| Search | own keyboard on the left, results on the right |
| Category list | plain list with counts on the right |
| Profiles | big circles with initial, name below |
| Phone pairing | QR code on the left, steps on the right |
| Sports table | striped rows |
| Multi view | names in a bar under each picture |
| Simple mode | big channel numbers, name below |
| TV guide | lines only, no blocks |
| Archive in the guide | outline badge "ARCHIVE" |
| Demo hint | outline badge "DEMO" in a corner |
| Picture size calibration | corners only |
| Phone pages | follow the phone's light or dark setting |

### 4.7 Player

The player is a protected area (CLAUDE.md section 5). These are design targets only; each needs an approved plan.

| Part | Decided |
|---|---|
| Controls | bar at the bottom on a dimming of its own, solid keys (T-393, before: free icons) |
| Seek bar | thin bar with a preview picture above the knob |
| Channel info when zapping | as today: dark overlay with gradient |
| Next episode | opaque card at the bottom right, picture and countdown, OK starts at once |
| Technical info | compact, monospace digits |
| Subtitle search | grouped by language |

### 4.8 Touch (tablet and phone, T-224a)

On tablet and phone nothing is focused and the remote is missing, so two rules apply. TV layouts and keys never change:
every helper below returns the TV value on TV.

**Size.** Every tappable control is at least 48 *real* dp on touch. `App()` scales the density by `ThemeMath.uiFactor`
(phone in landscape: 0.72), so 48 app dp would be only about 35 real dp. Use these helpers (`Ui.kt`), never `48.dp`:

| Helper | Use |
|---|---|
| `touchMin(): Dp` | 48 real dp in app dp (`SizeClassLogic.touchMinAppDp`, phone about 67 dp), `0.dp` on TV |
| `touchHeight(h): Dp` | a fixed height that grows to `touchMin()` on touch: `Modifier.height(touchHeight(dpx(42)))` |
| `Modifier.touchTarget()` | `defaultMinSize(touchMin())` for controls sized by padding and text; put it before the padding |
| `isTouch(): Boolean` | tablet or phone |

The shared controls already use them: `PillButton`, `SmallPill` (also `compact`), `FocusButton`, `ListButton`, `HeroButton`,
`DetailPill`, `FilterPill`, `FilterTile`, `ActiveChip`, `OptionRow`, `StepButton`, `TopTab`, the header buttons and tabs,
`SideItem`. The player controls follow too (T-224h: `PDiscButton`, `PSkipPill`, `PSeekBar`). On touch `App()` also sets Compose's
`minimumTouchTargetSize` to the same value, so taps just outside a small target still hit it (**unverified**, device test).

**Look (T-394).** Same shapes, colours and surfaces as on TV, no second set of components. Do not write `if (isTouch())` for a colour or a corner. Differences:

| Topic | Rule | Code |
|---|---|---|
| Buttons | the text stays; icon keys that everybody knows (reload, bell, profile, back) have a spoken name | `KeyButton`, `HeaderKey` |
| Pressed | focus colour at 60 percent behind the content, a light film above it for pictures, no motion; nothing at rest. Comes from `App()`, so a new element needs only `clickable` after its `clip` and background | `KeyPress` |
| Text | design sizes (`spx`) never below 11 real sp; a label designed smaller keeps its design value | `TouchLayoutLogic.textFloor` |
| Icons | at least 18 real dp in a button | `touchIcon`, `touchDp` |
| Sidebar | names below the icons, width follows the longest name | `TouchLayoutLogic.railWidth` |
| Upright | a design pixel is as large as in landscape; where `Design.narrow` is true columns become fewer or stand below each other | `cardCols`, `SidePanes`, `TouchLayoutLogic` |
| Tablet sideways | Sports Hub: list left, page of the game right | `SportTouchLogic.split`, `LocalHubPane` |
| Hints | say "touch and hold" or "tap", never "OK"; hints about Back or arrow keys are left out | `DictT394.kt` |

**Long press.** Long OK and the Menu key have a touch twin: `Modifier.tapOrHold(onLong, onClick)` (`Keys.kt`). Use it in place
of `clickable(onClick)` wherever an element has `favKeys` or `menuKeys`, and pass the same action:

```kotlin
Modifier.favKeys { toggle() }.tapOrHold(onLong = { toggle() }, onClick = open)
```

On touch a long press runs `onLong` (`combinedClickable`); on TV, or with `onLong = null`, it is the plain `clickable`, and the
long OK stays with `favKeys` / `menuKeys`.

## 5. Logo

Chosen mark: **a remote with a round hole and a white play sign**.

- Files: `docs/brand/ipvio-mark.svg` (colour) and `docs/brand/ipvio-mark-mono.svg` (one colour). The SVG is the master; app icons are made from it.
- Shape on a 100 × 100 grid: body 44 × 90, radius 22, centred. Gradient `#4ADE80` → `#2DD4BF`, top left to bottom right.
- Round hole r 14 at (50, 34), with a white play triangle inside. Two key slots 16 × 5.5 at y 57 and 67, and one dot r 3 at y 81. All three are cut out, so the background shows through.
- No other colours or gradients inside the mark.
- Wordmark: "IPVIO" in Manrope bold, white on dark, next to the mark.
- Monochrome (Android themed icon, small sizes): the body in one colour, the play stays a cut-out shape.
- In code since T-129: the chosen mark in `res/drawable/ic_brand_mark.png`, `banner.png`, `ic_logo_fg.png`, `ic_logo_mono.png` and the legacy launcher icons, all rendered by `docs/brand/make_assets.py`. The wordmark is not Manrope (no new font): the banner uses Inter Bold.

## 6. Rules for new code

1. Use `DS` / `Look` tokens and the shared components (`FocusButton`, `PillButton`, `SmallPill`, `Badge`, `PosterCard`, `LiveCard`, `SectionHeader`, `Field`). Do not copy their look into a screen.
2. No new `Color(0x…)` outside `Ui.kt`, `Look.kt` and `Brand.kt`.
3. No new `RoundedCornerShape(n.dp)` with a raw number. Use the radius tokens.
4. Focus comes from the shared parts of the key look (section 3): scale 1.04, 160 ms, no glow. Never an own focus colour.
5. Every new UI text goes through the dictionaries (German key, English column), as today.
6. Run `.claude/scripts/ui-check.sh` before reporting a UI change.

## 7. Implementation order (proposal, each step needs approval)

1. Tokens: add the new radius, colour and type tokens to `DS`; keep the old ones until no code uses them.
2. Focus and motion (scale, duration, white focus on rows and cards).
3. Buttons, tabs, rows, fields, badges.
4. Cards, section headers, meta line, poster without title.
5. Overlays, states, settings screens.
6. Font change to Manrope.
7. Default background for new installs, status colours.
8. Logo and app icons.
9. Player parts (protected area).

## 8. Implementation status

**Branch `ui/redesign` (maintainer decision, 3 Dec 2026):** all redesign work collects on its own integration branch, so `dev` and the playlist database work stay free of UI changes until the redesign is ready.
- `ui/redesign` starts from `dev` and holds T-112 and T-113.
- Every design package: branch from `ui/redesign`, pull request into `ui/redesign` (not into `dev`). CI (`build.yml`) runs on these pull requests.
- Before each package and after every merge into `dev`: merge `origin/dev` into `ui/redesign` (a merge commit, no rebase, no force push). Conflicts then stay small and are solved on the UI side.
- Do not change the files of the open playlist branches (check with `git diff --name-only origin/dev...origin/<branch>`).
- `ui/redesign` goes into `dev` by one pull request when the maintainer says so (after the playlist branches are merged and stage C is done, or earlier as a milestone).
- A separate branch does not remove conflicts, it moves them to the regular merge of `dev` into `ui/redesign`.


**Stage A (T-113, not device tested):** focus scale capped at 1.04 everywhere (also the player buttons), 160 ms, no shadow, no bounce; radius, line and progress tokens in `DS`; buttons, small pills and header tabs as glass with a 1 dp line and white focus; round header buttons without a surface; posters and live tiles 6 dp with a 4 dp white focus frame and a progress hairline; badges as outlines (on pictures with a dark scrim underneath for readability); section headers 26 sp without the accent bar; input fields with a line and a white focus ring; dropdown popups 6 dp without border, white focused row.

**Stage B, package 1 (T-114, Live TV, not device tested):** `LiveTab.kt`, `ViewLive.kt`, `LiveNow.kt` moved to the tokens: white focused rows with dark ink, 22 dp channel rows, outline marks, 3 dp progress line without track, outline LIVE badge, glass reminder card.

**Stage B, package 2 (T-115, home parts, not device tested):** `HomeParts.kt`, `HomeLayout.kt`, `Billboard.kt`: cards with a 4 dp white frame and 6 dp corners, outline LIVE/NOW marks, 3 dp progress line, glass hero buttons, billboard fade from the bottom only, `Kicker` without glow.

**Stage B, package 3 (T-116, Sports Hub, not device tested):** `SportTab.kt`, `SportUi.kt`, `SportTable.kt`, `SportAlerts.kt`: cards with a 4 dp white frame, outline LIVE badge, striped table rows, glass pill alerts at the bottom. List rows (`FRow`) lose the accent frame but are not white yet (row contents set their own colours; later step).

**Stage B, package 4 (T-117, View settings previews; replaced by the Appearance studio in T-388):** `ViewSettings.kt`, `DesignPreview.kt`: the small pictures follow the new look (white focus frame, outline badge, glass pills, bottom-only fade). The real chips and swatches are in `SettingsHub.kt` (locked) and follow in stage C.

**Stage B, package 5 (T-118, simple mode and downloads, not device tested):** `Boomer.kt`, `DownloadUi.kt`: white focused rows, `DS.Success` for chosen items, glass pill for the channel name, dialogs 22 dp. The simple-mode tile highlight stays the user's setting (colour, thickness, 1.06 enlargement). Not done: big channel numbers, download ring.

**Stage B, package 6 (T-119, playlist and import, not device tested):** `AddPlaylistScreen.kt`, `PlaylistEditDialog.kt`, `ListImportUi.kt`: vignette background, notice with an accent stripe, steps joined by a line, 22 dp edit dialog, gold warnings and standard error red. Not done: phone pairing layout with the QR on the left.

**Stage B, package 7a (T-120, dialogs, not device tested):** `UpdatePrompt.kt`, `WhatsNew.kt`, `PhoneEdit.kt`, `RemoteUi.kt`, `LoadingOverlay.kt`, `DriveUi.kt`, `VpnSettings.kt`, `TransferUi.kt`, `LiveSettingsUi.kt`: 22 dp windows with a hairline, white language rows, info boxes on the overlay token, gold warnings, standard error red. Not done: loading screen counters.

**Stage B, package 7b (T-121, overlays, not device tested):** `GuideSearch.kt`, `FitCalibration.kt`, `MultiView.kt`, `DualView.kt`, `Sidebar.kt`: 22 dp search window with white focus rows, status colours as tokens, glass stream label, sidebar on tokens. Not done: calibration corners only.

**Stage C, package 1 (T-122, screens, not device tested):** `HomeScreen.kt`, `DetailScreen.kt`, `SearchScreen.kt`, `BrowseScreen.kt`, `CastUi.kt`: white 4 dp frame on wide cards, episode pictures and sport cards, no shadow on the episode row, white season entry. Not done: seasons as round numbers, quick tile colours stay.

**Stage C, package 2 (T-123, settings, not device tested):** `SettingsHub.kt`: toggle rows 22 dp and select rows 6 dp white with dark ink on focus, chips and swatches with white focus, tiles 6 dp.

**Stage C, package 3 (T-124, toasts and empty states, not device tested):** `AppToast.kt` (glass pill at the bottom, falls back to the system toast without a host), 20 call sites moved, `EmptyState` with ghost posters. Not done: player toasts (protected), error state with large text.

**Stage C, package 4 (T-125, errors and status colours, not device tested):** `DS.Error`, `DS.Warning` added, 22 files moved to them, `DS.Success` for good states, `ErrorState` for failed loads. Not done: the grey error code (no site has one), player error texts.

**Stage C, package 5 (T-126, default background, not device tested):** new installs start with "Tiefblau" (`Look.DEFAULT_BG`), stored choices are kept (`LookDefaultsLogic`). Not done: active tab dot (no active tab exists on the Home screen), logo and app icons (protected, own task).

**Stage C, package 6 (T-127, seasons and download ring, not device tested):** `DetailScreen.kt` seasons as round numbers, `ProgressRing` in `Visuals.kt`, used in the download list. Not done: loading screen counters (no live counts in the playlist core), posters without title (titles stay, maintainer brief).

**Stage C, package 7 (T-128, calibration and pairing, not device tested):** `FitCalibration.kt` corner marks, `AddPlaylistScreen.kt` QR on the left. Not done: big channel numbers in simple mode (no channel number in the data), loading screen counters (playlist core).

**Stage C, package 8 (T-129, logo, not device tested):** the chosen mark in the in-app mark, adaptive and themed icon, TV banner and legacy icons (`docs/brand/make_assets.py`). Not done: Manrope wordmark (no new font).

**Stage C, package 9 (T-130, leftovers, not device tested):** `Header.kt`, `Dropdown.kt`, `SportWatch.kt`, `UpdateCard.kt` on the tokens.

**Stage C, package 10 (T-131, open points, not device tested):** simple mode channel numbers (position in the row), grey error code in `ErrorState` (sports). Not done: loading screen counters (playlist core, wait for the database branches), active tab dot (no active tab exists).

**Styles (T-212a to T-212c, issue #300, not device tested):** section 2.6. Style tab first on Design and color (`SettingsHub.kt`), `StyleLogic.kt`, `AppSettings.applyStyle`, preview with the menu position (`DesignPreview.kt`), neutral quick tiles (`DS.TileNeutral`, `HomeScreen.kt`). Register B-209, B-210.

**Kicker without bar (T-213, not device tested):** `Kicker` (`Billboard.kt`) shows its text only, in every style; the row keeps the old bar height, so titles do not move. Register B-211.

**IMDb rating as text (T-214, not device tested):** `ScoreRow` (`HomeParts.kt`, banner meta line, poster info, expanded card) and the episode rows (`DetailScreen.kt`) show "IMDb 7.4" as text; `DS.ImdbYellow` is removed. The TMDB fallback in episode rows stays a badge. Register B-212.

**Accent marks (T-215, not device tested):** `AccentMark` (`Ui.kt`, `Look.accentMark`, `ThemeMath.markRgb`) for marks in 18 screen files (sidebar, settings tiles, header popup, quick menu editor, live list, playlist steps and notices, loading lines, progress lines, season and choice borders, sports, archive). Not changed: protected player and guide files (`PlayerControls.kt`, `PlayerGuide.kt`, `PlayerArchive.kt`) and fills. Register B-213. The "Slate" preset is lighter (#7C8BA1 / #B8C2D0, was #475569 / #E2E8F0), register B-216.

**Detail page hints and genre card (T-216, T-217, not device tested):** the options row of a series page shows only with a choice (`DetailOptionsLogic`); the home header keeps room for the genre detection card (`HeaderRoomLogic`). Register B-214, B-215. All follow-up tasks of the styles critique (T-213 to T-217) are done.

**Open:** Manrope font, posters without title, active tab dot, toggle and select rows, settings screens, dialogs, toasts, empty and error states, status colours, default background, logo, player parts, and the screens changed by the playlist branches (after those are merged into `dev`).

