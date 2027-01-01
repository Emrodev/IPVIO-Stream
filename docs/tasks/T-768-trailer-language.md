# T-768 Preferred language for trailers (#693)

## Problem
With the app in Italian and TMDB connected, a series trailer played in English. There is no setting for the trailer language.

## Cause
- The details request already asks TMDB for videos in the app language, and the choice prefers it.
- It reads only the videos of the show. TMDB can also hold videos per season, which were never asked for. Whether the reported
  series has its Italian trailer there is **unverified** (no TMDB key, website not reachable).
- There is no way to choose another language than the app language.

## Change (plan)
- Series: `season/1/videos` in the same details request.
- Order: chosen language, English, original language, any other.
- Setting "Trailer language" (default: the app language), in backup, reset and settings search.
- Stored details remember the language the trailer was chosen for (one added field), so a new choice is fetched once.

## Status
- Done: analysis.
- Next: implementation.
- Open: nothing.
