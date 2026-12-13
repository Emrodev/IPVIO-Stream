# T-255: Secret scan with gitleaks

**Status:** planned, waiting for maintainer approval (CLAUDE.md section 6). Nothing implemented yet.
**Depends on:** `docs/SECURITY.md`, `docs/TESTING.md`.

## Goal

Scan pull requests for keys or passwords that were committed by mistake. CLAUDE.md section 10 says no keys, passwords or tokens may be in source code or logs, but no check enforces it today. The signing key and passwords are GitHub secrets only (section 12).

## Affected files

- `.github/workflows/pr-checks.yml` (new job; needs approval, section 6).
- `.gitleaks.toml` (new, only for documented allowlists, e.g. the public Trakt client ID, which is public by design).

## Acceptance criteria

- The job runs on each pull request and scans the commits of the pull request.
- Findings fail the job. Known public values (e.g. the Trakt client ID, which is public by design per `release.yml`) are on the allowlist with a reason.
- Tested once with a fake key on a branch (not pushed to `dev`).

## Risks

- A fake test key must never be committed; the test uses a local file or a temporary branch that is deleted afterwards.
- Allowlists can hide real leaks if they are too broad. Keep them narrow.

## Documentation needed

- `docs/TESTING.md` (CI section and test list)
- `CHANGELOG.md` (only if the change is visible to users; CI-only changes are listed as internal)
- `docs/tasks/WORK_STATE.md` (handoff)

## Test results

Not run. No Gradle or Android SDK in the assistant environment; the test steps are for the maintainer after the workflow runs in GitHub.
