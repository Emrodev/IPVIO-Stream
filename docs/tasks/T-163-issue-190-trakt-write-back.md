# T-163: Write back to Trakt (mark watched, ratings, lists) (issue #190)

**Status:** plan only, not implemented. Needs maintainer approval first (CLAUDE.md section 6: authentication, sign-in permissions, privacy page, visible effect on users).
**Issue:** #190, "Feature request: write back to Trakt (mark watched, ratings, lists)".
**Behaviour entries:** existing Trakt entries B-009, B-010, B-030, B-055 describe the read direction only. A new entry is needed when the write direction is decided.

## Goal

Optional write direction to the Trakt account: a movie or episode played to the end is marked watched on Trakt, and optionally ratings and watchlist or list changes are sent. Off by default.

## Checked on origin/dev (6ca454d)

- Trakt is read only today: `TraktSync.kt` (sync of history and watchlist), `TraktLogic.kt`, `TraktAuth.kt` (token storage), `TraktSignIn.kt` (device sign-in), `PhoneImport.kt` (sign-in page on the phone), `ListImportUi.kt` (`TraktSyncPanel`).
- Tokens are stored with `TraktAuth.save`/`load`. Their storage and the sign-in are an authentication area (CLAUDE.md section 6).
- Trakt's production app request is "Read only" (from the issue). Writing needs a changed app request at Trakt, a changed privacy page (`docs/PRIVACY.md`) and changed sign-in permissions. These steps are outside the code and need the maintainer.

## Affected files (if approved)

- `TraktSync.kt`, `TraktLogic.kt`: write calls (history `sync/history`, ratings, watchlist and list items), merge rule with dry run.
- `TraktAuth.kt`, `TraktSignIn.kt`, `PhoneImport.kt`: scope of the sign-in (write permission); existing tokens must keep working or ask for a new sign-in.
- Player end-of-playback hook (watched at the end): in the player area, which is protected (CLAUDE.md section 5). Needs its own plan.
- `docs/PRIVACY.md`, `docs/BEHAVIOUR-REGISTER.md`, `CHANGELOG.md`, `docs/release-notes/`.
- Tests: JVM test for the merge rule (new `TraktWriteLogic.kt`, no Android imports).

## Risks

- Writes to a real Trakt account: a wrong merge could mark titles as unwatched or remove entries. The issue asks for: never lower watch progress, never remove existing entries.
- Sign-in change: users must sign in again or the write fails. Token storage is protected.
- Rate limits and offline handling on weak TV boxes.
- Privacy: the app then sends viewing data to Trakt. The privacy page must say so; the switch must be off by default.
- Player hook touches the protected player core.

## Options

**A (recommended): phase 1 = watched marks only, opt-in, no lists.** Send "watched" for titles finished in the app (history sync), one switch in Settings > Trakt, off by default, never remove anything on Trakt. Ratings and lists in a later task. Smallest visible change with the highest value; keeps the write surface small.

**B: full scope at once (watched, ratings, watchlist, lists).** Larger, needs the new Trakt app scope and every sign-in to be repeated. Not recommended in one step.

**C: no write direction; keep read only.** Closes the issue as "not planned". Lowest risk.

## Merge rule (proposal from the issue, to be confirmed)

- The newer change wins between app and Trakt, and watch progress is never lowered.
- Dry run first: the count of changes is shown before the first write.
- Nothing is removed from Trakt.

## Open questions for the maintainer

1. Approve option A (watched marks only, opt-in) or B or C?
2. Is a changed Trakt app request (write scope) and a new sign-in for users acceptable?
3. Player hook: approve a separate plan for the end-of-playback event (protected area)?
4. Privacy page wording: who writes it (English, per CLAUDE.md section 4)?

## Test steps for the maintainer (once implemented)

1. Settings > Trakt: switch off by default; turn on; sign in again if asked.
2. Play a movie to the end. On trakt.tv the title shows as watched within a few minutes.
3. Mark a title unwatched on trakt.tv, then play it partly in the app: Trakt must not be changed to lower progress.
4. Turn the switch off: no new entries reach Trakt.

## Documentation needed after a decision

- `docs/PRIVACY.md` (write direction, switch, data sent), `docs/BEHAVIOUR-REGISTER.md` (new entry), `CHANGELOG.md`, `docs/release-notes/` if released.

## Test results

- Checks run: code survey on `origin/dev` (6ca454d). No build, no JVM test, no device test (no Android SDK or device here, no Trakt account).
