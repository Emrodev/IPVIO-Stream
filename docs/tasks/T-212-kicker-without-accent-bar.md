# T-212 – Kicker without the accent bar (finding F3 of the T-211 plan)

## Goal
The small kicker label above a banner or detail title ("MOVIE", "SERIES", "LIVE", quality) shows an accent bar and accent text, which puts two accent marks on one small label. DESIGN.md 2.2 already removed the accent bar from section headers. Decide whether the kicker drops the bar everywhere, and implement that decision. Source: `docs/design/issue-300-themes-plan.md`, section 2, F3.

## Changes
- `app/src/main/java/com/ipvio/stream/Billboard.kt` (`Kicker`, line 224): drop the 5 × 24 accent bar; text stays `Accent2`. Callers that change with it: `Billboard.kt:168` and `:197` (home banner and live banner), `HomeScreen.kt:1254` (classic home banner), `DetailScreen.kt:501` (detail page).
- `app/src/main/java/com/ipvio/stream/StyleLogic.kt` and `StyleLogicTest.kt`: if the bar goes everywhere, the `kickerBar` treatment of T-211 is no longer needed; remove it there (or in T-211c) so there is one rule only.
- `docs/DESIGN.md`: one line in 4.3 (text blocks) for the kicker.

## Not changed
SharedPreferences names and keys, stored files, backup keys, manifest, phone routes, UI strings and dictionary keys (the kicker texts stay), player and IPTV core (`PlayerScreen.kt`, playlist sources, EPG).

## Acceptance criteria
1. The kicker on the home banner (Big preview and Classic), the live banner and the detail page shows text only, no bar.
2. Kicker text colour, size, letter spacing and position are unchanged.
3. If the bar goes everywhere, `StyleLogic` has no `kickerBar` flag and its tests are updated; otherwise the decision is written in the plan.
4. `.claude/scripts/ui-check.sh` reports no new entry over the baseline.
5. `.claude/scripts/behaviour-check.sh` reports no new missing marker.

## Risks
- Visible change for every user (small).
- Overlaps T-211c: do this task first or fold it into T-211c, so the treatment is not built and then removed.

## Documentation
`docs/DESIGN.md` (4.3, and section 8 status), `CHANGELOG.md` line under Unreleased, `docs/design/issue-300-themes-plan.md` (F3 resolved).

## Test results
- JVM tests: not run.
- Gradle build / CI: not run.
- ui-check, behaviour-check: not run.
- Device test (TV, Fire TV): not run.

## Status
Needs maintainer approval before implementation.
planned
