# T-250 – VPN kill switch feasibility

## Result

IPVIO's player and VPN services share an Android application UID. Android's system lockdown exempts the VPN application so that it can communicate with its server. Enabling Android always-on support alone would leave IPVIO's own network traffic unprotected when the tunnel drops. The Android TV image also has no activity for Android's VPN settings. [Android VPN implementation](https://android.googlesource.com/platform/frameworks/base/+/64e8db802cd7/services/core/java/com/android/server/connectivity/Vpn.java) · [Android VPN guide](https://developer.android.com/develop/connectivity/vpn#always-on)

The Android 14 TV emulator confirmed the UID exemption. Two temporary test APKs both received HTTP 200 from a local server with lockdown off. With system lockdown enabled for the VPN fixture and no tunnel established, the other package received a connection error while the VPN package still received HTTP 200. This was an isolated emulator with synthetic traffic and no production credentials.

A separate probe established a dummy VPN and identified it by VPN transport and owner UID. An HTTP connection explicitly bound to that network timed out while the dummy tunnel was active. After its file descriptor was closed, a second request bound to the saved VPN network failed with a socket exception. Direct HTTP reached the loopback-hosted test server both before the tunnel was established and after it was closed. This establishes that explicit binding can fail without falling back to the device's ordinary route. The test did not cover the production player or either production VPN engine.

## Implementation path

An IPVIO-only control needs to tie the app's requests and DNS resolution to the Android network for the selected IPVIO tunnel and refuse network work while that tunnel is unavailable. Android offers network-bound HTTP connections and socket factories. Connections on an invalidated network must fail and stay on that network until the app has a replacement. Gateway connections used by the VPN engine need to retain access to the underlying network. [Android Network API](https://developer.android.com/reference/android/net/Network)

Cover playback, previews, recordings, downloads and provider requests, including their retries and redirects. A local file or offline cache can still be read. Enabling a guard also needs to retire any connections opened before it was enabled. Test startup, process restart, tunnel loss, reconnection and switching between OpenVPN and WireGuard. Include both IP families, DNS, IPv4-only and split-tunnel profiles, and traffic initiated from background work before the main activity starts.

The app's current VPN behaviour and support declarations are unchanged. Keep the kill switch off the feature list until the application paths pass the failure tests. Playback changes are deferred to the final pass.
