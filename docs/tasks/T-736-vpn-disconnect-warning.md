# T-736 – VPN: warning when the connection drops

Part 2 of 3, builds on T-735. Suggested by a user, ordered by the maintainer on 2026-12-30.
IDs reserved for this task: B-1148, TESTING T736.

## Goal

When the VPN ends without the user having disconnected it, or its server stops answering, the app says so at once.

## Two different cases

1. **Tunnel gone** (another VPN app took over, permission withdrawn, Android ended the service): `GoBackend` calls
   `Tunnel.onStateChange(DOWN)`. Traffic goes on **without** VPN.
2. **Server silent**: WireGuard has no "disconnected" event. The tunnel stays up and all traffic goes into it and is lost; nothing leaks,
   but the app has no internet. Only the statistics show it (`GoBackend.getStatistics`: `latestHandshakeEpochMillis`, rx, tx).
   This also covers a connection that never worked: the page says "connected" today although there was never a handshake.

## Changes

- `VpnLogic.kt` (pure, with tests):
  - "unexpected end" = state goes to down while `wanted` (T-735) is true; not for disconnect, removing, replacing or a running (re)connect;
  - "server silent" from two samples: no handshake within 20 s after connecting although data was sent; or the last handshake is older
    than 200 s while tx grew and rx did not. An idle tunnel without traffic is **not** silent (WireGuard only renews when it sends).
    Use a monotonic clock where possible, and do not warn right after standby.
- `AppVpn.kt`: detection of case 1 in `onStateChange` (runs on another thread; mind the state order), a check every 15 s for case 2 only
  while connected and while the app is in front. One warning per drop; armed again after a successful connection or handshake.
- Window (`AskDialog` or `AppDialog` from `AppWindow.kt`, DESIGN.md), over every screen including the player and Boomer mode:
  - case 1: "VPN disconnected", traffic runs without VPN; buttons "Reconnect" and "Close";
  - case 2: "The VPN server does not answer", the app has no internet at the moment; buttons "Reconnect" and "Close".
  - Playback is not stopped by the window. After closing, the focus is back where it was.
  - "Reconnect" shows the result: connected (toast) or failed (toast with the reason).
- App not in front or in the small picture window: system notification with its own channel, as in `PlaylistExpiry.kt`, only when the
  notification permission is there (no new question for it). The window follows when the user comes back and the VPN is still down.
- `VpnSettings.kt`: the status line shows the silent server instead of "connected".
- No switch for the warning: it only appears for people who use the VPN.

## Not changed

Stored data, manifest, player code (the window sits above the app). No automatic reconnect: decision of the maintainer, later.

## Acceptance criteria

1. VPN on, start another VPN app: coming back, the window is there; "Reconnect" connects again.
2. VPN on, switch the server off or block it: a message within about 4 minutes while something plays; a wrong server after about 20 s.
3. "Disconnect" and "Delete VPN configuration" show no warning.
4. An hour idle on Home, and standby overnight: no false alarm.

## Status

Planned. Ordered by the maintainer. Starts after T-735.
