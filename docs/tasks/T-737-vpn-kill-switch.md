# T-737 – VPN: kill switch for the app

Part 3 of 3, builds on T-735 and T-736. Suggested by a user, ordered by the maintainer on 2026-12-30.
IDs reserved for this task: B-1149, TESTING T737.

## Goal

A switch in the VPN section: when on, **this app** does not use the internet unless the VPN is connected. Off by default.

## What is possible

- An app cannot block the whole device. Android's own "Block connections without VPN" can, but only the user can switch it on, and many
  TV devices do not show that page (**unverified** per device). So this kill switch covers IPVIO Stream only; the text on screen says so.
- While the tunnel is up and the server is silent, nothing leaks already (see T-736, case 2). The leaks to close are: before the tunnel is
  up, after it ended, and work started in the background without the app window.

## Design

- One pure decision in `VpnLogic.kt`: blocked = switch on, configuration stored, and tunnel not up. An unknown state counts as blocked.
  "Continue without VPN" lifts the block until the process ends or the VPN is connected again.
- One gate for all traffic. Two layers, because the app uses several HTTP stacks:
  1. a process-wide `ProxySelector.setDefault(...)` that sends every request to a closed loopback port (127.0.0.1:9) while blocked and
     otherwise asks the previous selector. It covers OkHttp and `HttpURLConnection` (`DefaultHttpDataSource`: player, previews,
     DualView, MediaProbe, downloads, DRM) without a DNS query. OkHttp reads the default selector when a client is **built**, so it must be installed
     before `Net` is used;
  2. an interceptor in `Net.base`, first in the chain, that ends with a clear `IOException`; it also protects against a reused connection.
- Not covered by these and to be closed separately: `AppDns` (UDP socket and its own DoH client), the trailer's WebView
  (`TrailerPreview.kt`: no trailer while blocked), every other direct `Socket`, `InetAddress` lookup or native stack, and external
  players (another app: the hint names this limit). Search the code for all of them and list the result here.
- The tunnel itself must get out: `GoBackend` looks up the server's name with the system resolver and must not be blocked.
- Private addresses given as numbers and loopback stay allowed (phone remote, network folder, home server). Names are blocked.
- On every change of the block: `Net.base.connectionPool.evictAll()` and end running calls that started without the VPN. A stream that
  plays when the tunnel ends must stop; check whether `DefaultHttpDataSource` can go on reading on an old connection and close that.
- Early start: the block must be in force before the first request, also when WorkManager, an alarm or a boot receiver starts the process
  without `MainActivity`. There is no `Application` class. Add a small one (manifest attribute `android:name` of `<application>`, no
  component renamed; watch the `:restart` process and keep the start fast: the switch is a plain value, no key store).
  Verify first that this is the smallest safe way.
- Background work while blocked: fails and retries as with no network. It must not delete data, count a playlist as refreshed, or mark
  streams as dead (`DeadRetry`, dead-stream store).
- Switch stored in `ipvio_vpn` under a new key `kill`, not in the backup.

## On screen

- `ToggleRow` "Kill switch" in `VpnSettings.kt`, only with a stored configuration. Turning it on without a connection connects right away.
  Recommend "Connect when the app starts" in the text; do not switch it on silently.
- Status line while blocked: internet of the app is blocked.
- The window of T-736 gets a second form while blocked: "Reconnect" and "Continue without VPN". It also appears when the start has no
  connection (failed, no permission, automatic connect off). "Disconnect" by hand with the kill switch on: blocked as well, with the same window.
- Removing the configuration switches the kill switch off, so nobody locks themselves out.
- The existing hint in the VPN section says that there is no kill switch. It is a translation key: replace it with a new key, in all
  languages, and remove the old rows.

## Not changed

Default behaviour (switch off = no gate effect), stored formats, player and playlist logic. No new dependency.

## Acceptance criteria

1. Switch off: the app behaves as before.
2. On, VPN connected: lists, pictures, guide, playback, downloads and trailers work.
3. On, another VPN app takes over during playback: the stream stops, the window appears, nothing is loaded until "Reconnect" or
   "Continue without VPN".
4. On, app start with an unreachable server: no request leaves the app except the name lookup and packets of the tunnel; stored lists are visible.
5. On, a download or guide refresh in the background without the VPN: no traffic, no lost data, goes on later.
6. Phone remote still works while blocked.

## Risks

- A missed connection path is a leak. The list of paths belongs into this file and into `docs/SECURITY.md`.
- `ProxySelector` changes every request of the app; with the switch off it must return exactly the previous result.

## Status

Planned. Ordered by the maintainer. Starts after T-736.
