# T-162: VOD posters do not load with an m3u_plus playlist (issue #185)

**Status:** analysed, plan only. Not implemented: the cause is not confirmed and the likely fix changes network behaviour for every VOD card (CLAUDE.md sections 6 and 14).
**Issue:** #185, "[Bug] VOD (Movies & Series) posters and images fail to load with m3u_plus playlist, while Live TV works fine".
**Behaviour entries:** none yet for poster sources of VOD cards without TMDB. Add one when the fix is decided.

## Goal

Movie and series posters of an m3u_plus playlist (`get.php?...&type=m3u_plus`) show the picture instead of the initials placeholder, as Live TV logos do.

## Checked on origin/dev (6ca454d)

- The playlist is read like any M3U. VOD items take their image from `tvg-logo` only (`Models.kt:731`, `744`, `751`).
- Cards (`Components.kt:PosterCard`, `HomeParts.kt`): the picture is `m.poster` from metadata if present, else `item.logo` (`tvg-logo`) once the metadata state is done. The initials placeholder is drawn underneath and shows whenever there is no picture or it does not load.
- Without a TMDB key (the reporter has none), `MetaRepo.enabled()` is false. `rememberMetaState` then sets `done = true` at once, and `MetaRepo.basic` returns nothing. So a card never gets a provider poster; it shows `tvg-logo` or the placeholder.
- The provider's own poster (`ProviderInfo.fetch`, `cover`/`movie_image`) is requested only from `MetaRepo.providerMeta`, which is called by `extended` (detail page, `DetailScreen.kt:164`), a home row (`HomeScreen.kt:581`), and the home item info (`HomeParts.kt:191`), not by the grid cards.
- Live TV images come from `Xmltv.logoFor` (guide logos and `tvg-logo`), so they have a second source. VOD has only `tvg-logo`.

**Most likely reading (unverified):** the m3u_plus VOD entries of this provider have no `tvg-logo` (or an empty one) for most titles. Live has guide logos as a second source, so it works. The placeholder then appears because there is no picture at all, not because a load fails. The "slow / unreliable" part of the report may be a second effect (many image requests from a large grid) and is not explained by the code read.

## Options

**A: request-time provider poster for VOD cards without `tvg-logo`.** When no TMDB key is set and a VOD item has no `tvg-logo`, call `MetaRepo.providerMeta` once per title (cached on the device) and show its poster. Pros: uses data the provider already offers. Cons: one `player_api.php` request per title without a logo on a grid, which costs time and data on weak devices; it changes what every existing user sees on the grid. Only works for URLs that match the Xtream pattern (`/movie/user/pass/id`), which the reporter's `get.php` URL may not do.

**B: check the data first.** Ask the reporter (or the maintainer, who has the same kind of playlist) for one VOD line from the M3U with the host masked, and a Logcat or Coil error line for one failing picture. No code change until this shows whether the logo is missing or the request fails.

**C: image request tuning.** Coil's default client has no timeouts set by the app. If the failure is timeouts, a dedicated timeout or a retry would help. Only if B shows failed requests, not empty logos.

**Recommendation:** B first (cheap, no risk), then A only if the logos are missing and the provider URL pattern is supported. Do not change the image pipeline (C) without evidence.

## Affected files (for A)

- `app/src/main/java/com/ipvio/stream/Components.kt`: `PosterCard`, `rememberMetaState`.
- `app/src/main/java/com/ipvio/stream/Meta.kt`: `MetaRepo.providerMeta` (cache and request count).
- `app/src/main/java/com/ipvio/stream/ProviderLogic.kt`: URL pattern (`movieRef`).
- Test: `app/src/test/java/com/ipvio/stream/ProviderLogicTest.kt` (existing file) for any new pure logic.

## Risks

- Extra network requests per VOD card: data use, speed on weak TV boxes, provider rate limits.
- Visible change for existing Xtream and M3U users without TMDB (CLAUDE.md section 6).
- Not a protected area (no player, IPTV core, storage format or manifest change), but a change in how posters are chosen.

## Open questions for the maintainer

1. Can you send one VOD line of the m3u_plus playlist (host and credentials masked) and tell me whether it has a `tvg-logo`?
2. Is one extra request per title without a logo acceptable, or should the grid stay on `tvg-logo` only?

## Test steps for the maintainer (current build)

1. Add the m3u_plus playlist. Open Movies. Count the posters that show initials.
2. Open one of those titles. Does the detail page show a poster? (If yes, the poster exists at the provider and only the grid lacks it. That supports option A.)
3. Check Live TV logos on the same playlist for comparison.

## Documentation needed after a decision

- `docs/BEHAVIOUR-REGISTER.md`: new entry for the poster source of VOD cards.
- `CHANGELOG.md` line under Unreleased.

## Test results

- Checks run: code read on `origin/dev` (6ca454d). No build, no JVM test, no device test (no Android SDK or device here).
