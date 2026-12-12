# T-240 – Issue #309: Stalker live channels do not play (connection failed / HTTP 401)

Status: **analysis and plan only. No app code changed.** Branch `claude/issue-309-stalker-live` (from `dev` at `1ff60c7`).
The change needs the maintainer's approval first (CLAUDE.md sections 5 and 6: player and IPTV core).

## Goal

A Stalker portal loads (11,160 live channels, movies, series); movies and series play, live channels fail with
`ERROR_CODE_IO_NETWORK_CONNECTION_FAILED` and `ERROR_CODE_IO_BAD_HTTP_STATUS (HTTP 401)`. Find out whether T-235 already
covers live Stalker channels and whether a gap is left.

## Analysis (from the code on `dev`; nothing reproduced, no portal available)

1. **Where the address comes from.** `PlayerScreen.kt` (`LaunchedEffect(cur.url)`), `LivePreview.kt` and `DualView.kt` call
   `StalkerApi.resolve` right before playing. It asks the portal for `create_link` with the MAC cookie, the MAG
   `User-Agent`, `X-User-Agent` and the bearer token (`StalkerApi.call`, lines 47-52). The portal answers with the real
   stream address. Since #309 says "the app gets an address", this step works.
2. **What the player sends to that address.** Since T-235 (`PlayerUaHttp.wrap`, merged as #353, **not in v1.5.7**) every
   Media3 request gets a `User-Agent` chosen by `PlayerUaLogic.forStream(streamUrl, sources, version)`. It matches the
   **host of the stream address** against the hosts of the shown playlists. For a Stalker playlist the host is the
   **portal** host (`hostOf("stalker:<portal>#mac=…")`). If the stream host equals the portal host the value is
   `StalkerLogic.UA` (MAG). `PlayerUaLogicTest.stalkerPortal_getsMagIdentifier` tests only that case.
3. **Gap A (User-Agent).** Stalker `create_link` normally returns an address on a *stream server* (often another host or
   port than the portal; sometimes behind a redirect). That host matches no playlist, so `forStream` returns the **VLC**
   value, not the MAG value. A stream server that checks the box identifier (as the portal does) refuses it. Before T-235
   the value was `Dalvik/…`, so T-235 does not make this case worse, and it does not fix it either.
   `HostFailover` backup groups do not help: a Stalker login has no backup servers.
4. **Gap B (cookie / token).** The player never sends the `mac=…` cookie or the session token to the stream address
   (`PlayerUaHttp` adds only `User-Agent`). Real boxes send the cookie to the stream server on many portals. Not
   confirmed for this portal.
5. **Gap C (link lifetime).** The address from `create_link` is valid only briefly (comment in `PlayerScreen.kt`). Any
   reconnect, stall retry or `LiveTap` reopen reuses the old address and can get HTTP 401 once the token has expired. Movies
   are less affected because they open once; live channels re-open on every zap and after every drop.
   Not confirmed; the Diagnostics log of 1.5.7 should show whether the 401 comes at the first request or after a while.
6. **Why movies work and live does not (hypothesis, unverified).** Movies and series may be served by a server that
   checks only the address; live streams by one that also checks the User-Agent, cookie or token.
7. **`LiveTap` (live buffer).** T-235 changed `LiveTap.open` to `PlayerUaLogic.forStream` too, so the live buffer has gap A
   as well. `LiveTimeshift.wanted` is used when the buffer setting is on.
8. **PlaylistStore note in WORK_STATE** (follow-up "line ~1576 calls `XtreamApi` with the Chrome value instead of
   `uaFor`"): on `dev` the line is not at 1576; every `XtreamApi(client, …)` call but line 1387 (fallback `UA` when no
   context) already uses `uaFor`. This is an **Xtream** path and has nothing to do with #309. Not touched.
9. **Not a Stalker problem:** the `OutOfMemoryError` in the report (heap normal later; unrelated).

## Plan (needs approval; ask the maintainer first)

Question for the maintainer: may a Stalker stream request carry the Stalker identity (items 1-2) and may the player
re-resolve an expired Stalker link (item 3)? Both touch `PlayerScreen.kt` / the IPTV core.

- **Step 0 (no code, needs the reporter):** the box model chosen in the Stalker entry; whether the portal works with the
  same MAC in another app; 1.5.7 Diagnostics line "Stalker … (reason), model …". Without this we do not know which of
  A, B, C applies. (`StalkerApi.resolve` already stores a masked `lastDetail`.)
- **Step 1 (smallest, pure logic):** in `PlayerUaLogic`, remember the Stalker origin of the *resolved* address. When
  `StalkerApi.resolve` returns a stream address for a Stalker item, register its host as a Stalker host (in-memory set
  in a `*Logic.kt` object, cleared when the playlist changes). `forStream` then returns `StalkerLogic.UA` for that host.
  Files: `PlayerUaLogic.kt`, `StalkerApi.kt` (one call after a successful resolve), test `PlayerUaLogicTest.kt`
  (stream on another host than the portal gets the MAG value; other playlists are unchanged). Register entry B-258.
- **Step 2 (only if step 0 shows it):** add the `Cookie: mac=…` header for those registered Stalker hosts in
  `PlayerUaHttp.wrap`, with the same `StalkerLogic.cookie(mac)`. The MAC must never reach logs or the Diagnostics text.
- **Step 3 (only if step 0 shows 401 after a while):** in `PlayerScreen.kt` re-run `StalkerApi.resolve` when a Stalker
  live channel fails with HTTP 401/403 or a connection error, once, instead of re-opening the old address. This is a
  larger player change; own plan and approval.
- Rollback: each step is a separate commit; steps 1 and 2 only add a header for hosts that came from a Stalker resolve,
  so Xtream, M3U and Stalker movies on the portal host keep their current behaviour.

## Affected files if approved

`PlayerUaLogic.kt`, `StalkerApi.kt`, `PlayerUaHttp.kt` (step 2), `PlayerScreen.kt` (step 3), `PlayerUaLogicTest.kt`,
`docs/BEHAVIOUR-REGISTER.md`, `docs/PLAYER.md`, `docs/IPTV.md`, `CHANGELOG.md`.

## Risks

- A MAG User-Agent sent to a CDN that expects VLC could break a portal that works today; limit it to hosts that came
  from a Stalker `create_link` of the same playlist.
- The cookie holds the MAC; it must not be logged or shown (CLAUDE.md section 10).
- Unverified: all three gaps. No portal or box was available.

## Acceptance criteria (after approval)

- Test: a stream address on another host than the portal gets the Stalker identifier when it came from that portal.
- Test: Xtream, M3U and unknown hosts keep the VLC or app value (existing `PlayerUaLogicTest` unchanged and green).
- Device: the reporter's portal plays a live channel; Stalker movies, series and zapping still work.

## Test results

None. Analysis only. Gradle, unit tests and device were not run. Behaviour check and protected check: see
WORK_STATE entry.

## Device test steps (for the maintainer, after step 1 or 2 is built)

1. Add a Stalker playlist with a portal whose live streams sit on another host than the portal address.
2. Open a live channel; it must play. Zap five channels; Back to the list.
3. Open a Stalker movie and a series episode; both must still play.
4. Settings, Diagnostics: no `HTTP 401` line for the live channel; no MAC or token in any line.
5. Open an Xtream and an M3U channel; both still play.
