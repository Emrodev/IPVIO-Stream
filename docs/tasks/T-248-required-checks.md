# T-248: Required status checks on dev and main

**Status:** not done, waiting for you
**Depends on:** None. This task has no code change.

## Goal

Make the CI checks blocking: a pull request with a red check must not be merged. Today the workflows run, but nothing in the repository says that a check must pass. Whether branch protection is already set is **unverified** (not visible from the repository).

## Affected files

- No file change. GitHub repository settings: Settings > Branches > branch protection rules for `dev` and `main`.
- Required checks: `Build APK / build` and `PR checks / test-change-warning` (the warning job never fails, so it only documents the rule).

## Acceptance criteria

- A pull request into `dev` cannot be merged while `Build APK / build` is red or missing.
- A pull request into `main` (the release merge) requires the same check.
- Direct pushes to `main` stay blocked (CLAUDE.md section 16).
- Maintainer confirms by a test PR with a deliberately failing test (closed without merge).

## Risks

Only the repository owner can change this; the assistant cannot verify or set it. Administrators may still bypass unless "Do not allow bypassing" is set. Changing branch rules affects everyone who pushes to `dev` and `main`.

## Documentation needed

- `docs/TESTING.md` (CI section and test list)
- `CHANGELOG.md` (only if the change is visible to users; CI-only changes are listed as internal)
- `docs/tasks/WORK_STATE.md` (handoff)

## Test results

Branch protection is **not set** on `dev` or `main` (checked with the GitHub API: "Branch not protected"). Setting it changes who can merge, so it was not done without your confirmation. Required checks after confirmation: `Build APK / build`, `PR checks / rule-checks`.

Not run: Gradle (no SDK here), GitHub Actions (runs after the push).
