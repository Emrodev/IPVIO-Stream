# T-151 – Own TV guide: fallback, guide logos and manual channel choice

## Goal

Make the XMLTV guide user-controllable:

1. The own XMLTV field takes several addresses (separated by spaces).
2. The own guide fills only the gaps of the playlist's guide (default), or is used first ("Use my own TV guide first").
3. Channel logos come from the guide (`<icon src>` of a `<channel>`) when a live channel has no logo, or always ("Prefer logos from the TV guide").
4. Any live channel can be tied by hand to any channel of the guide, even when name and tvg-id differ: channel menu (hold OK) > "Choose TV guide …". Choices: a guide channel, "Automatic" (as before) or "No TV guide".

## Changes

- `EpgOverrideLogic.kt` (new, pure logic): address split and order, manual-choice storage format, resolve order (manual > tvg-id/redirect > name match), logo choice, picker search.
- `Epg.kt` (`Xmltv`): reads `<icon>` of guide channels, keeps logos of the shown channels, writes the guide channel list for the picker, manual choices in lookups (`forItem`, `hasItem`, `logoFor`), new settings, `restart` after a manual choice.
- `EpgCacheLogic.kt`: stored guide copy version 2 (adds logos); new cache file `xmltv_channels.bin` (guide channel list). Both are cache files: a version-1 copy is loaded again from the network.
- `EpgPicker.kt` (new): picker overlay, drawn from `MainActivity.kt`.
- `LiveTab.kt`: channel menu entry; channel row logo.
- Logo fallback at the live channel logo sites: `Components.kt`, `HomeParts.kt`, `HomeScreen.kt`, `LiveNow.kt`, `PlayerArchive.kt`, `PlayerGuide.kt`, `PlayerLive.kt`, `SportTab.kt`, `SportWatch.kt`.
- `SettingsHub.kt` (Live TV page): two switches and two hints.
- `Backup.kt`: `ipvio_epgmap` in the backup (sync category: settings).
- `DictT151.kt`, `Lang.kt`: German keys with English text.

## Not changed

Existing SharedPreferences names and keys (`ipvio_epg` / `custom` keeps its meaning; new keys `own_first`, `guide_logos` added). New preferences file `ipvio_epgmap` (key `map`, lines "channel ID TAB guide ID"). Matching logic of T-067 unchanged.

## Acceptance criteria

1. Without any new setting the guide and logos behave as before, except that channels without a logo show the guide's logo.
2. A channel tied by hand shows the chosen guide channel's program and logo after the reload, also when the name differs.
3. "No TV guide" removes the XMLTV program of the channel; the provider's Xtream program still shows.
4. "Automatic" restores the previous behaviour.
5. Choices survive a restart and travel in a backup.

## Risks

- The picker reads the whole guide channel list from the cache folder (can be tens of thousands of channels); search runs off the main thread.
- A manual choice changes the channel key of the stored guide, so the guide is downloaded again once.
- Manual choices are keyed by channel ID; a provider that changes stream IDs loses the choice for that channel.

## Test results

- Pure-Kotlin JUnit run locally with kotlinc 2.2.10: `EpgOverrideLogicTest`, `EpgCacheLogicTest`, `EpgMatchLogicTest`, 29 tests, all passed.
- Not compiled with Gradle (no Android SDK available), not device tested.

## Test steps for the maintainer

1. Settings > Live TV: enter an XMLTV address with `<icon>` entries, "Save & load". Channels without a logo get the guide logo.
2. Switch "Prefer logos from the TV guide" on: guide logos replace playlist logos.
3. Hold OK on a channel > "Choose TV guide …", search a differently named guide channel, pick it. After the reload the channel shows its program.
4. Same menu > "No TV guide", then "Automatic".
5. Restart the app: choices are kept. Backup and restore: choices are kept.

## Status

Implemented, waiting for build and device test.
