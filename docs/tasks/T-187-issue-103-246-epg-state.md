# T-187 – Second guide per channel (issues #103 and #246): state check, no code change

## Goal
Compare the plan of T-028 (`T-028-epg-second-source.md`) and the two issues with the code on `dev`. Result: the plan is overtaken by T-153. Docs only; nothing in the EPG core changes.

## Issue wishes against the code (checked on `dev`)
| Wish | State | Where |
|---|---|---|
| #103.1 Provider guide stays the default | done | `Xmltv` order in `Epg.kt`; the own guide fills gaps unless "Use my own TV guide first" is on (T-153) |
| #103.2 Second, custom guide | done | the own XMLTV field takes several addresses (`EpgOverrideLogic.splitUrls`, T-153) |
| #103.2 / #246 Assign guide data to a channel by hand | done | channel menu (hold OK) > "Choose TV guide …": a guide channel, "Automatic" or "No TV guide" (`EpgPicker.kt`, T-153); stored in `ipvio_epgmap`, part of the backup (`Backup.NAMES`) |
| #103.3 TV guide mirrors the channel list, favourites | done | `guideCategories` in `PlayerGuide.kt`: current list, all channels, favourites, own lists, provider groups |

## Not done / unverified
- Choice per source: the picker lists channels of the loaded guide channel list; whether it shows which of several own addresses a channel comes from is **unverified** (read `EpgPicker.kt` and the guide channel cache before claiming it). #246 asks to browse "any configured EPG source".
- Order of the guide rows equals the order of the chosen category; a custom drag order of favourites in the guide is not checked.
- Device test of T-153 is still open ("Not compiled or device tested" in the CHANGELOG), so the issues cannot be closed on code alone.

## Consequences
- The comment on #103 of 25 Nov ("planned, not implemented") is outdated. Draft for the maintainer (not posted):
  > The first two points are in the app since the own TV guide update: Settings > Live TV takes several guide addresses (the playlist's guide stays first, or switch on "Use my own TV guide first"), and hold OK on a channel > "Choose TV guide …" ties it to any channel of the guide. The TV guide has categories for all channels, favourites and your own lists. Please try it and tell us what is still missing, especially if a channel from your second address is not offered in the picker.
- `T-028-epg-second-source.md` stays as history; its "What is missing" section no longer holds.
- #246 is the same feature as #103 (manual assignment); one reply covers both.

## Documentation
`CHANGELOG.md` (one internal line), this file.

## Test results
None: no code changed.

## Status
analysed, no code change. Issues stay open until T-153 is device tested and the reporters answer.
