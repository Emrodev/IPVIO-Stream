# T-747 – Player: panel with the running games

Part 6 of the Sports Hub plans T-742 to T-748. Best after T-743 and T-745 (channel search, order).
IDs reserved for this task: B-1159, TESTING T747. Touches the player (`CLAUDE.md` sections 5 and 6).

## Goal

While a live channel plays, open a panel with all running games and their scores and switch to one with OK.

## Facts from the code (checked 2026-12-31)

- All arrow keys are taken in the live player: Left = channel list, Right = TV guide, Up and Down = change the channel, OK = controls,
  holding OK = last channel. So the panel needs a key of its own, not a new arrow function.
- Ways that exist for such functions: the button row (`PlayerButtonsLogic.ALL`, optional buttons), the player menu
  (`PlayerMenuLogic.live`), and the colour keys (`ColourKeyLogic.Action` with `player = true`).
- Menus are values of `Panel`; `openPanel`, `closePanel` and `handleBack` do the way back.
- `switchTo(item, src)` changes the channel and sets the list for Up and Down.
- The feed of the hub runs only while the hub is open, and `SportAlerts` asks only for favorites. In the player nobody loads all games.
- `SportData.fetch` stores answers and joins equal requests, so a short-lived loader is cheap to add.

## Changes

- `SportGamesNow.kt` (new): loads today's games of the switched-on competitions **only while the panel is open**, with the intervals of
  `SportFeed`, and ends with it. It shows the last known games at once.
- `SportGamesPanel.kt` (new): the panel at the end of the screen, in the look of the player panels: game, score, minute, channel; the
  running channel is marked; games without a channel are left out. It takes the order of T-745 when that exists.
- `PlayerScreen.kt`: `Panel.GAMES`, one branch that draws it, one call of `switchTo`. Nothing else.
- `PlayerButtonsLogic.kt`: button "Games" (id `games`), off by default like the score overlay.
- `PlayerMenuLogic.kt`: row "Running games" in the live menu.
- `ColourKeyLogic.kt`: action "Running games" (id `pgames`), `player = true`.
- `DictT747.kt`.

## Not changed

All arrow keys and OK, the playback engine, reconnecting, time shift, the channel list, stored button orders, Simple mode (no panel there).

## Decisions for the maintainer

1. Show the button to everyone? Recommendation: no, only in the menu and as an optional button, so the row stays short.
2. Up and Down after switching. Recommendation: they stay in the list used before when the channel is in it; otherwise the channels of the
   listed games become the list.
3. Scores are often ahead of the stream. Recommendation: hide the score of the game on the running channel, show the others.

## Acceptance criteria

1. The panel opens from the menu, the button and a colour key, over the running picture, without a stutter.
2. OK switches to the channel of the game and closes the panel; "last channel" leads back.
3. Back closes the panel only.
4. Archive and films do not offer it. "Live results" off: the panel says so.
5. No request to the results service after the panel is closed.
6. All keys of the live player work as before.

## Risks

- `PlayerScreen.kt` is large and protected: keep the change to the few places above.
- Focus: a list that changes while the cursor is on it (use `SportGamePageLogic.heir`).
- Matching channels must not run on the main thread while a stream plays (`hitsShown`).

## Test steps

JVM: ids and order of buttons and menu, stored choices without the new id, choice of the list for Up and Down. Device: criteria 1 to 6, Fire
TV stick with a 50 fps channel, and touch.

## Documentation

CHANGELOG, B-1159, TESTING T747, PLAYER.md, FUNCTIONS.md, SETTINGS.md, WEBSITE.md.

## Test results

not run

## Status

Needs maintainer approval before implementation.
planned
