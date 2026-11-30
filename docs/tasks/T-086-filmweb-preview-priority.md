# T-086 Filmweb preview priority

- Use Filmweb's preview endpoint for the visible title in featured headers, focused previews and details. Prefer the Filmweb description, year, genre, runtime and backdrop. Use the existing metadata for missing fields and try the next image when a request fails.
- Share title matching across Filmweb previews, trailers and ratings in `FilmwebCatalog.kt`. Keep the existing TMDB IDs and scores. Filmweb supplies the director names and can show cast names when the TMDB cast gallery is unavailable.
- Keep Filmweb and TMDB ratings in the same metadata row with separate badges. The Filmweb rating setting controls its score. IMDb and Rotten Tomatoes scores remain available.
- Filmweb descriptions and genres are supplied in Polish. The public API may change, so requests have a time limit and missing data falls back to the existing sources.
- `FilmwebLogicTest` covers parsing, image addresses, field fallbacks and retaining the TMDB score when Filmweb and IMDb scores are available. Device checks are listed under B-027 in the [behaviour register](../BEHAVIOUR-REGISTER.md).
- The debug APK built and 840 JVM tests passed. The Android TV emulator showed the Filmweb artwork, Polish text and ratings row for Matrix and Inception. An unmatched title used the test playlist artwork, text and rating. Disabling the Filmweb score left its preview and the second score visible. The emulator's second score came from the playlist fixture. The TMDB score branch is covered by a JVM test.
