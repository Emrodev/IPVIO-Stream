# T-242 – Plex library as a source for Movies and Series (issue #298) – plan only

**Status:** plan, waiting for the maintainer's approval. No code. Approval is required before implementation (CLAUDE.md section 6: authentication, secrets handling, new network code, large change to the IPTV core, visible effect on users).

**ID note:** first drafted as T-240; renumbered to T-242 because the 4K-category task (#220) holds T-240 (B-258, B-259, TESTING T81, T82) and #217 holds T-241. Checked across all remote branches on 13 Dec 2026: T-242 is not used by a task file; the branch `claude/issue-217-playlist-cache` lists T-242 only as its "next free" note. Reserved here: T-242, B-260, TESTING T83. Re-check before merging.

**Issue text:** the body of #298 only contains the placeholder `@/tmp/plex-body.md`; the wish itself is the title ("Plex library as a source for Movies and Series", labels `enhancement`, `wishbox`). Scope below is derived from the title. **Unverified:** what the requester expects (Live TV is not part of Plex; remote access vs. home network only). See open questions.

## Goal

A user can add a Plex Media Server as a source. Its movie and TV-show libraries appear in Movies and Series like playlist content, can be played, and keep the app's watch progress, favourites and metadata. Live TV and DVR of Plex are out of scope.

## Analysis (read in the code, 13 Dec 2026)

- A source is one string per playlist (`PL(name, url)` in `PlaylistStore`, stored encrypted as `lists_enc` via `Secrets`). Xtream and M3U are plain addresses. A Stalker login is `stalker:PORTAL#mac=…` (`StalkerLogic.Source.encode`).
- Stalker is the closest model for a login source: its items carry a placeholder address `stalker://KEY/live|movie|series/HEX`; the real play address is requested only at play time (`StalkerApi.resolve`, called from `PlayerScreen.kt:920`, `DualView.kt:111`, `LivePreview.kt:125`); series episodes are fetched when a series is opened (`LazySeries.kt:58`). Because of the placeholder no time-limited address or secret lands in the item cache or in the playlist cache files.
- `Item` (`Models.kt`) has `id, kind, title, year, url, logo, group, episodes, tmdb, added`. Plex provides all of these (including the TMDB id in the Guid list), so metadata matching and "added" sorting can work.
- The app already stores account tokens encrypted with the Android Keystore: Trakt (`TraktAuth.kt`: `Secrets.encrypt(...) ?: return false`, stores nothing without a keystore) and the WireGuard config (`AppVpn.kt`: refused without keystore, device-level file, not in the backup). The playlist list itself falls back to plain text without a keystore (`Secrets.plainFallback`, shown as a hint in `SettingsHub.kt:1720`).
- `AndroidManifest.xml` has `usesCleartextTraffic="true"` (needed for IPTV panels); there is no network security config in `res/xml`. A Plex server on the home network is normally reached by plain `http://192.168.x.x:32400` or by its HTTPS name `*.plex.direct`.
- Backup/transfer: `PlaylistStore.exportLists` puts every source address into the transfer and sync data (format 1 plain between own devices, format 2 inside the encrypted part). Anything stored in a source string therefore travels there.
- Phone-remote pages use plain HTTP on the local network (CLAUDE.md section 10, known open item); entering a long token there exposes it on the LAN.
- Diagnostics: `Diag.note`/`Diag.report` write to a log the user can share. Plex addresses carry `X-Plex-Token` as a query parameter by default; this must never reach `Diag`.
- Plex API facts below are from general knowledge of the public Plex API and are **unverified** against a live server; the first subtask must verify each against a real server before code is written: plex.tv PIN sign-in (`POST https://plex.tv/api/v2/pins`, user enters the code at plex.tv/link, poll until `authToken`), server discovery (`GET https://plex.tv/api/v2/resources` with local, remote and relay connections), library calls (`/library/sections`, `/library/sections/{id}/all`, `/library/metadata/{ratingKey}/children`), JSON via `Accept: application/json`, token accepted as the header `X-Plex-Token` as well as the query parameter.

## Options compared

| | A. Plex account sign-in (PIN, token) | B. Server address + token typed by the user | C. Local server without a token |
|---|---|---|---|
| How | App shows a code, user enters it on plex.tv/link on a phone; app polls plex.tv, gets a token, lists the user's servers and picks one connection | User types `http://host:32400` and pastes the `X-Plex-Token` (found in Plex Web's XML view) | User enables "allowed without authentication" for the LAN in the server settings; app uses only the address |
| Effort | High: PIN flow, server discovery, connection choice, token refresh/revoke | Medium: no plex.tv calls, but a long token has to be typed (remote page is plain HTTP) | Low code, but rarely possible |
| Security | Token is created for this app and can be revoked in the Plex account ("Authorised devices"). No password in the app. plex.tv over HTTPS. Server connection can be HTTPS (`plex.direct`) | The token is the account token the user copied from the browser; if copied wrongly into logs or chat it gives account access. Typed over the plain-HTTP phone page. Not revocable per app | No authentication at all on the LAN; anyone on the network reads the library. Needs a server setting most users do not have. Not recommended |
| TV usability | Good (no typing, same as Trakt sign-in) | Poor | Good, if available |
| Works away from home | Yes (remote and relay connections) | Only with a reachable address | No |

**Recommendation: A**, the plex.tv PIN sign-in, chosen as the most careful option. A is the only option where no secret is typed or pasted, the token belongs to this app and can be revoked by the user, and plex.tv traffic is HTTPS. Option B is kept as a possible later addition for users without a plex.tv account only after a separate approval; option C is rejected.

## Token and secret storage (design)

1. The Plex token is stored only as the same kind of file as the Trakt token: a device-level SharedPreferences file (new, e.g. `ipvio_plex`; **new storage, needs approval**), value encrypted with `Secrets.encrypt`. **No plain-text fallback**: if `Secrets.encrypt` returns null (no keystore), nothing is stored and the user sees an error (same behaviour as `TraktAuth.save` and `AppVpn.save`). This is stricter than the playlist list on purpose.
2. The token is **never part of the source string**, of `PlaylistStore.exportLists`, of `Backup.kt` (`NAMES`), of the Drive sync, of the Wi-Fi transfer, of caches or of the item `url`. The source entry holds only a non-secret reference (server id, library ids). After a restore on another device the user signs in again (stated in the UI and in the docs).
3. Items carry a placeholder `plex://SERVERKEY/movie|series/RATINGKEY`. The real play address is built at play time (as `StalkerApi.resolve`). The token travels as the HTTP header `X-Plex-Token`, added in the existing Media3 request wrapper (`PlayerUaHttp`-style `ResolvingDataSource`) and in the image loader only for the Plex host, **not** as a query parameter, so it does not appear in URLs, logs, crash text, caches or the "copy stream address" actions. If a call is only possible with the query form (to be verified), the address is built in memory only and is removed from every log and from the diagnostics (`Diag`).
4. Poster images (Coil) get the header through an OkHttp interceptor limited to the chosen server host. The token is never sent to any other host. Redirects to another host drop the header.
5. Sign-out removes the file and the cached library; the Plex "Authorised devices" entry stays until the user removes it (documented).
6. Pin the plex.tv client identifier: one random id per install (new key in the new file), not derived from the device, not the account name.

## Subtasks

Each subtask is one change set; 240-1 is a precondition for all others. Dependencies: 240-1 → 240-2 → 240-3 → 240-4 → 240-5 → 240-6.

### T-242-1 Verify the Plex API on a real server (no app code)
- Files: this task file (results), optionally a mock under `docs/testing/mock/` (T-236 pattern, test-only).
- Reason: every API fact above is unverified. Record the real answers (PIN, resources, sections, metadata, parts, header-only token) with fake data before code depends on them. Maintainer or a tester needs a Plex server and account; the assistant cannot reach one here.

### T-242-2 Token store and sign-in (PIN flow)
- `PlexAuth.kt` (new): PIN request, polling, save/load/sign-out, like `TraktAuth.kt`. Reason: keep token handling in one place, no plain-text fallback.
- `PlexAuthLogic.kt` (new, no Android imports): PIN answer parsing, polling state, validation of the answer. Reason: testable on the JVM (CLAUDE.md section 17).
- `SettingsHub.kt` or `SettingsExtra.kt` (existing Trakt rows are the model; exact file to be confirmed in analysis step): row "Plex" with Sign in / Sign out and the code display. Reason: user entry point.
- `AppSettings`/prefs: only the new device-level file; no change to `ipvio_settings`.

### T-242-3 Server and library selection
- `PlexApi.kt` (new): `resources` request, connection choice (prefer HTTPS `plex.direct`, then local HTTP, then relay), `/library/sections`. Reason: one place for network code.
- `PlexLogic.kt` (new, pure): connection ranking, section filtering (movie and show only), placeholder address encode/decode. Reason: JVM tests.
- `AddPlaylistScreen.kt` and `AddFlowLogic.kt`: a fourth mode next to M3U, Xtream, Stalker (`ModeTab`, phone and TV variants). Reason: the maintainer's add flow.
- `PlaylistLogic.kt`, `PlaylistEditDialog.kt`, `PhoneEdit.kt`/`PhoneEditLogic.kt`: recognise the new source kind for edit and display (`PhoneEdit.kt:44` is the pattern). Reason: existing lists must not mis-classify the new entry.

### T-242-4 Load the library into the catalogue
- `PlexApi.kt`: paged `/library/sections/{id}/all` for movies and shows, seasons and episodes on open. Reason: large libraries; same lazy rule as Stalker series.
- `PlaylistStore.kt` (load path around line 1440, where `StalkerApi.write` is called): new branch building `Item`s. This is the IPTV core; change kept to a single additional branch, no refactor. Needs approval (section 5/6).
- `LazySeries.kt`: episode list for `plex://…/series/…` (line 58 is the Stalker case). Reason: seasons only when a series is opened.
- `Models.kt`/`SeriesKeyLogic.kt`: only if a new placeholder form needs a rule like `SeriesKeyLogic.kt:27`; otherwise unchanged. Reason: series detection by address.
- `PlaylistCacheIO.kt`: unchanged format; verify that placeholders (no token) are what is cached.

### T-242-5 Playback
- `PlexApi.resolve` (new): placeholder → real part address; direct play first, no transcoding in the first version. Reason: simplest, no quality or codec decisions.
- `PlayerScreen.kt:920`, `DualView.kt:111`, `LivePreview.kt:125`: add the Plex branch next to the Stalker one. **Protected area (player core), needs explicit approval.** Smallest possible change: one `when` per call site.
- `PlayerUaHttp.kt`: add the `X-Plex-Token` header for the Plex host only. Reason: token in header, not in URL.
- `PlayerUaLogic.kt`: identifier for the Plex source (`PlayerUaLogic.kt:20` and `:41` are the Stalker cases). Reason: servers log the client.
- Subtitles and audio tracks: first version uses what the container offers; Plex external subtitle streams are a follow-up.

### T-242-6 Documentation, tests and register
- Tests under `app/src/test/java/com/ipvio/stream/`: `PlexAuthLogicTest`, `PlexLogicTest` (pure logic, synthetic data, no real names or tokens).
- `docs/BEHAVIOUR-REGISTER.md` B-260 (sign-in, add source, play, sign-out), `docs/TESTING.md` T83, `docs/SECURITY.md` (token storage, backup exclusion), `docs/FEATURES.md`, `docs/PRIVACY.md` (plex.tv is contacted; what is sent), `CHANGELOG.md`, this task file, `docs/tasks/WORK_STATE.md`.
- New UI texts: German key plus 16 languages in a new `DictT240.kt`, registered like `DictT238` (translation keys are protected; the maintainer decides wording). English labels only in repository text.

## Affected files (summary, reason in the subtasks)

New: `PlexAuth.kt`, `PlexAuthLogic.kt`, `PlexApi.kt`, `PlexLogic.kt`, `DictT240.kt`, two test files.
Changed (small): `PlaylistStore.kt`, `LazySeries.kt`, `PlayerScreen.kt`, `DualView.kt`, `LivePreview.kt`, `PlayerUaHttp.kt`, `PlayerUaLogic.kt`, `AddPlaylistScreen.kt`, `AddFlowLogic.kt`, `PlaylistLogic.kt`, `PlaylistEditDialog.kt`, `PhoneEdit.kt`, `PhoneEditLogic.kt`, the settings file with the Trakt row, `Lang.kt` (registration).
Not changed: `Backup.kt` `NAMES`, existing SharedPreferences names and keys, `Secrets.kt`, Manifest components, phone-remote routes, existing `Dict*.kt` strings. `AndroidManifest.xml` needs no new permission (internet is already used).

## Acceptance criteria

1. Signing in shows a code; after entering it on plex.tv/link the app shows the signed-in state and lists the user's servers. No password or token is typed in the app.
2. A Plex source with a movie and a show library adds Movies and Series entries with title, year, poster and added date; Xtream, M3U and Stalker sources keep working unchanged.
3. A movie and an episode start playback on the TV and on the phone layout; progress, "watched" and favourites work like for other sources.
4. On a device without a keystore the sign-in is refused with a clear message and nothing is stored.
5. After a backup export, Wi-Fi transfer or Drive sync, a search of the exported data for the token finds nothing; the restored source asks for a new sign-in.
6. The token does not appear in: item addresses, playlist cache files, the diagnostics log, the "load report", copied stream addresses, toasts.
7. The token is sent only to plex.tv and to the chosen server host; with a redirect to another host it is not sent.
8. Sign-out removes the token and the cached Plex library; the source entry stays and asks to sign in.
9. A 5,000-title library loads without an ANR (paged, off the main thread) and with bounded memory.

## Security risks

| # | Risk | Mitigation (in the plan) |
|---|---|---|
| S1 | Token in plain text on a device without keystore | No fallback for this token (like Trakt and VPN); sign-in refused |
| S2 | Token ends up in backup, transfer, Drive sync or the playlist list | Own device-level file, not in `Backup.kt` `NAMES`, not in the source string; check by search in the test steps |
| S3 | Token in URLs, logs, diagnostics, caches (Plex default is a query parameter) | Header-only use; placeholders in caches; `Diag` redaction test; verify in T-242-1 that header-only works |
| S4 | Plain HTTP to a LAN server exposes the token to anyone on the network (`usesCleartextTraffic="true"` is app-wide) | Prefer HTTPS `plex.direct` connections; use HTTP only when no HTTPS connection exists and tell the user; never use the plex.tv account token over HTTP to a non-LAN address |
| S5 | Token sent to the wrong host (redirect, relay, addresses from the resources list) | Header added only for the chosen host; ignore redirects to other hosts; validate that addresses from plex.tv are http(s) and not link-local/loopback surprises |
| S6 | Malformed or malicious server/plex.tv answers (huge JSON, wrong types) | Size and item limits, strict parsing in the pure logic, tests with broken input (CLAUDE.md section 10 input validation) |
| S7 | PIN flow: code shown on the TV is entered by the user on a phishing page | Show the exact address `plex.tv/link`; code valid minutes only; explain in the UI |
| S8 | Token stays valid after the user thinks they signed out | Sign-out also calls the plex.tv "sign out" for the app's token if the API allows (verify in T-242-1); otherwise the docs tell the user to revoke the device in the Plex account |
| S9 | Server certificate on LAN HTTPS (`plex.direct` names) not trusted by the default store | Use the normal system trust; no custom trust manager, no "accept all" (do not weaken security to make it work). If a case fails, show the error |
| S10 | Third-party data (titles, posters) shown in profiles with parental control | Reuse the existing age-rating logic; check that Plex content ratings are mapped or the source is treated as unrated (open question) |

## Other risks

- Large change to the IPTV core and the player (three call sites): the smallest-change rule applies; the maintainer must approve. Regression guard: `.claude/scripts/behaviour-check.sh` plus the register entries for Movies, Series, Stalker and playback.
- Plex API changes without notice; responses differ between server versions. Mitigation: T-242-1 on at least two server versions if possible; unknown fields ignored.
- Direct play of files the device cannot decode (no transcoding in the first version). Documented limit.
- Two kinds of "watched" (Plex server state and the app's own progress) can differ; the first version does not write back to Plex.
- Maintainer cannot test here: the assistant has no Gradle, no device and no Plex server (CLAUDE.md section 3). All device steps go to the maintainer.

## Open questions

1. Does the requester want only the home network, or also remote access? (Decides whether relay connections are needed.)
2. Approve option A (PIN sign-in) as the first stage, and keep B as a later separate decision?
3. May a new device-level preferences file (`ipvio_plex`) be added (storage change, section 6)?
4. May the player core get the three small Plex branches (`PlayerScreen.kt`, `DualView.kt`, `LivePreview.kt`)?
5. Should the token be excluded from backup/sync as planned (user signs in again after a restore), or does the maintainer want it inside the encrypted part of device sync (format 2)? The plan recommends exclusion.
6. Which Plex server versions and libraries (movies, shows, anime, multiple users, managed users with a PIN) must be supported? Managed users and shared servers use other tokens (unverified).
7. Is a Plex server available for the maintainer to test, and may a fake-data Plex mock be added under `docs/testing/mock/` (T-236 pattern)?
8. Should Plex titles appear mixed with other sources in "Movies" (the multi-playlist mode, `MultiLogic`) or only when the Plex source is the active list?
9. Is writing watch state back to Plex wanted later? (Not in this plan.)
10. Wording of the new UI texts (translation keys are the maintainer's decision, section 5).

## Documentation needed

`docs/SECURITY.md`, `docs/PRIVACY.md`, `docs/FEATURES.md`, `docs/BEHAVIOUR-REGISTER.md` (B-260), `docs/TESTING.md` (T83), `CHANGELOG.md`, `docs/tasks/WORK_STATE.md`.

## Test results

None. Plan only; nothing was built or run. Checks run for this change: see the report (english-check on this file).
