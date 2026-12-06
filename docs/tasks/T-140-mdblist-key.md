# T-140 – MDBList API key like TMDB and OMDb

Status: key handling written on `claude/tender-meitner-4sai2d` (6 Dec 2026), **not compiled, not device tested**.

## Goal (maintainer request)

Treat MDBList like the other services (TMDB, OMDb): own key entered by the user, checked in Settings > API keys, and entered on the phone page.

## Done

- `Config.kt`: `MDB_KEY`, `saveMdb`, `ownMdb`, loaded in `init` from `ipvio_keys` / `mdblist` (no build-time fallback, no BuildConfig change). `KeyCheck.mdblist`.
- `SettingsHub.kt` (`ApiKeysPage`): field, check, remove, phone entry.
- `PhoneImport.kt`: field `mdb` on `/keys`, `toKeys`, link text.
- `DictT140.kt` (14 languages, drafted, not reviewed by native speakers), `Lang.kt`, `DictT140Test`, `PhoneImportTest`.
- Backup and sync already take every entry of `ipvio_keys`; nothing changed there.
- Docs, CHANGELOG, behaviour B-099.

## Not done / open

- **Use of the key** (lists as rows or categories, ratings): not started. `docs.mdblist.com` was not reachable from the cloud session (network allow-list), so endpoints, field names and limits are **unverified**. The check call `GET https://api.mdblist.com/user?apikey=` comes from memory and must be confirmed.
- Decide what the key is used for (ratings like OMDb, user lists, or both); plan and approval first (CLAUDE.md section 6/7).

## Risks

- A wrong check endpoint would show "Error" for a valid key; the key is saved either way.

## Test results

Not run (no Android SDK or Kotlin compiler here). Manual steps: B-099.
