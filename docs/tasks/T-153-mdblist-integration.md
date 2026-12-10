# T-153 – MDBList integration (ratings and lists)

Status: **planned, waiting for maintainer approval** (CLAUDE.md sections 6 and 7). No code changed yet.
Task ID T-153 and behaviour IDs B-146 and up are the next free numbers in `docs/tasks/WORK_STATE.md`; verify on `dev` before use (two open PRs already claimed T-151 and T-152).

## Goal

Use the MDBList API (https://api.mdblist.com) to:

1. **Ratings:** show additional ratings (IMDb, Rotten Tomatoes, Metacritic, Trakt, Letterboxd, and others that MDBList returns) on the detail screen of a movie or series.
2. **Lists:** let the user open MDBList lists (their own list by user name and list name, or an external list by its numeric list ID) as a browse source.

Out of scope for this task: MDBList sync endpoints (watchlist, history, collection, check-ins, scrobble). They overlap with the existing Trakt sync and would be a separate task.

## Facts checked (source: the API's own OpenAPI schema, served at `https://api.mdblist.com/schema/?format=json`)

- **Auth:** API key as query parameter `apikey` (`?apikey=...`). OAuth bearer tokens also exist; not needed for phase 1 and 2 (no sign-in with MDBList in the app).
- **Ratings:** `GET /{media_provider}/{media_type}/{media_id}/`. `media_provider` one of `imdb, mal, mdblist, tmdb, trakt, tvdb`; `media_type` one of `any, movie, show`. The response has `ratings` (array of objects) and `score`. Field names inside `ratings` are **unverified**: the schema does not describe them. A test call with a real key is needed before coding the parser.
- **Lists:** `GET /lists/{username}/{listname}/items` and `GET /external/lists/{listid}/items`. Paging: `cursor` and `limit` (up to 1,000 per page, per the API page); `offset` and `page` are deprecated. Options: `append_to_response=ratings` (imdb, tmdb, mdblist) or `ratings_all`, `extended=ids_only` (lightweight TMDb IDs), `mediatype=movie|show`.
- **Limits (from the MDBList API page, user-supplied text):** free tier 1,000 requests per day; short-term limit 1,000 reads and 300 writes per 5 minutes; the quota is per account and shared by all keys and apps.
- **Not verified:** the exact JSON field names of list items beyond the top level (`movies`, `shows`), and the behaviour of errors (HTTP codes, body). Verify with a real call.

## Affected files (planned)

| File | Change | Reason |
|---|---|---|
| `MdbListApi.kt` (new) | OkHttp calls for ratings and list items; key from `Secrets` | Pattern as `TraktAuth` / `TraktSync` |
| `MdbListLogic.kt` (new, no Android imports) | URL building, JSON parsing, cache keys and expiry, paging | Testable on the JVM (CLAUDE.md section 17) |
| `MdbListLogicTest.kt` (new, `app/src/test/java/com/ipvio/stream/`) | Parser, URL building, cache expiry tests | Section 17 |
| `DetailScreen.kt` | Show the extra ratings line | Visible feature |
| `SettingsHub.kt` | Key entry and an on/off switch | Visible feature |
| `Secrets.kt` (use only, no change to its code) | Store the key encrypted | Section 10 |
| `Dict*.kt` | New UI texts in all languages (English column is the key source; German per section 4) | Section 4 and existing translation rules |
| `docs/BEHAVIOUR-REGISTER.md` | New entries B-146 and up | Section 7a |
| `CHANGELOG.md` | Line under Unreleased | Section 7 |
| `docs/FEATURES.md`, `docs/IPTV.md` | Short description | Section 13 |

**Protected areas touched:** none of the listed ones. The key storage uses `Secrets`, which is in the security area (section 6). Its open item (plaintext fallback without a keystore, section 10) applies to the key. The plan is therefore subject to approval.

Not touched: `PlayerScreen.kt`, playlist sources, EPG, the backup format (`Backup.kt`), stored file names, SharedPreferences names. The MDBList cache gets a new file name with its own prefix, so no existing data is changed.

## Design decisions (proposal)

1. **Key:** entered by the user in Settings (own key from mdblist.com/preferences, section API). Not in the source code or in `BuildConfig`, because a key in the APK can be read by anyone. Stored with `Secrets`. Empty key = feature off.
2. **Caching:** ratings are cached per title (e.g. 7 days) and list pages for a short time (e.g. 1 hour). This keeps the free 1,000 requests per day usable. Cache is a local file, cleared by the user from Settings.
3. **Failure handling:** no key, no network, HTTP error, or daily limit reached → the detail screen shows no extra ratings and the rest of the screen works as before. No crash, no blocking spinner.
4. **Phase split** (each phase is one approval step):
   - Phase A: key entry, ratings on the detail screen, cache, tests.
   - Phase B: MDBList lists as a browse source (only after phase A is tested on device).
5. **Phone and TV:** the detail screen is shared; the settings entry follows the existing settings pattern.

## Risks

- **Terms of use:** MDBList terms for apps that show data from their API have not been checked here. The MDBList page for supporters and the terms must be read before release. **Unverified.**
- **Quota:** a user with many detail screen visits could hit the free daily limit. Caching limits this; the user sees no extra ratings when the limit is reached.
- **Data use:** the key and title IDs (TMDb or IMDb IDs) go to api.mdblist.com. No personal data is sent. The user's name, playlist URLs and passwords are never sent.
- **Test coverage:** the assistant cannot run Gradle here. JVM tests can be run only with kotlinc on the pure files (as done for T-108). Device test is required for the screen.

## Acceptance criteria (phase A)

- With a valid key, the detail screen of a title with an IMDb or TMDb ID shows the extra ratings within a few seconds, and a second visit uses the cache (no new request).
- Without a key, the detail screen is unchanged from today.
- With a wrong key or no network, the screen shows no extra ratings and nothing else changes.
- The key is never written to logs, to backups (`Backup.kt`) or to the phone remote pages.
- JVM tests for `MdbListLogic` pass when run by the maintainer or CI.

## Test steps for the maintainer (phase A, after the build)

1. Settings → MDBList → enter a valid key → the "saved" state shows; the key is not visible as plain text.
2. Open a well-known movie (with IMDb ID) → extra ratings line is shown. Open it again → it appears faster (cache).
3. Remove the key → open the same movie → no extra ratings, no error text, no crash.
4. Enter an invalid key → open a movie → no extra ratings, no crash.
5. Turn the network off → open a movie not yet cached → screen works, no extra ratings.
6. Make a backup (Settings → Backup) → the backup file does not contain the key (open the JSON and search for the key).
7. Repeat steps 1 to 4 on a Fire TV Stick and on a phone (phone pages are not affected).

## Open questions for the maintainer

- Confirm: key entered by the user (decided by the maintainer, 2026-12-10 "selber").
- Old key in commit `719be17` (mentioned in WORK_STATE): **decision open**. Proposal: do not reuse it; create a new key and do not commit any key.
- Which ratings should be shown (all sources returned, or a fixed list such as IMDb, Rotten Tomatoes, Metacritic)?
- Phase B (lists as a browse source): confirm after phase A is tested.

## Next step

After approval: phase A, one step per commit, with the JVM test and the register entry. No commit or push before the maintainer agrees.
