# T-480: document the design system as the binding standard

## Goal

The maintainer (December 2026): the design system is fixed; every new element has to fit it, and this has to be written down.

## Affected files

`docs/DESIGN.md`, `docs/design/implementation-status-2026-12.md` (moved history), `CLAUDE.md` (section 13, new section 19), `.claude/skills/ui-system/SKILL.md`, `.github/pull_request_template.md`, `CONTRIBUTING.md` (new), `README.md`, `PRODUCT.md`, `docs/FEATURES.md` (style list), superseded notes in older design documents, `CHANGELOG.md`.

No app code, no workflow change.

## Acceptance criteria

- DESIGN.md states that it is binding, matches the code or lists the gap (its section 9), has the component table and the new-element checklist.
- Every named component exists; links resolve.

## Risks

The parallel merge of `dev` into `redesign` can move or rename components; the table then needs an update.

## Test results

Documentation only. `behaviour-check` 1606 markers, 0 missing; `ui-check`, `focus-check`, `untranslated-check` without findings. No build, no device test.

## Status

Done. Open: running the three UI checks in CI (needs approval).
