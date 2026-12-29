# T-717 – Three layouts of the series page (plan)

## Goal

The user chooses the layout of the series page: the former one, one like TiviMate, or the current one.

## Layouts

1. **Current** (default, nothing changes after the update): title and buttons on the left, season keys and episodes on the right (T-380, T-402).
2. **Classic**, the page before T-380 (`docs/screenshots/details_series.jpg`): large title over the picture, below it the seasons as a list on the left and the episodes on the right. The one-column branch still exists in `DetailScreen.kt` for touch (`DetailTouchLogic.wideSeries` / `twoColumn`), so TV can use it again. Colours, keys and focus stay those of today's design system.
3. **Compact lists**, the arrangement as in TiviMate. The exact arrangement is **unverified**: the app is not open source and no picture of it is in the repository. A photo or screenshot of the maintainer is needed. Only the arrangement is taken over, no name, picture or icon (DESIGN.md 2.6).

## Proposal

- Setting "Series page" with the three layouts under Settings > "Design and color", with the preview used there. TV only; touch keeps its page.
- All functions stay in all layouts: resume, language, download, watched marks, sections of long seasons, jump to episode, season change with Right.
- The cinema view keeps the current layout (it embeds the same page, T-496).

## Affected files

`DetailTouchLogic.kt`, `DetailScreen.kt`, new `SeriesLayoutLogic.kt` (JVM tests), a new file for layout 3, `AppSettings` (new additive key `look_series`), `StudioPages.kt`, `Dict*`, `docs/DESIGN.md` (three allowed layouts).

## Order

Classic first (small), then layout 3 after the picture is there.

## Risks

Three layouts triple the device test of the series page. Focus chains (B-473, B-474, B-592 and others) must hold in each one.

## Status

Planned. Needs maintainer approval and a picture of layout 3.
