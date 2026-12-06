# T-135 M3U titles with a comma lose their first part

Status: implemented (5 Dec 2026), built and unit-tested in the session (see below), not device tested.
Report (maintainer): in an M3U playlist (`m3u_plus`, MPEG-TS) "Twilight, chapitre 2 : …" is shown as "chapitre 2 : …".

## Cause
`Models.kt` read the name of an entry as the text after the **last** comma of the `#EXTINF` line (`l.substringAfterLast(',')`). The name starts after the **first** comma outside the quoted attributes, so every title with a comma lost everything up to its last comma. Affects movies, series and live channels of M3U playlists. Xtream API and Stalker sources read names from JSON and are not affected.

## Change
| File | Change |
|---|---|
| `M3uNameLogic.kt` (new) | `name(line)`: text after the first comma outside quotes; falls back to the old rule when quotes do not pair up. `legacy(line)`: the old rule |
| `Models.kt` | `Entry` has `name` (whole name) and `keyName` (old rule). Shown titles of movies, series and live channels use `name`. Kind, language, counts, quality, year, episode labels and **series keys (= series IDs)** still use `keyName`, so nothing else changes |

Data: movie and live IDs come from the address (`url.hashCode()`), series IDs from `keyName` (unchanged), so "My list", history, progress and favorites stay. A playlist shown from the stored cache keeps the old titles until it is loaded again (next refresh or "Reload").

## Tests
- `M3uNameLogicTest` (6 tests).
- Gradle in the session: see the end of this file.

## Device test steps
1. M3U playlist with a title containing a comma (e.g. "Twilight, chapitre 2 : Tentation"): Settings > Playlists, reload the playlist.
2. Movies: the card, the detail page and the search show the whole title.
3. A series with a comma in its name: whole title; "Continue watching" and "My list" entries of that series still open it and resume.
4. Live TV: a channel with a comma in its name shows the whole name; favorites are unchanged.
5. A title without a comma looks the same as before.

## Results in the session (5 Dec 2026)
`testDebugUnitTest`: 925 tests, 0 failures (6 new in `M3uNameLogicTest`). `assembleRelease`: OK (23.3 MB). Not device tested.
