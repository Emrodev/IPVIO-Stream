# T-158 – Issue #112: playlists delete themselves (analysis of every delete and overwrite path)

- **Issue:** #112 "Playlist Delete by itself" (reporter pepeo8, Xtream login; second reporter: Fire TV only, never on Google TV, seen on 1.4.4; reopened 30 Nov 2026 with a 1.5.2 log line "The saved playlist list could not be decrypted" at start)
- **Status:** analysis done; the maintainer left the open questions to the assistant (8 Dec 2026), see "Decisions". S1 to S4 implemented, not compiled, not device tested
- **Branch:** `claude/issue-112-playlist-delete` (from `origin/dev` at `ea94284`)
- **Related:** T-027 (unreadable list kept, 1.4.4), T-056 (no new key over an existing alias, 1.5.1), **T-156** (branch `claude/issue-112-playlist-vanishes`, not in `dev`, no pull request: diagnostics line and host-name hint, approved there and implemented, not built)
- **Dependencies:** T-156 touches the same two functions (`PlaylistStore.ensureOnce`, `persist`). Decide the order first (open question 1).

## Goal

Find every place that can delete, overwrite or hide the saved playlists, decide which of them can explain the reports, and propose a fix that keeps user data. No code change before approval.

## How the playlists are stored (verified on `dev`)

| What | Where | Notes |
|---|---|---|
| List of playlists (name, URL with user and password) | SharedPreferences `ipvio`, key `lists_enc` | One token, AES-256-GCM, key alias `ipvio_secrets_v1` in the Android Keystore (`Secrets.kt:21-22`) |
| Plain-text fallback | `ipvio` / `lists` | Written when `Secrets.encrypt` returns null (no keystore, or key unreadable). Old installs also had `url` |
| Copy of an unreadable list | `ipvio` / `lists_enc_unreadable` | Written once by `persist()` (T-027). **Never read anywhere** |
| Active list, extra lists | `ipvio` / `active`, `multi` | |
| Add job in progress | `ipvio` / `pending_enc` or `pending` | Same key as above |

- The `ipvio` file is **not** profile-scoped: it is not in `Profiles.SCOPED` (`Profiles.kt:53-57`), so a profile switch or a profile delete (`Profiles.kt:155`, clears only `SCOPED` names with `_p<ID>`) never touches the playlists.
- `ipvio` is **not** in `Backup.NAMES` (`Backup.kt:23-40`). A restore never clears it. Playlists in a backup are only **added** through `PlaylistStore.importLists` (`Backup.kt:271-273`).
- `android:allowBackup="false"` (manifest line 35): Android's own backup does not move the preferences to another device without the key.
- The same Keystore key is also used by `DriveSync.kt`, `TraktAuth.kt`, `AppVpn.kt`. If the alias is missing, whichever of them encrypts first creates the new key.

## Every path that removes, overwrites or hides the list

| # | Path | Trigger | Code | Can it explain #112? |
|---|---|---|---|---|
| P1 | User "Delete" in Settings > Playlists | User, with confirm button | `PlaylistEditDialog.kt:117-119` → `PlaylistStore.remove` (`PlaylistStore.kt:763-778`) | Only if done by mistake |
| P2 | Delete from the phone remote (`/api/pldel`) | User on the phone, needs the 4-digit access code | `RemoteMore.kt:40-43` → `removeAsync` (`PlaylistStore.kt:2205`) | Unlikely; would need the code |
| P3 | `PlaylistStore.clear()` | none | `PlaylistStore.kt:2841` | No: no caller found (dead code) |
| P4 | Start: `lists_enc` cannot be decrypted | Key missing, changed, or unreadable at that moment | `ensureOnce`, `PlaylistStore.kt:526-530` | **Yes.** The list stays empty in memory, `unreadable = true`, one diagnostics line |
| P5 | Start with an empty list opens Add playlist | Follows P4 | `MainActivity.kt:259` (`savedUrl == null` → add screen) | **Yes, this is what the user sees.** The app opens on Add playlist, as if the list was deleted. The notice "The saved login data could not be read…" is only on the empty home screen (`HomeScreen.kt:845`), behind the add screen |
| P6 | Next save after P4 **with the key working again** | User adds the playlist again, restores a backup, imports from the phone (`finishSave` `:2711`, `importLists` `:613`) | `persist`, `PlaylistStore.kt:564-566` | **Yes, real data loss.** The guard copies the old token only if it still cannot be decrypted *now*. If the key failed only for a moment at start (case b below) the old token now decrypts, no copy is kept, and `lists_enc` is overwritten with the new, shorter list. The old list, with every other playlist and its name, is gone |
| P7 | Next save after P4 **with the key still unreadable** | Same triggers | `persist`, `PlaylistStore.kt:567` | **Hidden loss.** `encrypt` returns null, the new list goes to plain `lists` and `lists_enc` is removed. The old token survives only in `lists_enc_unreadable`, which nothing reads, so it never comes back even when the key works again |
| P8 | Second incident | P4 happens again after the user re-added | `persist`, `PlaylistStore.kt:565` (`!contains("lists_enc_unreadable")`) | **Yes.** Only the first unreadable token is kept. The token of the second incident is overwritten without a copy |
| P9 | Damaged JSON inside a readable token | Broken entry (no `name` or `url`) | `ensureOnce`, `PlaylistStore.kt:531-537` (one `try` around the loop, `catch` empty) | Low. Entries after the broken one are dropped without a message; the next save writes the shortened list |
| P10 | Key replaced by old versions | Transient `getKey` failure on 1.5.0 and older | `Secrets.key()` before T-056 (1.5.1) | **Likely for the 1.5.2 log.** A token whose key was replaced before 1.5.1 stays unreadable after the update. The 1.5.2 line can be this old damage and not a new incident |
| P11 | Alias really gone | OS or keystore reset on the box | `Secrets.key()` → `GENERATE` (`SecretsLogic.kt:83-87`) | Possible, cause on Fire OS **unverified**. A new key is made, old tokens cannot be recovered |
| P12 | Two threads create the key at the same moment | Alias missing, two `Secrets.encrypt` calls race (e.g. Drive sync worker and a playlist save) | `Secrets.key()` has no lock | Low; only after P11. The second key replaces the first one |

Not found: no delete on a failed login, a failed refresh, an expired account or a bad server answer. `load()` failures set `error` or `refreshError` and call `failPending`; they never remove a list entry (only `remove()` calls `lists.removeAt`). The add job (`pending`) never touches `lists`. Drive sync (`LiveSync.kt`) does not touch playlists; its undo copy is written without playlists.

## Can the user have deleted it?

Possible (P1, P2) but it does not fit the reports: both reporters say "by itself", the second sees it only on Fire TV, and the 1.5.2 log shows the decrypt failure at start. A deletion would not log that line.

## Cause (ranked; none confirmed on a device)

The key the app uses at start cannot decrypt `lists_enc`. Three situations cannot be told apart in the current log (T-156 adds that line):

- **a) alias gone** (P11): unrecoverable with the current design.
- **b) key unreadable for a moment** (Fire TV after a restart, the T-056 hypothesis): the list is not lost yet, but **P5 sends the user to Add playlist, and adding it again (P6) then destroys the old list for good.** Before T-027 and T-056 the same thing happened without the extra step.
- **c) key reads but does not match** (P10: replaced by an older version): unrecoverable.

New in this analysis: P6, P7 and P8. They turn a temporary key problem into a permanent loss, and the user's natural reaction (add the playlist again) triggers them.

## Change proposal (needs approval)

Pure logic in a new `PlaylistKeepLogic.kt` (no Android imports), JVM test `PlaylistKeepLogicTest.kt`.

| Step | Change | Files | Covers | Storage change |
|---|---|---|---|---|
| S1 | **Never lose the old token.** In `persist()`, while the start read failed (`unreadable`), keep the old `lists_enc` before writing, whether or not it decrypts now. Keep up to 3 different unreadable tokens instead of one | `PlaylistStore.kt` (`persist`), `PlaylistKeepLogic.kt` | P6, P7, P8 | Yes: `lists_enc_unreadable` holds a small JSON array of tokens instead of one token (old single value read as a list of one); or a second key `lists_enc_unreadable2`. Nothing renamed or removed |
| S2 | **Recover when the key works again.** At start, if `lists_enc` fails, try again 2 more times with a short wait (about 300 ms). On every start, and before every save while `unreadable`, try the kept tokens; if one decrypts, add its playlists that are not in the list yet (by URL), clear `unreadable`, save | `PlaylistStore.kt` (`ensureOnce`, `persist`), `PlaylistKeepLogic.kt` | Case b, P7 | Marks a kept token as recovered (new key, e.g. `lists_enc_recovered`) so a playlist the user deleted later is not added back |
| S3 | **Damaged entry does not cut the list.** `try` per entry in `ensureOnce`; a skipped entry is logged and, if any was skipped, the original token is kept like in S1 | `PlaylistStore.kt` (`ensureOnce`) | P9 | No |
| S4 | **Key creation under a lock.** `Secrets.key()` synchronized | `Secrets.kt` | P12 | No |
| S5 (optional) | Show the existing notice also on the Add playlist screen when `unreadable` | `AddPlaylistScreen.kt` | P5 | No; reuses the existing text and its translations |

Not proposed again here (decisions in T-156): option A (second copy readable without the Keystore, a security downgrade) and option B (host names in plain text, implemented on the T-156 branch).

Every proposed step keeps the existing preference names, the encrypted format of `lists_enc`, the backup JSON keys and the file names. None of them helps case a or case c: there the only way back is a backup with playlists, or adding the playlist again.

## Risks

- S1, S2 write to the protected playlist store (CLAUDE.md sections 5 and 6). A wrong merge could add a playlist back that the user deleted (handled by the "recovered" mark, needs a decision) or duplicate one (merge by normalized URL).
- S2 adds up to about 600 ms to a cold start, only when the first decrypt fails.
- S1 keeps up to 3 old encrypted tokens (each a few KB) in `ipvio`; they hold logins but are encrypted like the live list.
- S4: `Secrets` is shared with Drive, Trakt and VPN; a lock only orders calls, behaviour stays the same.
- Merge conflict with T-156 (same functions).
- Nothing can be tested on a Fire TV here. A key that fails for a moment cannot be produced in a JVM test; only the decision logic can be tested.

## Documentation needed (with the implementation)

`CHANGELOG.md` (Unreleased), `docs/BEHAVIOUR-REGISTER.md` (new entry: a saved list that cannot be read is kept and comes back when the key works again; markers in `PlaylistStore.kt`, `PlaylistKeepLogic.kt`), `docs/SECURITY.md` item 6 (kept tokens), `docs/TESTING.md`, `docs/tasks/WORK_STATE.md`.

## Acceptance criteria

1. No save after an unreadable start removes the last readable copy of the old list.
2. If the key works again, the old playlists come back without user action, and nothing the user deleted afterwards comes back.
3. Existing installs keep their playlists after the update (no migration of `lists_enc`).
4. JVM tests for keep, merge and recovered-mark decisions pass in CI.

## Tests and checks run for this analysis

- Code read on `dev` (`ea94284`): `PlaylistStore.kt`, `Secrets.kt`, `SecretsLogic.kt`, `Profiles.kt`, `Backup.kt`, `RemoteMore.kt`, `PlaylistEditDialog.kt`, `MainActivity.kt`, `HomeScreen.kt`, the callers of `Backup.restoreText` and `importLists`, the manifest backup flag, release tags v1.4.4 to v1.5.2 for the T-027 and T-056 fixes.
- `.claude/scripts/behaviour-check.sh`: 313 markers, 0 missing. `english-check.sh origin/dev`: no German word. `protected-check.sh origin/dev`: no change in protected identifiers.
- Not run: Gradle, JVM tests (no code changed), device test.

## Manual test steps (after implementation, for the maintainer)

1. Update over an install with two playlists: both are there and load.
2. Fire TV: restart the box several times with two playlists saved; they stay. Send the diagnostics report if the app opens on Add playlist.
3. Simulation on a test build: replace `lists_enc` with a broken token, start, add one playlist, then put the original token back as the kept copy and restart: the original playlists come back next to the new one.
4. Delete one recovered playlist, restart: it does not come back.

## Open questions for the maintainer

1. T-156 (branch `claude/issue-112-playlist-vanishes`, approved and implemented, no pull request): open a pull request for it first and build T-158 on top, or fold both into one change?
2. Approve S1 to S4 (and S5)? Which storage form for S1: a JSON array in `lists_enc_unreadable` or extra keys?
3. Recovery rule for S2: add old playlists back only until the user deletes a playlist, or always once per kept token?
4. Can the reporters tell: Fire OS version, whether the box restarted before, and whether they had more than one playlist?

## Decisions (8 Dec 2026, delegated by the maintainer)

1. T-158 is built on `dev` alone, without T-156. T-156 (branch `claude/issue-112-playlist-vanishes`) touches the same lines of `ensureOnce` and `persist` and has to be rebased on top of T-158 before its pull request.
2. S1 to S4 are done. S5 (notice on the Add playlist screen) is left out to keep the change small; it stays a follow-up.
3. Storage form for S1: the existing key `lists_enc_unreadable` holds one token per line, at most 5, oldest dropped first. An old single value is read as a list of one. No new preference key, no renamed key.
4. Recovery rule for S2: each kept token is read once. When it can be decrypted, its playlists whose address is missing are added, and the token is removed (its content is now in `lists_enc`, written in the same edit). A playlist the user deletes afterwards does not come back. No extra "recovered" key is needed.
5. Question 4 (Fire OS version and so on): not asked on GitHub; the maintainer decides whether to ask the reporters.

## Implemented

| File | Change |
|---|---|
| `PlaylistKeepLogic.kt` (new, pure) | `decode` / `encode` of the kept tokens (one per line), `add` (no duplicates, at most 5), `mustKeep` (keep the start token even when it is readable again, keep any token that cannot be read now), `missing` (entries whose address is not in the list yet), `recoveredLine` (diagnostics, numbers only), start retry waits (2 x 250 ms) |
| `PlaylistStore.kt` | `ensureOnce`: start read tried 3 times (`decryptAtStart`); remembers the unreadable token (`startToken`); parses each entry on its own (`parseLists`); reads the kept tokens again (`recoverKept`) and saves when one was recovered. `persist`: keeps the start token or an unreadable token in `lists_enc_unreadable` before overwriting, and while the start read failed tries the kept tokens again before it writes; clears `unreadable` when the start token was recovered |
| `Secrets.kt` | `key()` is `@Synchronized`, so a missing alias cannot get two keys at once |
| `PlaylistKeepLogicTest.kt` (new) | 15 JVM tests |
| `docs/BEHAVIOUR-REGISTER.md` | B-148 (B-146 and B-147 are taken on other branches) |
| `CHANGELOG.md`, `docs/TESTING.md` | one line each |

Unchanged: preference names, the encrypted format of `lists_enc`, backup JSON keys, file names, the plain-text fallback, the UI.

Known limits:
- The start retries add up to about 500 ms, only when the first read fails. `ensureOnce` can run on the main thread.
- A recovered playlist is added at the end of the list; its old position, "shown in addition" state and main-list state are not restored. Its backup servers and settings are stored per address and are still there; the failover group is rebuilt at the next start.
- `persist` is still not synchronized (as before); two saves at the same moment could both read the kept tokens. Low risk.
- Case a (alias gone) and case c (key replaced by an old version): the kept token stays unreadable; only a backup with playlists or adding the playlist again helps.

## S5 (approved by the maintainer on 9 Dec 2026)

`AddPlaylistScreen.kt`: while `PlaylistStore.unreadable` is set, TV step 1, TV step 2 and the phone and tablet layout show the existing notice "The saved login data could not be read. Please add the playlist again." (constant `UNREADABLE_HINT`, the same German key as on the empty home screen, so all existing translations apply; no new text). Muted colour and hint size, like the other hints on that screen; placed just above the error line. The notice goes away once a kept list was read again (`unreadable` cleared in `persist`).

Fire TV test steps for S5:
1. On a test build, make the saved list unreadable (replace `lists_enc` with a broken token, or clear the app's Keystore key) and start the app.
2. The app opens on Add playlist; step 1 shows the notice under "Continue without playlist", in grey hint text. Press "Enter manually": step 2 shows it above "Add".
3. In English, the text reads "The saved login data could not be read. Please add the playlist again."; in another language, the existing translation.
4. Normal start with a readable list: Add playlist (Settings > Playlists > add) shows no notice.

Checks after S5: `behaviour-check.sh` 319 markers, 0 missing; `protected-check.sh origin/dev` no change; `ui-check.sh` 0 entries over baseline (no new colour or radius). `english-check.sh origin/dev`: 1 CODE finding, the constant `UNREADABLE_HINT`. It is the existing German translation key (CLAUDE.md section 5, same pattern as `BACKUP_HINT` in the same file), not new German text. Not compiled, not device tested.

## Checks run after the implementation

- JVM: `PlaylistKeepLogicTest` 15/15 and `SecretsLogicTest` 3/3 passed, compiled here with the Kotlin compiler 2.0.21 from the local Gradle install and run with JUnit 4.13.2.
- `behaviour-check.sh`: 318 markers, 0 missing. `english-check.sh origin/dev`: no German word. `protected-check.sh origin/dev`: no change in protected identifiers. `ui-check.sh`: 0 entries over baseline.
- Not run: Gradle build (no Android SDK), so `PlaylistStore.kt` and `Secrets.kt` are not compiled; Android Lint; device test.
