# T-754 – Sports Hub: saved filters

Session 9 of the Sports Hub plan (12 sessions). IDs: B-1172, TESTING T754. Builds on T-753 (pull request 683) and through it on T-749 step 1
(pull request 681) and T-757 (pull request 679); all three must be merged first.

## Goal

Keep a combination of the sport filter, for example "Live soccer on German channels", and call it up with one press.

## Facts from the code (checked 2026-12-31)

- The whole choice is in `HubFilter` (`SportBar.kt`): `sports`, `favOnly`, `mine`, `lang`. `mine` is also true while `lang` is on, so a saved
  filter keeps the switch itself (`HubFilter.choice`), otherwise "On my channels" would be saved by mistake.
- `pickMine(false)` switches `lang` off, so applying sets `lang` last (`HubFilter.choose`).
- The filter button stands on all tabs in the new view; in "Classic" Channels and Archive have the sport keys instead (B-485).
- `ipvio_sportset` is in the profile files, the backup and the sync already. A text key needs no entry in `BackupCheckLogic.kt`.
- On touch `PageWindow` draws inside the page it stands in, so the windows are drawn by the hub and not by the filter button.

## Brief (Impeccable shape; visual authority `docs/DESIGN.md`, native Android, mode Operate)

Written without an interview: the plan settles purpose and scope, and this run has no one to answer. Assumptions are under "Decisions".

- **Job:** on the sofa, get back to a usual view of the hub with one press instead of three to five; never have to type.
- **Order of the list:** saved filters, "Save this filter", a thin line, then the choices as before. The usual case comes first.
- **States:** nothing chosen, can be saved, saved already, eight saved; none saved yet; long names; hidden tab.
- **Untouched:** the choices of the list and their behaviour, the look of the button, "Classic" apart from the new rows.
- **Anti-goals:** no new key in the header, no page for managing filters, no window inside a window.

## Short plan (not approved by the maintainer)

| File | Change |
|---|---|
| `SportSavedFilterLogic.kt` (new, pure) | text form, reading damaged text, limit, names, "is active", hidden tab |
| `SportSavedFilters.kt` (new) | rows, menu, windows, applying |
| `SportBar.kt` | choice as one value, rows on top of the list, name on the button, where the cursor starts |
| `SportHub.kt` | connects the saved filters with the tabs, draws the windows |
| `SportHubPrefs.kt` | key `filters` in `ipvio_sportset` |
| `Dropdown.kt` | `OptionRow(own = true)`: a name the user gave, not translated, up to two lines |
| `DictT754.kt`, `Lang.kt` | nine texts in all languages |

`SettingsReset.kt` only says in its comment that saved filters stay. No new request, no new dependency, nothing in the player or the playlist core.

**Stored form:** one line per filter: switches (`f` favorites, `m` my channels, `l` my languages), sports, id of the tab, name, separated by tabs.
The name stands last and has no line breaks or tabs, so every other character is allowed.

## Behaviour

- OK on a saved filter sets sports, "Favorites only", "On my channels" and "In my languages", and closes the list. With a tab it opens that tab and the
  cursor is on it; otherwise the cursor stays on the filter button. OK on the filter that is on resets the filter.
- Long OK, Menu or a long press opens its menu: rename, replace with the current choice (only while something else is chosen), delete (asks first).
- "Save this filter" opens a window with a suggested name (tab, up to three sports by name, switches), the switch "Opens the tab …" and "Save", which has the cursor.
  So saving takes two presses. The suggested name follows the switch until the user types one.
- The second line of "Save this filter" says what would be saved, or why nothing can be: nothing chosen, saved already, eight filters.
- The filter that is on has a check mark, and the filter button carries its name. One more sport or switch, or for a filter with a tab another tab,
  and it is no longer that filter.
- A hidden tab: the filter applies on the open tab and counts as on there.
- Damaged lines are skipped. Unknown sports are dropped; a filter whose sports are all unknown is skipped, because it would show every sport.
- A name that exists already gets a number, also when the stored text holds it twice; an empty one becomes the suggestion (saving) or stays as it was (renaming).

**Focus:** the list starts on the saved filter that is on, else on the first one, without saved filters on "All sports" as before. After the menu or
a window the list is open again with the cursor on the same filter, after deleting on the next one. One popup or window at a time.

## Decisions for the maintainer to confirm

1. "Reset all settings" keeps saved filters, because they are the user's own data (recommendation of the plan).
2. The tab is a switch in the window; it is on when saving on "Live" and off on every other tab.
3. A filter with a tab is only "on" while that tab is open. Otherwise the button would say "Live · Soccer" on the schedule.
4. OK on the filter that is on resets the filter. There is no other "Reset filters" in the list (F3 of T-753).
5. With saved filters the cursor starts on them, so choosing a single sport takes up to nine more presses down than before.
6. "Save this filter" is always in the list, also when it can do nothing; its second line says why. If it came and went, the list would move under the cursor.
7. In "Classic", Channels and Archive have no filter button, so saved filters are not offered on these two tabs. Changing that would change the look.
8. A thin line parts the saved filters from the choices (F5 of T-753, only for these rows).

## Design workflow

Visual authority `docs/DESIGN.md`, native Android, mode Operate. The detector does not apply on this platform. The brief is above. The list was
scored before the change in T-753 (critique, 27 of 40). The audit below was judged from pictures of the real code; what was only read in the code is marked.

**Audit after the change (native): 16 of 20**

| Dimension | Score | Remaining |
|---|---|---|
| Accessibility | 3 | check mark and "cannot be used" are set for screen readers (only read in the code, TalkBack not run); second line 13 sp |
| Performance | 3 | the rows are part of the lazy list, eight at most (only read in the code); nothing measured on a weak device |
| Appearance and tokens | 4 | - |
| Platform | 3 | S1, S2 |
| Adaptivity | 3 | S3 |

| | Finding | Result |
|---|---|---|
| S1 (P2) | with eight saved filters the single sports start far down | open, decision 5 |
| S2 (P3) | the list moves sideways when the name on the button changes its width | open, existed before (F6 of T-753) |
| S3 (P3) | a long name ends with an ellipsis on the button and, after two lines, in the list | open; the menu shows it in full |
| S4 (P2) | with two or three sports the suggested name was only "Sports · 2" | fixed: up to three sports by name |
| S5 (P1) | a name stored twice (damaged text) would have closed the app when the list opened: every row needs its own key | fixed, with a test; found by reading the code |
| S6 (P3) | the save window can show the choice twice: as text and as suggested name | open; the text stays when the user types another name |

Polish: S4 and S5; nothing else changed.

## Acceptance criteria

1. Save, apply, rename, replace and delete a filter; at most eight.
2. The filter that is on has the check mark and names the button; a changed choice is no longer that filter.
3. A filter with a tab opens it; with the tab hidden it applies on the open tab.
4. A damaged line or an unknown sport does not break the hub.
5. Kept by a restart, a backup with restore, and "Reset all settings".
6. Without saved filters the list starts on "All sports" as before.

## Risks

- An older app version ignores the key `filters`.
- A filter with a tab can surprise someone who only wanted the choice; the switch in the window says so before saving (decision 2).

## Test steps (device, not done)

1. Fire TV, new view, Sports > "Live": filter button, choose "Soccer" and "In my languages". Go up to "Save this filter". Expected: its second line names the choice.
   Press OK, then OK on "Save". Expected: the list is open again, the cursor is on the new filter, it has a check mark, the button carries its name.
2. Go to "Overview". Expected: the button names the choice, not the filter. Open the list, OK on the saved filter. Expected: "Live" opens, the cursor is on the tab.
3. OK on the same filter again: the filter is reset, the cursor stays on the button.
4. Choose one more sport: the check mark of the filter goes, the button shows the choice.
5. Hold OK (and press Menu) on a saved filter: rename, replace, delete with the question. After each the cursor is in the list on the same filter,
   after deleting on the next one. Back closes one step at a time.
6. Rename with the TV keyboard and with the phone as keyboard; leave the name empty; use a name that exists.
7. Save eight filters: "Save this filter" says that eight is the limit, and OK does nothing.
8. Hide "Live" in the settings of the hub and apply the filter of step 1: it applies on the open tab and has the check mark.
9. Restart, "Reset all settings", backup and restore, second profile: the filters are kept, and the other profile has its own.
10. "Classic": steps 1 to 5 on "Overview" and "Schedule"; Channels and Archive look as before.
11. Phone upright and in landscape, tablet: tap, long press, the keyboard does not cover "Save"; Back leads to the list. TalkBack says "checked" and "disabled".

## Test results

- `testDebugUnitTest assembleDebug` in the cloud session: numbers in the pull request. New: `SportSavedFilterLogicTest`, `DictT754Test`.
- All six check scripts: result in the pull request.
- Pictures of the real code (temporary test, not committed), before and after, both views: list, window, menu, delete question, applying, replacing, eight filters. New view also with
  large text, on a phone upright and in landscape, on a tablet, in Arabic, with the focus looks "Accent colour" and "Outline only", in the style "Weak device". Invented games and channels.
- **Not run:** Android Lint, a device test, a speed measurement, TalkBack, the other five styles.

## Status

Implemented, not device tested.
