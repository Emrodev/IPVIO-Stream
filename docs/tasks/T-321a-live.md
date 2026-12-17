# T-321a Sports Hub Live screen

Status: implemented on branch `claude/t-321a-live`, **not device tested**. Chain: `T-321-sports-hub-redo-CHAIN.md`.

## Goal
Live tab matches `docs/design/sports-hub/live.png` (px divided by 1.33).

## Gap list and result
| Draft | Before | Now |
|---|---|---|
| Title "Live games" 34 px with red dot and count, left | dropdown left, "Jetzt live · n" small | title 26 sp, `DS.Danger` dot, count (SportHub.kt `HubLive`) |
| Competition dropdown right, same line, "Competition: All" | pill with grid icon, left | `HubDropdown` (6 dp, caret, shared `OptionPopup`) |
| Row 6 px corners, white focus, dark ink, scale 1.02 | `FRow`, 12 dp, grey focus | `LiveRow` hub-local focus |
| Score "2 : 0" | "2 – 0" | `LiveRowLogic.score` |
| Green minute badge with border | red "LIVE" chip plus minute | green 1 dp badge, minute only |
| "2 channels" green / "no channel" grey | play icon only | text from `1 Sender` / `{#0} Sender` / `Kein Sender` |
| Round crests | plain logos | `LiveCrest` |
| Key hint line | none | `HubKeyHints` |

## Deviations
- Hint line has only "OK: start channel" and "Long OK: Match Center". "Menu: Remind me, Favorite" is left out: running games get no reminder (T-262f), no game-level favourite exists. Long OK and Menu open the Match Center (new behaviour, B-366).
- Channel column 118 dp (draft 102 dp) and ellipsis, so longer translations are not cut hard.
- Crest abbreviation 8 sp as in the draft (7.5 sp); small at 3 m, kept for fidelity.
- Shared `MatchStatus`, `TeamName`, `FRow`, `DropdownPill` unchanged (hub-only, D1 open).

## Files
`SportHub.kt` (HubLive), `SportUi.kt` (LiveRow, LiveCrest, LiveTeam, HubDropdown, HubKeyHints), `LiveRowLogic.kt`, `DictT321.kt`, `Lang.kt` (register), tests `LiveRowLogicTest`, `DictT321Test`; docs: register B-366, TESTING T185, CHANGELOG.

## Checks
Ran: JUnit 13/13 (kotlinc 2.0.21, not Gradle); behaviour-check 0 missing; ui-check 0 over baseline; focus-check 0; untranslated-check 0; protected-check (base HEAD) clean; english-check (base HEAD): only the German dictionary keys and tests of them. /ui-system and /impeccable critique applied (channel column width, ellipsis).
Not run: Gradle build, device, screenshot comparison.

## Open
Maintainer screenshot of the real Live tab for comparison. Next: T-321b.
