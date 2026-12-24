# T-552 The Anime and Kids hub keep their movies in memory mode

Finding S10-02 (`docs/audit/stage-10-movies-series.md`).

## Goal
With "Show anime only in the Anime hub" or "Show kids titles only in the Kids hub" on, the hub shows all its movies, also when the
titles are in memory (several playlists shown, a sublist, or no database).

## Cause (from the code, not reproduced on a device)
`buildHome` made the title key from the movies without the hidden ones (`movies0`) and then used it on all movies (`moviesEvery`).
`TitleYearLogic.keyFn` gave every entry it did not know the same empty key. The hidden movies are the ones the hub is made of, so all of
them in one language counted as one title and about one movie per language was left. Series and the database mode were not affected.

## Change
- New `HubMoviesLogic.movies`: the same steps as for the page Movies, with a title key made of every movie. It still runs only while
  something is hidden.
- `TitleYearLogic.keyFn`: an entry that is not in the list gets the key of its own name and year instead of one empty key for all.

The key of the page Movies and Home (register entry B-266) is unchanged.

## Affected files
`HomeScreen.kt` (one line in `buildHome` and a comment), `TitleYearLogic.kt`, `HubMoviesLogic.kt` (new); tests `HubMoviesLogicTest.kt`
(new), `TitleYearLogicTest.kt`.

## Acceptance criteria
Steps of B-832 pass.

## Risks
- Low. While something is hidden, one more title key is made over all movies, in the background, once per build of the Home data.
- One existing assertion was changed on purpose: `TitleYearLogicTest` expected the empty key for an unknown entry, which is the cause of
  this bug. It now expects the entry's own name and year.

## Test results
- Before the fix 2 of the 21 tests in the two test classes failed (`keyFnOfTheShownMovies_keepsTheHiddenOnesApart`,
  `keyFn_unknownEntry_getsItsOwnNameAndYear`).
- Gradle `testDebugUnitTest assembleDebug` in the cloud session: 3,847 tests, 0 failed, 2 skipped; debug build ok.
- behaviour-check (1,829 markers, 0 missing), protected-check, ui-check, focus-check, untranslated-check clean.
- Not run: device. No pictures: look, layout and texts are unchanged, and no picture test shows a hub with this switch on.

## Texts for the shared files

### CHANGELOG.md
- Anime and Kids hub: with "Show anime only in the Anime hub" or "Show kids titles only in the Kids hub" on and several playlists shown (or a playlist without the database), the hub showed only about one movie per language. It now shows all its movies again (T-552, B-832). Not device tested.

### docs/BEHAVIOUR-REGISTER.md
### B-832 The hubs keep all their movies while they are hidden elsewhere (T-552)

- Expected: with "Show anime only in the Anime hub" or "Show kids titles only in the Kids hub" on, the hub holds the same movies as with the switch off, also in memory mode (several playlists shown, a sublist, or no database). A movie in several languages is one card, remakes with different years are separate cards. Movies, Home and search still leave the titles out (B-632).
- Marker: `hubRows(HubMoviesLogic.movies(moviesEvery, { it.title }, { it.year }, { it.lang }, PrivateCats::filter, LangVersions::mergeByTitle))` in `app/src/main/java/com/ipvio/stream/HomeScreen.kt`
- Marker: `val key = TitleYearLogic.keyFn(every, title, year)` in `app/src/main/java/com/ipvio/stream/HubMoviesLogic.kt`
- Test steps (**not device tested**): 1. Two playlists shown together, TMDB key, Anime hub on, "Show anime only in the Anime hub" off: note the number of movies under "All Anime" with the switch on Movies. 2. Turn "Show anime only in the Anime hub" on: the hub shows the same movies, not one per language. 3. The same movies are missing from Movies, Home and search. 4. The same for the Kids hub. 5. One playlist in database mode: as before.

### docs/TESTING.md
| T432 | Movies of the hubs while they are hidden elsewhere (T-552): `HubMoviesLogicTest` (500 movies, four of five hidden, all stay; the key of the shown movies keeps hidden ones apart; copies in several languages are one card; remakes stay two; private titles do not take the card), `TitleYearLogicTest` (key of an unknown entry). The hub on screen: device only, steps in B-832 | exists; run with Gradle in the cloud session; not device tested |

### docs/WEBSITE.md
No page affected.

### docs/tasks/WORK_STATE.md
- T-552 (B-832, TESTING T432): the Anime and Kids hub keep their movies in memory mode while they are hidden elsewhere. Open: every device step of B-832.

## Status
Done in code, not device tested.
