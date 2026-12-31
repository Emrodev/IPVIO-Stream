# T-742 – Sports Hub: "Hide results" hides everything on the game page

Part 1 of the Sports Hub plans T-742 to T-748 (order and dependencies: `WORK_STATE.md`).
IDs reserved for this task: B-1154, TESTING T742.

## Goal

With "Hide results" on, a finished game gives its result away nowhere on its page, and the result can be shown for this one game when
the viewer wants it.

## Facts from the code (checked 2026-12-31)

- `SportFilterLogic.hidesScore(hideResults, state)` is the one rule: only finished games. The game rows, the head of the game page, the
  report, the key events and the score per period use it.
- `MatchCenterPage` (`SportMatch.kt`) does **not** ask it for the tabs: "Events" and "Commentary" list every goal, "Statistics" and
  "Players" can carry points and goals. This is the gap.
- "Head to head" draws `ResultRow` with the raw score. Whether the service lists the game itself among the earlier games: **unverified**.
- `MatchHeader` shows `Team.record` (wins and losses). Whether it already counts this game: **unverified**.
- The phone page builds its game list in `RemoteMore.kt` with `g.home.score` and `g.away.score` and does not read `hideResults`.
- Read in the code only, not seen on a device.

## Changes

- `SportFilterLogic.kt`: `revealed(key)` as an argument of the rule (hidden = switch on, game finished, not revealed) and a pure list of
  the tabs that may be shown while a result is hidden.
- `SportMatch.kt`: while the result is hidden the tabs "Events", "Commentary", "Statistics", "Players" and "Head to head" are left out. "Lineups" of
  soccer stays only if its rows hold no goals (check in the analysis; else it is left out too). A new key "Show result" stands in the action row.
- "Show result" counts for this game until the app is closed (memory only, nothing stored). After it the page is as with the switch off;
  the lists in the hub keep "– : –".
- `SportUi.kt`: the head leaves out `record` while the result is hidden.
- `RemoteMore.kt`: the phone page gets no scores for hidden games.
- `DictT742.kt`: the new text in all app languages.

## Not changed

The key `hideResults` in `ipvio_sportset`, running games, tables, alerts, the phone routes and their parameters.

## Decisions for the maintainer

1. Headlines under "News" can name results. Recommendation: leave them, and say so in the description of the switch. Alternative: hide
   the news row while the switch is on.

## Acceptance criteria

1. Switch on, finished game: no tab, no text and no number on the page tells the result.
2. "Show result": score, report and all tabs appear on this page; the cursor is on a visible element afterwards.
3. The page is open while the game ends: the tabs go, the cursor lands on a visible element.
4. Switch off: the page is exactly as before.
5. The phone page shows no score of a finished game while the switch is on.

## Risks

Low. A tab that disappears under the cursor needs a new focus target (criterion 3).

## Test steps

JVM: the rule with and without reveal, the tab list per sport. Device: criteria 1 to 5 with a soccer, an NFL and a tennis result.

## Documentation

CHANGELOG, B-1154 (and B-357), TESTING T742, FUNCTIONS.md, WEBSITE.md.

## Test results

Run 2026-12-31: `testDebugUnitTest` 5,312 tests, 0 failed, 3 skipped; `assembleDebug` successful. Every check script is clean. Android Lint not run. **Not device tested**: acceptance
criteria 1 to 5 are covered by code and the JVM rules only (`SportHiddenResultTest`).

## Implementation notes

- Decision 1 as recommended (maintainer): the News headlines stay, the description of the switch says so.
- Found by a code check and added with approval: "Standings" and the top five of a race or golf tournament, the status text
  (`g.detail`) of finished sports without two teams, `SportHubPrefs.init` for the phone page.
- Soccer lineups stay: they draw no statistics. The tab list is an allow list, so a new tab starts hidden.
- "Show result" does not take the cursor when the page opens; the main button or "Overview" does, as before.
- Not covered: pages opened from the game page (team, player, league) show what they always showed. The
  phone remote does not use the game note.
- The service's game note (`g.note`) can name the result (seen on real data by another task: "... advance 5-3 on
  aggregate"). It is left out of a finished game while the result is hidden: page subtitle, head, report panel, the
  Overview strip and the titles of race and golf rows. No note is parsed, so harmless ones ("Race", a round) go too.

## Status

implemented, not device tested
