# T-744 – Sports Hub: record a game

Part 3 of the Sports Hub plans T-742 to T-748. IDs reserved for this task: B-1156, TESTING T744.

## Goal

"Record" in the menu and on the page of an upcoming game, with the planned recordings that exist since T-707.

## Facts from the code (checked 2026-12-31)

- `PlannedRecordings.asking = channel to EpgEntry` opens the window `PlanRecordingHost`; `MainActivity` hosts it, so it is not tied to the TV guide.
- The window needs a channel and a show with start and end. It warns when two recordings overlap, and only plans what starts later than 30 s from now.
- `SportWatch.Hit` holds the channel, the reason and the title of the show, but **not its times**. `SportLogic.Slot` has them (`prog`).
- `PlannedRecLogic.MINUTES` ends at 30 minutes after the show. A planned recording has a fixed end.
- HLS streams cannot be recorded (`FUNCTIONS.md`; the player asks `TapLogic.tappable`). Planned recordings of Stalker channels: **unverified**.
- Planned recordings themselves are not device tested yet (T-707): the start from standby is the open risk.

## Changes

- `SportWatch.kt`: `Hit` carries the show (`EpgEntry?`), filled from the slot.
- `SportRecordLogic.kt` (new, pure): the offers for a game. A channel with a guide entry gives that show. A channel without one (assigned
  by hand or matched by name) gives an entry made from the kick-off: title of the game, length by sport.
- Suggested lengths without a guide entry: soccer 2 h, basketball and ice hockey 3 h, American football and baseball 4 h, others 3 h.
- Suggested extra time after a game: 30 minutes instead of the general value, still changeable in the window.
- `SportHub.kt` (`HubGameMenu`) and `SportMatch.kt` (action row): "Record", for upcoming games with a channel. Several channels: a list,
  the best match first. A game that is planned already shows "Cancel recording".
- `LiveSettingsUi.kt`: the window takes the suggested extra time; `MINUTES` gets 45 and 60 at the end.
- Channels whose address is not recordable are left out where the address already tells it.
- `DictT744.kt`.

## Not changed

`ipvio_plannedrec` and its format, `Recorder`, `RecordService`, manifest, the window opened from the TV guide apart from the two longer times.

## Decisions for the maintainer

1. Follow the end of the game, so that extra time and overrun are not cut off? Recommendation: **not in this step**. It needs the running
   app and the results service during the recording. 30 to 60 extra minutes cover most cases. Own task after the device test.
2. Record a running game? Recommendation: not here; the player has "Record" for that.

## Acceptance criteria

1. Upcoming game with a guide entry: "Record" opens the window with the right channel, show and times.
2. Two channels: the list appears and the chosen one is planned.
3. Channel without a guide entry: title and length come from the game, the window shows both.
4. The planned recording stands in Settings > Live TV & guide and can be cancelled there and on the game.
5. No channel, running or finished game: no "Record".
6. A recording planned from the hub starts and ends like one from the TV guide.

## Risks

- One connection per login: recording while watching can fail. The existing hint covers two recordings, not recording and watching; add one line.
- A postponed game is recorded at the old time. Say so in the documentation.
- Depends on the device test of T-707. Do that one first.

## Test steps

JVM: offers per sport and channel state, times over midnight, planned state. Device: criteria 1 to 6, one recording with the TV in standby.

## Documentation

CHANGELOG, B-1156 (and B-1117), TESTING T744, FUNCTIONS.md, WEBSITE.md.

## Test results

not run

## Status

planned
