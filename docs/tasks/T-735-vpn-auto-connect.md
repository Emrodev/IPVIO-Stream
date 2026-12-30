# T-735 – VPN: connect when the app starts

Part 1 of 3 (T-735, then T-736, then T-737). Suggested by a user, ordered by the maintainer on 2026-12-30.
IDs reserved for this task: B-1147, TESTING T735.

## Goal

A switch in the VPN section (Settings > General, the tab with DNS and VPN): when on, the app connects the stored WireGuard
configuration by itself at every app start. Off by default.

## Facts from the code (checked 2026-12-30)

- `AppVpn.kt` holds the tunnel (`GoBackend`, library `com.wireguard.android:tunnel`), `VpnSettings.kt` the page, `VpnLogic.kt` pure logic.
- There is no `Application` class. `MainActivity.onCreate` runs again when the activity is recreated while the process lives.
- `GoBackend.setState(UP)` with a newly parsed `Config` tears a running tunnel down and builds it again. It waits up to 2 s for the
  service and retries the server's name for up to 10 s.
- `VpnService.prepare()` returns an intent when the permission is missing or another VPN app holds it.
- When the tunnel comes up, connections that are already open break. The first playlist load at the start is in `MainActivity.kt`
  (`PlaylistStore.load(..., startup = true)`).

## Changes

- `VpnLogic.kt`: pure decision "connect at start?" from: switch on, configuration stored, permission there, state, already tried in
  this process, disconnected by hand in this process.
- `AppVpn.kt`:
  - switch stored in the existing file `ipvio_vpn` under a new key `auto` (device setting, not in the backup, existing key `cfg` untouched);
  - `autoConnect(ctx)`, started once per process from `MainActivity.onCreate`, never on the main thread for the key store or the tunnel;
  - `connect()` does nothing when already connected or connecting, also for two calls at the same time;
  - remember whether the user wants the VPN (`wanted`: true after connect, false after "Disconnect" and after removing the
    configuration). T-736 and T-737 build on this value.
- `MainActivity.kt`: the call, and the first network load of the start waits while the VPN is connecting, for at most 8 s. The stored
  list and Home must still appear at once. Without the switch the start is unchanged. Check the start of the last channel as well.
- `VpnSettings.kt`: `ToggleRow` below the connect button, only with a stored configuration. Switching it on asks for the system's VPN
  permission when it is missing; refused: the switch stays off and the existing message is shown.
- No permission at the start: no system window; a short `AppToast` says that the VPN could not connect and names the settings page.
  A failed connection also shows a toast.
- Removing the configuration also resets the switch.
- Say in the description of the switch that requests may go out without the VPN until it is connected (T-737 closes this).

## Not changed

Stored `cfg`, manifest, player, playlist formats, start with the device. No new dependency.

## Acceptance criteria

1. Switch on, start the app: the VPN is connected without a key press; the playlist and playback work.
2. Switch off: the start behaves as before.
3. Disconnect by hand: it stays disconnected until the next app start, also after rotation, Home and back.
4. Wrong or unreachable server: the app starts normally, with a message, after at most 8 s of waiting for the network load.
5. Another VPN app is active: it is not pushed aside, no system window at the start.

## Status

Planned. Ordered by the maintainer.
