# T-098 Movie cards across playlists

- Keep each loaded movie entry and its playlist and category membership. Group catalogue cards after applying the user's filters. Home, Movies, category previews and title lists use the existing Bundle movie qualities setting. Search uses the same identity when the setting is enabled.
- Match by provider TMDB ID or normalized title and year. Use a known TMDB ID for an otherwise matching title only when the match is unambiguous. A title without a year and without a TMDB ID is grouped only within its own playlist.
- The Sources selector lists the available qualities and the playlist name. Recovery uses another source with the selected language. Public films do not expose private sources.
- Checks in B-040 cover matching, category membership, playlist selection and the details source list.
- Built the debug APK and ran 865 JVM tests. The emulator showed one Arrival card on Home, Movies and the common category, with its three sources in the details. The separate Cinema Europe category retained its copy. Selecting only playlist A showed FHD as the primary source.
