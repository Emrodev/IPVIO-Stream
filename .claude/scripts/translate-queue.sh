#!/usr/bin/env bash
# translate-queue.sh - works through docs/tasks/TRANSLATION-QUEUE.md in batches, unattended.
#
# For each batch of texts it starts one non-interactive Claude Code run that adds the
# translations, runs the checks and leaves the result in the working tree. The script then
# commits the batch on the current feature branch. It never pushes, never merges and never
# touches main or dev.
#
# Usage:
#   .claude/scripts/translate-queue.sh                 # all batches, 60 texts each
#   .claude/scripts/translate-queue.sh --batch-size 40 --max-batches 3
#   .claude/scripts/translate-queue.sh --dry-run       # only write the batch files
#
# Requirements: git, python3, the `claude` CLI logged in with the contributor's account.
# No Gradle or Android SDK is needed; the Gradle build is the maintainer's job (CLAUDE.md section 3).

set -euo pipefail

BATCH_SIZE=60
MAX_BATCHES=0          # 0 = no limit
DRY_RUN=0
MAX_TURNS=80
ROOT="$(git rev-parse --show-toplevel)"
QUEUE="$ROOT/docs/tasks/TRANSLATION-QUEUE.md"
WORK="${TMPDIR:-/tmp}/translate-queue-$(date +%Y%m%d-%H%M%S)"

while [ $# -gt 0 ]; do
  case "$1" in
    --batch-size) BATCH_SIZE="$2"; shift 2 ;;
    --max-batches) MAX_BATCHES="$2"; shift 2 ;;
    --max-turns) MAX_TURNS="$2"; shift 2 ;;
    --dry-run) DRY_RUN=1; shift ;;
    -h|--help) sed -n '2,15p' "$0"; exit 0 ;;
    *) echo "Unknown option: $1" >&2; exit 2 ;;
  esac
done

cd "$ROOT"
BRANCH="$(git rev-parse --abbrev-ref HEAD)"
case "$BRANCH" in
  main|dev) echo "Refusing to run on '$BRANCH'. Create a feature branch from dev first." >&2; exit 1 ;;
esac

if [ "$DRY_RUN" -eq 0 ]; then
  if ! git diff --quiet || ! git diff --cached --quiet; then
    echo "Working tree has uncommitted changes. Commit or stash them first." >&2
    exit 1
  fi
  command -v claude >/dev/null 2>&1 || { echo "The 'claude' CLI is not installed or not on PATH." >&2; exit 1; }
fi

mkdir -p "$WORK"

# 1. Split the queue into batch files: one flagged text per line, only lines starting with "- ".
python3 - "$QUEUE" "$WORK" "$BATCH_SIZE" <<'PY'
import sys, pathlib
queue, work, size = pathlib.Path(sys.argv[1]), pathlib.Path(sys.argv[2]), int(sys.argv[3])
items = [l[2:].rstrip("\n") for l in queue.read_text(encoding="utf-8").splitlines() if l.startswith("- ")]
seen, unique = set(), []
for t in items:           # the queue can contain duplicates; keep the first occurrence
    if t not in seen:
        seen.add(t); unique.append(t)
batches = [unique[i:i + size] for i in range(0, len(unique), size)]
for n, b in enumerate(batches, 1):
    (work / f"batch-{n:02d}.txt").write_text("\n".join(b) + "\n", encoding="utf-8")
print(f"{len(unique)} unique texts in {len(batches)} batches of up to {size}")
PY

if [ "$DRY_RUN" -eq 1 ]; then
  echo "Batch files written to $WORK (dry run, nothing changed)."
  exit 0
fi

PROMPT_HEAD='You are working on the IPVIO Stream Android app (repository root is the current directory).
Read CLAUDE.md and docs/tasks/HANDOFF-TRANSLATION.md first and follow them exactly.
Do not ask questions. Nobody will answer. If something is unclear, skip that text and list it in your final report.

Task for this batch: translate the texts listed in the batch file below into all app languages that are missing them.

Rules (hard):
- Keep every German key text exactly as it is. Only add rows.
- Add the rows in a new block object named DictQueueBATCHNO in a new file app/src/main/java/com/ipvio/stream/DictQueueBATCHNO.kt, in the format of DictUi.kt. Register it in Lang.kt with the same call pattern (I18nCore.load for the main columns, loadColumn for nl, ar, pl, zh, pt, he). Replace BATCHNO with the batch number.
- Use the English column for the English text, and real translations for every other column. No German text and no English copies in any non-German column.
- Do not change existing rows, identifiers, comments, SharedPreferences names, stored file names, backup keys, manifest components, phone-remote routes or player/IPTV core files (PlayerScreen.kt, playlist sources, EPG).
- Do not change any German text in code comments or docs.
- Do not commit, push, merge or create branches. The script does that.
- Do not run Gradle. Do not change app/build.gradle.kts.

Checks to run before you finish:
1. python3 .claude/scripts/pre-release-check.py   (section 2 must show no ERROR for the rows you added)
2. bash .claude/scripts/english-check.sh          (no German in new lines outside the translation keys)
Fix what your rows caused. If a check fails for a reason outside this batch, say so in the report and stop.

Final answer: a short report with (a) texts translated, (b) texts skipped and why, (c) the checks you ran and their exact result, (d) any row that needs a native speaker (ar, he, zh always).

Batch file:
'

for BATCH_FILE in "$WORK"/batch-*.txt; do
  N="$(basename "$BATCH_FILE" .txt | sed 's/batch-//')"
  if [ "$MAX_BATCHES" -gt 0 ] && [ "$((10#$N))" -gt "$MAX_BATCHES" ]; then break; fi
  echo "== Batch $N ($(wc -l < "$BATCH_FILE") texts) =="

  PROMPT="${PROMPT_HEAD//BATCHNO/$N}$(cat "$BATCH_FILE")"
  LOG="$WORK/run-$N.log"
  # Permissions: edits and read-only git/checker commands only. No push, no network tools.
  claude -p "$PROMPT" \
    --permission-mode acceptEdits \
    --allowedTools "Read" "Edit" "Write" "Grep" "Glob" \
      "Bash(git status:*)" "Bash(git diff:*)" "Bash(git log:*)" "Bash(git add:*)" \
      "Bash(python3 .claude/scripts/pre-release-check.py:*)" "Bash(bash .claude/scripts/english-check.sh:*)" \
      "Bash(grep:*)" "Bash(rg:*)" "Bash(cat:*)" \
    --max-turns "$MAX_TURNS" > "$LOG" 2>&1 || echo "  claude run exited with an error, see $LOG"

  # Commit only if the batch changed something, and only the translation files.
  if git status --porcelain -- app/src/main/java/com/ipvio/stream/ | grep -q .; then
    git add app/src/main/java/com/ipvio/stream/DictQueue"$N".kt app/src/main/java/com/ipvio/stream/Lang.kt 2>/dev/null || true
    git add -u app/src/main/java/com/ipvio/stream/ 2>/dev/null || true
    if git diff --cached --quiet; then
      echo "  nothing staged for batch $N"
    else
      git commit -q -m "Add translations for queue batch $N

Adds rows for the texts in docs/tasks/TRANSLATION-QUEUE.md (batch $N).
Machine-drafted; ar, he and zh rows need a native speaker review.

Co-Authored-By: Claude Haiku 5.5 <noreply@anthropic.com>
Claude-Session: https://claude.ai/code/session_01NDrP9zxB1DQNyTMvJ1HYiz"
      echo "  committed batch $N on $BRANCH (not pushed)"
    fi
  else
    echo "  no file changes in batch $N"
  fi
done

echo "Done. Work directory with logs: $WORK"
echo "Nothing was pushed. Push only when the maintainer asks."
