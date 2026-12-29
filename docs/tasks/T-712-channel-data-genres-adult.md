# T-712 – Use the open iptv-org channel data for genre categories and adult detection

## Goal

Live TV sorts channels into genre categories and recognises adult channels only by words in the category and channel name. Channels whose names say nothing are missed. The open collection iptv-org/database (Unlicense) lists categories and an adult mark per channel. The app uses them **in addition to** its own rules, for live channels only.

Figures from the published files (December 2026): 32,315 channels, 5,147 of them without a category; 375 marked as adult, of which the app's title rule alone finds 15 (the category name in a playlist often helps, so the real gap is smaller and unknown).

Depends on T-703 (channel logos, pull request 628): it already loads `channels.json` and finds a channel by guide ID or name. Start only when it is in `dev`.

### Plan

1. **Channel data.** Keep the genres and the adult mark when `channels.json` is read. No further file is loaded.
2. **Genres.** A channel joins a genre when today's rule *or* the collection says so. A channel never leaves a genre.
3. **Adult.** A live channel is adult when today's rule *or* the collection says so. The collection can never clear a channel. Same name, different answers (four names today, for example "Happy Channel"): not marked, unless guide ID or country decides.
4. **Setting.** One switch, off by default, separate from the logo setting. Off = nothing is loaded for it and everything behaves as today.

Steps 2 and 3 can be two pull requests; step 2 first, it carries less risk.

| Genre in the app | Categories of the collection |
|---|---|
| Sports | `sports` |
| Movies | `movies`, `series` |
| Documentaries | `documentary`, `science` |
| Kids | `kids` (not `animation` or `family`: they include channels for adults) |
| News | `news` (not `business` or `weather`) |
| Music | `music` |

### Decisions for the maintainer

1. Switch off by default (recommended: the app contacts another server only when asked), or on for everyone?
2. Genres and adult detection under one switch (recommended), or two?
3. Should an adult channel found this way also ask for the PIN and disappear from Home and search, exactly like one found by name (recommended), or only be left out of the genres?

## Changes

- `LogoLogic.kt`: the index entry gets genres and the adult mark; the lookup returns the entry, not only the logo address. New line format, because the reader accepts exactly four columns.
- `ChannelLogos.kt`: reads `categories` and `is_nsfw`; also keeps channels without a logo; loads when logos *or* the new switch is on. New cache file name, so an old copy is loaded again instead of being read wrongly (a cache, no user data).
- New `ChannelDataLogic.kt` (no Android imports): the table above, the "or" rules, the answer for ambiguous names.
- `LiveGenre.kt`: `matches` and `compute` add the genres of the collection; the stored results are dropped once the data is there.
- `ParentalLogic.kt`: a check that takes the whole `Item`. Today's `isAdult(group, title)` has no channel ID or kind, so it stays for movies, series and category names.
- Callers that decide about live channels switch to that check: `Parental.kt`, `PlaylistStore.kt`, `PrivateLogic.kt`, `WatchList.kt`, `KidsSettings.kt`, `KidsScreen.kt`, `LiveTab.kt`, `RemoteBrowse.kt`, `SublistLogic.kt`, `Boomer.kt`, `HomeScreen.kt`, `PipLogic.kt`, `SettingsHub.kt`. The full list is checked at the start of the work; about 35 places use the old check.
- Settings page and a new dictionary file: the switch and its description in every UI language.
- `Backup.kt`, `BackupCheckLogic.kt`: only if the switch gets a new preferences file. Preferred: a new key in `ipvio_logos`.

## Not changed

- Existing preference names and keys, backup keys and stored playlist formats.
- The PIN, its storage and the meaning of the parental settings.
- Existing German UI strings (translation keys), manifest components, phone-remote routes.
- Movies and series: the collection knows only channels.
- Player, playlist sources and TV guide matching.
- No streams from iptv-org are added to the app.

## Acceptance criteria

1. Switch off: no request to the collection (unless channel logos are on), and the same genres and adult results as before.
2. Switch on: a channel that the collection lists as sports, with a neutral name, is in the Sports category.
3. No channel leaves a genre or loses its adult detection because of the data.
4. Switch on: a channel marked as adult is treated like one found by name in every place listed under "Changes", as decided in question 3.
5. A name shared by an adult and a normal channel is not marked without a matching guide ID or country.
6. A movie or series with the same name as an adult channel is not affected.
7. No network, an error or a broken file: today's rules apply, no crash and no empty categories.
8. Data that arrives after the playlist updates the genres and the hidden channels without a restart.
9. A list of 56,000 channels: no lookup runs while the screen is drawn; opening Live TV is not noticeably slower.

## Risks

- **A wrong mark hides a normal channel.** Off by default; ambiguous names are not marked.
- **False sense of safety.** The collection is not complete. The description must not promise that every adult channel is found.
- **Timing.** Until the data is loaded, an adult channel can be visible. Loading the stored copy first shortens this to the first use; a missed caller would leave a gap for good, so every caller is checked.
- **Speed and memory.** One lookup per channel on large playlists, and more entries in memory than for logos alone. `channels.json` is about 8 MB, read as a stream. Not measured on a device.
- **Privacy.** A request to `iptv-org.github.io` shows that server the IP address. No playlist data is sent.
- **Match rate unknown.** Never tried with a real provider playlist.

## Documentation

- `CHANGELOG.md`: entry under "Unreleased".
- `docs/BEHAVIOUR-REGISTER.md`: new entry; check the entries on genre categories, parental control, private categories and channel logos.
- `docs/SETTINGS.md`, `docs/FEATURES.md`, `docs/PRIVACY.md`, `docs/TESTING.md`.
- `docs/WEBSITE.md`: a row for the new switch.

## Test results

- JVM tests (table, "or" rules, ambiguous names, movies unaffected, old cache file, genres with and without data): not run, not written yet.
- `behaviour-check.sh`, `ui-check.sh`, `focus-check.py`, `untranslated-check.py`: not run.
- CI: not run.
- Device test on Fire TV and Android TV, with a large playlist: not run.

## Status

Needs maintainer approval before implementation.

planned
