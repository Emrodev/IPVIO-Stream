# T-099 Christmas movies with incomplete metadata

- Catalogue and source indexes use a cached movie TMDB ID when the provider omits one. An explicit provider ID takes precedence. A cached match with a conflicting known year is ignored.
- An entry without a year uses the key of a single identified movie with the same normalized title. If neither playlist identifies the title, undated copies can share one card. Conflicting known films keep undated entries separate.
- The Christmas collection excludes private titles and shows the grouped count in its shortcut. Opening the shortcut still passes the available versions to the catalogue grid.
- B-041 covers an undated The Christmas Switch copy and the similarly named Christmas in Love films from 2004 and 2018.
- Built the debug APK and ran 868 unit tests. On Android TV, eight entries from two synthetic playlists produced five cards and a count of five in both the Christmas preview and the full list. The two dated Christmas in Love films stayed separate.
