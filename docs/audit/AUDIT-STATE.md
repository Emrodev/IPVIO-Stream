# Audit state: full app audit

Branch: `audit/full-2026-12-24` (from `origin/dev`). Findings and docs only, no fixes.
Process: `.claude/skills/app-audit/SKILL.md`.

| # | Stage | Model | Effort | Status | Output |
|---|-------|-------|--------|--------|--------|
| 0 | Inventory | Sonnet 5.5 | medium | done (run by Haiku 5.5, low; see note) | `docs/audit/stage-0-inventory.md` |
| 1 | Start and loading | Opus 5.5 | high | open | |
| 2 | Player and Live TV | Opus 5.5 | high | open | |
| 3 | Sources and EPG | Opus 5.5 | high | open | |
| 4 | Screens (performance and focus) | Opus 5.5 | high | open | |
| 5 | Settings and data safety | Opus 5.5 | high | open | |
| 6 | Network, phone remote, security | Opus 5.5 | max | open | |
| 7 | Downloads, Sport Hub, extras | Sonnet 5.5 | high | open | |
| 8 | UI and UX review | Opus 5.5 | high | open | |
| 9 | Wording | Sonnet 5.5 | medium | open | |
| 10 | Tests and tech debt | Sonnet 5.5 | high | open | |
| 11 | Summary and roadmap | Opus 5.5 | high | open | |

Note on stage 0: the skill recommends Sonnet 5.5 for this stage. It was run by Haiku 5.5 at low effort, so treat the counts as a first pass. Stages 1 to 6 need Opus 5.5 and must not be run on Haiku.

Next: stage 1, new chat, Opus 5.5, effort high, command `/app-audit`.
