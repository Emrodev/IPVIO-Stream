# T-264 – Long OK opens quick actions; title popup moves to a long press on the title

## Goal

Change the long-press behaviour on titles so that:

1. A long press on the **title** (the card) opens the title info popup (today: the T-260 preview panel, opened by long OK in the category grid).
2. A long press on **OK** opens the quick actions of the title, such as favourite, watchlist and the other actions of the card.

Source: maintainer request on the `claude/pensive-edison-iol7y3` branch, in the context of issue #333 (requested long-press menu for movies and series, which is partly built into the new update).

## Changes

TBD after the analysis step. Expected:

- `app/src/main/java/com/ipvio/stream/TitlePreview.kt`: T-260 panel. Reason: the popup is opened by the new trigger (long press on the title) instead of long OK.
- The key handling of the card that maps long OK to the popup and to the favourite (`Keys.kt`: `favKeys`, `menuKeys`; cards in `HomeParts.kt`, `CategoriesScreen.kt`). Reason: long OK must open the quick actions; the title long press must open the popup. The exact cards are TBD after reading the code.
- Quick action list (favourite, watchlist, watched, details): the menu that already exists for long OK / Menu. Reason: the request asks for the same actions. Reuse, do not add a new menu.
- `docs/BEHAVIOUR-REGISTER.md`: the entries for T-260 (preview popup, long OK) and B-227 (long press on a card toggles the favourite on TV and touch) must be updated in the same change. CLAUDE.md section 7a.
- A pure-Kotlin helper in a `*Logic.kt` file, if the mapping of key and target needs a decision table, with a JVM test (CLAUDE.md section 17).

## Not changed

- Playback, the player and the IPTV core (CLAUDE.md section 5).
- SharedPreferences names and keys, stored file names, backup JSON keys (CLAUDE.md section 5).
- Phone-remote routes (CLAUDE.md section 5).
- Live TV channel long OK (T-173 / `LongOkLogic.kt`, jump to the last channel) is **not** part of this task.
- UI strings: new labels in English in the dictionaries (CLAUDE.md section 4).

## Decisions (maintainer, answered)

1. Screens: the category grid and Home only. Cinema view is not changed.
2. TV: a long press on a card (title popup) is not yet on dev; it is part of this branch.
3. Home: the quick actions are added to the Home cards too; the direct favourite toggle of long OK is removed there and moves into the menu.
4. The menu contents (favourite, watchlist, watched, details) are enough.

## Code findings (analysis, not yet implemented)

- `CategoriesScreen.kt` ~line 545: `menuKeys(onMenu = preview, onLong = preview)` opens `TitlePreview` for both Menu key and long OK. Change: long OK and Menu open the quick actions; the title long press (`tapOrHold` / `onLong`) opens the preview.
- `HomeParts.kt` ~lines 484, 558, 598, 969: `favKeys` toggles the favourite on long OK; `reorder` rows use `menuKeys` for the move menu. The move menu for favourite rows must stay (B-227 and the favourites reorder); only the non-reorder cards change to quick actions.
- `Keys.kt`: `longOkKeys`, `favKeys`, `menuKeys`, `tapOrHold` are shared. No change planned there.
- No quick-action menu exists for grid or Home cards yet. It must be built from existing actions (favourite, watchlist, watched, details). Watchlist and watched functions: TBD (search `Library`).
- Risk: focus and TV key handling. Cannot be tested here.

## Open questions (maintainer decision) - answered above


1. Which screens: only the category grid (T-260), or also the Home rows and "All movies"? Today the Home card long OK toggles the favourite (B-227), so these differ by screen.
2. On TV, is the title long press (not long OK) possible with the remote? The Fire TV remote does not have a separate long press for a card; it is TBD whether a long Select on the card is the intended input.
3. Does the quick action menu on TV replace the direct favourite toggle of long OK on Home cards (B-227), or is that toggle kept?
4. Are "watchlist" and "watched" the only additions beyond favourite? The list in the request is favourite, watchlist, watched and details.

## Acceptance criteria

1. On the category grid, a long press on a title's card (TV and touch) opens the title popup (T-260 panel).
2. A long OK on a title (TV) opens the quick action menu with favourite, watchlist, watched/unwatched and details.
3. The quick action menu contains the same actions on touch (long press on the card's button area, decision in open question 2).
4. A short press (OK tap) still opens the title as before.
5. Back closes the popup and the menu without changing focus.
6. Live TV channel behaviour (T-173 long OK) is unchanged.
7. The register entries for T-260 and B-227 are updated and the test steps are written.

## Risks

- Behaviour change for existing users: long OK toggles the favourite today on Home (B-227). Users who rely on it lose that shortcut. Mitigation: keep the toggle as a quick action, and state the change in the CHANGELOG. This is a visible change and needs the maintainer's approval (CLAUDE.md section 6).
- Focus and key handling on TV are sensitive (see the focus tasks T-225 to T-231). Mitigation: keep the change to the key mapping, check focus on Fire TV.
- A long press on touch and a long OK on TV must not both fire on the same card.

## Documentation

- `docs/BEHAVIOUR-REGISTER.md`: entries T-260 and B-227 updated, new test steps.
- `docs/FEATURES.md`: describe the new long-press and long-OK actions.
- `CHANGELOG.md`: user-facing entry under `## Unreleased`.

## Test results

- not run (planning task; no code changed yet)
- Gradle, unit tests and device tests: not run. The assistant cannot run Gradle here (CLAUDE.md section 3).

## Status

Needs maintainer approval before implementation.

`approved, not yet implemented` (decisions above; implementation pending, no device test possible in this session)
