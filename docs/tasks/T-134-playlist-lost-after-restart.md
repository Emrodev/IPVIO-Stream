# T-134 Playlist gone after a restart (analysis)

Status: analysis done (5 Dec 2026), fix planned, **waiting for the maintainer's approval** (storage of the playlist list, CLAUDE.md sections 5 and 6). No app code changed.
Report: a user says the playlist was gone after a restart.

## How the playlist list is stored
- SharedPreferences `ipvio`, key `lists_enc`: the list (name + address with login) encrypted with an Android Keystore key (`Secrets`, alias `ipvio_secrets_v1`). Plain-text key `lists` only when the keystore cannot encrypt.
- Read once per process in `PlaylistStore.ensureOnce` (`PlaylistStore.kt:349`). Shared by all profiles.
- `MainActivity.kt:250`: no saved address → the "Add playlist" screen opens at the start. To the user, this is "the playlist is gone".

## Most likely cause (plausible, not proven on a device)
1. Right after the device starts (`BootReceiver` starts the app at `BOOT_COMPLETED` when "Start with the device" is on), the Android Keystore is sometimes not ready. `SecretsLogic.kt:6` already records this: "seen on some boxes after a restart".
2. `Secrets.decrypt` then returns null. `ensureOnce` sets `unreadable = true` and starts with an **empty list** (`PlaylistStore.kt:356`).
3. **No second try:** `ensure` runs once per process (`inited`). Even when the keystore is ready a second later, the list stays empty until the app process is killed.
4. The start opens "Add playlist". The empty home says "The saved login could not be read. Please add the playlist again." (`HomeScreen.kt:791`).
5. If the user adds the playlist again, `finishSave` → `persist` overwrites `lists_enc`. The old list is kept only in `lists_enc_unreadable`, which **nothing ever reads again**, and only for the first incident (`!contains("lists_enc_unreadable")`, `PlaylistStore.kt:392`).
6. Worse case: if the keystore also cannot encrypt in that session, `persist` writes the list in plain text and **removes `lists_enc`** (`PlaylistStore.kt:394`). At the next start `lists_enc` is gone, so the app reads the plain list and does not even show the "could not be read" text.

How to confirm with the user: Settings > Diagnostics should show "The saved playlist list could not be decrypted". Also ask: Fire TV or which box, was "Start with the device" on, did force-closing and reopening the app bring the playlist back?

## Other findings in the same path
| ID | File:line | Severity | Finding |
|---|---|---|---|
| P-1 | `PlaylistStore.kt:341-346` | critical | No retry after a failed decrypt; the session keeps an empty list (steps 2-3) |
| P-2 | `PlaylistStore.kt:390-394` | high | Only the first unreadable list is kept; it is never restored even when the key works again |
| P-3 | `PlaylistStore.kt:394` | high | Plain-text fallback removes `lists_enc`; together with P-1 the old list is lost for good |
| P-4 | `PlaylistStore.kt:358-364` | medium | One damaged entry in the JSON stops the read (catch around the whole loop); the next `persist` writes the shorter list |
| P-5 | `PlaylistStore.kt:395` | low | `persist` uses `apply()`; a power cut within a moment of adding or switching may lose the change (`writePending` already uses `commit()`) |
| P-6 | `PlaylistStore.kt:400` | medium | The remembered add job (`pending_enc`) has the same keystore dependency: an add in progress is forgotten in that case (**unverified** effect) |
| P-7 | `Backup.kt:22` | info | The playlist list (`ipvio`) is not in the backup files; it travels only in the encrypted part (`Backup.kt:270`). A user without a backup has no way back (**unverified** for Drive sync) |

Checked and not a cause: profiles (the list is not per profile, `Profiles.kt:44`); `cleanupStale` deletes only `.m3u/.part/.info/.tmp` leftovers, not the stored `.bin` / `.m3u.gz` cache (`PlaylistStore.kt:380`, `634`, `653`); `General.cleanupLegacy` deletes only the old IMDb file.

## Proposed fix (needs approval; storage format unchanged)
1. `ensureOnce`: when `lists_enc` cannot be decrypted, try again a few times with a short pause (e.g. 5 × 1 s, off the main thread), and once more when the app comes back to the foreground. Only then mark it unreadable. If a later try works, load the list and the playlist.
2. While `unreadable` is true, `persist` never touches `lists_enc`: the new list is written next to it (merge on the next good read) instead of replacing it.
3. At every start: if `lists_enc_unreadable` (or the kept copies) can be decrypted now, add their entries back to the list (existing addresses stay), then remove the copy.
4. Keep every unreadable token, not only the first (new key `lists_enc_unreadable_<n>` or a JSON list; existing key unchanged).
5. Read the list entry by entry (a damaged entry is skipped, the others stay).
6. `persist` with `commit()` off the main thread (or `apply()` + `commit()` for add/remove only).
7. Text of `HomeScreen.kt:791` (protected UI string): suggest "Retry" first instead of "add again" (maintainer decides, all languages).
Tests: `PlaylistListLogic` (pure Kotlin) for merge, entry-wise parsing and the retry decision, with JVM tests; behaviour register entry; device test with the keystore cut (e.g. clear the alias in a debug build).

## Risks of the fix
Data path of every user's playlists. Merge must never duplicate entries or reactivate a removed playlist (a copy older than a removal). Approval needed before implementation.
