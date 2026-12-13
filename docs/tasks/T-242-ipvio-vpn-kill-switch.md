# T-242 – IPVIO VPN kill switch

The switch is opt-in in Settings → General → VPN. Android 13 or later is required for route inspection. The selected VPN must be IPVIO's active default network. The guard checks its owner UID, DNS configuration and default routes for both IP families. An explicitly unreachable IP family is permitted when the other family is routed. Route exclusions are refused because they may allow part of the traffic to bypass the tunnel.

Application startup loads the policy before workers or UI can open network connections. Changing it restarts the app and retires the old process first. This also retires sockets opened under the old policy. With protection on, OkHttp uses the VPN's socket factory and DNS, and Media3 uses the matching Media3 OkHttp transport for HTTP and HTTPS. Unsupported network schemes are refused. Local files, cache and phone transfer remain available. The WebView and external trailer actions are disabled while protected because their networking cannot be pinned by IPVIO.

OpenVPN and WireGuard establish and maintain the tunnel normally. The rule covers IPVIO's application network requests. Other apps and VPN gateway setup are outside its scope. The previous network transports are kept when the setting is off.

## Verification

On an isolated Android 14 TV emulator, both the app's shared client and its Media3 data source reached the local HTTP fixture with protection off. With protection on after process restart and no VPN, both failed with the guard's blocked error. The fixture uses no account or VPN credentials. See B-264 and T85.

On the TV emulator with the saved Berlin OpenVPN profile, the setting restarted IPVIO and Android validated the reconnected tunnel. A public H.264 HLS sample started the H.264 and AAC decoders and the tunnel received 10.7 MB during the playback check. After a manual VPN disconnect, Media3 reported the guard's blocked error for the same source while Ethernet remained connected.

The optimized test APK passed build, lint, signature and 16 KiB alignment checks. JVM tests reported 1,704 passed and two skipped. A live WireGuard endpoint, a physical Xiaomi TV and all split-routing and IPv6 configurations still need verification.

The production variant compiled, passed release lint and produced an aligned unsigned APK. The test playlist was removed and the TV emulator was left with its original playlist, the validated Berlin connection and the kill switch off.
