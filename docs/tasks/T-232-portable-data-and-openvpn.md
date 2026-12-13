# T-232 – Portable data, reliable playback and built-in OpenVPN

The goal is to keep provider credentials out of resume history, make recovery safer and connect to a provider directly from IPVIO. This work starts from dev at 72576b33. It is an unreleased test build.

## Try OpenVPN

1. Install the fasttest APK alongside the regular app. It has a separate data directory and shares the test application ID with other test builds.
2. In Settings → General → VPN, select OpenVPN. Pick the provider's self-contained `.ovpn` file from the device. Use a provider you trust.
3. For password profiles, enter the provider's VPN username and password. Choose Connect and approve Android’s VPN prompt. Use Disconnect before replacing a profile or switching to WireGuard.
4. Verify the provider's expected egress address and DNS on the device. A connected status alone cannot verify which traffic the provider routes. There is no kill switch. [Automatic start and remembered logins](T-234-vpn-automation.md) are optional. Traffic can leave outside the tunnel if it drops.

The initial scope is one saved profile per protocol. Use UDP or TCP with a routed TUN interface, up to 256 KiB. Include the provider’s CA inline with `remote-cert-tls server` or `verify-x509-name`. Use the provider’s exact certificate identity where offered. The server role alone trusts any server certificate signed by that CA. Use the private CA supplied for that VPN. Fingerprint-only profiles are unsupported. If needed, use an inline client certificate and an unencrypted client key. External files, TAP, scripts, locked private keys and interactive challenge flows are unsupported. Some pushed options, including DNS over HTTPS or TLS and excluded routes on older Android versions, can fail the connection. Credentials entered for OpenVPN are session-only unless Remember credentials is enabled. The provider file itself may contain a private key. Keep the original file safe.

### TV without a file picker

Install the same test version on an Android phone. Import the profile locally on the phone and select Encrypted phone transfer. Choose a long unique transfer password of at least eight characters and export `ipvio-vpn.json`. On the TV select the matching protocol, open Encrypted phone transfer, enter the same password and start Wi-Fi import. Scan the TV code on a trusted network, type the four-digit code and send the encrypted JSON. Never send a provider file to a web page. The phone page uses HTTP. The transfer password belongs in IPVIO on each device.

## Changes and risks

- PortableLogic, Store, LiveSync, Backup, SyncLogic and Profiles remove the resume URL from stored and transferred history, preserve progress, keep device PIN settings local and clear more profile stores on deletion. MainActivity and DetailScreen wait for current episodes when resuming a cold series. An unavailable episode needs a provider refresh.
- AddPlaylistScreen, TransferUi and SettingsHub use password-protected full exports. Ordinary settings-only files remain readable. Old plaintext files can still be imported and may contain credentials. Existing copies outside IPVIO are unchanged. Restore checks the 4 MiB limit and preference encoding before writing a safety copy. A device write failure across several stores can still require manual undo.
- PhoneImport and the phone entry points use a per-start code, bounded concurrent clients and an Android 17 permission gate. Only the VPN and full backup payloads get the new encryption. Other LAN forms still need trusted Wi-Fi.
- DriveLogic and DriveSync follow the server's acknowledgement range and require completion before recording success. PlayerScreen, PlayerLogic and PlaybackDiagnosis distinguish media errors and guard delayed retries. No Xiaomi-specific cause was established.
- AppVpn, VpnSettings, OpenVpnLogic, OpenVpnService and the native bridge add OpenVPN 3 Core beside WireGuard. Android Keystore protects saved profiles. The native build uses NDK 27.0.12077973 and CMake 3.22.1. The first build fetches pinned source archives and checks SHA-256. See app/src/main/cpp/CMakeLists.txt and licenses/THIRD_PARTY_NOTICES.md.

## Android lint follow-up

MobilePrefs now guards the Android 9 cutout API explicitly. Header and LoadingOverlay use the current configuration locale. BrowseScreen, PlayerGuide and PlayerPanels remember focus requesters while reusing the navigation maps. LiveTab and SettingsHub use their existing one-time initializers directly. ListImport and XtreamLogic use escaped Unicode byte order marks. MainActivity keeps a narrow RestrictedApi suppression for Android's dispatchKeyEvent override so unhandled TV keys still reach the superclass.

## Certificate verification

OpenVPN 3 Core 3.11.8 can pass a null hostname when using a VPN-specific certificate policy. Mbed TLS 3.6.8 required an explicit choice here, and a valid profile failed during TLS negotiation. CMake overlays the pinned TLS header with the source in `licenses/OpenVPN3-server-identity.inc`. The insertion applies only when Core supplies no hostname and has enabled CA verification plus server EKU or an X.509 identity rule. The original hostname path, CA validation and Core certificate callbacks remain active. The source addition and notices ship in the APK.

## Acceptance and verification

Run the debug JVM tests, build debug and fasttest, verify APK signatures, and follow B-252 through B-255 in the behaviour register. Check both bundled protocols on a TV before release. Verify consent denial, login failure, revocation, disconnect during connection, routing, DNS, a network change and resuming a series after restart. Also test a legacy backup and a partial Drive upload.

### Local results

- 1,697 tests passed across 256 JVM suites, with two optional measurements skipped and zero failures. The behaviour register check found all 713 markers. Debug lint passed with 387 warnings and 26 hints. These results cover the development branch, which has additional tests compared with the earlier main branch review.
- The generated browser page rejected raw and renamed provider profiles and forwarded only the encrypted envelope fields in a local JavaScript test. A loopback POST test of PhoneImport with PortableLogic accepted the encrypted fixture and rejected raw content, an incorrect pairing code and a wrong password.
- The native host check negotiated UDP and TCP with a local OpenVPN 2.7.10 server using temporary certificates. Core received the pushed address, route and DNS, and rejected both the wrong CA and a wrong X.509 name. It recognized a password profile, requested socket protection and stopped on cancellation.
- Repeat on macOS with `bash tools/openvpn-smoke/run.sh` and JDK 17+, CMake 3.22, Ninja, OpenSSL 3, OpenVPN 2.7 and Xcode command line tools. To reuse an existing host build, pass the absolute path of its dylib. The server binds to loopback with a null device. The client uses a socket pair to stand in for Android's TUN descriptor.

Physical device, live provider, routing and Drive checks are pending. Some added VPN messages still use English.
