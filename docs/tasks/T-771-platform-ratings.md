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

## Status
Code built, its tests pass. Next: key run with pictures, documents.
