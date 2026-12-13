# T-252: mobsfscan security scan in the PR checks

**Status:** planned, waiting for maintainer approval (CLAUDE.md section 6). Nothing implemented yet.
**Depends on:** `docs/SECURITY.md`, `docs/quality/`, `docs/TESTING.md`.

## Goal

Add the static security scanner mobsfscan (named in CLAUDE.md section 11) to pull requests. It finds insecure patterns in the Android code, such as cleartext traffic, weak crypto and exported components. Relevant for the open items in CLAUDE.md section 10 (plain HTTP phone remote, plaintext fallback in `Secrets`).

## Affected files

- `.github/workflows/pr-checks.yml` (new job; needs approval, section 6).
- `docs/quality/` (baseline report, dated).
- `docs/SECURITY.md` (new section on the scanner).

## Acceptance criteria

- The job runs on each pull request, uploads a report, and reports only findings that are new compared with the baseline.
- Existing findings are recorded as **existing** in the baseline file, not suppressed without a written reason (CLAUDE.md 11).
- Tool version is checked for compatibility before it is added (CLAUDE.md 11).

## Risks

- Adding a new tool is a dependency change (section 6). Approval needed.
- Many findings are false positives for an IPTV app (e.g. plain HTTP by design for the local phone remote). Each suppression needs a written reason.
- The scanner itself must be pinned to a version, not "latest".

## Documentation needed

- `docs/TESTING.md` (CI section and test list)
- `CHANGELOG.md` (only if the change is visible to users; CI-only changes are listed as internal)
- `docs/tasks/WORK_STATE.md` (handoff)

## Test results

Not run. No Gradle or Android SDK in the assistant environment; the test steps are for the maintainer after the workflow runs in GitHub.
