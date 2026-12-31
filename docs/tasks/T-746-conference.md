# T-746 – Sports Hub: conference (several games at once)

Part 5 of the Sports Hub plans T-742 to T-748. Best after T-743 (same background search for channels).
IDs reserved for this task: B-1158, TESTING T746.

## Goal

Choose two to four running games in the hub and watch them side by side.

## Facts from the code (checked 2026-12-31)

- `MultiViewScreen(live, onClose)` (`MultiView.kt`) shows up to four streams, is opened only from Live TV (`LiveTab.kt`) and starts with
  favorites, history and then the list. OK moves the sound, holding OK changes the channel. There is no way from a tile to the full picture.
- Each tile is a `SecondStream` with a small picture and buffer; the tiles start 400 ms apart. Failing tiles show a reason.
- `XtreamApi.maxConnections` holds the allowed connections of the login checked last (0 = unknown). M3U and Stalker give none, and with
  several playlists the number may belong to another one.
- `Mem.tier` tells weak devices (0) from others. How many tiles a given device can decode is **unverified**.
- `HubCtx.play` keeps the open pages of the hub for the way back.

## Changes

### Step 1

- `ConferenceLogic.kt` (new, pure): which games are offered (running, with a channel), the suggested choice (favorites, then popularity),
  one channel per game and no channel twice, the largest number of tiles.
- Largest number: 4; 2 on a weak device; never more than the known connections of the login. Known to be 1: the window says so and offers
  "Try anyway" with 2.
- `SportToday.kt`: a key "Conference" in the head of the Live tab, there when at least two games with a channel are running.
- `ConferencePicker.kt` (new): a window with the running games as rows with a check mark, score and channel, the number chosen, "Start".
- `MultiView.kt`: optional start channels and layout (two tiles or the grid). Without them it is as before.
- Before the start: no other picture may play (live preview). A running recording uses a connection too; the hint counts it.
- `DictT746.kt`.

### Step 2, own pull request

- The score of the game on its tile, from the feed of the hub.
- A tile to the full picture and back to the conference. This also changes "Multi view" of Live TV, so it needs its own decision about the
  key: OK moves the sound today, holding OK changes the channel. Recommendation: OK on the tile that already has the sound opens it large.

## Not changed

`PlayerScreen.kt`, `SecondStream`, the start channels and keys of "Multi view" from Live TV, sources.

## Decisions for the maintainer

1. Name: "Conference". Recommendation: yes; German viewers know the term, the English text can say "Watch several games".
2. The second step and its key.

## Acceptance criteria

1. Two running games with channels: the key is there; with fewer it is not.
2. The chosen games start in the chosen order, the first with sound.
3. More games than allowed cannot be ticked; the window says why.
4. Two games on the same channel never open it twice.
5. Back leads to the Live tab with the cursor on "Conference"; all streams are closed.
6. "Multi view" of Live TV behaves as before.

## Risks

- **High dependence on provider and device.** Many logins allow one connection; some providers block a login that opens too many. So the
  app must not go above a known limit by itself.
- Memory and decoders on a Fire TV stick: test with two tiles first.

## Test steps

JVM: offer, suggestion, limits (unknown, 1, 2, 4, weak device), same channel twice. Device: criteria 1 to 6 on a Fire TV stick and a stronger device, with a login of
one and of several connections.

## Documentation

CHANGELOG, B-1158 (and B-078), TESTING T746, FUNCTIONS.md, DESIGN.md if the picker becomes a shared part, WEBSITE.md.

## Test results

not run

## Status

Needs maintainer approval before implementation.
planned
