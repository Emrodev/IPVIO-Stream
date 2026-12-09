# T-175: Optional updates, playlists lost after a box restart, M3U titles cut at a comma (issue #255)

**Status:** analysed, plan only. The issue bundles three topics. All three touch protected areas or need a product decision (CLAUDE.md sections 5 and 6): the update flow (removal of features), the stored playlist list (user data, keystore), the M3U parser (IPTV core). Split into three tasks, one per topic, as the reporter offers.
**Issue:** #255 by an outside contributor, with a branch on a fork (not read or merged here; not trusted until reviewed).
**Behaviour entries:** B entries for the update flow, the playlist list and M3U parsing must be checked before any change.

## Topic 1: updates feel forced (product decision)

- Facts on dev: `update.json` carries `minSupportedCode` and `mandatory` (`AppUpdate.kt`, `UpdateInfo`); a window, a bell entry and a check at start exist (`MainActivity.kt` starts `AppUpdate.startCheck` after `UPDATE_CHECK_DELAY_MS`).
- The proposal removes the window, the bell entry, the auto-check switch and required updates, and deletes three files. That removes features and touches signing-adjacent update checks: approval needed (section 6). `release.yml` copies the highlights into `update.json` (section 18), so the notes flow is affected too.
- **Recommendation:** the soft option first: no update window while a channel is playing, and `mandatory` ignored unless the maintainer sets it for a broken release. Smaller, keeps the safety net. Decision is the maintainer's.

## Topic 2: playlists disappear after a box restart (bug)

- Claim: right after boot the Android keystore is not ready, `PlaylistStore.ensureOnce` cannot decrypt `lists_enc`, starts empty, and a later `persist()` overwrites the stored list. Not verified here; the code of `ensureOnce`, `persist` and `lists_enc_unreadable` has to be read before a plan is final.
- Touches user data and `Secrets`. A new additive key (`lists_enc_stash`) is a storage change: approval needed. No existing key may be renamed.
- **Recommendation:** treat as a high-value bug. First: do not write over an unreadable stored list (the smallest safe change), then the retry. Needs the code read and a pure-logic test.

## Topic 3: M3U title cut at a comma (bug)

- Verified on dev: `Models.kt` line 504, `name = l.substringAfterLast(',').trim()` takes the text after the last comma of `#EXTINF`. "Twilight, chapitre 2 : Tentation" becomes "chapitre 2 : Tentation". The reporter's idea (first comma outside quoted attributes) is sound.
- Risk: item ids and the series key must not change (favourites, history, resume). The reporter keeps kind, season/episode and series key from the old name. Needs a test with real lines (commas inside `tvg-name="..."`, no attributes, empty name).
- **Recommendation:** implement after approval as its own task with a pure `M3uNameLogic.kt` and tests. Check how many existing titles change (ids for movies derive from the address, not the title, per T-170).

## Next step

1. Maintainer: decide topic 1 (soft option or removal), approve topics 2 and 3 as separate tasks (suggested T-176, T-177).
2. Answer the contributor (the maintainer's call; I did not comment).

## Test results

Code read only (Models.kt, AppUpdate.kt). No build, no JVM test, no device test. The fork branch was not fetched.
