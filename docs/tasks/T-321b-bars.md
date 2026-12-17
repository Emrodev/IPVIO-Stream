# T-321b Sports Hub tab bar and sport bar

Status: implemented on branch `claude/t-321b-bars`, **not device tested**. Chain: `T-321-sports-hub-redo-CHAIN.md`.

## Goal
Tab row and sport bar match `docs/design/sports-hub/part-tab-bar.html` and the top of `live.png` (px divided by 1.33).

## Gap list and result
| Draft | Before | Now |
|---|---|---|
| Tab: icon + label 15 sp, green 2 dp underline, focus = white tab rounded on top only | `TopTab` 18 sp, 16 dp padding, all corners rounded, accent-mark underline | `HubTab` (SportBar.kt) |
| Quick settings: square 38 dp icon button, fine line, right edge of the row | pill chip inside the scrolling tab row | `HubIconButton`, outside the LazyRow, fixed at the right |
| Hairline between tab row and sport bar | none | 1 dp white 10 % line |
| Chip: 6 dp corners, count in softer ink, chosen = green tint + green line, focus white | `FilterPill` 12 dp, count in the same ink, chosen = grey tint | `HubChip` |
| "Favorites only": chip with star | `FilterPill` with star | `HubChip` with star (filled while on) |
| Gaps 2 / 6 dp | 10 dp | 2 dp tabs, 6 dp chips |

## Deviations
- Chip row shows only sports that have games (existing rule, `SportFilterLogic.chips`); the draft's "More 2" chip is not built (no overflow concept in code).
- Chosen chip line is 1 dp (draft 1.5 px = 1.1 dp).
- Colours: green is the theme `Accent2` (draft 4ADE80), like T-321a.
- Shared `TopTab` (also used by the cast tabs) and `FilterPill` unchanged (hub-only, D1 open).
- No new texts: "Schnelleinstellungen" (content description of the icon button, new for accessibility) and "Nur Favoriten" already have 16 languages.

## Critique (/impeccable by reading, /ui-system)
- Focus path unchanged: Down from a tab goes to `sportReq`, Up to `tabChoice`; the quick button now sits outside the tab LazyRow, so Right from the last tab reaches it by geometry (**unverified** on device).
- Touch: tab, chip and icon button use `touchHeight`, so 48 real dp on touch.
- Contrast: unchosen tab ink `Muted` (A0A6B8) on the dark page, as in the draft.
- The impeccable launcher and rendered shots could not run here (no Gradle, no device).

## Files
`SportBar.kt`, `SportHub.kt` (tab row); docs: register B-367 (B-133 marker moved to `HubTab`), TESTING T186, CHANGELOG, this file, WORK_STATE, chain file.

## Checks
Ran: behaviour-check 1087 markers 0 missing; ui-check 0 over baseline; focus-check 0; untranslated-check 0; protected-check (HEAD) clean; english-check (HEAD) clean.
Not run: Gradle build (Compose not compiled), JVM test (no logic added), device, screenshot comparison.

## Open
Maintainer screenshot of the real hub top. Next: T-321c (Schedule).
