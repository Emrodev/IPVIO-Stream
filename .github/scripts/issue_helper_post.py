"""Issue helper (T-356), step 2: post what Claude wrote, safely.

The only part that writes to GitHub. It is not an AI: the rules are in
issue_helper_logic.py. Inputs from the environment:
  RESULT             the model's JSON (structured output of the action)
  ISSUE              the issue number
  GITHUB_REPOSITORY  set by the runner
  GH_TOKEN           the workflow token
  GITHUB_STEP_SUMMARY (optional) where the owner's note is written
Nothing here is sent to the reporter except the comment text from the logic module.
"""
import os
import subprocess
import sys

import issue_helper_logic as logic


def gh(*args, stdin=None):
    return subprocess.run(["gh", *args], input=stdin, text=True, capture_output=True, check=True).stdout


def ensure_label(name):
    colour, description = logic.LABELS[name]
    # Creating an existing label fails; that is fine.
    subprocess.run(
        ["gh", "label", "create", name, "--color", colour, "--description", description],
        capture_output=True,
        text=True,
    )


def owner_note(text):
    path = os.environ.get("GITHUB_STEP_SUMMARY")
    line = f"Issue helper note: {text}\n"
    if path:
        with open(path, "a", encoding="utf-8") as f:
            f.write(line)
    print(line.strip())


def main():
    issue = os.environ.get("ISSUE", "")
    if not issue.isdigit():
        print("ISSUE is not a number; nothing posted.")
        return 1
    try:
        result = logic.parse_result(os.environ.get("RESULT", ""))
    except logic.Invalid as exc:
        print(f"Model output rejected, nothing posted: {exc}")
        return 0

    if result["owner_note"]:
        owner_note(result["owner_note"])

    if not logic.should_post(result):
        print(f"Kind {result['kind']}: no comment posted.")
        return 0

    labels = logic.allowed_labels(result["kind"], result["labels"])
    for name in labels:
        ensure_label(name)
    if labels:
        subprocess.run(
            ["gh", "issue", "edit", issue, "--add-label", ",".join(labels)],
            capture_output=True,
            text=True,
        )

    body = logic.build_comment(result["reply"])
    if not body:
        print("Reply empty after cleaning; nothing posted.")
        return 0
    gh("issue", "comment", issue, "--body-file", "-", stdin=body)
    print(f"Comment posted on issue {issue}; labels: {', '.join(labels) or 'none'}.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
