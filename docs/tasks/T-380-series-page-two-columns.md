# T-380 – Series page on TV: two columns

## Goal
Take the layout of the maintainer's reference screen for the series page (info and buttons left, seasons and episodes right). Layout only, not the colours. No button may be removed.

## Affected files
- `DetailScreen.kt`: `twoCol` flag; the old buttons moved into local lambdas (`playBtns`, `listFavBtns`, `trailerBtns`, `pickDlBtns`, `watchedBtn`, `vodHistBtns`) so the one-column page and the new page use the same code; the episodes area moved into `epPane` / `episodesBody` (used in the header item when `twoCol`, otherwise as its own list item as before); `EpisodeRow(compact)`; `SeasonEntry(horizontal)`; `ActionRow(wrap)`.
- `DetailTouchLogic.kt` (`twoColumn`), `DetailTouchLogicTest.kt`.
- `docs/BEHAVIOUR-REGISTER.md` (B-433, marker of B-139 updated to `epPaneIdx`), `CHANGELOG.md`, `docs/design/series-detail-sketch*.{html,png}` (the draft).

## Buttons (all kept)
Row 1: Play or Continue + From start, My list, Add to favorites / Favorite, Watched, Show more. Row 2 (behind "Show more"): Trailer (and its menu), External, Pick episodes, Download season, Remove from Recently watched, "Stop trailer" while the held trailer can resume. "Stop trailer" while a trailer plays stays in row 1. No new German text: "Mehr anzeigen" and "Weniger" already exist in the dictionaries.

## Risks
- Not compiled, not seen on a device. Focus order between the left column, the season chips and the episodes is by geometry (Up on the first episode goes to the active season chip when there is no "Jump to episode" button).
- Cast and similar-titles rows are in the left column (compact: `CastRow` / `SimilarRow` / `PersonCard` got `compact`). Whether everything fits on one 1080p screen is **unverified**; if the left column is taller than the screen, the page scrolls.
- The trailer is only started while the focus is on the left column, so it does not cover the episode panel.

## Not changed
Phone and tablet layout, the movie page, the embedded category preview, the player, stored data and keys, the phone-remote routes.
