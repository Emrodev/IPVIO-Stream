# T-250: Release job checks the release notes

**Status:** planned, waiting for maintainer approval (CLAUDE.md section 6). Nothing implemented yet.
**Depends on:** `.github/workflows/release.yml`, `docs/RELEASE.md`, `docs/release-notes/TEMPLATE.md` (reference only).

## Goal

Before a release is published, fail the release when the notes file is missing, or when the highlight lines exceed 300 characters. Today the workflow silently falls back to GitHub's pull request list (`release.yml`, step "Publish GitHub release") and cuts the update text without a warning.

## Affected files

- `.github/workflows/release.yml` (new step before "Create IPVIO-Stream.apk and update.json"; needs approval, section 6).
- `.claude/scripts/check-release-notes.sh` (existing script, to be reused or checked; **unverified** whether it already covers the 300-character rule).

## Acceptance criteria

- Release job stops with a clear message when `docs/release-notes/v<versionName>.md` does not exist.
- Release job stops when the joined highlight text is longer than 300 characters (the limit that `Round17Logic.kt` cuts at).
- Tested with a dry run on a branch (no release created).

## Risks

- A failing release job after the tests are green but before publishing only delays the release; nothing is published half-way.
- The check must not block the release if the notes file is correct; test with the current `docs/release-notes/` files first.

## Documentation needed

- `docs/TESTING.md` (CI section and test list)
- `CHANGELOG.md` (only if the change is visible to users; CI-only changes are listed as internal)
- `docs/tasks/WORK_STATE.md` (handoff)

## Test results

Not run. No Gradle or Android SDK in the assistant environment; the test steps are for the maintainer after the workflow runs in GitHub.
