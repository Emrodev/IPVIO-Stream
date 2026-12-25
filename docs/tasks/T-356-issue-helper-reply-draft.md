# T-356: Issue helper, reply part (draft)

**Status:** draft in the repository, **not active**. Nothing is posted until the maintainer sets the repository variable `ISSUE_HELPER_ENABLED` to `true` and adds the secret `CLAUDE_CODE_OAUTH_TOKEN`. The workflow runs only from the default branch, so it does nothing before a merge into `main` (a merge needs the maintainer's approval, CLAUDE.md section 6).

## Goal

Every newly opened issue gets a first answer within minutes: what most likely happens, what the reporter can do, and which label fits. Claude only reads and returns JSON; a plain script writes the comment.

Source: the issue helper of the sister project VesperTV (GPL-3.0-only, `.github/workflows/issue-helper.yml`, `.github/scripts/post_issue_reply.py`). The idea and the two-step split are taken over. The code is written new for IPVIO. No verbatim copy.

## Scope (what is in, what is out)

In:
- Reply and labels for new issues (`issues: opened`).
- Duplicate search with `gh issue list`.
- Owner note in the job summary, not in the issue.

Out (not in this draft, each needs its own approval):
- **Automatic code fixes and pull requests.** The player and IPTV core are protected (CLAUDE.md section 5), so automatic changes there are not allowed. Not planned.
- **A log relay** (VesperTV's `LOG-` codes). IPVIO has no such service; not planned.
- Replies to comments. Only the first comment of a new issue is answered.

## Affected files

| File | Reason |
|---|---|
| `.github/workflows/issue-helper.yml` | New CI workflow (CLAUDE.md sections 6 and 12: needs approval). Off unless `ISSUE_HELPER_ENABLED` is `true`. |
| `.github/scripts/issue_helper_logic.py` | Pure rules: JSON check, fixed labels, link allowlist, mention and HTML escaping, length, footer. No I/O. |
| `.github/scripts/issue_helper_post.py` | The only writer: `gh label create`, `gh issue edit`, `gh issue comment`. |
| `.github/scripts/test_issue_helper_logic.py` | 23 unit tests of the pure rules (standard library only). |
| `docs/tasks/T-356-issue-helper-reply-draft.md` | This file. |
| `docs/tasks/WORK_STATE.md` | Handoff entry. |

Not touched: app code, `app/src/main`, protected identifiers, the behaviour register (no user-visible behaviour), CHANGELOG (no user-visible change).

## Acceptance criteria

1. With the variable off, the workflow does nothing (job condition).
2. The model's JSON is checked. Invalid JSON, an unknown kind or wrong types post nothing.
3. Only labels from the fixed list are set. The kind's default label is set first.
4. Links in the reply are kept only for `https://github.com/Emrodev/IPVIO-Stream` (exact prefix, case-insensitive). Other links become `[link removed]`.
5. Raw HTML is escaped; `@name` cannot ping anyone (zero-width space after `@`).
6. Spam and empty replies post nothing. Replies are cut at 6000 characters and get the footer.
7. The owner note goes to the job summary only.

## Test steps (maintainer)

Unit tests (not run in CI yet, see open items):
1. `python3 -m unittest discover -s .github/scripts -p 'test_*.py' -v` → expect 23 tests OK.

Device or GitHub tests (only after the merge and the settings):
2. In a test repository or a fork with the workflow: set the variable `ISSUE_HELPER_ENABLED` to `false`, open an issue → no run, no comment.
3. Set it to `true`, open an issue with a clear question about a setting from `docs/SETTINGS.md` → a comment with a menu path and the footer, labels `question` and maybe `setup-help`.
4. Open a spam-like issue → no comment; the job summary shows the owner note.
5. Open a duplicate of an open issue → a reply that names the earlier issue number.
6. Check the labels on the issue: only names from the list, created on first use.

## Checks run

- `python3 -m unittest discover -s .github/scripts -p 'test_*.py'`: 23/23 OK (Python 3.13, local).
- `python3 -m py_compile .github/scripts/issue_helper_post.py`: OK.
- Workflow YAML parsed with PyYAML: OK (one job `reply`, trigger `issues: opened`).
- **Not run:** the workflow itself (no GitHub Actions run possible here), `gh` calls against the real repository, the Claude action, the model's answers.

## Open items before activation

1. **Pin `anthropics/claude-code-action` to a commit SHA** (CLAUDE.md section 12). The draft uses `@v1` as a placeholder. Not verified here.
2. **Choose the model.** The draft uses `claude-sonnet-5-6`. Cost and quality are the maintainer's call.
3. **Secrets and variables:** `CLAUDE_CODE_OAUTH_TOKEN` (secret) and `ISSUE_HELPER_ENABLED` (variable). Whoever pays for the Claude plan should set them.
4. **Approval** of the new workflow and of the scripts (CLAUDE.md section 6).
5. **Add the unit tests to CI** (`pr-checks.yml`), so the rules are checked on every PR. CI change, needs approval.
6. Whether replies should be in English only (the draft says so, CLAUDE.md section 4) or in the reporter's language. Decision needed.
7. Whether the bug template should ask for the app version and device (the reply asks for them in the comment, but a template field is more reliable). `.github/ISSUE_TEMPLATE/` does not exist yet.

## Risks

- **Prompt injection.** Issue text is written by strangers. Mitigation: Claude has no write tools; the script checks the JSON and the links; labels come from a fixed list.
- **Wrong answers.** A reply can be wrong. The footer says it is automatic; the maintainer reads every issue. Replies must not promise fixes or dates (in the prompt).
- **Cost.** One model run per new issue.
- **Privacy.** The prompt asks for device and version, never for playlist URLs, usernames or passwords (CLAUDE.md section 10, `docs/PRIVACY.md`).

## Documentation needed when activated

- `docs/TESTING.md`: add the unit test entry for the reply rules (T-356) and the device steps above.
- `docs/SECURITY.md`: the new workflow reads issue text with a model and writes comments; add the mitigations.
- `docs/RELEASE.md`: no change expected, the workflow is not part of the APK.

## Next free IDs

Next free: T-357, B-407, TESTING T226 (this task adds no behaviour entry and no test-list entry yet).
