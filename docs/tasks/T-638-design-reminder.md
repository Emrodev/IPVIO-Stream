# T-638: the design standard binds contributors, and Claude reminds of it

## Goal

The maintainer (December 2026): everyone has to keep to the new design, contributors included, and Claude has to remind them. T-480 made `docs/DESIGN.md` binding; the duty to remind was not written down.

## Affected files

`CLAUDE.md` (section 19), `CONTRIBUTING.md`, `.github/pull_request_template.md`, `.claude/skills/ui-system/SKILL.md`, `docs/DESIGN.md` (status line), `CHANGELOG.md`, `docs/tasks/WORK_STATE.md`. No app code, no workflow.

## Acceptance criteria

- The rules name contributors and AI assistants.
- CLAUDE.md says when Claude reminds: before UI work, when a request does not fit, in a review, in the report.
- The pull request template asks for the maintainer's decision when a change deviates.

## Risks

None for the app. The reminder works only where Claude is used; there is no automatic comment on pull requests.

## Test results

Documentation only. `behaviour-check.sh` (0 markers missing), `ui-check.sh`, `protected-check.sh` and `english-check.sh` without findings. No build, no device test needed.

## Status

Done, waiting for the merge into `dev`.
