# T-778 – Stalker portals: movies fail when the file list is empty

## Goal

On one portal every movie fails with "The portal did not return a playback address". Live TV works. Movies whose file list
works today must behave exactly as before.

## Analysis

- A movie with `has_files` and cmd `/media/<id>.mpg` is stored as type `mfile`; only the movie ID is kept
  (`StalkerLogic.movieEntry`, `needsFileLookup`, since commit 51e94949).
- `StalkerLink.Play.of("mfile")` has no command, so `create_link` is never sent. Only `get_ordered_list` with `movie_id`
  is asked (`StalkerApi.fileCmd`). When it gives no file, `StalkerApi.link` gives up.
- The report matches: "1.file: none ()" (no request error noted) and "the portal said: nothing".
- `StalkerLink.fileCmd` returns null for an empty list and also for a list with more than 20 entries (portal ignores
  `movie_id`). The log does not tell which of the two happened.
- **Unverified:** that the portal returns an address for the direct command. The portal is not reachable from here.

## Changes

- `StalkerLink.kt`: `Play` gets a fallback command for `mfile`: `/media/<movie id>.mpg`, only for an ID of digits.
- `StalkerApi.kt`: when the portal answered the file lookup and it held no usable file, send `create_link` with the
  fallback command. No fallback after a failed lookup (no connection, HTTP error, refused session, no valid answer).
- `StalkerApi.kt`: the detail line under the error names the number of entries of the file list (a number only).
- `StalkerLinkTest.kt`, `StalkerResolveTest.kt`: tests.
- `docs/BEHAVIOUR-REGISTER.md` (B-1192), `docs/TESTING.md`, `docs/WEBSITE.md`, `CHANGELOG.md`, `WORK_STATE.md`.

## Not changed

- Stored item addresses, playlist keys, cache format: favorites, history and resume points stay.
- Channels, series, episodes (`efile`), movies of type `vod`, and movies whose file list gives a file.
- No new texts on screen.

## Decision

Only the direct command. `/media/file_<movie id>.mpg` is left out: it uses the movie ID as a file ID, and these are
separate numbers on the portal, so another movie could play. The maintainer left the choice to the assistant (2027-01-02).

## Acceptance criteria

1. Empty file list and the portal answers the direct command: the movie plays.
2. File list with a file: the same requests as before, no direct command.
3. Failed file lookup: no direct command.
4. Both give nothing: the same error as before, with at most three `create_link` requests per attempt added.

## Risks

- The portal may refuse the direct command too. Then nothing gets better; nothing gets worse.
- The movie's own command is not stored, it is rebuilt from the movie ID. A portal whose number in `cmd` differs from the
  movie ID would get a wrong command (unverified whether such a portal exists).

## Documentation

See "Changes".

## Test results

- behaviour-check: 2826 markers, 0 missing.
- `testDebugUnitTest` in the cloud session: not run (Gradle needs a toolchain from a blocked host, no Android SDK). Run by CI instead.
- CI run 53277138449 ("Build APK", commit 7db03bdd): unit tests, debug build and bench build succeeded.

## Device steps (maintainer or user with the portal)

1. Start one of the failing movies. It should play, and it should be the movie that was chosen. Check three movies.
2. Settings > Diagnostics > Log: the line "Stalker link (title)" says "from the portal".
3. If it still fails: send the detail line under the error and the log line.
4. Resume a movie from Continue watching; favorites are still there.
5. If you have a second Stalker portal where movies work: start a movie there.

## Status

Approved 2027-01-02, implemented on branch `claude/t-778-stalker-movie-direct-link`. **Not device tested.** `in test`
