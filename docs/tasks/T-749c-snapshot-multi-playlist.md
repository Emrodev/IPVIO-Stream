# T-749c – Fast start with several playlists

Step c of the plan "Home at once at every start" (approved by the maintainer on 2026-12-31). B-1163, TESTING T749c.

## Goal

Home shows its rows about 1 s after opening the app also with several playlists shown at the same time, and changes them once.

## What changed

- `HomeSnapshotLogic`: the header's "hidden" field gets one more pseudo code `~with:<hash>` for several playlists (order, each
  playlist's key, languages and content choice). Same file name, same format version, no preference change. A file of one
  playlist stays valid; an older app version ignores a file of several.
- `PlaylistStore`: the snapshot is written and read with several playlists; Home holds it until the further playlists are read
  from their stored copies (at most 10 s, not without a stored copy); deleting a playlist deletes every snapshot.
- `HomeScreen`: keeps the snapshot during that wait; clicks wait for the list; no tile counts over such a snapshot.

## Decisions taken during implementation

- "No stored copy: not at all" is read as: Home does not wait. The snapshot still shows at the first frame.
- The snapshot is written only when the list holds every shown playlist. A playlist that cannot be loaded at all therefore keeps
  the fast start of this combination off.
- Tile counts are left out over a snapshot of several playlists: only the main playlist's counts are stored.

## Acceptance criteria

Fire TV stick, compiled build, median of 5 cold starts: two playlists, Home rows at most 1.5 s after the start; the rows do not
change twice; a playlist that is no longer shown leaves no title on Home. Parental control, private categories and the content
choice hide the same titles as before.

## Device test steps (**not run**)

1. Show two playlists at the same time, stay on Home for 15 s, force-stop the app.
2. Start it 5 times: rows at once, no skeleton, no crash. They change at most once; no moment with the first playlist only
   (watch for a title of the second playlist that disappears and comes back).
3. Settings > Diagnostics > Log: "home snapshot read" and "Speed U1: ... (snapshot)".
4. Press OK on a card of the second playlist as soon as the rows show: a message says that the playlist is still loading, then
   the page of this title opens. A series that exists in both playlists has the sources of both.
5. Switch the second playlist off, restart: none of its titles on Home, at no moment.
6. Switch it on again, set it to "Movies & series only" (content types), use the app for 15 s, restart: none of its channels show.
7. Switch parental control on with an adult title of the second playlist on a row, restart: it is not shown.
8. Delete one playlist, restart: no row of it; the next start after that is fast again.
9. One playlist only: the start as before (B-289).

## Risks

- A longer wait until the merged list is on screen when reading the further playlists is slow: limited to 10 s.
- Focus during the hand-over: not checked on a device.

## Test results

See the pull request.

## Status

Implemented, not device tested.
