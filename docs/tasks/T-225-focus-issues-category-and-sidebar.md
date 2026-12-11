# T-225: Two focus issues (category return, sidebar jump)

**Status:** noted, not analysed in depth, not changed. Reported by the maintainer in German on 11 Dec 2026. Both issues are **unverified** on a device; the causes below are hypotheses from reading the code. Nothing was built with Gradle and nothing was tested on a device.

**Dependencies:** none. Both areas are in `BrowseScreen.kt` and `Sidebar.kt`, which are also touched by the open T-224 touch work (`BrowseTouchLogic.kt`, `HomeTouchLogic.kt`). Check for conflicts before a fix.

## Issue A: cursor lands on the parent category after Back from the cinema view

**Steps (from the report):**
1. Open the category `DE CATEGORY` (a list with sub-categories, e.g. `DE DOKU`).
2. Open the sub-category `DE DOKU`.
3. Open the cinema view (the movie / title view).
4. Press Back.

**Expected:** the cursor is on `DE DOKU` in the category list.
**Actual:** the cursor is on the parent `DE` in the category list.

**Likely area (unverified):**
- The sub-categories come from the provider folder rows (`GroupPatternLogic`, issue #96, "FR  ›" folders). A folder opens the original categories and Back leaves it. The focus restore on Back probably uses the parent row, not the folder the user came from.
- `BrowseScreen.kt` (`BackHandler` and the focus restore of the category list), `CategoriesScreen.kt`.

**Next step:** log which category row the focus is on when the category list is shown again, and whether the restore uses the folder key or the index.

## Issue B: cursor jumps briefly into the sidebar

**Steps (from the report):**
1. Open any category and browse the movies or titles.
2. Press Down to the details, then play from the detail page.
3. Press Down, then Back or Up.

**Expected:** the cursor returns to the title in the list.
**Actual:** the cursor jumps briefly into the sidebar and then lands on the right item. The maintainer has seen this many times across the app, so it is not limited to this path.

**Likely area (unverified):**
- Focus is requested on a target that is not yet composed. The focus search then falls through to the sidebar (`sideFocus`, `Sidebar(...)` at `BrowseScreen.kt:795`, `CategoriesScreen.kt:302`, `HomeScreen.kt:508`).
- The `BackHandler` calls in `BrowseScreen.kt:464` and `HomeScreen.kt:674` and `:699` use `inSidebar` and fall back to `sideFocus.requestFocus()`. A Back event that runs while focus is still in the sidebar could also cause the jump.
- Related earlier work: T-013 (search back navigation), which had the same "requestFocus on a target that is not composed" pattern.

**Next step:** log the focus owner after each Back and Up/Down in this path, and check whether the sidebar takes focus for one frame before the restore.

## Acceptance criteria (for the later fix task)

- Issue A: after Back from the cinema view, the cursor is on the sub-category that was opened (`DE DOKU`), not on the parent.
- Issue B: after Back or Up from the detail page, the cursor is on the title in the list in one step; no frame in the sidebar.
- Remote and touch behaviour unchanged (touch goes through `BrowseTouchLogic` and `HomeTouchLogic`).
- Any new pure focus rule goes into a `*Logic.kt` file with a JVM test (CLAUDE.md section 17).

## Risks

- Both are focus paths in shared Compose code. A change can affect every list in the app.
- Behaviour register: the Back and focus entries in `docs/BEHAVIOUR-REGISTER.md` must be checked for any fix (section 7a). Not checked for this note.

## Test steps for the maintainer (to reproduce before any fix)

1. **A:** open `DE CATEGORY` > `DE DOKU` > cinema view, press Back. Note where the cursor is (`DE` or `DE DOKU`). Repeat with another sub-category.
2. **B:** open a category, browse titles, press Down to details, play, then Down, then Back. Watch for a short jump to the sidebar. Repeat with Up instead of Back. Note the device and whether it is a remote or a touch device.

## Documentation

- `docs/tasks/WORK_STATE.md`: short entry for T-225.
- `CHANGELOG.md`: not changed (no code change).
