# T-222 – EuroLeague and EuroCup from the EuroLeague game feed

## Goal

Show EuroLeague and EuroCup games, results and live scores in the existing sports area, rendered by the same models and
components as the ESPN leagues. Source: the public EuroLeague game feed (`feeds.incrowdsports.com/provider/euroleague-feeds/v2`), no key.
Proposed from the fork kallle4420/IPVIO-Stream-EPG on 11 Dec 2026 (ESPN lists the EuroLeague but returns no games). Whether it is taken in is the maintainer's decision.

## Affected files

- `SportEuroleagueLogic.kt` (new, no Android imports): feed parsing, season code, live state, fast-refresh window, addresses.
- `SportEuroleague.kt` (new): network, season cache, round refresh while a game is hot, mapping to `SportData.Game`.
- `SportData.kt`: `League.el` / `fromEl`, the two leagues under Basketball, `loadEl` in `load`.
- `SportHub.kt`: `SportFeed.interval` returns 20 s for these leagues while a game is hot.
- `SportLeague.kt`, `SportTable.kt`, `SportMatch.kt`: no ESPN table, leaders, news, team, player or match page for these leagues; empty-list text without "ESPN".
- `DictT222.kt` (new), `Lang.kt`: one new text in all 16 languages.
- Test: `SportEuroleagueLogicTest.kt`. Docs: `BEHAVIOUR-REGISTER.md` (B-221), `TESTING.md` (T50), `ARCHITECTURE.md`, `DIAGRAMS.md`, `FEATURES.md`, `CHANGELOG.md`.

## Acceptance criteria

1. Both leagues appear under Basketball in Settings > Sports Hub and in the league selector, switched on.
2. Games show crests, times, scores, quarter and clock while live; no score before the start.
3. Missing or null fields (scores, quarters, clock, crests, venue, dates) never crash; broken entries are skipped.
4. Refresh every 20 s only while the Sports Hub is open and a game of these leagues is live, starts within 10 minutes or has started without a result; otherwise the normal interval, season list at most every 10 minutes.
5. No ESPN call for these leagues; ESPN leagues unchanged.

## Not done

- Per-game statistics (`api-live.euroleague.net/v3/.../games/{gameCode}/stats`): structure not verified, so no box score.
- League table (the feed's standings address is known only from third-party code).
- The Sports Hub consent text still names only ESPN as the source (UI text change needs the maintainer's decision).

## Risks

- The feed is unofficial and undocumented; field names come from open-source clients and are **unverified** here (host blocked in the assistant's environment). If the live fields differ, live games still show the score once the feed sends points, but no quarter or clock.
- Terms of use of the feed: an earlier project note says the EuroLeague's own feeds need permission. The maintainer decides whether the app may use it.
- Visible change for all users: two leagues on by default (the maintainer may prefer them off by default, like the competitions added in 1.4.8).
- Season switch is assumed in August (`SportEuroleagueLogic.seasonYear`); `SEASON_OVERRIDE` pins a season.

## Test results

- `SportEuroleagueLogicTest`: 14/14 passed with kotlinc 2.2.10 (re-run after the rebase onto `dev`), JUnit 4.13.2 and org.json 20250517 (run by the assistant).
- `behaviour-check.sh`: 317 markers, 0 missing. `protected-check.sh HEAD`: no change in protected identifiers. `ui-check.sh`: 0 entries over baseline.
- Gradle build and Android parts: not run here (no Android SDK); CI.
- Device: not tested.

## Status

Implemented, waiting for CI and the maintainer's device test.
