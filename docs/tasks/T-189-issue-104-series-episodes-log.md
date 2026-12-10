# T-189 – Xtream series with one episode that is refused (issue #104): diagnostics line

## Goal
The newest reports on #104 (3 Dec 2026, Strong8K-type provider, 1.5.4, database mode) show: every series has one season with one episode, and playing it ends with HTTP 405 (551 on one more title). The log has no line about the episode request, so the cause cannot be told from the report. Make the next report decisive. No behaviour change.

## What the code says (checked on `dev`)
- A series from an Xtream API playlist is a placeholder `…/series/<user>/<pass>/<seriesId>.xtser` (`XtreamLogic.lazyParts`); `LazySeries.load` replaces it with the real episodes from `get_series_info` when it is opened (`XtreamApi.episodeList` / `walkEpisodes`). A failed request shows "episodes could not be loaded" (`DetailScreen.kt`), an empty one as well.
- So "one season, one episode" with HTTP 405 means one of: (a) the placeholder itself was played (its address is the series ID, which a provider refuses), or (b) `get_series_info` returned exactly one parseable episode and its address is refused. Which one is **unverified**. `episodeEntry`/`episodeParts` accept an episode only with a numeric `id` and an `episode_num`; the default file type is mp4 when `container_extension` is missing (`episodeUrl`).
- The log of the report has no "Opened Detail" error and no line about the episode request.

## Changes
- `XtreamLogic.kt`: `episodeNote` (count, seasons, file types) and `episodeFailNote`.
- `XtreamApi.kt`: `walkEpisodes` keeps a short reason (`HTTP <code>`, "connection error", "not an object", "empty answer", "unreadable answer"); `episodeList` writes the diagnostics line with `Diag.note`.
- `XtreamLogicTest`: two tests. `docs/BEHAVIOUR-REGISTER.md` B-186, `CHANGELOG.md`.

## Not changed
Playback core (`PlayerScreen.kt`), retry rules, headers, how episodes are read and built. A fix needs the log line first.

## Next step
Ask the reporter (draft, not posted): "Please update to the next version, open one series, then copy the report from Settings > Diagnostics. A line 'Series episodes: …' or 'Series episodes failed (…)' shows what the provider sent. Please also tell us whether the same series play in the provider's own app, and which file type (mkv, mp4) it shows." Then decide: (a) placeholder played → find the path in the database mode (`LazySeries.fromDb`); (b) one episode → compare the raw `get_series_info` answer; (c) HTTP 405 on a real episode address → compare headers with the provider's app (needs the player core, approval).

## Acceptance criteria
1. Opening an API series writes exactly one episodes line; a failing request writes the failure line.
2. No address, ID or name in these lines.
3. Episodes and playback behave as before.

## Risks
Two extra log lines per opened series; the log keeps only the latest lines (`DiagLogic.MAX`).

## Test results
JVM tests (`XtreamLogicTest`): not run (no Gradle). Device test: not run. `behaviour-check.sh`: see report.

## Status
implemented (diagnostics only), not compiled, not device tested. #104 stays open.
