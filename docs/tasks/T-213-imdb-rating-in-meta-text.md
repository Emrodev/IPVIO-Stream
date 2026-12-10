# T-213 – IMDb rating inside the meta text instead of a yellow badge (finding F4 of the T-211 plan)

## Goal
DESIGN.md 4.2 decided "Rating: inside the meta text, with a divider (no badge)". The code still draws a filled yellow IMDb badge (`DS.ImdbYellow`), the loudest block on the home banner and on the detail page after the picture. Bring the rating in line with DESIGN.md. Source: `docs/design/issue-300-themes-plan.md`, section 2, F4.

## Changes
- `app/src/main/java/com/ipvio/stream/HomeParts.kt` (`ScoreRow`, line 164): IMDb rating as text in the meta line ("IMDb 7.4" in the meta text colour, divider like the other meta parts) instead of black text on yellow. Callers: `HomeParts.kt:147`, `:846`, `:861` (banner, cards, detail header).
- `app/src/main/java/com/ipvio/stream/DetailScreen.kt` (episode row, line 900): same for the episode IMDb badge; keep the order with quality and runtime.
- `app/src/main/java/com/ipvio/stream/Ui.kt`: remove `DS.ImdbYellow` if no use is left.
- Rotten Tomatoes (tomato icon + percent) and the MDBList line (T-210) stay as they are.

## Not changed
SharedPreferences names and keys, stored files and cache formats (rating data and the metadata cache are untouched), backup keys, manifest, phone routes, UI strings and dictionary keys, player and IPTV core.

## Acceptance criteria
1. Home banner (Big preview and Classic), cards with ratings, detail header and episode rows show the IMDb rating as text in the meta line, with no yellow fill.
2. The rating value and the "IMDb" prefix are unchanged; titles without an IMDb rating still show the TMDB rating with a star.
3. No new `Color(0x…)` outside `Ui.kt`, `Look.kt`, `Brand.kt`; `ui-check.sh` shows no new entry.
4. The meta line does not wrap on a 1080p TV for a title with year, genre, runtime and both ratings (device check).

## Risks
- Visible change for every user; some users may scan for the yellow mark.
- The IMDb logo colour is a recognisable mark; text-only is less eye-catching (this is the intent of DESIGN.md 4.2).

## Documentation
`docs/DESIGN.md` section 8 (status), `CHANGELOG.md` line under Unreleased, `docs/design/issue-300-themes-plan.md` (F4 resolved).

## Test results
- JVM tests: not run.
- Gradle build / CI: not run.
- ui-check, behaviour-check: not run.
- Device test (TV, Fire TV): not run.

## Status
Needs maintainer approval before implementation.
planned
