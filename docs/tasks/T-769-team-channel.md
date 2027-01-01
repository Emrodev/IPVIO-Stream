# T-769 A channel given to a team for good (#676)

## Problem
Some providers have one channel per club, mostly without a TV guide. A channel could only be chosen by hand for one game, so the team
page had no way to it.

## Cause
Nothing linked a team and a channel: `SportFix` (`ipvio_sportfix`) is keyed by game.

## Change
- `SportTeamLinkLogic.kt` (new): key of a team, stored text, finding the channel again, suggestions.
- `SportTeamChannel.kt` (new): "Watch" and "Assign channel" on the overview of the team page, and the channel window.
- `SportLeague.kt`: `SportHubFavs.links` with the new key `links` in `ipvio_sporthub`; the row on the team page.
- `SportChannelPicker.kt`: the channel row of the window is used by both windows (`internal`).
- `DictT769.kt`, `Lang.kt`: one new text. All other texts existed.

## Decisions (answers to the open questions of the issue; not confirmed by the maintainer)
1. **Per playlist or global?** One link per team and sport, per profile, not per playlist. The channel is looked up in what is loaded now, so
   it survives reloads, another login and a switch between playlists that name the channel alike. Limit: with two providers that name it
   differently, the link of one shows as not there in the other, and choosing again replaces it.
2. **Channel off outside match times:** "Watch" is always offered and nothing is tested beforehand; the player shows its usual error.
3. Stored: channel id, name and category. **Not the stream address** (it holds the login, and the link is part of the backup).
4. Finding it again: same id and name; same name in the category; same name anywhere; same id and category when one name holds all words of
   the other. Quality words ("HD", "FHD", "4K" ...) do not count. A provider that gives an old id to another channel does not open that one.
5. Auto-suggest: channels named like the team stand first in the window. Nothing is linked without the user.
6. The link is independent of "Favorite". It is the user's own data like the teams: part of backup, sync and profile removal; "Reset all
   settings" keeps it.
7. The list of the player (up/down) is the category of the linked channel.

Not done: a linked channel is not added to the channels of the team's games (game page, "Watch live", alerts). The issue asks for the team view.

## Acceptance
B-1186.

## Risks
- The suggestion and the lookup by name depend on the provider's channel names.
- The team page needs the results service (as before), so the link is reached only with live results on.
- A channel in a hidden category is not in the list the hub gets, so it shows as not there.

## Test results
- JVM: `SportTeamLinkLogicTest`, `DictT769Test`, and the Sport, dictionary, backup and coverage tests: 1,068 run, 0 failed.
- Key runs with Robolectric (TV): Down from the tabs reaches "Assign channel"; choosing keeps the cursor there; "Watch" starts the channel
  with its category as list; when "Watch" goes away under the cursor, the button next to it takes it; "Remove assignment" works.
  Pictures on TV and a phone width were looked at.
- Not run: Android Lint. Touch on a real device, playback of a real channel, backup and restore on a device: not tested.

## Device steps
1. Live results on. Sports Hub > Teams (or a league table) > a Premier League club.
2. Down from the tabs: the cursor is on "Assign channel". OK: channels named like the club stand first. Pick one.
3. "Watch" and the channel name are there. OK on "Watch": the channel plays; up/down zaps within its category; Back returns to the team page.
4. Close the app, open it again, reload the playlist: "Watch" is still there.
5. "Choose another channel" > "Remove assignment": only "Assign channel" is left.
6. Switch to a playlist without that channel: "The assigned channel is not in this playlist right now." with its name; switch back.
7. Back up, remove the link, restore: the link is back.
8. Phone: the same with taps, upright and in landscape.

## Status
Done in code and checked on the JVM and on Robolectric. Open: device test; the maintainer's confirmation of the decisions.
