# T-156 – Issue #112: saved playlists vanish on Fire TV (key of the saved list is missing or changed)

Status: **approved by the maintainer: step 1 (diagnostics) and option B. Implemented, not built, not device tested.**

## Report
Fire TV only (Google TV is fine). The playlist (Xtream login) "disappears after a while". Latest log from a 1.5.2 device: "The saved playlist list could not be decrypted" right at start.

## What the code does (verified)
- `PlaylistStore.persist()` stores the list (name, URL with login) as one token `lists_enc` in the `ipvio` preferences, encrypted by `Secrets` with one Android Keystore key (alias `ipvio_secrets_v1`, AES-256-GCM).
- `PlaylistStore.ensureOnce()` reads it. If `Secrets.decrypt` returns null, the list stays empty, `unreadable = true`, the diagnostics line above is written, and the empty home screen asks to add the playlist again.
- Already fixed (1.4.4 to 1.5.x): the unreadable token is no longer overwritten (copy in `lists_enc_unreadable`); `Secrets.key()` never creates a new key while the alias still exists (`SecretsLogic.keyAction`).
- `Secrets.key()` and `decrypt` swallow every exception and return null. Three different situations therefore look the same: (a) the alias is gone, (b) the alias exists but the key cannot be read now, (c) the key reads but the token does not match (changed key, damaged token).
- `lists_enc_unreadable` is only stored. Nothing ever tries to read it again, so even a key that works again later does not bring the list back (T-027 note).
- Backups do not contain logins unless the user chose "with playlists"; `allowBackup` is `false`. There is no second copy of the login on the device.

## Cause
Unconfirmed. Known: after 1.5.2 (which has the T-056 fix) the token is still unreadable at start, so the key as it stands does not decrypt it. The case (a) alias lost is what T-056 cannot prevent: the new key then replaces nothing, but the old token is unreadable for good. Why the alias or key changes on some Fire TV sticks is **unverified** (keystore reset by the system, a different key after an update or restore are possible; no data). The current log line cannot tell (a), (b) and (c) apart.

## Plan (needs approval)
**Step 1 – diagnostics only (small, no change to stored data).** In `Secrets`, record why a key or token fails: alias exists yes/no, key readable yes/no, exception class name (no key material, no token), and at decrypt: failure class. One line in the diagnostics report next to the existing "could not be decrypted" line. Pure formatting in `SecretsLogic` so a JVM test can cover it. Files: `Secrets.kt`, `SecretsLogic.kt`, `PlaylistStore.kt` (one call), test `SecretsLogicTest`. Reason: without it the next log from the reporter will not tell us the cause.

**Step 2 – recovery, choose one (needs your decision):**
| Option | What | For | Against |
|---|---|---|---|
| A | Keep the list readable without the Keystore: a second token under an app key stored in the app's private files, used only when the Keystore token cannot be read | List survives any Keystore loss | Key sits beside the data (same level as the existing plain-text fallback on boxes without keystore); a security downgrade, needs your decision; new stored file |
| B | Store the non-secret part (playlist name and host, without user and password) in a separate plain entry | Home screen shows the playlist names and asks only for the login again; no downgrade of secrets | Login still has to be typed; host names are stored in plain text; Xtream URLs need safe splitting of the login |
| C | Retry `lists_enc_unreadable` at every start when the key state changes | Fixes only case (b) | Does nothing for (a) and (c) |
| D | Nothing more after step 1; decide with the log | No risk | The problem stays for the reporters |

Recommendation: step 1 now, then decide on A, B or C with the log. If the maintainer wants a fix without waiting, B (no security downgrade) is the best balance; A only if you accept a key beside the data.

## Risks
Step 1: low (no stored format change). Step 2 A/B: storage change with data risk and a secrets decision (CLAUDE.md section 6). No preference name, backup key or file name changes in step 1; A and B add new keys only.

## Tests and checks
None run for code (no code changed). Planned: `SecretsLogicTest` for step 1 (pure), a test for the host split if B is chosen. Gradle, device test: not available here.

## Test steps for the maintainer (after step 1)
1. Update over an existing install: playlists still load.
2. Fire TV: use for some days, restart several times. When a playlist disappears, send the diagnostics report (new line shows alias, key and exception class).

## Implemented (approved: step 1 and option B)
| File | Change |
|---|---|
| `SecretsLogic.kt` | `stateLine(...)`: pure diagnostics text (yes/no and class name only) |
| `Secrets.kt` | remembers alias seen, key readable, key error class, decrypt error class; `stateLine()` |
| `SavedListHintLogic.kt` | new, pure: encode, decode, line of host names (max 10, 100 characters each) |
| `PlaylistStore.kt` | `persist()` writes `lists_hint` (host names from `hostOf`, no login) when the list is not empty; an empty list never clears it while the saved list is unreadable. `ensureOnce()` reads it into `unreadableHosts` and adds the `Secrets.stateLine()` line to the diagnostics |
| `HomeScreen.kt` | under the existing notice: "Saved playlists:" and the host names |
| `DictEn1.kt` | English row "Saved playlists:" (other languages fall back to English; translation later) |

New preference key `lists_hint` (plain text, host names only) in the existing `ipvio` preferences. Nothing existing is renamed or removed. It is created at the next save of the list, so a box that is already broken has no hint until a playlist is saved again.

## Checks
- JVM tests `SecretsLogicTest` and `SavedListHintLogicTest`: 10 of 10 passed (compiled and run here with the Kotlin compiler from Gradle). 
- Not run: Gradle build, Android Lint, device test.
- Not changed: the encrypted list, the key handling, backup keys.

## Still open
Hosts are known only after the next save with this version, so a list that is already broken shows no hosts (the reporter must add it again once). The hint does not restore the login.
