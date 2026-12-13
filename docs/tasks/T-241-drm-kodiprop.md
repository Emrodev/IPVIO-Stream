# T-241 DRM lines in M3U playlists (KODIPROP drm / drm_legacy)

- **Issue:** #347 "Improve DRM support with updated guidelines" (reporter asks for the Kodi InputStream Adaptive properties `#KODIPROP:inputstream.adaptive.drm` and `#KODIPROP:inputstream.adaptive.drm_legacy`).
- **Branch:** `claude/issue-347-drm` (from `dev`). No pull request, no GitHub comment (maintainer instruction).
- **Status:** PARTLY DONE. The line parser exists and is tested. It is **not wired** into the playlist parser or the player. The user-visible request (encrypted channels play) is **not met yet**.
- **Decision (maintainer delegated):** do only what is proven and needs no new dependency; document the rest.

## 1. Finding (read from the code and the guideline)

| Question | Answer |
|---|---|
| Is there DRM code in the app? | **No.** No `MediaItem.DrmConfiguration`, no Widevine or ClearKey code anywhere in `app/src/main`. The only DRM mentions are `NonIdrHlsMediaSourceFactory.setDrmSessionManagerProvider` (forwarding to the delegates) and a comment in `LiveStills.kt`. So the issue is a **new feature**, not an update of existing DRM support. |
| What does the M3U parser do with the lines? | `Models.entries()` keeps `#EXTINF`, `#EXTGRP` and the address. Every other `#` line (`#KODIPROP`, `#EXTVLCOPT`) is skipped. `Item` has no field for DRM or request headers. |
| How is a stream opened? | `openStream()` in `PlayerStream.kt` calls `MediaItem.fromUri(url)` unless the caller passes an item. Media3 is 1.11.1 with the DASH module (`app/build.gradle.kts`), so DASH `.mpd` addresses like the issue's examples are playable when they are not encrypted. |
| Do the guidelines demand a code change? | Yes for the issue's goal: the guideline defines how a playlist hands DRM settings to the player. They are Kodi-specific (valid for Kodi v21+/v22), the app only borrows the line syntax. |
| What the guideline says (https://github.com/xbmc/inputstream.adaptive/wiki/Integration-DRM) | `drm_legacy` = `key system \| license URL or KID:key pairs \| headers (a=b&c=d, URL encoded)`. `drm` = JSON, key = key system, value = `priority`, `license{server_url, keyids, req_headers, ...}`. Key systems: `org.w3.clearkey`, `com.widevine.alpha`, PlayReady, Wiseplay, `none`. Widevine needs a license server URL. ClearKey needs keys or a license URL when the manifest has none. |

## 2. Done

- `DrmPropLogic.kt` (pure Kotlin, only `org.json` and `java.net.URLDecoder`): reads `#KODIPROP` lines (`drm` wins over `drm_legacy`), picks the supported key system (ClearKey, Widevine) with the lowest `priority`, reads license URL, KID/key pairs and license headers, reads `#EXTVLCOPT` `http-user-agent`, `http-origin`, `http-referrer`, builds the W3C ClearKey license JSON from inline keys. Input is checked: line length, 16 keys at most, 32-digit hex ids, header names and values (no line breaks). Nothing is logged.
- `DrmPropLogicTest.kt`: 18 tests (both examples of the issue, priority, headers, bad input, limits, ClearKey JSON, base64url).
- No dependency added. No stored format, backup key, preference or manifest component touched.

## 3. Not done (open) and why

| # | Step | Why not done | Needs |
|---|---|---|---|
| 1 | Keep the DRM and header lines per entry while parsing (`Models.entries`) | Hot path of 100,000+ entries (T-108 speed work); IPTV core (protected, CLAUDE.md section 5) | Approved plan |
| 2 | Store the data: `Item` field, cache (`PlaylistCacheIO` v7), database (`CatalogWriter`) | Storage format change (section 6). Option to avoid a format change: a small side map entry id to DRM spec in its own file, only for entries that have a DRM line | Approval, choice of storage |
| 3 | Build the `MediaItem` with `DrmConfiguration` and send the headers (`PlayerStream.openStream`, every caller that opens an entry) | Player core (protected). Only ClearKey with a license URL and Widevine with a license URL map directly to `MediaItem.DrmConfiguration` (`setLicenseUri`, `setLicenseRequestHeaders`). | Approved plan |
| 4 | ClearKey with inline keys | **Unverified** how Media3 1.11.1 takes inline keys through `MediaItem.DrmConfiguration` (a `data:` license URI is not read by the default HTTP data source; a custom `MediaDrmCallback` returning `DrmPropLogic.clearKeyLicense` is the likely way, not tested). Needs a spike on a device. | Device spike |
| 5 | Widevine on Fire TV / Android TV | Depends on the device (Widevine level L1/L3), not testable here | Device test with the reporter's list (`M3UPT.m3u`, "DRM test" group) |
| 6 | PlayReady, Wiseplay, `none` (HLS AES-128), `force_single_session`, `req_data`, wrappers, `init_data`, certificates | Not needed for the issue's examples; not supported by the app's player | Separate task if wanted |
| 7 | Request headers (`#EXTVLCOPT`) for normal, non-DRM channels | Same plumbing as step 1 to 3; also useful on its own (not verified whether the app handles it today: no code reads these lines) | Same plan |

## 4. Risks

- Keys are secrets of the playlist owner. They must not be logged or put in the diagnostics report. `DrmPropLogic` never prints values; the later wiring must keep that.
- The app is a player for playlists the user brings. Playing a stream whose key the user provides is the same as the reference player (Kodi). No circumvention code is added.
- The Kodi guideline is for Kodi v21/v22 behaviour; the app implements only the line syntax and the fields listed above.

## 5. Test steps (device, for the later wiring)

1. Add the reporter's list `https://raw.githubusercontent.com/LITUATUI/M3UPT/main/M3U/M3UPT.m3u` as an M3U playlist.
2. Open the group "DRM test", play "SIC (DRM)" and "SIC (DRM legacy)". Expected after steps 1 to 3 and 4 are done: both play. Today: no change, both fail like any unsupported stream.
3. Play a normal channel of the same list: no change.
4. Settings > Diagnostics must not show key values.

## 6. Checks

- Run: `DrmPropLogicTest` 18/18 (kotlinc 2.0.21 from the Gradle lib folder, JUnit 4.13.2, `org.json` 20240303 from Maven Central; not Gradle). 
- Not run: Gradle, Android Lint, device.
