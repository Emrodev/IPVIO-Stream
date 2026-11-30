# T-085 Filmweb badge and trailer priority

- Move Filmweb's icon and score into the detail metadata row and separate the rating sources with vertical dividers. The rating lookup remains limited to open details when the existing setting is enabled.
- Show existing ratings in the Movies screen's featured title, keeping its compact metadata layout.
- Resolve a Filmweb trailer from the matched title and its public video page. Only HTTPS MP4 addresses on Filmweb's CDN are used. A bounded lookup and playback wait let the existing TMDB or provider trailer take over when needed.
- Filmweb is the first source in automatic previews and in-app trailer playback. The explicit YouTube action still opens YouTube.
- Tests cover title links, media address validation and the source order. The device acceptance cases are B-024, B-025 and B-026 in the [behaviour register](../BEHAVIOUR-REGISTER.md).
- The debug APK built and all 837 JVM tests passed. On the Android TV emulator, Matrix showed its Filmweb and provider scores side by side with the divider and played the Filmweb trailer. A test title with no Filmweb match played the YouTube fallback. The first Movies screen displayed its featured rating. Physical TV hardware remains untested.
