# T-262 – Automated bug reporting (issue #388): plan a privacy-first report

## Goal

Make bug reports easier to get from users, as asked in issue #388, without sending anything automatically at first.

Step 1 (this task): redact usernames, passwords and playlist URLs that contain credentials from every diagnostic log before the log is shown, shared or sent. Create an export the user can share on purpose (share sheet or the existing phone page), with no server and no cost.

Later, optional (separate decision, not part of this task): automatic crash reports to a free endpoint. Options 2 and 3 from the planning discussion are kept open. Automatic sending is off by default.

Dependencies: none for step 1. Automatic sending depends on the maintainer's decision on the endpoint and on any new dependency (CLAUDE.md sections 6 and 10).

## Changes

TBD after the analysis step. Expected areas, to be confirmed by reading the code:

- The diagnostic log writer (Settings > Diagnostics > Log): add a redaction step so that usernames, passwords and credentials in playlist URLs are removed before a line is kept or shown. Reason: the log is the source for every shared report.
- The "Open on phone" report (phone page): apply the same redaction to the text it serves. Reason: the report is shared with the phone and must not leak credentials. Route names and parameters stay unchanged (CLAUDE.md section 5).
- A share action that hands the redacted report to the Android share sheet. Reason: a free, user-controlled way to send a report. No network call from the app.
- Pure-Kotlin redaction logic in a `*Logic.kt` file without Android imports, so JVM tests can cover it (CLAUDE.md section 17).
- A unit test file in `app/src/test/java/com/ipvio/stream/` for the redaction logic.

## Not changed

- SharedPreferences names and keys, stored file names, backup JSON keys (CLAUDE.md section 5).
- Manifest components and the phone-remote routes `/r` and `/b/CODE` (CLAUDE.md section 5).
- UI strings: any new text must be English in the dictionaries, and no German text is added to GitHub or docs (CLAUDE.md section 4).
- Player and IPTV core: `PlayerScreen.kt`, playlist sources, EPG (CLAUDE.md section 5).
- No new network endpoint, no new dependency, no change to `INTERNET` permission.

## Acceptance criteria

1. A log line that contains a username or password in an Xtream or Stalker playlist URL is shown without them in Settings > Diagnostics > Log.
2. Credentials in the playlist URL are replaced by a fixed mark. The mark does not reveal the length of the original value.
3. The "Open on phone" report contains no usernames, passwords or credential URLs.
4. The share action opens the Android share sheet with the redacted text and sends nothing by itself.
5. The redaction logic has JVM unit tests that cover: Xtream URL with user and password, Stalker portal URL, M3U URL with a token, a line with no credentials (unchanged), and an empty line.
6. No line of the log is lost apart from the redacted parts. Line count and order stay the same.
7. The app makes no new network request for this feature.
8. Behaviour register: the diagnostics entries (B-020, B-023, B-046 and related) are checked against the change.

## Risks

- Redaction may miss a credential format we have not seen (for example a token in a path). Mitigation: list known formats in the code and in the test file; mark unknown formats as unknown.
- Redacting too much makes the log useless for support. Mitigation: keep host names and paths, and remove only the secret parts.
- The share sheet is not available or behaves differently on Fire TV. Mitigation: keep the phone page as the path on TV and check on device.
- Touching the log writer affects every diagnostic line. Mitigation: keep the change small, test on device with a real playlist.

## Documentation

- `docs/FEATURES.md` (section "Network, privacy and connections"): describe how reports are made and what is removed.
- `docs/SECURITY.md`: note the redaction of credentials in logs.
- `docs/BEHAVIOUR-REGISTER.md`: update the diagnostics entries that the change touches.
- `CHANGELOG.md`: user-facing entry under `## Unreleased`.

## Test results

- not run (planning task; no code changed yet)
- Gradle, unit tests, device tests: not run. The assistant cannot run Gradle here (CLAUDE.md section 3).

## Status

Needs maintainer approval before implementation.

`planned`
