# T-768 Preferred language for trailers (#693)

## Problem
With the app in Italian and TMDB connected, a series trailer played in English. There is no setting for the trailer language.

## Cause
- The details request already asks TMDB for videos in the app language, and the choice prefers it.
- It read only the videos of the show. TMDB can also hold videos per season, which were never asked for. Whether the reported
  series has its Italian trailer there is **unverified** (no TMDB key, website not reachable).
- There was no way to choose another language than the app language.

## Change
- `Meta.kt`: for a series, `season/1/videos` is appended to the details request (no extra request). The video languages are the
  chosen one, English and the original language of the title. The cache file has one added field, `trailerFor`.
- `TrailerLangLogic.kt` (new): the language to ask for, the request value, and whether a stored choice still stands.
- `TrailerLogic.kt`: order chosen language, English, original language, any other. Subtitle preference follows the trailer language.
- `General.kt`: preference `trailer_lang` in `ipvio_general`, empty = like the app language. In backup (whole file), in
  "Reset this page" and "Reset all", and in the settings search.
- `SettingsHub.kt`: row "Trailer language" under Settings > General > Trailer. Texts in `DictT768.kt` (16 languages).
- `DiscoverScreen.kt`: asks with `needTrailer`, so an older stored choice is looked at again.

## Decisions
- A trailer still comes before a teaser, then the language counts, then official before fan upload (as before).
- Stored series details from before, whose trailer is not in the app language, are fetched once more when the detail page or
  Discover shows them, not while browsing (1.4.4 showed that refetching while browsing is slow).
- Only season 1 is read.
- `SettingsTabLogicTest` now expects three settings on the Trailer tab instead of two.

## Acceptance criteria
B-1185.

## Risks
- That TMDB returns the appended season videos with the `include_video_language` filter is **unverified**. If it does not, the
  choice is made from the show videos as before.
- A language chosen by hand that differs from the app language makes stored details stale, also while browsing.
- YouTube decides whether subtitles in the chosen language exist.

## Test results
- `TrailerLangLogicTest`, `DictT768Test`; selected suites (trailer, metadata, settings, reset, backup, Discover, dictionaries,
  language tests): 590 tests, 0 failures.
- Key run on Robolectric: the row is reached, the list opens, a pick is shown. Playback and TMDB answers were not tried.

## Device steps
1. TMDB key set, app language Italian. Settings > General > Trailer: "Trailer language" shows "Same as app language".
2. Movies and series: open "The Haunting of Hill House". The trailer is Italian if TMDB has one for the show or season 1.
3. Open Discover and press "Trailer" on a few titles.
4. Set "Trailer language" to French. Open a title with a French trailer: it plays in French.
5. Open a title without one: English with subtitles where YouTube offers them.
6. "Reset this page": the row shows "Same as app language" again.

## Status
Done in code. Device test open.
