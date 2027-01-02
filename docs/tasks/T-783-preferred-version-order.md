# T-783 – Preferred version order

IDs used: B-1197, TESTING T783. (T-778 is taken by an open branch, T-779 to T-782 are named in `docs/WEBSITE.md`.)

## Goal

The user puts the tags 4K, 1080p, 720p, SD, HEVC and WEB into one order, set once. That order decides which version of a
movie or series is picked first. At the default order the app behaves exactly as before.

## Behaviour before (analysis)

- Quality of a version: 4K, FHD, HD or nothing (`Models.quality`, from title and category). HEVC and WEB are not recognized.
- `QualityLogic.order(qs, cap)`: versions up to the limit of "With several sources" first, best first; above the limit last,
  smallest first; equal ones in playlist order. Used by `pickVariant` (episodes) and `PlayLangLogic.best` (language button).
- Movie start (`MainActivity.start`): the opened entry is kept unless it is above the limit ("Automatic" only) or broken.
- A source or quality chosen on the detail page comes first.

## Changes

- `VersionOrderLogic.kt` (new): tags, order, sorting. No Android imports.
- `PlaybackLogic.kt`: `QualityLogic.orderVersions`, which is `order` at the default order.
- `Models.kt` (`pickVariant`), `PlayLangLogic.kt` (`best`): use `orderVersions`.
- `MainActivity.kt`: with a changed order, a movie starts the first version in that order.
- `Playback.kt`: new key `version_order` in `ipvio_playback`. `SettingsReset.kt`: back to the default.
- `SettingsExtra.kt`: six `SelectRow`s (position per tag, as for the player buttons) under "With several sources".
- `DictT783.kt` (new), `Lang.kt`: texts in all 16 languages.
- Tests: `VersionOrderLogicTest.kt`, `DictT783Test.kt`, `SettingsResetCoverageTest.kt`.

## Decisions

- The limit of "With several sources" still applies: a 4K version on a Full HD device stays last, also when 4K is first.
- A version with several tags counts with its best one, the next tag breaks a tie.
- HEVC and WEB are read from the version's label, which holds the first 18 characters of the category name. The parser
  removes "HEVC" from titles, and storing it would change the cache format.
- SD means: no 4K, 1080p or 720p tag (also untagged).
- Fallback on stutter or error, Live TV and the language choice are unchanged.

## Not changed

Existing SharedPreferences keys, cache and backup formats, phone-remote routes, existing UI strings, player screen, parser, EPG.

## Acceptance criteria

1. Default order: every pick equals the one before the change.
2. Changed order: movie start, language button and episodes take the first version in the order.
3. A choice on the detail page still wins; the language never changes because of the order.
4. "Reset all settings" (player) restores the default order.
5. The texts exist in all 16 languages.

## Risks

- HEVC or WEB late in a long category name, or only in the title, is not seen.
- Like "With several sources", the order is not part of the backup.
- The translations are written by the assistant and not checked by native speakers.

## Documentation

CHANGELOG, BEHAVIOUR-REGISTER B-1197, TESTING T783, WEBSITE.md.

## Device steps

Use a movie that the playlist holds several times (for example 4K, FHD and HD; best one of them in a category with HEVC).

1. Update over the installed app. Settings > Player, section with "With several sources": the six rows show places 1 to 6
   in the order 4K, 1080p, 720p, SD, HEVC, WEB.
2. Without changing anything: play the movie and a series episode with several versions. The same versions start as before.
3. Set 1080p to place 1. Play the movie: the FHD version starts (player menu "Video quality"). Play a series episode too.
4. Set HEVC to place 1: the version from the HEVC category starts.
5. Set 4K to place 1 with "With several sources" on "At most Full HD": 4K does not start.
6. On the detail page choose a source or quality: it wins over the order. Set it back to "Automatic".
7. With versions in two languages: the order never changes the language.
8. Remote: Down walks through the six rows, OK opens the places, Back closes. Check where the cursor is after a pick.
9. Restart the app: the order is kept. "Reset all settings" (player): 4K, 1080p, 720p, SD, HEVC, WEB again.
10. Settings search for "HEVC" finds the setting. Also look at it on a phone.

## Test results

- Compiled with the Kotlin compiler of the Gradle installation (small stubs for `Variant`, `pickVariant`, `Item`,
  `ParentalLogic`) and run with JUnit: `VersionOrderLogicTest`, `PlaybackLogicTest`, 19 tests, passed.
- Not run: Gradle unit tests (`DictT783Test`, `SettingsSearchIndexTest`, `SettingsResetCoverageTest` and the rest), app
  build, Android Lint, mobsfscan, device tests.
- behaviour-check (0 missing), ui-check, focus-check, untranslated-check, protected-check and english-check against
  `origin/dev`: clean.

## Status

Implemented on `feature/preferred-version-order`, no pull request. Visible change (CLAUDE.md section 6): requested by the
task, the choices above are not yet confirmed by the maintainer.
