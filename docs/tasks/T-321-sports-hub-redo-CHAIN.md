# T-321 Sports Hub redo: one screen per session (chain)

Status: T-321a done (branch `claude/t-321a-live`), T-321b done (branch `claude/t-321b-bars`), both not device tested, next T-321c. Base: branch `claude/pensive-feynman-4k6z11` (contains the T-262 Sports Hub). Predecessor handoff:
`docs/tasks/HANDOFF-T-262-sports-hub-redo.md` (on `claude/relaxed-fermi-dslro4`). Reason: the maintainer says the T-262 result does not look like the draft.

## Reference
`docs/design/sports-hub/<screen>.png` and `.html` (also the artifact "Sports Hub layout draft"). 1280 x 720 px = 960 x 540 dp, divide px by 1.33.
The plan `T-262-sports-hub-layout-PLAN.md` wins over the draft where they disagree.

## Rules for every session in the chain
1. Read `CLAUDE.md`, this file, `docs/tasks/WORK_STATE.md` (top entries). Open the PNG of your screen with the Read tool and read its HTML for sizes, order and labels.
2. Use the skill `/impeccable` (polish and critique the finished screen against the PNG) and `/ui-system` (DS tokens, `ui-check.sh`).
3. Compare the PNG with the Compose code of the screen, list every difference (layout, sizes, order, labels, colours, focus state), close them. Hub-only changes: do NOT change shared components app-wide. Draft D1 (6 px corners, no pills) is applied through hub-local parameters or `DS.RadiusCard` (6 dp); an app-wide radius change is a separate decision of the maintainer.
4. New texts: German key plus 16 languages (`DictT321*.kt`, register in `Lang.kt`, test like `DictT262hTest`). Pure logic in `*Logic.kt` with JUnit tests. Protected keys and files unchanged (CLAUDE.md section 5).
5. Not possible here: Gradle, device. Say so. The maintainer sends a screenshot of the real app per screen; a session that gets one compares against it first.
6. Finish with: register entry (B-366 onwards), TESTING, CHANGELOG, task file `T-321<letter>-<screen>.md`, WORK_STATE entry, behaviour-check, protected-check, english-check, ui-check. Commit, push to the branch of the session.
7. **Hand-over:** the last step of the session is to start the next session of the chain (`create_session`, from the branch just pushed, prompt = this file plus "do task T-321<next>") and to say so to the maintainer. The approvals of the maintainer (this chain, hub-only changes, new texts, no PR, no push to `main` or `dev`) must be copied into the first prompt of the next session, because cross-session messages are not accepted as approval.

## Chain (order = priority)
| Task | Screen | Draft | Known gaps (from the T-262 hand-off and a first look) |
|---|---|---|---|
| T-321a | Live | live.png | Title "Live games" large (Outfit 34 px) with red dot and count on the left, competition dropdown right on the same line; rows: green minute badge with 6 px border, "2 channels" / "no channel" in green, no pills; key hint line (OK: start channel, Long OK: Match Center, Menu: Remind me, Favorite) |
| T-321b | Shared tab bar and sport bar | part-tab-bar.html | tab bar with icons and underline, chips with counts, "Favorites only" button, quick settings button; 6 px corners |
| T-321c | Schedule | schedule.png | two-line day chips, green channel count, heading "Today – Saturday", key hints, OK opens the Match Center |
| T-321d | Overview | overview.png | |
| T-321e | Archive | archive.png | "Hide results" toggle, capitals in badge |
| T-321f | Leagues, Teams | leagues.png, teams.png | |
| T-321g | Favorites, Channels | favorites.png, channels.png | |
| T-321h | Quick settings panel | quick-settings.png | NEW badges, description lines under select rows, panel width and dim, reminder selection |
| T-321i | Team Match Center | team-center.png | |
| T-321j | Final pass | all | `/impeccable` over the whole hub, focus path check by reading, update docs |

## Open decisions for the maintainer
- D1 radius app-wide (6 px, no pills): not applied; hub-only for now.
- Reminder: switch (built) or "15 min before" selection (draft).
