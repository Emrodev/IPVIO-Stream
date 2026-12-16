# T-262g: Sports Hub Archive tab (step 7 of T-262)

- **Status:** analysis done, implementation in progress, not device tested, not built. Branch `claude/t-262g-archive` (from `claude/t-262f-favorites-channels`). No pull request.
- **Plan:** `docs/tasks/T-262-sports-hub-layout-PLAN.md`, step 7. Draft: `docs/design/sports-hub/archive.png`. Approvals of the maintainer (16 Dec 2026): all plan decisions as recommended, D5 approved including the Archive tab and a minimal catch-up start in the player (see `WORK_STATE.md`).

## Goal

A tab "Archive" in the Sports Hub: finished games of today and the last days whose broadcast can be found in the TV guide of a channel that has catch-up. OK plays the show from its beginning. Day chips, sport bar, outline badge "Archive", "Hide results" switch.

## Analysis (from the code, nothing run)

### Which code starts catch-up today

- `Catchup.kt`: `Catchup.of(item)` returns the `CatchupInfo` (mode, days, template) of a live channel, `Catchup.canPlay(item, entry)` and `Catchup.urlFor(item, entry)` build the address of a past show. Rules are pure in `CatchupLogic.kt` (`canPlay`, `url`, `archived`, `merge`).
- Where the data comes from (`Catchup.startAll`, called from `PlaylistStore.kt`): (1) M3U attributes (`catchup`, `catchup-days`, `catchup-source`, older `timeshift`, `tvg-rec`), parsed in `Models.kt` into `ParsedPlaylist.catchup`; (2) Xtream: `tv_archive` and `tv_archive_duration` of `get_live_streams`, read once a day (`Catchup.kt` line 210 ff.), and the Xtream parser writes `catchup="xc"` lines (`XtreamLogic.kt` line 99).
- Guide with past shows: `EpgFull.get(item)` (XMLTV if it holds past shows, else Xtream `get_simple_data_table`, which lists the archive window with start and end), `EpgFull.archive(item)` = past shows inside the archive window, newest first.
- The Live TV Archive page (`ArchivePage.kt`) and the player already start a show: the page sets `AppNav.archiveShow = channelId to entry`, opens the channel with `onOpen`; `PlayerScreen.kt` (`LaunchedEffect(curItem?.id)`, line 618 ff.) sees the pair for this channel and calls `playArchive(ch, entry)`. The player guide, the archive panel and "rewind on live" use the same `playArchive`.

### Can a finished game be matched to a guide entry with start and end time, per provider type?

| Provider type | Catch-up data in the app | Guide entry with start and end | Result |
|---|---|---|---|
| Xtream | yes: `tv_archive` and days per channel (`CatchupInfo` mode XC, address `/timeshift/user/pass/minutes/start/id.ts`) | yes: XMLTV or `get_simple_data_table`, past shows with start and end | **Yes.** Match by the same rule as Watch Live (`SportWatch.showMatches`: both team names in the show title or description, start within 3 hours of the kick-off). |
| M3U with catch-up attributes | yes: `catchup` (`default`, `append`, `shift`, `flussonic`, `xc`), days or the default of 3 days, optional template | yes, if the playlist has an XMLTV guide that holds past shows (`Xmltv.forItem`) | **Yes where the playlist gives a guide.** Without a guide for the channel there is no entry, so the game is not listed. |
| M3U without catch-up attributes | no | n/a | Nothing is shown (no channel has an archive). |
| Stalker | **no**: no code reads an archive flag or builds a catch-up address for Stalker portals (`Stalker*.kt` has no hit for archive, catchup, tv_archive or timeshift; the Stalker items never get a `CatchupInfo`) | n/a | **No.** The tab shows nothing for Stalker channels. Not implemented on purpose (it would need a new Stalker `create_link` archive path: IPTV core, own plan). |

Limits found:

- A game only matches when the guide names the teams in the show title or description (the same limit as Watch Live) and the channel has a guide at all. Channels with a different language title may not match.
- The show is played from **its** start, which can be earlier than the kick-off (pre-match show). The catch-up address has minute resolution.
- The archive window is the provider's (`days`, at most 14 in the app): older games are not listed. The tab offers at most the last 7 days or the longest archive of the playlist, whichever is shorter (`Catchup.maxDays`).
- Cost: a finished game has no entry in `SportWatch.slots` (they hold shows that have not ended), so the tab reads the guide of the sports channels with an archive itself (`EpgFull.get`, cached 10 minutes per channel, Xtream needs one request per channel). **Unmeasured** on a big list; the tab reads at most 120 channels per day, four at a time, off the main thread, and shows matches as they arrive.
- Time zone: the guide and the catch-up address use the provider's time (`Catchup.zone`, handled by `CatchupLogic.url`); the tab does not convert anything.

### Player change

None needed. The existing `AppNav.archiveShow` hand-over (Live TV Archive page) is reused, so the existing archive behaviour is untouched and `PlayerScreen.kt` is **not changed**.

## Changes

(filled in below as the steps are committed)

## Test results

See `WORK_STATE.md` (T-262g entry).
