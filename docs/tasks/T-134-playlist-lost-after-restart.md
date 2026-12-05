# T-134 Playlist gone after a restart (analysis)

Status: implemented (5 Dec 2026) after the maintainer's approval, built (release, session), not device tested. Storage format unchanged (one new key `lists_enc_kept`).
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

## Implementation (approved by the maintainer on 5 Dec 2026)
| File | Change |
|---|---|
| `PlaylistListLogic.kt` (new) | Pure rules: entry-wise parse, merge without duplicates, kept copies (max 5), retry pauses |
| `PlaylistStore.kt` | `ensureOnce`: 2 quick retries (250 ms) before "unreadable"; entry-wise read; kept copies merged back at every start. `retryUnreadable`: background retries for about a minute (main thread for the list, keystore on IO), then merge, write with `commit`, `restored++`. `persist`: while unreadable, every unreadable copy goes to `lists_enc_kept` (no longer only the first); `sync` write for add, remove and restore. Old key `lists_enc_unreadable` is still read and removed once restored |
| `MainActivity.kt` | `onResume` calls `retryUnreadable`; when `restored` changes, the "Add playlist" screen closes (the existing reload then loads the playlist) or an empty home loads the saved playlist |

Covered: P-1, P-2, P-3, P-4, P-5. Not changed: P-6 (remembered add job), P-7 (backup content), the protected text of `HomeScreen.kt:791`.

Tests: `PlaylistListLogicTest` 8/8, run here on the JVM (kotlinc 2.0.21 + JUnit 4.13.2 + org.json 20250517). Syntax check of `PlaylistStore.kt` and `MainActivity.kt` without errors. Not built with Gradle, not device tested.

## Device test steps
1. Normal start with a saved playlist: it loads as before; Settings > Diagnostics has no "could not be decrypted" line.
2. Turn on "Start with the device", restart the box 3 times: the playlist is there every time (at most a moment on "Add playlist").
3. Add a second playlist, switch the TV off at the plug within 5 s, switch on: both playlists are there.
4. Remove a playlist, restart: it stays removed.
5. Debug build only (simulates the keystore problem): make `Secrets.decrypt` return null for the first 3 s after process start. Start: "Add playlist" shows, then closes by itself within a few seconds and the playlist loads; Diagnostics shows "The saved playlist list could be read again".
6. Same debug build, add the same playlist again during those 3 s: afterwards it is in the list once.

## Build in the session (5 Dec 2026)
The first real Gradle build found an error: an edit had removed `cleanupStale` (`Unresolved reference`). Restored unchanged (PR #4, merged into `dev` and `main` with PR #5). Then `assembleRelease` succeeded (23.3 MB) and `testDebugUnitTest` ran 919 tests with 0 failures. The test APK was signed with a temporary key, so it cannot update installed apps. Not device tested.
