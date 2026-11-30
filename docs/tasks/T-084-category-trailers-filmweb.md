# T-084 Category trailers and Filmweb ratings

- Keep the artwork in the category preview visible before a trailer starts. `DetailScreen` waits for the backdrop, a poster, or playlist artwork. `BrowseScreen` and `TrailerPreview` let the video play under the screen using the existing background rendering used by the detail page.
- Read `matchedTitle` from Filmweb search results and use the movie rating endpoint for series as well. Resolve missing release years for exact matches when needed. Keep previously saved ratings and allow failed lookups to retry after a short cooldown.
- Acceptance checks and device steps are in B-022 and B-023 of the [behaviour register](../BEHAVIOUR-REGISTER.md).
- The Filmweb API is unofficial. The Android TV emulator displayed the live Filmweb ratings for Matrix and Game of Thrones and recovered Matrix from a previously cached miss. In a category with a backdrop delayed by nine seconds, the image appeared first and the trailer player attached more than six seconds after the image arrived. Playback stayed under the title and cards, with the top and right edges blended into the background.
- Built the debug APK and ran 834 JVM tests. All 44 behaviour markers were present. Playback on real TV hardware remains untested.
