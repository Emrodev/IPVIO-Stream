# T-771 Films and Series: sort and filter by the rating of one platform

Requested by the maintainer in chat (no GitHub issue). Register entry B-1188.

## Problem
Sorting and the "Rating" filter use one mixed value (`Meta.score()`: IMDb, else Rotten Tomatoes, else TMDB, else provider).
The viewer wants to choose the platform. Keys available: MDBList, TMDB, OMDb. No further service.

## What is stored today
- TMDB rating: slim index `meta3/_slim.idx`, for every recognised title (genre detection). Complete without extra requests.
- IMDb and Rotten Tomatoes (OMDb): same index, but only for titles that were opened or shown with details. OMDb has no batch
  request and 1,000 requests a day on the free key, so it is not asked for whole lists.
- MDBList: one cache file per opened title in `cacheDir/mdblist`, 7 days.

## MDBList batch request
`POST https://api.mdblist.com/{tmdb|imdb}/{movie|show}/?apikey=KEY`, body `{"ids":[...]}`, **up to 200 ids**, answer: array of
titles with `ids` and `ratings[] {source, value, score, votes}` (`score` is 0 to 100). Source: the API author's description,
`linaspurinis/api.mdblist.com`, `apiary.apib`, read through code search (the API host is not reachable from the cloud session;
**no live call was made**). Daily limit of the free tier: 1,000 requests. Third-party projects report a limit of 10 ids per
request for free accounts: **unverified**, handled by falling back to 10.

## Plan
- New pill "Rating from" in the filter row: Automatic (today's behaviour), IMDb, Rotten Tomatoes, RT audience, Metacritic,
  Letterboxd, Trakt, TMDB. A platform is listed only with its key: TMDB key -> TMDB; OMDb or MDBList key -> IMDb, Rotten
  Tomatoes; MDBList key -> the others. Choosing one sorts "best first"; the "Rating" filter then uses that platform's scale.
- Titles without that rating: at the end of both sort directions; left out while a minimum is set. The chip row says
  "N of M titles with a rating".
- MDBList is asked only after a platform was chosen, never on opening a list: batches, only titles not stored yet, most voted
  first, at most 300 requests a day (the rest of the daily quota stays for title pages and MDBList lists), stops on leaving.
- New, additive cache `files/platform_ratings.txt` (rated 14 days, unrated 3 days). **Not in backup**: it can be fetched
  again; removing the MDBList key deletes it. Daily request counter: new keys in `ipvio_mdblist` (also not in backup).
- Not persisted: the chosen platform, like the other filters of a list. No new setting. Stored sort indexes unchanged.

## Files
`PlatformRatingLogic.kt`, `PlatformRatings.kt`, `DictT771.kt` (new); `BrowseScreen.kt`, `BrowseFilterLogic.kt`,
`MdbListApi.kt`, `Lang.kt`.

## Decisions (not confirmed by the maintainer)
1. Choosing a platform also sets the sort "Rating: best first".
2. At most 300 batch requests a day (`DAILY_REQUESTS`).
3. The choice is not remembered when the list is left for the categories; cards show no platform rating.
4. The cache is not in the backup (fetched again; costs only requests).
5. Metacritic comes from MDBList only; the Metascore in OMDb answers is not stored.

## Acceptance criteria
B-1188.

## Risks
- The batch request was never sent to the real service. A different answer shape shows "No connection to the server." or no new
  ratings; nothing else changes. Free accounts may take only 10 ids per request: then 3,000 titles a day instead of 60,000.
- Sorting re-reads the list when new ratings arrive (only while the cursor is on the filters; speed on a stick not measured).
- The ratings need the TMDB id from the genre detection (or an IMDb id from the provider): without a TMDB key few titles get one.
- IMDb and Rotten Tomatoes with only an OMDb key: only titles that were opened or shown with details have them.

## Test results
2027-01-01, cloud session:
- `testDebugUnitTest` for `*PlatformRating*`, `*DictT7*`, `*BrowseFilter*`, `*MdbList*`, `*Dict*`, `*Coverage*`, `*Browse*`: 505 tests, 0 failed. Whole suite: not run here.
- behaviour, protected, ui, focus and untranslated checks: clean.
- Key run on Robolectric (demo list of 24 titles, TMDB and OMDb key set): "Rating from" > IMDb sorts best first, "≥ 7" leaves 8 titles, the
  row says "16 of 24 titles with a rating". No MDBList key, so the loading from MDBList did not run.
- Android Lint, speed on large lists, device: not run.

## Device steps
1. Settings > API keys: TMDB, OMDb and MDBList keys entered. Movies > open a large category. Nothing new happens on opening.
2. Press Up to the filters, "Rating from" > "Letterboxd". The sort says "Rating: best first"; the row below counts up "N of M
   titles with a rating" and the list re-sorts while the cursor stays on the filters. No "daily limit" or "no connection" text.
3. Down to the titles while it still loads: the order must not change under the cursor; "New info · refresh" appears.
4. "Rating" > "≥ 3.5": only rated titles remain. "Rating: weakest first": titles without a rating are still at the end.
5. Open a title and go back: same platform, same order; loading goes on with the missing titles only.
6. Check three titles against letterboxd.com. Then the same with IMDb, Metacritic, Trakt, TMDB.
7. mdblist.com > account: how many requests did step 2 use for how many titles (10 or 200 ids per request)?
8. Remove the MDBList key: the MDBList platforms are gone from the list.

## Status
Done in code. Open: device test, one live look at the request count (step 7), confirmation of the decisions.
