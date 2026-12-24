# Audit stage 0: inventory

Date: 2026-12-24. Branch: `audit/full-2026-12-24` from `origin/dev` (d04ab02f).
Scope: `app/src/main/java/com/ipvio/stream/` (single package folder, no subfolders).

## Size

| Measure | Value |
|---------|-------|
| Kotlin files in `app/src/main` | 787 |
| Lines of Kotlin in `app/src/main` | 129,190 |
| Kotlin test files in `app/src/test` | 470 |

## Files by group

| Group | Files | Notes |
|-------|------:|-------|
| `Dict*.kt` (translation dictionaries) | 169 | Skipped until stage 9 (wording). Largest: `DictT223.kt` (4,511 lines) |
| `*Logic.kt` (pure logic, JVM-testable) | 325 | Overlaps the groups below |
| `Player*.kt` | 33 | Player core, protected (CLAUDE.md section 5) |
| `Sport*.kt` | 40 | Sports Hub, stage 7 |
| `Download*.kt` | 8 | Stage 7 |
| `*Screen.kt` | 9 | Top-level screens |
| Everything else | 537 | Assigned by area in the stage table |

## Largest files (top 30, excluding `Dict*.kt`)

| Lines | File | Stage |
|------:|------|-------|
| 3,677 | `PlaylistStore.kt` | 1 |
| 2,283 | `PlayerScreen.kt` | 2 (protected) |
| 2,211 | `SettingsHub.kt` | 5 |
| 1,787 | `HomeScreen.kt` | 4 |
| 1,634 | `DetailScreen.kt` | 4 |
| 1,261 | `MainActivity.kt` | 1 |
| 1,205 | `SearchScreen.kt` | 4 |
| 1,096 | `LiveTab.kt` | 4 |
| 1,042 | `Store.kt` | 5 |
| 968 | `HomeParts.kt` | 4 |
| 870 | `SportUi.kt` | 7 |
| 861 | `Models.kt` | 1 |
| 860 | `CategoriesScreen.kt` | 4 |
| 848 | `CatalogLogic.kt` | 1 or 3 (unverified which) |
| 836 | `RemoteLogic.kt` | 6 |
| 836 | `Meta.kt` | 7 |
| 818 | `PlayerGuide.kt` | 8 (unverified) |
| 809 | `BrowseScreen.kt` | 4 |
| 785 | `StalkerApi.kt` | 3 |
| 762 | `PhoneImport.kt` | 6 |
| 748 | `Catalog.kt` | 1 or 3 (unverified) |
| 726 | `SportData.kt` | 7 |
| 718 | `DiscoverScreen.kt` | 4 (unverified) |
| 664 | `SportLeague.kt` | 7 |
| 658 | `Ui.kt` | 4 |
| 647 | `Epg.kt` | 3 |
| 629 | `PlayerControls.kt` | 8 |
| 600 | `AddPlaylistScreen.kt` | 7b (erledigt, T-392) |
| 578 | `DownloadStore.kt` | 7 |
| 577 | `CatalogModeLogic.kt` | 1 or 3 (unverified) |
| 562 | `Boomer.kt` | 7 |

## Observations

- Single flat package with 787 files. No subfolders, so area ownership is by file name only.
- Several files are not in the stage table yet (for example `DiscoverScreen.kt`, `Catalog*.kt`, `PlayerGuide.kt`, `SportMatch.kt`, `SportData.kt`). They need a stage assignment in stage 1 or 3, or a note in the stage that covers them. Marked **unverified** until read.
- Test coverage: 470 test files for 325 Logic files. The ratio is not a coverage measure; stage 10 checks it.
- Assignment gap: the stage table lists area names, not every file. Files that match no stage row must be assigned before stage 11.

## Next

Stage 1: Start and loading (Opus 5.5, high, new chat).
