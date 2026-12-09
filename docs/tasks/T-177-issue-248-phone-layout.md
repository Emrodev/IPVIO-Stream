# T-177: "add phone layout support as well" (issue #248)

**Status:** clarified, plan only. The issue has a title and no text, no comments, no labels (author without a role in the repository, opened 8 Dec 2026). What it asks for is not clear; the options below depend on the maintainer's answer. Large UI change, visible to existing users: approval needed (CLAUDE.md section 6).
**Issue:** #248, "add phone layout support as well".

## What the title can mean (three readings)

1. **The app UI on a phone (touch, portrait).** The app installs on phones (`leanback` and `touchscreen` are not required in the manifest) but is written for a landscape TV.
2. **The phone remote page (`/r`) in a phone-friendly layout.** Already done: T-160 (B-150 to B-153) gave it tabs and a mobile look; the import and edit pages follow the phone's theme.
3. **Phone support for one screen only** (for example the search or the add-playlist screen), unclear which.

## What exists on dev (read in docs and code, not run)

- A device class (TV, tablet, phone) from the device and the smallest screen width, and a 48 dp touch minimum for tablet and phone (CHANGELOG, T-140, T-147). "Nothing on screen changes yet" for most screens.
- Touch input in the player: tap or drag on the timeline (T-060). Hero buttons at least 48 dp on tablet and phone (T-147 step 1).
- Add playlist and search keep the old layout on tablet and phone (T-140 note); Home is TV landscape only (`HomeScreen.kt`, T-147 audit H6 and H7).
- Whether the app is usable in portrait is **unverified**: the manifest has no `screenOrientation`; behaviour on a phone was not tested here.

## Questions for the maintainer (and the reporter)

1. Which reading is meant: 1 (app UI on phones), 2 (already done), or 3 (a screen)?
2. Is phone support a goal at all? The project description says Android TV, Google TV and Fire TV. Reading 1 is a new target device class, with its own testing.
3. If yes: which screen first, and portrait or landscape?
4. Should the reporter be asked for details (device, screenshot of what breaks)? The comment is the maintainer's call; none was posted.

## Options

**A: ask the reporter, change nothing.** Smallest. Recommended first step.
**B: phone landscape first.** Make the existing screens usable on a phone in landscape with the size-class token (continues T-140, one screen per task). Medium effort, per screen.
**C: full phone portrait layout.** New layouts for Home, browse, detail, search, settings, player controls. Large; not recommended without a decision to support phones.

**Recommendation:** A now. If phones are a goal, B continuing T-140, one screen per task, starting with the screen the reporter names.

## Affected files

None until a reading is chosen. For B: the screen's `*.kt`, `docs/DESIGN.md` size-class rules, B entry, test on a phone.

## Test results

Docs and code read only. No build, no JVM test, no device test.
