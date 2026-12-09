# T-174: Manual EPG source per channel (issue #246)

**Status:** plan only. The EPG core is a protected area (CLAUDE.md section 5: EPG) and a new per-channel setting changes visible behaviour (section 6).

**Update (later session, checked on origin/dev):** the request is already implemented on `dev` by PR #247 (task T-153, behaviour entry **B-155**). Hold OK on a channel > "Choose TV guide …" ties the channel to any guide channel of the loaded guides ("Automatic" = as before, "No TV guide" = none). A manual choice wins over tvg-id and name matching and survives a restart and a backup (`EpgOverrideLogic.resolve`, `EpgPicker`). Own XMLTV addresses are merged with the playlist's guide. B-155 is **not device tested**. Nothing is left to plan unless the maintainer wants more than the picker offers (for example a search field in the picker, unverified). Recommended: ask the reporter to test with the next build and then close the issue (the maintainer's call).

**Issue:** #246, "[Feature Request] Manual EPG source assignment per channel (similar to TiviMate)".

## Goal

For one channel the user picks the guide channel from any configured EPG source. Automatic matching stays the default.

## Checked on origin/dev (a791ba3)

- Own guides exist since T-153 (several own XMLTV addresses; "Choose TV guide …" in the channel menu). Any live channel can already be tied by hand to a guide channel. So the feature is largely present; the issue may refer to the playlist's guide sources or to the same feature in a different place.
- Tie by hand: `Xmltv.logoFor`, `EpgOverrideLogic` (`Epg.kt:136-139`) and the channel menu entry. Matching of the guide to channels: `Epg.kt`, `EpgCacheLogic`, `XmltvLogic`.

## Next step before any plan changes

1. Check in the app whether "Choose TV guide …" in the channel menu already offers every configured source (own guides and the playlist guide). If yes, the request is covered; answer the reporter with the menu path (English label from the dictionary).
2. If not, the gap is which sources are offered in that choice.

## Options

**A: answer with the existing feature (after the check).** No code.
**B: extend the choice to every configured source (playlist guide and own guides), if a source is missing.** Small, but in the EPG core (protected); needs approval.
**C: a new screen to browse one guide per channel.** Larger; not recommended.

## Risks

- EPG core is protected; a mapping change affects every channel's guide.
- Guide data size and memory on weak devices (large XMLTV files).

## Open questions

1. Does the "Choose TV guide" entry list all sources for the reporter? (Reporter's playlist and own guides.)
2. Approve B if a source is missing?

## Test steps (for the check)

1. Live TV: open the menu of a channel with no guide data. Is "Choose TV guide …" there? Does it list the second source?
2. Pick a channel from the second source: the guide of that channel shows.

## Test results

- Checks run: code read on `origin/dev` (a791ba3). No build, no device test.
