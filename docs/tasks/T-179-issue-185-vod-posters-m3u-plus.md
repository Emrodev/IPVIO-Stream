# T-179: VOD posters fall back to initials with an m3u_plus playlist (issue #185)

**Status:** analysed (read only). No code changed. Cause not settled; needs data from the reporter.
**Issue:** #185, "VOD (Movies & Series) posters and images fail to load with m3u_plus playlist, while Live TV works fine". No app version given. No TMDB or OMDb key configured.

## Goal

Find out why movie and series covers show the placeholder with initials while Live TV logos load. If the app behaves correctly (provider sends no usable logo), say so and stop.

## Findings (read on `dev`, 3438273)

1. **Where the VOD poster comes from.** `PosterCard` (`Components.kt:189-208`): `img` is the TMDB poster if metadata exists (`m?.poster`), else `item.logo` once `st.done`. Without a TMDB key `MetaRepo.enabled()` is false (`Meta.kt:183`), so `done` is true at once (`Components.kt:63-65`) and the card uses `item.logo` only. `item.logo` is the `tvg-logo` attribute of the `#EXTINF` line (`Models.kt:734, 747, 754`; for a series, the logo of its first episode line). The initials come from `ArtPlaceholder`, drawn under the image whenever `img != null` or the lookup is done (`Components.kt:225-228`); it stays visible if the image is missing or fails to load.
2. **Parser.** MOVIE, SERIES and LIVE all read the logo with the same call, `attr(e.info, "tvg-logo")?.ifBlank { null }` (`Models.kt:359-366`). No kind, group or relative-URL check. `tvg-logo=""` gives null (placeholder) for all kinds. A logo with an unescaped `"` would be cut at the first quote (the helper stops at the next `"`); not seen in the issue.
3. **Image loading.** One global Coil loader (`DevicePerf.kt:52-57`), no custom headers, User-Agent or referrer, no host rule. VOD and Live use the same `AsyncImage` (`DemoMode.kt:59-68`). The manifest allows cleartext (`AndroidManifest.xml:36`), so `http://` logos load. Only difference: Live goes through `Xmltv.logoFor` (`Epg.kt:135`, may prefer a guide logo); VOD returns `item.logo` unchanged. `cardPoster()` (`DevicePerfLogic.kt:77`) only rewrites TMDB `/t/p/w500/` paths.
4. **Possible app-side cause, unverified.** For Xtream logins the app can replace a `get.php` list with one built from the provider API (`apiInstead`, `vodViaApi`, `PlaylistStore.kt:~1288`). In that built list, movies keep `stream_icon` only if it starts with `http` (`XtreamLogic.kt:97, 116`). A provider that sends a relative (`/images/x.jpg`) or protocol-relative (`//host/x.jpg`) `stream_icon` for VOD, but absolute logos for live, would give exactly this symptom. Series covers (`XtreamLogic.kt:145, 203`) are written unchecked. Whether the reporter's list takes this path is unknown: the reported URL is a plain `get.php` URL with `output=mpegts`, and the app's own Xtream URL uses `output=ts` (`PlaylistLogic.kt:42`).

## Ruled out

- A parser difference between live and VOD for `tvg-logo`.
- A Coil header, referrer, User-Agent or host rule that differs between live and VOD.
- TMDB: with no key it is not involved.

## Not settled (needs the reporter)

- The `#EXTINF` lines of one movie and one series from the playlist (credentials removed): is `tvg-logo` present, empty, relative, `http` or `https`?
- Opening one logo URL in a browser on the same network: does it load, or is it blocked or dead?
- App version (the issue has none); whether the list was added as an Xtream login or as a plain URL.
- Does a TMDB key (Settings) make the covers appear? If yes, the provider sends no usable logo and the app is correct.

## Plan (only after the data above; nothing implemented)

- If the logo is empty or the host is dead: provider issue, no change; reply to the reporter.
- If relative or protocol-relative: resolve it against the server base in `XtreamLogic.movieEntry` (small change in a pure function, with a JVM test in `app/src/test/java/com/ipvio/stream/`). Touches the IPTV core, so it needs the maintainer's approval (CLAUDE.md section 6). Branch `claude/fix-185-vod-posters`.
- No protected identifier is involved.

## Checks

- Run: code reading only.
- Not run: Gradle, JUnit, device. `behaviour-check.sh` not run (nothing changed).
- Behaviour register: no entry for provider covers without a TMDB key found (B-041 covers the big preview only); an entry is needed if a fix is made.

## Documentation needed

CHANGELOG line and register entry only if code changes.
