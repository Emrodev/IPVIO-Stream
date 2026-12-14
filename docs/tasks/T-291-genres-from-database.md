# T-291 – Automatic genres and genre rows read from the database (plan first)

Follow-up of [T-288](T-288-small-start-window.md), decision 2 of the maintainer (14 Dec 2026).

## Goal

Automatic genres and the genre rows work for lists with more than 60,000 movies and series (today off above `Classifier.MAX_TITLES`, `HomeDbLogic.genresAllowed`), by reading them from the playlist database. For a list that fits memory the genre results equal the in-memory path (JVM test).

## Affected files (expected; verify)

`HomeScreen.kt` (`buildHome`, `genresOk`, `ipvioGroups`), `HomeDbLogic.kt`, `HomeDb.kt`, `Store.kt` (`Classifier`), `Catalog.kt`, `CategoriesScreen.kt` (message about the limit), possibly `BrowseDb.kt`.

## Rules

- **Plan first, no implementation before the maintainer's approval** (CLAUDE.md section 7).
- No storage format change without asking first: if the database needs a new column or index for genres, stop and ask.
- Same genre results as the in-memory path for a list that fits memory (JVM test with a generated list).
- Depends on T-288. Own session (Sonnet, effort medium).

## Status

Planned (created from the maintainer's decision on T-288). Not started.
