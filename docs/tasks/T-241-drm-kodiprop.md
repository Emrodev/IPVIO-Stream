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

## 7. Plan for steps 1 to 3 (for approval, nothing of it implemented)

### 7.1 Design: a side registry, no change to `Item`, cache or player call sites

The stream address is the only thing every player path (main player, PiP, preview) already passes to Media3. So the DRM data is kept in a **registry keyed by the stream address** and read by two hooks that already exist in the player's build, instead of adding a field to `Item` (100,000+ entries, cache v7, database) or changing the six `openStream` callers.

| Option | Verdict |
|---|---|
| A. New `Item` field + `PlaylistCacheIO` v8 + `CatalogWriter` column | Rejected: storage format change, memory on large lists, every cache is rewritten. |
| B. Put the data into the address (e.g. a `#drm=` suffix) | Rejected: changes `IdAlias.idOf` and entry ids, which would break favourites, progress and history. |
| **C. Side registry in its own encrypted file, read by the player at open time** | **Recommended.** No format of an existing file changes, only entries that have DRM lines cost anything, the six `openStream` callers stay as they are. |

### 7.2 Steps (each its own commit, in this order)

1. **Parser (`Models.kt` `entries()`, IPTV core).** In the `#` branch, two extra `startsWith` tests (`#KODIPROP`, `#EXTVLCOPT`); matching lines go into a small list that exists only while such lines are present, and is reset together with `info`/`name` after the address line. On the address line, if the list is not empty, a new callback `onDrm(url, lines)` runs; `DrmPropLogic.fromLines` and `vlcHeader` turn them into a `DrmEntry` (spec and headers). No change to `Entry`, `Item`, ids, kinds, groups or the T-108 counting. Cost for lists without such lines: two failed prefix tests per tag line (to be measured against the T-108 benchmark, `t108a-db-measure.py`, not on a device).
2. **Registry (new `DrmRegistry.kt` + pure `DrmRegistryLogic.kt`).** Map `stream address -> DrmEntry`. Filled by the parse of a playlist (replaces that playlist's earlier entries, so a refreshed list drops removed ones), read at play time. Stored in its own new file, encrypted with `Secrets` like the MDBList key, **not** in `Backup.kt` `NAMES`, **not** in sync or phone transfer (keys are secrets, same decision as T-211), removed with the playlist and by "Remove keys". Loaded lazily once, held in memory (only DRM entries). **To check before coding:** how other per-playlist files follow the profile suffix `_p<ID>` (`ProfileStore`/`Store`); the new file must follow the same rule.
3. **Player hooks (no change to `PlayerScreen.kt` call sites, `PlayerStream.kt` unchanged).**
   - DRM: a `DrmSessionManagerProvider` set with `setDrmSessionManagerProvider` on the existing media source factory (`NonIdrHlsMediaSourceFactory` already forwards it to both delegates). For a `MediaItem` whose address is in the registry it returns a `DefaultDrmSessionManager` for the key system's UUID with a license callback; for every other item it returns the default (`DrmSessionManager.DRM_UNSUPPORTED` behaviour as today). Widevine and ClearKey with a license URL: `HttpMediaDrmCallback` with the license headers. ClearKey with inline keys: `LocalMediaDrmCallback(DrmPropLogic.clearKeyLicense(keys))` (**unverified** with Media3 1.11.1, step 4 of section 3 stays a device spike).
   - Headers: `PlayerUaHttp.wrap` (a `ResolvingDataSource`) adds the registry's `Origin`, `Referer` and `User-Agent` for requests to the same host as the entry's address, so manifest and segments get them; a header already set is kept. The playlist's identifier still applies when the entry gives no `User-Agent`. **Unverified:** that segments and license requests of the SIC example are on the same host (the license is a key in the line, so no license request; segments are on the same CloudFront host as the manifest).
   - The `playUrl` of a DRM entry is the address from the list, so the registry lookup uses the same string (Stalker and Xtream addresses are not affected: they carry no such lines).

### 7.3 Files

New: `DrmRegistryLogic.kt`, `DrmRegistry.kt`, `DrmPlayback.kt` (provider and callbacks), tests `DrmRegistryLogicTest.kt`, `DrmEntryParseTest.kt`. Changed: `Models.kt` (entries + one callback), `PlaylistStore.kt` (hand the parse's DRM entries to the registry, remove with the playlist), `PlayerScreen.kt` (one line: set the provider where the factory is built; protected, approved plan needed), `PlayerUaHttp.kt` (header lookup), `DrmPropLogic.kt` (small `DrmEntry` type), docs (SECURITY.md item for keys, PLAYER.md, FEATURES.md, register B-259, TESTING T83, CHANGELOG).

### 7.4 Tests

- JVM (run here): parse of the issue's two entries and of a list without DRM lines (same result as before), a tag line without address is dropped, several entries, reset between entries, registry replace and remove, host match, header precedence.
- Not testable here: Gradle compile of the Media3 classes (`DefaultDrmSessionManager`, `HttpMediaDrmCallback`, `LocalMediaDrmCallback`: names and signatures **unverified** against 1.11.1 until the maintainer builds), Widevine on a device.
- Register entry B-259 with device steps from section 5; `behaviour-check` marker on the provider line.

### 7.5 Risks and mitigations

| Risk | Mitigation |
|---|---|
| Parse speed on a 220k list | Prefix tests only on tag lines, no allocation without DRM lines; measure with the T-108 tool before and after |
| Compile errors in the Media3 code (no Gradle here) | Smallest possible surface, three classes of Media3, steps committed separately so the maintainer can build after each |
| Keys leak | Encrypted file, excluded from backup, sync, transfer, diagnostics and logs; test that `toString` of the entry hides keys |
| Wrong DRM choice (Widevine L3 on a TV) | Only the key system the entry names; failure shows the existing "format" message; no silent fallback |
| Playback of normal channels changes | Provider returns the default for every address not in the registry; B-259 step 3 checks it |

### 7.6 Decisions needed from the maintainer

1. Approve option C (side registry) and the three steps, including the one-line change in `PlayerScreen.kt` (protected area).
2. Keys excluded from backup, sync and phone transfer (recommended) or included.
3. Do `#EXTVLCOPT` headers apply to non-DRM entries too (recommended yes, same plumbing, but it changes requests of existing playlists that carry such lines), or only to DRM entries?
4. Stop after step 2 if the Media3 spike (inline ClearKey) fails on the device, and ship Widevine / ClearKey-with-license-URL only.
