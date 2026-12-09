# T-163 – Settings: tab bar, Menu editor, colour cards, no search field

Status: **IMPLEMENTED (9 Dec 2026), not compiled, not device tested.** Approved by the maintainer ("do the same for all other settings windows with the navbar, remove the search field").

## Change
- `SettingsTabs.kt`: new `SettingsTabBar` (text tabs, hairline, underline, white pill on focus). `SettingsTabs` uses it for Player, Storage, Design, Genres and Categories, Sports Hub; `ViewSettings.kt` uses it with select-on-focus.
- `MenuEditor.kt`: Settings > Menu uses `BlockRow` (shared with `HomeLayout.kt`) and a sidebar miniature; Start and Settings cannot be hidden; stored data (`menu_order`, `menu_hidden`) unchanged.
- `ThemeCard.kt` and `SettingsHub.kt`: designs, colours and backgrounds as cards, 3 per row.
- `SettingsHub.kt`: the search field and the single-settings index (`SETTING_HITS`) are removed (feature removal, requested by the maintainer; register entry B-140 removed, B-126 shortened).

## Not done
- The View page keeps its choice chips: picture cards for "Cover / Szenenbild" and similar need artwork per choice. Proposed, not built.
- Other settings pages keep their long lists (only the tab bar is shared).

## Risks (unverified)
- Tab bar focus and select-on-focus on the View page; Back while an entry is picked up; the Menu miniature in all three positions.
- Card grid width next to the preview panel on small screens.

## Tests
No pure logic added; manual steps in register entry B-161 (CLAUDE.md section 17).
