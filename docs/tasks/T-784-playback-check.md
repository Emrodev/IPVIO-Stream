# T-784 – Playback check

The plan was first committed as T-783; `dev` took that number for another task meanwhile.

**Step A (the check) is built. Step B ("Adjust automatically") is not.** Code read on `dev` at `1b4e7ada`; line numbers refer to that commit.

## Goal

From the player options the user can check why a channel or film stutters. The check says whether the provider, the internet
or the player is the likely cause. "Adjust automatically" tries other settings for a few minutes (for a film also other
versions of it) and reports what worked best. Nothing is kept until the user presses "Apply".

## Result of the analysis

The check alone fits into a menu entry, a panel and new files. **"Adjust automatically" does not**: it needs more changes in
`PlayerScreen.kt` than a menu entry. The task says to stop after the plan in that case. Reasons:

1. **Only `PlayerScreen` can change the version.** The running source is its local state `cur` (the quality panel does
   `cur = cur.copy(url = …)`). Giving the player another address from outside would leave `cur` on the old one, and the
   reconnects, the source switch and the saved position would then work with the wrong address.
2. **The existing recovery would disturb the trial.** `switchSource` (line 461) changes the source after 3 rebuffers in
   2 minutes, for films by default. The measured version would change in the middle of its own measurement.
3. **A trial would save things without "Apply".** While a stream plays, `PlayerScreen` writes by itself:

   | Written | Where | Effect of a trial |
   |---|---|---|
   | Continue watching, with the address `cur.url` | `saveProgress` (719, 744), every 5 s | the tried version becomes the one to resume |
   | Learned buffer level | `learnBuffer` (1138), `bufferPlayback` (1222) | stutter of a trial raises the buffer for later titles |
   | Learned 4K limit | `note4kTrouble` (475) | after two times "Automatic" plays at most Full HD |
   | Broken links | `DeadLinks.fail` (1109), `DeadLinks.ok` (1123, 1427) | a tried version is marked as broken |
   | Picture quality of the title or channel | `QualityStore.put` (1022), `LiveQuality.put` (1017) | badge of another version |

4. **Settings are saved as soon as they are set, and some are read only when the player is built.** The setters of
   `PlaybackPrefs` and `AppSettings` always write. The buffer size and the sound mode are read in `buildMainPlayer`, and
   the player is built once per screen (line 114).

## Signals that exist today

| Signal | Source | Reachable without `PlayerScreen` |
|---|---|---|
| Rebuffers, waiting time, dropped frames, fatal errors | `PlaybackSummary` (`PlaybackStatsListener`), only when a playback has ended | yes, for earlier playbacks; no address or title is kept |
| Interruptions of a film with buffer level | `MovieBufferLog` (T-719) | private in `PlaybackSummary` |
| Bitrate, byte limit, most seconds buffered | `OnDemandLoadControl.reportBps`, `reportLimitBytes`, `reportMostUs` | through the load control |
| Seconds buffered now, dropped frames, codec, size | `player` (as in `PTechOverlay`) | yes |
| Repeated stutter | `StallLogic`, 3 in 2 minutes; list `stalls` | no, local state |
| Retries, reconnects, ends by the server | `retries`, `stallWatch`, `liveEnds` | no, local state |
| HTTP status of an error | `httpStatusOf(e)` in `onPlayerError` | with a listener of its own, from then on |
| Connection limit refused | `LiveRecoverLogic` (T-674), `LiveTimeshift.limited` | partly |
| Picture stands while sound goes on | `FrozenPictureWatch` (T-674) | no |
| Server reachable or not | `HostFailover.health` | yes, only servers of an Xtream playlist |
| Device offline | `DeviceCaps.online` | yes |
| Stalls at the live edge (HLS) | `LiveEdgeLogic.memory` | yes, memory only |

Existing reactions that must stay as they are: retries and the stall watchdog (T-222, T-235, T-543), the queued live copy
(T-267), own fallback channels (T-532), the restart of a frozen picture (T-674), the automatic buffer (T-069e).

**Missing: a signal that separates the provider from the internet.** Both look the same in the player: too little data
arrives. Nothing in the app measures the speed of the line. Media3's bandwidth estimate is not used today; for a live
channel it would show at most the rate at which the provider sends (**unverified**).

## Changes

Proposed, in this order. Paths under `app/src/main/java/com/ipvio/stream/`.

### Step A: the check

- New `PlaybackCheckLogic.kt` (no Android imports): signals in, cause and reasons out.
- New `PlaybackCheck.kt`: collects the signals for about 60 seconds while the stream plays; memory only.
- New `PlaybackCheckPanel.kt`: panel with `PSimplePanel` and `PPanelRow`.
- `PlayerMenuLogic.kt`, `PlayerScreenTypes.kt`: id and panel of the entry "Playback check", next to "Technical info".
- `PlayerScreen.kt`: the menu row and the panel call, nothing else.
- New dictionary file for the texts, loaded in `Lang.kt`; `PlaybackCheckLogicTest.kt`.

Draft of the rules. The limits are proposals, **not measured on a device**:

| Seen | Likely cause |
|---|---|
| Device offline | internet |
| HTTP 401, 403, 404, 429 or 5xx, connection limit, stream ended by the server again and again | provider |
| At least 60 dropped frames a minute while several seconds are buffered; decoder error; picture stands while sound goes on | player (this device) |
| Buffer runs empty, no server error, other playbacks of the same playlist were smooth | provider, this channel or version |
| Buffer runs empty, no server error, nothing to compare | provider or internet, **cannot be told apart**; the panel says so |
| Nothing noticeable in the minute | no problem found; check again while it stutters |

### Step B: "Adjust automatically" (needs approval)

- New `PlaybackTrialLogic.kt` (no Android imports): which candidates, in which order, how long, and "what worked best".
- New `PlaybackTrial.kt`: runs one candidate after the other on the one player, so never a second connection.
- `Playback.kt`, `ReadAhead.kt`, `VideoDecoderSwitch.kt`: values for the running trial that are not saved.
- `PlayerScreen.kt`, beyond the menu entry:
  1. a callback that changes the source, like the quality panel does, and one that opens the same source again;
  2. a guard at the start of `switchSource`, so nothing else changes the source during a trial (the frozen-picture restart, line 1444, may switch to the software decoder: count that as a failure of the candidate);
  3. guards at the writes in the table above; the position is still saved, with the address from before the trial;
  4. the trial ends, and everything returns to the state before, on "Cancel", Back, another channel or episode, and when the
     app goes to the background.
- With no trial running, every guard is off and the player does what it does today.
- New `PlaybackTrialLogicTest.kt`.

Candidates, only those that fit the cause and the device:

| Candidate | Film, episode | Live | Stored by "Apply" today in |
|---|---|---|---|
| Other version, same language | yes | quality versions of the channel | film, series: `ipvio_variants`; channel: **no place exists** |
| Larger read-ahead (T-719) | where supported | no | `read_ahead`, all titles |
| FFmpeg decoder for H.264 | H.264 only | H.264 only | `ffmpeg_h264`, all titles |
| Tunneled playback | no | yes | `tunneling`, all live channels |
| Larger buffer | see decision 4 | see decision 4 | `buf_mode`, all titles |

Draft of the comparison: first the state as it is, then each candidate, 45 seconds each from the first picture, at most
4 candidates (about 4 to 5 minutes with loading). A fatal error rules a candidate out. Then the smaller share of waiting
time wins, then fewer dropped frames, then the better quality. The present state wins a tie and small differences. If the
present state did not stutter in its turn, the result says that the comparison is not reliable.

## Decisions

The maintainer left all five to the assistant (2027-01-02, "decide yourself"). The recommendations below apply: step A first
and alone; step B later as its own pull request with the four changes in `PlayerScreen.kt`; no new storage.

1. **May `PlayerScreen.kt` get the four changes of step B?** Without them "Adjust automatically" cannot be built safely.
   Recommended: yes, as its own pull request after step A.
2. **What does "Apply" keep for a live channel?** There is no stored "preferred quality" per channel, and no decoder or buffer
   setting per title. Recommended: no new storage. The quality of a channel then stays until the channel is changed,
   and the panel says that the other settings apply to all titles. Alternative: a new storage entry per channel, which is a
   storage format change and needs its own approval.
3. **Is "provider or internet, cannot be told apart" acceptable?** Recommended: yes, for the first version. Alternative: one
   timed download from a host the app already uses. That is no new host, but a new kind of request to it.
4. **The larger buffer cannot be tried on the running player.** Recommended: name it as a suggestion that was not tried, with
   its own "Apply". Alternatives: build the player anew during the trial, or make the load control changeable. Both are
   larger changes to the player core.
5. **Should step A be built first, on its own?** Recommended: yes. It is useful alone and shows on real devices whether the
   rules are right before anything is adjusted automatically.

## Not changed

- Retries, reconnects, source switch and fallback channels outside a running trial.
- Playlist sources, EPG, `HostFailover`, network hosts.
- Names and keys of SharedPreferences, file names, backup keys.

## Acceptance criteria

1. "Playback check" stands in the player options of a live channel, a film and an episode.
2. The result names one cause with the reasons seen, or says that none can be named.
3. Without "Apply", these are the same after a trial as before: settings, learned values, broken links, the version stored
   for the title and the address in Continue watching.
4. During a trial only one connection to the provider is open.
5. Leaving the trial in any way brings back the source and the settings from before.
6. Without a running trial the player behaves as before (B entries of T-222, T-267, T-489, T-532, T-543, T-674).
7. No request goes to a host the app did not use before.

## Risks

- Player core: a guard that stays on after a trial would switch off the source change. It must depend on the running trial only.
- Each candidate reconnects. A provider with one connection may refuse while it still counts the old one; such a refusal must
  not count against the candidate.
- Stutter comes and goes. 45 seconds can be too short, so the result is a hint and not a proof.
- The server state of `HostFailover` is saved during every playback, in a trial too. It says whether a server answers and is
  not a result of the trial.
- Live with the rewind buffer on: the player reads from the device, so its buffer says little about the provider.

## Documentation

With the code, not with this plan: `CHANGELOG.md`, `docs/BEHAVIOUR-REGISTER.md` (B-1198), `docs/WEBSITE.md` (pages about stutter and the player), `docs/PLAYER.md`, `docs/FEATURES.md`, `docs/TESTING.md`.

## Step A as built

- New: `PlaybackCheckLogic.kt`, `PlaybackCheckPanel.kt`, `DictT784.kt`, `PlaybackCheckLogicTest.kt`.
- `PlayerScreen.kt`: the menu row, its action and the panel call (three places), nothing else. `PlayerMenuLogic.kt`,
  `PlayerScreenTypes.kt`, `Lang.kt`: the entry and its texts. `PlayerMenuLogicTest.kt`: the new entry in both menus.
- `PlaybackSummary.kt`, `PlaybackSummaryLogic.kt`: the time a playback ended, in memory, so that only the last 30 minutes count.
- `DownloadStore.kt`: `isDownloaded`; a finished download never blames the provider or the internet.
- Different from the draft: recent playbacks can also point to the internet, when playbacks of the own provider and of another
  server both had trouble. A short wait together with many dropped frames counts as the device, repeated waits do not.

## Test results

- `testDebugUnitTest` with `dev` at `4d105c56` merged in, run in the cloud session: 5796 tests, 0 failed, 3 skipped.
- `behaviour-check.sh`, `ui-check.sh`, `focus-check.py`, `untranslated-check.py`, `protected-check.sh`: no findings.
- Not run: Android Lint, release build, a picture of the panel, device test.

## Device steps

Step A (Android TV or Fire TV, and once on a phone):
1. Smooth channel: player menu, "Playback check". The seconds count down, the picture goes on. Result: no problem found.
2. Back during the check: the menu is there, the cursor on "Playback check". Open it again: it starts from the beginning.
3. Channel that stutters: the result names interruptions and a cause. OK on "Check again" runs it once more.
4. Pull the network cable or switch the Wi-Fi off during the check: the internet connection is named.
5. 4K film on a weak device that drops frames: this device is named.
6. Pause, then check: not enough playback for a result.
7. Finished download, network off: no problem found.
8. Settings and Continue watching are the same before and after.
9. Large text, Arabic or Hebrew, and a phone upright: nothing is cut off.

Step B, when it is built: run "Adjust automatically" on a film with several versions and leave with Back (everything as
before); again with "Apply" (the film starts with that version); change the channel during a trial.

## Status

Step A implemented, **not device tested**. Step B planned, not started; best after the device steps of step A.
