# T-139 Impeccable as review tool (hybrid, DESIGN.md stays the rule source)

Status: **done, device steps open** (no app change)

## Goal
Adopt the Impeccable design skill (pbakaus/impeccable, Apache-2.0) as a review tool next to `ui-system`.
Decision by the maintainer: hybrid. `docs/DESIGN.md` stays the single rule source; Impeccable gives review
commands and checks. Differences between the two are decided one by one, never silently.

## Affected files
- `.claude/skills/impeccable/` (new): upstream skill 4.13.1 copied from `main` at commit `2c8eadf` (2026-12-05), including
  `scripts/engine-checksums.txt` and `scripts/VERSION` (engine 0.1.35).
- `.claude/settings.local.json` (new, local hook entries written by `impeccable hooks on`)
- `.impeccable/config.json` (new): `telemetry: false`, `hook.enabled: true`
- `.impeccable/config.local.json` (local, not committed): hook consent
- `.gitignore`: Impeccable ignore block copied from the upstream README
- `.claude/skills/ui-system/SKILL.md`: section on Impeccable review
- `CHANGELOG.md`: one line (no app change)

## Decisions (maintainer, via question)
- Role: hybrid (DESIGN.md is the rule source).
- Hook: on (runs the engine on every UI edit, outside model approval).
- Telemetry: off.

## Verification
- Engine binary `impeccable-linux-x64` from release `engine-v0.1.35` downloaded and its SHA-256 compared with
  `scripts/engine-checksums.txt`: match (`a11f6e63…8334`).
- `SKILL.md` identical to upstream.
- `impeccable detect` smoke test on one HTML file: runs, reports one finding, exit 2 (documented meaning: findings).
- `impeccable install` NOT usable here: it downloads a bundle from impeccable.style, which the session blocks.
  The files were copied by hand from the repository instead.
- `impeccable telemetry off` and `impeccable health` status: off.
- Not run: the detector on any Kotlin/Compose file (it scans web files only), `critique`/`audit` on the app (needs a running UI).

## Not used on purpose
`login`, `health on`, `world`, `journeys`, `walkthrough`, `taste`, `context` (may contact the roll API / catalog).

## Risks
- The hook runs the engine unsandboxed with the agent's network access (per upstream `reference/hooks.md`).
  The launcher checks the downloaded engine against the checksum manifest before running it.
- The first run downloads the engine (about 27 MB). The hook timeouts are 5 s (SessionStart, PostToolUse) and 30 s (Stop);
  a first run may time out. Not tested on the maintainer machine: **unverified**.
- The detector does not read Compose code; for `Ui.kt`/`Components.kt` it finds nothing. Review stays manual.

## Test steps (maintainer)
1. Open the project in Claude Code and accept the project hook if asked (`/hooks` or the trust prompt).
2. Edit a web file (for example `docs/DESIGN.md` is not UI; use any `.html` file) and check that the hook reports
   findings, not errors. Then `.claude/skills/impeccable/scripts/impeccable detect <file>` by hand.
3. Run `/impeccable critique <screen>` only as a review; do not apply its suggestions to DESIGN.md without a decision.
4. Confirm `.impeccable/config.local.json` is not in `git status`.

## Documentation
CHANGELOG line (no user-visible change). `docs/DESIGN.md` unchanged.
