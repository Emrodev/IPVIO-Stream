# T-581 Damaged playlist database, portal title index

Findings S5-03, S5-09, S5-15 (`docs/audit/stage-5-parser-database.md`) and the state file of the title index that was written every
5 seconds while something plays (found by T-572). Register entry B-861, TESTING row T461.

## Goal
The portal title index needs less memory, reading and writing, with the same search results. A damaged playlist database is noticed and
built again while the app runs.

## Findings checked
| Finding | Right? | Cause in the code |
|---|---|---|
| S5-03 | yes | Opening reads only the version and the small tables, so damage in the title table shows at the first page. Android then closes and removes the file, and nothing builds a new one before the next start |
| S5-09 | yes | One text "type, category, id" per title of the portal stayed in memory from the first refresh on |
| S5-15 | yes | After 500 titles the search went on unpacking the file to its end |
| State file | yes | The waiting loop saved the state on every round, although nothing had changed |

## Change: title index (done)
- S5-09: the ids are kept per category as numbers (8 bytes each). An id that is not a plain number stays a text. The proposal of the finding
  (load only the ids of the category being refreshed) was not used: it reads the whole file once more for every category.
- S5-15: the search stops reading at the limit.
- State file: written only when its text differs from what was written last. A failed write is tried again as before.
- New `CatalogIndexReadLogic.kt` (no Android imports). File names and formats are the same.

## Change: damaged database (waits for an answer about `PlaylistStore.kt`)
- Noticing it belongs in `Catalog.kt`: SQLite's error handler reports damage found while opening and on every later read.
- Building it again from the stored whole list needs the load lock and the build of `PlaylistStore.kt`.

## Affected files
`CatalogIndex.kt`, `CatalogIndexReadLogic.kt` (new), test `CatalogIndexReadLogicTest.kt` (new).

## Status
Title index: done in code, not device tested. Damaged database: open.
