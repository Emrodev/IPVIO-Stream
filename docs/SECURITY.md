# Security

Status of known security items and the current security state of IPVIO Stream.
Source: refactoring audit of 2026-11-11, section 8 (state at commit `b65e838`, tag `V1.3`), updated for T-002.
File references are to `app/src/main/java/com/ipvio/stream/` unless stated otherwise.

Status values: **open**, **partly fixed**, **fixed**.

## 1. Scope

IPVIO Stream is a free, open-source (GPL-3.0) IPTV player for Android TV, Google TV and Fire TV.
It has no accounts and no backend of its own. It does open network connections in these places:

- **Local Wi-Fi:** the phone-remote pages and the Wi-Fi transfer. The TV app runs a small HTTP server on ports 8765–8775 (`PhoneImport.kt:195`).
- **Playlist providers entered by the user:** Xtream Codes, M3U (URL or file) and Stalker/Ministra portals.
- **Optional metadata services with user-supplied keys:** TMDB and OMDb. TheIntroDB needs no key.
- **GitHub Releases:** in-app update check and download.

## 2. Reporting

The repository root has no `SECURITY.md` yet, so there is no documented reporting channel in this repository. This is open item 15 below.

## 3. Known items

| # | Item | Status | Detail | Planned task | Source |
|---|---|---|---|---|---|
| 1 | Phone pages over plain HTTP; server listens on all interfaces; no warning on phone or TV | open | Use only on your own, trusted Wi-Fi. No warning text found in the code | P3 / S3 (warning, new texts in 10 languages) | `PhoneImport.kt:195`, `RemoteUi.kt:64, 73` |
| 2 | Phone setup access code | hardened | New sessions use six random digits. The code still travels over HTTP. | T-252 | `PhoneImport.kt`, `RemoteLogic.kt` |
| 3 | Failed-attempt counter and lock | hardened | Five failures trigger a one-minute lock. Checks, comparison, and updates run under one lock, measured with a monotonic clock. | T-252 | `PhoneImport.kt` |
| 3a | Cross-origin browser submissions and outgoing referrers | hardened | Browser requests marked cross-site or same-site across origins are rejected on pairing-protected routes. Supplied origins must match the request host. Outgoing requests to other origins omit the referrer. Headerless clients still need the pairing code. | T-254 | `PhoneImport.kt` |
| 3b | Encrypted Android phone remote | implemented | The TV QR pins the Android Keystore TLS certificate and carries a one-use pairing token. The native remote uses TLS 1.2 or 1.3 and the TV can revoke its in-memory session. The legacy HTTP browser remote requires explicit activation. | T-256 | `SecureRemoteTransport.kt`, `SecureRemoteTv.kt`, `RemoteUi.kt` |
| 4 | `/listimport` accepted uploads without a code while phone search was active; up to 16 MB reserved per request | fixed | T-002: code required, limit 16 MiB (`MAX_LIST_UPLOAD`), body read in 64 KiB chunks, answer 413 when too large. Test on a TV or Fire TV: pending | done (T-002) | was `PhoneImport.kt:307-312`; audit finding 4 |
| 5 | Backup via HTTP | partly fixed | Full exports with playlists now require a password. Ordinary settings and older files can still be plaintext. | T-241 | `Backup.kt`, `PhoneImport.kt` |
| 6 | Playlist editing over phone HTTP | existing compatibility flow | The paired browser can edit playlist connection details. Use it only on a trusted network. Encrypted setup is available for importing new playlists. | Preserve existing phone setup flows | `PhoneEditLogic.kt`, `RemoteMore.kt` |
| 6 | `Secrets` falls back to plaintext without Android Keystore | partly fixed | A hint exists in the settings, but it shows only when encryption was attempted in the current session. The fallback itself remains | none planned (decision pending) | `Secrets.kt:14-15, 41`, `SettingsHub.kt:1126` |
| 7 | Optional HTTPS-to-HTTP fallback after a certificate hostname mismatch | consent required | IPVIO asks before allowing HTTP for the host. Once granted, requests to that host can carry credentials over plain HTTP. | Keep host consent explicit | `TlsFallback.kt`, `StalkerApi.kt` |
| 8 | API keys in `Config.kt` | fixed | No keys in code. Values come from `secrets.properties` or user input | – | `Config.kt:18-58` |
| 9 | Release APK contains no keys | fixed | Verified for the APK in the repository root at the audit date (version 1.3) | – | audit section 2 |
| 10 | Google TV device OAuth client configuration | known | Drive sign-in and refresh use `BuildConfig.GOOGLE_CLIENT_SECRET` if configured. Google treats installed TV clients as unable to keep a client secret confidential. User refresh tokens are stored separately through Android Keystore encryption. | Use a TV OAuth client and keep server credentials out of the APK | `app/build.gradle.kts`, `DriveSync.kt`, [Google TV OAuth](https://developers.google.com/identity/protocols/oauth2/limited-input-device) |
| 11 | App update | partly fixed (T-015) | HTTPS required for GitHub assets; a custom update URL may use HTTP. Before the installer opens, the app checks SHA-256 (when `update.json` gives one), package name, versionCode and signer certificate against the installed app. The hash only detects damaged downloads (it comes from the same release); the signer check is the real protection. A custom address or the GitHub API fallback has no hash. Not device tested yet (signer check and API below 28 unverified) | device test (T-015) | `AppUpdate.kt`, `UpdateVerify.kt`, `Round17Logic.kt` (`UpdateLogic`) |
| 12 | Parental-controls PIN has 4 digits | open | Lock after 5 failed attempts exists. Decision on a change pending | none planned | `ParentalLogic.kt:20-26` |
| 13 | Cleartext traffic allowed globally | open | Required for IPTV providers. No `networkSecurityConfig` | none planned | `AndroidManifest.xml:36` |
| 14 | Licence terms of TMDB and IMDb data | open | Unverified; to be documented only | PENDING | audit section 8 |
| 15 | No documented vulnerability reporting channel | open | No `SECURITY.md` in the repository root (audit section 6) | maintainer decision | repository root |
| 16 | Xtream backup servers receive the playlist's username and password | open (by design) | Credentials go only to addresses the user entered for that playlist (`HostFailoverLogic.pickGroup`). A backup entered without a scheme becomes `http://`, so with an `https` main server the credentials go over plain HTTP | T-009 follow-up (UI hint, decision pending) | `HostFailover.kt`, `PlaylistStore.kt` |
| 17 | Phone remote keys and wider image sources (T-160) | accepted (maintainer, 8 Dec 2026) | The new api name `key` lets anyone with the 6-digit code navigate the whole app on the TV (D-pad, Back, Play/Pause, areas, colour-key actions) and change the colour key bindings (`ckset`), not only search and start. Limits: only a fixed list of key names, at most about 12 keys per second (`RemoteKeyLogic.Limiter`), keys go only into the app's own window and only while it is in front (`RemoteNav`). The `/r` page may load images from `http:` and `https:` (CSP `img-src`, posters from TMDB or the provider); scripts stay inline only, other pages keep `img-src data:`. The phone's address becomes visible to the poster hosts. Items 1 to 3 weigh more with this change | none planned | `RemoteHub.kt` (`key`), `RemoteNav.kt`, `PhoneImport.kt` (`IMG_REMOTE`) |
| 18 | API keys from the phone remote (T-219) | accepted (maintainer request, 10 Dec 2026) | The phone remote server (`RemoteHub`) now also serves the existing `/keys` page (Setup > "API keys"), so anyone with the 6-digit code on the same network can overwrite the TMDB, OMDb, OpenSubtitles and SubDL keys. Write only: the keys are never sent back to the phone; blank fields keep the stored key. They travel over plain HTTP like everything on the phone pages (item 1). MDBList uses the same write-only flow. Since T-326a the keys form is served only after the code was checked (`GET /keys` shows the code field only, `POST /keys/open` checks it); before, the form was served without a check | none planned | `RemoteHub.kt` (`onKeys`), `PhoneImport.kt` (`/keys`, `/keys/open`, `mergeKeys`), `Config.kt` (`savePhoneKeys`) |

## 4. Follow-ups found in T-002 (not in the audit)

Source: project note `t002_stand.md`.

| Item | Status | Detail |
|---|---|---|
| `/restore` reserves 4 MB up front (after the code check) | open | |
| ZIP parsing in `ListImport.kt` has no size limit | open | |
| Error message „Input incomplete or invalid“ (incomplete or invalid input) is shown for several different cases | open | Better messages need new texts in 10 languages (maintainer decision) |

## 5. Android configuration (facts, not status items)

- `allowBackup=false`, `usesCleartextTraffic=true`, `largeHeap=true` (`AndroidManifest.xml:35-37`).
- `BootReceiver` is exported (`AndroidManifest.xml:39-71`).
- Permissions include `SYSTEM_ALERT_WINDOW`, `REQUEST_INSTALL_PACKAGES`, `SCHEDULE_EXACT_ALARM`, `FOREGROUND_SERVICE_DATA_SYNC` (`AndroidManifest.xml:11-18`).

## 6. Verified baseline

- The release APK for version 1.3 was built without API keys (audit section 2).
- `keystore.properties` and `local.properties` are ignored by Git (`.gitignore:15-19`).

## 7. Not checked

- Known vulnerabilities in dependencies (OSV-Scanner not run).
- mobsfscan not run.
- Android Lint, ktlint and detekt not run.
- No device test of the security items.

## 8. Planned work

Task status is tracked in `docs/REFACTORING-PROGRESS.md` and `docs/tasks/WORK_STATE.md`.

## VPN and DNS (T-049e, T-049f)
- T-241 stores one profile per protocol under Android Keystore protection in `ipvio_vpn`. Without encryption the import fails. Backups exclude both profiles. The VPN phone page accepts password-encrypted exports. T-243 optionally stores the accepted OpenVPN login as a separate Keystore-encrypted record in ipvio_vpn. Exports include only the selected profile. See [automation](tasks/T-243-vpn-automation.md). Routing depends on the provider. Traffic may leave outside the VPN after disconnect. See [setup and limits](tasks/T-241-portable-data-and-openvpn.md).
- Android lockdown exempts the app that provides the VPN. IPVIO's optional kill switch instead binds its application connections and DNS to its own eligible VPN on Android 13 and later. The switch is off by default. It covers IPVIO traffic and leaves other apps and VPN gateway setup outside its scope. See [kill switch](tasks/T-251-ipvio-vpn-kill-switch.md) and [Android lockdown test](tasks/T-250-vpn-kill-switch-feasibility.md).
- Own DNS: plain DNS over UDP sends the names of the visited hosts unencrypted to the chosen server; the https form (DNS over HTTPS) encrypts them. If the server does not answer, the device DNS is used (so the setting cannot lock the app out, but it also does not guarantee the DNS is used). The setting covers the app's OkHttp traffic, not the video stream.

## Login file for an Xtream playlist (T-169, issue #226)
- A playlist can have an optional address of a JSON file with `xtream_server`, `xtream_user` and `xtream_pass` (Settings > Playlists > Edit). The file is read at the start and at every refresh; a changed login goes through the normal address change (checked first, the stored list stays when it fails).
- Address rules (`RemoteConfigLogic`): `https://` always; `http://` only for home-network addresses (private IPv4 ranges, loopback, `localhost`, `.local`, single-label names) and only after the user switched "Allow unencrypted in the home network" on; every other address and scheme is refused. A redirect from https to http is not followed. The file is limited to 4096 bytes; only the four fields are read.
- Open: plain HTTP in the home network can be read or changed by someone on the same network; the file holds the login. This is why it needs the permission. The address is stored encrypted like the playlist list (key `rc_enc_<key>` in the `ipvio` preferences; plain text only on a device without a key store, as for the list). The values of the file are never written to logs or messages.
- The setting is not part of the backup.
